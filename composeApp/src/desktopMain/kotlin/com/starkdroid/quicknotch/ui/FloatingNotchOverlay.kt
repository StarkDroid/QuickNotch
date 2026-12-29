package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.calendar.CalendarState
import com.starkdroid.quicknotch.calendar.GoogleCalendar
import com.starkdroid.quicknotch.calendar.calendarUpcomingCount
import com.starkdroid.quicknotch.datasource.AppLauncher
import com.starkdroid.quicknotch.datasource.BlurRadiusMax
import com.starkdroid.quicknotch.datasource.BlurRadiusMin
import com.starkdroid.quicknotch.datasource.MacBlurIntensity
import com.starkdroid.quicknotch.datasource.frostSigmaDp
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.datasource.MacAppKit
import com.starkdroid.quicknotch.datasource.MacBackdropCapture
import com.starkdroid.quicknotch.datasource.MacContentBlur
import com.starkdroid.quicknotch.datasource.MacGlassPreset
import com.starkdroid.quicknotch.datasource.SystemAccent
import com.starkdroid.quicknotch.datasource.SystemMonitor
import com.starkdroid.quicknotch.datasource.WindowsBackdropBlur
import com.starkdroid.quicknotch.media.AudioBattery
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.IslandNotice
import com.starkdroid.quicknotch.media.IslandNotices
import com.starkdroid.quicknotch.media.MediaController
import com.starkdroid.quicknotch.media.NotificationCount
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.AppItem
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.model.NotchSurface
import com.starkdroid.quicknotch.model.WaveformTint
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.welcome_greeting
import com.starkdroid.quicknotch.system.FpsProbe
import com.starkdroid.quicknotch.system.GameDetector
import com.starkdroid.quicknotch.system.SystemMetrics
import com.starkdroid.quicknotch.weather.Weather
import com.starkdroid.quicknotch.weather.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Point
import kotlin.math.roundToInt
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.Paint
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.SamplingMode
import org.jetbrains.compose.resources.stringResource

