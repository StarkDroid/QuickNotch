package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.starkdroid.quicknotch.theme.AccentSolid

@Composable
internal fun BrandMark(modifier: Modifier = Modifier) {
    val fill = AccentSolid
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = fill,
            cornerRadius = CornerRadius(size.width * 0.24f, size.height * 0.24f)
        )
        val glyph = Color.White.copy(alpha = 0.95f)
        val pillTopLeft = Offset(size.width * 0.129f, size.height * 0.383f)
        val pillSize = Size(size.width * 0.742f, size.height * 0.234f)
        drawRoundRect(
            color = glyph,
            topLeft = pillTopLeft,
            size = pillSize,
            cornerRadius = CornerRadius(pillSize.height / 2f),
            style = Stroke(width = size.width * 0.043f)
        )
        drawCircle(
            color = glyph,
            radius = size.width * 0.037f,
            center = Offset(size.width * 0.270f, size.height * 0.5f)
        )
        drawCircle(
            color = glyph,
            radius = size.width * 0.037f,
            center = Offset(size.width * 0.730f, size.height * 0.5f)
        )
        val barSize = Size(size.width * 0.117f, size.height * 0.0625f)
        drawRoundRect(
            color = glyph,
            topLeft = Offset(size.width * 0.441f, size.height * 0.469f),
            size = barSize,
            cornerRadius = CornerRadius(barSize.height / 2f)
        )
    }
}
