package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import org.jetbrains.compose.resources.Font

/**
 * Launch greeting in the spirit of the iPhone's first-boot "hello": a script
 * word written on from left to right, the ink edge feathered so it reads as a
 * pen stroke rather than a wipe. Shown only while the overlay first composes;
 * the QuickView takes the pill when it leaves.
 */
@Composable
internal fun WelcomeGreeting(
    text: String,
    modifier: Modifier = Modifier
) {
    val write = remember { Animatable(0f) }
    LaunchedEffect(text) {
        write.snapTo(0f)
        write.animateTo(1f, tween(WelcomeWriteMs, easing = LinearOutSlowInEasing))
    }
    val script = FontFamily(Font(Res.font.sacramento))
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
                    color = WelcomeGlow.copy(alpha = 0.6f),
                    blurRadius = glowBlur
                )
            ),
            maxLines = 1,
            modifier = Modifier.drawWithContent {
                val edge = writeRevealEdge(write.value)
                when {
                    edge >= 1f -> drawContent()
                    edge <= 0f -> Unit
                    else -> drawRevealMask(edge) { drawContent() }
                }
            }
        )
    }
}

/** Ink edge position (0..1 of the text width) with a hair of lead-in and lead-out. */
private fun writeRevealEdge(progress: Float): Float = progress * 1.04f - 0.02f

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

/** Cream ink, like the iPhone's hello, over the notch's dark glass. */
private val WelcomeInk = Color(0xFFF8F4EA)

/** Warm halo behind the ink so the word reads as lit, not printed. */
private val WelcomeGlow = Color(0xFFFFD98A)

/** How long the word takes to write itself on. */
private const val WelcomeWriteMs = 3_200

/** Width of the feathered ink edge, as a fraction of the word width. */
private const val RevealFeatherFraction = 0.18f
