package com.starkdroid.quicknotch.datasource

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.ui.flushBottomRadius
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.GDI32
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinGDI
import com.sun.jna.win32.StdCallLibrary
import com.sun.jna.win32.W32APIOptions
import java.awt.Rectangle
import java.awt.Toolkit
import java.awt.Window
import java.awt.image.BufferedImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sqrt
internal class WindowsBackdropBlur private constructor(
    private val overlayHwnd: WinDef.HWND,
    private val scale: Float
) {

    @Volatile
    private var enabled = false

    @Volatile
    private var intensity = BlurRadiusMax

    @Volatile
    private var lastRect: Rectangle? = null

    @Volatile
    var paintCover: Rectangle? = null

    @Volatile
    private var closed = false

    private val excludedFromCapture: Boolean = excludeFromCapture(overlayHwnd)

    private val _frame = MutableStateFlow<ImageBitmap?>(null)
    val frame: StateFlow<ImageBitmap?> = _frame.asStateFlow()

    init {
        captureLoop()
    }

    fun setBlur(enabled: Boolean, intensity: Int) {
        if (this.enabled && !enabled) _frame.value = null
        this.enabled = enabled
        this.intensity = intensity.coerceIn(BlurRadiusMin, BlurRadiusMax)
    }

    fun updateIsland(rect: Rectangle?) {
        lastRect = rect?.clone() as Rectangle?
    }

    fun close() {
        closed = true
        if (excludedFromCapture) restoreCapture(overlayHwnd)
    }

    private fun captureLoop() {
        val thread = Thread({
            while (!closed) {
                val rect = lastRect.drawableOrNull()
                if (!enabled || rect == null) {
                    runCatching { Thread.sleep(IdlePollMs) }
                    continue
                }
                captureAndPublish(rect)
                runCatching { Thread.sleep(CaptureFrameMs) }
            }
        }, "quicknotch-blur-capture")
        thread.isDaemon = true
        thread.start()
    }

    private fun captureAndPublish(rect: Rectangle) {
        val origin = WinDef.RECT()
        val located = User32.INSTANCE.GetWindowRect(overlayHwnd, origin)
        val islandX = origin.left + rect.x
        val islandY = origin.top + rect.y
        val sigmaDp = frostSigmaDp(intensity)
        val strength = intensity / BlurRadiusMax.toFloat()
        val inflate = ((sigmaDp * FrostSigmaReach + FrostInflateMarginDp) * scale)
            .roundToInt()
            .coerceAtLeast(1)
        val wantX = islandX - inflate
        val wantY = islandY - inflate
        val wantW = rect.width + inflate * 2
        val wantH = rect.height + inflate * 2
        val vx = User32.INSTANCE.GetSystemMetrics(SmXVirtualScreen)
        val vy = User32.INSTANCE.GetSystemMetrics(SmYVirtualScreen)
        val vw = User32.INSTANCE.GetSystemMetrics(SmCxVirtualScreen)
        val vh = User32.INSTANCE.GetSystemMetrics(SmCyVirtualScreen)
        val capX = if (vw > 0) wantX.coerceIn(vx, vx + vw - 1) else wantX
        val capY = if (vh > 0) wantY.coerceIn(vy, vy + vh - 1) else wantY
        val capX2 = if (vw > 0) (wantX + wantW).coerceAtMost(vx + vw) else wantX + wantW
        val capY2 = if (vh > 0) (wantY + wantH).coerceAtMost(vy + vh) else wantY + wantH
        val capW = capX2 - capX
        val capH = capY2 - capY
        val captured = (
            if (located && capW > 0 && capH > 0) {
                captureScreen(capX, capY, capW, capH)
            } else {
                null
            }
            ) ?: return
        val cap = Rectangle(0, 0, capW, capH)
        val pad = (FrostHolePadDp * scale).roundToInt()
        val hole = Rectangle(
            islandX - capX - pad,
            islandY - capY - pad,
            rect.width + pad * 2,
            rect.height + pad * 2
        )
        paintCover?.let { cover ->
            hole.add(Rectangle(cover.x - capX, cover.y - capY, cover.width, cover.height))
        }
        if (!excludedFromCapture) {
            val fillSigmaPx = (FillSigmaFloor + (1f - FillSigmaFloor) * strength) *
                minOf(hole.width, hole.height) * FillSigmaFraction
            inpaintHole(captured, cap, hole, fillSigmaPx, pad)
        }
        addVibrancy(captured, cap)
        _frame.value = cropBuffer(
            pixels = captured,
            cap = cap,
            crop = Rectangle(islandX - capX, islandY - capY, rect.width, rect.height)
        ).toComposeImageBitmap()
    }

    private fun captureScreen(x: Int, y: Int, width: Int, height: Int): IntArray? =
        User32.INSTANCE.GetDC(null)?.let { screenDc ->
            runCatching {
                val memDc = gdi32.CreateCompatibleDC(screenDc)
                val bitmap = gdi32.CreateCompatibleBitmap(screenDc, width, height)
                try {
                    val previous = gdi32.SelectObject(memDc, bitmap)
                    gdi32.BitBlt(
                        memDc, 0, 0, width, height,
                        screenDc, x, y,
                        Srccopy or Captureblt
                    )
                    gdi32.SelectObject(memDc, previous)
                    val info = WinGDI.BITMAPINFO().apply {
                        bmiHeader.biSize = 40
                        bmiHeader.biWidth = width
                        bmiHeader.biHeight = -height
                        bmiHeader.biPlanes = 1
                        bmiHeader.biBitCount = 32
                        bmiHeader.biCompression = 0
                    }
                    val pixels = Memory(width.toLong() * height * 4)
                    val rows = gdi32.GetDIBits(screenDc, bitmap, 0, height, pixels, info, DibRgbColors)
                    if (rows == 0) {
                        null
                    } else {
                        pixels.getIntArray(0, width * height).also { argb ->
                            for (i in argb.indices) argb[i] = argb[i] or OpaqueAlpha
                        }
                    }
                } finally {
                    gdi32.DeleteObject(bitmap)
                    gdi32.DeleteDC(memDc)
                    User32.INSTANCE.ReleaseDC(null, screenDc)
                }
            }.getOrNull()
        }

    private fun inpaintHole(
        pixels: IntArray,
        cap: Rectangle,
        hole: Rectangle,
        fillSigmaPx: Float,
        featherPx: Int
    ) {
        val x0 = hole.x.coerceIn(0, cap.width)
        val x1 = (hole.x + hole.width).coerceIn(0, cap.width)
        val y0 = hole.y.coerceIn(0, cap.height)
        val y1 = (hole.y + hole.height).coerceIn(0, cap.height)
        if (x1 <= x0 || y1 <= y0) return
        val target = Rectangle(x0, y0, x1 - x0, y1 - y0)
        FrostGlass.harmonic(pixels, cap, target)
        if (fillSigmaPx < 0.5f) return
        val dense = pixels.copyOf()
        FrostMaterial.blur(dense, cap, fillSigmaPx)
        blendHole(pixels, dense, cap, target, featherPx)
    }

    private fun blendHole(pixels: IntArray, dense: IntArray, cap: Rectangle, target: Rectangle, featherPx: Int) {
        val feather = featherPx.coerceAtLeast(1).toFloat()
        val xEnd = target.x + target.width
        val yEnd = target.y + target.height
        for (y in target.y until yEnd) {
            val row = y * cap.width
            for (x in target.x until xEnd) {
                val dist = edgeDistance(cap, target, x, y)
                val weight = if (dist == Int.MAX_VALUE) 1f else (dist / feather).coerceIn(0f, 1f)
                val idx = row + x
                pixels[idx] = lerpArgb(pixels[idx], dense[idx], weight)
            }
        }
    }

    private fun edgeDistance(cap: Rectangle, target: Rectangle, x: Int, y: Int): Int {
        val left = if (target.x > 0) x - target.x else Int.MAX_VALUE
        val right = if (target.x + target.width < cap.width) {
            target.x + target.width - 1 - x
        } else {
            Int.MAX_VALUE
        }
        val top = if (target.y > 0) y - target.y else Int.MAX_VALUE
        val bottom = if (target.y + target.height < cap.height) {
            target.y + target.height - 1 - y
        } else {
            Int.MAX_VALUE
        }
        return minOf(left, right, top, bottom)
    }

    companion object {
        private const val Srccopy = 0x00CC0020
        private const val Captureblt = 0x40000000
        private const val DibRgbColors = 0

        private const val SmXVirtualScreen = 76
        private const val SmYVirtualScreen = 77
        private const val SmCxVirtualScreen = 78
        private const val SmCyVirtualScreen = 79

        private const val CaptureFrameMs = 50L
        private const val IdlePollMs = 120L

        fun install(window: Window?): WindowsBackdropBlur? {
            val handle = if (window != null && HostPlatform.isWindows) {
                resolvePeerLong(windowPeer(window), "getHWnd")
            } else {
                null
            }
            if (handle == null || handle == 0L) {
                if (HostPlatform.isWindows) {
                    System.err.println("QuickNotch: Windows backdrop blur off (no HWND)")
                }
                return null
            }
            val scale = runCatching {
                Toolkit.getDefaultToolkit().screenResolution / 96f
            }.getOrDefault(1f).coerceAtLeast(1f)
            return WindowsBackdropBlur(
                overlayHwnd = WinDef.HWND(Pointer(handle)),
                scale = scale
            )
        }
    }
}

