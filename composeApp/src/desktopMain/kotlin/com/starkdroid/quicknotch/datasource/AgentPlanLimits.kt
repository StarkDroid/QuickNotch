package com.starkdroid.quicknotch.datasource

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.io.File
import java.io.RandomAccessFile
import kotlin.math.roundToInt

/**
 * Reads the plan limits each agent service keeps on this Mac, one binding
 * percentage per agent. Claude's desktop app records its plan percentages;
 * Codex writes its rate-limit windows into each session log. OpenCode, Cursor
 * and Gemini only report usage server-side, so they answer null rather than
 * inventing a limit. Everything here is best-effort file reading: a missing,
 * stale or unknown file just means no ring.
 */
internal object AgentPlanLimits {

    private const val ScanIntervalMs = 60_000L
    private const val FreshnessMs = 6L * 60 * 60 * 1000
    private const val SessionWindowMs = 5L * 60 * 60 * 1000
    private const val WeeklyTrustMs = 24L * 60 * 60 * 1000
    private const val CodexTailBytes = 256L * 1024L

    private var claudeModified = Long.MIN_VALUE
    private var claudePercent: Int? = null
    private var codexScanAt = 0L
    private var codexFile: File? = null
    private var codexModified = Long.MIN_VALUE
    private var codexPercent: Int? = null

    /** The binding used percent of the agent's own windows, or null when unknown. */
    fun percent(kind: AiAgentKind): Int? = when (kind) {
        AiAgentKind.CLAUDE_CODE -> claudePercent()
        AiAgentKind.CODEX -> codexPercent()
        else -> null
    }

    // ---------- Claude ----------

    /**
     * `plan-usage-history.json` keeps a month of samples, each a timestamp and
     * a percent per window (`fh` five-hour session, `sd` weekly, `so`/`sn`
     * model-scoped weeks). The newest sample is used while it can still say
     * something: a session reading expires with its five hours, a weekly one
     * after a day without a renewal date to reason about.
     */
    private fun claudePercent(): Int? {
        val file = if (HostPlatform.isMac) {
            File(homeDir(), "Library/Application Support/Claude/plan-usage-history.json")
        } else {
            null
        }
        if (file?.isFile != true) return null
        val modified = file.lastModified()
        if (modified != claudeModified) {
            claudeModified = modified
            claudePercent = runCatching { readClaudePlan(file) }.getOrNull()
        }
        return claudePercent
    }

    private fun readClaudePlan(file: File): Int? {
        val root = Json.parseToJsonElement(file.readText()).jsonObject
        val samples = root["samples"]?.jsonArray ?: return null
        val newest = samples.maxByOrNull { sample ->
            sample.jsonObject["t"]?.jsonPrimitive?.longOrNull ?: 0L
        }?.jsonObject ?: return null
        val at = newest["t"]?.jsonPrimitive?.longOrNull ?: return null
        val age = System.currentTimeMillis() - at
        // v1 kept its windows beside the time; v2 nests them under u.
        val values = newest["u"]?.jsonObject ?: newest
        val session = values["fh"]?.jsonPrimitive?.doubleOrNull?.takeIf { age < SessionWindowMs }
        val weekly = listOf("sd", "so", "sn").mapNotNull { key ->
            values[key]?.jsonPrimitive?.doubleOrNull?.takeIf { age < WeeklyTrustMs }
        }.maxOrNull()
        return listOfNotNull(session, weekly).maxOrNull()?.roundToInt()?.coerceIn(0, 100)
    }

    // ---------- Codex ----------

    /** The newest session log, scanned at most once a minute, carries the latest windows. */
    private fun codexPercent(): Int? {
        val now = System.currentTimeMillis()
        if (now - codexScanAt >= ScanIntervalMs) {
            codexScanAt = now
            codexFile = walk(File(homeDir(), ".codex/sessions"))
                .filter { it.extension.equals("jsonl", true) }
                .maxByOrNull { it.lastModified() }
                ?.takeIf { now - it.lastModified() < FreshnessMs }
        }
        val file = codexFile ?: return null
        val modified = file.lastModified()
        if (modified != codexModified) {
            codexModified = modified
            codexPercent = runCatching { readCodexLimit(file) }.getOrNull()
        }
        return codexPercent
    }

    /**
     * Each `token_count` event repeats `rate_limits` with `primary` and
     * `secondary` windows (`used_percent`), or a Business account's own
     * individual allowance as `remaining_percent`. The tightest window is the
     * one the ring shows.
     */
    private fun readCodexLimit(file: File): Int? {
        val text = readTail(file)
        val marker = text.lastIndexOf("\"rate_limits\"")
        if (marker < 0) return null
        val open = text.indexOf('{', marker)
        if (open < 0) return null
        val objectText = balancedObjectAt(text, open) ?: return null
        val root = Json.parseToJsonElement(objectText).jsonObject
        val percents = buildList {
            for (slot in listOf("primary", "secondary")) {
                val used = root[slot]?.jsonObject?.get("used_percent")?.jsonPrimitive?.doubleOrNull
                if (used != null) add(used)
            }
            val remaining = root["individual_limit"]?.jsonObject
                ?.get("remaining_percent")?.jsonPrimitive?.doubleOrNull
            if (remaining != null) add(100.0 - remaining)
        }
        return percents.maxOrNull()?.roundToInt()?.coerceIn(0, 100)
    }

    private fun readTail(file: File): String {
        val length = file.length()
        val start = (length - CodexTailBytes).coerceAtLeast(0L)
        return RandomAccessFile(file, "r").use { raf ->
            raf.seek(start)
            val bytes = ByteArray((length - start).toInt())
            raf.readFully(bytes)
            String(bytes, Charsets.UTF_8)
        }
    }

    /** The `{...}` object starting at [start], tolerant of braces inside strings. */
    private fun balancedObjectAt(text: String, start: Int): String? {
        var depth = 0
        var inString = false
        var escaped = false
        for (i in start until text.length) {
            val c = text[i]
            if (inString) {
                if (escaped) {
                    escaped = false
                } else if (c == '\\') {
                    escaped = true
                } else if (c == '"') {
                    inString = false
                }
                continue
            }
            when (c) {
                '"' -> inString = true
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return text.substring(start, i + 1)
                }
            }
        }
        return null
    }

    // ---------- files ----------

    private fun homeDir(): File = File(System.getProperty("user.home"))

    private fun walk(root: File): List<File> {
        if (!root.exists()) return emptyList()
        val out = mutableListOf<File>()
        fun visit(dir: File, depth: Int) {
            if (depth > 6) return
            for (child in dir.listFiles() ?: return) {
                if (child.isDirectory) visit(child, depth + 1) else out.add(child)
            }
        }
        visit(root, 0)
        return out
    }
}
