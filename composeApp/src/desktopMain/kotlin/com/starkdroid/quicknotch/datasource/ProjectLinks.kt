package com.starkdroid.quicknotch.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object ProjectLinks {

    const val REPOSITORY = "https://github.com/StarkDroid/QuickNotch"
    const val RELEASES = "$REPOSITORY/releases/latest"
    const val KOFI = "https://ko-fi.com/trishiraj"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun open(url: String) {
        scope.launch { AppLauncher.browse(url) }
    }
}
