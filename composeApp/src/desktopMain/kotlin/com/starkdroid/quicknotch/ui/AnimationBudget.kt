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

internal object AnimationBudget {

    private const val HighFps = 60
    private const val LowFps = 30

    private const val AcHighLoad = 78
    private const val AcResume = 65

    private const val BatteryHighLoad = 38
    private const val BatteryResume = 26

    private const val TickMs = 2_000L

    private val _stepMillis = MutableStateFlow(1_000L / LowFps)
    val stepMillis: StateFlow<Long> = _stepMillis.asStateFlow()

    private var scope: CoroutineScope? = null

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

@Composable
internal fun rememberAnimationStep(): State<Long> = AnimationBudget.stepMillis.collectAsState()
