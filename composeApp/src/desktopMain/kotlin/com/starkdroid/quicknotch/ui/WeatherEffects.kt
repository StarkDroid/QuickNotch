// One draw routine per weather family plus small math helpers; splitting the
// file would only scatter a single cohesive effect.
@file:Suppress("TooManyFunctions")

package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

/** One-shot arrival flourish: how long it runs once it starts. */
private const val WeatherEffectMs = 1600

/**
 * Beat before the flourish draws. A fast scroll past the page flips the trigger
 * off within a frame or two, cancelling this wait before anything flashes.
 */
private const val WeatherEffectDelayMs = 120L

private const val TAU = 6.2831855f

private val SunWarm = Color(0xFFFFD98A)
private val MoonCool = Color(0xFFBFD4FF)
private val RainCool = Color(0xFFB7CDFF)
private val SnowWhite = Color(0xFFF2F6FF)
private val FogWhite = Color(0xFFE3E9F4)
private val CloudWhite = Color(0xFFDCE2EE)

/**
 * One particle, all fields normalized: [x] is the column across the page,
 * [delay] and [span] place it on the effect's 0..1 timeline, [size] and
 * [alpha] shape it, and [phase] seeds its sway, twinkle or row.
 */
private class WeatherParticle(
    val x: Float,
    val delay: Float,
    val span: Float,
    val size: Float,
    val alpha: Float,
    val phase: Float
)

/**
 * One-shot weather flourish drawn behind the outlook page: a sunburst, drifting
 * cloud, fog, rain (with a lightning flash in a storm), snow, or a starlit moon
 * glow. [playing] is the arrival trigger; it replays whenever it rises again,
 * which is exactly when the pager lands on this page in the expanded notch.
 */
@Composable
internal fun WeatherEffectOverlay(
    condition: WeatherCondition,
    isDay: Boolean,
    playing: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(playing, condition, isDay) {
        progress.snapTo(0f)
        if (!playing) return@LaunchedEffect
        delay(WeatherEffectDelayMs)
        progress.animateTo(1f, tween(WeatherEffectMs, easing = LinearEasing))
    }
    val particles = remember(condition, isDay) { weatherParticles(condition, isDay) }
    Canvas(modifier.fillMaxSize()) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        when (condition) {
            WeatherCondition.CLEAR, WeatherCondition.PARTLY ->
                if (isDay) drawSunburst(t) else drawNightGlow(t, particles)
            WeatherCondition.CLOUDY -> drawCloudDrift(t)
            WeatherCondition.FOG -> drawFogWisps(t)
            WeatherCondition.RAIN -> drawRainfall(t, particles)
            WeatherCondition.STORM -> {
                drawRainfall(t, particles)
                drawStormFlash(t)
            }
            WeatherCondition.SNOW -> drawSnowfall(t, particles)
        }
    }
}

/** Stable particle set per condition (seeded, so a recomposition never reshuffles). */
private fun weatherParticles(condition: WeatherCondition, isDay: Boolean): List<WeatherParticle> {
    val random = Random(condition.ordinal * 31 + if (isDay) 7 else 13)
    val count = when (condition) {
        WeatherCondition.RAIN, WeatherCondition.STORM -> 20
        WeatherCondition.SNOW -> 14
        WeatherCondition.CLEAR, WeatherCondition.PARTLY -> 12
        else -> 6
    }
    return List(count) {
        WeatherParticle(
            x = random.nextFloat(),
            delay = random.nextFloat() * 0.35f,
            span = 0.5f + random.nextFloat() * 0.3f,
            size = 0.4f + random.nextFloat() * 0.8f,
            alpha = 0.35f + random.nextFloat() * 0.5f,
            phase = random.nextFloat()
        )
    }
}

/** Warm bloom plus a ray burst radiating from the icon on the left. */
private fun DrawScope.drawSunburst(t: Float) {
    val center = Offset(size.width * 0.09f, size.height * 0.5f)
    val fade = (1f - t) * (1f - t)
    val glowRadius = size.width * (0.12f + 0.42f * easeOutCubic(t))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SunWarm.copy(alpha = 0.30f * fade),
                SunWarm.copy(alpha = 0.08f * fade),
                Color.Transparent
            ),
            center = center,
            radius = glowRadius
        ),
        radius = glowRadius,
        center = center
    )
    val rays = 12
    val rayAlpha = 0.5f * (1f - t)
    val inner = size.width * (0.035f + 0.02f * easeOutCubic(t))
    val outer = inner + size.width * (0.02f + 0.05f * (1f - t))
    val stroke = 1.4.dp.toPx()
    repeat(rays) { index ->
        val angle = index * (TAU / rays) + t * 0.7f
        val direction = Offset(cos(angle), sin(angle))
        drawLine(
            color = SunWarm.copy(alpha = rayAlpha),
            start = center + direction * inner,
            end = center + direction * outer,
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/** Cool moon glow with seeded stars twinkling once. */
private fun DrawScope.drawNightGlow(t: Float, particles: List<WeatherParticle>) {
    val center = Offset(size.width * 0.09f, size.height * 0.5f)
    val fade = 1f - smoothstep(0.6f, 1f, t)
    val glowRadius = size.width * 0.3f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(MoonCool.copy(alpha = 0.20f * fade), Color.Transparent),
            center = center,
            radius = glowRadius
        ),
        radius = glowRadius,
        center = center
    )
    particles.forEach { p ->
        val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(t * 18f + p.phase * TAU))
        drawCircle(
            color = MoonCool.copy(alpha = p.alpha * twinkle * fade * 0.55f),
            radius = (0.6f + p.size * 0.8f).dp.toPx(),
            center = Offset(p.x * size.width, (0.12f + p.phase * 0.7f) * size.height)
        )
    }
}

