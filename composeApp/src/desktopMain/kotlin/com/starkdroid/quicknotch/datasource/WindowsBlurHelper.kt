package com.starkdroid.quicknotch.datasource

import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinUser
import java.awt.Rectangle
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The experimental native backdrop helper (opt-in via
 * `-Dquicknotch.nativeBlur=1`).
 *
 * The Compose window is layered and per-pixel transparent, so the acrylic
 * accent cannot be applied to it without covering the transparent margin. This
 * helper is a plain, non-layered popup inserted directly under the overlay, and
 * it carries the accent instead. Measured on Windows 11 26H2, the accent fills
 * the helper's whole rectangle and ignores the rounded window region, so the
 * blur spills past the island silhouette as a square. The captured strip is the
 * default until a DirectComposition visual can clip a native backdrop.
 */
internal class WindowsBlurHelper(
    private val overlay: WinDef.HWND,
    /** Called the first time the native surface becomes visible. */
    private val onActivated: () -> Unit = {}
) {
    private val _active = MutableStateFlow(false)
    val active: StateFlow<Boolean> = _active.asStateFlow()

    private val hwnd = AtomicReference<WinDef.HWND?>(null)

    @Volatile
    private var surface: WindowsAcrylicBlur? = null

    @Volatile
    private var wanted = false

    @Volatile
    private var shown = false

    @Volatile
    private var closed = false

    /** Set when the acrylic accent is refused; the capture path takes over until re-enabled. */
    @Volatile
    private var failed = false

    @Volatile
    private var pending: Rectangle? = null

    @Volatile
    private var radiusPx = 0f

    @Volatile
    private var roundTop = true

    private val windowProc = WinUser.WindowProc { hWnd, msg, wParam, lParam ->
        when (msg) {
            WmEraseBkgnd -> WinDef.LRESULT(1L)
            WmClose -> {
                surface?.disable()
                User32.INSTANCE.DestroyWindow(hWnd)
                WinDef.LRESULT(0L)
            }
            WmDestroy -> {
                User32.INSTANCE.PostQuitMessage(0)
                WinDef.LRESULT(0L)
            }
            else -> User32.INSTANCE.DefWindowProc(hWnd, msg, wParam, lParam)
        }
    }

    private val thread = Thread({ runLoop() }, "quicknotch-blur-helper").apply {
        isDaemon = true
        start()
    }

    fun setEnabled(enabled: Boolean) {
        failed = false
        wanted = enabled
        if (enabled) apply() else hide()
    }

    fun update(rect: Rectangle?, radius: Float, roundTop: Boolean) {
        pending = screenRect(rect)
        radiusPx = radius
        this.roundTop = roundTop
        if (wanted) apply()
    }

    fun disable() {
        failed = false
        wanted = false
        hide()
    }

    fun close() {
        closed = true
        wanted = false
        surface?.disable()
        val h = hwnd.get() ?: return
        User32.INSTANCE.PostMessage(h, WmClose, WinDef.WPARAM(0), WinDef.LPARAM(0))
        runCatching { thread.join(CloseJoinMs) }
    }

    @Synchronized
    private fun apply() {
        val h = hwnd.get()
        val screen = pending
        if (h == null || failed) return
        if (!wanted || screen == null || !User32.INSTANCE.IsWindowVisible(overlay)) {
            hide()
            return
        }
        matchTopmost(h)
        User32.INSTANCE.SetWindowPos(
            h,
            overlay,
            screen.x,
            screen.y,
            screen.width,
            screen.height,
            SwpNoActivate or SwpShowWindow
        )
        shown = true
        val native = surface
        if (native != null) {
            val wasActive = _active.value
            val ok = native.enable(
                Rectangle(0, 0, screen.width, screen.height),
                radiusPx,
                roundTop
            )
            _active.value = ok
            if (ok && !wasActive) {
                onActivated()
                AppLog.line("backdrop: blur helper active")
            } else if (!ok) {
                failed = true
                hide()
                AppLog.line("backdrop: blur helper unavailable; using capture fallback")
            }
        }
    }

    @Synchronized
    private fun hide() {
        val h = hwnd.get() ?: return
        if (shown) {
            User32.INSTANCE.ShowWindow(h, SwHide)
            shown = false
        }
        surface?.disable()
        _active.value = false
    }

    /** The helper only floats when the overlay does, and sits directly below it. */
    private fun matchTopmost(h: WinDef.HWND) {
        val overlayStyle = User32.INSTANCE.GetWindowLong(overlay, GwlExStyle)
        val helperStyle = User32.INSTANCE.GetWindowLong(h, GwlExStyle)
        val next = if (overlayStyle and WsExTopmost != 0) {
            helperStyle or WsExTopmost
        } else {
            helperStyle and WsExTopmost.inv()
        }
        if (next != helperStyle) User32.INSTANCE.SetWindowLong(h, GwlExStyle, next)
    }

    private fun screenRect(rect: Rectangle?): Rectangle? {
        if (rect == null || rect.width <= 0 || rect.height <= 0) return null
        val origin = WinDef.RECT()
        return if (User32.INSTANCE.GetWindowRect(overlay, origin)) {
            Rectangle(origin.left + rect.x, origin.top + rect.y, rect.width, rect.height)
        } else {
            null
        }
    }

    private fun runLoop() {
        val h = createWindow() ?: return
        hwnd.set(h)
        if (closed) {
            User32.INSTANCE.DestroyWindow(h)
            return
        }
        surface = WindowsAcrylicBlur(h, 0)
        apply()
        val msg = WinUser.MSG()
        while (User32.INSTANCE.GetMessage(msg, null, 0, 0) > 0) {
            User32.INSTANCE.TranslateMessage(msg)
            User32.INSTANCE.DispatchMessage(msg)
        }
        hwnd.compareAndSet(h, null)
    }

    private fun createWindow(): WinDef.HWND? = try {
        val instance = Kernel32.INSTANCE.GetModuleHandle(null)
        val wc = WinUser.WNDCLASSEX().apply {
            cbSize = size()
            style = CsHRedraw or CsVRedraw
            lpfnWndProc = windowProc
            hInstance = instance
            hbrBackground = null
            lpszClassName = ClassName
        }
        User32.INSTANCE.RegisterClassEx(wc)
        User32.INSTANCE.CreateWindowEx(
            WsExToolWindow or WsExTopmost or WsExNoActivate,
            ClassName,
            "",
            WsPopup,
            0,
            0,
            1,
            1,
            null,
            null,
            instance,
            null
        )
    } catch (_: Throwable) {
        null
    }

    private companion object {
        const val ClassName = "QuickNotchBlurHelper"
        const val GwlExStyle = -20
        const val CsHRedraw = 0x0002
        const val CsVRedraw = 0x0001
        const val WsPopup = 0x80000000.toInt()
        const val WsExToolWindow = 0x00000080
        const val WsExTopmost = 0x00000008
        const val WsExNoActivate = 0x08000000
        const val SwHide = 0
        const val SwpNoActivate = 0x0010
        const val SwpShowWindow = 0x0040
        const val WmClose = 0x0010
        const val WmDestroy = 0x0002
        const val WmEraseBkgnd = 0x0014
        const val CloseJoinMs = 500L
    }
}
