@file:Suppress("TooManyFunctions")

package com.starkdroid.quicknotch.datasource

import com.starkdroid.quicknotch.model.WidgetsConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.sqlite.SQLiteConfig
import java.io.File
import java.io.RandomAccessFile
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import kotlin.math.pow

/** How an agent's token usage is read. Process detection always applies. */
internal enum class AiAgentKind { CLAUDE_CODE, CODEX, OPENCODE, GEMINI, CURSOR, CUSTOM }

/** One agent's live readout for this poll tick. */
internal data class AiAgentSnapshot(
    val id: String,
    val name: String,
    val kind: AiAgentKind,
    val running: Boolean,
    val working: Boolean,
    val processElapsedMs: Long? = null,
    val tokensToday: Long = 0,
    val tokensTotal: Long = 0,
    val creditsRemaining: Double? = null,
    val creditsTotal: Double? = null,
    val creditsUnit: String? = null,
    val spentCost: Double? = null,
    val lastActivityMillis: Long = 0,
    /** True when the agent's own transcript says it stopped at a turn boundary awaiting the user. */
    val awaitingUser: Boolean? = null,
    /**
     * Highest used percent across the agent's own limit windows, when the
     * service exposes them locally (Claude's plan history, Codex's session
     * rate limits). Null when the service reports nothing.
     */
    val limitUsedPercent: Int? = null,
    /** Whether this agent has a live transcript source the poller actually reads. */
    val hasTranscript: Boolean = true,
    /** Cumulative time this agent's process ran today, persisted across restarts. */
    val usedTodayMs: Long = 0
) {
    /** Ring fill: the service's own limit window when exposed, else a credits quota. */
    fun ringPercent(): Int = limitUsedPercent ?: creditsUsedPercent() ?: 0

    fun creditsUsedPercent(): Int? {
        val remaining = creditsRemaining
        val total = creditsTotal
        return if (remaining != null && total != null && total > 0.0) {
            (((total - remaining) / total) * 100).toInt().coerceIn(0, 100)
        } else {
            null
        }
    }

    /** The one agent the collapsed pill shows: currently working first, then most recent activity. */
    val isLastUsedCandidate: Boolean
        get() = working || running || tokensToday > 0
}

/** Whether the collapsed pill should claim an agent slot right now. */
internal fun hasVisibleLastAgent(snapshots: List<AiAgentSnapshot>, enabled: Boolean): Boolean =
    enabled && lastUsedAgent(snapshots) != null

internal fun lastUsedAgent(snapshots: List<AiAgentSnapshot>): AiAgentSnapshot? =
    snapshots.filter { it.isLastUsedCandidate }
        .maxWithOrNull(compareBy<AiAgentSnapshot> { it.working }.thenBy { it.lastActivityMillis })

/** Built-in agent definitions; users disable by id or add custom agents in settings. */
internal data class AiAgentDef(
    val id: String,
    val name: String,
    val kind: AiAgentKind,
    val processMatches: List<String>
)

internal val BuiltInAiAgents = listOf(
    AiAgentDef("claude-code", "Claude Code", AiAgentKind.CLAUDE_CODE, listOf("claude")),
    AiAgentDef("codex", "Codex", AiAgentKind.CODEX, listOf("codex")),
    AiAgentDef("opencode", "OpenCode", AiAgentKind.OPENCODE, listOf("opencode")),
    AiAgentDef("gemini", "Gemini CLI", AiAgentKind.GEMINI, listOf("gemini")),
    AiAgentDef("cursor", "Cursor", AiAgentKind.CURSOR, listOf("cursor-agent"))
)

/**
 * Live AI-agent readout: polls agent processes and their local transcripts,
 * publishing one snapshot per configured agent. All work happens on IO;
 * parse failures degrade to process-only detection for that agent.
 */
internal object AiAgents {

    private const val PollMs = 2_500L
    private const val TranscriptFreshMs = 20_000L
    private const val MinEpisodeForNotifyMs = 15_000L
    private const val DoneConfirmMs = 10_000L
    private const val UnknownDoneConfirmMs = 60_000L
    private const val MidTurnDoneConfirmMs = 120_000L
    private const val WorkingHoldMs = 45_000L
    private const val AwaitingIdleGraceMs = 5_000L
    private const val AwaitingTrustWindowMs = 180_000L
    private const val MidTurnHoldMs = 180_000L
    private const val UsageDeltaCapMs = 10_000L
    private const val UsageSaveIntervalMs = 30_000L
    private const val NotifyCooldownMs = 120_000L
    private const val InitialScanCapBytes = 4L * 1024 * 1024
    private const val AppendReadCapBytes = 8L * 1024 * 1024

    private val _state = MutableStateFlow<List<AiAgentSnapshot>>(emptyList())
    val state: StateFlow<List<AiAgentSnapshot>> = _state.asStateFlow()

    @Volatile
    private var widgets: WidgetsConfig = WidgetsConfig()

    @Volatile
    private var running = false

    private var scope: CoroutineScope? = null
    private var pollJob: Job? = null

    private val parsers = mutableMapOf<String, AgentTokens>()
    private val lastCpuByPid = mutableMapOf<Long, Pair<Double, Long>>()
    private val usageByDay = mutableMapOf<String, MutableMap<String, Long>>()
    private var lastPollAtMs = 0L
    private var lastUsageSaveAtMs = 0L
    private var usageDirty = false

    @Serializable
    private data class AgentUsageFile(val days: Map<String, Map<String, Long>> = emptyMap())

    private val usageJson = Json { ignoreUnknownKeys = true }
    private val episodeStart = mutableMapOf<String, Long>()
    private val episodeAppendStart = mutableMapOf<String, Long>()
    private val pendingDoneAt = mutableMapOf<String, Long>()
    private val lastNotifyAt = mutableMapOf<String, Long>()
    private val lastWorkingAt = mutableMapOf<String, Long>()

    /** Latest widget config; detection and notifications follow it live. */
    fun configure(widgets: WidgetsConfig) {
        this.widgets = widgets
    }

