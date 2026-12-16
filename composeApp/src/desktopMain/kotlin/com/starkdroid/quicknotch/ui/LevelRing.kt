package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.ai_agent_ring_desc
import com.starkdroid.quicknotch.generated.resources.music_audio_device
import com.starkdroid.quicknotch.generated.resources.music_battery
import com.starkdroid.quicknotch.datasource.AiAgentKind
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.datasource.formatTokenCount
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.theme.AccentRed
import org.jetbrains.compose.resources.stringResource

internal val LevelRingGlyph = Color.White.copy(alpha = 0.95f)
internal val LevelRingTrack = Color.White.copy(alpha = 0.16f)
internal val BatteryLowTint = Color(0xFFF59E0B)
internal const val BatteryLowThreshold = 20

internal val LoadHighTint = Color(0xFFF97316)
internal const val LoadHighThreshold = 85

private const val RingStartDegrees = 126f
private const val RingSweepDegrees = 288f
private const val RingSweepAnimationMs = 260

internal val LocalLevelRingRevealed = compositionLocalOf { true }

@Composable
internal fun LevelRing(
    level: Int,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color = LevelRingGlyph,
    ringColor: Color = LevelRingGlyph,
    trackColor: Color = LevelRingTrack,
    strokeWidth: Dp = 2.5.dp,
    iconFraction: Float = 0.56f,
    lowTint: Color? = null,
    lowThreshold: Int = BatteryLowThreshold,
    highTint: Color? = null,
    badgeCount: Int? = null
) {
    val clamped = level.coerceIn(0, 100)
    val alertTint = when {
        lowTint != null && clamped <= lowThreshold -> lowTint
        highTint != null && clamped >= LoadHighThreshold -> highTint
        else -> null
    }
    val levelColor = alertTint ?: tint
    val ringStroke = alertTint ?: ringColor
    val revealed = LocalLevelRingRevealed.current
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(clamped, revealed) {
        if (revealed) {
            sweep.animateTo(
                targetValue = clamped / 100f,
                animationSpec = tween(RingSweepAnimationMs)
            )
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLevelRing(sweep.value, ringStroke, trackColor, strokeWidth.toPx())
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = levelColor,
            modifier = Modifier.fillMaxSize(iconFraction)
        )
        if (badgeCount != null && badgeCount > 1) {
            CountBadge(
                count = badgeCount,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
            )
        }
    }
}

private fun DrawScope.drawLevelRing(
    fraction: Float,
    ringStroke: Color,
    trackColor: Color,
    stroke: Float
) {
    val ringStyle = Stroke(width = stroke, cap = StrokeCap.Round)
    val inset = stroke / 2f
    val arcTopLeft = Offset(inset, inset)
    val arcSize = Size(size.width - stroke, size.height - stroke)
    drawArc(
        color = trackColor,
        startAngle = RingStartDegrees,
        sweepAngle = RingSweepDegrees,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcSize,
        style = ringStyle
    )
    if (fraction > 0f) {
        drawArc(
            color = ringStroke,
            startAngle = RingStartDegrees,
            sweepAngle = RingSweepDegrees * fraction,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = ringStyle
        )
    }
}

internal fun batteryIcon(isAudio: Boolean): ImageVector =
    if (isAudio) AppIcons.Headphones else AppIcons.Bluetooth

@Composable
internal fun VolumeLevelRing(
    volumePercent: Int,
    muted: Boolean,
    contentDescription: String,
    modifier: Modifier
) {
    LevelRing(
        level = if (muted) 0 else volumePercent,
        icon = AppIcons.Volume,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = if (muted) LevelRingGlyph.copy(alpha = 0.4f) else LevelRingGlyph,
        ringColor = if (muted) LevelRingGlyph.copy(alpha = 0.3f) else LevelRingGlyph
    )
}

@Composable
internal fun AudioBatteryRing(battery: AudioDeviceBattery, modifier: Modifier) {
    LevelRing(
        level = battery.levelPercent,
        icon = batteryIcon(battery.isAudio),
        badgeCount = battery.connectedCount.takeIf { it > 1 },
        contentDescription = stringResource(
            Res.string.music_battery,
            battery.name?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.music_audio_device)
        ),
        modifier = modifier,
        lowTint = BatteryLowTint
    )
}

internal fun agentGlyph(kind: AiAgentKind): ImageVector = when (kind) {
    AiAgentKind.CLAUDE_CODE -> AgentBrandIcons.BrandAnthropic
    AiAgentKind.CODEX -> AgentBrandIcons.BrandOpenAi
    AiAgentKind.OPENCODE -> AgentBrandIcons.BrandOpenCode
    AiAgentKind.GEMINI -> AgentBrandIcons.BrandGoogleGemini
    AiAgentKind.CURSOR -> AgentBrandIcons.BrandCursor
    AiAgentKind.CUSTOM -> AppIcons.Bot
}

internal fun agentAccent(kind: AiAgentKind): Color = when (kind) {
    AiAgentKind.CLAUDE_CODE -> Color(0xFFD97757)
    AiAgentKind.CODEX -> Color(0xFF10A37F)
    AiAgentKind.OPENCODE -> Color(0xFFE5E5E5)
    AiAgentKind.GEMINI -> Color(0xFF8AB4F8)
    AiAgentKind.CURSOR -> Color(0xFFC7C7CC)
    AiAgentKind.CUSTOM -> Color(0xFF22D3EE)
}

internal val AgentWorkingColor = Color(0xFF4ADE80)

@Composable
internal fun AgentLevelRing(snap: AiAgentSnapshot, modifier: Modifier) {
    var bright by remember(snap.id, snap.working) { mutableStateOf(true) }
    LaunchedEffect(snap.id, snap.working) {
        if (snap.working) {
            while (true) {
                bright = !bright
                delay(AgentPulseMs)
            }
        }
    }
    val pulse by animateFloatAsState(
        targetValue = if (snap.working && !bright) AgentPulseDimAlpha else 1f,
        animationSpec = tween(AgentPulseMs.toInt()),
        label = "agentRingPulse"
    )
    val tint = if (snap.working) AgentWorkingColor.copy(alpha = pulse) else LevelRingGlyph
    LevelRing(
        level = snap.ringPercent(),
        icon = agentGlyph(snap.kind),
        contentDescription = stringResource(
            Res.string.ai_agent_ring_desc, snap.name, formatTokenCount(snap.tokensToday)
        ),
        modifier = modifier,
        tint = tint,
        ringColor = tint,
        iconFraction = if (snap.kind == AiAgentKind.CUSTOM) 0.56f else 0.42f
    )
}

private const val AgentPulseMs = 650L
private const val AgentPulseDimAlpha = 0.4f

internal fun systemBatteryIcon(level: Int, charging: Boolean): ImageVector =
    when {
        charging -> AppIcons.BatteryCharging
        level >= 80 -> AppIcons.BatteryFull
        level >= 3 -> AppIcons.BatteryMedium
        else -> AppIcons.BatteryLow
    }

@Composable
internal fun CountBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(11.dp)
            .defaultMinSize(minWidth = 11.dp)
            .clip(RoundedCornerShape(5.5.dp))
            .background(AccentRed)
            .padding(horizontal = 3.dp)
    ) {
        Text(
            text = if (count >= 100) "99+" else count.toString(),
            color = Color.White,
            fontSize = 7.sp,
            lineHeight = 8.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
