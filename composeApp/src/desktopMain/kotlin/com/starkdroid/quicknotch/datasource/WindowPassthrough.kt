package com.starkdroid.quicknotch.datasource

import com.sun.jna.Pointer
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Rectangle
import java.awt.Window
import java.awt.event.MouseEvent
import javax.swing.SwingUtilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Clips input to the drawn island: both platforms cursor-gate the whole window
 * (`WS_EX_TRANSPARENT` on Windows, `setIgnoresMouseEvents` on macOS). The
 * overlay is one fixed rectangle, so without this the transparent margin
 * swallows clicks meant for the app underneath.
 */
internal class WindowPassthrough private constructor(
    private val impl: WindowPassthroughPlatform
) : AutoCloseable {

    @Volatile
    private var islandRect: Rectangle? = null

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        // A click-through window sees no mouse messages, so both platforms watch
        // the pointer and gate the window as it enters and leaves the island.
        if (impl.pollsCursor) {
            scope.launch {
                while (isActive) {
                    try {
                        apply(islandRect)
                    } catch (_: Throwable) {
                        // Fail soft: a single bad tick must never take the overlay down.
                    }
                    delay(30)
                }
            }
        }
    }

    fun update(rect: Rectangle?) {
        if (rect == islandRect) return
        islandRect = rect
        FrameDiagnostics.onRectChanged()
        if (!impl.pollsCursor) {
            try {
                apply(rect)
            } catch (_: Throwable) {
                // Fail soft: a bad layout pass must not take the overlay down.
            }
        }
    }

    private fun apply(rect: Rectangle?) {
        impl.apply(rect)
    }

    override fun close() {
        scope.cancel()
        try {
            impl.close()
        } catch (_: Throwable) {
        }
    }

    companion object {
        /** Attaches the platform implementation, or null when none is available; never throws. */
        fun install(window: Window): WindowPassthrough? {
            return try {
                when {
                    HostPlatform.isWindows -> WindowPassthrough(Win32ClickThrough(window))
                    HostPlatform.isMac -> WindowPassthrough(MacClickThrough(window))
                    else -> null
                }
            } catch (t: Throwable) {
                System.err.println("QuickNotch: overlay passthrough unavailable: ${t.message}")
                null
            }
        }
    }
}

/** Per-OS strategy for clipping the window to [rect] (window pixels); null means the whole window. */
internal interface WindowPassthroughPlatform {
    /** True when the platform must re-check the real pointer instead of clipping the window. */
    val pollsCursor: Boolean get() = false

    fun apply(rect: Rectangle?)
    fun close()
}

/**
 * The AWT peer is behind module encapsulation; read it by reflection so the real type never
 * leaks into compilation.
 */
internal fun windowPeer(window: Window): Any? {
    return try {
        // Component.getPeer() is package-private; read the private `peer` field (needs --add-opens).
        val field = java.awt.Component::class.java.getDeclaredField("peer")
        field.isAccessible = true
        field.get(window)
    } catch (_: Throwable) {
        null
    }
}

/** Walks a peer class hierarchy for the given native-handle accessor. */
internal fun resolvePeerLong(peer: Any?, methodName: String): Long? {
    var ptr: Long? = null
    try {
        var cls: Class<*>? = peer?.javaClass
        while (cls != null) {
            try {
                val method = cls.getDeclaredMethod(methodName)
                method.isAccessible = true
                val value = method.invoke(peer)
                ptr = (value as? Long) ?: (value as? Number)?.toLong()
                break
            } catch (_: NoSuchMethodException) {
                cls = cls.superclass
            }
        }
    } catch (_: Throwable) {
    }
    return ptr
}

/**
 * macOS `CPlatformWindow` keeps its NSWindow in the protected `CFRetainedResource.ptr` field,
 * with no getter on JDK 17; resolve it via `getPlatformWindow` and reflection.
 */
internal fun resolveMacWindowPtr(window: Window): Long? {
    val peer = windowPeer(window) ?: return null
    val platform = try {
        peer.javaClass.getMethod("getPlatformWindow").invoke(peer)
    } catch (_: Throwable) {
        null
    } ?: return null
    try {
        var cls: Class<*>? = platform.javaClass
        while (cls != null) {
            try {
                val field = cls.getDeclaredField("ptr")
                field.isAccessible = true
                if (field.type == java.lang.Long.TYPE) {
                    return field.getLong(platform)
                }
            } catch (_: NoSuchFieldException) {
            }
            cls = cls.superclass
        }
    } catch (_: Throwable) {
    }
    return null
}