private val gdi32 = GDI32.INSTANCE

private const val WdaExcludeFromCapture = 0x11

private interface User32DisplayAffinity : StdCallLibrary {
    companion object {
        val INSTANCE: User32DisplayAffinity =
            Native.load("user32", User32DisplayAffinity::class.java, W32APIOptions.DEFAULT_OPTIONS)
    }

    @Suppress("FunctionNaming")
    fun SetWindowDisplayAffinity(hWnd: WinDef.HWND, dwAffinity: Int): Boolean
}

private fun excludeFromCapture(hwnd: WinDef.HWND): Boolean =
    runCatching {
        User32DisplayAffinity.INSTANCE.SetWindowDisplayAffinity(hwnd, WdaExcludeFromCapture)
    }.getOrDefault(false)

private fun restoreCapture(hwnd: WinDef.HWND) {
    runCatching { User32DisplayAffinity.INSTANCE.SetWindowDisplayAffinity(hwnd, 0) }
}

private const val OpaqueAlpha = 0xFF000000.toInt()

private fun Rectangle?.drawableOrNull(): Rectangle? = this?.takeIf { it.width > 0 && it.height > 0 }

private class HarmonicGrid(val target: Rectangle, val cap: Rectangle) {
    private val step = ((maxOf(target.width, target.height) + GridLongEdge - 1) / GridLongEdge)
        .coerceAtLeast(1)
    val gw = (target.width / step).coerceAtLeast(MinGridEdge)
    val gh = (target.height / step).coerceAtLeast(MinGridEdge)
    val size = gw * gh
}

