package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.sacramento
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.Font

/**
 * Launch greeting in the spirit of the iPhone's first-boot "hello": a script
 * word written on from left to right at a constant pen speed, with a glowing
 * pen tip riding the ink edge. Shown only while the overlay first composes;
 * the QuickView takes the pill when it leaves.
 */
@Composable
internal fun WelcomeGreeting(
    text: String,
    modifier: Modifier = Modifier
) {
    // Font(Res.font...) resolves asynchronously: the placeholder typeface is
    // emitted first and the real one swaps in when loading finishes. Starting
    // the pen on the placeholder burned the opening strokes invisibly, so the
    // write is gated on that swap (with a timeout in case it is ever cached
    // from the first frame) and begins on the next vsync.
    val scriptFont = Font(Res.font.sacramento)
    val script = FontFamily(scriptFont)
    var fontEmissions by remember { mutableIntStateOf(0) }
    var fontReady by remember { mutableStateOf(false) }
    LaunchedEffect(scriptFont) {
        fontEmissions++
        if (fontEmissions > 1) fontReady = true
    }
    LaunchedEffect(Unit) {
        delay(WelcomeFontTimeoutMs)
        fontReady = true
    }

    val write = remember { Animatable(0f) }
    LaunchedEffect(text, fontReady) {
        if (!fontReady) return@LaunchedEffect
        write.snapTo(0f)
        withFrameNanos { }
        write.animateTo(1f, tween(welcomeWriteDurationMs(text.length), easing = LinearEasing))
    }
    val glowBlur = with(LocalDensity.current) { 7.dp.toPx() }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = script,
                fontSize = 33.sp,
                lineHeight = 38.sp,
                color = WelcomeInk,
                shadow = Shadow(
                    color = WelcomeGlow.copy(alpha = 0.5f),
                    blurRadius = glowBlur
                )
            ),
            maxLines = 1,
            modifier = Modifier.drawWithContent {
                val edge = writeRevealEdge(write.value)
                when {
                    edge >= 1f -> drawContent()
                    edge <= 0f -> Unit
                    else -> {
                        drawRevealMask(edge) { drawContent() }
                        drawPenTip(edge)
                    }
                }
            }
        )
    }
}

/** Ink edge position (0..1 of the text width) with a hair of lead-in and lead-out. */
private fun writeRevealEdge(progress: Float): Float = progress * 1.04f - 0.02f

/** Pen travel time: a constant writing speed, scaled by word length. */
private fun welcomeWriteDurationMs(charCount: Int): Int =
    (charCount * WelcomeMsPerChar).coerceIn(WelcomeMinWriteMs, WelcomeMaxWriteMs)

/**
 * Draws [content], then multiplies its alpha by a left-to-right gradient mask
 * that is opaque behind the pen edge and transparent ahead of it.
 */
private fun DrawScope.drawRevealMask(
    edge: Float,
    content: () -> Unit
) {
    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
    content()
    val soft = (edge - RevealFeatherFraction).coerceAtLeast(0f)
    val mask = if (soft > 0f) {
        Brush.horizontalGradient(0f to Color.Black, soft to Color.Black, edge to Color.Transparent)
    } else {
        Brush.horizontalGradient(0f to Color.Black, edge to Color.Transparent)
    }
    drawRect(brush = mask, blendMode = BlendMode.DstIn)
    drawContext.canvas.restore()
}

/** The warm glow riding the ink edge, so the eye follows the pen as it writes. */
private fun DrawScope.drawPenTip(edge: Float) {
    val center = Offset((edge * size.width).coerceIn(0f, size.width), size.height * PenTipHeightFraction)
    val radius = size.height * PenTipRadiusFraction
    if (radius <= 0f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(PenHotCore, PenGlowTool, Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private val WelcomeInk = Color(0xFFF8F4EA)

private val WelcomeGlow = Color(0xFFFFD98A)

private val PenHotCore = Color(0xFFFFF3D6)

private val PenGlowTool = WelcomeGlow.copy(alpha = 0.55f)

private const val WelcomeMsPerChar = 170

private const val WelcomeMinWriteMs = 800

private const val WelcomeMaxWriteMs = 1_600

private const val WelcomeFontTimeoutMs = 700L

private const val RevealFeatherFraction = 0.05f

private const val PenTipHeightFraction = 0.62f

private const val PenTipRadiusFraction = 0.30f
