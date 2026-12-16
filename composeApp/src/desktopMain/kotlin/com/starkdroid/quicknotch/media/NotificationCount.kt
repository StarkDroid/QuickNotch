@file:Suppress("TooManyFunctions", "ReturnCount")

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

    // Banner mirror state: the highest record id already shown (or primed
    // past at startup, so a days-old notification never banners on launch).
    // Guarded because poke() can run a query beside the watch loop's.
    private val bannerLock = Any()
    private var bannerPrimed = false
    private var lastBannerRecId = -1L
    private val appPaths = mutableMapOf<String, String?>()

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

    private fun query(): Int? = runCatching { queryOrNull() }.getOrNull()

    private fun queryOrNull(): Int? {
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
            return null
        }
        val count = runCatching {
            process.inputStream.bufferedReader().readText().trim().toIntOrNull()
        }.getOrNull() ?: return null
        mirrorLatestBanner(db)
        return count
    }

    /**
     * Mirrors the newest presented record into an island notice, once per
     * record. The store is already being watched for the count, so an
     * arrival banners at the same moment the bell badge moves. The first
     * successful read only primes the high-water mark.
     */
    private fun mirrorLatestBanner(db: String) {
        val (success, row) = fetchLatestRecord(db)
        if (!success) return
        synchronized(bannerLock) {
            if (!bannerPrimed) {
                bannerPrimed = true
                row?.let { lastBannerRecId = maxOf(lastBannerRecId, it.recId) }
                return
            }
            if (row == null || row.recId <= lastBannerRecId) return
            lastBannerRecId = row.recId
            runCatching { publishBanner(row) }
        }
    }

    private data class LatestRecord(
        val recId: Long,
        val bundleId: String,
        val requestDateSeconds: Double,
        val dataHex: String
    )

    /** (read succeeded, row?) — priming waits for a successful read. */
    private fun fetchLatestRecord(db: String): Pair<Boolean, LatestRecord?> = runCatching {
        Pair(true, fetchLatestRecordRow(db))
    }.getOrElse { Pair(false, null) }

    private fun fetchLatestRecordRow(db: String): LatestRecord? = runCatching {
        val process = ProcessBuilder(
            "/usr/bin/sqlite3", "-noheader", "-batch", "-readonly", db,
            ".timeout 300",
            // Delivered-list membership is the arrival signal for banners:
            // banner-style records keep presented = 0 on current macOS (the
            // count query's presented filter is for the unread tally, whose
            // phantom history differs), while every shown banner joins the
            // Notification Center list at arrival.
            "select r.rec_id || '|' || a.identifier || '|' || " +
                "coalesce(r.delivered_date, r.request_date, 0) || '|' || hex(r.data) " +
                "from record r join app a on a.app_id = r.app_id " +
                "where length(r.data) < 65536 and exists " +
                "(select 1 from delivered d where d.app_id = r.app_id and instr(d.list, r.uuid) > 0) " +
                "order by r.rec_id desc limit 1;"
        ).redirectErrorStream(true).start()
        if (!process.waitFor(ProcTimeoutMs, TimeUnit.MILLISECONDS)) {
            process.destroyForcibly()
            process.waitFor(2, TimeUnit.SECONDS)
            return@runCatching null
        }
        val line = process.inputStream.bufferedReader().readText().trim()
        val parts = line.split("|", limit = 4)
        if (parts.size < 4) return@runCatching null
        LatestRecord(
            recId = parts[0].toLongOrNull() ?: return@runCatching null,
            bundleId = parts[1],
            requestDateSeconds = parts[2].toDoubleOrNull() ?: 0.0,
            dataHex = parts[3]
        )
    }.getOrNull()

    private fun publishBanner(row: LatestRecord) {
        val bytes = decodeHex(row.dataHex) ?: return
        val root = BinaryPlist.parse(bytes) ?: return
        val req = BinaryPlist.dict(root, "req") ?: return
        val title = BinaryPlist.string(req, "titl").orEmpty()
        val body = BinaryPlist.string(req, "body").orEmpty()
        if (title.isEmpty() && body.isEmpty()) return
        val plistApp = BinaryPlist.string(root, "app")
        IslandNotices.publish(
            IslandNotice(
                id = row.recId,
                appLabel = appLabel(row.bundleId, appPath = null, plistApp),
                title = title,
                subtitle = BinaryPlist.string(req, "subt").orEmpty(),
                body = body,
                bundleId = row.bundleId,
                receivedAtMillis = (row.requestDateSeconds * 1000.0).toLong() + AppleEpochMillis
            )
        )
        // The Spotlight lookup can take seconds cold; it must not delay the
        // banner (this thread is also the watch loop). Resolve off-thread and
        // update the showing notice in place once the real icon path lands.
        scope?.launch {
            val path = kotlinx.coroutines.withContext(
                kotlinx.coroutines.Dispatchers.IO
            ) { resolveAppPath(row.bundleId) } ?: return@launch
            val showing = IslandNotices.current.value
            if (showing?.id == row.recId) {
                IslandNotices.publish(
                    showing.copy(
                        appPath = path,
                        appLabel = appLabel(row.bundleId, path, plistApp)
                    )
                )
            }
        }
    }

    /** Display name from the .app path; falls back to the plist label. */
    private fun appLabel(bundleId: String, appPath: String?, plistApp: String?): String {
        appPath?.let { path ->
            File(path).name.removeSuffix(".app").takeIf { it.isNotBlank() }?.let { return it }
        }
        if (!plistApp.isNullOrBlank() && !plistApp.contains('.')) return plistApp
        return plistApp?.substringAfterLast('.')?.takeIf { it.isNotBlank() }
            ?: bundleId.substringAfterLast('.').ifEmpty { bundleId }
    }

    /** Spotlight lookup of the installed .app for a bundle id, cached. */
    private fun resolveAppPath(bundleId: String): String? = synchronized(bannerLock) {
        appPaths.getOrPut(bundleId) {
            if (!BundleIdRe.matches(bundleId)) {
                null
            } else {
                runCatching {
                    val process = ProcessBuilder(
                        "/usr/bin/mdfind", "kMDItemCFBundleIdentifier == '$bundleId'"
                    ).redirectErrorStream(true).start()
                    if (!process.waitFor(ProcTimeoutMs, TimeUnit.MILLISECONDS)) {
                        process.destroyForcibly()
                        null
                    } else {
                        process.inputStream.bufferedReader().readLines()
                            .firstOrNull { it.endsWith(".app") }
                    }
                }.getOrNull()
            }
        }
    }

    private fun decodeHex(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        return runCatching {
            ByteArray(hex.length / 2) { i ->
                hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }

    private val BundleIdRe = Regex("""[A-Za-z0-9][A-Za-z0-9.\-]*""")
    private const val AppleEpochMillis = 978_307_200_000L
}
