package com.starkdroid.quicknotch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.starkdroid.quicknotch.ui.OnboardingScreen
import com.starkdroid.quicknotch.calendar.GoogleCalendar
import com.starkdroid.quicknotch.calendar.CalendarState
import com.starkdroid.quicknotch.calendar.calendarUpcomingCount
import com.starkdroid.quicknotch.datasource.AppPaths
import com.starkdroid.quicknotch.datasource.AppLog
import com.starkdroid.quicknotch.datasource.AppUpdates
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.datasource.StartupManager
import com.starkdroid.quicknotch.datasource.UpdateState
import com.starkdroid.quicknotch.datasource.MacDockPresence
import com.starkdroid.quicknotch.datasource.MacOverlayWindowPolicy
import com.starkdroid.quicknotch.datasource.ProjectLinks
import com.starkdroid.quicknotch.datasource.RendererInfo
import com.starkdroid.quicknotch.datasource.SystemAccent
import com.starkdroid.quicknotch.datasource.WindowPassthrough
import com.starkdroid.quicknotch.datasource.WindowsOverlayWindowPolicy
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.app_name
import com.starkdroid.quicknotch.generated.resources.menu_always_on_top
import com.starkdroid.quicknotch.generated.resources.menu_always_on_top_checked
import com.starkdroid.quicknotch.generated.resources.menu_hide_notch
import com.starkdroid.quicknotch.generated.resources.menu_quit
import com.starkdroid.quicknotch.generated.resources.menu_settings
import com.starkdroid.quicknotch.generated.resources.menu_support
import com.starkdroid.quicknotch.generated.resources.menu_show_notch
import com.starkdroid.quicknotch.generated.resources.menu_update_available
import com.starkdroid.quicknotch.generated.resources.onboarding_window_title
import com.starkdroid.quicknotch.generated.resources.reset_defaults
import com.starkdroid.quicknotch.generated.resources.settings_window_title
import com.starkdroid.quicknotch.media.AudioBattery
import com.starkdroid.quicknotch.media.MediaController
import com.starkdroid.quicknotch.media.MediaControllerFactory
import com.starkdroid.quicknotch.media.NativeResources
import com.starkdroid.quicknotch.media.NotificationCount
import com.starkdroid.quicknotch.weather.Weather
import com.starkdroid.quicknotch.weather.WeatherState
import com.starkdroid.quicknotch.media.SystemVolume
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.NotchSurface
import com.starkdroid.quicknotch.system.FpsProbe
import com.starkdroid.quicknotch.system.GameDetector
import com.starkdroid.quicknotch.system.SystemMetrics
import com.starkdroid.quicknotch.theme.QuickNotchTheme
import com.starkdroid.quicknotch.theme.applyThemePreferences
import com.starkdroid.quicknotch.ui.AnimationBudget
import com.starkdroid.quicknotch.ui.FloatingNotchOverlay
import com.starkdroid.quicknotch.ui.OverlayPager
import com.starkdroid.quicknotch.ui.SettingsScreen
import com.starkdroid.quicknotch.ui.SystemAccentPollMs
import com.starkdroid.quicknotch.ui.computeNotchMetrics
import com.starkdroid.quicknotch.ui.systemPageReady
import com.starkdroid.quicknotch.ui.isMusicLive
import com.starkdroid.quicknotch.ui.overlayScreenLocation
import com.starkdroid.quicknotch.ui.quickViewIndicatorSlots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.awt.Toolkit
import java.awt.event.MouseWheelListener
import java.io.RandomAccessFile
import java.nio.channels.FileChannel
import java.time.Instant
import java.util.concurrent.TimeUnit
import java.awt.event.WindowEvent
import java.awt.event.WindowFocusListener
import java.awt.image.BufferedImage
import kotlin.math.abs
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private var instanceLockChannel: FileChannel? = null

private const val LockAttempts = 8
private const val RetryLockMs = 200L
private const val StopTimeoutMs = 3_000L
private const val StartTimeSlackMs = 1_000L

internal fun isDevRun(): Boolean = System.getenv("QUICKNOTCH_DEV_RUN") == "1"

private data class LockOwner(val pid: Long, val startedAt: Long)

private fun readLockOwner(): LockOwner? = try {
    val parts = AppPaths.configDir.resolve("instance.owner").readText().trim().split('|')
    if (parts.size < 2) null else LockOwner(parts[0].toLong(), parts[1].toLong())
} catch (_: Exception) {
    null
}

