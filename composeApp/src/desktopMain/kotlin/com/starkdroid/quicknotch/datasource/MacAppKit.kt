package com.starkdroid.quicknotch.datasource

import com.sun.jna.Function
import com.sun.jna.Memory
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import com.starkdroid.quicknotch.media.NativeResources
import java.awt.Point
import java.awt.Window
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal object MacAppKit {

    const val ACTIVATION_REGULAR = 0
    const val ACTIVATION_ACCESSORY = 1

    const val LEVEL_BELOW_NORMAL = -1
    const val LEVEL_STATUS_BAR = 25

    const val COLLECTION_DESKTOP: Long =
        (1L shl 0) or (1L shl 4) or (1L shl 12)

    const val COLLECTION_NOTCH: Long =
        COLLECTION_DESKTOP or (1L shl 8)

    private val bridge: NativeLibrary? by lazy {
        runCatching {
            NativeResources.extract("macos/passthrough-bridge.dylib", ".dylib")
                ?.let { NativeLibrary.getInstance(it.absolutePath) }
        }.getOrNull()
    }

    private val functions = ConcurrentHashMap<String, Function?>()

    private fun fn(name: String): Function? = functions.computeIfAbsent(name) {
        bridge?.let { lib -> runCatching { lib.getFunction(it) }.getOrNull() }
    }

    private fun call(name: String, vararg args: Any?) {
        try {
            fn(name)?.invoke(java.lang.Void::class.java, arrayOf(*args))
        } catch (_: Throwable) {
        }
    }

    fun windowResponds(ptr: Long): Boolean =
        (fn("quicknotch_window_responds")?.invokeInt(arrayOf(ptr)) ?: 1) == 1

    fun setIgnoresMouseEvents(ptr: Long, ignore: Boolean) {
        call("quicknotch_set_ignores_mouse_events", ptr, if (ignore) 1 else 0)
    }

    fun setWindowLevel(ptr: Long, level: Int) {
        call("quicknotch_set_window_level", ptr, level)
    }

    fun setCollectionBehavior(ptr: Long, behavior: Long) {
        call("quicknotch_set_collection_behavior", ptr, behavior)
    }

    fun setFrameTopGap(ptr: Long, topGap: Double) {
        call("quicknotch_set_frame_top_gap", ptr, topGap)
    }

    private val originXBuf: Memory by lazy { Memory(8) }
    private val originYBuf: Memory by lazy { Memory(8) }

    @Synchronized
    fun windowCgOrigin(ptr: Long): Point? {
        val getter = fn("quicknotch_get_window_cg_origin") ?: return null
        return try {
            if (getter.invokeInt(arrayOf(ptr, originXBuf, originYBuf)) == 1) {
                Point(originXBuf.getDouble(0).toInt(), originYBuf.getDouble(0).toInt())
            } else null
        } catch (_: Throwable) {
            null
        }
    }

    fun screenOriginDelta(window: java.awt.Window): Point? {
        val ptr = resolveMacWindowPtr(window) ?: return null
        val real = windowCgOrigin(ptr) ?: return null
        val awt = try {
            window.locationOnScreen
        } catch (_: Throwable) {
            return null
        }
        return Point(real.x - awt.x, real.y - awt.y)
    }

    fun setActivationPolicy(policy: Int) {
        call("quicknotch_set_activation_policy", policy)
    }

    val liquidGlassAvailable: Boolean by lazy {
        HostPlatform.isMac &&
            (fn("quicknotch_liquid_glass_available")?.invokeInt(emptyArray<Any>()) ?: 0) == 1
    }

    fun setContentBlur(ptr: Long, enabled: Boolean, frame: BlurFrame) {
        call(
            "quicknotch_set_content_blur",
            ptr,
            if (enabled) 1 else 0,
            frame.w,
            frame.h,
            frame.cornerRadius,
            if (frame.roundTop) 1 else 0,
            frame.intensity,
            frame.top,
            if (frame.liquidGlass) 1 else 0
        )
    }

    @Suppress("LongParameterList")
    fun captureBackdrop(
        ptr: Long,
        x: Double,
        y: Double,
        w: Double,
        h: Double,
        scale: Double,
        padPx: Int,
        outW: Int,
        outH: Int,
        out: Pointer
    ): Boolean {
        val capture = fn("quicknotch_capture_backdrop") ?: return false
        return try {
            capture.invokeInt(
                arrayOf<Any>(ptr, x, y, w, h, scale, padPx, outW, outH, out)
            ) == 1
        } catch (_: Throwable) {
            false
        }
    }

    fun postNotification(title: String, body: String, sound: Boolean): Boolean {
        val poster = fn("quicknotch_post_notification") ?: return false
        return try {
            poster.invokeInt(arrayOf<Any>(title, body, if (sound) 1 else 0)) == 1
        } catch (_: Throwable) {
            false
        }
    }

    fun activateApp() {
        call("quicknotch_activate_app")
    }
}

