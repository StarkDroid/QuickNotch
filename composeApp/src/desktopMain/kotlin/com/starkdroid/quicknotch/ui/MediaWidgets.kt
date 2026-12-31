package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.music_next
import com.starkdroid.quicknotch.generated.resources.music_pause
import com.starkdroid.quicknotch.generated.resources.music_play
import com.starkdroid.quicknotch.generated.resources.music_previous
import com.starkdroid.quicknotch.media.MediaController
import com.starkdroid.quicknotch.media.MediaSession
import com.starkdroid.quicknotch.media.PlaybackState
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.model.NotchSurface
import com.starkdroid.quicknotch.model.VisualiserStyle
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin


internal val LiveAccent: Color get() = com.starkdroid.quicknotch.theme.AccentLive
internal val VinylDiscFill = Color(0xFF16130F)
internal val VinylRing = Color(0xFF3D362A)


internal fun isStyleEligibleForLiveActivity(config: NotchConfig): Boolean =
    config.style != NotchStyle.DRAG_HANDLE

internal fun isMusicLive(config: NotchConfig, session: MediaSession?): Boolean =
    config.widgets.nowPlayingEnabled &&
        isStyleEligibleForLiveActivity(config) &&
        session?.isActive == true


internal fun handleTint(surface: NotchSurface): Color =
    if (
        surface == NotchSurface.TRANSLUCENT ||
        surface == NotchSurface.SYSTEM_ACCENT ||
        surface == NotchSurface.LIQUID_GLASS
    ) {
        Color.White.copy(alpha = 0.42f)
    } else {
        Color.White.copy(alpha = 0.30f)
    }

internal fun islandTint(surface: NotchSurface): Color =
    if (
        surface == NotchSurface.TRANSLUCENT ||
        surface == NotchSurface.SYSTEM_ACCENT ||
        surface == NotchSurface.LIQUID_GLASS
    ) {
        Color.White.copy(alpha = 0.72f)
    } else {
        Color.White
    }


@Suppress("LongParameterList", "LongMethod")
@Composable
internal fun VinylDisc(
    art: ImageBitmap?,
    playing: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    var angle by remember { mutableFloatStateOf(0f) }
    val step = rememberAnimationStep()
    val spinning = playing && animate
    LaunchedEffect(spinning) {
        if (!spinning) return@LaunchedEffect
        var last = System.nanoTime()
        while (true) {
            delay(step.value)
            val now = System.nanoTime()
            val dt = (now - last) / 1e9f
            last = now
            angle += dt * (360f / 12f)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = angle }
            .clip(CircleShape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button) { onClick() }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(VinylDiscFill)
                .border(1.dp, VinylRing, CircleShape)
        )
        val detailed = size >= 40.dp
        if (detailed) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val grooveStroke = 1.dp.toPx()
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val radii = listOf(0.485f, 0.44f, 0.395f, 0.35f)
                radii.forEachIndexed { index, fraction ->
                    drawCircle(
                        color = if (index % 2 == 0) {
                            Color.White.copy(alpha = 0.16f)
                        } else {
                            Color.Black.copy(alpha = 0.42f)
                        },
                        radius = this.size.minDimension * fraction / 2f,
                        center = center,
                        style = Stroke(width = grooveStroke)
                    )
                }
            }
        }
        if (art != null) {
            Image(
                bitmap = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Medium,
                modifier = if (detailed) {
                    Modifier
                        .size(size * 0.79f)
                        .clip(CircleShape)
                } else {
                    Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                }
            )
        } else {
            Icon(
                imageVector = AppIcons.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(size * 0.5f)
            )
        }
        if (detailed) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = size * 0.045f)
                    .size(size * 0.05f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.55f))
            )
        }
        Box(
            modifier = Modifier
                .size(size * if (detailed) 0.15f else 0.22f)
                .clip(CircleShape)
                .background(Color(0xFF07080C))
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(size * 0.045f)
                    .clip(CircleShape)
                    .background(LiveAccent.copy(alpha = 0.9f))
            )
        }
    }
}