private fun writeLockOwner() {
    val self = ProcessHandle.current()
    val startedAt = self.info().startInstant().orElse(Instant.EPOCH).toEpochMilli()
    runCatching {
        AppPaths.configDir.resolve("instance.owner").writeText("${self.pid()}|$startedAt")
    }
}

private fun replacePreviousRun(): Boolean {
    val owner = readLockOwner()
    val previous = owner?.let { ProcessHandle.of(it.pid).orElse(null) }
    val startedAt = previous?.info()?.startInstant()?.orElse(null)?.toEpochMilli()
    var replaced = false
    if (owner != null && previous != null && startedAt != null) {
        if (abs(startedAt - owner.startedAt) <= StartTimeSlackMs) {
            AppLog.line("instance: replacing the previous run (pid ${owner.pid})")
            previous.destroy()
            runCatching { previous.onExit().get(StopTimeoutMs, TimeUnit.MILLISECONDS) }
            if (previous.isAlive) previous.destroyForcibly()
            replaced = true
        }
    }
    return replaced
}

private fun takeInstanceLock(): Boolean = try {
    val lockFile = AppPaths.configDir.resolve("instance.lock")
    lockFile.parentFile?.mkdirs()
    var replaced = false
    repeat(LockAttempts) {
        val raf = RandomAccessFile(lockFile, "rw")
        val channel = raf.channel
        try {
            if (channel.tryLock() != null) {
                instanceLockChannel = channel
                writeLockOwner()
                return true
            }
        } catch (_: Exception) {
        }
        channel.close()
        if (!isDevRun()) return false
        if (!replaced) {
            if (!replacePreviousRun()) return false
            replaced = true
        }
        Thread.sleep(RetryLockMs)
    }
    false
} catch (_: Exception) {
    true
}

