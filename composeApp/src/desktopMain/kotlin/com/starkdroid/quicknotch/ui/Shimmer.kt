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
import com.starkdroid.quicknotch.theme.SettingsCardHover
import com.starkdroid.quicknotch.theme.SettingsElevated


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
        }
    }
    return progress
}

@Composable
fun Modifier.shimmer(
    progress: State<Float>,
    baseColor: Color = SettingsElevated,
    highlightColor: Color = SettingsCardHover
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

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(6.dp),
    progress: State<Float>? = null
) {
    val ownProgress = rememberShimmerProgress(active = progress == null)
    Box(
        modifier = modifier
            .clip(shape)
            .shimmer(progress ?: ownProgress)
    )
}