private fun hugCollapsedWidth(
    hugVisible: Boolean,
    hugWidth: Dp?,
    formula: DpSize,
    window: DpSize
): Dp {
    if (!hugVisible) return formula.width
    return hugWidth?.let { (it + DockLayout.HugPadding).coerceIn(DockLayout.HugMinWidth, window.width) }
        ?: formula.width
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalSharedTransitionApi::class)
@Composable
internal fun FloatingNotchOverlay(
    repository: FavoritesRepository,
    media: MediaController,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    volumePercent: Int? = null,
    volumeMuted: Boolean? = null,
    battery: AudioDeviceBattery? = null,
    deviceBattery: SystemBattery? = null,
    pager: OverlayPager,
    onTouchTargetChange: (java.awt.Rectangle?) -> Unit = {},
    awtWindow: java.awt.Window? = null
) {
    val config by repository.config.collectAsState()

    val calendarState by GoogleCalendar.state.collectAsState()
    val calendarRefreshing by GoogleCalendar.refreshing.collectAsState()
    val calendarTick by GoogleCalendar.minuteTick.collectAsState()
    val calendarTicker by GoogleCalendar.ticker.collectAsState()
    val calendarEventCount =
        if (config.widgets.showCalendar) calendarUpcomingCount(calendarState, calendarTick) else 0
    val weatherState by Weather.state.collectAsState()
    val weatherFetching by Weather.fetching.collectAsState()
    val weatherData = (weatherState as? WeatherState.Ready)?.data
    val weatherReady = config.widgets.showWeather &&
        (weatherData != null || weatherFetching || weatherState is WeatherState.Loading)
    val systemState by SystemMetrics.state.collectAsState()
    val systemReady = systemPageReady(config, systemState != null, deviceBattery != null)
    val aiSnapshots by com.starkdroid.quicknotch.datasource.AiAgents.state.collectAsState()
    val lastAiAgent = remember(aiSnapshots) {
        com.starkdroid.quicknotch.datasource.lastUsedAgent(aiSnapshots)
    }
    val aiAgentVisible = config.widgets.showAiAgents && config.widgets.showCollapsedAiAgent &&
        lastAiAgent != null
    val agentsReady = config.widgets.showAiAgents && aiSnapshots.isNotEmpty()
    val game by GameDetector.game.collectAsState()
    val fps by FpsProbe.fps.collectAsState()
    val gameHudVisible = HostPlatform.isWindows && game != null && config.gameHudEnabled
    val favorites by repository.favorites.collectAsState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val charge = remember { Animatable(0f) }
    val burst = remember { Animatable(1f) }
    var charging by remember { mutableStateOf(false) }
    var chargeJob by remember { mutableStateOf<Job?>(null) }
    val chargeJitter = rememberChargeJitter(charging) { charge.value }

    var welcomeVisible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(WelcomeHoldMs)
        welcomeVisible = false
    }
    val welcomeText = stringResource(Res.string.welcome_greeting)

    var screenOriginDrift by remember { mutableStateOf<Point?>(null) }
    LaunchedEffect(awtWindow) {
        if (awtWindow != null && HostPlatform.isMac) {
            while (true) {
                val nextDrift = withContext(Dispatchers.IO) {
                    runCatching { MacAppKit.screenOriginDelta(awtWindow!!) }.getOrNull()
                }
                if (nextDrift != null) screenOriginDrift = nextDrift
                delay(350)
            }
        }
    }

    val iconBitmaps = remember { mutableStateMapOf<String, ImageBitmap>() }
    LoadFavoriteIcons(favorites, iconBitmaps)

    val liveSession by media.session.collectAsState()
    val musicLive = isMusicLive(config, liveSession)

    val notificationCount by NotificationCount.count.collectAsState()

    val notice by IslandNotices.current.collectAsState()
    val noticeItem: IslandNotice? = notice?.takeIf { config.widgets.showNotificationBanners }
    LaunchedEffect(config.widgets.showNotificationBanners) {
        if (!config.widgets.showNotificationBanners) IslandNotices.dismissCurrent()
    }

    val accent by SystemAccent.accent.collectAsState()

    var showDock by pager.dockVisible

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            AudioBattery.poke()
            SystemBattery.poke()
            SystemMetrics.poke()
        }
    }

    var hoverWindowRect by remember { mutableStateOf<Rect?>(null) }

    val windowsBlur = remember(awtWindow) { WindowsBackdropBlur.install(awtWindow) }
    val macBlur = remember(awtWindow) { MacContentBlur(awtWindow) }
    val macBackdrop = remember(awtWindow) {
        if (HostPlatform.isMac) MacBackdropCapture(awtWindow) else null
    }
    DisposableEffect(awtWindow) {
        onDispose {
            windowsBlur?.close()
            macBlur.close()
            macBackdrop?.close()
        }
    }
    val calendarConnected = calendarState is CalendarState.Connected
    val calendarReady = config.widgets.showCalendar && calendarConnected
    val pages = remember(
        config.widgets.pinnedAppsEnabled,
        musicLive,
        calendarReady,
        weatherReady,
        systemReady,
        agentsReady,
        noticeItem != null
    ) {
        buildList {
            if (musicLive) add(WidgetPage.Music)
            if (config.widgets.pinnedAppsEnabled) add(WidgetPage.Apps)
            if (systemReady) add(WidgetPage.System)
            if (weatherReady) add(WidgetPage.Weather)
            if (agentsReady) add(WidgetPage.Agents)
            if (calendarReady) add(WidgetPage.Calendar)
            if (noticeItem != null) add(WidgetPage.Notifications)
        }
    }

    fun cancelCharge() {
        if (chargeJob == null) return
        chargeJob?.cancel()
        chargeJob = null
        charging = false
        scope.launch { charge.animateTo(0f, tween(ChargeReleaseMs)) }
    }

    var burstToken by remember { mutableStateOf(0) }
    LaunchedEffect(burstToken) {
        if (burstToken == 0) return@LaunchedEffect
        burst.snapTo(0f)
        burst.animateTo(1f, tween(ChargeBurstMs, easing = LinearOutSlowInEasing))
    }

    fun startCharge() {
        charging = true
        chargeJob = scope.launch {
            charge.snapTo(0f)
            charge.animateTo(1f, tween(ChargeMs, easing = FastOutSlowInEasing))
            onExpandedChange(true)
            burstToken++
            charge.animateTo(0f, tween(ChargeReleaseMs, easing = LinearOutSlowInEasing))
            charging = false
            chargeJob = null
        }
    }

    fun setHovered(hovered: Boolean) {
        if (!hovered) {
            cancelCharge()
            return
        }
        if (noticeItem != null) {
            pages.indexOf(WidgetPage.Notifications).takeIf { it >= 0 }?.let { index ->
                pager.pageIndex.value = index
            }
        } else if (calendarTicker != null) {
            GoogleCalendar.dismissTicker()
            pages.indexOf(WidgetPage.Calendar).takeIf { it >= 0 }?.let { index ->
                pager.pageIndex.value = index
            }
        }
        if (isExpanded) {
            onExpandedChange(true)
        } else if (chargeJob == null) {
            if (config.chargeOnHover) startCharge() else onExpandedChange(true)
        }
    }

    LaunchedEffect(config.chargeOnHover) {
        if (!config.chargeOnHover) cancelCharge()
    }

    LaunchedEffect(pages.size) {
        pager.pageCount = pages.size
        if (pager.pageIndex.value >= pages.size) {
            pager.pageIndex.value = (pages.size - 1).coerceAtLeast(0)
        }
        pager.resetAccum()
    }
    val pagePosition = animateFloatAsState(pager.pageIndex.value.toFloat(), pageSpring(), label = "pagePosition")

    val composeScrollModifier =
        if (HostPlatform.isWindows) Modifier
        else Modifier.onPointerEvent(PointerEventType.Scroll) { event ->
            val rotations = event.changes.fold(0f) { acc, change ->
                acc + change.scrollDelta.x + change.scrollDelta.y
            }
            pager.consumeWheel(rotations * pager.stepPx)
        }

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
        calendarReady,
        weatherReady,
        systemReady,
        gameHudVisible,
        aiSnapshots.size
    ) {
        computeNotchMetrics(
            config,
            favorites.size,
            musicLive,
            indicatorSlots,
            calendarReady,
            weatherReady,
            systemReady,
            gameHudVisible,
            aiAgentCount = if (config.widgets.showAiAgents) aiSnapshots.size else 0
        )
    }

    val dockState = remember { MutableTransitionState(false) }
    dockState.targetState = showDock

    val islandExpanded = isExpanded || dockState.currentState || dockState.targetState
    FrameDiagnosticsSampler(active = islandExpanded)

    var viewedNoticeId by remember { mutableStateOf<Long?>(null) }
    val bannerShowing = noticeItem != null && noticeItem.id != viewedNoticeId &&
        !islandExpanded && !gameHudVisible && !welcomeVisible
    LaunchedEffect(noticeItem?.id, islandExpanded, welcomeVisible) {
        val item = noticeItem ?: return@LaunchedEffect
        if (islandExpanded || welcomeVisible) return@LaunchedEffect
        delay(NoticeDisplayMs)
        IslandNotices.dismiss(item.id)
    }

    LaunchedEffect(islandExpanded) {
        if (!islandExpanded) return@LaunchedEffect
        var outsideMs = 0L
        var settlePolls = 0
        var missingPolls = 0
        while (true) {
            delay(HoverPollMs)
            val rectPx = hoverWindowRect
            val windowOrigin = awtWindow?.takeIf { it.isShowing }?.locationOnScreen
            when {
                rectPx == null || windowOrigin == null -> {
                    missingPolls++
                    if (missingPolls > HoverFootprintTimeoutPolls) {
                        onExpandedChange(false)
                        showDock = false
                        missingPolls = 0
                    }
                }
                settlePolls < HoverExpandGracePolls -> settlePolls++
                else -> {
                    missingPolls = 0
                    if (MediaScrubState.active ||
                        cursorInWindowRect(rectPx, windowOrigin, screenOriginDrift, density.density)
                    ) {
                        outsideMs = 0L
                    } else {
                        outsideMs += HoverPollMs
                        if (outsideMs >= config.collapseDelayMs) {
                            onExpandedChange(false)
                            showDock = false
                            outsideMs = 0L
                        }
                    }
                }
            }
        }
    }

    val gameTransparent = gameHudVisible && config.transparentInGame && !islandExpanded
    val macGlassPreset = when {
        gameTransparent || !HostPlatform.isMac || macBackdrop?.available != true -> null
        config.surface == NotchSurface.LIQUID_GLASS -> MacGlassPreset.REGULAR
        config.surface == NotchSurface.TRANSLUCENT && config.blurTint -> MacGlassPreset.DARK
        config.surface == NotchSurface.TRANSLUCENT -> MacGlassPreset.FROSTED
        else -> null
    }
    val macShaderActive = macGlassPreset != null
    val blurNative = windowsBlur != null || (!macShaderActive && macBlur.available)
    val liquidGlassActive = !macShaderActive &&
        !gameTransparent &&
        config.surface == NotchSurface.LIQUID_GLASS &&
        HostPlatform.isMac &&
        macBlur.available &&
        MacAppKit.liquidGlassAvailable
    val blurSurface = !gameTransparent &&
        config.surface == NotchSurface.TRANSLUCENT &&
        blurNative
    val blurIntensity = if (HostPlatform.isWindows) BlurRadiusMax else MacBlurIntensity
    val blurActive = blurSurface && blurIntensity > BlurRadiusMin
    val frostActive = blurActive && windowsBlur != null
    val surface = if (macShaderActive) {
        IslandSurface.shaderGlass
    } else {
        remember(
            config.surface,
            accent,
            blurSurface,
            config.blurTint,
            gameTransparent,
            liquidGlassActive
        ) {
            IslandSurface.styleFor(
                config.surface,
                accent,
                blurSurface,
                config.blurTint,
                gameTransparent,
                liquidGlassActive
            )
        }
    }

    var hugWidth by remember { mutableStateOf<Dp?>(null) }
    LaunchedEffect(noticeItem?.id) { hugWidth = null }
    val hugVisible = !bannerShowing && !musicLive && calendarTicker?.summary == null &&
        !gameHudVisible && config.style != NotchStyle.DRAG_HANDLE
    val formulaCollapsed = metrics.islandFor(false)
    val collapsedWidth = hugCollapsedWidth(
        hugVisible = hugVisible,
        hugWidth = hugWidth,
        formula = formulaCollapsed,
        window = metrics.window
    )
    val activePage = pages.getOrNull(pager.pageIndex.value.coerceIn(0, (pages.size - 1).coerceAtLeast(0)))
    LaunchedEffect(noticeItem?.id, islandExpanded, activePage) {
        val item = noticeItem
        if (item == null) {
            viewedNoticeId = null
            return@LaunchedEffect
        }
        if (islandExpanded && activePage == WidgetPage.Notifications) {
            viewedNoticeId = item.id
        } else if (!islandExpanded && viewedNoticeId == item.id) {
            IslandNotices.dismiss(item.id)
        }
    }
    val targetSize = when {
        islandExpanded -> activePage?.let { metrics.islandForPage(it) } ?: metrics.islandFor(true)
        welcomeVisible -> formulaCollapsed.copy(
            width = maxOf(collapsedWidth, (welcomeText.length * 11f).dp + 36.dp)
                .coerceAtMost(metrics.window.width),
            height = maxOf(formulaCollapsed.height, 50.dp)
        )
        bannerShowing -> formulaCollapsed.copy(
            width = maxOf(DockLayout.NoticeWidth, formulaCollapsed.width)
                .coerceAtMost(metrics.window.width),
            height = if (config.style == NotchStyle.DRAG_HANDLE) {
                config.quickViewHeightDp.dp + DockLayout.CollapsedMargin
            } else {
                formulaCollapsed.height
            }
        )
        else -> formulaCollapsed.copy(width = collapsedWidth)
    }
    val sizeSpringExpanded = islandExpanded || bannerShowing
    val animatedWidth = animateDpAsState(
        targetSize.width,
        notchSizeSpring(sizeSpringExpanded, config.style),
        label = "notchWidth"
    )
    val animatedHeight = animateDpAsState(
        targetSize.height,
        notchSizeSpring(sizeSpringExpanded, config.style),
        label = "notchHeight"
    )
    val collapsedWidthState = rememberUpdatedState(collapsedWidth)
    val hugVisibleState = rememberUpdatedState(hugVisible)
    val expandedState = rememberUpdatedState(islandExpanded)
    val effectiveWidth = remember {
        derivedStateOf {
            if (!expandedState.value && hugVisibleState.value) {
                maxOf(animatedWidth.value, collapsedWidthState.value)
            } else {
                animatedWidth.value
            }
        }
    }
    val pillMorphTarget = bannerShowing && config.style == NotchStyle.NOTCH
    val pillMorph = animateFloatAsState(
        targetValue = if (pillMorphTarget) 1f else 0f,
        animationSpec = spring(
            dampingRatio = if (pillMorphTarget) 0.85f else 0.88f,
            stiffness = 360f,
            visibilityThreshold = 0.001f
        ),
        label = "pillMorph"
    )
    val noticeFloatTarget = bannerShowing && !config.style.capsule
    val noticeFloat = animateDpAsState(
        targetValue = if (noticeFloatTarget) NoticeFloatGap else 0.dp,
        animationSpec = notchSizeSpring(noticeFloatTarget, NotchStyle.NOTCH),
        label = "noticeFloat"
    )
    val effectiveStyle = if (bannerShowing && !config.style.capsule) NotchStyle.FLOATING_PILL else config.style
    val shape = if (config.style.capsule) {
        notchShape(islandExpanded, config.style)
    } else {
        pillMorphShape(pillMorph)
    }

    fun publishTouchTarget(coords: LayoutCoordinates?) {
        val rect = windowRectOf(coords)
        onTouchTargetChange(rect)
        windowsBlur?.updateIsland(rect)
        if (HostPlatform.isMac) {
            macBackdrop?.updateTarget(rect, density.density)
        }
    }

    LaunchedEffect(macGlassPreset, macBackdrop) {
        macBackdrop?.setPreset(macGlassPreset)
    }

    var dockCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    LaunchedEffect(islandExpanded, dockCoordinates) {
        windowsBlur?.paintCover = if (islandExpanded) windowRectOf(dockCoordinates) else null
    }

    val liveNow = if (musicLive) liveSession else null
    val showOutline = !isExpanded && liveNow != null && config.widgets.showProgressBorder &&
        !gameHudVisible && !bannerShowing && !welcomeVisible
    val outlinePad = if (showOutline) OutlinePad else 0.dp
    val outlineRadius = notchCornerRadius(islandExpanded, effectiveStyle)

    LaunchedEffect(
        blurActive,
        blurIntensity,
        liquidGlassActive,
        islandExpanded,
        effectiveStyle,
        config.alwaysOnTop
    ) {
        windowsBlur?.setBlur(blurActive, blurIntensity)
        if (blurActive || liquidGlassActive) {
            snapshotFlow { Triple(effectiveWidth.value, animatedHeight.value, noticeFloat.value) }
                .collect { (width, height, top) ->
                    macBlur.apply(
                        true,
                        DpSize(width, height),
                        islandExpanded,
                        effectiveStyle,
                        blurIntensity,
                        top,
                        liquidGlassActive
                    )
                }
        } else {
            macBlur.apply(false, DpSize.Zero, islandExpanded, effectiveStyle, blurIntensity)
        }
    }

    var dockWarmed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(DockWarmDelayMs)
        var waitedMs = 0L
        while (!showDock && waitedMs < DockWarmIconWaitMs &&
            favorites.any { iconBitmaps[it.id] == null }
        ) {
            delay(250)
            waitedMs += 250
        }
        if (!showDock) {
            dockWarmed = true
            delay(DockWarmVisibleMs)
            dockWarmed = false
        }
    }

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            showDock = true
        } else {
            pager.pageIndex.value = 0
            showDock = false
        }
    }

    @Composable
    fun DockPagesHost(
        interactive: Boolean,
        discModifier: Modifier,
        titleModifier: Modifier,
        volumeRingModifier: Modifier,
        batteryRingModifier: Modifier,
        onRefreshWeather: () -> Unit,
        onOpenSystemMonitor: () -> Unit,
        onLaunch: (AppItem) -> Unit
    ) {
        WidgetPages(
            pages = pages,
            pagePosition = pagePosition,
            favorites = favorites,
            config = config,
            iconBitmaps = iconBitmaps,
            session = liveSession,
            media = media,
            battery = battery,
            volumePercent = volumePercent,
            volumeMuted = volumeMuted,
            density = density,
            interactive = interactive,
            discModifier = discModifier,
            titleModifier = titleModifier,
            volumeRingModifier = volumeRingModifier,
            batteryRingModifier = batteryRingModifier,
            calendarState = calendarState,
            calendarRefreshing = calendarRefreshing,
            weatherState = weatherState,
            weatherFetching = weatherFetching,
            fahrenheit = config.widgets.weatherFahrenheit,
            system = systemState,
            aiAgents = aiSnapshots,
            notice = noticeItem,
            pageSizes = pages.associateWith { metrics.islandForPage(it) },
            onRefreshWeather = onRefreshWeather,
            onOpenSystemMonitor = onOpenSystemMonitor,
            onLaunch = onLaunch
        )
    }

    val chargeFrame: () -> ChargeFrame = {
        ChargeFrame(
            island = with(density) {
                Size(effectiveWidth.value.toPx(), animatedHeight.value.toPx())
            },
            shake = chargeJitter.value
        )
    }
    SharedTransitionLayout(modifier = modifier.fillMaxSize()) {
        val sharedScope = this
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier.animatedIslandSize(effectiveWidth, animatedHeight) { w, h ->
                    DpSize(w + outlinePad * 2, h + outlinePad)
                },
                contentAlignment = Alignment.TopCenter
            ) {
            ChargeGlow(
                energy = { ChargeEnergy(charge.value, burst.value) },
                frame = chargeFrame,
                color = LiveAccent,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .offset {
                        val shake = chargeJitter.value
                        IntOffset(shake.x.roundToInt(), noticeFloat.value.roundToPx() + shake.y.roundToInt())
                    }
                    .animatedIslandSize(effectiveWidth, animatedHeight)
                    .onGloballyPositioned { coords ->
                        publishTouchTarget(coords)
                    }
                    .graphicsLayer {
                        val energy = charge.value
                        scaleX = 1f + ChargeSquash * energy
                        scaleY = 1f - ChargeSquash * energy
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    }
                    .clip(shape)
                    .then(
                        if (frostActive) {
                            Modifier
                        } else {
                            val grain = if (blurActive) {
                                Modifier.islandGrain(blurIntensity / BlurRadiusMax.toFloat())
                            } else {
                                Modifier
                            }
                            grain.then(Modifier.islandSurface(surface))
                        }
                    )
                    .notchBorder(
                        surface.borderWidth.dp, surface.border, islandExpanded, config.style,
                        pillMorph = pillMorph
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (macGlassPreset != null) {
                    MacGlassBackdrop(
                        capture = macBackdrop,
                        preset = macGlassPreset,
                        capsule = config.style.capsule,
                        cornerRadius = notchCornerRadius(islandExpanded, config.style),
                        modifier = Modifier.matchParentSize()
                    )
                }
                val frostBlur = if (frostActive) windowsBlur else null
                if (frostBlur != null) {
                    val frostStrength = blurIntensity / BlurRadiusMax.toFloat()
                    WindowsFrost(
                        blur = frostBlur,
                        strength = frostStrength,
                        grainStrength = frostStrength * frostAlpha(frostStrength) * FrostGrainScale,
                        sigmaPx = with(density) { frostSigmaDp(blurIntensity).dp.toPx() },
                        modifier = Modifier.matchParentSize()
                    )
                    if (config.blurTint) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .islandSurface(NotchSurface.TRANSLUCENT, null, true, true)
                        )
                    }
                }
                AnimatedVisibility(
                    visible = welcomeVisible && !showDock,
                    enter = EnterTransition.None,
                    exit = fadeOut(tween(180))
                ) {
                    WelcomeGreeting(text = welcomeText)
                }
                val quickEnter =
                    if (musicLive) {
                        fadeIn(tween(120)) +
                            scaleIn(
                                initialScale = QuickViewPopScale,
                                animationSpec = quickViewPopSpring()
                            )
                    } else {
                        fadeIn(tween(120)) + slideInVertically(QuickViewSlideIn) { it * 3 } +
                            scaleIn(
                                initialScale = QuickViewPopScale,
                                transformOrigin = TransformOrigin(0.5f, 0f),
                                animationSpec = quickViewPopSpring()
                            )
                    }
                val quickExit =
                    if (musicLive) {
                        fadeOut(tween(80)) +
                            scaleOut(
                                targetScale = QuickViewPopScale,
                                animationSpec = quickViewPopSpring()
                            )
                    } else {
                        fadeOut(QuickViewFadeOut) + slideOutVertically(QuickViewSlideOut) { it * 3 } +
                            scaleOut(
                                targetScale = QuickViewPopScale,
                                transformOrigin = TransformOrigin(0.5f, 0f),
                                animationSpec = quickViewPopSpring()
                            )
                    }
                val waveformColor = if (
                    config.widgets.waveformTint == WaveformTint.ALBUM_ART
                ) {
                    liveSession?.artTint ?: WaveformWhite
                } else {
                    WaveformWhite
                }
                AnimatedVisibility(
                    visible = !showDock && !welcomeVisible,
                    enter = quickEnter,
                    exit = quickExit
                ) {
                    val collapsedScope = this
                    val ringsRevealed = transition.currentState == transition.targetState
                    val activeGame = game
                    CompositionLocalProvider(LocalLevelRingRevealed provides ringsRevealed) {
                        if (gameHudVisible && activeGame != null) {
                            GameHud(
                                game = activeGame,
                                system = systemState,
                                fps = fps,
                                metrics = config.widgets.gameMetrics,
                                transparent = gameTransparent
                            )
                        } else {
                            QuickView(
                                style = config.style,
                                surface = config.surface,
                                media = if (musicLive) liveSession else null,
                                volumePercent = volumePercent,
                                volumeMuted = volumeMuted,
                                battery = battery,
                                deviceBattery = deviceBattery,
                                notificationCount =
                                    if (config.widgets.showCollapsedNotifications) notificationCount else null,
                                showVolume = config.widgets.showCollapsedVolume,
                                showBattery = config.widgets.showCollapsedBattery,
                                showDeviceBattery = config.widgets.showCollapsedDeviceBattery,
                                showCalendar = config.widgets.showCalendar &&
                                    config.widgets.showCollapsedCalendar,
                                calendarEvent = if (config.widgets.showCollapsedCalendar) {
                                    calendarTicker?.summary
                                } else {
                                    null
                                },
                                calendarEventCount = calendarEventCount,
                                showWeather = config.widgets.showWeather &&
                                    config.widgets.showCollapsedWeather,
                                weather = weatherData,
                                fahrenheit = config.widgets.weatherFahrenheit,
                                showWaveform = config.widgets.showCollapsedWaveform,
                                waveformColor = waveformColor,
                                visualiserStyle = config.widgets.visualiserStyle,
                                waveformHidesTitle =
                                    config.widgets.showCollapsedWaveform && config.widgets.waveformHidesTitle,
                                discModifier = sharedScope.nowPlayingSharedElement(NowPlayingDiscKey, collapsedScope),
                                titleModifier = sharedScope.nowPlayingSharedElement(NowPlayingTitleKey, collapsedScope),
                                volumeRingModifier =
                                    sharedScope.nowPlayingSharedElement(NowPlayingVolumeKey, collapsedScope),
                                batteryRingModifier =
                                    sharedScope.nowPlayingSharedElement(NowPlayingBatteryKey, collapsedScope),
                                aiAgent = if (config.widgets.showAiAgents &&
                                    config.widgets.showCollapsedAiAgent) lastAiAgent else null,
                                notice = noticeItem,
                                clock = remember(config.clockDate, config.clockTime, config.clock24Hour, config.clockDateFormat) {
                                    ClockPrefs(
                                        showDate = config.clockDate,
                                        showTime = config.clockTime,
                                        clock24Hour = config.clock24Hour,
                                        dateFormat = config.clockDateFormat
                                    )
                                },
                                onWrapWidthChange = { hugWidth = it }
                            )
                        }
                    }
                }
                ChargeNoise(
                    charge = { charge.value },
                    modifier = Modifier.matchParentSize()
                )
            }
            liveNow?.let { session ->
                if (showOutline) {
                    NotchProgressOutlineForSession(
                        session = session,
                        accent = liveSession?.artTint ?: LiveAccent,
                        spec = NotchOutlineSpec(
                            radius = outlineRadius,
                            roundTop = effectiveStyle.capsule,
                            outerPad = outlinePad
                        ),
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
            }

            val dockReveal = dockRevealSpring()
            val dockRise = dockRiseSpring()
            val dockEntryScale = if (musicLive) 0.97f else IdleDockEntryScale
            val dockOrigin = if (musicLive) TransformOrigin.Center else IdleDockOrigin
            val dockEnter =
                if (musicLive) {
                    fadeIn(DockFadeIn) + scaleIn(
                        initialScale = dockEntryScale,
                        transformOrigin = dockOrigin,
                        animationSpec = dockReveal
                    ) + slideInVertically(animationSpec = dockRise) { it / 18 }
                } else {
                    fadeIn(IdleDockFadeIn) + scaleIn(
                        initialScale = IdleDockEntryScale,
                        transformOrigin = IdleDockOrigin,
                        animationSpec = idleDockRevealSpring()
                    ) + slideInVertically(animationSpec = dockRise) { it / 14 }
                }
            val dockExit =
                if (musicLive) {
                    fadeOut(DockFadeOut) + scaleOut(
                        targetScale = dockEntryScale,
                        transformOrigin = dockOrigin,
                        animationSpec = dockReveal
                    ) + slideOutVertically(animationSpec = dockRise) { it / 18 }
                } else {
                    fadeOut(IdleDockFadeOut) + scaleOut(
                        targetScale = IdleDockEntryScale,
                        transformOrigin = IdleDockOrigin,
                        animationSpec = idleDockRevealSpring()
                    ) + slideOutVertically(animationSpec = dockRise) { it / 14 }
                }
            Box(
                modifier = composeScrollModifier
                    .size(metrics.dockArea.width, metrics.dockArea.height)
                    .onGloballyPositioned { dockCoordinates = it }
                    .clip(shape)
                    .drawWithContent {
                        val islandW = effectiveWidth.value.toPx()
                        val islandH = animatedHeight.value.toPx()
                        val left = ((size.width - islandW) / 2f).coerceAtLeast(0f)
                        val islandClip = if (config.style.capsule) {
                            val corner = notchCornerRadius(true, config.style).toPx()
                            Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        rect = Rect(left, 0f, left + islandW, islandH),
                                        cornerRadius = CornerRadius(corner, corner)
                                    )
                                )
                            }
                        } else {
                            flushNotchPath(left, 0f, left + islandW, islandH)
                        }
                        drawContext.canvas.save()
                        drawContext.canvas.clipPath(islandClip)
                        drawContent()
                        drawContext.canvas.restore()
                    },
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visibleState = dockState,
                    enter = dockEnter,
                    exit = dockExit
                ) {
                    val dockScope = this
                    val ringsRevealed = transition.currentState == transition.targetState
                    CompositionLocalProvider(LocalLevelRingRevealed provides ringsRevealed) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationX = pager.shake.value }
                        ) {
                            DockPagesHost(
                                interactive = showDock,
                                discModifier = sharedScope.nowPlayingSharedElement(NowPlayingDiscKey, dockScope),
                                titleModifier = sharedScope.nowPlayingSharedElement(NowPlayingTitleKey, dockScope),
                                volumeRingModifier =
                                    sharedScope.nowPlayingSharedElement(NowPlayingVolumeKey, dockScope),
                                batteryRingModifier =
                                    sharedScope.nowPlayingSharedElement(NowPlayingBatteryKey, dockScope),
                                onRefreshWeather = { Weather.refresh() },
                                onOpenSystemMonitor = { scope.launch { SystemMonitor.open() } },
                                onLaunch = { app ->
                                    scope.launch {
                                        AppLauncher.launch(app)
                                        if (config.hideOnAppLaunch) onExpandedChange(false)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (dockWarmed && !showDock) {
                Box(
                    modifier = Modifier
                        .size(metrics.dockArea.width, metrics.dockArea.height)
                        .graphicsLayer(alpha = 0f)
                        .clip(shape),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalLevelRingRevealed provides false) {
                        DockPagesHost(
                            interactive = false,
                            discModifier = Modifier,
                            titleModifier = Modifier,
                            volumeRingModifier = Modifier,
                            batteryRingModifier = Modifier,
                            onRefreshWeather = {},
                            onOpenSystemMonitor = {},
                            onLaunch = {}
                        )
                    }
                }
            }

            BurstRipple(
                burst = { burst.value },
                frame = chargeFrame,
                shape = shape,
                modifier = Modifier
                    .matchParentSize()
                    .offset {
                        val shake = chargeJitter.value
                        IntOffset(shake.x.roundToInt(), shake.y.roundToInt())
                    }
            )
            val glow = HoverGlow
            Box(
                modifier = Modifier
                    .animatedIslandSize(effectiveWidth, animatedHeight) { w, h ->
                        DpSize(w + glow * 2, h + glow)
                    }
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            val topLeft = coords.localToWindow(Offset.Zero)
                            hoverWindowRect = Rect(
                                topLeft,
                                topLeft + Offset(
                                    coords.size.width.toFloat(),
                                    coords.size.height.toFloat()
                                )
                            )
                        }
                    }
                    .sharingHover { setHovered(it) }
            ) {  }
        }
    }
}