@Suppress("LongParameterList", "LongMethod")
@Composable
internal fun MarqueeText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    lineHeight: TextUnit = TextUnit.Unspecified
) {
    val measurer = rememberTextMeasurer()
    val baseStyle = LocalTextStyle.current
    val textStyle = remember(baseStyle, color, fontSize, fontWeight, lineHeight) {
        baseStyle.copy(
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = lineHeight
        )
    }
    val measured = remember(text, textStyle, measurer) {
        measurer.measure(AnnotatedString(text), style = textStyle)
    }
    val fullWidthPx = measured.size.width

    var viewportPx by remember { mutableIntStateOf(0) }
    val overflowPx = (fullWidthPx - viewportPx).coerceAtLeast(0)
    val needsMarquee = overflowPx > 0
    val gapPx = 48

    val travelPx = overflowPx + gapPx
    val durationMs = (travelPx * 1000 / 30).coerceIn(2500, 20000)
    val speedPxPerSecond = travelPx * 1000f / durationMs

    var scrollX by remember(text, travelPx) { mutableFloatStateOf(0f) }
    val step = rememberAnimationStep()
    LaunchedEffect(needsMarquee, travelPx, speedPxPerSecond) {
        if (!needsMarquee) {
            scrollX = 0f
            return@LaunchedEffect
        }
        var x = 0f
        var last = System.nanoTime()
        while (true) {
            delay(step.value)
            val now = System.nanoTime()
            val dt = (now - last) / 1e9f
            last = now
            x -= speedPxPerSecond * dt
            if (-x >= travelPx) x += travelPx
            scrollX = x
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
            .onSizeChanged { viewportPx = it.width },
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = AnnotatedString(text),
            style = textStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = Modifier.graphicsLayer {
                translationX = if (needsMarquee) {
                    scrollX
                } else {
                    ((viewportPx - fullWidthPx) / 2).coerceAtLeast(0).toFloat()
                }
            }
        )
    }
}


internal fun formatMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "${minutes}:${seconds.toString().padStart(2, '0')}"
}

