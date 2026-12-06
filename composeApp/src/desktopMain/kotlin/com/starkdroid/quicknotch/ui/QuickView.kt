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
import androidx.compose.ui.geometry.Offset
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
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.music_audio_device
import com.starkdroid.quicknotch.generated.resources.music_battery
import com.starkdroid.quicknotch.generated.resources.music_volume
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.MediaSession
import com.starkdroid.quicknotch.media.PlaybackState
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.model.VisualiserStyle
import com.starkdroid.quicknotch.weather.WeatherData
import com.starkdroid.quicknotch.model.WaveformTint
import com.starkdroid.quicknotch.model.NotchSurface
import org.jetbrains.compose.resources.stringResource

/**
 * Collapsed island: live media, idle clock with optional rings, or the idle
 * dots. The drag style shows a grabber.
 */
@Composable
internal fun QuickView(
    style: NotchStyle,
    surface: NotchSurface,
    media: MediaSession?,
    volumePercent: Int?,
    /** Master mute flag; null when unreadable, which reads as "not muted". */
    volumeMuted: Boolean? = null,
    battery: AudioDeviceBattery?,
    deviceBattery: SystemBattery?,
    notificationCount: Int?,
    showVolume: Boolean,
    showBattery: Boolean,
    showDeviceBattery: Boolean,
    /**
     * Equalizer bars under the title (live media only, collapsed only). The
     * caller also hides the outside progress border while this is on, so the
     * bars get the pill's full attention.
     */
    showWaveform: Boolean = false,
    /** Album-art-derived or white; see [WaveformTint]. */
    waveformColor: Color = WaveformWhite,
    /** Which bar geometry the collapsed visualiser draws; see [VisualiserStyle]. */
    visualiserStyle: VisualiserStyle = VisualiserStyle.WAVEFORM,
    /**
     * Waveform-only layout: the song name is dropped and the analyser takes the
     * whole title frame, so the live pill reads as disc + bars + level rings.
     */
    waveformHidesTitle: Boolean = false,
    /**
     * Live event title for the ticker and the day's count for the badge; both
     * are optional.
     */
    showCalendar: Boolean = false,
    calendarEvent: String? = null,
    calendarEventCount: Int = 0,
    /**
     * Current-conditions chip (collapsed idle pill only): condition glyph +
     * temperature left of the date. Null until a forecast loads, which hides
     * the chip rather than showing a false reading.
     */
    showWeather: Boolean = false,
    weather: WeatherData? = null,
    fahrenheit: Boolean = false,
    /** Shared-element morph modifiers for the live-activity disc/title/rings. */
    discModifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    volumeRingModifier: Modifier = Modifier,
    batteryRingModifier: Modifier = Modifier,
    clock: ClockPrefs,
    /**
     * Reports the width of wrapping branches only; measuring the fill branches
     * would read the island into itself.
     */
    onWrapWidthChange: (Dp?) -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
        if (style == NotchStyle.DRAG_HANDLE) {
            // A single slim grabber line — the whole point of the handle is to
            // stay out of the way until it is pulled open.
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(handleTint(surface))
            )
        } else if (media != null) {
            // Disc left, title centred, volume and device battery right; the pill is
            // not interactive, so no transport here.
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    // 6dp of edge air: at 2dp the disc and the right-hand
                    // rings sat visually welded to the pill's outline.
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                // Same vinyl treatment as the expanded page's disc — art on a
                // grooved disc with a spindle hub, gently rotating while
                // playing — so the two morph without a style change mid-flight.
                VinylDisc(
                    art = media.artwork,
                    playing = media.state == PlaybackState.PLAYING,
                    size = 20.dp,
                    modifier = discModifier
                )
                // The title shares the rings' 22dp frame; with the waveform on, title and
                // bars stack inside it.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (showWaveform && waveformHidesTitle) {
                        // No title, no band split: the analyser owns the frame,
                        // 18dp of it (a hair under the full 22 so the capsules
                        // still breathe inside the pill). The Box centre-aligns
                        // it, so the bars sit on the same centreline as the disc
                        // and the rings.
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
                    if (showVolume && volumePercent != null) {
                        // Mirror the expanded page exactly: a muted system
                        // reads as level 0 with a dimmed glyph and ring, so the
                        // collapsed pill and the music player never disagree
                        // about whether you can hear anything.
                        val mutedNow = volumeMuted == true
                        LevelRing(
                            level = if (mutedNow) 0 else volumePercent,
                            icon = volumePainter(),
                            contentDescription = stringResource(Res.string.music_volume),
                            modifier = volumeRingModifier.size(22.dp),
                            tint = if (mutedNow) LevelRingGlyph.copy(alpha = 0.4f) else LevelRingGlyph,
                            ringColor = if (mutedNow) LevelRingGlyph.copy(alpha = 0.3f) else LevelRingGlyph
                        )
                    }
                    if (showBattery && battery != null) {
                        LevelRing(
                            level = battery.levelPercent,
                            icon = batteryPainter(battery.isAudio),
                        badgeCount = battery.connectedCount.takeIf { it > 1 },
                            contentDescription = stringResource(
                                Res.string.music_battery,
                                battery.name?.takeIf { it.isNotBlank() }
                                    ?: stringResource(Res.string.music_audio_device)
                            ),
                            modifier = batteryRingModifier.size(22.dp),
                            lowTint = BatteryLowTint,
                            lowThreshold = BatteryLowThreshold
                        )
                    }
                }
            }
        } else if (calendarEvent != null) {
            // A calendar event takes the middle slot while it is live, so an
            // idle pill still reads as the clock-or-dots row it always was —
            // just with the meeting's name scrolling in the space the clock
            // used. Sits below the media branch deliberately: music playing
            // always wins the pill, and the ticker waits its turn.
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
        } else if (clock.showDate || clock.showTime) {
            // Idle clock: date / time replace the dots while nothing plays.
            // Depending on the chosen format and pill width the whole phrase
            // usually fits; the pill clips rather than stretching.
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
                )
            }
        } else {
            // Idle dots; the notification bell, when readable, caps the row.
            WrapWidthReporter(onWrapWidthChange = onWrapWidthChange) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                val dot = islandTint(surface)
                Box(Modifier.size(5.dp).clip(CircleShape).background(dot.copy(alpha = 0.28f)))
                Box(
                    Modifier
                        .size(width = 18.dp, height = 5.dp)
                        .clip(CircleShape)
                        .background(dot.copy(alpha = 0.16f))
                )
                Box(Modifier.size(5.dp).clip(CircleShape).background(dot.copy(alpha = 0.28f)))
                if (notificationCount != null) {
                    NotificationIndicator(count = notificationCount, tint = dot.copy(alpha = 0.8f))
                }
                if (showCalendar) {
                    CalendarDayIndicator(count = calendarEventCount)
                }
                }
            }
        }
    }
}

