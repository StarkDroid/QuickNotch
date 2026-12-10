package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.dp

private val ShimmerBase = Color(0xFF262830)
private val ShimmerHighlight = Color(0xFF3A3F4C)

/**
 * The shared sweep clock for a field of placeholders. Drive the band by a
 * real-time, rate-capped tick (the other pill animations share the
 * AnimationBudget), not an InfiniteTransition: a frame-clock subscription
 * forces every placeholder to read display rate even when nothing else is
 * animating. One ticker per field instead of one per placeholder, so a row
 * of loading icons starting together costs a single loop. [active] parks the
 * band offscreen (base colour only) and stops the loop when nothing is
 * loading. The value is read in drawWithContent by [Modifier.shimmer], so
 * only the draw phase invalidates.
 */
@Composable
fun rememberShimmerProgress(active: Boolean = true): State<Float> {
    val progress = remember { mutableFloatStateOf(-1f) }
    val step = rememberAnimationStep()
    LaunchedEffect(active) {
        if (!active) {
            progress.floatValue = -1f
            return@LaunchedEffect
        }
        val periodNanos = 1_100_000_000L
        var start = System.nanoTime()
        while (isActive) {
            delay(step.value)
            val t = ((System.nanoTime() - start) % periodNanos).toDouble() / periodNanos
            progress.floatValue = (-1f + t * 3f).toFloat()
            if (start + periodNanos < System.nanoTime() - 1_000_000_000L) {
                start = System.nanoTime()
            }
        }
    }
    return progress
}

/** Sweeping skeleton highlight driven by [progress]; see [rememberShimmerProgress]. */
@Composable
fun Modifier.shimmer(
    progress: State<Float>,
    baseColor: Color = ShimmerBase,
    highlightColor: Color = ShimmerHighlight
): Modifier = drawWithContent {
    val bandStart = size.width * (progress.value - 1f)
    val brush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(bandStart, 0f),
        end = Offset(bandStart + size.width, 0f),
        tileMode = TileMode.Clamp
    )
    drawRect(brush)
    drawContent()
}

/** Sweeping skeleton highlight with its own ticker; see [rememberShimmerProgress] to share one. */
@Composable
fun Modifier.shimmer(
    baseColor: Color = ShimmerBase,
    highlightColor: Color = ShimmerHighlight
): Modifier = shimmer(rememberShimmerProgress(), baseColor, highlightColor)

/**
 * Icon-sized shimmer slot; the band paints the base colour, so no
 * background is applied.
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(6.dp),
    baseColor: Color = ShimmerBase,
    highlightColor: Color = ShimmerHighlight,
    /** Shared sweep clock from [rememberShimmerProgress]; null owns a private ticker. */
    progress: State<Float>? = null
) {
    // Always called so the slot never moves; parked while a shared clock drives.
    val ownProgress = rememberShimmerProgress(active = progress == null)
    Box(
        modifier = modifier
            .clip(shape)
            .shimmer(progress ?: ownProgress, baseColor, highlightColor)
    )
}