@Composable
internal fun TrackTimeLabel(ms: Long, frameHeight: Dp = 28.dp) {
    Box(
        modifier = Modifier.height(frameHeight),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = formatMs(ms),
            color = Color.White.copy(alpha = 0.62f),
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

internal object MediaScrubState {
    var active by mutableStateOf(false)
}

@Composable
private fun rememberSeekPreview(fraction: Float, durationMs: Long): MutableState<Float?> {
    val pending = remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(pending.value, fraction, durationMs) {
        val target = pending.value ?: return@LaunchedEffect
        if (abs(fraction - target) * durationMs <= 2_000f) pending.value = null
    }
    LaunchedEffect(pending.value) {
        if (pending.value == null) return@LaunchedEffect
        delay(4_000)
        pending.value = null
    }
    return pending
}

@Composable
internal fun TrackProgress(
    fraction: Float,
    durationMs: Long,
    seekable: Boolean,
    enabled: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = LiveAccent
) {
    val canSeek = seekable && enabled
    val headSize = 14.dp
    var scrub by remember { mutableStateOf<Float?>(null) }
    val pendingSeek = rememberSeekPreview(fraction, durationMs)
    val effective = (scrub ?: pendingSeek.value ?: fraction).coerceIn(0f, 1f)
    val waveStrength by animateFloatAsState(
        targetValue = if (scrub != null) 0f else 1f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "trackWaveStrength"
    )
    fun ratio(x: Float, width: Int): Float =
        (x / width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(28.dp)
            .then(
                if (canSeek) {
                    Modifier.pointerHoverIcon(PointerIcon.Hand).pointerInput(durationMs) {
                        detectTapGestures { position ->
                            val target = ratio(position.x, size.width)
                            pendingSeek.value = target
                            onSeek((durationMs * target).roundToLong())
                        }
                    }.pointerInput(durationMs) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                MediaScrubState.active = true
                                pendingSeek.value = null
                                scrub = ratio(offset.x, size.width)
                            },
                            onDragEnd = {
                                val target = scrub
                                scrub = null
                                MediaScrubState.active = false
                                if (target != null) {
                                    pendingSeek.value = target
                                    onSeek((durationMs * target).roundToLong())
                                }
                            },
                            onDragCancel = {
                                scrub = null
                                MediaScrubState.active = false
                            }
                        ) { change, _ ->
                            change.consume()
                            scrub = ratio(change.position.x, size.width)
                        }
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = (headSize / 2).toPx()
            val left = inset
            val right = size.width - inset
            val laneW = right - left
            if (laneW <= 0f) return@Canvas
            val centerY = size.height / 2f
            val amplitude = 3.dp.toPx() * waveStrength
            val wavelength = 34.dp.toPx()
            val stepPx = 3.dp.toPx()
            fun waveY(x: Float): Float {
                val fx = ((x - left) / laneW).coerceIn(0f, 1f)
                val envelope = minOf(1f, fx / 0.05f, (1f - fx) / 0.05f)
                return centerY +
                    sin(2.0 * PI * (x - left) / wavelength).toFloat() * amplitude * envelope
            }
            fun wavePath(endX: Float): Path {
                val path = Path()
                var x = left
                path.moveTo(x, centerY)
                while (x < endX) {
                    val nx = minOf(x + stepPx, endX)
                    path.lineTo(nx, waveY(nx))
                    x = nx
                }
                return path
            }
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            drawPath(wavePath(right), Color.White.copy(alpha = 0.18f), style = stroke)
            val tipX = left + effective * laneW
            if (effective > 0f) {
                drawPath(wavePath(tipX), accent, style = stroke)
            }
            val tipY = waveY(tipX)
            val radius = headSize.toPx() / 2f
            drawCircle(Color.White, radius = radius, center = Offset(tipX, tipY))
            drawCircle(
                accent,
                radius = radius,
                center = Offset(tipX, tipY),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
internal fun TransportControls(
    state: PlaybackState,
    enabled: Boolean,
    media: MediaController,
    accent: Color = LiveAccent
) {
    val tint = Color.White.copy(alpha = if (enabled) 0.9f else 0.3f)
    var pendingPlay by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(state) { pendingPlay = null }
    LaunchedEffect(pendingPlay) {
        if (pendingPlay != null) {
            delay(3_000)
            pendingPlay = null
        }
    }
    val showPlaying = pendingPlay ?: (state == PlaybackState.PLAYING)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TransportButton(
            onClick = {
                media.previous()
            },
            enabled = enabled,
            size = 32.dp,
            iconSize = 20.dp,
            icon = AppIcons.SkipPrevious,
            contentDescription = stringResource(Res.string.music_previous),
            tint = tint
        )
        var playHovered by remember { mutableStateOf(false) }
        val playInteraction = remember { MutableInteractionSource() }
        val playPressed by playInteraction.collectIsPressedAsState()
        val playScale by animateFloatAsState(
            targetValue = when {
                playPressed && enabled -> 0.9f
                playHovered && enabled -> 1.08f
                else -> 1f
            },
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 380f),
            label = "playHover"
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer {
                    scaleX = playScale
                    scaleY = playScale
                }
                .clip(CircleShape)
                .background(
                    accent.copy(
                        alpha = if (enabled) (if (playHovered) 1f else 0.92f) else 0.35f
                    )
                )
                .then(
                    if (enabled) {
                        Modifier
                            .onPointerEvent(PointerEventType.Enter) { playHovered = true }
                            .onPointerEvent(PointerEventType.Exit) { playHovered = false }
                            .clickable(
                                interactionSource = playInteraction,
                                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                                role = Role.Button
                            ) {
                                pendingPlay = !(state == PlaybackState.PLAYING)
                                media.playPause()
                            }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (showPlaying) AppIcons.Pause else AppIcons.Play,
                contentDescription = stringResource(
                    if (showPlaying) Res.string.music_pause else Res.string.music_play
                ),
                tint = Color.Black.copy(alpha = 0.85f),
                modifier = Modifier.size(24.dp)
            )
        }
        TransportButton(
            onClick = {
                media.next()
            },
            enabled = enabled,
            size = 32.dp,
            iconSize = 20.dp,
            icon = AppIcons.SkipNext,
            contentDescription = stringResource(Res.string.music_next),
            tint = tint
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun TransportButton(
    onClick: () -> Unit,
    enabled: Boolean,
    size: Dp,
    iconSize: Dp,
    icon: ImageVector,
    contentDescription: String,
    tint: Color
) {
    var hovered by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed && enabled -> 0.88f
            hovered && enabled -> 1.12f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 380f),
        label = "transportHover"
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .then(
                if (enabled) {
                    Modifier
                        .onPointerEvent(PointerEventType.Enter) { hovered = true }
                        .onPointerEvent(PointerEventType.Exit) { hovered = false }
                        .clickable(
                            interactionSource = interaction,
                            indication = ripple(color = Color.White.copy(alpha = 0.22f)),
                            role = Role.Button,
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}



internal val WaveformWhite = Color(0xEBFFFFFF)

internal const val TAU = 6.2831855f

private const val WaveformFlatFraction = 0.12f

private const val WaveformRampSec = 0.25f

@Composable
internal fun MusicWaveform(
    playing: Boolean,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
    color: Color = WaveformWhite,
    style: VisualiserStyle = VisualiserStyle.WAVEFORM
) {
    BoxWithConstraints(modifier) {
        val pitchPx = with(LocalDensity.current) { 6.dp.toPx() }
        val count = (constraints.maxWidth / pitchPx).roundToInt().coerceIn(8, 40)
        val shape = remember(count) { WaveformBands(count) }
        WaveformCanvas(
            count = count,
            shape = shape,
            playing = playing,
            animate = animate,
            color = color,
            style = style,
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
private fun WaveformCanvas(
    count: Int,
    shape: WaveformBands,
    playing: Boolean,
    animate: Boolean,
    color: Color,
    style: VisualiserStyle,
    modifier: Modifier = Modifier
) {
    var phase by remember { mutableFloatStateOf(0f) }
    var presence by remember { mutableFloatStateOf(0f) }
    val step = rememberAnimationStep()
    LaunchedEffect(animate, playing) {
        if (!animate) {
            if (playing) presence = 1f
            return@LaunchedEffect
        }
        val target = if (playing) 1f else 0f
        var seconds = phase
        var level = presence
        var last = System.nanoTime()
        while (true) {
            delay(step.value)
            val now = System.nanoTime()
            val dt = (now - last) / 1_000_000_000f
            last = now
            seconds += dt
            phase = seconds
            level += (target - level) * (dt / WaveformRampSec).coerceIn(0f, 1f)
            if (target == 0f && level <= 0.01f) {
                presence = 0f
                return@LaunchedEffect
            }
            presence = level
        }
    }
    Canvas(modifier) {
        val t = phase
        val envelope = shape.envelope(t)
        val pitch = size.width / count
        val barWidth = pitch * 0.46f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
        val loud = presence
        for (index in 0 until count) {
            val dynamic = (shape.level(index, t) * envelope).coerceIn(0.08f, 1f)
            val level = WaveformFlatFraction + (dynamic - WaveformFlatFraction) * loud
            val barHeight = level * size.height
            val x = index * pitch + (pitch - barWidth) / 2f
            when (style) {
                VisualiserStyle.WAVEFORM -> drawRoundRect(
                    color = color.copy(alpha = color.alpha * (0.58f + 0.42f * level)),
                    topLeft = Offset(
                        x = x,
                        y = (size.height - barHeight) / 2f
                    ),
                    size = Size(barWidth, barHeight),
                    cornerRadius = radius
                )
                VisualiserStyle.BARS -> drawRect(
                    color = color,
                    topLeft = Offset(
                        x = x,
                        y = size.height - barHeight
                    ),
                    size = Size(barWidth, barHeight)
                )
            }
        }
    }
}

private class WaveformBands(private val count: Int) {
    private val freqA = FloatArray(count)
    private val freqB = FloatArray(count)
    private val phaseA = FloatArray(count)
    private val phaseB = FloatArray(count)
    private val weight = FloatArray(count)

    init {
        for (index in 0 until count) {
            val position = (index + 1) / count.toFloat()
            freqA[index] = TAU * (0.9f + 1.6f * hash(index, 1))
            freqB[index] = TAU * (2.2f + 3.0f * hash(index, 2))
            phaseA[index] = TAU * hash(index, 3)
            phaseB[index] = TAU * hash(index, 4)
            weight[index] = (1.12f - 0.60f * position) * (0.70f + 0.60f * hash(index, 5))
        }
    }

    fun level(index: Int, t: Float): Float {
        val sum = sin(freqA[index] * t + phaseA[index]) * 0.62f +
            sin(freqB[index] * t + phaseB[index]) * 0.38f
        return (abs(sum) * 0.94f + 0.06f) * weight[index]
    }

    fun envelope(t: Float): Float =
        0.62f + 0.38f * sin(TAU * 0.42f * t + 0.9f) * sin(TAU * 0.13f * t + 0.3f)

    private fun hash(index: Int, salt: Int): Float {
        val x = sin((index + 1) * 12.9898 + salt * 78.233) * 43758.5453
        return (x - floor(x)).toFloat()
    }
}
