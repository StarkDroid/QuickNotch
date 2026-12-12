package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.generated.resources.clock_date_separator
import com.starkdroid.quicknotch.generated.resources.device_battery
import com.starkdroid.quicknotch.generated.resources.device_battery_charging
import com.starkdroid.quicknotch.generated.resources.notification_indicator
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.ClockDateFormat
import com.starkdroid.quicknotch.weather.WeatherData
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import org.jetbrains.compose.resources.stringResource

/**
 * The user-tunable pieces of the quickview idle clock. Derived from
 * [com.starkdroid.quicknotch.model.NotchConfig] at the overlay call site so
 * the pill and the settings tab stay in lock-step.
 */
@Immutable
internal data class ClockPrefs(
    val showDate: Boolean = true,
    val showTime: Boolean = true,
    val clock24Hour: Boolean = false,
    val dateFormat: ClockDateFormat = ClockDateFormat.DD_MMM
)

/** Shared 22dp frame for collapsed-pill indicators. */
internal val IndicatorFrame = 22.dp

internal fun formatClockDate(format: ClockDateFormat, now: LocalDateTime = LocalDateTime.now()): String =
    now.toLocalDate().format(DateTimeFormatter.ofPattern(format.pattern, Locale.getDefault()))

internal fun formatClockTime(clock24Hour: Boolean, now: LocalDateTime = LocalDateTime.now()): String =
    now.toLocalTime().format(DateTimeFormatter.ofPattern(if (clock24Hour) "HH:mm" else "h:mm a", Locale.getDefault()))

/**
 * Idle date/time, refreshed on the minute boundary so it does not drift.
 */
