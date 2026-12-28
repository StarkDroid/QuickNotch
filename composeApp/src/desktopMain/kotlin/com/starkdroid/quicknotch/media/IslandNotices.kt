package com.starkdroid.quicknotch.media

import com.starkdroid.quicknotch.datasource.AiAgentKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class IslandNotice(
    val id: Long,
    val appLabel: String,
    val title: String = "",
    val subtitle: String = "",
    val body: String = "",
    val agentKind: AiAgentKind? = null,
    val bundleId: String? = null,
    val appPath: String? = null,
    val receivedAtMillis: Long = 0L
) {
    val isAgentFinished: Boolean get() = agentKind != null

    val compactDetail: String
        get() = listOf(subtitle, body).filter { it.isNotEmpty() }.joinToString(" · ")
}

internal object IslandNotices {

    private val _current = MutableStateFlow<IslandNotice?>(null)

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