private class Win32ClickThrough(private val window: Window) : WindowPassthroughPlatform {

    override val pollsCursor = true

    private val hwnd = resolvePeerLong(windowPeer(window), "getHWnd").also {
        if (it == null || it == 0L) {
            System.err.println("QuickNotch: Windows overlay passthrough off (HWND resolve failed)")
        }
    }

    private var clickThrough = false

    private var reported = false

    init {
        val h = hwnd
        if (h != null && h != 0L) {
            try {
                // WS_EX_TOOLWINDOW hides it from the taskbar and Alt+Tab;
                // WS_EX_NOACTIVATE keeps a click on the island from yanking
                // focus off whatever the user was typing into.
                val handle = WinDef.HWND(Pointer(h))
                val style = User32.INSTANCE.GetWindowLong(handle, GwlExStyle)
                User32.INSTANCE.SetWindowLong(
                    handle,
                    GwlExStyle,
                    style or WsExToolWindow or WsExNoActivate
                )
            } catch (_: Throwable) {
                System.err.println("QuickNotch: Windows overlay taskbar removal failed")
            }
        }
    }

    override fun apply(rect: Rectangle?) {
        ensureNoActivate()
        val interactive = rect == null || cursorOver(rect)
        setClickThrough(!interactive)
    }

    private fun ensureNoActivate() {
        val h = hwnd ?: return
        val handle = WinDef.HWND(Pointer(h))
        val style = User32.INSTANCE.GetWindowLong(handle, GwlExStyle)
        if (style and WsExNoActivate == 0) {
            User32.INSTANCE.SetWindowLong(handle, GwlExStyle, style or WsExNoActivate)
        }
    }

    private fun cursorOver(rect: Rectangle): Boolean {
        val h = hwnd
        val point = WinDef.POINT()
        val origin = WinDef.RECT()
        // Fail open: a probe that cannot be resolved keeps the island interactive.
        val readable = h != null && h != 0L &&
            User32.INSTANCE.GetCursorPos(point) &&
            User32.INSTANCE.GetWindowRect(WinDef.HWND(Pointer(h)), origin)
        if (!readable) return true
        val x = point.x - origin.left
        val y = point.y - origin.top
        return x >= rect.x && x < rect.x + rect.width &&
            y >= rect.y && y < rect.y + rect.height
    }

    private fun setClickThrough(through: Boolean) {
        val h = hwnd
        if (through == clickThrough || h == null || h == 0L) return
        val handle = WinDef.HWND(Pointer(h))
        val style = User32.INSTANCE.GetWindowLong(handle, GwlExStyle)
        // AWT can reset the extended style when the window is shown, so the
        // no-activate bit is re-asserted on every crossing, not just at install.
        val base = style or WsExToolWindow or WsExNoActivate
        val next = if (through) {
            base or WsExTransparent or WsExLayered
        } else {
            (base and WsExTransparent.inv()) or WsExLayered
        }
        User32.INSTANCE.SetWindowLong(handle, GwlExStyle, next)
        val applied = (User32.INSTANCE.GetWindowLong(handle, GwlExStyle) and WsExTransparent) != 0
        if (applied != through) {
            if (!reported) {
                reported = true
                System.err.println(
                    "QuickNotch: Windows overlay passthrough off (WS_EX_TRANSPARENT refused)"
                )
            }
        } else {
            clickThrough = through
            if (!through) {
                // The window was receiving no moves while click-through; give
                // Compose the "enter" the pointer is already past.
                synthesizeEnter()
            }
        }
    }

    private fun synthesizeEnter() {
        try {
            val cursor = MouseInfo.getPointerInfo()?.location ?: return
            val origin = window.locationOnScreen
            val event = MouseEvent(
                window,
                MouseEvent.MOUSE_MOVED,
                System.currentTimeMillis(),
                0,
                cursor.x - origin.x - window.insets.left,
                cursor.y - origin.y - window.insets.top,
                0,
                false
            )
            // AWT events belong on the event thread; the poll does not.
            SwingUtilities.invokeLater { window.dispatchEvent(event) }
        } catch (_: Throwable) {
        }
    }

    override fun close() {
        setClickThrough(false)
    }

