package com.starkdroid.quicknotch.datasource

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import org.sqlite.SQLiteConfig
import java.io.File
import java.io.RandomAccessFile
import java.sql.DriverManager
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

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
    fun percent(kind: AiAgentKind): Int? = when (kind) {
        AiAgentKind.CLAUDE_CODE -> claudePercent()
        AiAgentKind.CODEX -> codexPercent()
        AiAgentKind.OPENCODE -> OpenCodeUsage.percent()
        else -> null
    }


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
        val values = newest["u"]?.jsonObject ?: newest
        val session = values["fh"]?.jsonPrimitive?.doubleOrNull?.takeIf { age < SessionWindowMs }
        val weekly = listOf("sd", "so", "sn").mapNotNull { key ->
            values[key]?.jsonPrimitive?.doubleOrNull?.takeIf { age < WeeklyTrustMs }
        }.maxOrNull()
        return listOfNotNull(session, weekly).maxOrNull()?.roundToInt()?.coerceIn(0, 100)
    }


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

private object OpenCodeUsage {

    private const val ScanIntervalMs = 60_000L
    private const val UsageUrl = "https://opencode.ai/zen/go/v1/usage"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshing = AtomicBoolean(false)

    @Volatile
    private var scanAt = 0L

    @Volatile
    private var percent: Int? = null

    private val http by lazy {
        HttpClient(CIO) {
            install(HttpTimeout) {
                requestTimeoutMillis = 8_000
                connectTimeoutMillis = 4_000
                socketTimeoutMillis = 8_000
            }
        }
    }

    fun percent(): Int? {
        val now = System.currentTimeMillis()
        if (now - scanAt >= ScanIntervalMs && refreshing.compareAndSet(false, true)) {
            scanAt = now
            scope.launch {
                try {
                    val fresh = runCatching { readMonthly() }.getOrNull()
                    if (fresh != null) percent = fresh
                } finally {
                    refreshing.set(false)
                }
            }
        }
        return percent
    }

    private suspend fun readMonthly(): Int? {
        val key = credential() ?: return null
        val response = http.get(UsageUrl) {
            header(HttpHeaders.Authorization, "Bearer $key")
            header(HttpHeaders.Accept, "application/json")
        }
        return if (response.status.isSuccess()) parseMonthly(response.bodyAsText()) else null
    }

    private fun parseMonthly(body: String): Int? {
        val usage = Json.parseToJsonElement(body).jsonObject["usage"]?.jsonObject
        return usage?.get("monthly")?.jsonObject?.get("percent")?.jsonPrimitive?.intOrNull
            ?.coerceIn(0, 100)
    }

    private fun credential(): String? = runCatching {
        val db = database() ?: return null
        Class.forName("org.sqlite.JDBC")
        val config = SQLiteConfig()
        config.setReadOnly(true)
        config.setBusyTimeout(2_000)
        val path = db.absolutePath.replace('\\', '/')
        DriverManager.getConnection("jdbc:sqlite:$path", config.toProperties())
            .use { connection ->
                connection.prepareStatement(
                    "select value from credential where integration_id='opencode-go' " +
                        "and active=1 limit 1;"
                ).use { statement ->
                    statement.executeQuery().use { rows ->
                        if (rows.next()) {
                            Json.parseToJsonElement(rows.getString(1).orEmpty())
                                .jsonObject["key"]?.jsonPrimitive?.contentOrNull
                        } else {
                            null
                        }
                    }
                }
            }
    }.getOrNull()

    private fun database(): File? {
        val envDb = System.getenv("OPENCODE_DB")?.takeIf { it.isNotBlank() }?.let { File(it) }
        if (envDb?.isFile == true) return envDb
        val xdg = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
        val base = if (xdg != null) File(xdg) else File(System.getProperty("user.home"), ".local/share")
        return File(base, "opencode/opencode.db").takeIf { it.isFile }
    }
}
