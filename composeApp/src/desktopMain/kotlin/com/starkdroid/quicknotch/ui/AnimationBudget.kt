package com.starkdroid.quicknotch.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import com.starkdroid.quicknotch.datasource.AppLog
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.system.SystemMetrics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The frame budget for the continuous, decorative animations (vinyl, marquee,
 * faux waveform, shimmer). Springs and layout animations are driven by Compose
 * at display rate; these loops are deliberately `delay`-ticks because a
 * frame-clock subscription keeps the whole overlay at display rate forever.
 *
 * On AC the budget is 60 fps while the CPU has headroom, and drops to the old
 * 30 fps when the machine is busy. On battery it stays at 30 unless the CPU is
 * genuinely quiet. The thresholds have hysteresis so a load hovering at the
 * line cannot flap between rates, and every failure path (no battery probe, no
 * CPU sample) falls back to the safe 30/AC-or-battery choice rather than a
 * stutter. A 30 fps tick is the floor: the loops never become sluggish.
 */
internal object AnimationBudget {

    private const val HighFps = 60
    private const val LowFps = 30

    /** AC: drop to 30 above this CPU percentage; resume at [AcResume]. */
    private const val AcHighLoad = 78
    private const val AcResume = 65

    /** Battery: only 60 fps while genuinely quiet; resume at [BatteryResume]. */
    private const val BatteryHighLoad = 38
    private const val BatteryResume = 26

    private const val TickMs = 2_000L

    private val _stepMillis = MutableStateFlow(1_000L / LowFps)
    val stepMillis: StateFlow<Long> = _stepMillis.asStateFlow()

    private var scope: CoroutineScope? = null

    /** Hysteresis state; starts slow until the first sample says otherwise. */
    private var fast = false
    private var lastLoggedFps = LowFps

    fun start() {
        stop()
        val active = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope = active
        active.launch {
            while (isActive) {
                _stepMillis.value = chooseStepMillis()
                delay(TickMs)
            }
        }
    }

    fun stop() {
        scope?.cancel()
        scope = null
    }

    private fun chooseStepMillis(): Long {
        val battery = SystemBattery.state.value
        val onAc = !SystemBattery.hasBattery.value || battery?.onAc == true
        val cpu = SystemMetrics.state.value?.cpuPercent
        val high = if (onAc) AcHighLoad else BatteryHighLoad
        val resume = if (onAc) AcResume else BatteryResume
        val fps = when {
            cpu == null -> {
                fast = onAc
                if (onAc) HighFps else LowFps
            }
            fast && cpu >= high -> {
                fast = false
                LowFps
            }
            !fast && cpu <= resume -> {
                fast = true
                HighFps
            }
            fast -> HighFps
            else -> LowFps
        }
        if (fps != lastLoggedFps) {
            lastLoggedFps = fps
            AppLog.line("animation budget: $fps fps")
        }
        return 1_000L / fps
    }
}

/** The current [AnimationBudget] tick, read inside a coroutine loop. */
@Composable
internal fun rememberAnimationStep(): State<Long> = AnimationBudget.stepMillis.collectAsState()
