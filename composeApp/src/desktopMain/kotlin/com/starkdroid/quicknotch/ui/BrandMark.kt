package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke

private val BrandCream = Color(0xFFFFFDF6)
private val BrandInk = Color(0xFF211C13)
private val BrandTomato = Color(0xFFE8481C)

@Composable
internal fun BrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = w * 0.24f
        drawRoundRect(
            color = BrandCream,
            cornerRadius = CornerRadius(corner, corner)
        )
        val inset = w * 0.0469f
        val ring = Path().apply {
            fillType = PathFillType.EvenOdd
            addRoundRect(RoundRect(0f, 0f, w, h, corner, corner))
            addRoundRect(
                RoundRect(
                    inset, inset, w - inset, h - inset,
                    corner - inset, corner - inset
                )
            )
        }
        drawPath(ring, BrandInk)
        val pillTopLeft = Offset(w * 0.207f, h * 0.363f)
        val pillSize = Size(w * 0.586f, h * 0.273f)
        drawRoundRect(
            color = BrandInk,
            topLeft = pillTopLeft,
            size = pillSize,
            cornerRadius = CornerRadius(pillSize.height / 2f),
            style = Stroke(width = w * 0.0664f)
        )
        drawCircle(
            color = BrandTomato,
            radius = w * 0.0547f,
            center = Offset(w * 0.328f, h * 0.5f)
        )
        drawCircle(
            color = BrandTomato,
            radius = w * 0.0547f,
            center = Offset(w * 0.672f, h * 0.5f)
        )
        val barSize = Size(w * 0.125f, h * 0.0664f)
        drawRoundRect(
            color = BrandTomato,
            topLeft = Offset(w * 0.4375f, h * 0.467f),
            size = barSize,
            cornerRadius = CornerRadius(barSize.height / 2f)
        )
    }
}