    fun start() {
        if (running) return
        running = true
        val active = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = active
        pollJob = active.launch {
            loadUsage()
            while (isActive) {
                runCatching { poll() }.onFailure { AppLog.line("ai agents poll failed: ${it.message}") }
                delay(PollMs)
            }
        }
    }

    fun stop() {
        saveUsage()
        running = false
        pollJob?.cancel()
        pollJob = null
        scope?.cancel()
        scope = null
        lastCpuByPid.clear()
        _state.value = emptyList()
    }

    private suspend fun poll() = withContext(Dispatchers.IO) {
        val cfg = widgets
        if (!cfg.showAiAgents) {
            _state.value = emptyList()
            return@withContext
        }
        val defs = activeDefs(cfg)
        val now = System.currentTimeMillis()
        val procs = applyInstantCpu(scanProcesses(), now)
        val snapshots = defs.map { def -> snapshotFor(def, procs, cfg, now) }
        snapshots.forEach { checkDoneTransition(it, cfg) }
        accumulateUsage(snapshots, now)
        _state.value = snapshots
    }


    private fun snapshotFor(
        def: AiAgentDef,
        procs: List<Proc>,
        cfg: WidgetsConfig,
        now: Long
    ): AiAgentSnapshot {
        val matched = procs.filter { proc -> def.matches(proc) }
        val primary = matched.maxByOrNull { it.elapsedMs ?: 0L }
        val parser = parsers.getOrPut(def.id) { newParser(def, cfg) }
        val tokens = parser.poll(now)
        val transcriptFresh = parser.lastAppendMillis > 0 &&
            now - parser.lastAppendMillis < TranscriptFreshMs
        // cpuPercent is instantaneous (delta between polls, see applyInstantCpu),
        // so a merely-open agent idling in a terminal reads ~0 and never counts.
        val cpuWorking = matched.any { (it.cpuPercent ?: 0f) >= 1f }
        // CPU is only a fallback when no transcript store exists at all. A
        // store that exists but has gone quiet is authoritative: an idle-open
        // agent (even one whose last write is weeks old) must not read as
        // working just because its process keeps burning CPU.
        val cpuAllowed = !parser.hasTranscript || parser.lastAppendMillis == 0L
        val working = resolveWorking(
            agentId = def.id,
            hasMatch = matched.isNotEmpty(),
            transcriptFresh = transcriptFresh,
            cpuWorking = cpuWorking,
            cpuAllowed = cpuAllowed,
            awaitingUser = tokens.awaitingUser,
            lastAppendMillis = parser.lastAppendMillis,
            now = now
        )
        val credits = customCredits(def, cfg)
        val startedAt = primary?.let { now - (it.elapsedMs ?: 0L) } ?: 0L
        return AiAgentSnapshot(
            id = def.id,
            name = def.name,
            kind = def.kind,
            running = matched.isNotEmpty(),
            working = working,
            processElapsedMs = primary?.elapsedMs?.takeIf { it > 0 },
            tokensToday = tokens.today,
            tokensTotal = tokens.total,
            creditsRemaining = credits?.remaining,
            creditsTotal = credits?.total,
            creditsUnit = credits?.unit,
            spentCost = tokens.spentCost,
            lastActivityMillis = maxOf(parser.lastAppendMillis, startedAt),
            awaitingUser = tokens.awaitingUser,
            hasTranscript = parser.hasTranscript,
            limitUsedPercent = AgentPlanLimits.percent(def.kind),
            usedTodayMs = usageByDay[dateStamp(now)]?.get(def.id) ?: 0L
        )
    }

    /**
     * Turn boundary reached and nothing written since the grace window. The
     * append must also be recent: a stale boundary from an old transcript
     * (or a different instance's store) says nothing about current activity,
     * and must not veto a genuinely busy process.
     */
    private fun isTurnEnded(awaitingUser: Boolean?, lastAppendMillis: Long, now: Long): Boolean {
        val quietMs = now - lastAppendMillis
        return awaitingUser == true && lastAppendMillis > 0 &&
            quietMs > AwaitingIdleGraceMs && quietMs <= AwaitingTrustWindowMs
    }

    /**
     * "Working" for one agent this tick. Transcript appends are the primary
     * signal (a prompt lands instantly, steps/tool calls keep writing); CPU
     * delta only counts when [cpuAllowed]. Pauses hold for [WorkingHoldMs],
     * longer ([MidTurnHoldMs]) when the transcript proves we're mid-turn,
     * and a proven turn boundary stops it promptly via [isTurnEnded].
     */
    @Suppress("LongParameterList")
    private fun resolveWorking(
        agentId: String,
        hasMatch: Boolean,
        transcriptFresh: Boolean,
        cpuWorking: Boolean,
        cpuAllowed: Boolean,
        awaitingUser: Boolean?,
        lastAppendMillis: Long,
        now: Long
    ): Boolean {
        val freshWorking = hasMatch && (transcriptFresh || (cpuAllowed && cpuWorking))
        if (freshWorking) lastWorkingAt[agentId] = now
        val holdMs = if (awaitingUser == false) MidTurnHoldMs else WorkingHoldMs
        val held = hasMatch && now - (lastWorkingAt[agentId] ?: 0L) < holdMs
        return !isTurnEnded(awaitingUser, lastAppendMillis, now) && (freshWorking || held)
    }

    // ---------- daily usage accumulation (persisted across restarts) ----------

    private fun usageFile(): File = File(AppPaths.configDir, "agent-usage.json")

    private fun loadUsage() {
        runCatching {
            val file = usageFile()
            if (!file.isFile) return
            val decoded = usageJson.decodeFromString<AgentUsageFile>(file.readText())
            decoded.days.forEach { (day, agents) -> usageByDay[day] = agents.toMutableMap() }
            pruneUsage()
        }
    }

    private fun saveUsage() {
        if (!usageDirty) return
        runCatching {
            usageFile().writeText(usageJson.encodeToString(AgentUsageFile(usageByDay)))
            usageDirty = false
            lastUsageSaveAtMs = System.currentTimeMillis()
        }
    }

