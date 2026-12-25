package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin

internal const val ChargeMs = 460
internal const val ChargeReleaseMs = 320
internal const val ChargeSquash = 0.035f
internal const val ChargeBurstMin = 400
internal const val ChargeBurstMax = 2600

private const val ChargeJitterMaxPx = 2.2f
private const val ChargeShakeHz = 17f
private const val ChargeGrainAlpha = 0.10f
private const val RippleGrainAlpha = 0.5f
private const val TwoPi = 6.2831855f

@Composable
internal fun rememberChargeJitter(charging: Boolean, charge: () -> Float): State<Offset> {
    val jitter = remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(charging) {
        if (!charging) {
            jitter.value = Offset.Zero
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val seconds = (now - start) / 1_000_000_000f
                val eased = charge().coerceIn(0f, 1f)
                val amplitude = eased * eased * ChargeJitterMaxPx
                jitter.value = Offset(
                    sin(seconds * ChargeShakeHz * TwoPi) * amplitude,
                    cos(seconds * ChargeShakeHz * 1.31f * TwoPi) * amplitude * 0.7f
                )
            }
        }
    }
    return jitter
}

internal data class ChargeEnergy(val charge: Float, val burst: Float)

internal data class ChargeFrame(val island: Size, val shake: Offset)

@Composable
internal fun ChargeGlow(
    energy: () -> ChargeEnergy,
    frame: () -> ChargeFrame,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawBehind {
            val (chargeValue, burstValue) = energy()
            if (chargeValue <= 0f && (burstValue <= 0f || burstValue >= 1f)) return@drawBehind
            val (island, shake) = frame()
            if (island.width <= 0f || island.height <= 0f) return@drawBehind
            val center = Offset(size.width / 2f, island.height / 2f) + shake
            drawGlow(chargeValue, burstValue, center, island, color)
        }
    )
}

@Composable
internal fun BurstRipple(
    burst: () -> Float,
    frame: () -> ChargeFrame,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawBehind {
            val burstValue = burst()
            if (burstValue <= 0f || burstValue >= 1f) return@drawBehind
            val (island, shake) = frame()
            if (island.width <= 0f || island.height <= 0f) return@drawBehind
            drawBurst(burstValue, island, shake, shape)
        }
    )
}

@Composable
internal fun ChargeNoise(charge: () -> Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawBehind {
            val value = charge().coerceIn(0f, 1f)
            if (value <= 0f) return@drawBehind
            drawRect(
                brush = IslandSurface.grainBrush,
                alpha = (value * value * ChargeGrainAlpha).coerceIn(0f, 1f)
            )
        }
    )
}

private fun DrawScope.drawGlow(
    charge: Float,
    burst: Float,
    center: Offset,
    island: Size,
    color: Color
) {
    val fade = (1f - burst).coerceIn(0f, 1f)
    val intensity = charge.coerceIn(0f, 1f).let { it * it } * fade
    if (intensity <= 0f) return
    val radius = island.minDimension * (0.7f + 0.8f * charge.coerceIn(0f, 1f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = 0.40f * intensity),
                color.copy(alpha = 0.14f * intensity),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private data class Ripple(
    val delay: Float,
    val reach: Float,
    val alpha: Float,
    val color: Color
)

private val BurstPastels = listOf(
    Color(0xFFFFB59E),
    Color(0xFFCBAFFF),
    Color(0xFFA9EBCB),
    Color(0xFFAAD6FF)
)

private val BurstRipples = listOf(
    Ripple(0f, 0.34f, 0.9f, BurstPastels[0]),
    Ripple(0.12f, 0.48f, 0.75f, BurstPastels[1]),
    Ripple(0.26f, 0.62f, 0.6f, BurstPastels[2]),
    Ripple(0.4f, 0.7f, 0.45f, BurstPastels[3])
)

private fun DrawScope.drawBurst(burst: Float, island: Size, shake: Offset, shape: Shape) {
    if (burst <= 0f || burst >= 1f) return
    val path = outlinePath(shape.createOutline(island, layoutDirection, this))
    val topLeft = Offset((size.width - island.width) / 2f, 0f) + shake
    translate(topLeft.x, topLeft.y) {
        clipPath(path) {
            val center = Offset(island.width / 2f, island.height / 2f)
            drawBurstFlash(burst, center, island)
            BurstRipples.forEach { ripple ->
                drawRipple(ripple, burst, center, island)
            }
        }
    }
}

private fun DrawScope.drawRipple(ripple: Ripple, burst: Float, center: Offset, island: Size) {
    val local = ((burst - ripple.delay) / (1f - ripple.delay)).coerceIn(0f, 1f)
    if (local <= 0f || local >= 1f) return
    val fade = (1f - local) * (1f - local)
    val radius = island.maxDimension * (0.12f + local * (0.45f + ripple.reach))
    val alpha = (ripple.alpha * fade).coerceIn(0f, 1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                ripple.color.copy(alpha = alpha * 0.30f),
                ripple.color.copy(alpha = alpha * 0.65f),
                ripple.color.copy(alpha = alpha * 0.18f),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
    val wave = wavePath(center, radius * 0.92f, radius * 0.07f, local * TwoPi * 1.5f)
    drawPath(
        path = wave,
        brush = IslandSurface.grainBrush,
        alpha = (alpha * RippleGrainAlpha).coerceIn(0f, 1f),
        style = Stroke(width = (radius * 0.09f).coerceAtLeast(1f))
    )
}

private fun wavePath(center: Offset, radius: Float, amplitude: Float, phase: Float): Path {
    val path = Path()
    val steps = 96
    for (i in 0..steps) {
        val angle = i / steps.toFloat() * TwoPi
        val r = radius +
            amplitude * sin(angle * 5f + phase) +
            amplitude * 0.5f * sin(angle * 9f - phase * 1.3f)
        val x = center.x + cos(angle) * r
        val y = center.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawBurstFlash(burst: Float, center: Offset, island: Size) {
    val fade = (1f - burst).coerceIn(0f, 1f)
    if (fade <= 0f) return
    val radius = island.maxDimension * (0.25f + burst * 0.85f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                BurstPastels[0].copy(alpha = 0.85f * fade),
                BurstPastels[1].copy(alpha = 0.60f * fade),
                BurstPastels[2].copy(alpha = 0.35f * fade),
                BurstPastels[3].copy(alpha = 0.15f * fade),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun outlinePath(outline: Outline): Path = when (outline) {
    is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
    is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
    is Outline.Generic -> outline.path
}
