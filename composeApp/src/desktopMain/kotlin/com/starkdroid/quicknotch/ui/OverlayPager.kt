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

internal class OverlayPager(
    val stepPx: Float,
    private val scope: CoroutineScope,
    private val shakePx: Float
) {

    val pageIndex = mutableIntStateOf(0)

    val dockVisible = mutableStateOf(false)

    private val shakeAnim = Animatable(0f)
    val shake: State<Float> = shakeAnim.asState()

    private var scrollAccum = 0f
    private var shakeJob: Job? = null
    private var lastShakeNanos = 0L

    private val gestureGapNs = 40_000_000L
    private var lastEventNanos = 0L
    private var burstFlipped = false

    var pageCount: Int = 1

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
                    shakePx at 90
                    -shakePx * 0.45f at 190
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
        const val ShakeDurationMs = 280
        const val ShakeCooldownNs = 1_000_000_000L
    }
}