    private fun pruneUsage() {
        val cutoff = LocalDate.now().minusDays(7).toString()
        usageByDay.keys.removeAll { it < cutoff }
    }

    /**
     * Credits each running agent with the time since the previous poll
     * (capped, so suspend/resume gaps don't inflate the day). First sighting
     * today seeds from the process's own uptime inside today, so an agent
     * already running before QuickNotch launched still counts its morning.
     */
    private fun accumulateUsage(snapshots: List<AiAgentSnapshot>, now: Long) {
        val deltaMs = if (lastPollAtMs == 0L) 0L else (now - lastPollAtMs).coerceIn(0L, UsageDeltaCapMs)
        val today = dateStamp(now)
        val dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        snapshots.forEach { snap ->
            if (!snap.running) return@forEach
            val day = usageByDay.getOrPut(today) { mutableMapOf() }
            if (snap.id !in day) {
                val startedAt = snap.processElapsedMs?.let { now - it } ?: now
                val seedMs = (now - maxOf(startedAt, dayStart)).coerceAtLeast(0L)
                if (seedMs > 0) {
                    day[snap.id] = seedMs
                    usageDirty = true
                }
            }
            if (deltaMs > 0) {
                day[snap.id] = (day[snap.id] ?: 0L) + deltaMs
                usageDirty = true
            }
        }
        lastPollAtMs = now
        pruneUsage()
        if (usageDirty && now - lastUsageSaveAtMs >= UsageSaveIntervalMs) saveUsage()
    }

    // Credits are only fetched for a custom agent that named a command.
    private fun customCredits(def: AiAgentDef, cfg: WidgetsConfig): Credits? =
        if (def.kind == AiAgentKind.CUSTOM) {
            cfg.customAiAgents.firstOrNull { it.id == def.id }
                ?.creditsCommand?.takeIf { it.isNotBlank() }
                ?.let { runCreditsCommand(it) }
        } else {
            null
        }

    private fun activeDefs(cfg: WidgetsConfig): List<AiAgentDef> {
        val builtins = BuiltInAiAgents.filter { it.id !in cfg.disabledAiAgents }
        val customs = cfg.customAiAgents.map { custom ->
            AiAgentDef(custom.id, custom.name, AiAgentKind.CUSTOM, listOf(custom.processMatch.lowercase()))
        }
        return builtins + customs
    }

    private fun newParser(def: AiAgentDef, cfg: WidgetsConfig): AgentTokens = when (def.kind) {
        AiAgentKind.CLAUDE_CODE -> JsonlTokenParser(claudeDirs())
        AiAgentKind.CODEX -> CodexTokenParser(codexDir())
        AiAgentKind.OPENCODE -> OpenCodeTokenParser()
        AiAgentKind.GEMINI -> WholeFileTokenParser(geminiDirs())
        AiAgentKind.CURSOR -> JsonlTokenParser(cursorDirs())
        AiAgentKind.CUSTOM -> {
            val custom = cfg.customAiAgents.firstOrNull { it.id == def.id }
            val dir = custom?.transcriptDir?.takeIf { it.isNotBlank() }?.let { File(it) }
            if (dir != null) JsonlTokenParser(listOf(dir)) else AgentTokens.Empty
        }
    }

    /**
     * A "done" notification needs the agent to STAY idle: short confirm when its transcript
     * says it stopped at a turn boundary awaiting the user, long confirm when it is
     * mid-turn (a long tool call pauses writes much longer than a turn boundary does),
     * medium when nothing can confirm it. Resuming work cancels the pending notification.
     * An episode only notifies if the transcript actually advanced during it — a
     * long-lived process merely going quiet (no appends) clears silently — and the
     * reported duration is the episode's working length, never the process age.
     */
    private fun checkDoneTransition(snap: AiAgentSnapshot, cfg: WidgetsConfig) {
        val now = System.currentTimeMillis()
        if (snap.working) {
            if (episodeStart[snap.id] == null) {
                episodeStart[snap.id] = now
                episodeAppendStart[snap.id] = snap.lastActivityMillis
            }
            pendingDoneAt.remove(snap.id)
            return
        }
        val started = episodeStart[snap.id] ?: return
        val pendingSince = pendingDoneAt.getOrPut(snap.id) { now }
        val confirmMs = when (snap.awaitingUser) {
            true -> DoneConfirmMs
            false -> MidTurnDoneConfirmMs
            null -> UnknownDoneConfirmMs
        }
        val workMs = pendingSince - started
        val longEnough = workMs >= MinEpisodeForNotifyMs
        val hadActivity = episodeHadActivity(snap)
        val cooled = now - (lastNotifyAt[snap.id] ?: 0L) >= NotifyCooldownMs
        if (now - pendingSince >= confirmMs) {
            episodeStart.remove(snap.id)
            episodeAppendStart.remove(snap.id)
            pendingDoneAt.remove(snap.id)
            if (hadActivity && longEnough && cooled) {
                lastNotifyAt[snap.id] = now
                if (cfg.aiNotifyOnDone) {
                    AiAgentNotifier.notifyDone(snap, cfg.aiNotifySound, workMs)
                }
            }
        }
    }

    /** Whether the transcript advanced during this episode (always true for transcript-less agents). */
    private fun episodeHadActivity(snap: AiAgentSnapshot): Boolean =
        !snap.hasTranscript ||
            snap.lastActivityMillis > (episodeAppendStart[snap.id] ?: Long.MAX_VALUE)

    // ---------- process scan ----------

    private val GenericRuntimes = setOf("node", "nodejs", "bun", "deno", "python", "python3", "java", "electron")

    private data class Proc(
        val pid: Long,
        val elapsedMs: Long?,
        /** Instantaneous CPU % between polls once [applyInstantCpu] has run; null on first sighting. */
        var cpuPercent: Float?,
        /** Cumulative CPU time in seconds this poll (ps `time=` / CIM ticks), the delta source. */
        val cpuSeconds: Double?,
        val comm: String,
        val args: String
    )

