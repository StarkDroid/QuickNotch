@file:Suppress("TooManyFunctions")

package com.starkdroid.quicknotch.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.model.NotchStyle
import java.awt.Insets
import java.awt.Point
import java.awt.Rectangle

/**
 * Layout constants shared by the dock renderer and the window sizer, so
 * the window matches the content. AlongSafety absorbs end-icon fisheye.
 */
internal object DockLayout {
    val IconPadding: Dp = 4.dp
    val ContentPadding: Dp = 16.dp
    val AlongSafety: Dp = 8.dp
    val ExpandedDepthMargin: Dp = 6.dp
    val CollapsedMargin: Dp = 4.dp

    /**
     * Transparent native-window margin outside the target island, so the
     * expand/collapse size spring can overshoot without clipping. The island
     * stays centred/top-aligned inside it and the margin stays click-through.
     */
    val SpringOvershootWidth: Dp = 26.dp
    val SpringOvershootHeight: Dp = 12.dp

    /** Collapsed cross-axis thickness (dp) of the slim drag-handle style. */
    const val DragHandleHeightDp: Int = 8

    /**
     * Collapsed-pill base width; indicator slots widen from here. No longer
     * user-tunable: the branches hug their measured content, so this only
     * floors the formula.
     */
    const val QuickViewWidthDp: Int = 136

    /**
     * Expanded island height. Fixed for the same reason as the width above:
     * every page sizes to its own content inside it.
     */
    const val ExpandedHeightDp: Int = 78

    /**
     * Guard against a zero-size first frame; well under every real branch width.
     */
    val HugMinWidth: Dp = 32.dp

    /**
     * Breathing room around the measured row, total across both ends.
     */
    val HugPadding: Dp = 16.dp

    fun iconSlot(baseIconSize: Dp): Dp = baseIconSize + IconPadding * 2

    /** Five date tiles need their own room when no dock or music page does. */
    val CalendarPageWidth = 348.dp

    /** Along-axis width of the live music page, wide enough for vinyl, metadata and transport. */
    val NowPlayingWidth: Dp = 356.dp
    /**
     * Current conditions + 7 day tiles + today's high/low, precip and UV need
     * the same room as the music page, so the window never clips the outlook.
     */
    val WeatherPageWidth: Dp = 356.dp
    /**
     * Six ring tiles (CPU, GPU, memory, storage, download, upload) each with a
     * value and a caption — the same room the music and weather pages claim, so
     * adding the System page never widens the window beyond its usual maximum.
     */
    val SystemPageWidth: Dp = 356.dp

    /** Floor for the notification preview page, at the shared expanded depth. */
    val NotificationsPageWidth: Dp = 340.dp

    /**
     * Collapsed banner width: one fixed size every notice opens to, so a
     * message always gets room for a readable gist and its text truncates
     * past it instead of squeezing the pill (a hover opens the full preview).
     */
    val NoticeWidth: Dp = 300.dp

    /** Agents page: fixed logo tiles in a row; the island grows to fit however many are configured. */
    val AgentsTileWidth: Dp = 92.dp
    val AgentsTileGap: Dp = 10.dp
    val AgentsPageHeight: Dp = 112.dp

    /**
     * Collapsed pill length once a live session is showing, wide enough for
     * art + marquee title + play/pause in the island's slim cross-section.
     */
    val LiveCollapsedWidth: Dp = 236.dp

    /**
     * Fixed HUD width. The window reserves it always, so starting a game
     * never resizes the native window.
     */
    val GameHudWidth: Dp = 264.dp

    /**
     * Minimum collapsed depth while the HUD shows: value over caption needs a
     * touch more than the 30dp pill, and a user-shrunk quickview must not clip
     * the second line.
     */
    val GameHudHeight: Dp = 30.dp

    /**
     * Extra pill length per indicator: 22dp ring or bell plus 6dp spacing.
     */
    val QuickViewIndicatorSlot: Dp = 28.dp
}

/**
 * The window footprint (in dp) for both the quickview and the expanded
 * dock.
 */
@Immutable
internal data class NotchMetrics(
    /** Visible island when expanded. */
    val island: DpSize,
    /** Visible island when collapsed. */
    val islandCollapsed: DpSize,
    /** Box the dock fills (the island itself for a top-centred notch). */
    val dockArea: DpSize,
    /**
     * Window footprint, at least the widest branch (dock or HUD) plus the
     * transparent spring-overshoot margin, so a game never resizes the window
     * and the expand/collapse spring has room to bounce.
     */
    val window: DpSize = dockArea,
    /**
     * How far the window is floated off the anchored screen edge (points). The
     * gap is applied to the window *position*, not the footprint, so the island
     * hugs the window edge and the gap stays ordinary click-through desktop.
     */
    val edgeGapDp: Int = 0,
    /**
     * Expanded island sizes for pages that outgrow the shared expanded size.
     * Only the agents page needs its own; every other page keeps [island],
     * the size their layouts were built against.
     */
    val pageIsland: Map<WidgetPage, DpSize> = emptyMap()
) {
    fun islandFor(isExpanded: Boolean): DpSize = if (isExpanded) island else islandCollapsed

    fun islandForPage(page: WidgetPage): DpSize = pageIsland[page] ?: island
}

