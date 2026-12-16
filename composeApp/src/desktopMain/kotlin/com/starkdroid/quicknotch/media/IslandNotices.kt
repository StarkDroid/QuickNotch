package com.starkdroid.quicknotch.media

import com.starkdroid.quicknotch.datasource.AiAgentKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * One transient island notice: the collapsed pill's banner and, while the
 * pointer holds it open, the expanded preview's content. Sources are the
 * agent-finished event (ours, so it can replace the OS toast) and mirrored
 * macOS notifications read from usernoted's store. Duration and hover-hold
 * are the overlay's concern; this bus only carries the current notice.
 */
internal data class IslandNotice(
    val id: Long,
    /** Sender label for the preview header: agent name or app name. */
    val appLabel: String,
    /** Headline under the header; empty falls back to [appLabel]. */
    val title: String = "",
    val subtitle: String = "",
    /** Message text under the headline, shown truncated to two lines. */
    val body: String = "",
    /** Agent brand mark to draw instead of an app icon when finished work. */
    val agentKind: AiAgentKind? = null,
    /** Source app bundle identifier (generic notifications); null for agents. */
    val bundleId: String? = null,
    /** Installed .app path resolved from [bundleId], for the real app icon. */
    val appPath: String? = null,
    /** Arrival time (epoch ms) for the preview's clock readout; 0 hides it. */
    val receivedAtMillis: Long = 0L
) {
    /** True for the "agent finished a long task" notice. */
    val isAgentFinished: Boolean get() = agentKind != null

    /** The collapsed banner's trailing text: subtitle and body joined. */
    val compactDetail: String
        get() = listOf(subtitle, body).filter { it.isNotEmpty() }.joinToString(" · ")
}

/** Latest-notice bus: publishing replaces whatever banner is showing. */
internal object IslandNotices {

    private val _current = MutableStateFlow<IslandNotice?>(null)

    /** The notice currently claiming the pill, or null when idle. */
    val current: StateFlow<IslandNotice?> = _current.asStateFlow()

    fun publish(notice: IslandNotice) {
        _current.value = notice
    }

    fun dismiss(id: Long) {
        if (_current.value?.id == id) _current.value = null
    }

    fun dismissCurrent() {
        _current.value = null
    }
}
