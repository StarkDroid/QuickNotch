package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkOut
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
import androidx.compose.ui.graphics.Color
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
import kotlin.math.sin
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
            weather?.let {
                WeatherQuickChip(
                    data = it,
                    fahrenheit = fahrenheit,
                    tint = tint
                )
            }
        }
        if (clock.showDate) {
            ClockTextFrame(
                text = formatClockDate(clock.dateFormat, now),
                color = tint.copy(alpha = 0.92f),
                weight = FontWeight.Medium
            )
        }
        if (clock.showDate && clock.showTime) {
            ClockTextFrame(
                text = stringResource(Res.string.clock_date_separator),
                color = tint.copy(alpha = 0.45f),
                weight = FontWeight.Medium
            )
        }
        if (clock.showTime) {
            ClockTextFrame(
                text = formatClockTime(clock.clock24Hour, now),
                color = tint,
                weight = FontWeight.SemiBold
            )
        }
        // Connected device battery right beside the date/time stamps, gated
        // by the same quickview indicator toggle as the music-state battery.
        BurstIndicator(visible = battery != null) {
            battery?.let { AudioBatteryRing(it, Modifier.size(IndicatorFrame)) }
        }
        // The machine's own battery (laptops): the same ring design, gated by
        // its own collapsed-only toggle, and shown only beside the clock.
        BurstIndicator(visible = deviceBattery != null) {
            deviceBattery?.let { current ->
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
            aiAgent?.let { AgentLevelRing(it, aiTokenSoftCap, Modifier.size(IndicatorFrame)) }
        }
        // Unread notifications cap the row, farthest right, past the rings —
        // the bell + badge mirror the macOS Dock's badge count and only render
        // while that count is readable.
        BurstIndicator(visible = notificationCount != null) {
            notificationCount?.let { NotificationIndicator(count = it, tint = tint) }
        }
        // The calendar badge caps the row. It lives in this branch too or the
        // pill disagrees with its own sizer: quickViewIndicatorSlots counts the
        // slot whenever a count exists, so a branch that does not draw it widens
        // the notch and shows nothing -- pitfall 15, again.
        BurstIndicator(visible = calendarEventCount > 0) {
            CalendarDayIndicator(count = calendarEventCount)
        }
    }
}

/**
 * An indicator with a directional particle burst on every visibility flip:
 * appearing, sparks converge from the edges into the element as it fades and
 * scales up; disappearing (toggle-off/data-loss), the element dissolves into
 * sparks scattering outward. The layout size animates with the fade (expand/
 * shrink), so the row and pill width glide instead of snapping when an
 * indicator comes or goes.
 */
@Composable
internal fun BurstIndicator(
    visible: Boolean,
    tint: Color = Color.White,
    content: @Composable () -> Unit
) {
    val burst = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        burst.snapTo(0f)
        burst.animateTo(
            1f,
            tween(
                BurstDurationMs,
                easing = if (visible) FastOutSlowInEasing else LinearOutSlowInEasing
            )
        )
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(320)) +
            scaleIn(initialScale = 0.65f, animationSpec = tween(500, easing = FastOutSlowInEasing)) +
            expandIn(
                expandFrom = Alignment.CenterStart,
                animationSpec = tween(BurstDurationMs, easing = FastOutSlowInEasing)
            ),
        exit = fadeOut(tween(380)) +
            scaleOut(targetScale = 0.6f, animationSpec = tween(500, easing = FastOutSlowInEasing)) +
            shrinkOut(
                shrinkTowards = Alignment.CenterStart,
                animationSpec = tween(BurstDurationMs, easing = FastOutSlowInEasing)
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
            Canvas(Modifier.matchParentSize()) {
                val progress = burst.value
                if (progress > 0f && progress < 1f) {
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val maxRadius = minOf(size.width, size.height) / 2f
                    for (i in 0 until BurstParticleCount) {
                        val seed = ((i * 2654435761L) % 1000L) / 1000f
                        val angle = (i.toFloat() / BurstParticleCount) * 2f * Math.PI.toFloat() + seed * 0.9f
                        val reach = maxRadius * (0.65f + seed * 0.75f)
                        // Appearing: sparks start scattered and converge to centre.
                        // Disappearing: sparks start at centre and scatter out.
                        val dist = if (visible) reach * (1f - progress) else reach * progress
                        val alpha = if (visible) progress else 1f - progress
                        drawCircle(
                            color = tint.copy(alpha = alpha * 0.95f),
                            radius = size.minDimension * 0.075f * (0.6f + seed * 0.7f) *
                                (1f - progress * 0.35f),
                            center = androidx.compose.ui.geometry.Offset(
                                centerX + cos(angle) * dist,
                                centerY + sin(angle) * dist
                            )
                        )
                    }
                }
            }
        }
    }
}

private const val BurstDurationMs = 550
private const val BurstParticleCount = 36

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
    Box(
        modifier = Modifier.height(IndicatorFrame),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = weight,
            maxLines = 1
        )
    }
}
