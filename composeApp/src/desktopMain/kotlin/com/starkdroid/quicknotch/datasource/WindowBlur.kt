package com.starkdroid.quicknotch.datasource

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.ui.flushBottomRadius
import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.GDI32
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinGDI
import java.awt.Rectangle
import java.awt.Toolkit
import java.awt.Window
import java.awt.image.BufferedImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sqrt
/**
 * Backdrop blur: a macOS helper panel; on Windows a captured and blurred strip
 * clipped by Compose to the island shape. The native acrylic-accent helper was
 * removed: on current Windows builds the accent ignores the window region, so
 * its blur spilled square past the rounded silhouette. Missing bridge keeps
 * the last frame or painted glass.
 */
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

    /** Extra area the overlay may paint while the island animates (the dock
     *  layer spans the expanded footprint during a collapse). Never part of
     *  the touch target; only kept out of the backdrop capture. */
    @Volatile
    var paintCover: Rectangle? = null

    @Volatile
    private var closed = false

    private val _frame = MutableStateFlow<ImageBitmap?>(null)
    val frame: StateFlow<ImageBitmap?> = _frame.asStateFlow()

    init {
        captureLoop()
    }

    fun setBlur(enabled: Boolean, intensity: Int) {
        // Only drop the held frame when the frost is switched off. Blanking it
        // on every intensity tick made the notch flicker while the slider was
        // dragged; a new capture lands within one frame interval anyway.
        if (this.enabled && !enabled) _frame.value = null
        this.enabled = enabled
        this.intensity = intensity.coerceIn(BlurRadiusMin, BlurRadiusMax)
    }

    /** Feeds the latest island rect (window-client px) to the capture thread. */
    fun updateIsland(rect: Rectangle?) {
        lastRect = rect?.clone() as Rectangle?
    }

    fun close() {
        closed = true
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
        // Physical px end to end: the compose rect, the window origin
        // (per-monitor-aware process) and the screen DC all speak the same
        // units.
        val islandX = origin.left + rect.x
        val islandY = origin.top + rect.y
        val sigmaDp = FrostRadiusBaseDp + intensity * FrostRadiusPerStepDp
        // The hole fill is the blur the eye actually sees inside the island
        // (the filled hole is the island's backdrop), so it scales with the
        // slider instead of staying fixed. The floor keeps the
        // nearest-neighbour fill's seams smoothed even at the lowest setting.
        val strength = intensity / BlurRadiusMax.toFloat()
        // Capture only as far past the island as the widest blur reaches.
        val inflate = ((sigmaDp * FrostSigmaReach + FrostInflateMarginDp) * scale)
            .roundToInt()
            .coerceAtLeast(1)
        val wantX = islandX - inflate
        val wantY = islandY - inflate
        val wantW = rect.width + inflate * 2
        val wantH = rect.height + inflate * 2
        // Clamp into the virtual screen: the island is flush at the top, so
        // the wanted rect always pokes above y=0 and an unclamped BitBlt
        // would fail every frame. Clamp both edges independently — shifting
        // the origin up must also shrink the height, or the capture runs a
        // wasted band below the island.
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
        // Everything this window paints - scrim, content, the outline ring
        // straddling the edge - lands in the capture and must never reach the
        // backdrop (it would ghost the clock into the blur). The hole is the
        // island rect plus the ring's reach, in capture-local px.
        val pad = (FrostHolePadDp * scale).roundToInt()
        val hole = Rectangle(
            islandX - capX - pad,
            islandY - capY - pad,
            rect.width + pad * 2,
            rect.height + pad * 2
        )
        // The dock layer spans the expanded footprint while it fades, so it can
        // paint outside the shrinking island; keep all of it out of the capture.
        paintCover?.let { cover ->
            hole.add(Rectangle(cover.x - capX, cover.y - capY, cover.width, cover.height))
        }
        val maxFillSigmaPx = (minOf(hole.width, hole.height) * FillSigmaFraction)
            .coerceAtLeast(MinFillSigmaPx)
        val fillStrength = FillScaleFloor + (1f - FillScaleFloor) * strength
        inpaintHole(captured, cap, hole, (maxFillSigmaPx * fillStrength).coerceAtLeast(MinHoleSmoothPx * scale))
        blurArgb(captured, cap, sigmaDp * scale)
        addGrain(captured, cap, strength)
        // The crop makes the published bitmap exactly island-sized — the
        // frost leaf blits it 1:1 under the scrim.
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
                    // GetDIBits refuses a bitmap selected into a DC — restore
                    // first.
                    gdi32.SelectObject(memDc, previous)
                    val info = WinGDI.BITMAPINFO().apply {
                        bmiHeader.biSize = 40
                        bmiHeader.biWidth = width
                        // Negative height = top-down rows, no mirroring needed.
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
                            // 32bpp BI_RGB leaves the alpha byte undefined —
                            // force opaque or the frost would draw
                            // transparent.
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

    private fun inpaintHole(pixels: IntArray, cap: Rectangle, hole: Rectangle, fillSigmaPx: Float) {
        val target = clampedHole(hole, cap) ?: return
        val original = pixels.copyOf()
        val filled = pixels.copyOf()
        blurArgb(filled, cap, fillSigmaPx)
        val feather = (minOf(target.width, target.height) * FeatherFraction)
            .coerceAtLeast(MinFeatherPx)
        val x1 = target.x + target.width
        val y1 = target.y + target.height
        for (y in target.y until y1) {
            val row = y * cap.width
            for (x in target.x until x1) {
                val dist = minOf(x - target.x, x1 - 1 - x, y - target.y, y1 - 1 - y).toFloat()
                val weight = (dist / feather).coerceIn(0f, 1f)
                if (weight <= 0f) continue
                val idx = row + x
                val from = original[idx]
                val to = filled[idx]
                val r = ((from and 0xFF) * (1f - weight) + (to and 0xFF) * weight).roundToInt()
                val g = (((from shr 8) and 0xFF) * (1f - weight) +
                    ((to shr 8) and 0xFF) * weight).roundToInt()
                val b = (((from shr 16) and 0xFF) * (1f - weight) +
                    ((to shr 16) and 0xFF) * weight).roundToInt()
                pixels[idx] = OpaqueAlpha or (b shl 16) or (g shl 8) or r
            }
        }
    }

    private fun blurArgb(pixels: IntArray, cap: Rectangle, sigmaPx: Float) {
        if (sigmaPx < 0.5f || cap.width < 3 || cap.height < 3) return
        val scratch = IntArray(maxOf(cap.width, cap.height))
        for (box in gaussianBoxes(sigmaPx)) {
            val r = (box - 1) / 2
            if (r <= 0) continue
            boxBlurH(pixels, scratch, cap, r)
            boxBlurV(pixels, scratch, cap, r)
        }
    }

    private fun boxBlurH(pixels: IntArray, scratch: IntArray, cap: Rectangle, r: Int) {
        val win = r * 2 + 1
        for (y in 0 until cap.height) {
            val row = y * cap.width
            System.arraycopy(pixels, row, scratch, 0, cap.width)
            var sr = 0
            var sg = 0
            var sb = 0
            for (k in -r..r) {
                val v = scratch[k.coerceIn(0, cap.width - 1)]
                sr += v and 0xFF
                sg += (v shr 8) and 0xFF
                sb += (v shr 16) and 0xFF
            }
            for (x in 0 until cap.width) {
                pixels[row + x] = OpaqueAlpha or
                    ((sr / win) shl 16) or ((sg / win) shl 8) or (sb / win)
                val out = scratch[(x - r).coerceIn(0, cap.width - 1)]
                val inn = scratch[(x + r + 1).coerceIn(0, cap.width - 1)]
                sr += (inn and 0xFF) - (out and 0xFF)
                sg += ((inn shr 8) and 0xFF) - ((out shr 8) and 0xFF)
                sb += ((inn shr 16) and 0xFF) - ((out shr 16) and 0xFF)
            }
        }
    }

    private fun boxBlurV(pixels: IntArray, scratch: IntArray, cap: Rectangle, r: Int) {
        val win = r * 2 + 1
        for (x in 0 until cap.width) {
            for (y in 0 until cap.height) scratch[y] = pixels[y * cap.width + x]
            var sr = 0
            var sg = 0
            var sb = 0
            for (k in -r..r) {
                val v = scratch[k.coerceIn(0, cap.height - 1)]
                sr += v and 0xFF
                sg += (v shr 8) and 0xFF
                sb += (v shr 16) and 0xFF
            }
            for (y in 0 until cap.height) {
                pixels[y * cap.width + x] = OpaqueAlpha or
                    ((sr / win) shl 16) or ((sg / win) shl 8) or (sb / win)
                val out = scratch[(y - r).coerceIn(0, cap.height - 1)]
                val inn = scratch[(y + r + 1).coerceIn(0, cap.height - 1)]
                sr += (inn and 0xFF) - (out and 0xFF)
                sg += ((inn shr 8) and 0xFF) - ((out shr 8) and 0xFF)
                sb += ((inn shr 16) and 0xFF) - ((out shr 16) and 0xFF)
            }
        }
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
            // Dp→px at the system scale, the same density Compose draws with.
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

private const val OpaqueAlpha = 0xFF000000.toInt()

private fun Rectangle?.drawableOrNull(): Rectangle? = this?.takeIf { it.width > 0 && it.height > 0 }

private fun clampedHole(hole: Rectangle, cap: Rectangle): Rectangle? {
    val x0 = hole.x.coerceIn(0, cap.width)
    val x1 = (hole.x + hole.width).coerceIn(0, cap.width)
    val y0 = hole.y.coerceIn(0, cap.height)
    val y1 = (hole.y + hole.height).coerceIn(0, cap.height)
    return if (x1 - x0 < 2 || y1 <= y0) null else Rectangle(x0, y0, x1 - x0, y1 - y0)
}

private fun addGrain(pixels: IntArray, cap: Rectangle, strength: Float) {
    // Grain fades with the blur: at a light frost it read as pixel noise.
    val amplitude = GrainFloor + (1f - GrainFloor) * strength
    for (y in 0 until cap.height) {
        val row = y * cap.width
        for (x in 0 until cap.width) {
            var h = x * 374761393 + y * 668265263
            h = h xor (h ushr 13)
            h *= 1274126177
            val delta = ((((h ushr 24) and 0xFF) - 128) / FrostGrainDivisor.toFloat() * amplitude)
                .roundToInt()
            if (delta == 0) continue
            val idx = row + x
            val p = pixels[idx]
            val r = ((p and 0xFF) + delta).coerceIn(0, 255)
            val g = (((p shr 8) and 0xFF) + delta).coerceIn(0, 255)
            val b = (((p shr 16) and 0xFF) + delta).coerceIn(0, 255)
            pixels[idx] = OpaqueAlpha or (b shl 16) or (g shl 8) or r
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

private const val FrostRadiusBaseDp = 0f
private const val FrostRadiusPerStepDp = 0.6f

private const val FillSigmaFraction = 0.35f
private const val MinFillSigmaPx = 12f
private const val FeatherFraction = 0.22f
private const val MinFeatherPx = 6f

private const val FillScaleFloor = 0.5f
private const val MinHoleSmoothPx = 3f

private const val FrostGrainDivisor = 18
private const val GrainFloor = 0.25f



private const val FrostSigmaReach = 3f
private const val FrostInflateMarginDp = 6f

private const val FrostHolePadDp = 5f

/** Island size, corner mask and intensity for the macOS helper window. */
internal data class BlurFrame(
    val w: Double,
    val h: Double,
    val cornerRadius: Double,
    val roundTop: Boolean,
    val intensity: Double,
    /** Distance from the window's top edge down to the island (points). */
    val top: Double = 0.0
)

/**
 * Drives the bridge's helper blur window, which tracks the animated island.
 */
internal class MacContentBlur(window: Window?) {

    private val ptr: Long =
        if (HostPlatform.isMac && window != null) resolveMacWindowPtr(window) ?: 0L else 0L

    /** True once the bridge answers for this window; gates the blur scrim. */
    val available: Boolean
        get() = HostPlatform.isMac && ptr != 0L && MacAppKit.windowResponds(ptr)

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
                // Must match the island silhouette exactly: a squarer mask than the island's
                // bottom curve leaves a frost lip outside the tinted body at both corners.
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

/** Blur intensity slider bounds, shared by the settings tab and both bridges. */
internal const val BlurRadiusMin = 0
internal const val BlurRadiusMax = 40