@Composable
internal fun IdleClockRow(
    clock: ClockPrefs,
    tint: Color,
    modifier: Modifier = Modifier,
    battery: AudioDeviceBattery? = null,
    deviceBattery: SystemBattery? = null,
    notificationCount: Int? = null,
    calendarEventCount: Int = 0,
    weather: WeatherData? = null,
    fahrenheit: Boolean = false,
    aiAgent: AiAgentSnapshot? = null,
    aiTokenSoftCap: Long = 1_000_000L,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            val next = LocalDateTime.now()
            now = next
            // Sleep until the next minute boundary (+ a small fudge factor so
            // the wake-up lands just after :00, never just before).
            val msToNextMinute = 60_000L - next.second * 1000L - next.nano / 1_000_000
            delay((msToNextMinute + 150L).coerceIn(1_000L, 60_000L))
        }
    }

    // Last non-null values, so BurstIndicator exits animate the real element
    // instead of the empty content its nullable input becomes on toggle-off.
    val shownWeather = rememberLastNonNull(weather)
    val shownBattery = rememberLastNonNull(battery)
    val shownDeviceBattery = rememberLastNonNull(deviceBattery)
    val shownAgent = rememberLastNonNull(aiAgent)
    val shownNotificationCount = rememberLastNonNull(notificationCount)
    val shownCalendarCount = rememberLastNonNull(calendarEventCount.takeIf { it > 0 })

    // Date, separator, time and the battery ring all occupy the same
    // fixed-height frame, so their vertical centres always coincide no matter
    // what the font's line box reports — the default typography inflates the
    // text box and would otherwise push the glyphs below the ring's centre.
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(horizontal = 2.dp, vertical = 4.dp)
    ) {
        // Current conditions cap the row on the left: glyph + temperature
        // ahead of the date, mirroring how the expanded page leads with now.
        // Hidden until a forecast loads rather than showing a false "--°".
        BurstIndicator(visible = weather != null) {
            shownWeather?.let {
                WeatherQuickChip(
                    data = it,
                    fahrenheit = fahrenheit,
                    tint = tint
                )
            }
        }
        BurstIndicator(visible = clock.showDate) {
            ClockTextFrame(
                text = formatClockDate(clock.dateFormat, now),
                color = tint.copy(alpha = 0.92f),
                weight = FontWeight.Medium
            )
        }
        BurstIndicator(visible = clock.showDate && clock.showTime) {
            ClockTextFrame(
                text = stringResource(Res.string.clock_date_separator),
                color = tint.copy(alpha = 0.45f),
                weight = FontWeight.Medium
            )
        }
        BurstIndicator(visible = clock.showTime) {
            ClockTextFrame(
                text = formatClockTime(clock.clock24Hour, now),
                color = tint,
                weight = FontWeight.SemiBold
            )
        }
        // Connected device battery right beside the date/time stamps, gated
        // by the same quickview indicator toggle as the music-state battery.
        BurstIndicator(visible = battery != null) {
            shownBattery?.let { AudioBatteryRing(it, Modifier.size(IndicatorFrame)) }
        }
        // The machine's own battery (laptops): the same ring design, gated by
        // its own collapsed-only toggle, and shown only beside the clock.
        BurstIndicator(visible = deviceBattery != null) {
            shownDeviceBattery?.let { current ->
                LevelRing(
                    level = current.levelPercent,
                    icon = systemBatteryIcon(current.levelPercent, current.charging),
                    contentDescription = stringResource(
                        if (current.charging) Res.string.device_battery_charging
                        else Res.string.device_battery,
                        current.levelPercent
                    ),
                    modifier = Modifier.size(IndicatorFrame),
                    lowTint = BatteryLowTint
                )
            }
        }
        BurstIndicator(visible = aiAgent != null) {
            shownAgent?.let { AgentLevelRing(it, aiTokenSoftCap, Modifier.size(IndicatorFrame)) }
        }
        // Unread notifications cap the row, farthest right, past the rings —
        // the bell + badge mirror the macOS Dock's badge count and only render
        // while that count is readable.
        BurstIndicator(visible = notificationCount != null) {
            shownNotificationCount?.let { NotificationIndicator(count = it, tint = tint) }
        }
        // The calendar badge caps the row. It lives in this branch too or the
        // pill disagrees with its own sizer: quickViewIndicatorSlots counts the
        // slot whenever a count exists, so a branch that does not draw it widens
        // the notch and shows nothing -- pitfall 15, again.
        BurstIndicator(visible = calendarEventCount > 0) {
            CalendarDayIndicator(count = shownCalendarCount ?: 0)
        }
    }
}

/**
 * The last non-null [value] seen. Exit animations need the outgoing element's
 * data after the input has already gone null (toggle-off), otherwise the
 * exiting content renders empty from its first frame.
 */
@Composable
private fun <T> rememberLastNonNull(value: T?): T? {
    var last by remember { mutableStateOf(value) }
    LaunchedEffect(value) {
        if (value != null) last = value
    }
    return last
}

/**
 * An indicator that turns into particles on disappearance and reassembles
 * from them on appearance. The element dissolves early on the way out while
 * its own area breaks into sparks that scatter and fade; on the way in,
 * sparks converge into the element and it materializes once they have
 * gathered.
 *
 * Width is the only thing the layout slot animates ([expandHorizontally] /
 * [shrinkHorizontally], the latter held until the dissolve has finished).
 * That keeps the row's true width equal to what is drawn: the island hug
 * tracks it frame by frame, so trailing icons are never clipped mid-change.
 */
