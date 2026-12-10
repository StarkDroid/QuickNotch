package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.theme.AccentSolid
import com.starkdroid.quicknotch.theme.SettingsBorder
import kotlin.math.PI
import kotlin.math.sin

/**
 * Material 3 wavy slider for the settings rows: a sine track in the accent
 * colour up to the thumb, faded behind it, with a round thumb. Drawn in the
 * same language as the notch's playhead, so the island and the settings read
 * as one app. A press or drag updates the value continuously.
 */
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

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange, 0)
            }
            .pointerInput(valueRange) {
                fun valueAt(x: Float): Float {
                    val inset = thumbRadius.toPx()
                    val lane = size.width - inset * 2f
                    if (lane <= 0f) return valueRange.start
                    return valueRange.start + ((x - inset) / lane).coerceIn(0f, 1f) * span
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    onValueChange(valueAt(down.position.x))
                    down.consume()
                    drag(down.id) { change ->
                        onValueChange(valueAt(change.position.x))
                        change.consume()
                    }
                }
            }
    ) {
        val inset = thumbRadius.toPx()
        val left = inset
        val right = size.width - inset
        val laneW = right - left
        if (laneW <= 0f) return@Canvas
        val centerY = size.height / 2f
        val amplitude = 2.5.dp.toPx()
        val wavelength = 30.dp.toPx()
        val stepPx = 3.dp.toPx()

        fun wavePath(endX: Float): Path {
            val path = Path()
            var x = left
            path.moveTo(x, centerY)
            while (x < endX) {
                val nx = minOf(x + stepPx, endX)
                val fx = (nx - left) / laneW
                val envelope = minOf(1f, fx / 0.05f, (1f - fx) / 0.05f)
                val y = centerY +
                    sin(2.0 * PI * (nx - left) / wavelength).toFloat() * amplitude * envelope
                path.lineTo(nx, y)
                x = nx
            }
            return path
        }

        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        drawPath(wavePath(right), inactiveColor, style = stroke)
        val tipX = left + fraction * laneW
        if (fraction > 0f) {
            drawPath(wavePath(tipX), activeColor, style = stroke)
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