/**
 * Derives the window footprint from config, pin count and whether music
 * is live. The expanded length hugs content, and indicatorSlots widens
 * the collapsed pill per rendered indicator.
 */
internal fun computeNotchMetrics(
    config: NotchConfig,
    favoriteCount: Int,
    musicActive: Boolean = false,
    indicatorSlots: Int = 0,
    calendarActive: Boolean = false,
    weatherActive: Boolean = false,
    systemActive: Boolean = false,
    gameActive: Boolean = false,
    aiAgentVisible: Boolean = false,
    aiAgentCount: Int = 0
): NotchMetrics {
    val calendarActiveWidth = if (calendarActive) DockLayout.CalendarPageWidth else 0.dp
    val base = config.baseIconSizeDp.dp
    val count = favoriteCount.coerceAtLeast(0)

    val appsAlong =
        if (config.widgets.pinnedAppsEnabled) {
            DockLayout.ContentPadding +
                DockLayout.iconSlot(base) * count +
                DockLayout.AlongSafety
        } else 0.dp
    val musicAlong = if (musicActive) DockLayout.NowPlayingWidth else 0.dp
    val weatherAlong = if (weatherActive) DockLayout.WeatherPageWidth else 0.dp
    val systemAlong = if (systemActive) DockLayout.SystemPageWidth else 0.dp
    val alongExpanded = maxOf(appsAlong, musicAlong, calendarActiveWidth, weatherAlong, systemAlong)
    val alongCollapsed = maxOf(
        DockLayout.QuickViewWidthDp.dp + DockLayout.CollapsedMargin +
            DockLayout.QuickViewIndicatorSlot * indicatorSlots.coerceAtLeast(0),
        if (musicActive) DockLayout.LiveCollapsedWidth else 0.dp,
        if (musicActive && aiAgentVisible) {
            DockLayout.LiveCollapsedWidth + DockLayout.QuickViewIndicatorSlot
        } else {
            0.dp
        },
        if (gameActive) DockLayout.GameHudWidth else 0.dp
    )

    val islandDepth = DockLayout.ExpandedHeightDp.dp + DockLayout.ExpandedDepthMargin

    // A drag handle collapses to a slim, unobtrusive bar rather than the taller
    // pill, so it recedes into the edge when idle.
    val collapsedHeightDp =
        if (config.style == NotchStyle.DRAG_HANDLE) DockLayout.DragHandleHeightDp
        else config.quickViewHeightDp
    val islandCollapsedDepth = collapsedHeightDp.dp + DockLayout.CollapsedMargin
    /** Collapsed depth; the game HUD needs its own floor (value over caption). */
    val collapsedDepth = if (gameActive) DockLayout.GameHudHeight else islandCollapsedDepth

    val islandExpanded = DpSize(alongExpanded, islandDepth)
    val islandCollapsed = DpSize(alongCollapsed, collapsedDepth)
    val sizes = pageSizes(alongExpanded, islandDepth, aiAgentCount)

    return NotchMetrics(
        island = islandExpanded,
        islandCollapsed = islandCollapsed,
        dockArea = sizes.dockArea,
        window = sizes.window,
        edgeGapDp = config.style.edgeGapDp,
        pageIsland = sizes.pageIsland
    )
}

private data class PageSizes(
    val pageIsland: Map<WidgetPage, DpSize>,
    val dockArea: DpSize,
    val window: DpSize
)

/**
 * Expanded-page sizes. Only the agents page outgrows the shared expanded
 * island, so it is the only entry here; all other pages fall back to it and
 * keep the exact size they always had. The dock layer and window still
 * reserve the agents size so its island is never clipped by its own window.
 */