@Composable
private fun WindowsFrost(
    blur: WindowsBackdropBlur,
    strength: Float,
    grainStrength: Float,
    sigmaPx: Float,
    modifier: Modifier = Modifier
) {
    val frame by blur.frame.collectAsState()
    frame?.let {
        Spacer(
            modifier = modifier.frostGlass(it, sigmaPx, strength, grainStrength)
        )
    }
}

private val GlassEffect: RuntimeEffect by lazy {
    RuntimeEffect.makeForShader(
        """
        uniform shader content;
        uniform float saturation;
        uniform float haze;
        half4 main(float2 coord) {
            half4 color = content.eval(coord);
            half luma = dot(color.rgb, half3(0.2126, 0.7152, 0.0722));
            half3 leveled = half3(luma) + (color.rgb - half3(luma)) * half(saturation);
            half3 hazed = leveled + (half3(1.0) - leveled) * half(haze);
            return half4(hazed, color.a);
        }
        """.trimIndent()
    )
}

private fun Modifier.frostGlass(
    bitmap: ImageBitmap,
    sigmaPx: Float,
    strength: Float,
    grainStrength: Float
): Modifier = drawBehind {
    val skia = drawContext.canvas.nativeCanvas
    val imageShader = bitmap.asSkiaBitmap().makeShader(
        FilterTileMode.CLAMP,
        FilterTileMode.CLAMP,
        SamplingMode.LINEAR
    )
    val builder = RuntimeShaderBuilder(GlassEffect)
    builder.child("content", imageShader)
    builder.uniform("saturation", GlassSaturation)
    builder.uniform("haze", GlassHaze)
    val shader = builder.makeShader()
    val fillPaint = Paint().apply {
        this.shader = shader
        alpha = (frostAlpha(strength) * 255f).roundToInt().coerceIn(0, 255)
    }
    val layerPaint = Paint().apply {
        if (sigmaPx >= MinGpuBlurPx) {
            imageFilter = ImageFilter.makeBlur(sigmaPx, sigmaPx, FilterTileMode.CLAMP)
        }
    }
    try {
        skia.saveLayer(null, layerPaint)
        try {
            skia.drawRect(org.jetbrains.skia.Rect.makeWH(size.width, size.height), fillPaint)
        } finally {
            skia.restore()
        }
    } finally {
        fillPaint.close()
        layerPaint.close()
        shader.close()
        builder.close()
        imageShader.close()
    }
    if (grainStrength > 0f) {
        drawRect(brush = IslandSurface.grainBrush, alpha = IslandSurface.grainAlpha(grainStrength))
    }
}

