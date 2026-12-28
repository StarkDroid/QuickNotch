package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.MediaSession
import com.starkdroid.quicknotch.media.PlaybackState
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.model.VisualiserStyle
import com.starkdroid.quicknotch.weather.WeatherData
import com.starkdroid.quicknotch.model.NotchSurface
import com.starkdroid.quicknotch.media.IslandNotice

@Suppress("LongParameterList", "LongMethod", "CyclomaticComplexMethod")
@Composable
internal fun QuickView(
    style: NotchStyle,
    surface: NotchSurface,
    media: MediaSession?,
    volumePercent: Int?,
    volumeMuted: Boolean? = null,
    battery: AudioDeviceBattery?,
    deviceBattery: SystemBattery?,
    notificationCount: Int?,
    showVolume: Boolean,
    showBattery: Boolean,
    showDeviceBattery: Boolean,
    showWaveform: Boolean = false,
    waveformColor: Color = WaveformWhite,
    visualiserStyle: VisualiserStyle = VisualiserStyle.WAVEFORM,
    waveformHidesTitle: Boolean = false,
    showCalendar: Boolean = false,
    calendarEvent: String? = null,
    calendarEventCount: Int = 0,
    showWeather: Boolean = false,
    weather: WeatherData? = null,
    fahrenheit: Boolean = false,
    discModifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    volumeRingModifier: Modifier = Modifier,
    batteryRingModifier: Modifier = Modifier,
    aiAgent: AiAgentSnapshot? = null,
    notice: IslandNotice? = null,
    clock: ClockPrefs,
    onWrapWidthChange: (Dp?) -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
        if (notice != null) {
            IslandNoticeBanner(notice = notice, surface = surface)
        } else if (style == NotchStyle.DRAG_HANDLE) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(handleTint(surface))
            )
        } else if (media != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                VinylDisc(
                    art = media.artwork,
                    playing = media.state == PlaybackState.PLAYING,
                    size = 20.dp,
                    modifier = discModifier
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (showWaveform && waveformHidesTitle) {
                        MusicWaveform(
                            playing = media.state == PlaybackState.PLAYING,
                            color = waveformColor,
                            style = visualiserStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                        )
                    } else if (showWaveform) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            MarqueeText(
                                text = media.title,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = titleModifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(1.5.dp))
                            MusicWaveform(
                                playing = media.state == PlaybackState.PLAYING,
                                color = waveformColor,
                                style = visualiserStyle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                            )
                        }
                    } else {
                        MarqueeText(
                            text = media.title,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = titleModifier.fillMaxWidth()
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showCalendar) {
                        CalendarDayIndicator(count = calendarEventCount)
                    }
                    val hasLevelRing = (showVolume && volumePercent != null) ||
                        (showBattery && battery != null)
                    if (hasLevelRing) {
                        NowPlayingLevelRings(
                            volumePercent = volumePercent,
                            volumeMuted = volumeMuted,
                            battery = battery,
                            ringSize = 22.dp,
                            interactive = false,
                            showVolume = showVolume,
                            showBattery = showBattery,
                            volumeRingModifier = volumeRingModifier,
                            batteryRingModifier = batteryRingModifier
                        )
                    }
                }
            }
        } else if (calendarEvent != null) {
            MarqueeText(
                text = calendarEvent,
                color = LevelRingGlyph,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
            )
        } else {
            WrapWidthReporter(onWrapWidthChange = onWrapWidthChange) {
                IdleClockRow(
                    clock = clock,
                    tint = islandTint(surface),
                    battery = if (showBattery) battery else null,
                    deviceBattery = if (showDeviceBattery) deviceBattery else null,
                    notificationCount = notificationCount,
                    calendarEventCount = if (showCalendar) calendarEventCount else 0,
                    weather = if (showWeather) weather else null,
                    fahrenheit = fahrenheit,
                    aiAgent = aiAgent,
                )
            }
        }
    }
}

@Composable
private fun WrapWidthReporter(
    onWrapWidthChange: (Dp?) -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier.onSizeChanged { size ->
            onWrapWidthChange(with(density) { size.width.toDp() })
        },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
internal fun rememberMediaNowMs(playing: Boolean): Long {
    var nowMs by remember { mutableStateOf(System.nanoTime() / 1_000_000L) }
    LaunchedEffect(playing) {
        while (playing) {
            delay(250)
            nowMs = System.nanoTime() / 1_000_000L
        }
    }
    return nowMs
}

internal data class NotchOutlineSpec(
    val radius: Dp,
    val roundTop: Boolean,
    val outerPad: Dp = 0.dp
)

private val ProgressOutlineSpring = spring(
    dampingRatio = 0.9f,
    stiffness = 120f,
    visibilityThreshold = 0.0005f
)

@Composable
internal fun NotchProgressOutlineForSession(
    session: MediaSession,
    accent: Color,
    spec: NotchOutlineSpec,
    modifier: Modifier = Modifier
) {
    val nowMs = rememberMediaNowMs(session.state == PlaybackState.PLAYING)
    val target = session.progressFraction(nowMs).coerceIn(0f, 1f)
    val eased by animateFloatAsState(
        targetValue = target,
        animationSpec = ProgressOutlineSpring,
        label = "progressOutline"
    )
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawNotchProgress(spec, eased, accent)
        }
    }
}

@Suppress("LongMethod")
private fun DrawScope.drawNotchProgress(
    spec: NotchOutlineSpec,
    fraction: Float,
    accent: Color
) {
    val f = fraction
    if (f <= 0f) return
    val strokePx = 2.dp.toPx()
    val padPx = spec.outerPad.toPx()
    val w = size.width - padPx * 2f
    val h = size.height - padPx
    if (w <= 0f || h <= 0f) return
    val ox = padPx
    val capsule = spec.roundTop
    val path: Path
    val total: Float
    if (capsule) {
        val r = spec.radius.toPx().coerceAtLeast(0f)
        path = Path().apply {
            moveTo(ox, r)
            lineTo(ox, h - r)
            arcTo(
                rect = Rect(ox, h - 2f * r, ox + 2f * r, h),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            lineTo(ox + w - r, h)
            arcTo(
                rect = Rect(ox + w - 2f * r, h - 2f * r, ox + w, h),
                startAngleDegrees = 90f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
            )
            lineTo(ox + w, r)
        }
        total = (2f * (h - 2f * r) + (w - 2f * r) + Math.PI.toFloat() * r).coerceAtLeast(1f)
    } else {
        val s = flushTopShoulder(w, h)
        val r = flushBottomRadius(w, h)
        path = Path().apply {
            moveTo(ox, 0f)
            quadraticTo(ox + s, 0.5f * s, ox + s, s)
            lineTo(ox + s, h - r)
            quadraticTo(ox + s, h, ox + s + r, h)
            lineTo(ox + w - s - r, h)
            quadraticTo(ox + w - s, h, ox + w - s, h - r)
            lineTo(ox + w - s, s)
            quadraticTo(ox + w - s, 0.5f * s, ox + w, 0f)
        }
        val shoulderLen = kotlin.math.hypot(s, s) * 1.08f
        total = (2f * (shoulderLen + (h - s - r)) +
            (w - 2f * (s + r)) + Math.PI.toFloat() * r).coerceAtLeast(1f)
    }
    drawPath(
        path = path,
        color = accent,
        style = Stroke(
            width = strokePx,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(total * f, total),
                0f
            )
        )
    )
}