    // Match on the executable name first; command-line text only counts for generic
    // runtimes (node/bun/java...), whose agents hide behind them. Anything looser
    // false-positives on editors and shells that merely mention an agent's name.
    private fun AiAgentDef.matches(proc: Proc): Boolean {
        // Windows process names arrive as "node.exe" (no path); strip both the
        // directory and the .exe so generic-runtime detection sees "node".
        val comm = proc.comm.substringAfterLast('/').substringAfterLast('\\')
            .lowercase().removeSuffix(".exe")
        val args = proc.args.lowercase()
        return processMatches.any { match ->
            match.isNotBlank() &&
                (comm.contains(match) || (comm in GenericRuntimes && args.contains(match)))
        }
    }

    private fun scanProcesses(): List<Proc> =
        if (HostPlatform.isWindows) scanWindowsProcesses() else scanUnixProcesses()

    private fun scanUnixProcesses(): List<Proc> {
        // `time=` is cumulative CPU time; the instantaneous rate between polls
        // comes from its delta (applyInstantCpu). ps %cpu is deliberately not
        // used: on long-lived processes it reflects history, not current work.
        val out = runCapture(listOf("ps", "-axo", "pid=,etime=,time=,comm=,args="), 4_000)
            ?: return emptyList()
        val selfPid = ProcessHandle.current().pid()
        return out.lineSequence().mapNotNull { line ->
            val m = ProcLine.matchEntire(line.trim()) ?: return@mapNotNull null
            val pid = m.groupValues[1].toLongOrNull() ?: return@mapNotNull null
            if (pid == selfPid) return@mapNotNull null
            Proc(
                pid = pid,
                elapsedMs = parseEtimeMs(m.groupValues[2]),
                cpuPercent = null,
                cpuSeconds = parsePsTimeSeconds(m.groupValues[3]),
                comm = m.groupValues[4],
                args = m.groupValues[5]
            )
        }.toList()
    }

    /**
     * Fills each process's instantaneous CPU % from the delta of its
     * cumulative CPU seconds since the previous poll. First sighting reads
     * null (no baseline yet), so a just-spawned agent is judged by its
     * transcript until the next tick.
     */
    private fun applyInstantCpu(procs: List<Proc>, now: Long): List<Proc> {
        val current = mutableSetOf<Long>()
        procs.forEach { proc ->
            current += proc.pid
            val ticks = proc.cpuSeconds
            if (ticks != null) {
                proc.cpuPercent = instantCpuPercent(lastCpuByPid[proc.pid], ticks, now)
                lastCpuByPid[proc.pid] = ticks to now
            }
        }
        lastCpuByPid.keys.retainAll(current)
        return procs
    }

    private fun instantCpuPercent(previous: Pair<Double, Long>?, ticks: Double, now: Long): Float? {
        // Two returns at most: no baseline (or a backwards clock) reads as null.
        val dtSec = previous?.let { (now - it.second) / 1000.0 } ?: 0.0
        val delta = previous?.let { ticks - it.first } ?: -1.0
        return if (dtSec > 0 && delta >= 0) (delta / dtSec * 100).toFloat() else null
    }

    /**
     * Windows scan via CIM: name, command line, creation time and total CPU
     * time per process (unit-separator delimited; newlines/separators are
     * scrubbed from command lines inside the script). This is what lets
     * node-hosted agents match on their command line and gives elapsed/CPU
     * like the Unix `ps` scan. Falls back to the name-only Get-Process scan
     * when CIM returns nothing (locked-down machines, slow WMI).
     */
    private fun scanWindowsProcesses(): List<Proc> {
        val script = "Get-CimInstance Win32_Process | ForEach-Object { " +
            "\$cmd = if (\$null -eq \$_.CommandLine) { '' } else { " +
            "\$_.CommandLine -replace \"[`r`n]\$([char]31)\", ' ' }; " +
            "\$epoch = if (\$null -eq \$_.CreationDate) { 0 } else { " +
            "([DateTimeOffset]\$_.CreationDate).ToUnixTimeMilliseconds() }; " +
            "\$cpu = \$_.KernelModeTime + \$_.UserModeTime; " +
            "\"\$(\$_.ProcessId)\$([char]31)\$(\$_.Name)\$([char]31)\$cmd" +
            "\$([char]31)\$epoch\$([char]31)\$cpu\" }"
        val parsed = runCapture(
            listOf("powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass",
                "-Command", script),
            8_000
        )?.lineSequence()?.mapNotNull { parseWindowsProcLine(it) }?.toList().orEmpty()
        return parsed.ifEmpty { scanWindowsProcessesBasic() }
    }

    private fun parseWindowsProcLine(line: String): Proc? {
        val parts = line.split('\u001F')
        val pid = parts.getOrNull(0)?.trim()?.toLongOrNull()
        val name = parts.getOrNull(1)?.trim().orEmpty()
        val epochMs = parts.getOrNull(3)?.trim()?.toLongOrNull()
        val cpuTicks = parts.getOrNull(4)?.trim()?.toLongOrNull() ?: 0L
        val elapsedMs = epochMs?.let { (System.currentTimeMillis() - it).coerceAtLeast(0L) }
        return if (parts.size < 5 || name.isBlank()) {
            null
        } else if (pid == null || pid == ProcessHandle.current().pid()) {
            null
        } else {
            Proc(
                pid = pid,
                elapsedMs = elapsedMs,
                cpuPercent = null,
                cpuSeconds = cpuTicks / 10_000_000.0,
                comm = name,
                args = parts.getOrNull(2).orEmpty()
            )
        }
    }

