package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Pager state shared with the Windows AWT wheel listener, which runs on
 * the render thread. One gesture flips one page and swallows momentum
 * until gestureGapNs.
 *
 * At the first/last page a further scroll is denied with a short sideways
 * shake of the island ([shake]) — a nod that says there is nowhere further
 * to go. This replaces the old rubber-band overscroll, which read as the
 * page stuck half-scrolled while it slowly settled back.
 */
internal class OverlayPager(
    /** Scroll pixels required to flip one page. */
    val stepPx: Float,
    private val scope: CoroutineScope,
    /** Peak sideways displacement of the denial shake, in pixels. */
    private val shakePx: Float
) {

    /** Index of the page currently on screen; clamped when the page set shrinks. */
    val pageIndex = mutableIntStateOf(0)

    /** Holds Compose's `showDock` so wheel input can be gated on it outside composition. */
    val dockVisible = mutableStateOf(false)

    /** Sideways denial-shake offset in pixels; read by the island layer. */
    private val shakeAnim = Animatable(0f)
    val shake: State<Float> = shakeAnim.asState()

    private var scrollAccum = 0f
    private var shakeJob: Job? = null
    private var lastShakeNanos = 0L

    /**
     * Quiet gap after which the previous burst is over and the next swipe
     * (or wheel notch stream) can take effect.
     */
    private val gestureGapNs = 40_000_000L
    private var lastEventNanos = 0L
    private var burstFlipped = false

    /** Current number of widget pages (Apps, Music, …). Synced by the overlay. */
    var pageCount: Int = 1

    /**
     * Accumulates wheel deltas; one step flips one page, then locks the burst
     * and swallows the tail. At an edge the delta triggers the denial shake.
     */
    fun consumeWheel(deltaPx: Float) {
        if (!dockVisible.value || deltaPx == 0f) return
        val now = System.nanoTime()
        if (now - lastEventNanos > gestureGapNs) {
            burstFlipped = false
            scrollAccum = 0f
        }
        lastEventNanos = now
        if (burstFlipped) return

        val atStart = pageIndex.value == 0 && deltaPx < 0f
        val atEnd = pageIndex.value == pageCount - 1 && deltaPx > 0f
        if (pageCount <= 1 || atStart || atEnd) {
            denyScroll()
        } else {
            scrollAccum += deltaPx
            if (abs(scrollAccum) >= stepPx) flipOnce()
        }
    }

    /**
     * One prominent sideways shake per gesture, and at most one per second:
     * edge scrolls arriving while it runs or within the cooldown (trackpad
     * momentum tails) are swallowed instead of retriggering it endlessly.
     */
    private fun denyScroll() {
        val now = System.nanoTime()
        if (shakeJob?.isActive == true || now - lastShakeNanos < ShakeCooldownNs) return
        lastShakeNanos = now
        shakeJob = scope.launch {
            shakeAnim.snapTo(0f)
            shakeAnim.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = ShakeDurationMs
                    0f at 0
                    shakePx at 50
                    -shakePx * 0.35f at 100
                    0f at ShakeDurationMs
                }
            )
        }
    }

    private fun flipOnce() {
        val step = if (scrollAccum > 0) 1 else -1
        val next = (pageIndex.value + step).coerceIn(0, pageCount - 1)
        scrollAccum = 0f
        if (next != pageIndex.value) {
            pageIndex.value = next
            stopShake()
            burstFlipped = true
        }
    }

    /** Resets accumulated wheel travel, e.g. after a page change via UI. */
    fun resetAccum() {
        scrollAccum = 0f
        burstFlipped = false
        stopShake()
    }

    private fun stopShake() {
        shakeJob?.cancel()
        shakeJob = scope.launch { shakeAnim.snapTo(0f) }
    }

    private companion object {
        const val ShakeDurationMs = 150
        const val ShakeCooldownNs = 1_000_000_000L
    }
}
