package com.starkdroid.quicknotch.datasource

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.sun.jna.Memory
import java.awt.Rectangle
import java.awt.Window
import java.awt.image.BufferedImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

internal enum class MacGlassPreset(val blurAmount: Float, val brightness: Float) {
    REGULAR(0f, 0f),
    FROSTED(0.5f, 0f),
    DARK(0.4f, -0.3f)
}

internal data class MacBackdropFrame(
    val sharp: ImageBitmap,
    val blurred: ImageBitmap,
    val padPx: Int
)

internal class MacBackdropCapture(window: Window?) {
    private val ptr: Long =
        if (HostPlatform.isMac && window != null) resolveMacWindowPtr(window) ?: 0L else 0L

    val available: Boolean
        get() = HostPlatform.isMac && ptr != 0L

    private val _frame = MutableStateFlow<MacBackdropFrame?>(null)
    val frame: StateFlow<MacBackdropFrame?> = _frame.asStateFlow()

    @Volatile private var active = false
    @Volatile private var blurAmount = 0f
    @Volatile private var lastRect: Rectangle? = null
    @Volatile private var scale = 2f
    @Volatile private var closed = false

    private var buffer: Memory? = null

    init {
        if (available) captureLoop()
    }

    fun updateTarget(rect: Rectangle?, density: Float) {
        lastRect = rect?.clone() as? Rectangle
        if (density > 0f) scale = density
    }

    fun setPreset(preset: MacGlassPreset?) {
        val next = preset != null
        if (active && !next) _frame.value = null
        active = next
        blurAmount = preset?.blurAmount ?: 0f
    }

    fun close() {
        closed = true
        active = false
        _frame.value = null
    }

    private fun captureLoop() {
        val thread = Thread({
            while (!closed) {
                val executed = captureOnce()
                runCatching { Thread.sleep(if (executed) CaptureFrameMs else IdlePollMs) }
            }
        }, "quicknotch-mac-backdrop")
        thread.isDaemon = true
        thread.start()
    }

    private fun captureOnce(): Boolean {
        val rect = lastRect
        val valid = if (active && rect != null) {
            rect.takeIf { it.width > 0 && it.height > 0 }
        } else {
            null
        }
        if (valid != null) captureAndPublish(valid, scale, blurAmount)
        return valid != null
    }

    private fun captureAndPublish(rect: Rectangle, density: Float, blur: Float) {
        val padPx = (BackdropPadDp * density).roundToInt().coerceAtLeast(1)
        val outW = rect.width + padPx * 2
        val outH = rect.height + padPx * 2
        val bytes = outW.toLong() * outH * 4
        val memory = buffer?.takeIf { it.size() >= bytes } ?: Memory(bytes).also { buffer = it }
        memory.clear()
        val captured = MacAppKit.captureBackdrop(
            ptr = ptr,
            x = rect.x.toDouble(),
            y = rect.y.toDouble(),
            w = rect.width.toDouble(),
            h = rect.height.toDouble(),
            scale = density.toDouble(),
            padPx = padPx,
            outW = outW,
            outH = outH,
            out = memory
        )
        if (!captured) return
        val pixels = memory.getIntArray(0, outW * outH)
        fillTopEdge(pixels, outW, outH)
        val sharp = pixels.toImage(outW, outH)
        val blurred = if (blur > 0f) {
            val copy = pixels.copyOf()
            FrostMaterial.blur(copy, Rectangle(0, 0, outW, outH), blur * BlurSigmaScale)
            copy.toImage(outW, outH)
        } else {
            sharp
        }
        _frame.value = MacBackdropFrame(sharp, blurred, padPx)
    }

    private fun fillTopEdge(pixels: IntArray, width: Int, height: Int) {
        var first = 0
        while (first < height && !rowOpaque(pixels, width, first)) first++
        if (first in 1 until height) {
            for (y in 0 until first) {
                System.arraycopy(pixels, first * width, pixels, y * width, width)
            }
        }
    }

    private fun rowOpaque(pixels: IntArray, width: Int, y: Int): Boolean {
        val offset = y * width
        for (x in 0 until width) {
            if ((pixels[offset + x] ushr 24) != 0) return true
        }
        return false
    }

    private fun IntArray.toImage(width: Int, height: Int): ImageBitmap =
        BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, width, height, this@toImage, 0, width)
        }.toComposeImageBitmap()

    private companion object {
        const val BackdropPadDp = 20f
        const val BlurSigmaScale = 10.34f
        const val CaptureFrameMs = 33L
        const val IdlePollMs = 100L
    }
}