@Composable
internal fun BurstIndicator(
    visible: Boolean,
    tint: Color = Color.White,
    content: @Composable () -> Unit
) {
    val dissolve = remember { Animatable(1f) }
    var previousVisible by remember { mutableStateOf(visible) }
    // Data often lands moments after the quickview (re)mounts (agent polls,
    // calendar fetch). Those arrivals are not user toggles and must not
    // replay particle animations right as the notch settles back.
    var settling by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(MountBurstGraceMs)
        settling = false
    }
    LaunchedEffect(visible) {
        // Only genuine flips animate: a remount recomposes at the current
        // visibility, and arrivals during the settling window are skipped.
        val wasVisible = previousVisible
        previousVisible = visible
        if (wasVisible != visible && !settling) {
            dissolve.snapTo(0f)
            dissolve.animateTo(
                1f,
                tween(
                    if (visible) BurstEnterMs else BurstExitMs,
                    easing = if (visible) FastOutSlowInEasing else LinearOutSlowInEasing
                )
            )
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = if (settling) {
            androidx.compose.animation.EnterTransition.None
        } else {
            expandHorizontally(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                expandFrom = Alignment.CenterHorizontally,
                // The sparks scatter past the slot; clipping them to it read
                // as a hard rectangle around the dissolve.
                clip = false
            )
        },
        exit = if (settling) {
            androidx.compose.animation.ExitTransition.None
        } else {
            // The slot holds full width while the dissolve plays, then
            // closes; the island spring follows it down without clipping.
            shrinkHorizontally(
                animationSpec = tween(240, delayMillis = BurstExitMs),
                shrinkTowards = Alignment.CenterHorizontally,
                clip = false
            )
        }
    ) {
        DissolvingContent(visible, dissolve.value, tint, content)
    }
}

/**
 * The element itself mid-dissolve: it fades out early on the way out (leaving
 * the sparks to carry the eye) and materializes late on the way in (after the
 * converging sparks), while the spark canvas keeps drawing at full strength.
 */
@Composable
private fun DissolvingContent(
    visible: Boolean,
    progress: Float,
    tint: Color,
    content: @Composable () -> Unit
) {
    Box(contentAlignment = Alignment.Center) {
        val contentAlpha = if (visible) {
            ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f)
        } else {
            (1f - progress / 0.45f).coerceIn(0f, 1f)
        }
        Box(
            Modifier.graphicsLayer {
                alpha = contentAlpha
                val scale = if (visible) {
                    0.8f + 0.2f * contentAlpha
                } else {
                    1f - 0.12f * (1f - contentAlpha)
                }
                scaleX = scale
                scaleY = scale
            }
        ) {
            content()
        }
        Canvas(Modifier.matchParentSize()) {
            drawDissolveSparks(progress, visible, tint)
        }
    }
}

/**
 * Sparks for one dissolve frame, seeded from points across the element's own
 * area. The dispersal rides a radial wave: sparks near the middle leave first
 * and the edge follows a beat later, each arcing out along a curved, softly
 * eased path, so the element melts into a drifting cloud rather than popping
 * as one synchronized burst. Reappearing runs the same motion in reverse.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDissolveSparks(
    progress: Float,
    visible: Boolean,
    tint: Color
) {
    if (progress <= 0f || progress >= 1f) return
    val count = if (visible) SparkEnterCount else SparkExitCount
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val halfW = size.width / 2f
    val halfH = size.height / 2f
    val unit = size.minDimension
    for (i in 0 until count) {
        // Origins fill the element's own inscribed ellipse. Sampling a
        // rectangle here left the cloud with a hard rectangular envelope,
        // which read as a box around the animation.
        val angle = hash01(i, 1) * TwoPi
        val radial = sqrt(hash01(i, 2))
        val originX = cos(angle) * radial * halfW * 0.95f
        val originY = sin(angle) * radial * halfH * 0.95f
        // Ripple delay: sparks near the middle leave first and the rim
        // follows, with jitter so the wave front is soft, not a clean ring.
        val delay = (radial * 0.5f + hash01(i, 3) * 0.14f).coerceAtMost(0.64f)
        val local = ((progress - delay) / (1f - delay)).coerceIn(0f, 1f)
        // Smoothstep: the cloud gathers speed gently and lands softly.
        val eased = local * local * (3f - 2f * local)
        val dir = angle + (hash01(i, 4) - 0.5f) * 0.8f
        // Lobed reach makes the cloud boundary itself undulate.
        val reach = unit * (0.55f + hash01(i, 5) * 1.5f) * (0.8f + 0.4f * sin(angle * 3f + 1.7f))
        val distance = if (visible) reach * (1f - eased) else reach * eased
        // Two offsets across the direction of travel: a slow arc plus a
        // sinusoidal sway, so paths curve and snake rather than run straight.
        val arc = (hash01(i, 6) - 0.5f) * unit * 0.8f * sin(local * Math.PI.toFloat())
        val sway = sin(local * TwoPi + hash01(i, 7) * TwoPi) * unit * 0.1f * local
        val lateral = arc + sway
        // Rim sparks start fainter and each has its own fade speed, so the
        // cloud thins out toward its edge instead of ending on a line.
        val fadeSpeed = 0.7f + hash01(i, 8) * 0.8f
        val alpha = (if (visible) {
            sin(eased * Math.PI.toFloat())
        } else {
            (1f - eased).pow(fadeSpeed)
        }) * (1f - radial * 0.5f) * 0.8f
        val radius = unit * (0.010f + hash01(i, 9) * 0.020f) * (1f - eased * 0.5f)
        drawCircle(
            color = tint.copy(alpha = alpha),
            radius = radius,
            center = Offset(
                centerX + originX + cos(dir) * distance - sin(dir) * lateral,
                centerY + originY + sin(dir) * distance + cos(dir) * lateral
            )
        )
    }
}

/** Stable per-spark pseudo-random value in [0, 1]; same seed, same frame. */
private fun hash01(i: Int, salt: Int): Float {
    var x = i * 374761393 + salt * 668265263
    x = (x xor (x ushr 13)) * 1274126177
    x = x xor (x ushr 16)
    return (x and 0xFFFF) / 65535f
}

