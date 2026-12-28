package com.starkdroid.quicknotch.media

import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit

internal class MacNowPlayingController : MediaControllerBase() {

    override val supportsSeek = true

    @Volatile
    private var bridge: File? = null

    @Volatile
    private var watcher: Process? = null

    private val artworkFetcher = MacArtworkFetcher(
        ioScope = ioScope,
        currentId = { session.value?.contentId },
        onArtwork = ::publishArtwork
    )

    override fun start() {
        val binary = NativeResources.extract("macos/nowplaying-bridge", "")
        if (binary == null || !binary.canExecute()) return
        bridge = binary
        artworkFetcher.start()

        ioScope.launch {
            while (isActive) {
                runCatching {
                    val process = ProcessBuilder(binary.absolutePath)
                        .redirectErrorStream(false)
                        .start()
                    watcher = process
                    process.inputStream.bufferedReader().use { reader ->
                        var line = reader.readLine()
                        while (line != null) {
                            if (line.startsWith("{")) {
                                val snapshot = publish(line)
                                if (snapshot != null && snapshot.artworkBase64.isNullOrBlank()) {
                                    artworkFetcher.fetch(snapshot.contentId)
                                }
                            }
                            line = reader.readLine()
                        }
                    }
                    process.waitFor()
                }
                watcher = null
                kotlinx.coroutines.delay(2_000)
            }
        }
    }

    override fun stop() {
        watcher?.destroy()
        super.stop()
    }

    override fun playPause() = send("toggleplaypause")
    override fun next() = send("nexttrack")
    override fun previous() = send("previoustrack")
    override fun seekTo(positionMs: Long) = send("seek:${positionMs / 1000.0}")

    private fun send(command: String) {
        val binary = bridge ?: return
        ioScope.launch {
            runCatching {
                val helper = ProcessBuilder(binary.absolutePath, "--cmd", command).start()
                if (!helper.waitFor(4, TimeUnit.SECONDS)) helper.destroyForcibly()
            }
        }
    }
}
