package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.ContentScale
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
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.datasource.MacAppKit
import com.starkdroid.quicknotch.datasource.MacContentBlur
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Point
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

/** Hugs the measured width, bounded by the fixed native window. */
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

/** Root of the overlay: state and choreography; drawing lives in the sibling files. */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalSharedTransitionApi::class)
@Composable
internal fun FloatingNotchOverlay(
    repository: FavoritesRepository,
    media: MediaController,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    /** System master-volume percentage (0-100); null hides the volume chip. */
    volumePercent: Int? = null,
    /** Device mute flag; null when unreadable (no mute affordance). */
    volumeMuted: Boolean? = null,
    /** Connected audio device battery (0-100); null hides the battery chip. */
    battery: AudioDeviceBattery? = null,
    /** The machine's own (laptop) battery; null hides the quickview device ring. */
    deviceBattery: SystemBattery? = null,
    /** Shared widget-pager state (also driven by the Windows AWT wheel listener). */
    pager: OverlayPager,
    /**
     * Reports the touch target in window-client pixels so the window's transparent
     * margin stays click-through; null until measured.
     */
    onTouchTargetChange: (java.awt.Rectangle?) -> Unit = {},
    /**
     * Host AWT window; on macOS used to reconcile the above-menu-bar screen-origin drift.
     */
    awtWindow: java.awt.Window? = null
) {
    val config by repository.config.collectAsState()

    // Calendar reads are rare (a handful a day); collected here because the pill is the only drawer.
    val calendarState by GoogleCalendar.state.collectAsState()
    val calendarRefreshing by GoogleCalendar.refreshing.collectAsState()
    val calendarTick by GoogleCalendar.minuteTick.collectAsState()
    val calendarTicker by GoogleCalendar.ticker.collectAsState()
    val calendarEventCount =
        if (config.widgets.showCalendar) calendarUpcomingCount(calendarState, calendarTick) else 0
    // Weather feeds the chip and the outlook page; the controller polls on its own, so observing never fetches.
    val weatherState by Weather.state.collectAsState()
    val weatherFetching by Weather.fetching.collectAsState()
    val weatherData = (weatherState as? WeatherState.Ready)?.data
    // A failed feed with no cache stays off the wheel, the same rule the calendar page follows.
    val weatherReady = config.widgets.showWeather &&
        (weatherData != null || weatherFetching || weatherState is WeatherState.Loading)
    // The System page joins the wheel only once there is a reading, never as a dead stop.
    val systemState by SystemMetrics.state.collectAsState()
    val systemReady = systemPageReady(config, systemState != null, deviceBattery != null)
    val aiSnapshots by com.starkdroid.quicknotch.datasource.AiAgents.state.collectAsState()
    val lastAiAgent = remember(aiSnapshots) {
        com.starkdroid.quicknotch.datasource.lastUsedAgent(aiSnapshots)
    }
    val aiAgentVisible = config.widgets.showAiAgents && config.widgets.showCollapsedAiAgent &&
        lastAiAgent != null
    val agentsReady = config.widgets.showAiAgents && aiSnapshots.isNotEmpty()
    // The HUD takes the pill's place while a fullscreen game runs; FPS has its own probe
    // so a PresentMon capture never delays a system sample.
    val game by GameDetector.game.collectAsState()
    val fps by FpsProbe.fps.collectAsState()
    // Windows-only, matching the HUD's switches (hidden elsewhere).
    val gameHudVisible = HostPlatform.isWindows && game != null && config.gameHudEnabled
    val favorites by repository.favorites.collectAsState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Fresh launch only: the animated greeting owns the pill until it leaves, then the
    // QuickView crossfades in underneath it.
    var welcomeVisible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(WelcomeHoldMs)
        welcomeVisible = false
    }
    val welcomeText = stringResource(Res.string.welcome_greeting)

    // AWT screen coordinates go stale once macOS parks the island above the menu bar, so track the drift.
    // The native read must stay off this dispatcher: a synchronous EDT to AppKit hop can deadlock both.
    var screenOriginDrift by remember { mutableStateOf<Point?>(null) }
    LaunchedEffect(awtWindow) {
        if (awtWindow != null && HostPlatform.isMac) {
            while (true) {
                val nextDrift = withContext(Dispatchers.IO) {
                    runCatching { MacAppKit.screenOriginDelta(awtWindow!!) }.getOrNull()
                }
                // Keep the last good drift: clearing it on a transient bridge
                // failure would misread the top edge as outside for a whole tick.
                if (nextDrift != null) screenOriginDrift = nextDrift
                delay(350)
            }
        }
    }

    val iconBitmaps = remember { mutableStateMapOf<String, ImageBitmap>() }
    LoadFavoriteIcons(favorites, iconBitmaps)

    val liveSession by media.session.collectAsState()
    val musicLive = isMusicLive(config, liveSession)

    // Unread notification count; null (store unreadable, e.g. no Full Disk Access) hides the bell.
    val notificationCount by NotificationCount.count.collectAsState()

    // Transient island notice (agent finished / mirrored OS notification):
    // banners the collapsed pill, and a hover during the banner lands on its
    // preview page. Turning banners off clears any showing notice.
    val notice by IslandNotices.current.collectAsState()
    val noticeItem: IslandNotice? = notice?.takeIf { config.widgets.showNotificationBanners }
    LaunchedEffect(config.widgets.showNotificationBanners) {
        if (!config.widgets.showNotificationBanners) IslandNotices.dismissCurrent()
    }

    // Re-read the OS accent while the System Accent surface is chosen; the flow dedupes,
    // so only a real colour change rebuilds.
    val accent by SystemAccent.accent.collectAsState()

    var showDock by pager.dockVisible

    // Re-probe on open so the battery chip is never stale. Not keyed on musicLive:
    // a macOS probe launches system_profiler (~150ms) and stuttered on every track start.
    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            AudioBattery.poke()
            SystemBattery.poke()
            SystemMetrics.poke()
        }
    }

    // Hover zone (island + glow): fires Enter/Exit only; the native gate and the collapse
    // hysteresis use the tighter island footprint. The watchdog polls this rect's frozen
    // values rather than a LayoutCoordinates instance, which can go detached for good.
    var hoverWindowRect by remember { mutableStateOf<Rect?>(null) }

    // Installed before the publish below so one onGloballyPositioned feed drives both the
    // click-through region and the Windows blur capture.
    val windowsBlur = remember(awtWindow) { WindowsBackdropBlur.install(awtWindow) }
    val macBlur = remember(awtWindow) { MacContentBlur(awtWindow) }
    DisposableEffect(awtWindow) {
        onDispose { windowsBlur?.close() }
    }
    val calendarConnected = calendarState is CalendarState.Connected
    // The page rides the wheel only while the widget is on and a connection backs it.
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
            // System sits between the dock and the outlook: a glance at the machine, not part of the day pair.
            if (systemReady) add(WidgetPage.System)
            if (weatherReady) add(WidgetPage.Weather)
            // Agents sits right before the calendar: the day pair (agent
            // activity, then the schedule) stays together at the end of the wheel.
            if (agentsReady) add(WidgetPage.Agents)
            // Only with a connection behind it: an empty page would be a dead stop.
            if (calendarReady) add(WidgetPage.Calendar)
            // Last, so a banner arriving mid-hover never shifts the page under
            // the cursor; the hover handler below lands on it explicitly.
            if (noticeItem != null) add(WidgetPage.Notifications)
        }
    }

    fun setHovered(hovered: Boolean) {
        if (!hovered) return
        // Hovering during a banner holds it open on its preview page (the
        // expiry timer below pauses while expanded).
        if (noticeItem != null) {
            pages.indexOf(WidgetPage.Notifications).takeIf { it >= 0 }?.let { index ->
                pager.pageIndex.value = index
            }
        } else if (calendarTicker != null) {
            // Expanding over a ticker consumes the notification and lands on the calendar page.
            GoogleCalendar.dismissTicker()
            pages.indexOf(WidgetPage.Calendar).takeIf { it >= 0 }?.let { index ->
                pager.pageIndex.value = index
            }
        }
        onExpandedChange(true)
    }

    // Pages are always composed; the wheel moves between them and the pager is shared
    // with the Windows AWT listener. One wheel notch = one page.
    LaunchedEffect(pages.size) {
        pager.pageCount = pages.size
        if (pager.pageIndex.value >= pages.size) {
            pager.pageIndex.value = (pages.size - 1).coerceAtLeast(0)
        }
        pager.resetAccum()
    }
    val pagePosition = animateFloatAsState(pager.pageIndex.value.toFloat(), pageSpring(), label = "pagePosition")

    // macOS gets scroll through Compose, Windows only through AWT, so this handler is skipped there.
    // Compose reports rotations, not pixels: scale and sum both axes, Shift+scroll lands on x.
    val composeScrollModifier =
        if (HostPlatform.isWindows) Modifier
        else Modifier.onPointerEvent(PointerEventType.Scroll) { event ->
            val rotations = event.changes.fold(0f) { acc, change ->
                acc + change.scrollDelta.x + change.scrollDelta.y
            }
            pager.consumeWheel(rotations * pager.stepPx)
        }

    // Indicators widen the pill one slot each; derived through the helper the native sizer uses
    // so both agree, and gated to the idle branches.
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
        aiAgentVisible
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
            aiAgentVisible = aiAgentVisible,
            aiAgentCount = if (config.widgets.showAiAgents) aiSnapshots.size else 0
        )
    }
    // Blurred means real backdrop blur where the bridge answers (macOS panel, Windows captured
    // frost) and painted glass where it does not; only the scrim differs between the two.

    // The dock reveal rides MutableTransitionState so the same visibility transition feeds
    // the shared-element morph and the hold-expanded gate below.
    val dockState = remember { MutableTransitionState(false) }
    dockState.targetState = showDock

    // The dock is the island's sibling, so the fading dock is not clipped by the shrinking pill.
    val islandExpanded = isExpanded || dockState.currentState || dockState.targetState
    FrameDiagnosticsSampler(active = islandExpanded)

    // The banner owns the collapsed pill (the welcome greeting and the game
    // HUD still outrank it, outside the QuickView). While the island is
    // expanded — the hover preview — or the greeting is up, the notice is
    // held. A notice that was actually read on the preview page is done:
    // collapsing dismisses it instead of bannering it again (below).
    var viewedNoticeId by remember { mutableStateOf<Long?>(null) }
    val bannerShowing = noticeItem != null && noticeItem.id != viewedNoticeId &&
        !islandExpanded && !gameHudVisible && !welcomeVisible
    LaunchedEffect(noticeItem?.id, islandExpanded, welcomeVisible) {
        val item = noticeItem ?: return@LaunchedEffect
        if (islandExpanded || welcomeVisible) return@LaunchedEffect
        delay(NoticeDisplayMs)
        IslandNotices.dismiss(item.id)
    }

    // Collapse watchdog driven by the real pointer, not Enter/Exit: once the cursor leaves the
    // island the window flips to click-through and stops delivering mouse events, so an Exit can
    // be lost and the notch would stay expanded forever (seen over other apps). Keyed on the
    // visual state and clearing the dock too, so no stuck flag can keep it open.
    LaunchedEffect(islandExpanded) {
        if (!islandExpanded) return@LaunchedEffect
        var outsideMs = 0L
        var settlePolls = 0
        var missingPolls = 0
        while (true) {
            delay(HoverPollMs)
            val rectPx = hoverWindowRect
            // Screen conversion needs the live window origin; before the window
            // is showing there is no origin to convert with (first frames only).
            val windowOrigin = awtWindow?.takeIf { it.isShowing }?.locationOnScreen
            when {
                // No footprint yet (first layout pending): keep polling, but bound
                // the wait so a footprint that never arrives cannot wedge it open.
                rectPx == null || windowOrigin == null -> {
                    missingPolls++
                    if (missingPolls > HoverFootprintTimeoutPolls) {
                        onExpandedChange(false)
                        showDock = false
                        missingPolls = 0
                    }
                }
                // The size spring is still growing from the collapsed pill: give
                // the footprint a few polls to settle before counting outside.
                settlePolls < HoverExpandGracePolls -> settlePolls++
                else -> {
                    missingPolls = 0
                    if (cursorInWindowRect(rectPx, windowOrigin, screenOriginDrift, density.density)) {
                        outsideMs = 0L
                    } else {
                        outsideMs += HoverPollMs
                        if (outsideMs >= config.collapseDelayMs) {
                            onExpandedChange(false)
                            showDock = false
                            // Keep polling instead of breaking: if the key never
                            // toggles (dock exit still running) a re-enter must
                            // still be watched, or the notch stays up unwatched.
                            outsideMs = 0L
                        }
                    }
                }
            }
        }
    }

    // Applies to the collapsed HUD only; the expanded dock keeps the picked material. Not a
    // NotchSurface entry, so the three materials keep their meaning everywhere else.
    val gameTransparent = gameHudVisible && config.transparentInGame && !islandExpanded
    val blurNative = windowsBlur != null || macBlur.available
    // The blurred material follows the surface, not the slider. The slider changes the
    // frost's sigma only; the tint stays fixed so dragging it never just darkens the glass.
    // Zero keeps the same glass but stops the capture entirely.
    val blurSurface = !gameTransparent &&
        config.surface == NotchSurface.TRANSLUCENT &&
        blurNative
    val blurActive = blurSurface && config.blurRadius > BlurRadiusMin
    val blurIntensity = config.blurRadius.coerceIn(BlurRadiusMin, BlurRadiusMax)
    // Windows paints the backdrop in the capture thread, so the painted body must get out of
    // the way; the scrim still goes over it for contrast.
    val frostActive = blurActive && windowsBlur != null
    val surface = remember(config.surface, accent, blurSurface, config.blurTint, gameTransparent) {
        IslandSurface.styleFor(config.surface, accent, blurSurface, config.blurTint, gameTransparent)
    }

    // Wrapping branches report their measured width and the island shrinks to exactly that;
    // fill branches keep the configured width. Hugging is drawn growth, the window never moves.
    var hugWidth by remember { mutableStateOf<Dp?>(null) }
    // Each notice transition starts from a clean measurement: a banner's last
    // reported width must never floor the island after it leaves.
    LaunchedEffect(noticeItem?.id) { hugWidth = null }
    // A banner does not hug: it always opens to one fixed width (below), so
    // the text can truncate instead of squeezing the pill to its gist.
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
    // Reading a notice on the hover preview retires it: once the island
    // collapses it is dismissed, never bannered again for a fresh window.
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
        // A banner always opens to the same width: enough for a readable
        // gist, with the text truncating past it (hover opens the rest).
        // Hugging made short notices a cramped pill and let a lagging
        // measurement skip the expansion entirely.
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
    // Kept as State (not `by`): a composition-phase read recomposes this whole overlay on every
    // spring frame, the dominant jank source. These are read only in layout/snapshot phases.
    // A banner rides the expansion spring on arrival and the collapse spring on
    // exit, so a notice grows and retracts exactly like the notch itself.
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
    // While collapsed on a hugging branch the island must never be narrower
    // than the measured content. The row reports its true width (its own
    // enter/exit transitions animate that width), so flooring at it keeps the
    // island glued to the content on the way up and lets the spring own the
    // glide down; trailing indicators are never clipped mid-toggle.
    // The inputs are read through updated states rather than captured in the
    // remember keys: snapshotFlow consumers (the native blur) hold this State
    // instance for the life of their effect, and a recreated derived state
    // would leave them watching a stale width forever.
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
    // Banner pill morph: the flush style rounds into a floating pill while
    // a banner shows and eases back when it leaves. The pill style is
    // already a pill, so it never morphs; the handle only gains depth
    // (above). Surface and blur follow the morphed silhouette.
    val pillMorphTarget = bannerShowing && config.style == NotchStyle.NOTCH
    val pillMorph = animateFloatAsState(
        targetValue = if (pillMorphTarget) 1f else 0f,
        // The notch's own springs: expansion on arrival, collapse on the way
        // back, so the shape change reads as part of the size change.
        animationSpec = spring(
            dampingRatio = if (pillMorphTarget) 0.62f else 0.72f,
            stiffness = 360f,
            visibilityThreshold = 0.001f
        ),
        label = "pillMorph"
    )
    // Floating gap for the banner: capsule styles already sit off the edge by
    // their window gap, so only the flush notch animates one in. It lifts on
    // arrival and settles back flush as the notice leaves (or a hover opens
    // the preview), landing on whatever style the user picked.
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

    // Publishes the island rect in window-client pixels for click-through; null means the whole
    // window stays interactive. localToWindow is already physical px: scaling again double-scaled it.
    fun publishTouchTarget(coords: LayoutCoordinates?) {
        val rect = windowRectOf(coords)
        onTouchTargetChange(rect)
        windowsBlur?.updateIsland(rect)
    }

    // The dock keeps its expanded footprint while it fades out, so the frost
    // hole must cover it until the reveal animation fully retracts.
    var dockCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    LaunchedEffect(islandExpanded, dockCoordinates) {
        windowsBlur?.paintCover = if (islandExpanded) windowRectOf(dockCoordinates) else null
    }

    // The progress outline straddles the island edge, so its outer half needs a margin that exists
    // before the island is laid out.
    val liveNow = if (musicLive) liveSession else null
    // Needs a live track, a collapsed pill and its toggle; the HUD leaves the ring nothing to belong to.
    val showOutline = !isExpanded && liveNow != null && config.widgets.showProgressBorder &&
        !gameHudVisible
    val outlinePad = if (showOutline) OutlinePad else 0.dp
    // Mirrors notchShape(): capsule rounds every corner, the flush style only the two facing the screen.
    val outlineRadius = notchCornerRadius(islandExpanded, effectiveStyle)

    // Native blur follows the surface, not a toggle; both carriers fail soft to the painted surfaces.
    LaunchedEffect(blurActive, blurIntensity, islandExpanded, effectiveStyle, config.alwaysOnTop) {
        windowsBlur?.setBlur(blurActive, blurIntensity)
        if (blurActive) {
            // Per-frame geometry without per-frame composition: a snapshotFlow relays each spring tick.
            // Keying the effect on the animated sizes restarted it and recomposed the overlay at 60 Hz.
            snapshotFlow { Triple(effectiveWidth.value, animatedHeight.value, noticeFloat.value) }
                .collect { (width, height, top) ->
                    macBlur.apply(true, DpSize(width, height), islandExpanded, effectiveStyle, blurIntensity, top)
                }
        } else {
            macBlur.apply(false, DpSize.Zero, islandExpanded, effectiveStyle, blurIntensity)
        }
    }

    // Reveal the dock with the hover, not after the size spring settles: the dock layer is
    // clipped to the island's animated rect (below), so it can ride the growth instead of
    // appearing a beat late over an already-open pill. The native window keeps its footprint,
    // so there is no resize flash either way.
    // One-shot warm-up: compose and draw the landing page once while the notch is idle,
    // shortly after the welcome, so the first real expansion does not pay the one-time
    // costs (first composition, JIT, shader compilation, font and icon-texture upload)
    // that made it visibly lag while every later expansion was already warm. The pass is
    // alpha-0 and non-interactive; it retires itself the moment the dock really opens.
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
            // Snap the pager to its leading page before the dock fades, so the next expansion
            // re-opens the live activity and the morph reads the now-playing page's bounds.
            pager.pageIndex.value = 0
            showDock = false
        }
    }

    // The real dock and the alpha-0 warm-up pass render through this one host so their
    // page wiring cannot drift apart; only interactivity, shared-element modifiers and
    // callbacks differ between them.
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
            // Every page lays out at its own island size: agents gets its larger
            // size, all others resolve to the shared expanded island they had before.
            pageSizes = pages.associateWith { metrics.islandForPage(it) },
            onRefreshWeather = onRefreshWeather,
            onOpenSystemMonitor = onOpenSystemMonitor,
            onLaunch = onLaunch
        )
    }

    SharedTransitionLayout(modifier = modifier.fillMaxSize()) {
        // Shared-element scope: both surfaces render matching disc/title keys beneath it.
        val sharedScope = this
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            // Only the island resizes; the outer wrapper reserves the progress outline's margin,
            // which the island clip would cut. The pad is zero whenever the outline is off.
            Box(
                modifier = Modifier.animatedIslandSize(effectiveWidth, animatedHeight) { w, h ->
                    DpSize(w + outlinePad * 2, h + outlinePad)
                },
                contentAlignment = Alignment.TopCenter
            ) {
            Box(
                modifier = Modifier
                    // The banner lifts off the edge and settles back; a layout-phase
                    // read so the spring never recomposes the overlay per frame.
                    .offset { IntOffset(0, noticeFloat.value.roundToPx()) }
                    .animatedIslandSize(effectiveWidth, animatedHeight)
                    .onGloballyPositioned { coords ->
                        publishTouchTarget(coords)
                    }
                    .clip(shape)
                    // Windows frost replaces the painted body, so the chain background would double-tint.
                    .then(
                        if (frostActive) {
                            Modifier
                        } else {
                            // The native-blur path (macOS) carries no baked
                            // grain, so the shared grain tile goes under the
                            // tint here; the Windows frost bitmap has it baked
                            // in already. Same texture, same slider curve.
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
                // The captured strip, already inpainted and blurred on the daemon thread, drawn 1:1
                // under the scrim. Its own restart scope, so a 30 fps tick redraws this leaf only.
                val frostBlur = if (frostActive) windowsBlur else null
                if (frostBlur != null) {
                    WindowsFrost(
                        blur = frostBlur,
                        modifier = Modifier.matchParentSize()
                    )
                    // Optional contrast scrim above the frost; the overlay body is skipped
                    // while the captured frame is active, so the tint is drawn here.
                    if (config.blurTint) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .islandSurface(NotchSurface.TRANSLUCENT, null, true, true)
                        )
                    }
                }
                // Launch greeting first: it owns the pill on a fresh start, then leaves
                // so the QuickView can crossfade in below.
                // No enter fade or scale: the greeting writes itself on from
                // progress zero, so a wrapper fade would read as the word
                // fading in instead of being written. Only the exit fades.
                AnimatedVisibility(
                    visible = welcomeVisible && !showDock,
                    enter = EnterTransition.None,
                    exit = fadeOut(tween(180))
                ) {
                    WelcomeGreeting(text = welcomeText)
                }
                // Keep the quickview up until the dock is visible so the two surfaces cross at once;
                // idle slides down like a curtain while the dock scales up from behind it.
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
                // Cover's dominant colour when asked for, white otherwise and with no artwork.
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
                    val activeGame = game
                    if (gameHudVisible && activeGame != null) {
                        // The HUD takes the pill's slot; hovering still expands the dock, so no pointer target.
                        GameHud(
                            game = activeGame,
                            system = systemState,
                            fps = fps,
                            metrics = config.widgets.gameMetrics,
                            transparent = gameTransparent
                        )
                    } else {
                        val collapsedScope = this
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
                            // Collapsed-only: the ticker borrows the media branch's slot, so the morph is unaffected.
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
            // A sibling of the clipped island so the outer half survives; ink is the cover tint,
            // cyan with no cover. Shown only collapsed, the expanded page has its own seekable progress.
            liveNow?.let { session ->
                if (showOutline) {
                    NotchProgressOutlineForSession(
                        session = session,
                        accent = liveSession?.artTint ?: LiveAccent,
                        // Mirrors notchShape(): capsule rounds every corner, the flush style only the
                        // two facing the screen.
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

            // Dock reveal: a fade + scale layer whose visibility doubles as the shared-element scope.
            // Idle uses a pronounced curtain entry from the top edge; live music keeps the gentle pop.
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
                    // The dock is a sibling of the clipped island, so clip it to the same
                    // silhouette: full-bleed page backgrounds (the player's accent wash,
                    // widget tiles) must never spill square corners past the rounded island.
                    .clip(shape)
                    // Clip to the island's *animated* rect, read in the draw phase so a spring
                    // tick redraws only. The dock can then reveal together with the growth —
                    // unveiled by the island edge — instead of waiting for the spring to settle
                    // before showing, which read as expansion lag.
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
                    // Edge denial shake moves the content only: the island
                    // backdrop stays put while the pages nod sideways inside
                    // the clip on the wrapping dock box above, so nothing
                    // spills past the silhouette.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationX = pager.shake.value }
                    ) {
                        DockPagesHost(
                            interactive = showDock,
                            discModifier = sharedScope.nowPlayingSharedElement(NowPlayingDiscKey, dockScope),
                            titleModifier = sharedScope.nowPlayingSharedElement(NowPlayingTitleKey, dockScope),
                            volumeRingModifier = sharedScope.nowPlayingSharedElement(NowPlayingVolumeKey, dockScope),
                            batteryRingModifier = sharedScope.nowPlayingSharedElement(NowPlayingBatteryKey, dockScope),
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

            // The warm-up pass itself (see dockWarmed above): the landing page composed and
            // drawn once at alpha 0, non-interactive, only until the real dock opens.
            if (dockWarmed && !showDock) {
                Box(
                    modifier = Modifier
                        .size(metrics.dockArea.width, metrics.dockArea.height)
                        .graphicsLayer(alpha = 0f)
                        .clip(shape),
                    contentAlignment = Alignment.Center
                ) {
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

            // Hover target is the island plus a small glow, never the whole window, so the notch
            // retracts when the cursor leaves. Must stay the last sibling, sharing pointer input
            // with the dock beneath so its scroll handling and icon clicks keep working.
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
            ) { /* Transparent hover area; draws nothing but stays on top for hit testing. */ }
        }
    }
}

/**
 * Windows backdrop: the captured strip, drawn 1:1 and clipped by the island shape. No scrim or
 * sheen is added, so the slider only changes the blur strength. The frame is read in this leaf
 * only, so a capture tick redraws the island and never recomposes the overlay.
 */
@Composable
private fun WindowsFrost(
    blur: WindowsBackdropBlur,
    modifier: Modifier = Modifier
) {
    val frame by blur.frame.collectAsState()
    frame?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

/**
 * Sizes the node from the given animated states, reading them in the LAYOUT phase: a spring tick
 * re-measures this node only instead of recomposing the island and dock tree every frame.
 */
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

/**
 * How long the launch greeting owns the pill before the QuickView takes over:
 * font load (≤0.7s) plus the ~1.2s write plus a short hold. Kept brisk so
 * the greeting is a hello, not a splash screen.
 */
private const val WelcomeHoldMs = 2_600L

/** How long a notification banner owns the pill before it hands back. */
private const val NoticeDisplayMs = 5_000L

/** Gap above the banner on the flush style, matching the floating pill's edge gap. */
private val NoticeFloatGap = 14.dp

/**
 * Transparent margin the wrapper reserves while the progress outline shows, one stroke width
 * each side, so the ring straddles the edge exactly.
 */
private val OutlinePad = 2.dp

/** Layout coordinates as a window-client pixel rectangle; null while unattached. */
private fun windowRectOf(coords: LayoutCoordinates?): java.awt.Rectangle? {
    if (coords == null || !coords.isAttached) return null
    val offset = coords.localToWindow(Offset.Zero)
    val size = coords.size
    return java.awt.Rectangle(offset.x.roundToInt(), offset.y.roundToInt(), size.width, size.height)
}