    private companion object {
        const val GwlExStyle = -20
        const val WsExTransparent = 0x00000020
        const val WsExLayered = 0x00080000
        const val WsExToolWindow = 0x00000080
        const val WsExNoActivate = 0x08000000
    }
}

private class MacClickThrough(private val window: Window) : WindowPassthroughPlatform {

    override val pollsCursor = true

    // Owns the delayed synthetic-enter hops (see setIgnoring).
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val nsWindowPtr: Long? = run {
        val ptr = resolveMacWindowPtr(window)
        if (ptr == null || ptr == 0L) {
            System.err.println("QuickNotch: macOS overlay passthrough off (NSWindow resolve failed)")
            null
        } else {
            System.err.println("QuickNotch: macOS overlay passthrough armed (NSWindow 0x${ptr.toString(16)})")
            ptr
        }
    }
    private val unavailable by lazy { nsWindowPtr == null || !MacAppKit.windowResponds(nsWindowPtr!!) }
    private var reported = false

    private fun reportOnce() {
        if (!reported) {
            reported = true
            System.err.println("QuickNotch: macOS overlay passthrough off (native bridge unavailable)")
        }
    }

    private var ignoring = false

    override fun apply(rect: Rectangle?) {
        val ptr = nsWindowPtr ?: return
        if (unavailable) {
            reportOnce()
            return
        }
        val interactive = rect == null || cursorOver(rect)
        setIgnoring(ptr, !interactive)
    }

    override fun close() {
        scope.cancel()
        val ptr = nsWindowPtr ?: return
        if (unavailable) return
        try {
            setIgnoring(ptr, false)
        } catch (_: Throwable) {
        }
    }

    private fun realOrigin(): Point {
        val ptr = nsWindowPtr
        val cg = if (ptr != null) MacAppKit.windowCgOrigin(ptr) else null
        return cg ?: window.locationOnScreen
    }

    private fun cursorOver(rect: Rectangle): Boolean {
        val cursor = try {
            MouseInfo.getPointerInfo()?.location
        } catch (_: Throwable) {
            return false
        } ?: return false
        val origin = try {
            realOrigin()
        } catch (_: Throwable) {
            return false
        }
        // Convert the island rect from physical pixels to AWT points; the
        // origin comes from the bridge, not locationOnScreen.
        val scale = try {
            window.graphicsConfiguration.defaultTransform.scaleX.toFloat()
        } catch (_: Throwable) {
            1f
        }.coerceAtLeast(0.25f)
        val x = cursor.x - origin.x - window.insets.left
        val y = cursor.y - origin.y - window.insets.top
        val pad = 4
        val left = (rect.x / scale).toInt() - pad
        val top = (rect.y / scale).toInt() - pad
        val right = ((rect.x + rect.width) / scale).toInt() + pad
        val bottom = ((rect.y + rect.height) / scale).toInt() + pad
        return x >= left && x <= right && y >= top && y <= bottom
    }

    private fun setIgnoring(ptr: Long, ignore: Boolean) {
        if (ignore == ignoring) return
        if (!MacAppKit.windowResponds(ptr)) {
            // Never trust the peer friendship: a non-NSWindow pointer must not
            // receive the setter (an unrecognised selector aborts the JVM).
            if (!reported) {
                reported = true
                System.err.println("QuickNotch: macOS overlay passthrough off (pointer is not a mouse-event window)")
            }
            return
        }
        MacAppKit.setIgnoresMouseEvents(ptr, ignore)
        ignoring = ignore
        if (!ignore) {
            // The cursor is already over the (now interactive) island, but
            // Compose has only ever seen a mouse-transparent window: synthesise
            // a MOUSE_MOVED so its hover machinery sees the "enter".
            synthesizeEnter()
        }
    }

    private fun synthesizeEnter() {
        try {
            val cursor = MouseInfo.getPointerInfo()?.location ?: return
            val origin = realOrigin()
            val event = MouseEvent(
                window,
                MouseEvent.MOUSE_MOVED,
                System.currentTimeMillis(),
                0,
                cursor.x - origin.x - window.insets.left,
                cursor.y - origin.y - window.insets.top,
                0,
                false
            )
            // AWT events belong on the event thread; everything else in this
            // class deliberately runs off it. The synthetic enter is rare (only
            // on a mouse-transparency re-arm), so the hop costs nothing.
            SwingUtilities.invokeLater { window.dispatchEvent(event) }
        } catch (_: Throwable) {
        }
    }
}