private class ColorGrid(val red: FloatArray, val green: FloatArray, val blue: FloatArray)

private const val GridLongEdge = 40
private const val MinGridEdge = 2
private const val RelaxIterations = 160

private object FrostMaterial {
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
            pixels[i] = OpaqueAlpha or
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
    }}

private object FrostGlass {
    fun harmonic(pixels: IntArray, cap: Rectangle, target: Rectangle) {
        val grid = HarmonicGrid(target, cap)
        val channels = ColorGrid(FloatArray(grid.size), FloatArray(grid.size), FloatArray(grid.size))
        val fixed = BooleanArray(grid.size)
        val average = seedBoundary(pixels, grid, channels, fixed) ?: return
        for (i in 0 until grid.size) {
            if (fixed[i]) continue
            channels.red[i] = average[0]
            channels.green[i] = average[1]
            channels.blue[i] = average[2]
        }
        repeat(RelaxIterations) {
            relax(channels.red, fixed, grid)
            relax(channels.green, fixed, grid)
            relax(channels.blue, fixed, grid)
        }
        upsample(pixels, grid, channels)
    }

    private fun seedBoundary(
        pixels: IntArray,
        grid: HarmonicGrid,
        channels: ColorGrid,
        fixed: BooleanArray
    ): FloatArray? {
        var sumRed = 0f
        var sumGreen = 0f
        var sumBlue = 0f
        var known = 0
        for (gy in 0 until grid.gh) {
            for (gx in 0 until grid.gw) {
                val sample = boundarySample(pixels, grid, gx, gy) ?: continue
                val idx = gy * grid.gw + gx
                channels.red[idx] = (sample and 0xFF).toFloat()
                channels.green[idx] = ((sample shr 8) and 0xFF).toFloat()
                channels.blue[idx] = ((sample shr 16) and 0xFF).toFloat()
                fixed[idx] = true
                sumRed += channels.red[idx]
                sumGreen += channels.green[idx]
                sumBlue += channels.blue[idx]
                known++
            }
        }
        if (known == 0) return null
        return floatArrayOf(sumRed / known, sumGreen / known, sumBlue / known)
    }

