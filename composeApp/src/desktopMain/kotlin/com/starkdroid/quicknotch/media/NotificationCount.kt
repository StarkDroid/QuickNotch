package com.starkdroid.quicknotch.media

import com.starkdroid.quicknotch.datasource.HostPlatform
import java.io.File
import java.nio.file.ClosedWatchServiceException
import java.nio.file.FileSystems
import java.nio.file.StandardWatchEventKinds.ENTRY_CREATE
import java.nio.file.StandardWatchEventKinds.ENTRY_DELETE
import java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY
import java.nio.file.WatchKey
import java.nio.file.WatchService
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible

/**
 * Counts unread notifications from usernoted's store. Full Disk Access is
 * required; without it, or on Windows, the count is null and the bell hides.
 *
 * Event-driven, not polled: a [WatchService] on the store directory blocks
 * until usernoted actually writes (db/db-wal/db-shm), then one query runs.
 * The only periodic wakeup is a 30 s backstop re-read in case an event is
 * ever missed; while the directory is unreachable (no permission yet) the
 * loop sleeps on that same slow cadence retrying registration.
 */
internal object NotificationCount {

    private const val ProcTimeoutMs = 3_000L
    private const val BackstopMs = 30_000L
    private const val DrainWindowMs = 30L

    private val WatchedNames = setOf("db", "db-wal", "db-shm")

    private val _count = MutableStateFlow<Int?>(null)
    /** Latest notification count from the OS store; null while unreadable. */
    val count: StateFlow<Int?> = _count.asStateFlow()

    @Volatile
    private var scope: CoroutineScope? = null

    @Volatile
    private var job: Job? = null

    @Volatile
    private var watcher: WatchService? = null

    fun start() {
        stop()
        if (!HostPlatform.isMac) {
            // Windows has no OS unread store and no test flow posts local
            // counts anymore — stay null so the bell never shows a dead zero.
            return
        }
        val active = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = active
        job = active.launch {
            watcher = tryRegister()
            query()?.let { _count.value = it }
            while (isActive) {
                val service = watcher
                if (service == null) {
                    delay(BackstopMs)
                    watcher = tryRegister()
                    query()?.let { _count.value = it }
                } else {
                    awaitChange(service)
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        scope?.cancel()
        scope = null
        runCatching { watcher?.close() }
        watcher = null
    }

    /**
     * Re-reads the store at once so a Full Disk Access grant is picked up
     * without waiting for the backstop (and re-arms the watch if needed).
     */
    fun poke() {
        if (!HostPlatform.isMac) return
        // No new scope here: NotificationCount.start/stop own the only one, and
        // recreating it after stop() would leak an uncancelled coroutine.
        val active = scope ?: return
        if (active.isActive) {
            active.launch {
                if (watcher == null) watcher = tryRegister()
                query()?.let { _count.value = it }
            }
        }
    }

    /**
     * Deep-links the Full Disk Access pane; no-op off macOS.
     */
    fun openPermissionSettings() {
        if (HostPlatform.isMac) {
            runCatching {
                ProcessBuilder(
                    "open", "x-apple.systempreferences:com.apple.preference.security?Privacy_AllFiles"
                ).start().waitFor(ProcTimeoutMs, TimeUnit.MILLISECONDS)
            }
        }
    }

    private fun storeDir(): File = File(
        System.getProperty("user.home") +
            "/Library/Group Containers/group.com.apple.usernoted/db2"
    )

    private fun tryRegister(): WatchService? = runCatching {
        val service = FileSystems.getDefault().newWatchService()
        storeDir().toPath().register(service, ENTRY_CREATE, ENTRY_MODIFY, ENTRY_DELETE)
        service
    }.getOrNull()

    /**
     * Blocks until the store changes or the backstop lapses, then re-queries
     * once. Bursts of writes (a single arrival flushes the WAL several times)
     * are drained for a few ms and coalesced into that one query.
     */
    private suspend fun awaitChange(service: WatchService) {
        try {
            val key = runInterruptible { service.poll(BackstopMs, TimeUnit.MILLISECONDS) }
            if (key == null) {
                // Backstop: re-read in case an event was missed.
                query()?.let { _count.value = it }
                return
            }
            var changed = collectChanged(key)
            var next = runInterruptible { service.poll(DrainWindowMs, TimeUnit.MILLISECONDS) }
            while (next != null) {
                changed = collectChanged(next) || changed
                next = runInterruptible { service.poll(DrainWindowMs, TimeUnit.MILLISECONDS) }
            }
            if (changed) query()?.let { _count.value = it }
        } catch (_: ClosedWatchServiceException) {
            // stop() closed the service under us; the loop re-registers (or exits).
            watcher = null
        }
    }

    /** Drains one watch key; false if the key went invalid and the watch was re-armed. */
    private fun collectChanged(key: WatchKey): Boolean {
        val changed = key.pollEvents().any { it.context()?.toString() in WatchedNames }
        if (!key.reset() && watcher != null) {
            val service = watcher
            runCatching { service?.close() }
            watcher = tryRegister()
        }
        return changed
    }

    private fun query(): Int? = runCatching {
        val db = File(storeDir(), "db").absolutePath
        // Count records still listed in `delivered` (the per-app UUID lists
        // behind Notification Center) that were actually presented to the
        // user. A bare count(*) over `record` also totals leftover rows the
        // OS keeps past a Clear — silent deliveries (presented = 0: missed
        // calls, messages that arrived while their app was frontmost) are
        // never shown in Notification Center and survive Clearing, which is
        // what showed up as a phantom badge that never reached zero. New
        // arrivals append to both lists at once, so this mirrors the visible
        // unread set. (A per-app `app.badge` sum was evaluated and rejected
        // earlier: badges don't move on dismissal.)
        val process = ProcessBuilder(
            "/usr/bin/sqlite3", "-noheader", "-batch", "-readonly", db,
            ".timeout 300",
            "select count(*) from record r where r.presented = 1 and exists " +
                "(select 1 from delivered d where d.app_id = r.app_id and instr(d.list, r.uuid) > 0);"
        ).redirectErrorStream(true).start()
        if (!process.waitFor(ProcTimeoutMs, TimeUnit.MILLISECONDS)) {
            process.destroyForcibly()
            process.waitFor(2, TimeUnit.SECONDS)
            return@runCatching null
        }
        process.inputStream.bufferedReader().readText().trim().toIntOrNull()
    }.getOrNull()
}
