package com.starkdroid.quicknotch.datasource

import com.starkdroid.quicknotch.model.AppItem
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object InstalledAppsScanner {
    @Volatile
    private var cached: List<AppItem>? = null
    private val scanMutex = Mutex()

    val isScanPending: Boolean get() = cached == null

    suspend fun scanAllInstalledApps(): List<AppItem> {
        cached?.let { return it }
        return scanMutex.withLock {
            cached ?: run {
                val result = if (HostPlatform.isMac) {
                    MacInstalledAppsScanner.scanAllInstalledApps()
                } else {
                    WindowsInstalledAppsScanner.scanAllInstalledApps()
                }
                cached = result
                result
            }
        }
    }
}
