package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.theme.AccentSolid
import com.starkdroid.quicknotch.theme.SettingsBorder
import kotlin.math.PI
import kotlin.math.sin

/**
 * Material 3 wavy slider for the settings rows: a sine track in the accent
 * colour up to the thumb, faded behind it, with a round thumb. Drawn in the
 * same language as the notch's playhead, so the island and the settings read
 * as one app. A press or drag updates the value continuously. While the
 * pointer is on the slider the wave eases into a straight lane so the thumb
 * is easy to aim; leaving restores it.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun WavySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val thumbRadius = 7.dp
    val activeColor = AccentSolid
    val inactiveColor = SettingsBorder
    var hovered by remember { mutableStateOf(false) }
    var pressed by remember { mutableStateOf(false) }
    // 1 = full wave, 0 = straight lane. Animated so the track visibly glides
    // between the two instead of snapping under the pointer.
    val waveStrength = animateFloatAsState(
        targetValue = if (hovered || pressed) 0f else 1f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "waveStrength"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange, 0)
            }
            .sliderDrag(valueRange, span, thumbRadius, onValueChange) { pressed = it }
    ) {
        val inset = thumbRadius.toPx()
        val left = inset
        val right = size.width - inset
        val laneW = right - left
        if (laneW <= 0f) return@Canvas
        val centerY = size.height / 2f
        val amplitude = 2.5.dp.toPx() * waveStrength.value
        val wavelength = 30.dp.toPx()
        val stepPx = 3.dp.toPx()

        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        val lane = WaveLane(left, laneW, centerY, amplitude, wavelength, stepPx)
        drawPath(lane.pathTo(right), inactiveColor, style = stroke)
        val tipX = left + fraction * laneW
        if (fraction > 0f) {
            drawPath(lane.pathTo(tipX), activeColor, style = stroke)
        }
        drawCircle(Color.White, radius = inset, center = Offset(tipX, centerY))
        drawCircle(
            activeColor,
            radius = inset,
            center = Offset(tipX, centerY),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

/** Geometry of the slider's sine track, shared by both drawn segments. */
private data class WaveLane(
    val left: Float,
    val laneW: Float,
    val centerY: Float,
    val amplitude: Float,
    val wavelength: Float,
    val stepPx: Float
)

/**
 * The track from [left] up to [endX], tapered at both ends so it meets the
 * thumb and the row edge without a visible step.
 */
private fun WaveLane.pathTo(endX: Float): Path {
    val path = Path()
    var x = left
    path.moveTo(x, centerY)
    while (x < endX) {
        val nx = minOf(x + stepPx, endX)
        val fx = (nx - left) / laneW
        val envelope = minOf(1f, fx / 0.05f, (1f - fx) / 0.05f)
        val y = centerY + sin(2.0 * PI * (nx - left) / wavelength).toFloat() * amplitude * envelope
        path.lineTo(nx, y)
        x = nx
    }
    return path
}

/**
 * Press and drag along the slider lane, reporting the value under the
 * pointer and whether a press is in flight (the track stays straight while
 * it is, even if the pointer wanders off the row mid-drag).
 */
private fun Modifier.sliderDrag(
    valueRange: ClosedFloatingPointRange<Float>,
    span: Float,
    thumbInset: Dp,
    onValueChange: (Float) -> Unit,
    onPressedChange: (Boolean) -> Unit
): Modifier = pointerInput(valueRange) {
    fun valueAt(x: Float): Float {
        val inset = thumbInset.toPx()
        val lane = size.width - inset * 2f
        if (lane <= 0f) return valueRange.start
        return valueRange.start + ((x - inset) / lane).coerceIn(0f, 1f) * span
    }
    awaitEachGesture {
        val down = awaitFirstDown()
        onPressedChange(true)
        onValueChange(valueAt(down.position.x))
        down.consume()
        try {
            drag(down.id) { change ->
                onValueChange(valueAt(change.position.x))
                change.consume()
            }
        } finally {
            onPressedChange(false)
        }
    }
}
