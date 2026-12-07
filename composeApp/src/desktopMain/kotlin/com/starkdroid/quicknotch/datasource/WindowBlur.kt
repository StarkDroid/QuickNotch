package com.starkdroid.quicknotch.datasource

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.DpSize
import com.starkdroid.quicknotch.model.NotchStyle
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
    /** System scale (dp→px), the same density Compose draws with. */
    private val scale: Float
) {

    /** Whether capture is requested by the surface choice. Written from the
     *  EDT (setBlur), read by the capture thread. */
    @Volatile
    private var enabled = false

    /** Intensity slider value; drives the blur sigma on the capture thread. */
    @Volatile
    private var intensity = BlurRadiusMax

    /** Last island rect fed in (window-client physical px). Written from the
     *  EDT (layout feeds), read by the capture thread. */
    @Volatile
    private var lastRect: Rectangle? = null

    /** Set by [close]; stops the capture loop. */
    @Volatile
    private var closed = false

    /** Latest captured backdrop; the frost leaf redraws on each new frame. */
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

    /**
     * ~30 fps while enabled, idle otherwise; the daemon publishes one
     * immutable ImageBitmap.
     */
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

    /** Capture → inpaint self-drawn hole → Gaussian → crop to the island. */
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
        // slider instead of staying fixed: at 1/40 it used to look maxed. At
        // the maximum it lands on its original strength, so the heaviest
        // frost is unchanged. The floor keeps the nearest-neighbour fill's
        // seams smoothed even at the lowest setting.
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
        val maxFillSigmaPx = (minOf(hole.width, hole.height) * FillSigmaFraction)
            .coerceAtLeast(MinFillSigmaPx)
        inpaintHole(captured, cap, hole, (maxFillSigmaPx * strength).coerceAtLeast(MinHoleSmoothPx * scale))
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

    /**
     * BitBlt to top-down 32bpp ARGB. A native failure returns null and the
     * previous frame stays.
     */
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

    /**
     * Replaces the self-drawn hole (the notch's own pixels in the capture) with
     * a fill sourced only from outside it, feathered into the hole. The old
     * fill blurred the strip with the hole's own content included, so at low
     * blur the clock and scrim ghosted through; the ring-sourced fill cannot.
     */
    private fun inpaintHole(pixels: IntArray, cap: Rectangle, hole: Rectangle, fillSigmaPx: Float) {
        val target = clampedHole(hole, cap) ?: return
        val original = pixels.copyOf()
        fillHoleFromRing(pixels, cap, target)
        val filled = pixels.copyOf()
        blurArgb(filled, cap, fillSigmaPx)
        val feather = (minOf(target.width, target.height) * FeatherFraction).coerceAtLeast(MinFeatherPx)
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

    /**
     * Three separable box passes with clamp-to-edge sampling; the capture is
     * inflated past the island.
     */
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

    /** Horizontal box pass; reads a row copy so the in-place slide never sees
     *  its own writes. */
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

    /** Vertical box pass; same contract as [boxBlurH], columns via stride. */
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
        /** BitBlt rop: plain copy + include layered windows below us. */
        private const val Srccopy = 0x00CC0020
        private const val Captureblt = 0x40000000
        private const val DibRgbColors = 0

        /** Virtual-screen metrics: the notch may straddle a monitor edge and
         *  always pokes above y=0, so capture rects are clamped into it. */
        private const val SmXVirtualScreen = 76
        private const val SmYVirtualScreen = 77
        private const val SmCxVirtualScreen = 78
        private const val SmCyVirtualScreen = 79

        /** Capture cadence while the notch is visible. The blur sits behind the
         *  island, so 20 fps is enough; extra frames only cost BitBlt + Gaussian. */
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

/** Force-opaque mask for the undefined alpha byte of a 32bpp BI_RGB
 *  scanline (int ARGB layout). */
private const val OpaqueAlpha = 0xFF000000.toInt()

/** The island feed, or null while it is unmeasured / degenerate — the capture
 *  thread idles on null instead of blitting an empty strip every frame. */
private fun Rectangle?.drawableOrNull(): Rectangle? = this?.takeIf { it.width > 0 && it.height > 0 }

/** Hole clamped into the capture; null when degenerate. */
private fun clampedHole(hole: Rectangle, cap: Rectangle): Rectangle? {
    val x0 = hole.x.coerceIn(0, cap.width)
    val x1 = (hole.x + hole.width).coerceIn(0, cap.width)
    val y0 = hole.y.coerceIn(0, cap.height)
    val y1 = (hole.y + hole.height).coerceIn(0, cap.height)
    return if (x1 - x0 < 2 || y1 <= y0) null else Rectangle(x0, y0, x1 - x0, y1 - y0)
}

/**
 * Fills the hole with the nearest pixels from outside it: a two-pass chamfer
 * distance transform that carries each pixel's nearest source along, so the
 * result is an isotropic Voronoi continuation of the ring (smoothed afterwards
 * by the Gaussian) instead of a directional smear. Sourcing only from outside
 * the hole is what keeps the notch's own painted content out of the fill.
 */
private fun fillHoleFromRing(pixels: IntArray, cap: Rectangle, hole: Rectangle) {
    val width = cap.width
    val height = cap.height
    // One padding ring around the capture lets the sweep run without bounds
    // checks: the ring is never a source (its distance stays FarDistance), so
    // it cannot win the nearest-source race, and no index wraps or overflows.
    val pw = width + 2
    val ph = height + 2
    val dist = IntArray(pw * ph) { FarDistance }
    val nearest = IntArray(pw * ph) { p ->
        val x = p % pw - 1
        val y = p / pw - 1
        if (x in 0 until width && y in 0 until height) y * width + x else -1
    }
    for (y in 0 until height) {
        for (x in 0 until width) {
            val inHole = x >= hole.x && x < hole.x + hole.width &&
                y >= hole.y && y < hole.y + hole.height
            if (!inHole) dist[(y + 1) * pw + x + 1] = 0
        }
    }
    sweep(dist, nearest, pw, ph, forward = true)
    sweep(dist, nearest, pw, ph, forward = false)
    for (y in hole.y until hole.y + hole.height) {
        val row = y * width
        for (x in hole.x until hole.x + hole.width) {
            pixels[row + x] = pixels[nearest[(y + 1) * pw + x + 1]]
        }
    }
}

/** Chamfer relax: a source neighbour at distance [weight] may be nearer. */
private fun relaxNearest(dist: IntArray, nearest: IntArray, idx: Int, from: Int, weight: Int) {
    val base = dist[from]
    if (base == FarDistance) return
    val next = base + weight
    if (next < dist[idx]) {
        dist[idx] = next
        nearest[idx] = nearest[from]
    }
}

/** Chamfer neighbours (dx, dy, weight) already visited by the forward pass. */
private val ForwardNeighbours = arrayOf(
    intArrayOf(-1, 0, 2),
    intArrayOf(0, -1, 2),
    intArrayOf(-1, -1, 3),
    intArrayOf(1, -1, 3)
)

/** The mirrored set for the backward pass. */
private val BackwardNeighbours = arrayOf(
    intArrayOf(1, 0, 2),
    intArrayOf(0, 1, 2),
    intArrayOf(1, 1, 3),
    intArrayOf(-1, 1, 3)
)

/** One chamfer pass (orthogonal weight 2, diagonal 3) in [forward] or
 *  backward direction. */
private fun sweep(dist: IntArray, nearest: IntArray, width: Int, height: Int, forward: Boolean) {
    val neighbours = if (forward) ForwardNeighbours else BackwardNeighbours
    // Interior only: the padding ring needs no relaxation, and staying inside
    // it makes every neighbour index valid without bounds checks.
    val ys = if (forward) 1 until height - 1 else height - 2 downTo 1
    val xs = if (forward) 1 until width - 1 else width - 2 downTo 1
    for (y in ys) {
        for (x in xs) {
            val idx = y * width + x
            for (n in neighbours) {
                relaxNearest(dist, nearest, idx, (y + n[1]) * width + x + n[0], n[2])
            }
        }
    }
}

/**
 * Fine luminance grain over the blurred strip, like the noise in a real
 * acrylic frost. The pattern is a fixed hash of the pixel position, so it
 * sits still instead of crawling at the capture rate. Amplitude is a few
 * levels either way — texture, not sparkle.
 */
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

/**
 * Box widths whose three-pass cascade approximates a Gaussian of [sigma].
 * Standard mapping (three boxes ≈ Gaussian); clamped so a hairline sigma
 * still yields valid, non-negative radii.
 */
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

/** Crops the blurred strip to [crop] (clamped defensively, so a screen-edge
 *  capture can never read out of bounds) and wraps it for Compose. */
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

/**
 * Final-pass Gaussian sigma: zero at the slider floor (the capture is off)
 * and 0.6dp per step, reaching 24dp at the maximum. The dominant term is the
 * intensity-scaled hole fill below; this pass softens what the fill leaves.
 * The slider is a blur-strength control, not a brightness control.
 */
private const val FrostRadiusBaseDp = 0f
private const val FrostRadiusPerStepDp = 0.6f

/** Hole fill at maximum intensity: blur sigma as a fraction of the hole's
 *  smaller side, feathered over a matching fraction of the rim so no seam
 *  survives the final blur. Scaled by the intensity fraction per frame, with
 *  [MinHoleSmoothPx] keeping the ring-sourced fill's Voronoi seams smoothed
 *  at the lowest settings (the fill never contains self-drawn pixels, so no
 *  floor is needed to hide them). */
private const val FillSigmaFraction = 0.35f
private const val MinFillSigmaPx = 12f
private const val MinHoleSmoothPx = 3f
private const val FeatherFraction = 0.22f
private const val MinFeatherPx = 6f

/** Grain strength: per-pixel luminance noise is divided by this (±7 levels),
 *  fading toward [GrainFloor] as the blur weakens so a light frost stays
 *  clean instead of reading as noise. */
private const val FrostGrainDivisor = 18
private const val GrainFloor = 0.25f

/** Chamfer distance weights are 2 (orthogonal) and 3 (diagonal); unvisited
 *  hole pixels start far enough away to never overflow when relaxed. */
private const val FarDistance = Int.MAX_VALUE / 4

/** Capture inflation beyond the island: three sigmas plus a margin, so the
 *  Gaussian's whole sample window at the island rim is real captured backdrop
 *  rather than the inpainted hole. Scaled by the current intensity, because a
 *  fixed band sized for the maximum wastes work at every lower setting. */
private const val FrostSigmaReach = 3f
private const val FrostInflateMarginDp = 6f

/** How far past the island edge the self-drawn hole extends when inpainting
 *  — the progress outline ring straddles that edge (2dp pad + stroke) and
 *  would otherwise ghost into the blur. */
private const val FrostHolePadDp = 5f

/** Island size, corner mask and intensity for the macOS helper window. */
internal data class BlurFrame(
    val w: Double,
    val h: Double,
    val cornerRadius: Double,
    val roundTop: Boolean,
    val intensity: Double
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

    fun apply(
        enabled: Boolean,
        island: DpSize,
        expanded: Boolean,
        style: NotchStyle,
        intensity: Int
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
                cornerRadius = if (expanded) 18.0 else if (style.capsule) 14.0 else 13.0,
                roundTop = style.capsule,
                intensity = intensity.coerceIn(BlurRadiusMin, BlurRadiusMax).toDouble()
            )
        )
    }
}

/** Blur intensity slider bounds, shared by the settings tab and both bridges. */
internal const val BlurRadiusMin = 0
internal const val BlurRadiusMax = 40
