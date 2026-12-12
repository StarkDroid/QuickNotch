package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
        modifier = modifier
            .animateContentSize(animationSpec = tween(350, easing = FastOutSlowInEasing))
            .padding(horizontal = 2.dp, vertical = 4.dp)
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
 * An indicator with a directional particle burst on every visibility flip.
 * Appearing is a smooth assemble: faint sparks converge into the element as
 * it fades/scales/expands in. Disappearing is the statement move: the element
 * holds briefly while a dense burst of larger sparks scatters outward, then
 * dissolves as the layout shrinks — toggle-off/data-loss reads as the element
 * popping into particles, not a plain vanish. Layout size animates with the
 * fade (expand/shrink), so the row and pill width glide throughout.
 */
@Composable
internal fun BurstIndicator(
    visible: Boolean,
    tint: Color = Color.White,
    content: @Composable () -> Unit
) {
    val burst = remember { Animatable(1f) }
    var previousVisible by remember { mutableStateOf(visible) }
    var hasAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasAppeared = true }
    LaunchedEffect(visible) {
        // Only genuine flips animate. Remounts (expanding then collapsing
        // back to the quickview) recompose at the current visibility and
        // must not replay bursts/pops for elements that never changed.
        val wasVisible = previousVisible
        previousVisible = visible
        if (wasVisible != visible) {
            burst.snapTo(0f)
            burst.animateTo(
                1f,
                tween(
                    if (visible) BurstEnterMs else BurstExitMs,
                    easing = if (visible) FastOutSlowInEasing else LinearOutSlowInEasing
                )
            )
        }
    }
    // No expand/shrink here: the row's animateContentSize (IdleClockRow) is
    // the single driver for layout width/spacing, so enter/exit glide through
    // it instead of fighting a second size animation (which read as jagged
    // spacing readjustment when the exiting item was finally removed).
    AnimatedVisibility(
        visible = visible,
        enter = if (hasAppeared) {
            fadeIn(tween(320)) +
                scaleIn(initialScale = 0.75f, animationSpec = tween(500, easing = FastOutSlowInEasing))
        } else {
            androidx.compose.animation.EnterTransition.None
        },
        exit = fadeOut(tween(300, delayMillis = 160)) +
            scaleOut(
                targetScale = 0.85f,
                animationSpec = tween(500, delayMillis = 140, easing = FastOutSlowInEasing)
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
            Canvas(Modifier.matchParentSize()) {
                drawBurstParticles(burst.value, visible, tint)
            }
        }
    }
}

/** Sparks for one burst frame: converging fainter ones in, big scatter out. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBurstParticles(
    progress: Float,
    visible: Boolean,
    tint: Color
) {
    if (progress <= 0f || progress >= 1f) return
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val reachX = size.width / 2f * 1.05f
    val reachY = size.height / 2f * 1.05f
    val count = if (visible) BurstEnterParticleCount else BurstExitParticleCount
    for (i in 0 until count) {
        val seed = ((i * 2654435761L) % 1000L) / 1000f
        val angle = (i.toFloat() / count) * 2f * Math.PI.toFloat() + seed * 0.9f
        val spread = 0.55f + seed * 0.75f
        val dist = if (visible) spread * (1f - progress) else 0.3f + 0.85f * progress
        val alpha = if (visible) progress * 0.55f else 1f - progress
        val radiusScale = if (visible) 0.065f else 0.11f
        drawCircle(
            color = tint.copy(alpha = alpha),
            radius = size.minDimension * radiusScale * (0.6f + seed * 0.7f) * (1f - progress * 0.3f),
            center = androidx.compose.ui.geometry.Offset(
                centerX + cos(angle) * reachX * dist * spread.coerceAtMost(1.15f),
                centerY + sin(angle) * reachY * dist * spread.coerceAtMost(1.15f)
            )
        )
    }
}

private const val BurstEnterMs = 500
private const val BurstExitMs = 650
private const val BurstEnterParticleCount = 24
private const val BurstExitParticleCount = 44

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
