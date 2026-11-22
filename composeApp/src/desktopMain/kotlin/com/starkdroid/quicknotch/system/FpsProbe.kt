package com.starkdroid.quicknotch.system

import com.starkdroid.quicknotch.datasource.AppLog
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.media.NativeResources
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

/**
 * FPS from PresentMon on Windows, one 2 s capture every 6 s. macOS and
 * an install without the binary get no FPS cell rather than a made-up
 * number.
 */
object FpsProbe {

    private const val CaptureSeconds = 2
    private const val CaptureTimeoutMs = 6_000L
    private const val PauseBetweenCapturesMs = 4_000L

    private val _fps = MutableStateFlow<Int?>(null)
    val fps: StateFlow<Int?> = _fps.asStateFlow()

    @Volatile
    private var executable: File? = null

    @Volatile
    private var resolved = false

    @Volatile
    private var missingLogged = false

    @Volatile
    private var captureFailureLogged = false

    /** One PresentMon capture at a time; a restarting effect must not race itself. */
    private val captureLock = Mutex()

    /** Resolves the packaged binary once; a missing file is a normal install. */
    private fun executable(): File? {
        if (!resolved) {
            executable = if (HostPlatform.isWindows) {
                NativeResources.extract("windows/PresentMon.exe", ".exe").also { found ->
                    if (found == null && !missingLogged) {
                        missingLogged = true
                        AppLog.line("PresentMon.exe not bundled; gaming HUD runs without FPS")
                    }
                }
            } else {
                null
            }
            resolved = true
        }
        return executable
    }

    /**
     * Samples the session's frame rate until the caller's coroutine is
     * cancelled (a new game, or no game at all). The reading is cleared on the
     * way out so a game exit never leaves a stale number in the HUD.
     */
    suspend fun follow(session: GameSession?) {
        try {
            val pid = session?.pid
            val exe = if (pid != null) executable() else null
            if (pid == null || exe == null) return
            while (currentCoroutineContext().isActive) {
                captureLock.withLock { capture(exe, pid) }?.let { _fps.value = it }
                delay(PauseBetweenCapturesMs)
            }
        } finally {
            _fps.value = null
        }
    }

    private fun capture(exe: File, pid: Int): Int? = readWith(exe, pid)

    private fun readWith(exe: File, pid: Int): Int? {
        // The bundled/tested PresentMon is 2.6.0, which uses the double-dash
        // options. Do not retry with the 1.x single-dash spelling on "no
        // frames": a valid CSV with no frames means the game is not presenting,
        // and an alternate run could capture every process and show a bogus FPS.
        val p = "--"
        // Redirect to a file, not a pipe: a 2 s capture at a high frame rate
        // easily exceeds the pipe buffer, and SystemMetrics.runProcess reads
        // stdout only after waitFor — PresentMon would block on write and the
        // capture would time out with no FPS. The file also keeps the stderr
        // diagnostic when PresentMon refuses the session.
        val outputFile = runCatching {
            File.createTempFile("quicknotch-presentmon-", ".csv")
        }.getOrNull() ?: return null
        return try {
            val process = runCatching {
                ProcessBuilder(
                    exe.absolutePath,
                    "${p}process_id", pid.toString(),
                    "${p}output_stdout",
                    "${p}stop_existing_session",
                    "${p}timed", CaptureSeconds.toString(),
                    "${p}terminate_after_timed"
                ).redirectErrorStream(true).redirectOutput(outputFile).start()
            }.getOrNull()
            if (process == null) {
                null
            } else {
                val finished = process.waitFor(CaptureTimeoutMs, TimeUnit.MILLISECONDS)
                if (!finished) {
                    process.destroyForcibly()
                    process.waitFor(2, TimeUnit.SECONDS)
                }
                if (!finished) {
                    null
                } else {
                    val output = readCapture(outputFile)
                    averageFps(output).also { fps ->
                        if (fps != null) {
                            captureFailureLogged = false
                        } else if (!captureFailureLogged) {
                            logCaptureFailure(pid, output, outputFile)
                        }
                    }
                }
            }
        } finally {
            outputFile.delete()
        }
    }

    /**
     * PresentMon writes UTF-16LE on Windows (BOM FF FE); older builds may
     * write UTF-8. `File.readText()` defaults to UTF-8 and turns every ASCII
     * character into a NUL-separated pair, so the header search never finds
     * `MsBetweenPresents`. Decode by BOM instead.
     */
    private fun readCapture(file: File): String {
        val bytes = file.readBytes()
        return when {
            bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() ->
                String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
            bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() ->
                String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
            bytes.size >= 3 && bytes[0] == 0xEF.toByte() &&
                bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte() ->
                String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
            else -> String(bytes, Charsets.UTF_8)
        }
    }

    /** One diagnostic per failure run; the next success re-arms it. */
    private fun logCaptureFailure(pid: Int, output: String, outputFile: File) {
        captureFailureLogged = true
        runCatching {
            outputFile.copyTo(
                File(System.getProperty("java.io.tmpdir"), "quicknotch-fps-debug.csv"),
                overwrite = true
            )
        }
        val header = output.lineSequence()
            .firstOrNull { it.contains("msBetweenPresents", ignoreCase = true) }
            .orEmpty()
        val column = header.split(',').indexOfFirst {
            it.trim().equals("msBetweenPresents", ignoreCase = true)
        }
        val rows = output.lineSequence().count { it.contains(',') }
        AppLog.line(
            "FPS capture returned no frames (pid=$pid, ${output.length} bytes, " +
                "column=$column, rows=$rows, header=${header.take(160)}, " +
                "first=${output.take(300).replace('\n', ' ')})"
        )
    }

    /**
     * Header-driven CSV parse: msBetweenPresents is the same in 1.x and 2.x;
     * non-positive rows are skipped.
     */
    internal fun averageFps(csv: String): Int? {
        // PresentMon writes a UTF-8 BOM on stdout, and a warning line can
        // precede the header; find the real header by its column name instead
        // of assuming the first comma-bearing line is it.
        val lines = csv.lineSequence()
            .map { it.removePrefix("\uFEFF") }
            .filter { it.isNotBlank() }
            .toList()
        val header = lines.firstOrNull { it.contains("msBetweenPresents", ignoreCase = true) }
        val frameColumn = header?.split(',')?.indexOfFirst {
            it.trim().equals("msBetweenPresents", ignoreCase = true)
        } ?: -1
        val frameTimes = if (frameColumn >= 0) {
            lines.dropWhile { it != header }.drop(1).mapNotNull { row ->
                row.split(',').getOrNull(frameColumn)?.trim()?.toDoubleOrNull()
            }.filter { it > 0.0 && it < 10_000.0 }
        } else {
            emptyList()
        }
        // Two rows minimum: one frame time is a point, not a rate.
        val mean = if (frameTimes.size >= 2) frameTimes.average() else null
        return mean?.takeIf { it > 0.0 }?.let { (1_000.0 / it).roundToInt().coerceIn(1, 1_000) }
    }
}
