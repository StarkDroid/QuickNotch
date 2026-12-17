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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.generated.resources.device_battery
import com.starkdroid.quicknotch.generated.resources.device_battery_charging
import com.starkdroid.quicknotch.generated.resources.notification_indicator
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.ClockDateFormat
import com.starkdroid.quicknotch.theme.DisplayFontFamily
import com.starkdroid.quicknotch.theme.MonoFontFamily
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

@Immutable
internal data class ClockPrefs(
    val showDate: Boolean = true,
    val showTime: Boolean = true,
    val clock24Hour: Boolean = false,
    val dateFormat: ClockDateFormat = ClockDateFormat.DD_MMM
)

internal val IndicatorFrame = 22.dp

internal val QuickViewClockTimeStyle: TextStyle
    @Composable get() = TextStyle(
        fontFamily = DisplayFontFamily,
        fontSize = 12.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.Bold
    )

internal val QuickViewClockDateStyle: TextStyle
    @Composable get() = TextStyle(
        fontFamily = MonoFontFamily,
        fontSize = 7.sp,
        lineHeight = 8.sp,
        letterSpacing = 0.06.sp,
        fontWeight = FontWeight.Medium
    )

private val ClockTimeFrame = 13.dp
private val ClockDateFrame = 10.dp

private val QuickViewSunAmber = Color(0xFFFBBF24)

internal fun formatClockDate(format: ClockDateFormat, now: LocalDateTime = LocalDateTime.now()): String =
    now.toLocalDate().format(DateTimeFormatter.ofPattern(format.pattern, Locale.getDefault()))

internal fun formatClockTime(clock24Hour: Boolean, now: LocalDateTime = LocalDateTime.now()): String =
    now.toLocalTime().format(DateTimeFormatter.ofPattern(if (clock24Hour) "HH:mm" else "h:mm a", Locale.getDefault()))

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
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            val next = LocalDateTime.now()
            now = next
            val msToNextMinute = 60_000L - next.second * 1000L - next.nano / 1_000_000
            delay((msToNextMinute + 150L).coerceIn(1_000L, 60_000L))
        }
    }

    val shownWeather = rememberLastNonNull(weather)
    val shownBattery = rememberLastNonNull(battery)
    val shownDeviceBattery = rememberLastNonNull(deviceBattery)
    val shownAgent = rememberLastNonNull(aiAgent)
    val shownNotificationCount = rememberLastNonNull(notificationCount)
    val shownCalendarCount = rememberLastNonNull(calendarEventCount.takeIf { it > 0 })

    Row(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BurstIndicator(visible = clock.showTime) {
                ClockTextFrame(
                    text = formatClockTime(clock.clock24Hour, now),
                    color = tint,
                    style = QuickViewClockTimeStyle,
                    frameHeight = ClockTimeFrame
                )
            }
            BurstIndicator(visible = clock.showDate) {
                ClockTextFrame(
                    text = formatClockDate(clock.dateFormat, now).uppercase(),
                    color = tint.copy(alpha = 0.62f),
                    style = QuickViewClockDateStyle,
                    frameHeight = ClockDateFrame
                )
            }
        }
        BurstIndicator(visible = weather != null) {
            shownWeather?.let { w ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = WeatherCondition.of(w.now.code).icon(w.now.isDay),
                        contentDescription = null,
                        tint = QuickViewSunAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = weatherTemp(w.now.temperature, fahrenheit),
                        color = tint.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
        BurstIndicator(visible = battery != null) {
            shownBattery?.let { AudioBatteryRing(it, Modifier.size(IndicatorFrame)) }
        }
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
            shownAgent?.let { AgentLevelRing(it, Modifier.size(IndicatorFrame)) }
        }
        BurstIndicator(visible = notificationCount != null) {
            shownNotificationCount?.let { NotificationIndicator(count = it, tint = tint) }
        }
        BurstIndicator(visible = calendarEventCount > 0) {
            CalendarDayIndicator(count = shownCalendarCount ?: 0)
        }
    }
}

@Composable
private fun <T> rememberLastNonNull(value: T?): T? {
    var last by remember { mutableStateOf(value) }
    LaunchedEffect(value) {
        if (value != null) last = value
    }
    return last
}

@Composable
internal fun BurstIndicator(
    visible: Boolean,
    tint: Color = Color.White,
    content: @Composable () -> Unit
) {
    val dissolve = remember { Animatable(1f) }
    var previousVisible by remember { mutableStateOf(visible) }
    var settling by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(MountBurstGraceMs)
        settling = false
    }
    LaunchedEffect(visible) {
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
                clip = false
            )
        },
        exit = if (settling) {
            androidx.compose.animation.ExitTransition.None
        } else {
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

@Composable
private fun DissolvingContent(
    visible: Boolean,
    progress: Float,
    tint: Color,
    content: @Composable () -> Unit
) {
    val parentRevealed = LocalLevelRingRevealed.current
    val ringsRevealed = parentRevealed && (!visible || progress > 0.3f)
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
            CompositionLocalProvider(LocalLevelRingRevealed provides ringsRevealed) {
                content()
            }
        }
        Canvas(Modifier.matchParentSize()) {
            drawDissolveSparks(progress, visible, tint)
        }
    }
}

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
        val angle = hash01(i, 1) * TwoPi
        val radial = sqrt(hash01(i, 2))
        val originX = cos(angle) * radial * halfW * 0.95f
        val originY = sin(angle) * radial * halfH * 0.95f
        val delay = (radial * 0.5f + hash01(i, 3) * 0.14f).coerceAtMost(0.64f)
        val local = ((progress - delay) / (1f - delay)).coerceIn(0f, 1f)
        val eased = local * local * (3f - 2f * local)
        val dir = angle + (hash01(i, 4) - 0.5f) * 0.8f
        val reach = unit * (0.55f + hash01(i, 5) * 1.5f) * (0.8f + 0.4f * sin(angle * 3f + 1.7f))
        val distance = if (visible) reach * (1f - eased) else reach * eased
        val arc = (hash01(i, 6) - 0.5f) * unit * 0.8f * sin(local * Math.PI.toFloat())
        val sway = sin(local * TwoPi + hash01(i, 7) * TwoPi) * unit * 0.1f * local
        val lateral = arc + sway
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

@Composable
private fun ClockTextFrame(
    text: String,
    color: Color,
    style: TextStyle,
    frameHeight: Dp
) {
    val dissolve = remember { Animatable(1f) }
    var shown by remember { mutableStateOf(text) }
    var leaving by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(text) {
        if (text != shown) {
            leaving = shown
            shown = text
            dissolve.snapTo(0f)
            dissolve.animateTo(1f, tween(ClockTickMs, easing = FastOutSlowInEasing))
            leaving = null
        }
    }
    Box(
        modifier = Modifier.height(frameHeight),
        contentAlignment = Alignment.Center
    ) {
        val line: @Composable (String, Float) -> Unit = { value, alpha ->
            Text(
                text = value,
                color = color.copy(alpha = color.alpha * alpha),
                style = style,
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
