package com.starkdroid.quicknotch.model

import androidx.compose.runtime.Immutable
import com.starkdroid.quicknotch.weather.WeatherPlace
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class NotchStyle(
    val edgeGapDp: Int,
    val capsule: Boolean
) {
    @SerialName("DYNAMIC_ISLAND")
    NOTCH(0, false),

    FLOATING_PILL(14, true),

    DRAG_HANDLE(10, true)
}

@Serializable
enum class NotchSurface {
    SOLID,

    @SerialName("BLUR")
    TRANSLUCENT,

    @SerialName("SYSTEM_ACCENT")
    SYSTEM_ACCENT
}

@Serializable
enum class WaveformTint {
    ALBUM_ART,

    WHITE
}

@Serializable
enum class VisualiserStyle {
    WAVEFORM,

    BARS
}

@Immutable
@Serializable
data class WidgetsConfig(
    val pinnedAppsEnabled: Boolean = true,
    val nowPlayingEnabled: Boolean = true,
    val showCollapsedVolume: Boolean = true,
    val showCollapsedBattery: Boolean = true,
    val showCollapsedDeviceBattery: Boolean = true,
    val showCollapsedNotifications: Boolean = true,
    val showCollapsedWaveform: Boolean = true,
    val showCollapsedWeather: Boolean = true,
    val showCollapsedCalendar: Boolean = true,
    val showCollapsedAiAgent: Boolean = true,
    val showCalendar: Boolean = false,
    val showWeather: Boolean = true,
    val showSystem: Boolean = true,
    val showSystemCpu: Boolean = true,
    val showSystemGpu: Boolean = true,
    val showSystemRam: Boolean = true,
    val showSystemStorage: Boolean = true,
    val showSystemDown: Boolean = true,
    val showSystemUp: Boolean = true,
    val showSystemPing: Boolean = true,
    val showSystemBattery: Boolean = true,
    val weatherPlace: WeatherPlace? = null,
    val weatherFahrenheit: Boolean = false,
    val waveformTint: WaveformTint = WaveformTint.ALBUM_ART,
    val visualiserStyle: VisualiserStyle = VisualiserStyle.WAVEFORM,
    val showProgressBorder: Boolean = true,
    val waveformHidesTitle: Boolean = false,
    val showGameHud: Boolean = true,
    val gameMetrics: GameMetrics = GameMetrics(),
    val showAiAgents: Boolean = true,
    val showNotificationBanners: Boolean = true,
    val aiNotifyOnDone: Boolean = true,
    val aiNotifySound: Boolean = true,
    val aiTokenSoftCap: Long = 1_000_000L,
    val disabledAiAgents: List<String> = emptyList(),
    val customAiAgents: List<CustomAiAgent> = emptyList()
) {
    val anySystemElementVisible: Boolean
        get() = listOf(
            showSystemCpu, showSystemGpu, showSystemRam, showSystemStorage,
            showSystemDown, showSystemUp, showSystemPing
        ).any { it }
}

@Immutable
@Serializable
data class CustomAiAgent(
    val id: String,
    val name: String,
    val processMatch: String,
    val transcriptDir: String = "",
    val creditsCommand: String = ""
)

@Immutable
@Serializable
data class GameMetrics(
    val fps: Boolean = true,
    val cpu: Boolean = true,
    val gpu: Boolean = true,
    val ping: Boolean = true,
    val net: Boolean = true
) {
    val any: Boolean
        get() = fps || cpu || gpu || ping || net

    val needsSystem: Boolean
        get() = cpu || gpu || ping || net
}

@Serializable
enum class ClockDateFormat(val pattern: String) {
    DD_MMM("d MMM"),
    MMM_DD("MMM d"),
    EEE_DD_MMM("EEE, d MMM"),
    DD_MM_YY("dd/MM/yy"),
    MM_DD_YY("MM/dd/yy"),
    YYYY_MM_DD("yyyy-MM-dd")
}

@Immutable
@Serializable
data class NotchConfig(
    val style: NotchStyle = NotchStyle.NOTCH,

    val onboardingDone: Boolean = false,
    val surface: NotchSurface = NotchSurface.SOLID,
    val transparentInGame: Boolean = false,
    val blurRadius: Int = 40,
    val blurTint: Boolean = false,
    val widgets: WidgetsConfig = WidgetsConfig(),
    val dockScaleFactor: Float = 1.35f,
    val baseIconSizeDp: Int = 38,
    @SerialName("collapsedPillHeightDp")
    val quickViewHeightDp: Int = 30,
    val autoStartOnBoot: Boolean = false,
    val alwaysOnTop: Boolean = true,
    val showTooltips: Boolean = true,
    val hideOnAppLaunch: Boolean = false,
    val collapseDelayMs: Long = 400L,
    // Idle clock in the quickview: replaces the idle dots whenever either
    // piece is on. Old config files load fine (missing fields take these
    // defaults via kotlinx.serialization).
    val clockDate: Boolean = true,
    val clockTime: Boolean = true,
    val clock24Hour: Boolean = false,
    val clockDateFormat: ClockDateFormat = ClockDateFormat.DD_MMM,
    val themeDark: Boolean = true,
    val useSystemAccent: Boolean = false
) {
    val gameHudEnabled: Boolean
        get() = widgets.showGameHud && widgets.gameMetrics.any
}