private const val BurstEnterMs = 540
private const val BurstExitMs = 720
private const val SparkEnterCount = 100
private const val SparkExitCount = 160
private const val MountBurstGraceMs = 1_200L
private const val TwoPi = 6.2831855f
private const val ClockTickMs = 420

/**
 * Bell with an unread badge capped at 99+; hidden while the store is
 * unreadable.
 */
@Composable
internal fun NotificationIndicator(
    count: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(IndicatorFrame), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = AppIcons.Bell,
            contentDescription = stringResource(Res.string.notification_indicator),
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
        if (count > 0) {
            CountBadge(
                count = count,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp)
            )
        }
    }
}

/**
 * Centres a clock fragment in the ring's frame; a tight line height keeps
 * it on the centreline.
 */
@Composable
private fun ClockTextFrame(
    text: String,
    color: Color,
    weight: FontWeight
) {
    val dissolve = remember { Animatable(1f) }
    var shown by remember { mutableStateOf(text) }
    var leaving by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(text) {
        // The minute tick turns the clock over: the outgoing string scatters
        // into particles while the incoming one assembles from them.
        if (text != shown) {
            leaving = shown
            shown = text
            dissolve.snapTo(0f)
            dissolve.animateTo(1f, tween(ClockTickMs, easing = FastOutSlowInEasing))
            leaving = null
        }
    }
    Box(
        modifier = Modifier.height(IndicatorFrame),
        contentAlignment = Alignment.Center
    ) {
        val line: @Composable (String, Float) -> Unit = { value, alpha ->
            Text(
                text = value,
                color = color.copy(alpha = color.alpha * alpha),
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = weight,
                maxLines = 1
            )
        }
        val progress = dissolve.value
        leaving?.let { old -> line(old, 1f - (progress / 0.5f).coerceIn(0f, 1f)) }
        line(shown, ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f))
        Canvas(Modifier.matchParentSize()) {
            if (progress <= 0f || progress >= 1f) return@Canvas
            if (progress < 0.5f) {
                drawDissolveSparks(progress * 2f, visible = false, tint = color)
            } else {
                drawDissolveSparks((progress - 0.5f) * 2f, visible = true, tint = color)
            }
        }
    }
}
