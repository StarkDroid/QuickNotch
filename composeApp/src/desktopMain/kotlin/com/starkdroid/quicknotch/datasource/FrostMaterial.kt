package com.starkdroid.quicknotch.datasource

import java.awt.Rectangle
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val FrostOpaqueAlpha = 0xFF000000.toInt()

internal object FrostMaterial {
    fun blur(pixels: IntArray, cap: Rectangle, sigmaPx: Float) {
        if (sigmaPx < 0.5f || cap.width < 3 || cap.height < 3) return
        val count = cap.width * cap.height
        val red = FloatArray(count)
        val green = FloatArray(count)
        val blue = FloatArray(count)
        for (i in 0 until count) {
            val p = pixels[i]
            red[i] = (p and 0xFF).toFloat()
            green[i] = ((p shr 8) and 0xFF).toFloat()
            blue[i] = ((p shr 16) and 0xFF).toFloat()
        }
        val scratch = FloatArray(maxOf(cap.width, cap.height))
        for (box in gaussianBoxes(sigmaPx)) {
            val radius = (box - 1) / 2
            if (radius <= 0) continue
            boxBlurH(red, scratch, cap.width, cap.height, radius)
            boxBlurV(red, scratch, cap.width, cap.height, radius)
            boxBlurH(green, scratch, cap.width, cap.height, radius)
            boxBlurV(green, scratch, cap.width, cap.height, radius)
            boxBlurH(blue, scratch, cap.width, cap.height, radius)
            boxBlurV(blue, scratch, cap.width, cap.height, radius)
        }
        for (i in 0 until count) {
            pixels[i] = FrostOpaqueAlpha or
                (blue[i].roundToInt().coerceIn(0, 255) shl 16) or
                (green[i].roundToInt().coerceIn(0, 255) shl 8) or
                red[i].roundToInt().coerceIn(0, 255)
        }
    }

    private fun boxBlurH(channel: FloatArray, scratch: FloatArray, width: Int, height: Int, radius: Int) {
        val inverse = 1f / (radius * 2 + 1)
        for (y in 0 until height) {
            val row = y * width
            System.arraycopy(channel, row, scratch, 0, width)
            var sum = 0f
            for (k in -radius..radius) sum += scratch[k.coerceIn(0, width - 1)]
            for (x in 0 until width) {
                channel[row + x] = sum * inverse
                sum += scratch[(x + radius + 1).coerceIn(0, width - 1)] -
                    scratch[(x - radius).coerceIn(0, width - 1)]
            }
        }
    }

    private fun boxBlurV(channel: FloatArray, scratch: FloatArray, width: Int, height: Int, radius: Int) {
        val inverse = 1f / (radius * 2 + 1)
        for (x in 0 until width) {
            for (y in 0 until height) scratch[y] = channel[y * width + x]
            var sum = 0f
            for (k in -radius..radius) sum += scratch[k.coerceIn(0, height - 1)]
            for (y in 0 until height) {
                channel[y * width + x] = sum * inverse
                sum += scratch[(y + radius + 1).coerceIn(0, height - 1)] -
                    scratch[(y - radius).coerceIn(0, height - 1)]
            }
        }
    }
}

private fun gaussianBoxes(sigma: Float): IntArray {
    val n = 3
    val ideal = sqrt(12f * sigma * sigma / n + 1f)
    var lo = floor(ideal).toInt().coerceAtLeast(1)
    if (lo % 2 == 0) lo -= 1
    val hi = lo + 2
    val mIdeal = (12f * sigma * sigma - n * lo * lo - 4f * n * lo - 3f * n) / (-4f * lo - 4)
    val m = round(mIdeal).toInt()
    return IntArray(n) { if (it < m) lo else hi }
}

