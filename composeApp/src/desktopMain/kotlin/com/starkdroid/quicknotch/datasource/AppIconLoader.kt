package com.starkdroid.quicknotch.datasource

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.starkdroid.quicknotch.model.AppItem
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

object AppIconLoader {
    internal const val cachedIconMaxPx = 128

    private val iconLoadGate = Semaphore(
        permits = minOf(8, maxOf(4, Runtime.getRuntime().availableProcessors() / 2))
    )

    fun getCachedIcon(id: String): ImageBitmap? {
        return if (HostPlatform.isMac) {
            MacAppIconLoader.getCachedIcon(id)
        } else {
            Win32ShellIconLoader.getCachedIcon(id)
        }
    }

    suspend fun loadIcon(app: AppItem): ImageBitmap = iconLoadGate.withPermit {
        if (HostPlatform.isMac) {
            MacAppIconLoader.loadIcon(app)
        } else {
            Win32ShellIconLoader.loadIcon(app)
        }
    }

    fun generateMonogramIcon(title: String, size: Int = 64): ImageBitmap {
        val letter = title.trim().take(1).uppercase().ifEmpty { "A" }
        val img = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        val g2d = img.createGraphics()
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
            val hash = title.hashCode()
            val colors = listOf(
                java.awt.Color(99, 102, 241),
                java.awt.Color(56, 189, 248),
                java.awt.Color(168, 85, 247),
                java.awt.Color(236, 72, 153),
                java.awt.Color(34, 197, 94),
                java.awt.Color(245, 158, 11)
            )
            val bg = colors[kotlin.math.abs(hash) % colors.size]
            g2d.color = bg
            g2d.fillRoundRect(2, 2, size - 4, size - 4, 18, 18)
            g2d.color = java.awt.Color(255, 255, 255, 240)
            val fontName = if (HostPlatform.isMac) "SF Pro Display" else "Segoe UI"
            g2d.font = Font(fontName, Font.BOLD, (size * 0.45).toInt())
            val fm = g2d.fontMetrics
            val textWidth = fm.stringWidth(letter)
            val textHeight = fm.ascent
            val x = (size - textWidth) / 2
            val y = ((size - fm.height) / 2) + textHeight
            g2d.drawString(letter, x, y)
        } finally {
            g2d.dispose()
        }
        return img.toComposeImageBitmap()
    }
}

internal fun ImageBitmap.downscaleForCache(): ImageBitmap {
    if (width <= AppIconLoader.cachedIconMaxPx && height <= AppIconLoader.cachedIconMaxPx) return this
    val awt = toAwtImage()
    val longEdge = max(awt.width, awt.height)
    val ratio = AppIconLoader.cachedIconMaxPx.toFloat() / longEdge
    val tw = (awt.width * ratio).roundToInt().coerceAtLeast(1)
    val th = (awt.height * ratio).roundToInt().coerceAtLeast(1)
    return awt.areaDownscale(tw, th).toComposeImageBitmap()
}

private data class AreaSpan(
    val start: Double,
    val end: Double,
    val first: Int,
    val last: Int
)

private class AreaAxis(source: Int, target: Int) {
    private val scale = source.toDouble() / target
    private val limit = source - 1

    fun span(index: Int): AreaSpan {
        val start = index * scale
        val end = start + scale
        val first = floor(start).toInt().coerceIn(0, limit)
        val last = ceil(end).toInt().coerceIn(first + 1, limit + 1)
        return AreaSpan(start, end, first, last)
    }
}

private fun BufferedImage.areaDownscale(tw: Int, th: Int): BufferedImage {
    val sw = width
    val sh = height
    val src = getRGB(0, 0, sw, sh, null, 0, sw)
    val dst = IntArray(tw * th)
    val xAxis = AreaAxis(sw, tw)
    val yAxis = AreaAxis(sh, th)
    for (dy in 0 until th) {
        val ySpan = yAxis.span(dy)
        for (dx in 0 until tw) {
            dst[dy * tw + dx] = averageArea(src, sw, xAxis.span(dx), ySpan)
        }
    }
    return BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB).apply {
        setRGB(0, 0, tw, th, dst, 0, tw)
    }
}

private fun averageArea(src: IntArray, srcWidth: Int, xSpan: AreaSpan, ySpan: AreaSpan): Int {
    var sumA = 0.0
    var sumR = 0.0
    var sumG = 0.0
    var sumB = 0.0
    var sumW = 0.0
    for (sy in ySpan.first until ySpan.last) {
        val wy = (minOf(ySpan.end, sy + 1.0) - maxOf(ySpan.start, sy.toDouble())).coerceAtLeast(0.0)
        val rowOffset = sy * srcWidth
        for (sx in xSpan.first until xSpan.last) {
            val wx = (minOf(xSpan.end, sx + 1.0) - maxOf(xSpan.start, sx.toDouble())).coerceAtLeast(0.0)
            val w = wx * wy
            sumW += w
            val p = src[rowOffset + sx]
            val a = (p ushr 24) and 0xFF
            val weightedAlpha = a * w
            sumA += weightedAlpha
            sumR += ((p shr 16) and 0xFF) * weightedAlpha
            sumG += ((p shr 8) and 0xFF) * weightedAlpha
            sumB += (p and 0xFF) * weightedAlpha
        }
    }
    return packAverage(sumA, sumW, sumR, sumG, sumB)
}

private fun packAverage(
    sumA: Double,
    sumW: Double,
    sumR: Double,
    sumG: Double,
    sumB: Double
): Int {
    if (sumA <= 0.0 || sumW <= 0.0) return 0
    val a = (sumA / sumW).roundToInt().coerceIn(0, 255)
    val r = (sumR / sumA).roundToInt().coerceIn(0, 255)
    val g = (sumG / sumA).roundToInt().coerceIn(0, 255)
    val b = (sumB / sumA).roundToInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}
