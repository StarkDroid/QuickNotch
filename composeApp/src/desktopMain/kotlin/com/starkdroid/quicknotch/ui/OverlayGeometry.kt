@file:Suppress("TooManyFunctions")

package com.starkdroid.quicknotch.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.MaxPinnedApps
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.model.NotchStyle
import java.awt.Insets
import java.awt.Point
import java.awt.Rectangle

internal object DockLayout {
    val IconPadding: Dp = 7.dp
    val ContentPadding: Dp = 16.dp
    val MinEndGap: Dp = 14.dp
    val MaxEndGap: Dp = 26.dp
    val ExpandedDepthMargin: Dp = 6.dp
    val CollapsedMargin: Dp = 4.dp

    val SpringOvershootWidth: Dp = 26.dp
    val SpringOvershootHeight: Dp = 12.dp

    const val DragHandleHeightDp: Int = 8

    const val QuickViewWidthDp: Int = 136

    val EmptyDockWidth: Dp = 136.dp

    const val ExpandedHeightDp: Int = 78

    val HugMinWidth: Dp = 32.dp

    val HugPadding: Dp = 16.dp

    fun iconSlot(baseIconSize: Dp): Dp = baseIconSize + IconPadding * 2

    fun dockEndGap(count: Int, baseIconSize: Dp): Dp =
        (baseIconSize * 0.42f +
            0.8f.dp * (MaxPinnedApps - count.coerceIn(1, MaxPinnedApps)))
            .coerceIn(MinEndGap, MaxEndGap)

    fun dockWidth(count: Int, baseIconSize: Dp): Dp =
        iconSlot(baseIconSize) * count + (dockEndGap(count, baseIconSize) - IconPadding) * 2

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
            if (count == 0) {
                DockLayout.EmptyDockWidth
            } else {
                DockLayout.dockWidth(count, base)
            }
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

    val collapsedHeightDp =
        if (config.style == NotchStyle.DRAG_HANDLE) DockLayout.DragHandleHeightDp
        else config.quickViewHeightDp
    val islandCollapsedDepth = collapsedHeightDp.dp + DockLayout.CollapsedMargin
    val collapsedDepth = if (gameActive) DockLayout.GameHudHeight else islandCollapsedDepth

    val expandedShoulder =
        if (config.style.capsule) 0.dp else notchShoulderDp(alongExpanded, islandDepth)
    val collapsedShoulder =
        if (config.style.capsule) 0.dp else notchShoulderDp(alongCollapsed, islandCollapsedDepth)
    val islandExpanded = DpSize(alongExpanded + expandedShoulder * 2, islandDepth)
    val islandCollapsed = DpSize(alongCollapsed + collapsedShoulder * 2, collapsedDepth)
    val sizes = pageSizes(islandExpanded.width, islandDepth, aiAgentCount)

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
    val agentsWidth = when {
        aiAgentCount <= 0 -> 0.dp
        aiAgentCount == 1 -> maxOf(alongExpanded, DockLayout.NotificationsPageWidth)
        else -> DockLayout.AgentsTileWidth * aiAgentCount +
            DockLayout.AgentsTileGap * (aiAgentCount - 1) +
            DockLayout.ContentPadding * 2
    }
    val agentsHeight = if (aiAgentCount > 1) DockLayout.AgentsPageHeight else 0.dp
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
    val calendarSlots = calendarSlotsFor(config, calendarEventCount)
    val weatherSlots = weatherSlotsFor(config, weatherVisible)
    val batterySlots = listOfNotNull(
        battery.takeIf { config.widgets.showCollapsedBattery },
        deviceBattery.takeIf { config.widgets.showCollapsedDeviceBattery }
    ).size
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
    val shoulder = flushTopShoulder(w, h) * (1f - f)
    val topInset = endR * f
    val sideInset = shoulder
    val topCurveDepth = shoulder + endR * f
    val bottomR = flushBottomRadius(w, h) + (endR - flushBottomRadius(w, h)) * f
    path.moveTo(left + topInset, top)
    path.lineTo(right - topInset, top)
    path.quadraticTo(right - sideInset, top + 0.5f * shoulder, right - sideInset, top + topCurveDepth)
    path.lineTo(right - sideInset, bottom - bottomR)
    path.quadraticTo(right - sideInset, bottom, right - sideInset - bottomR, bottom)
    path.lineTo(left + sideInset + bottomR, bottom)
    path.quadraticTo(left + sideInset, bottom, left + sideInset, bottom - bottomR)
    path.lineTo(left + sideInset, top + topCurveDepth)
    path.quadraticTo(left + sideInset, top + 0.5f * shoulder, left + topInset, top)
    path.close()
    return path
}