fun main(args: Array<String>) {
    if (!takeInstanceLock()) {
        System.err.println("QuickNotch: another instance is already running, exiting")
        return
    }
    System.setProperty("apple.awt.application.name", "QuickNotch")
    if (HostPlatform.isMac) {
        System.setProperty("apple.laf.useScreenMenuBar", "true")
        System.setProperty("apple.awt.application.appearance", "system")
        val marker = AppPaths.configDir.resolve("software-render")
        val backend = System.getProperty("skiko.renderApi")?.takeIf { it.isNotBlank() }
            ?: System.getenv("SKIKO_RENDER_API")?.takeIf { it.isNotBlank() }
            ?: (if (marker.exists()) "SOFTWARE" else "METAL")
        System.setProperty("skiko.renderApi", backend)
        println("QuickNotch: skiko render backend = $backend${if (marker.exists()) " (marker file)" else ""}")
        NativeResources.sweepOrphanedBridges()
    }
    val loginItemLaunch = args.contains(StartupManager.LAUNCHED_AT_LOGIN_ARG)

    application {
        val repository = remember { FavoritesRepository() }
        val config by repository.config.collectAsState()
        val favorites by repository.favorites.collectAsState()

        val gameSession by GameDetector.game.collectAsState()
        val gamingActive = HostPlatform.isWindows &&
            gameSession != null &&
            config.gameHudEnabled

        val media = remember { MediaControllerFactory.create() }
        DisposableEffect(Unit) {
            media.start()
            SystemVolume.start()
            AudioBattery.start()
            SystemBattery.start()
            SystemMetrics.start()
            AnimationBudget.start()
            if (HostPlatform.isWindows) {
                GameDetector.start()
                GameDetector.logAvailability()
            }
            NotificationCount.start()
            GoogleCalendar.start()
            Weather.start(repository.config.value.widgets.weatherPlace)
            AppUpdates.start()
            com.starkdroid.quicknotch.datasource.AiAgents.start()
            onDispose {
                media.stop()
                SystemVolume.stop()
                AudioBattery.stop()
                SystemBattery.stop()
                SystemMetrics.stop()
                AnimationBudget.stop()
                GameDetector.stop()
                NotificationCount.stop()
                Weather.stop()
                com.starkdroid.quicknotch.datasource.AiAgents.stop()
            }
        }

        val onboardingDone by remember {
            repository.config.map { it.onboardingDone }.distinctUntilChanged()
        }.collectAsState(initial = repository.config.value.onboardingDone)

        var showSettings by remember { mutableStateOf(!loginItemLaunch) }
        var isNotchVisible by remember { mutableStateOf(true) }
        var isExpanded by remember { mutableStateOf(false) }

        val systemAccent by SystemAccent.accent.collectAsState()
        LaunchedEffect(config.surface, config.useSystemAccent) {
            if (!config.useSystemAccent && config.surface != NotchSurface.SYSTEM_ACCENT) {
                return@LaunchedEffect
            }
            while (true) {
                withContext(Dispatchers.IO) { SystemAccent.refresh() }
                delay(SystemAccentPollMs)
            }
        }
        LaunchedEffect(config.themeDark, config.useSystemAccent, systemAccent) {
            applyThemePreferences(
                darkTheme = config.themeDark,
                systemAccent = if (config.useSystemAccent) systemAccent else null
            )
        }

        val quittingForUpdate by AppUpdates.quitting.collectAsState()
        LaunchedEffect(quittingForUpdate) {
            if (quittingForUpdate) exitApplication()
        }

        LaunchedEffect(showSettings, onboardingDone) {
            MacDockPresence.setSettingsVisible(showSettings || !onboardingDone)
        }

        LaunchedEffect(config.widgets.weatherPlace) {
            Weather.setManualPlace(config.widgets.weatherPlace)
        }

        val systemMetricsNeeded = config.widgets.showSystem ||
            (gamingActive && config.widgets.gameMetrics.needsSystem)
        LaunchedEffect(config.widgets) {
            com.starkdroid.quicknotch.datasource.AiAgents.configure(config.widgets)
        }

        LaunchedEffect(systemMetricsNeeded) {
            SystemMetrics.setEnabled(systemMetricsNeeded)
        }

        LaunchedEffect(config.gameHudEnabled) {
            GameDetector.setEnabled(config.gameHudEnabled)
        }

        LaunchedEffect(gameSession?.pid, gamingActive) {
            if (gamingActive) FpsProbe.follow(gameSession)
        }

        DisposableEffect(Unit) {
            MacDockPresence.start()
            onDispose { MacDockPresence.stop() }
        }
        val appIconImage = remember { createBrandIcon() }
        val appIcon = remember(appIconImage) { appIconImage.toComposeImageBitmap() }
        Tray(
            icon = remember(appIconImage) { appIconImage.toPainter() },
            tooltip = stringResource(Res.string.app_name),
            onAction = { showSettings = true },
            menu = {
                Item(stringResource(Res.string.menu_settings), onClick = { showSettings = true })
                val update = AppUpdates.state.collectAsState().value
                val available = update as? UpdateState.Available
                if (available != null) {
                    Item(
                        stringResource(Res.string.menu_update_available, available.version),
                        onClick = { showSettings = true }
                    )
                }
                Item(
                    if (isNotchVisible) stringResource(Res.string.menu_hide_notch)
                    else stringResource(Res.string.menu_show_notch),
                    onClick = { isNotchVisible = !isNotchVisible }
                )
                Item(
                    if (config.alwaysOnTop) stringResource(Res.string.menu_always_on_top_checked)
                    else stringResource(Res.string.menu_always_on_top),
                    onClick = {
                        repository.updateConfig { it.copy(alwaysOnTop = !it.alwaysOnTop) }
                    }
                )
                Separator()
                Item(stringResource(Res.string.reset_defaults), onClick = { repository.resetToDefaults() })
                Separator()
                Item(
                    stringResource(Res.string.menu_support),
                    onClick = { ProjectLinks.open(ProjectLinks.KOFI) }
                )
                Item(stringResource(Res.string.menu_quit), onClick = ::exitApplication)
            }
        )

        if (isNotchVisible && onboardingDone) {
            NotchOverlayWindow(
                repository = repository,
                media = media,
                appIcon = appIcon,
                isExpanded = isExpanded,
                onExpandedChange = { isExpanded = it }
            )
        }

        if (showSettings || !onboardingDone) {
            val settingsState = rememberWindowState(
                position = WindowPosition.Aligned(Alignment.Center),
                size = DpSize(880.dp, 660.dp)
            )
            Window(
                onCloseRequest = {
                    showSettings = false
                    if (!onboardingDone) repository.updateConfig { it.copy(onboardingDone = true) }
                },
                state = settingsState,
                title = stringResource(
                    if (onboardingDone) Res.string.settings_window_title
                    else Res.string.onboarding_window_title
                ),
                icon = BitmapPainter(appIcon),
                resizable = true
            ) {
                val settingsWindow = window
                LaunchedEffect(settingsWindow) { RendererInfo.attach(settingsWindow) }
                DisposableEffect(settingsWindow) {
                    val listener = object : WindowFocusListener {
                        override fun windowGainedFocus(e: WindowEvent?) {
                            NotificationCount.poke()
                        }
                        override fun windowLostFocus(e: WindowEvent?) {
                        }
                    }
                    settingsWindow.addWindowFocusListener(listener)
                    onDispose { settingsWindow.removeWindowFocusListener(listener) }
                }
                QuickNotchTheme(darkTheme = config.themeDark) {
                    Crossfade(
                        targetState = onboardingDone,
                        animationSpec = tween(320),
                        label = "onboarding-to-settings"
                    ) { done ->
                        if (done) {
                            SettingsScreen(
                                repository = repository,
                                media = media
                            )
                        } else {
                            OnboardingScreen(repository = repository)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotchOverlayWindow(
    repository: FavoritesRepository,
    media: MediaController,
    appIcon: ImageBitmap,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit
) {
    val config by repository.config.collectAsState()
    val liveSession by media.session.collectAsState()
    val musicLive = isMusicLive(config, liveSession)
    val volumePercent by SystemVolume.percent.collectAsState()
    val volumeMuted by SystemVolume.muted.collectAsState()
    val battery by AudioBattery.info.collectAsState()
    val deviceBattery by SystemBattery.state.collectAsState()
    val notificationCount by NotificationCount.count.collectAsState()
    val favorites by repository.favorites.collectAsState()
    val calendarState by GoogleCalendar.state.collectAsState()
    val calendarTick by GoogleCalendar.minuteTick.collectAsState()
    val calendarConnected =
        config.widgets.showCalendar && calendarState is CalendarState.Connected
    val calendarEventCount =
        if (config.widgets.showCalendar) calendarUpcomingCount(calendarState, calendarTick) else 0
    val weatherState by Weather.state.collectAsState()
    val weatherFetching by Weather.fetching.collectAsState()
    val weatherData = (weatherState as? WeatherState.Ready)?.data
    val weatherReady = config.widgets.showWeather &&
        (weatherData != null || weatherFetching || weatherState is WeatherState.Loading)
    val systemState by SystemMetrics.state.collectAsState()
    val systemReady = systemPageReady(config, systemState != null, deviceBattery != null)
    val game by GameDetector.game.collectAsState()
    val gameHudActive = HostPlatform.isWindows && game != null && config.gameHudEnabled
    val aiSnapshots by com.starkdroid.quicknotch.datasource.AiAgents.state.collectAsState()
    val aiAgentVisible = com.starkdroid.quicknotch.datasource.hasVisibleLastAgent(
        aiSnapshots, config.widgets.showAiAgents && config.widgets.showCollapsedAiAgent
    )
    val indicatorSlots = quickViewIndicatorSlots(
        config, musicLive, battery, deviceBattery, notificationCount, calendarEventCount,
        weatherVisible = weatherData != null,
        aiAgentVisible = aiAgentVisible
    )
    val metrics = remember(
        config,
        favorites.size,
        musicLive,
        indicatorSlots,
        calendarConnected,
        weatherReady,
        systemReady,
        gameHudActive,
        aiSnapshots.size
    ) {
        computeNotchMetrics(
            config,
            favorites.size,
            musicLive,
            indicatorSlots,
            calendarConnected,
            weatherReady,
            systemReady,
            gameHudActive,
            aiAgentCount = if (config.widgets.showAiAgents) aiSnapshots.size else 0
        )
    }
    val targetSize = metrics.window

    val overlayState = rememberWindowState(
        position = WindowPosition.Aligned(Alignment.TopCenter),
        size = targetSize
    )

    Window(
        onCloseRequest = { },
        state = overlayState,
        title = stringResource(Res.string.app_name),
        icon = BitmapPainter(appIcon),
        undecorated = true,
        transparent = true,
        resizable = false,
        alwaysOnTop = config.alwaysOnTop
    ) {
        val awtWindow = window
        LaunchedEffect(awtWindow) { RendererInfo.attach(awtWindow) }

        val passthrough = remember(awtWindow) { WindowPassthrough.install(awtWindow) }
        DisposableEffect(awtWindow) {
            onDispose { passthrough?.close() }
        }

        val macPolicy = remember(awtWindow) { MacOverlayWindowPolicy.install(awtWindow) }
        LaunchedEffect(config.alwaysOnTop, metrics.edgeGapDp) {
            macPolicy?.update(config.alwaysOnTop, metrics.edgeGapDp)
        }
        DisposableEffect(awtWindow) {
            onDispose { macPolicy?.close() }
        }

        val windowsPolicy = remember(awtWindow) { WindowsOverlayWindowPolicy.install(awtWindow) }
        LaunchedEffect(config.alwaysOnTop, game != null) {
            windowsPolicy?.update(config.alwaysOnTop, game != null)
        }
        DisposableEffect(awtWindow) {
            onDispose { windowsPolicy?.close() }
        }

        val density = LocalDensity.current
        val pagerScope = rememberCoroutineScope()
        val pager = remember {
            OverlayPager(
                stepPx = with(density) { 30.dp.toPx() },
                scope = pagerScope,
                shakePx = with(density) { 8.dp.toPx() }
            )
        }

        if (HostPlatform.isWindows) {
            DisposableEffect(awtWindow, pager) {
                val listener = MouseWheelListener { event ->
                    pager.consumeWheel(event.preciseWheelRotation.toFloat() * pager.stepPx)
                }
                awtWindow.addMouseWheelListener(listener)
                onDispose { awtWindow.removeMouseWheelListener(listener) }
            }
        }

        LaunchedEffect(config.style, targetSize, metrics.edgeGapDp) {
            while (!awtWindow.isShowing) delay(10)
            delay(100)
            val edgeGapDp = config.style.edgeGapDp
            val graphicsConfiguration = awtWindow.graphicsConfiguration
            val insets = Toolkit.getDefaultToolkit().getScreenInsets(graphicsConfiguration)
            val location = overlayScreenLocation(
                windowWidthPx = targetSize.width.value.roundToInt(),
                screen = graphicsConfiguration.bounds,
                insets = insets,
                hugMenuBar = HostPlatform.isMac,
                edgeGapPx = edgeGapDp
            )
            overlayState.size = targetSize
            overlayState.position = WindowPosition.Absolute(location.x.dp, location.y.dp)
            delay(120)
            macPolicy?.update(config.alwaysOnTop, edgeGapDp)
        }

        QuickNotchTheme(darkTheme = config.themeDark) {
            FloatingNotchOverlay(
                repository = repository,
                media = media,
                isExpanded = isExpanded,
                onExpandedChange = onExpandedChange,
                volumePercent = volumePercent,
                volumeMuted = volumeMuted,
                battery = battery,
                deviceBattery = deviceBattery,
                pager = pager,
                onTouchTargetChange = { passthrough?.update(it) },
                awtWindow = awtWindow
            )
        }
    }
}

private fun createBrandIcon(): BufferedImage {
    val size = 256
    fun frac(f: Float): Int = (f * size).roundToInt()
    return BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB).apply {
        val graphics = createGraphics()
        graphics.setRenderingHint(
            java.awt.RenderingHints.KEY_ANTIALIASING,
            java.awt.RenderingHints.VALUE_ANTIALIAS_ON
        )
        val cream = java.awt.Color(255, 253, 246)
        val ink = java.awt.Color(33, 28, 19)
        val tomato = java.awt.Color(232, 72, 28)
        val arc = frac(0.48f)
        graphics.color = cream
        graphics.fillRoundRect(0, 0, size, size, arc, arc)
        graphics.color = ink
        graphics.stroke = java.awt.BasicStroke(
            frac(0.0469f).toFloat(),
            java.awt.BasicStroke.CAP_ROUND,
            java.awt.BasicStroke.JOIN_ROUND
        )
        val inset = frac(0.0234f)
        val ringArc = frac(0.48f) - frac(0.0469f)
        graphics.drawRoundRect(inset, inset, size - inset * 2, size - inset * 2, ringArc, ringArc)
        graphics.stroke = java.awt.BasicStroke(
            frac(0.0664f).toFloat(),
            java.awt.BasicStroke.CAP_ROUND,
            java.awt.BasicStroke.JOIN_ROUND
        )
        graphics.drawRoundRect(
            frac(0.207f), frac(0.363f), frac(0.586f), frac(0.273f),
            frac(0.273f), frac(0.273f)
        )
        graphics.color = tomato
        val dot = frac(0.109f)
        graphics.fillOval(frac(0.328f) - dot / 2, frac(0.5f) - dot / 2, dot, dot)
        graphics.fillOval(frac(0.672f) - dot / 2, frac(0.5f) - dot / 2, dot, dot)
        graphics.fillRoundRect(
            frac(0.4375f), frac(0.467f), frac(0.125f), frac(0.0664f),
            frac(0.0664f), frac(0.0664f)
        )
        graphics.dispose()
    }
}