    private fun boundarySample(pixels: IntArray, grid: HarmonicGrid, gx: Int, gy: Int): Int? {
        val onXEdge = gx == 0 || gx == grid.gw - 1
        val onYEdge = gy == 0 || gy == grid.gh - 1
        if (!onXEdge && !onYEdge) return null
        val target = grid.target
        val sx = when {
            gx == 0 -> target.x - 1
            gx == grid.gw - 1 -> target.x + target.width
            else -> target.x + (gx * target.width) / grid.gw
        }
        val sy = when {
            gy == 0 -> target.y - 1
            gy == grid.gh - 1 -> target.y + target.height
            else -> target.y + (gy * target.height) / grid.gh
        }
        val usable = grid.cap.contains(sx, sy) && !target.contains(sx, sy)
        return if (usable) pixels[sy * grid.cap.width + sx] else null
    }

    private fun relax(field: FloatArray, fixed: BooleanArray, grid: HarmonicGrid) {
        for (y in 0 until grid.gh) {
            for (x in 0 until grid.gw) {
                val i = y * grid.gw + x
                if (fixed[i]) continue
                val left = field[y * grid.gw + (x - 1).coerceIn(0, grid.gw - 1)]
                val right = field[y * grid.gw + (x + 1).coerceIn(0, grid.gw - 1)]
                val top = field[(y - 1).coerceIn(0, grid.gh - 1) * grid.gw + x]
                val bottom = field[(y + 1).coerceIn(0, grid.gh - 1) * grid.gw + x]
                field[i] = (left + right + top + bottom) * 0.25f
            }
        }
    }

    private fun upsample(pixels: IntArray, grid: HarmonicGrid, channels: ColorGrid) {
        val target = grid.target
        fun lerp(field: FloatArray, fx: Float, fy: Float): Float {
            val x0 = floor(fx).toInt().coerceIn(0, grid.gw - 1)
            val x1 = (x0 + 1).coerceAtMost(grid.gw - 1)
            val y0 = floor(fy).toInt().coerceIn(0, grid.gh - 1)
            val y1 = (y0 + 1).coerceAtMost(grid.gh - 1)
            val tx = fx - x0
            val ty = fy - y0
            val top = field[y0 * grid.gw + x0] + (field[y0 * grid.gw + x1] - field[y0 * grid.gw + x0]) * tx
            val bottom = field[y1 * grid.gw + x0] + (field[y1 * grid.gw + x1] - field[y1 * grid.gw + x0]) * tx
            return top + (bottom - top) * ty
        }
        for (y in 0 until target.height) {
            val fy = (((y + 0.5f) * grid.gh) / target.height - 0.5f).coerceIn(0f, grid.gh - 1f)
            val row = (target.y + y) * grid.cap.width + target.x
            for (x in 0 until target.width) {
                val fx = (((x + 0.5f) * grid.gw) / target.width - 0.5f).coerceIn(0f, grid.gw - 1f)
                val r = lerp(channels.red, fx, fy)
                val g = lerp(channels.green, fx, fy)
                val b = lerp(channels.blue, fx, fy)
                pixels[row + x] = OpaqueAlpha or
                    (b.roundToInt().coerceIn(0, 255) shl 16) or
                    (g.roundToInt().coerceIn(0, 255) shl 8) or
                    r.roundToInt().coerceIn(0, 255)
            }
        }
    }}

private fun addVibrancy(pixels: IntArray, cap: Rectangle) {
    val count = cap.width * cap.height
    for (i in 0 until count) {
        val p = pixels[i]
        val r = (p and 0xFF).toFloat()
        val g = ((p shr 8) and 0xFF).toFloat()
        val b = ((p shr 16) and 0xFF).toFloat()
        val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
        val nr = glassChannel(luma, r)
        val ng = glassChannel(luma, g)
        val nb = glassChannel(luma, b)
        pixels[i] = OpaqueAlpha or (nb shl 16) or (ng shl 8) or nr
    }
}