/**
 * Reports a wrapping row's content width, including its insets, to the
 * island sizer.
 */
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

/**
 * Local 250 ms clock; keeping it here stops the 4 Hz tick from recomposing
 * the overlay.
 */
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

/** Island corner rule plus the wrapper margin the progress ring straddles. */
internal data class NotchOutlineSpec(
    /** Bottom-corner radius of the island shape; mirrors [notchShape]. */
    val radius: Dp,
    /** Capsule styles round the top corners too; the flush style keeps them square. */
    val roundTop: Boolean,
    /**
     * Transparent margin around the island the ring's canvas sits in: the ring
     * straddles the island's edge — half over the island, half over the margin
     * — instead of insetting inside the clip.
     */
    val outerPad: Dp = 0.dp
)

/** A soft follow for the 250 ms progress clock; no overshoot on playback. */
private val ProgressOutlineSpring = spring(
    dampingRatio = 0.9f,
    stiffness = 120f,
    visibilityThreshold = 0.0005f
)

/** Playback progress tracing the island's own outline, owning its 250 ms clock. */
@Composable
internal fun NotchProgressOutlineForSession(
    session: MediaSession,
    /** Album-art color (or the live accent with no cover); the border's ink. */
    accent: Color,
    /** Island corner rule + the wrapper margin the ring straddles. */
    spec: NotchOutlineSpec,
    modifier: Modifier = Modifier
) {
    val nowMs = rememberMediaNowMs(session.state == PlaybackState.PLAYING)
    val target = session.progressFraction(nowMs).coerceIn(0f, 1f)
    // Gradual sweep: the 250 ms clock steps discretely, so a soft spring eases
    // each step into the next. Read ONLY inside the draw lambda below, so the
    // animation schedules redraws of this one Canvas and never recomposes
    // anything — not even this leaf.
    val eased by animateFloatAsState(
        targetValue = target,
        animationSpec = ProgressOutlineSpring,
        label = "progressOutline"
    )
    // Plain overlay, no pointer modifiers: contributes no hit node (pitfall 24),
    // and draws nothing of its own besides the outline stroke.
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawNotchProgress(spec, eased, accent)
        }
    }
}