/** Two soft cloud banks drifting across the page at different depths. */
private fun DrawScope.drawCloudDrift(t: Float) {
    val fade = sin(PI.toFloat() * t)
    drawCloudPuff(
        center = Offset(size.width * (0.1f + 0.75f * t), size.height * 0.62f),
        radius = size.width * 0.16f,
        alpha = 0.09f * fade
    )
    drawCloudPuff(
        center = Offset(size.width * (0.3f + 0.45f * t), size.height * 0.34f),
        radius = size.width * 0.11f,
        alpha = 0.07f * fade
    )
}

/** A puff made of three overlapping soft spheres, so its edge never reads as a disc. */
private fun DrawScope.drawCloudPuff(center: Offset, radius: Float, alpha: Float) {
    listOf(
        Offset(0f, 0f) to radius,
        Offset(-radius * 0.7f, radius * 0.18f) to radius * 0.7f,
        Offset(radius * 0.7f, radius * 0.15f) to radius * 0.65f
    ).forEach { (offset, puffRadius) ->
        val puffCenter = center + offset
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CloudWhite.copy(alpha = alpha), Color.Transparent),
                center = puffCenter,
                radius = puffRadius
            ),
            radius = puffRadius,
            center = puffCenter
        )
    }
}

/** Low fog bands sliding sideways, each a row of soft overlapping wisps. */
private fun DrawScope.drawFogWisps(t: Float) {
    val fade = sin(PI.toFloat() * t)
    val radius = size.width * 0.15f
    repeat(3) { band ->
        val y = size.height * (0.3f + band * 0.2f)
        val travel = -0.2f + t * (0.85f + band * 0.12f) + band * 0.3f
        val alpha = 0.075f * fade * (1f - band * 0.18f)
        repeat(3) { wisp ->
            val center = Offset(size.width * travel + (wisp - 1) * radius * 0.85f, y)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FogWhite.copy(alpha = alpha), Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
    }
}

/** Slanted streaks falling once, fading out as the flourish ends. */
private fun DrawScope.drawRainfall(t: Float, particles: List<WeatherParticle>) {
    val fade = 1f - smoothstep(0.6f, 1f, t)
    val stroke = 1.2.dp.toPx()
    particles.forEach { p ->
        val local = ((t - p.delay) / p.span).coerceIn(0f, 1f)
        if (local <= 0f || local >= 1f) return@forEach
        val x = p.x * size.width
        val y = (local * 1.35f - 0.2f) * size.height
        val length = (0.08f + p.size * 0.1f) * size.height
        drawLine(
            color = RainCool.copy(alpha = p.alpha * fade * (1f - local * 0.5f)),
            start = Offset(x, y),
            end = Offset(x - length * 0.22f, y + length),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/** Flakes sinking with a slight sway, each on its own delayed window. */
private fun DrawScope.drawSnowfall(t: Float, particles: List<WeatherParticle>) {
    val fade = 1f - smoothstep(0.65f, 1f, t)
    particles.forEach { p ->
        val local = ((t - p.delay) / p.span).coerceIn(0f, 1f)
        if (local <= 0f) return@forEach
        val x = p.x * size.width + sin(local * 5f + p.phase * TAU) * size.width * 0.03f
        val y = (local * 1.15f - 0.1f) * size.height
        drawCircle(
            color = SnowWhite.copy(alpha = p.alpha * fade * (1f - local * 0.4f)),
            radius = (0.6f + p.size * 0.9f).dp.toPx(),
            center = Offset(x, y)
        )
    }
}

/** Double lightning flash: a sharp strike, then a weaker afterglow. */
private fun DrawScope.drawStormFlash(t: Float) {
    val alpha = 0.11f * gaussian(t, 0.30f, 0.018f) + 0.06f * gaussian(t, 0.42f, 0.014f)
    if (alpha > 0.002f) drawRect(Color.White.copy(alpha = alpha))
}

private fun gaussian(x: Float, mean: Float, deviation: Float): Float {
    val z = (x - mean) / deviation
    return exp(-(z * z).toDouble()).toFloat()
}

private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val v = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return v * v * (3f - 2f * v)
}

private fun easeOutCubic(x: Float): Float {
    val inverse = 1f - x
    return 1f - inverse * inverse * inverse
}