private const val MinGpuBlurPx = 0.15f
private const val FrostGrainScale = 0.4f
private const val GlassSaturation = 1.2f
private const val GlassHaze = 0.03f

private fun frostAlpha(strength: Float): Float {
    val t = (strength / FrostFadeFloor).coerceIn(0f, 1f)
    return FrostMinAlpha + (1f - FrostMinAlpha) * t * t * (3f - 2f * t)
}

private const val FrostMinAlpha = 0.22f
private const val FrostFadeFloor = 0.3f

private fun Modifier.animatedIslandSize(
    width: State<Dp>,
    height: State<Dp>,
    transform: (Dp, Dp) -> DpSize = { w, h -> DpSize(w, h) }
): Modifier = layout { measurables, constraints ->
    val target = transform(width.value, height.value)
    val w = target.width.roundToPx().coerceIn(constraints.minWidth, constraints.maxWidth)
    val h = target.height.roundToPx().coerceIn(constraints.minHeight, constraints.maxHeight)
    val child = measurables.measure(
        constraints.copy(minWidth = w, maxWidth = w, minHeight = h, maxHeight = h)
    )
    layout(w, h) { child.place(0, 0) }
}

private const val WelcomeHoldMs = 2_600L

private const val NoticeDisplayMs = 5_000L

private val NoticeFloatGap = 14.dp

private val OutlinePad = 2.dp

private fun windowRectOf(coords: LayoutCoordinates?): java.awt.Rectangle? {
    if (coords == null || !coords.isAttached) return null
    val offset = coords.localToWindow(Offset.Zero)
    val size = coords.size
    return java.awt.Rectangle(offset.x.roundToInt(), offset.y.roundToInt(), size.width, size.height)
}