private fun pageSizes(
    alongExpanded: Dp,
    islandDepth: Dp,
    aiAgentCount: Int
): PageSizes {
    // One agent fills the ordinary expanded rectangle (the same box the
    // notification preview uses) instead of a lone narrow tile; several keep
    // the tile strip and its extra depth.
    val agentsWidth = when {
        aiAgentCount <= 0 -> 0.dp
        aiAgentCount == 1 -> maxOf(alongExpanded, DockLayout.NotificationsPageWidth)
        else -> DockLayout.AgentsTileWidth * aiAgentCount +
            DockLayout.AgentsTileGap * (aiAgentCount - 1) +
            DockLayout.ContentPadding * 2
    }
    val agentsHeight = if (aiAgentCount > 1) DockLayout.AgentsPageHeight else 0.dp
    // The notification preview rides at the default expanded size: the shared
    // island width whenever pages claim one, floored at the usual page width
    // so a widget-less config still previews readably. Reserved in the window
    // always (like the game HUD), so a banner never resizes the window.
    val notificationsWidth = maxOf(alongExpanded, DockLayout.NotificationsPageWidth)
    val pageIsland = mutableMapOf(
        WidgetPage.Notifications to DpSize(notificationsWidth, islandDepth)
    )
    if (aiAgentCount > 0) {
        pageIsland[WidgetPage.Agents] = DpSize(
            agentsWidth,
            if (aiAgentCount > 1) DockLayout.AgentsPageHeight else islandDepth
        )
    }
    return PageSizes(
        pageIsland = pageIsland,
        dockArea = DpSize(
            maxOf(alongExpanded, agentsWidth, notificationsWidth),
            maxOf(islandDepth, agentsHeight)
        ),
        // The extra margin is transparent: it lets the size spring overshoot without
        // the island being clipped by its own window.
        window = DpSize(
            maxOf(alongExpanded, agentsWidth, notificationsWidth, DockLayout.GameHudWidth) +
                DockLayout.SpringOvershootWidth,
            maxOf(islandDepth, agentsHeight) + DockLayout.SpringOvershootHeight
        )
    )
}

/**
 * Whether the System page joins the wheel: the widget is on, a reading
 * exists, and at least one tile the user enabled can actually draw (the
 * battery tile additionally needs battery hardware in the snapshot).
 */
internal fun systemPageReady(
    config: NotchConfig,
    hasSnapshot: Boolean,
    hasBattery: Boolean
): Boolean =
    config.widgets.showSystem && hasSnapshot &&
        (config.widgets.anySystemElementVisible ||
            (config.widgets.showSystemBattery && hasBattery))

/**
 * Number of indicators the idle quickview renders; both the window sizer
 * and the content must use this or the right icon clips.
 */
fun quickViewIndicatorSlots(
    config: NotchConfig,
    musicLive: Boolean,
    battery: AudioDeviceBattery?,
    deviceBattery: SystemBattery?,
    notificationCount: Int?,
    calendarEventCount: Int,
    weatherVisible: Boolean = false,
    aiAgentVisible: Boolean = false
): Int {
    val agentSlots = if (aiAgentVisible && config.style != NotchStyle.DRAG_HANDLE) 1 else 0
    val notificationSlots =
        if (notificationCount != null && config.widgets.showCollapsedNotifications) 1 else 0
    // The mail badge claims a slot only when it actually draws: a connected
    // calendar with an empty day shows nothing, so it must not widen the pill.
    val calendarSlots = calendarSlotsFor(config, calendarEventCount)
    // The weather chip (glyph + temperature) is ~48dp wide, so it claims two
    // slots — but only while a forecast is loaded; an unlocated feed draws
    // nothing and must not widen the pill (pitfall 15, again).
    val weatherSlots = weatherSlotsFor(config, weatherVisible)
    val batterySlots = listOfNotNull(
        battery.takeIf { config.widgets.showCollapsedBattery },
        deviceBattery.takeIf { config.widgets.showCollapsedDeviceBattery }
    ).size
    // Idle branch: indicators draw whether or not the clock pieces do.
    return if (musicLive || config.style == NotchStyle.DRAG_HANDLE) {
        agentSlots
    } else {
        notificationSlots + calendarSlots + weatherSlots + agentSlots + batterySlots
    }
}

private fun calendarSlotsFor(config: NotchConfig, calendarEventCount: Int): Int =
    if (config.widgets.showCalendar && config.widgets.showCollapsedCalendar &&
        calendarEventCount > 0) 1 else 0

private fun weatherSlotsFor(config: NotchConfig, weatherVisible: Boolean): Int =
    if (config.widgets.showWeather && config.widgets.showCollapsedWeather &&
        weatherVisible) 2 else 0

/**
 * Top-centre position in AWT points. On macOS the notch hugs the true
 * top; edgeGapPx insets capsule styles.
 */
fun overlayScreenLocation(
    windowWidthPx: Int,
    screen: Rectangle,
    insets: Insets,
    hugMenuBar: Boolean,
    edgeGapPx: Int = 0
): Point {
    val left = screen.x + insets.left
    val top = screen.y + if (hugMenuBar) 0 else insets.top
    val right = screen.x + screen.width - insets.right

    val centerX = left + ((right - left) - windowWidthPx) / 2

    return Point(centerX, top + edgeGapPx)
}

