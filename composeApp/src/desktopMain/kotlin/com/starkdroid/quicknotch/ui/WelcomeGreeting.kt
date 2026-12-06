package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Launch greeting in the spirit of the iPhone's first-boot "hello": the letters
 * arrive one by one and settle upright, lit like a neon sign in alternating
 * pure and warm white. It is shown only while the overlay first composes and
 * hands the pill to the QuickView when it leaves.
 */
@Composable
internal fun WelcomeGreeting(
    text: String,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEachIndexed { index, char ->
            if (char == ' ') {
                Spacer(modifier = Modifier.width(7.dp))
            } else {
                WelcomeLetter(
                    char = char.toString(),
                    color = welcomeColor(index),
                    glowBlurPx = with(density) { 11.dp.toPx() },
                    delayMs = WelcomeLetterDelayMs * index,
                    risePx = with(density) { 9.dp.toPx() }
                )
            }
        }
    }
}

@Composable
private fun WelcomeLetter(
    char: String,
    color: Color,
    glowBlurPx: Float,
    delayMs: Long,
    risePx: Float
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(char, delayMs) {
        progress.snapTo(0f)
        delay(delayMs)
        progress.animateTo(
            1f,
            spring(dampingRatio = 0.68f, stiffness = 300f)
        )
    }
    Box(
        modifier = Modifier.graphicsLayer {
            val p = progress.value.coerceIn(0f, 1.4f)
            val settled = p.coerceAtMost(1f)
            alpha = settled
            scaleX = 0.72f + 0.28f * p
            scaleY = 0.72f + 0.28f * p
            rotationZ = (1f - settled) * -9f
            translationY = (1f - settled) * risePx
        },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            style = TextStyle(
                color = color,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
                shadow = Shadow(
                    color = Color(0xFFFFD98A).copy(alpha = 0.55f),
                    blurRadius = glowBlurPx
                )
            ),
            maxLines = 1
        )
    }
}

/** Alternating pure white and warm white, like mixed neon tubes. */
private fun welcomeColor(index: Int): Color =
    if (index % 2 == 0) Color.White else Color(0xFFFFEBC8)

private const val WelcomeLetterDelayMs = 55L