/** Length of a cubic Bezier segment, sampled along the curve. */
private fun cubicLength(
    from: Offset,
    control1: Offset,
    control2: Offset,
    to: Offset
): Float {
    var length = 0f
    var px = from.x
    var py = from.y
    val steps = 12
    for (i in 1..steps) {
        val t = i / steps.toFloat()
        val u = 1f - t
        val x = u * u * u * from.x + 3f * u * u * t * control1.x +
            3f * u * t * t * control2.x + t * t * t * to.x
        val y = u * u * u * from.y + 3f * u * u * t * control1.y +
            3f * u * t * t * control2.y + t * t * t * to.y
        val dx = x - px
        val dy = y - py
        length += kotlin.math.sqrt(dx * dx + dy * dy)
        px = x
        py = y
    }
    return length
}

@Suppress("LongMethod")
private fun DrawScope.drawNotchProgress(
    spec: NotchOutlineSpec,
    fraction: Float,
    accent: Color
) {
    val f = fraction
    if (f <= 0f) return
            // The stroke rides CENTRED on the island's edge: the island's own
            // clip would cut the outer half, so this canvas lives in the
            // padded wrapper as the island's sibling, with the island's
            // top-left at (pad, 0) — pad each side, flush at the top where the
            // island hugs the screen edge.
            val strokePx = 2.dp.toPx()
            val padPx = spec.outerPad.toPx()
            val w = size.width - padPx * 2f
            val h = size.height - padPx
            if (w <= 0f || h <= 0f) return
            val ox = padPx
            // Top edge of the island in canvas coords (flush, no top margin).
            val oy = 0f
            val capsule = spec.roundTop
            // The flush notch's bottom radius and shoulders are proportional to
            // the island, exactly as in notchShape; capsule styles use their
            // fixed shape radius and square top corners.
            val r = if (capsule) {
                spec.radius.toPx().coerceAtLeast(0f)
            } else {
                (h * 0.30f).coerceAtMost(w * 0.08f).coerceAtLeast(0f)
            }
            val top = if (capsule) r else 0f
            val inset = if (capsule) 0f else (w * 0.055f).coerceAtMost(h * 0.55f)
            val shoulder = if (capsule) {
                top
            } else {
                (h * 0.32f).coerceAtMost((h - r) * 0.9f)
            }
            // Perimeter from the island's top-left clockwise; Android angles run
            // clockwise, so the bottom quarters sweep negative. The flush style
            // starts at its shoulder inset and ends at the matching inset, so
            // the ring traces the visible silhouette instead of the screen edge.
            val path = Path().apply {
                if (capsule) {
                    moveTo(ox, oy + top)
                } else {
                    moveTo(ox + inset, oy)
                    cubicTo(
                        ox + inset * 0.18f, oy,
                        ox, oy + shoulder * 0.45f,
                        ox, oy + shoulder
                    )
                }
                lineTo(ox, oy + h - r)
                arcTo(
                    rect = Rect(ox, oy + h - 2f * r, ox + 2f * r, oy + h),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = -90f,
                    forceMoveTo = false
                )
                lineTo(ox + w - r, oy + h)
                arcTo(
                    rect = Rect(ox + w - 2f * r, oy + h - 2f * r, ox + w, oy + h),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = -90f,
                    forceMoveTo = false
                )
                lineTo(ox + w, oy + shoulder)
                if (!capsule) {
                    cubicTo(
                        ox + w, oy + shoulder * 0.45f,
                        ox + w - inset * 0.18f, oy,
                        ox + w - inset, oy
                    )
                }
            }
            // Analytic length for the dash: the capsule's straights plus its
            // corner arcs, or the flush notch's shoulders sampled along the
            // same cubic the path uses.
            val shoulderLength = if (capsule) {
                0f
            } else {
                cubicLength(
                    Offset(ox + inset, oy),
                    Offset(ox + inset * 0.18f, oy),
                    Offset(ox, oy + shoulder * 0.45f),
                    Offset(ox, oy + shoulder)
                )
            }
            val straights = 2f * (h - shoulder - r) + (w - 2f * r)
            val total = (straights + 2f * shoulderLength + Math.PI.toFloat() * r).coerceAtLeast(1f)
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