/**
 * Capsule styles round every corner. The default flush notch keeps its top
 * corners square on the screen edge and rounds only the two bottom corners
 * generously, so it reads as part of the display rather than a floating pill.
 * The bottom radius is proportional to the laid-out size, so the corners open
 * continuously while the size spring runs instead of flipping between radii.
 */
internal fun notchShape(expanded: Boolean, style: NotchStyle): Shape {
    if (style.capsule) {
        // Round all four corners; a generous radius clamps to a stadium at the
        // slim collapsed height and a soft pill when expanded.
        val corner = if (expanded) 18.dp else 14.dp
        return RoundedCornerShape(corner)
    }
    return GenericShape { size, _ ->
        addPath(flushNotchPath(0f, 0f, size.width, size.height))
    }
}

/**
 * Shape for the flush style while a notification banner morphs it into a
 * pill: at [morph] 0 this is exactly [flushNotchPath]; at 1 the top corners
 * have opened to the stadium end radius and the bottom corners match, so
 * the island reads as a floating pill without the style changing. The end
 * radius tracks the height, so the morph stays a pill at any pill depth.
 */
internal fun pillMorphShape(morph: State<Float>): Shape = GenericShape { size, _ ->
    addPath(pillMorphPath(0f, 0f, size.width, size.height, morph.value))
}

/** The pill-morph silhouette inside [left]..[right] x [top]..[bottom]. */
internal fun pillMorphPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    morph: Float
): Path {
    val w = right - left
    val h = bottom - top
    val path = Path()
    if (w <= 0f || h <= 0f) return path
    val f = morph.coerceIn(0f, 1f)
    val endR = minOf(h, w) * 0.5f
    val topR = endR * f
    val bottomR = flushBottomRadius(w, h) + (endR - flushBottomRadius(w, h)) * f
    path.moveTo(left + topR, top)
    path.lineTo(right - topR, top)
    path.quadraticTo(right, top, right, top + topR)
    path.lineTo(right, bottom - bottomR)
    path.quadraticTo(right, bottom, right - bottomR, bottom)
    path.lineTo(left + bottomR, bottom)
    path.quadraticTo(left, bottom, left, bottom - bottomR)
    path.lineTo(left, top + topR)
    path.quadraticTo(left, top, left + topR, top)
    path.close()
    return path
}

/**
 * Bottom-corner radius of the flush silhouette for a [w]x[h] island, in the
 * same units as the inputs. Shared with the macOS blur mask, which must match
 * the island curve exactly or frost spills past the bottom corners.
 */
internal fun flushBottomRadius(w: Float, h: Float): Float =
    (h * 0.38f).coerceAtMost(w * 0.10f).coerceAtMost(h * 0.5f)

/** The flush notch silhouette inside [left]..[right] x [top]..[bottom]: square top corners, rounded bottom corners. */
internal fun flushNotchPath(left: Float, top: Float, right: Float, bottom: Float): Path {
    val w = right - left
    val h = bottom - top
    return Path().apply {
        if (w > 0f && h > 0f) {
            val bottomR = flushBottomRadius(w, h)
            moveTo(left, top)
            lineTo(right, top)
            lineTo(right, bottom - bottomR)
            quadraticTo(right, bottom, right - bottomR, bottom)
            lineTo(left + bottomR, bottom)
            quadraticTo(left, bottom, left, bottom - bottomR)
            close()
        }
    }
}

/**
 * Border matching [notchShape]. The flush notch is a generic outline, and
 * `Modifier.border` renders generic outlines through an offscreen bitmap that
 * fails on a zero-size first frame, so its rim is stroked directly instead.
 * Capsule styles keep the cheaper rounded border.
 */
internal fun Modifier.notchBorder(
    width: Dp,
    color: Color,
    expanded: Boolean,
    style: NotchStyle,
    pillMorph: State<Float>? = null
): Modifier = when {
    width.value <= 0f -> this
    style.capsule -> border(width, color, RoundedCornerShape(if (expanded) 18.dp else 14.dp))
    else -> drawBehind {
        val stroke = width.toPx()
        val half = stroke / 2f
        if (size.width > stroke && size.height > stroke) {
            val path = pillMorphPath(
                half, half, size.width - half, size.height - half, pillMorph?.value ?: 0f
            )
            drawPath(path, color, style = Stroke(width = stroke))
        }
    }
}

/**
 * Bottom-corner radius for the blur panel and helper region. The flush notch
 * has square top corners, so this mirrors only its bottom corners; capsule
 * styles use their shape radius.
 */
internal fun notchCornerRadius(expanded: Boolean, style: NotchStyle): Dp {
    if (style.capsule) return if (expanded) 18.dp else 14.dp
    return if (expanded) 30.dp else 13.dp
}