internal class MacOverlayWindowPolicy private constructor(
    private val window: Window
) : AutoCloseable {

    @Volatile private var wantedAlwaysOnTop = false
    @Volatile private var wantedEdgeGapDp = 0
    private val nsWindowPtr: Long = resolveMacWindowPtr(window) ?: 0L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        if (nsWindowPtr != 0L && MacAppKit.windowResponds(nsWindowPtr)) {
            scope.launch {
                while (isActive) {
                    try {
                        apply()
                    } catch (_: Throwable) {
                    }
                    delay(OverlayPolicyTickMs)
                }
            }
        } else {
            System.err.println("QuickNotch: macOS overlay window policy off (NSWindow resolve failed)")
        }
    }

    fun update(alwaysOnTop: Boolean, edgeGapDp: Int) {
        wantedAlwaysOnTop = alwaysOnTop
        wantedEdgeGapDp = edgeGapDp
        scope.launch { apply() }
    }

    private fun apply() {
        val ptr = nsWindowPtr
        if (ptr == 0L) return
        val onTop = wantedAlwaysOnTop
        MacAppKit.setCollectionBehavior(
            ptr,
            if (onTop) MacAppKit.COLLECTION_NOTCH else MacAppKit.COLLECTION_DESKTOP
        )
        MacAppKit.setWindowLevel(
            ptr,
            if (onTop) MacAppKit.LEVEL_STATUS_BAR else MacAppKit.LEVEL_BELOW_NORMAL
        )
        MacAppKit.setFrameTopGap(ptr, wantedEdgeGapDp.toDouble())
    }

    override fun close() {
        scope.cancel()
    }

    companion object {
        private const val OverlayPolicyTickMs = 700L

        fun install(window: Window): MacOverlayWindowPolicy? {
            return try {
                if (!HostPlatform.isMac) null else MacOverlayWindowPolicy(window)
            } catch (t: Throwable) {
                System.err.println("QuickNotch: macOS overlay window policy unavailable: ${t.message}")
                null
            }
        }
    }
}

internal object MacDockPresence {

    @Volatile private var settingsVisible = false
    @Volatile private var running = false

    @Volatile private var pendingActivate = false
    private var scope: CoroutineScope? = null

    fun start() {
        if (!HostPlatform.isMac) return
        stop()
        running = true
        val active = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = active
        active.launch {
            while (isActive && running) {
                try {
                    applyPolicy()
                } catch (_: Throwable) {
                }
                delay(DockTickMs)
            }
        }
        applyPolicy()
    }

    private fun applyPolicy() {
        if (!running) return
        MacAppKit.setActivationPolicy(if (settingsVisible) MacAppKit.ACTIVATION_REGULAR else MacAppKit.ACTIVATION_ACCESSORY)
        if (settingsVisible && pendingActivate) {
            pendingActivate = false
            MacAppKit.activateApp()
        }
    }

    fun setSettingsVisible(visible: Boolean) {
        settingsVisible = visible
        if (visible) pendingActivate = true
        scope?.launch { applyPolicy() }
    }

    fun stop() {
        running = false
        scope?.cancel()
        scope = null
    }

    private const val DockTickMs = 700L
}