internal fun flushBottomRadius(w: Float, h: Float): Float =
    (h * 0.38f).coerceAtMost(w * 0.10f).coerceAtMost(h * 0.5f)

private const val TopShoulderFactor = 0.026f
private const val TopShoulderMaxHeightFactor = 0.28f

internal fun flushTopShoulder(w: Float, h: Float): Float =
    (w * TopShoulderFactor).coerceAtMost(h * TopShoulderMaxHeightFactor)

internal fun notchShoulderDp(bodyWidth: Dp, height: Dp): Dp =
    minOf(
        bodyWidth * (TopShoulderFactor / (1f - 2f * TopShoulderFactor)),
        height * TopShoulderMaxHeightFactor
    )

internal fun flushNotchPath(left: Float, top: Float, right: Float, bottom: Float): Path =
    pillMorphPath(left, top, right, bottom, 0f)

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

private fun DrawScope.shapePath(
    shape: Shape,
    layoutDirection: LayoutDirection,
    size: Size = this.size
): Path? =
    when (val outline = shape.createOutline(size, layoutDirection, this)) {
        is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
        is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
        is Outline.Generic -> outline.path
    }

internal fun Modifier.liquidGlassRim(shape: Shape): Modifier = drawBehind {
    val path = shapePath(shape, layoutDirection) ?: return@drawBehind
    drawGlassRim(path)
    drawGlassBevel(shape)
    drawGlassShading(path)
}

private fun DrawScope.drawGlassRim(path: Path) {
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.88f),
            0.45f to Color.White.copy(alpha = 0.46f),
            1f to Color.White.copy(alpha = 0.24f)
        ),
        style = Stroke(width = 2.4.dp.toPx())
    )
}

private fun DrawScope.drawGlassBevel(shape: Shape) {
    val inset = 1.6.dp.toPx()
    val innerSize = Size(
        (size.width - inset * 2).coerceAtLeast(1f),
        (size.height - inset * 2).coerceAtLeast(1f)
    )
    val inner = shapePath(shape, layoutDirection, innerSize) ?: return
    inner.translate(Offset(inset, inset))
    drawPath(
        path = inner,
        brush = Brush.verticalGradient(
            0f to Color.Black.copy(alpha = 0.10f),
            0.5f to Color.Black.copy(alpha = 0.16f),
            1f to Color.Black.copy(alpha = 0.34f)
        ),
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun DrawScope.drawGlassShading(path: Path) = clipPath(path) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.20f),
            1f to Color.Transparent,
            endY = size.height * 0.55f
        ),
        size = Size(size.width, size.height * 0.55f)
    )
    val shadeStart = size.height * 0.45f
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.Transparent,
            1f to Color.Black.copy(alpha = 0.26f),
            startY = shadeStart,
            endY = size.height
        ),
        topLeft = Offset(0f, shadeStart),
        size = Size(size.width, size.height - shadeStart)
    )
    drawRect(
        brush = Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.12f),
            1f to Color.Transparent,
            start = Offset.Zero,
            end = Offset(size.width * 0.7f, size.height)
        )
    )
}

internal fun notchCornerRadius(expanded: Boolean, style: NotchStyle): Dp {
    if (style.capsule) return if (expanded) 18.dp else 14.dp
    return if (expanded) 30.dp else 13.dp
}
