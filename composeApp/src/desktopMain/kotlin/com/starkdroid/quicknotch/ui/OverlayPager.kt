package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Pager state shared with the Windows AWT wheel listener, which runs on
 * the render thread. One gesture flips one page and swallows momentum
 * until gestureGapNs.
 *
 * At the first/last page the wheel is not simply swallowed: it nudges an
 * [overscroll] offset that springs back, so the edge reads as a rubber band
 * rather than a dead stop.
 */
internal class OverlayPager(
    /** Scroll pixels required to flip one page. */
    val stepPx: Float,
    private val scope: CoroutineScope,
    /** Largest rubber-band displacement, in pixels. */
    private val maxOverscrollPx: Float
) {

    /** Index of the page currently on screen; clamped when the page set shrinks. */
    val pageIndex = mutableIntStateOf(0)

    /** Holds Compose's `showDock` so wheel input can be gated on it outside composition. */
    val dockVisible = mutableStateOf(false)

    /** Rubber-band displacement in pixels; read in the page layer lambda. */
    private val overscrollAnim = Animatable(0f)
    val overscroll: State<Float> = overscrollAnim.asState()

    private var scrollAccum = 0f
    private var settleJob: Job? = null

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
     * and swallows the tail. At an edge the delta becomes a damped rubber band.
     */
    fun consumeWheel(deltaPx: Float) {
        if (!dockVisible.value || pageCount <= 1 || deltaPx == 0f) return
        val now = System.nanoTime()
        if (now - lastEventNanos > gestureGapNs) {
            burstFlipped = false
            scrollAccum = 0f
        }
        lastEventNanos = now
        if (burstFlipped) return

        val atStart = pageIndex.value == 0 && deltaPx < 0f
        val atEnd = pageIndex.value == pageCount - 1 && deltaPx > 0f
        if (atStart || atEnd) {
            settleJob?.cancel()
            settleJob = scope.launch {
                val target = (overscrollAnim.value + deltaPx * OverscrollDamping)
                    .coerceIn(-maxOverscrollPx, maxOverscrollPx)
                overscrollAnim.snapTo(target)
                delay(OverscrollSettleDelayMs)
                overscrollAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 260f)
                )
            }
        } else {
            scrollAccum += deltaPx
            if (abs(scrollAccum) >= stepPx) flipOnce()
        }
    }

    private fun flipOnce() {
        val step = if (scrollAccum > 0) 1 else -1
        val next = (pageIndex.value + step).coerceIn(0, pageCount - 1)
        scrollAccum = 0f
        if (next != pageIndex.value) {
            pageIndex.value = next
            snapOverscrollHome()
            burstFlipped = true
        }
    }

    /** Resets accumulated wheel travel, e.g. after a page change via UI. */
    fun resetAccum() {
        scrollAccum = 0f
        burstFlipped = false
        snapOverscrollHome()
    }

    private fun snapOverscrollHome() {
        settleJob?.cancel()
        settleJob = scope.launch { overscrollAnim.snapTo(0f) }
    }

    private companion object {
        const val OverscrollDamping = 0.28f
        const val OverscrollSettleDelayMs = 90L
    }
}
