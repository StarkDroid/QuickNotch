package com.starkdroid.quicknotch.ui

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
import kotlinx.coroutines.delay
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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

/**
 * Shared palette for the level rings: a soft white glyph/arc over a faint
 * track, flipping to a warm amber when a level (e.g. a draining battery) drops
 * to [BatteryLowThreshold] or below.
 */
internal val LevelRingGlyph = Color.White.copy(alpha = 0.95f)
internal val LevelRingTrack = Color.White.copy(alpha = 0.16f)
internal val BatteryLowTint = Color(0xFFF59E0B)
internal const val BatteryLowThreshold = 20

// Load indicators (CPU/GPU/memory/storage) run the same ring but warm up as
// they approach saturation, where a battery warns as it drains. One threshold
// for every load metric: above ~85% the machine is visibly working.
internal val LoadHighTint = Color(0xFFF97316)
internal const val LoadHighThreshold = 85

// The ring sweeps 288° of the circle — 360° minus a 72° gap (20% of the
// circle) held at the bottom, so the indicator never reads as a full, closed
// ring. The level still maps the whole 0..100: at 100% the sweep closes the
// entire 288° arc, and the swept angle is always level/100 * 288°.
private const val RingStartDegrees = 126f // right edge of the bottom gap ([54°..126°] is open)
private const val RingSweepDegrees = 288f
private const val RingSweepAnimationMs = 260

/**
 * Reusable ring with a glyph inside and a 20% gap at the bottom.
 * lowTint/lowThreshold flags a draining battery; sizing is the caller's.
 * The default glyph fraction is sized for stroke icons: a 2dp Lucide stroke
 * thins to under a pixel inside the 22dp pill rings at a smaller fraction.
 */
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
    /**
     * Load-metric alert tint above highThreshold; null keeps the normal
     * colour, and a low warning wins.
     */
    highTint: Color? = null,
    /**
     * Count badge on the ring; null or <= 1 draws nothing.
     */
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
    val fraction by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(RingSweepAnimationMs),
        label = "levelRingSweep"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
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

internal fun batteryIcon(isAudio: Boolean): ImageVector =
    if (isAudio) AppIcons.Headphones else AppIcons.Bluetooth

/**
 * Volume ring; a muted system reads as level 0 with a dimmed glyph and ring,
 * identically on the collapsed pill and the music page.
 */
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

/** Battery ring for a connected audio/Bluetooth device; shared by every surface that shows it. */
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

/** Ring/tile glyph per agent kind: the agent's real brand mark; customs share the bot. */
internal fun agentGlyph(kind: AiAgentKind): ImageVector = when (kind) {
    AiAgentKind.CLAUDE_CODE -> AgentBrandIcons.BrandAnthropic
    AiAgentKind.CODEX -> AgentBrandIcons.BrandOpenAi
    AiAgentKind.OPENCODE -> AgentBrandIcons.BrandOpenCode
    AiAgentKind.GEMINI -> AgentBrandIcons.BrandGoogleGemini
    AiAgentKind.CURSOR -> AgentBrandIcons.BrandCursor
    AiAgentKind.CUSTOM -> AppIcons.Bot
}

/** Brand-ish accent per agent kind; tints the working ring/tile. */
internal fun agentAccent(kind: AiAgentKind): Color = when (kind) {
    AiAgentKind.CLAUDE_CODE -> Color(0xFFD97757)
    AiAgentKind.CODEX -> Color(0xFF10A37F)
    AiAgentKind.OPENCODE -> Color(0xFFE5E5E5)
    AiAgentKind.GEMINI -> Color(0xFF8AB4F8)
    AiAgentKind.CURSOR -> Color(0xFFC7C7CC)
    AiAgentKind.CUSTOM -> Color(0xFF22D3EE)
}

/** Bright green used only while an agent is actively working. */
internal val AgentWorkingColor = Color(0xFF4ADE80)

/**
 * Collapsed-pill ring for the last-used agent; the expanded page uses tiles instead.
 * While the agent works the ring breathes in green so it reads as live at a glance.
 */
@Composable
internal fun AgentLevelRing(snap: AiAgentSnapshot, softCap: Long, modifier: Modifier) {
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
        level = snap.ringPercent(softCap),
        icon = agentGlyph(snap.kind),
        contentDescription = stringResource(
            Res.string.ai_agent_ring_desc, snap.name, formatTokenCount(snap.tokensToday)
        ),
        modifier = modifier,
        tint = tint,
        ringColor = tint,
        // Brand marks are filled silhouettes that occupy their full bounds,
        // unlike the stroke glyphs the default fraction is tuned for, so
        // they run smaller to match visual weight inside the ring. Custom
        // agents keep the stroke bot at the default size.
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

/**
 * The small count pill: shape, colour and type ramp only, so the ring badge and
 * the notification badge are literally the same component. Placement is the
 * caller's job via [modifier].
 */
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