    private fun scanWindowsProcessesBasic(): List<Proc> =
        runCapture(
            listOf("powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass",
                "-Command", "Get-Process | Select-Object Id, ProcessName | ConvertTo-Csv -NoTypeInformation"),
            6_000
        )?.lineSequence()?.mapNotNull { line ->
            val parts = line.trim().trim('"').split("\",\"")
            val pid = parts.getOrNull(0)?.trim()
            val name = parts.getOrNull(1)?.trim()
            if (pid?.toIntOrNull() == null || name.isNullOrBlank() || pid == "Id") {
                null
            } else {
                Proc(pid.toLong(), null, null, null, name, name)
            }
        }?.toList().orEmpty()

    /** ps `time=` cumulative CPU time ([[dd-]hh:]mm:ss.cc; minutes may exceed 59 with no hours part). */
    private fun parsePsTimeSeconds(raw: String): Double? {
        val text = raw.trim()
        val daysPart = text.substringBefore('-', "")
        val rest = if (daysPart.isNotEmpty() && text.contains('-')) text.substringAfter('-') else text
        val main = rest.substringBefore('.')
        val fracText = rest.substringAfter('.', "")
        val frac = fracText.takeIf { it.isNotEmpty() }?.toDoubleOrNull()?.div(10.0.pow(fracText.length)) ?: 0.0
        val parts = main.split(':').mapNotNull { it.toLongOrNull() }
        val secs = when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> null
        }
        val days = daysPart.toLongOrNull() ?: 0L
        return secs?.let { days * 86_400L + it + frac }
    }

    private fun parseEtimeMs(etime: String): Long? {
        // [[dd-]hh:]mm:ss
        val daysPart = etime.substringBefore('-', "")
        val rest = if (daysPart.isNotEmpty() && etime.contains('-')) {
            etime.substringAfter('-')
        } else {
            etime
        }
        val days = daysPart.toLongOrNull() ?: 0L
        val parts = rest.split(':').mapNotNull { it.toLongOrNull() }
        val secs = when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> return null
        }
        return (days * 86_400L + secs) * 1000L
    }

    // ---------- credits command ----------

    private data class Credits(val remaining: Double, val total: Double?, val unit: String)

    private fun runCreditsCommand(command: String): Credits? {
        // User commands run in the platform shell: PowerShell on Windows
        // (stock machines have no sh), POSIX sh everywhere else.
        val shell = if (HostPlatform.isWindows) {
            listOf("powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass",
                "-Command", command)
        } else {
            listOf("sh", "-c", command)
        }
        val out = runCapture(shell, 5_000) ?: return null
        val unit = creditsUnitOf(out)
        val pair = Regex("""(\d+(?:\.\d+)?)\s*/\s*(\d+(?:\.\d+)?)""").find(out)
        val paired = pair?.let {
            Credits(it.groupValues[1].toDouble(), it.groupValues[2].toDouble(), unit)
        }
        return paired ?: Regex("""\d+(?:\.\d+)?""").find(out)?.value?.toDoubleOrNull()
            ?.let { Credits(it, null, unit) }
    }

    private fun creditsUnitOf(output: String): String = when {
        output.contains('%') -> "%"
        output.contains('$') -> "$"
        else -> "credits"
    }

    // ---------- shared process runner (temp-file drain avoids pipe deadlock) ----------

    private fun runCapture(command: List<String>, timeoutMs: Long): String? {
        val tmp = runCatching { File.createTempFile("quicknotch-ai-", ".txt") }.getOrNull() ?: return null
        return try {
            val process = ProcessBuilder(command)
                .redirectErrorStream(true)
                .redirectOutput(tmp)
                .start()
            if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly()
                null
            } else {
                tmp.readText()
            }
        } catch (_: Throwable) {
            null
        } finally {
            tmp.delete()
        }
    }

    // ---------- token sources ----------

    private interface AgentTokens {
        val today: Long
        val total: Long
        val spentCost: Double?
        val lastAppendMillis: Long
        val awaitingUser: Boolean?
            get() = null
        /** False only when no transcript source is read at all (custom agent without a folder). */
        val hasTranscript: Boolean
            get() = true
        fun poll(nowMillis: Long): AgentTokens

        object Empty : AgentTokens {
            override val today: Long = 0
            override val total: Long = 0
            override val spentCost: Double? = null
            override val lastAppendMillis: Long = 0
            override val hasTranscript: Boolean = false
            override fun poll(nowMillis: Long): AgentTokens = this
        }
    }

    /** Accumulates usage extracted from appended transcript bytes, attributed by event date. */
    private abstract class AppendParser : AgentTokens {
        override var today: Long = 0
        override var total: Long = 0
        override var spentCost: Double? = null
        override var lastAppendMillis: Long = 0

        protected var awaitingHint: Boolean? = null
        override val awaitingUser: Boolean?
            get() = awaitingHint

        override val hasTranscript: Boolean
            get() = lastAppendMillis > 0 || roots().any { it.exists() }

        private var todayStamp: String = todayStamp()
        private val offsets = mutableMapOf<String, Long>()

        abstract fun roots(): List<File>
        abstract fun onLine(line: String, file: File)

        override fun poll(nowMillis: Long): AgentTokens {
            rollDate()
            roots().flatMap { walkFiles(it) }.forEach { processFile(it) }
            return this
        }

        private fun processFile(file: File) {
            val size = runCatching { file.length() }.getOrDefault(0L)
            var offset = offsets[file.absolutePath] ?: 0L
            if (size < offset) offset = 0L
            if (offset == 0L && size > InitialScanCapBytes) offset = size - InitialScanCapBytes
            if (size <= offset) return
            val text = readAppend(file, offset, size) ?: return
            val consumed = text.lastIndexOf('\n').let { if (it < 0) text.length else it + 1 }
            if (consumed > 0) {
                offsets[file.absolutePath] = offset + consumed
                text.substring(0, consumed).lineSequence().forEach { line ->
                    if (line.isNotBlank()) onLine(line, file)
                }
                lastAppendMillis = maxOf(lastAppendMillis, file.lastModified())
            }
        }

        protected fun add(tokens: Long, atMillis: Long) {
            if (tokens <= 0) return
            total += tokens
            if (dateStamp(atMillis) == todayStamp) today += tokens
            lastAppendMillis = maxOf(lastAppendMillis, atMillis)
        }

        protected fun rollDate() {
            val fresh = todayStamp()
            if (fresh != todayStamp) {
                todayStamp = fresh
                today = 0
            }
        }

        private fun readAppend(file: File, offset: Long, size: Long): String? = runCatching {
            val toRead = minOf(size - offset, AppendReadCapBytes).toInt()
            RandomAccessFile(file, "r").use { raf ->
                raf.seek(offset)
                val bytes = ByteArray(toRead)
                raf.readFully(bytes)
                String(bytes, Charsets.UTF_8)
            }
        }.getOrNull()
    }

    /** Claude-style JSONL: per-message `usage` objects, plus generic token keys. */
    private class JsonlTokenParser(private val dirs: List<File>) : AppendParser() {
        override fun roots(): List<File> = dirs

        override fun onLine(line: String, file: File) {
            // A user turn means a job (re)started; clear any stale end-of-turn
            // left over from the previous reply before stop_reason re-arms it.
            if (line.contains("\"role\"")) {
                if (MessageRoleRe.find(line)?.groupValues?.get(1) == "user") awaitingHint = false
            }
            if (line.contains("stop_reason")) {
                val stopReason = StopReasonRe.find(line)?.groupValues?.get(1)
                if (stopReason != null) awaitingHint = stopReason == "end_turn"
            }
            if (!line.contains("token", ignoreCase = true)) return
            val tokens = usageTokens(line) ?: return
            val at = lineTimestampMillis(line) ?: file.lastModified()
            add(tokens, at)
        }
    }

    /** Codex rollouts: cumulative `total_token_usage` per file; only the delta counts. */
    private class CodexTokenParser(private val root: File) : AppendParser() {
        private val lastTotalByFile = mutableMapOf<String, Long>()

        override fun roots(): List<File> = listOf(root)

        override fun onLine(line: String, file: File) {
            when {
                line.contains("task_complete") -> awaitingHint = true
                line.contains("total_token_usage") -> {
                    if (line.contains("token_count")) awaitingHint = false
                    codexTotalTokens(line)?.let { current ->
                        val key = file.absolutePath
                        val previous = lastTotalByFile[key] ?: 0L
                        lastTotalByFile[key] = current
                        val at = lineTimestampMillis(line) ?: file.lastModified()
                        add((current - previous).coerceAtLeast(0L), at)
                    }
                }
                line.contains("agent_message") -> awaitingHint = false
            }
        }
    }

    /** Gemini chat JSON documents: whole-file totals, diffed against the last read. */
    private class WholeFileTokenParser(private val dirs: List<File>) : AppendParser() {
        private val lastTotalByFile = mutableMapOf<String, Long>()

        override fun roots(): List<File> = dirs

        override fun onLine(line: String, file: File) {
            Unit
        }

        override fun poll(nowMillis: Long): AgentTokens {
            rollDate()
            roots().flatMap { walkFiles(it) }.forEach { processWholeFile(it) }
            return this
        }

        private fun processWholeFile(file: File) {
            if (file.length() <= 8L * 1024 * 1024) {
                runCatching { file.readText() }.getOrNull()?.let { text ->
                    genericTokensIn(text)?.let { current ->
                        val key = file.absolutePath
                        val previous = lastTotalByFile[key] ?: 0L
                        lastTotalByFile[key] = current
                        add((current - previous).coerceAtLeast(0L), file.lastModified())
                    }
                }
            }
        }
    }

    /**
     * OpenCode's local SQLite store: step-finish parts carry tokens and cost.
     * OpenCode 2 moved messages to `session_message` (keyed by `session_v2`)
     * and embeds usage in each assistant message, so the layout is detected
     * per poll; reading the old `message` table on a v2 install would leave
     * the transcript looking weeks stale and let process CPU fake activity.
     */
    private class OpenCodeTokenParser : AgentTokens {
        override var today: Long = 0
        override var total: Long = 0
        override var spentCost: Double? = null
        override var lastAppendMillis: Long = 0
        override var awaitingUser: Boolean? = null

        override val hasTranscript: Boolean
            get() = openCodeDb() != null


        override fun poll(nowMillis: Long): AgentTokens {
            val db = openCodeDb() ?: return this
            val dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            withOpenCodeDb(db) { conn ->
                val version2 = hasTable(conn, "session_v2")
                val todayRow = queryOpenCode(conn, dayStart, version2)
                val totalRow = queryOpenCode(conn, null, version2)
                if (todayRow != null && totalRow != null) {
                    today = todayRow.first
                    total = totalRow.first
                    spentCost = totalRow.second.takeIf { it > 0.0 }
                }
                lastAppendMillis = maxOf(lastAppendMillis, queryOpenCodeLastActivity(conn, version2) ?: 0L)
                awaitingUser = queryOpenCodeAwaiting(conn, version2) ?: awaitingUser
            }
            return this
        }

        // In-process JDBC read (bundled driver) instead of shelling out to a
        // sqlite3 binary that Windows machines do not have. Read-only +
        // busy-timeout so a live OpenCode write never blocks or errors the poll.
        private fun withOpenCodeDb(db: File, block: (Connection) -> Unit) {
            runCatching {
                Class.forName("org.sqlite.JDBC")
                val config = SQLiteConfig()
                config.setReadOnly(true)
                config.setBusyTimeout(2_000)
                DriverManager.getConnection("jdbc:sqlite:${db.absolutePath}", config.toProperties())
                    .use(block)
            }
        }

        /** OpenCode 2 keeps its own session table; v1 installs do not have it. */
        private fun hasTable(conn: Connection, name: String): Boolean = runCatching {
            conn.prepareStatement("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?;").use { stmt ->
                stmt.setString(1, name)
                stmt.executeQuery().use { rs -> rs.next() }
            }
        }.getOrDefault(false)

        private fun queryOpenCode(conn: Connection, sinceMs: Long?, version2: Boolean): Pair<Long, Double>? =
            if (version2) queryOpenCodeV2(conn, sinceMs) else queryOpenCodeV1(conn, sinceMs)

        /** v1: step-finish parts carry the usage, joined back to their message. */
        private fun queryOpenCodeV1(conn: Connection, sinceMs: Long?): Pair<Long, Double>? {
            val where = if (sinceMs != null) "WHERE m.time_created >= ? AND " else "WHERE "
            val sql = "SELECT coalesce(sum(json_extract(p.data,'\$.tokens.input')+" +
                "json_extract(p.data,'\$.tokens.output')),0), " +
                "coalesce(sum(json_extract(p.data,'\$.cost')),0) " +
                "FROM part p JOIN message m ON m.id = p.message_id " +
                where + "json_extract(p.data,'\$.type') = 'step-finish';"
            return runCatching {
                conn.prepareStatement(sql).use { stmt ->
                    if (sinceMs != null) stmt.setLong(1, sinceMs)
                    stmt.executeQuery().use { rs ->
                        if (rs.next()) rs.getLong(1) to rs.getDouble(2) else null
                    }
                }
            }.getOrNull()
        }

        /** v2: each assistant message embeds its own tokens and cost. */
        private fun queryOpenCodeV2(conn: Connection, sinceMs: Long?): Pair<Long, Double>? {
            val where = if (sinceMs != null) {
                "WHERE type='assistant' AND time_created >= ?"
            } else {
                "WHERE type='assistant'"
            }
            val sql = "SELECT coalesce(sum(" +
                "coalesce(json_extract(data,'\$.tokens.input'),0)+" +
                "coalesce(json_extract(data,'\$.tokens.output'),0)+" +
                "coalesce(json_extract(data,'\$.tokens.reasoning'),0)+" +
                "coalesce(json_extract(data,'\$.tokens.cache.read'),0)+" +
                "coalesce(json_extract(data,'\$.tokens.cache.write'),0)),0), " +
                "coalesce(sum(json_extract(data,'\$.cost')),0) " +
                "FROM session_message $where;"
            return runCatching {
                conn.prepareStatement(sql).use { stmt ->
                    if (sinceMs != null) stmt.setLong(1, sinceMs)
                    stmt.executeQuery().use { rs ->
                        if (rs.next()) rs.getLong(1) to rs.getDouble(2) else null
                    }
                }
            }.getOrNull()
        }

        /**
         * Turn-boundary read from the newest message that says something
         * about a turn: a user message means a job just (re)started, an
         * idle marker (OpenCode 2 writes one where each turn ended) or a
         * completed assistant reply means the agent is waiting on the user.
         * TUI bookkeeping rows (model switches, system notes) are ignored.
         */
        private fun queryOpenCodeAwaiting(conn: Connection, version2: Boolean): Boolean? =
            if (version2) queryOpenCodeAwaitingV2(conn) else queryOpenCodeAwaitingV1(conn)

        private fun queryOpenCodeAwaitingV1(conn: Connection): Boolean? {
            val sql = "SELECT data FROM message ORDER BY time_created DESC LIMIT 1;"
            return runCatching {
                conn.prepareStatement(sql).use { stmt ->
                    stmt.executeQuery().use { rs ->
                        if (!rs.next()) {
                            null
                        } else {
                            val data = rs.getString(1).orEmpty()
                            when (MessageRoleRe.find(data)?.groupValues?.get(1)) {
                                "user" -> false
                                "assistant" -> MessageCompletedRe.containsMatchIn(data)
                                else -> null
                            }
                        }
                    }
                }
            }.getOrNull()
        }

        private fun queryOpenCodeAwaitingV2(conn: Connection): Boolean? {
            val sql = "SELECT type, data FROM session_message " +
                "WHERE type IN ('user','assistant','idle') ORDER BY time_created DESC LIMIT 1;"
            return runCatching {
                conn.prepareStatement(sql).use { stmt ->
                    stmt.executeQuery().use { rs ->
                        if (!rs.next()) {
                            null
                        } else {
                            val type = rs.getString(1).orEmpty()
                            val data = rs.getString(2).orEmpty()
                            when (type) {
                                "user" -> false
                                "idle" -> true
                                "assistant" -> {
                                    val finish = FinishRe.find(data)?.groupValues?.get(1)
                                    MessageCompletedRe.containsMatchIn(data) &&
                                        finish != "tool-calls" && finish != "unknown"
                                }
                                else -> null
                            }
                        }
                    }
                }
            }.getOrNull()
        }

        private fun queryOpenCodeLastActivity(conn: Connection, version2: Boolean): Long? {
            // v2 touches time_updated while a reply streams, so it is the
            // freshest append signal; turn rows only, to ignore TUI noise.
            val sql = if (version2) {
                "SELECT coalesce(max(time_updated),0) FROM session_message " +
                    "WHERE type IN ('user','assistant','compaction','idle');"
            } else {
                "SELECT coalesce(max(m.time_created),0) FROM message m;"
            }
            return runCatching {
                conn.prepareStatement(sql).use { stmt ->
                    stmt.executeQuery().use { rs ->
                        if (rs.next()) rs.getLong(1).takeIf { it > 0 } else null
                    }
                }
            }.getOrNull()
        }
    }

    // ---------- source locations ----------

    private fun homeDir(): File = File(System.getProperty("user.home"))

    private fun claudeDirs(): List<File> = listOf(File(homeDir(), ".claude/projects"))

    private fun codexDir(): File = File(homeDir(), ".codex/sessions")

    private fun geminiDirs(): List<File> = listOf(File(homeDir(), ".gemini/tmp"))

    private fun cursorDirs(): List<File> = listOf(File(homeDir(), ".cursor/projects"))

    private fun openCodeDb(): File? {
        // Serve/launcher instances may inject their store path explicitly.
        val envDb = System.getenv("OPENCODE_DB")?.takeIf { it.isNotBlank() }?.let { File(it) }
        if (envDb?.isFile == true) return envDb
        val xdg = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
        val base = if (xdg != null) File(xdg) else File(homeDir(), ".local/share")
        return File(base, "opencode/opencode.db").takeIf { it.isFile }
    }

    private fun walkFiles(root: File): List<File> {
        if (!root.exists()) return emptyList()
        val out = mutableListOf<File>()
        fun walk(dir: File, depth: Int) {
            if (depth > 6) return
            val children = dir.listFiles() ?: return
            for (child in children) {
                if (child.isDirectory) {
                    walk(child, depth + 1)
                } else if (child.extension.equals("jsonl", true) || child.extension.equals("json", true)) {
                    out.add(child)
                }
            }
        }
        if (root.isFile) out.add(root) else walk(root, 0)
        return out
    }

    // ---------- token extraction ----------

    private val ProcLine = Regex("""^(\d+)\s+(\S+)\s+(\S+)\s+(\S+)\s+(.*)$""")
    private val TimestampRe = Regex(""""timestamp"\s*:\s*"([^"]+)"""")
    private val InputTokensRe = Regex(""""(?:input_tokens|inputTokens)"\s*:\s*(\d+)""")
    private val OutputTokensRe = Regex(""""(?:output_tokens|outputTokens)"\s*:\s*(\d+)""")
    private val CacheReadRe = Regex(""""cache_read_input_tokens"\s*:\s*(\d+)""")
    private val CacheCreationRe = Regex(""""cache_creation_input_tokens"\s*:\s*(\d+)""")
    private val TotalTokensKeyRe = Regex(""""total_tokens"\s*:\s*(\d+)""")
    private val StopReasonRe = Regex(""""stop_reason"\s*:\s*"([^"]+)"""")
    private val MessageRoleRe = Regex(""""role"\s*:\s*"([^"]+)"""")
    private val MessageCompletedRe = Regex(""""time"\s*:\s*\{[^}]*"completed"\s*:""")
    private val FinishRe = Regex(""""finish"\s*:\s*"([^"]+)"""")
    private val CodexTotalRe = Regex(""""total_token_usage"\s*:\s*\{[^}]*"total_tokens"\s*:\s*(\d+)""")

    private fun usageTokens(line: String): Long? {
        val input = InputTokensRe.find(line)?.groupValues?.get(1)?.toLongOrNull()
        val output = OutputTokensRe.find(line)?.groupValues?.get(1)?.toLongOrNull()
        if (input == null && output == null) {
            return TotalTokensKeyRe.find(line)?.groupValues?.get(1)?.toLongOrNull()
        }
        val cacheRead = CacheReadRe.find(line)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val cacheCreation = CacheCreationRe.find(line)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        return (input ?: 0L) + (output ?: 0L) + cacheRead + cacheCreation
    }

    private fun genericTokensIn(text: String): Long? {
        var sum = 0L
        var found = false
        for (re in listOf(InputTokensRe, OutputTokensRe, CacheReadRe, CacheCreationRe)) {
            for (m in re.findAll(text)) {
                sum += m.groupValues[1].toLongOrNull() ?: 0L
                found = true
            }
        }
        return if (found) sum else null
    }

    private fun codexTotalTokens(line: String): Long? =
        CodexTotalRe.find(line)?.groupValues?.get(1)?.toLongOrNull()

    private fun lineTimestampMillis(line: String): Long? {
        val raw = TimestampRe.find(line)?.groupValues?.get(1) ?: return null
        return runCatching { Instant.parse(raw).toEpochMilli() }.getOrNull()
    }

    private fun todayStamp(): String = LocalDate.now().toString()

    private fun dateStamp(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate().toString()
}

/**
 * Raises the "agent finished" island notice (outside the poll loop): the
 * pill itself banners the finish with the agent's mark, so no OS toast is
 * posted — a toast would only mirror back through usernoted as a second,
 * generic banner. The sound preference still plays its cue.
 */
internal object AiAgentNotifier {

    fun notifyDone(snap: AiAgentSnapshot, sound: Boolean, episodeMs: Long) {
        val detail = buildString {
            append("ran ${formatElapsed(episodeMs)}")
            if (snap.tokensToday > 0) append(" · ${formatTokenCount(snap.tokensToday)} tokens today")
        }
        com.starkdroid.quicknotch.media.IslandNotices.publish(
            com.starkdroid.quicknotch.media.IslandNotice(
                id = System.nanoTime(),
                appLabel = snap.name,
                body = detail,
                agentKind = snap.kind,
                receivedAtMillis = System.currentTimeMillis()
            )
        )
        if (sound) playCue()
    }

    private fun playCue() {
        runCatching {
            when {
                HostPlatform.isMac -> ProcessBuilder(
                    "afplay", "/System/Library/Sounds/Glass.aiff"
                ).redirectErrorStream(true).start().waitFor(5, TimeUnit.SECONDS)
                HostPlatform.isWindows -> ProcessBuilder(
                    "powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass",
                    "-Command",
                    "[System.Media.SystemSounds]::Exclamation.Play()"
                ).redirectErrorStream(true).start().waitFor(5, TimeUnit.SECONDS)
                else -> Unit
            }
        }
    }
}

/** Compact token counts: 950, 12K, 1.2M. */
internal fun formatTokenCount(tokens: Long): String = when {
    tokens < 1_000 -> tokens.toString()
    tokens < 1_000_000 -> "${tokens / 1000}.${(tokens % 1000) / 100}K".replace(".0K", "K")
    else -> "${tokens / 1_000_000}.${(tokens % 1_000_000) / 100_000}M".replace(".0M", "M")
}

/** Compact durations: "45s", "12m", "2h 05m", "3d 4h". */
internal fun formatElapsed(ms: Long): String {
    val totalMin = ms / 60_000L
    val days = totalMin / (24 * 60)
    val hours = (totalMin / 60) % 24
    val mins = totalMin % 60
    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${mins.toString().padStart(2, '0')}m"
        totalMin > 0 -> "${totalMin}m"
        else -> "${ms / 1000}s"
    }
}
