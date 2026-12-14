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

internal object DockLayout {
    val IconPadding: Dp = 4.dp
    val ContentPadding: Dp = 16.dp
    val AlongSafety: Dp = 8.dp
    val ExpandedDepthMargin: Dp = 6.dp
    val CollapsedMargin: Dp = 4.dp

    val SpringOvershootWidth: Dp = 26.dp
    val SpringOvershootHeight: Dp = 12.dp

    const val DragHandleHeightDp: Int = 8

    const val QuickViewWidthDp: Int = 136

    const val ExpandedHeightDp: Int = 78

    val HugMinWidth: Dp = 32.dp

    val HugPadding: Dp = 16.dp

    fun iconSlot(baseIconSize: Dp): Dp = baseIconSize + IconPadding * 2

    val CalendarPageWidth = 348.dp

    val NowPlayingWidth: Dp = 356.dp
    val WeatherPageWidth: Dp = 356.dp
    val SystemPageWidth: Dp = 356.dp

    val NotificationsPageWidth: Dp = 340.dp

    val NoticeWidth: Dp = 300.dp

    val AgentsTileWidth: Dp = 92.dp
    val AgentsTileGap: Dp = 10.dp
    val AgentsPageHeight: Dp = 112.dp

    val LiveCollapsedWidth: Dp = 236.dp

    val GameHudWidth: Dp = 264.dp

    val GameHudHeight: Dp = 30.dp

    val QuickViewIndicatorSlot: Dp = 28.dp
}

@Immutable
internal data class NotchMetrics(
    val island: DpSize,
    val islandCollapsed: DpSize,
    val dockArea: DpSize,
    val window: DpSize = dockArea,
    val edgeGapDp: Int = 0,
    val pageIsland: Map<WidgetPage, DpSize> = emptyMap()
) {
    fun islandFor(isExpanded: Boolean): DpSize = if (isExpanded) island else islandCollapsed

    fun islandForPage(page: WidgetPage): DpSize = pageIsland[page] ?: island
}

internal fun computeNotchMetrics(
    config: NotchConfig,
    favoriteCount: Int,
    musicActive: Boolean = false,
    indicatorSlots: Int = 0,
    calendarActive: Boolean = false,
    weatherActive: Boolean = false,
    systemActive: Boolean = false,
    gameActive: Boolean = false,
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
        if (gameActive) DockLayout.GameHudWidth else 0.dp
    )

    val islandDepth = DockLayout.ExpandedHeightDp.dp + DockLayout.ExpandedDepthMargin

    // A drag handle collapses to a slim, unobtrusive bar rather than the taller
    // pill, so it recedes into the edge when idle.
    val collapsedHeightDp =
        if (config.style == NotchStyle.DRAG_HANDLE) DockLayout.DragHandleHeightDp
        else config.quickViewHeightDp
    val islandCollapsedDepth = collapsedHeightDp.dp + DockLayout.CollapsedMargin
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

internal fun systemPageReady(
    config: NotchConfig,
    hasSnapshot: Boolean,
    hasBattery: Boolean
): Boolean =
    config.widgets.showSystem && hasSnapshot &&
        (config.widgets.anySystemElementVisible ||
            (config.widgets.showSystemBattery && hasBattery))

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
    // The media pill carries no agent ring (agents belong to the QuickView),
    // and the slim drag handle keeps its own narrow sizing.
    return when {
        musicLive -> 0
        config.style == NotchStyle.DRAG_HANDLE -> agentSlots
        else -> notificationSlots + calendarSlots + weatherSlots + agentSlots + batterySlots
    }
}

private fun calendarSlotsFor(config: NotchConfig, calendarEventCount: Int): Int =
    if (config.widgets.showCalendar && config.widgets.showCollapsedCalendar &&
        calendarEventCount > 0) 1 else 0

private fun weatherSlotsFor(config: NotchConfig, weatherVisible: Boolean): Int =
    if (config.widgets.showWeather && config.widgets.showCollapsedWeather &&
        weatherVisible) 2 else 0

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

internal fun pillMorphShape(morph: State<Float>): Shape = GenericShape { size, _ ->
    addPath(pillMorphPath(0f, 0f, size.width, size.height, morph.value))
}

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

internal fun flushBottomRadius(w: Float, h: Float): Float =
    (h * 0.38f).coerceAtMost(w * 0.10f).coerceAtMost(h * 0.5f)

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

internal fun notchCornerRadius(expanded: Boolean, style: NotchStyle): Dp {
    if (style.capsule) return if (expanded) 18.dp else 14.dp
    return if (expanded) 30.dp else 13.dp
}
