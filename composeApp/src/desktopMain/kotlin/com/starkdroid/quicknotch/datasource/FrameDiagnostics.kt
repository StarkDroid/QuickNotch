package com.starkdroid.quicknotch.datasource

import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt

/**
 * Opt-in frame pacing telemetry for the overlay.
 *
 * Enable it with `-Dquicknotch.diagnostics=true`, `QUICKNOTCH_DIAGNOSTICS=1`,
 * or a `diagnostics` file in the config dir. Reports land in `quicknotch.log`
 * while the island is visible; the passthrough counters show whether the
 * native region is still being re-applied when the island is idle.
 */
internal object FrameDiagnostics {
    private const val Capacity = 240
    private const val HitchNanos = 25_000_000L

    val enabled: Boolean by lazy {
        val property = System.getProperty("quicknotch.diagnostics")
        val env = System.getenv("QUICKNOTCH_DIAGNOSTICS")
        property?.equals("true", ignoreCase = true) == true ||
            env?.equals("1") == true ||
            env?.equals("true", ignoreCase = true) == true ||
            AppPaths.configDir.resolve("diagnostics").isFile
    }

    private val intervals = LongArray(Capacity)
    private var cursor = 0
    private var samples = 0
    private var lastFrameNanos = 0L
    private var hitches = 0

    private val regionApplies = AtomicLong()
    private val rectChanges = AtomicLong()
    private val hitTests = AtomicLong()
    private val transparentHits = AtomicLong()
    private var reportedApplies = 0L
    private var reportedChanges = 0L
    private var reportedHitTests = 0L
    private var reportedTransparentHits = 0L

    @Synchronized
    fun record(frameNanos: Long) {
        if (!enabled) return
        val previous = lastFrameNanos
        lastFrameNanos = frameNanos
        if (previous == 0L) return
        val delta = (frameNanos - previous).coerceAtLeast(0L)
        intervals[cursor] = delta
        cursor = (cursor + 1) % Capacity
        if (samples < Capacity) samples++
        if (delta >= HitchNanos) hitches++
    }

    /** A pause between sampling bursts is not a rendered frame. */
    @Synchronized
    fun beginBurst() {
        lastFrameNanos = 0L
    }

    fun onRegionApplied() {
        if (enabled) regionApplies.incrementAndGet()
    }

    fun onRectChanged() {
        if (enabled) rectChanges.incrementAndGet()
    }

    fun onHitTest() {
        if (enabled) hitTests.incrementAndGet()
    }

    fun onHitTestTransparent() {
        if (enabled) transparentHits.incrementAndGet()
    }

    @Synchronized
    fun logNow(label: String) {
        if (!enabled || samples == 0) return
        val ordered = LongArray(samples) { offset ->
            intervals[(cursor - 1 - offset + Capacity) % Capacity]
        }
        ordered.sort()
        val applies = regionApplies.get()
        val changes = rectChanges.get()
        val hits = hitTests.get()
        val transparent = transparentHits.get()
        AppLog.line(
            "$label frames: p50=${millis(percentile(ordered, 0.50))}ms " +
                "p95=${millis(percentile(ordered, 0.95))}ms " +
                "max=${millis(ordered.last())}ms " +
                "hitches=$hitches/$samples " +
                "renderer=${RendererInfo.label.value} " +
                "passthrough=${changes - reportedChanges} moves/" +
                "${applies - reportedApplies} blur regions/" +
                "${hits - reportedHitTests} hit-tests " +
                "(${transparent - reportedTransparentHits} transparent)"
        )
        reportedApplies = applies
        reportedChanges = changes
        reportedHitTests = hits
        reportedTransparentHits = transparent
        samples = 0
        cursor = 0
        hitches = 0
        lastFrameNanos = 0L
    }

    /** A quiet interval still proves the idle overlay is not doing input work. */
    @Synchronized
    fun logPassthrough() {
        if (!enabled) return
        val applies = regionApplies.get()
        val changes = rectChanges.get()
        val hits = hitTests.get()
        val transparent = transparentHits.get()
        AppLog.line(
            "passthrough: ${changes - reportedChanges} moves, " +
                "${applies - reportedApplies} blur region updates, " +
                "${hits - reportedHitTests} hit-tests " +
                "(${transparent - reportedTransparentHits} transparent)"
        )
        reportedApplies = applies
        reportedChanges = changes
        reportedHitTests = hits
        reportedTransparentHits = transparent
    }

    private fun percentile(sorted: LongArray, fraction: Double): Long =
        sorted[((sorted.size - 1) * fraction).roundToInt().coerceIn(0, sorted.lastIndex)]

    private fun millis(nanos: Long): String =
        String.format(Locale.ROOT, "%.1f", nanos / 1_000_000.0)
}