private fun glassChannel(luma: Float, channel: Float): Int {
    val saturated = luma + (channel - luma) * VibrancySaturation
    val hazed = saturated + (255f - saturated) * FrostHaze
    return hazed.roundToInt().coerceIn(0, 255)
}

private fun lerpArgb(from: Int, to: Int, t: Float): Int {
    val u = t.coerceIn(0f, 1f)
    val fr = from and 0xFF
    val fg = (from shr 8) and 0xFF
    val fb = (from shr 16) and 0xFF
    val r = (fr + ((to and 0xFF) - fr) * u).roundToInt().coerceIn(0, 255)
    val g = (fg + (((to shr 8) and 0xFF) - fg) * u).roundToInt().coerceIn(0, 255)
    val b = (fb + (((to shr 16) and 0xFF) - fb) * u).roundToInt().coerceIn(0, 255)
    return OpaqueAlpha or (b shl 16) or (g shl 8) or r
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

private fun cropBuffer(pixels: IntArray, cap: Rectangle, crop: Rectangle): BufferedImage {
    val x = crop.x.coerceIn(0, cap.width)
    val y = crop.y.coerceIn(0, cap.height)
    val w = crop.width.coerceAtMost((cap.width - x).coerceAtLeast(0)).coerceAtLeast(1)
    val h = crop.height.coerceAtMost((cap.height - y).coerceAtLeast(0)).coerceAtLeast(1)
    val out = IntArray(w * h)
    for (row in 0 until h) {
        System.arraycopy(pixels, (y + row) * cap.width + x, out, row * w, w)
    }
    return BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB).apply {
        setRGB(0, 0, w, h, out, 0, w)
    }
}

private const val FrostRadiusMaxDp = 12f
private const val FrostRampExponent = 1.25f

internal fun frostSigmaDp(intensity: Int): Float {
    val normalized = intensity.coerceIn(BlurRadiusMin, BlurRadiusMax) / BlurRadiusMax.toFloat()
    return FrostRadiusMaxDp * normalized * normalized.pow(FrostRampExponent - 1f)
}

private const val VibrancySaturation = 1.2f
private const val FrostHaze = 0.03f

private const val FillSigmaFloor = 0.25f
private const val FillSigmaFraction = 0.3f



private const val FrostSigmaReach = 3f
private const val FrostInflateMarginDp = 8f

private const val FrostHolePadDp = 5f

internal data class BlurFrame(
    val w: Double,
    val h: Double,
    val cornerRadius: Double,
    val roundTop: Boolean,
    val intensity: Double,
    val top: Double = 0.0
)

internal class MacContentBlur(window: Window?) {

    private val ptr: Long =
        if (HostPlatform.isMac && window != null) resolveMacWindowPtr(window) ?: 0L else 0L

    val available: Boolean
        get() = HostPlatform.isMac && ptr != 0L && MacAppKit.windowResponds(ptr)

    fun close() {
        if (ptr != 0L) MacAppKit.setContentBlur(ptr, false, BlurFrame(0.0, 0.0, 0.0, false, 0.0))
    }

    @Suppress("LongParameterList")
    fun apply(
        enabled: Boolean,
        island: DpSize,
        expanded: Boolean,
        style: NotchStyle,
        intensity: Int,
        top: Dp = 0.dp
    ) {
        if (!HostPlatform.isMac || ptr == 0L) return
        if (!enabled) {
            MacAppKit.setContentBlur(ptr, false, BlurFrame(0.0, 0.0, 0.0, false, 0.0))
            return
        }
        MacAppKit.setContentBlur(
            ptr,
            true,
            BlurFrame(
                w = island.width.value.toDouble(),
                h = island.height.value.toDouble(),
                cornerRadius = if (style.capsule) {
                    if (expanded) 18.0 else 14.0
                } else {
                    flushBottomRadius(island.width.value, island.height.value).toDouble()
                },
                roundTop = style.capsule,
                intensity = intensity.coerceIn(BlurRadiusMin, BlurRadiusMax).toDouble(),
                top = top.value.toDouble()
            )
        )
    }
}

internal const val BlurRadiusMin = 0
internal const val BlurRadiusMax = 40
