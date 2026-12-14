package com.starkdroid.quicknotch.media

import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

internal class WindowsSmtcController : MediaControllerBase() {

    override val supportsSeek = true

    @Volatile
    private var script: File? = null

    private var statusId = ""
    private var statusHaveArt = "0"

    private val seekGate = Any()
    private var pendingSeekMs: Long? = null
    private var seekRunning = false

    private var lastUnitNanos = 0L

    override fun start() {
        val ps1 = NativeResources.extract("windows/smtc.ps1", ".ps1")
        if (ps1 == null) return
        script = ps1

        ioScope.launch {
            while (isActive) {
                val json = runCatching { invoke(statusArguments()) }.getOrNull()
                if (!json.isNullOrBlank()) publish(json)
                val current = session.value
                if (current != null) {
                    statusHaveArt = when {
                        current.artwork != null -> "1"
                        statusId == current.contentId -> "2"
                        else -> "0"
                    }
                    statusId = current.contentId
                } else {
                    statusId = ""
                    statusHaveArt = "0"
                }
                val pollDelayMs = when (current?.state) {
                    PlaybackState.PLAYING -> PollPlayingMs
                    PlaybackState.PAUSED -> PollPausedMs
                    else -> PollIdleMs
                }
                kotlinx.coroutines.delay(pollDelayMs)
            }
        }
    }

    private fun statusArguments(): List<String> =
        listOf("status", statusId, statusHaveArt)

    override fun playPause() = invokeUnit(listOf("toggle"))
    override fun next() = invokeUnit(listOf("next"))
    override fun previous() = invokeUnit(listOf("previous"))

    override fun seekTo(positionMs: Long) {
        val start = synchronized(seekGate) {
            pendingSeekMs = positionMs
            if (seekRunning) {
                false
            } else {
                seekRunning = true
                true
            }
        }
        if (!start) return
        ioScope.launch {
            try {
                while (isActive) {
                    val next = synchronized(seekGate) {
                        val pending = pendingSeekMs
                        pendingSeekMs = null
                        if (pending == null) seekRunning = false
                        pending
                    } ?: break
                    runCatching { invoke(listOf("seek $next")) }
                }
            } finally {
                synchronized(seekGate) { seekRunning = false }
            }
        }
    }

    private fun invokeUnit(arguments: List<String>) {
        val now = System.nanoTime()
        val allowed = synchronized(seekGate) {
            if (now - lastUnitNanos < UnitMinIntervalNanos) {
                false
            } else {
                lastUnitNanos = now
                true
            }
        }
        if (!allowed) return
        ioScope.launch { runCatching { invoke(arguments) } }
    }

    private fun invoke(arguments: List<String>): String? {
        val file = script ?: return null
        val command = buildList {
            add("powershell.exe")
            add("-NoProfile"); add("-NonInteractive"); add("-ExecutionPolicy"); add("Bypass")
            add("-File"); add(file.absolutePath)
            addAll(arguments)
        }
        val process = ProcessBuilder(command).redirectErrorStream(true).start()
        val read = reader.submit(Callable {
            process.inputStream.bufferedReader().use { it.readText() }
        })
        val output = runCatching { read.get(BRIDGE_TIMEOUT_MS, TimeUnit.MILLISECONDS) }.getOrNull()
        if (output == null) {
            process.destroyForcibly()
        }
        runCatching { process.waitFor(1, TimeUnit.SECONDS) }
        return output?.lineSequence()?.firstOrNull { it.startsWith("{") }
    }

    companion object {
        private const val BRIDGE_TIMEOUT_MS = 4_000L

        private const val UnitMinIntervalNanos = 300_000_000L

        private const val PollPlayingMs = 1_000L
        private const val PollPausedMs = 2_500L
        private const val PollIdleMs = 5_000L

        private val reader = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "quicknotch-smtc-io").apply { isDaemon = true }
        }
    }
}
