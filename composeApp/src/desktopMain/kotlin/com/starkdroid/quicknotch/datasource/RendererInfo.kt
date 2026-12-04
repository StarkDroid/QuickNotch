package com.starkdroid.quicknotch.datasource

import androidx.compose.ui.awt.ComposeWindow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jetbrains.skiko.GraphicsApi

/**
 * The renderer Skiko actually selected, not the one we asked for.
 *
 * A driver or remote session can silently fall back to software; the frame
 * diagnostics would then be measuring the wrong pipeline. Attach once per
 * Compose window and the Settings footer reflects the live answer.
 */
internal object RendererInfo {
    private val platform = when {
        HostPlatform.isMac -> "macOS"
        HostPlatform.isWindows -> "Windows"
        else -> "Desktop"
    }

    private val _label = MutableStateFlow("$platform · Unknown")
    val label: StateFlow<String> = _label.asStateFlow()

    fun attach(window: java.awt.Window) {
        val composeWindow = window as? ComposeWindow ?: return
        update(composeWindow)
        composeWindow.onRenderApiChanged { update(composeWindow) }
    }

    private fun update(window: ComposeWindow) {
        val api = runCatching { window.renderApi }.getOrNull()
        val label = "$platform · ${name(api)}"
        if (_label.value != label) {
            _label.value = label
            AppLog.line("renderer: ${api?.name ?: "unknown"} ($label)")
        }
    }

    private fun name(api: GraphicsApi?): String = when (api) {
        GraphicsApi.DIRECT3D -> "Direct3D"
        GraphicsApi.METAL -> "Metal"
        GraphicsApi.OPENGL -> "OpenGL"
        GraphicsApi.VULKAN -> "Vulkan"
        GraphicsApi.SOFTWARE_FAST, GraphicsApi.SOFTWARE_COMPAT -> "Software"
        GraphicsApi.WEBGL -> "WebGL"
        GraphicsApi.UNKNOWN, null -> "Unknown"
        else -> api.name
    }
}
