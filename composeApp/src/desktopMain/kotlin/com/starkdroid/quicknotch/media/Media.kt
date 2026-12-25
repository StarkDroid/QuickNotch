package com.starkdroid.quicknotch.media

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

enum class PlaybackState { PLAYING, PAUSED, STOPPED, NONE }

@Immutable
data class MediaSession(
    val source: String,
    val sourceId: String,
    val title: String,
    val artist: String,
    val album: String,
    val state: PlaybackState,
    val positionMs: Long,
    val durationMs: Long,
    val sampledAt: Long,
    val artwork: ImageBitmap?,
    val artTint: Color? = null,
    val contentId: String
) {
    val isActive: Boolean
        get() = state != PlaybackState.NONE && title.isNotBlank()

    fun displayedPositionMs(nowMs: Long): Long =
        if (state == PlaybackState.PLAYING) {
            (positionMs + (nowMs - sampledAt).coerceAtLeast(0L)).let { p ->
                if (durationMs > 0) p.coerceAtMost(durationMs) else p
            }
        } else {
            positionMs
        }

    fun progressFraction(nowMs: Long): Float =
        if (durationMs <= 0L) 0f
        else (displayedPositionMs(nowMs).toFloat() / durationMs).coerceIn(0f, 1f)
}

@kotlinx.serialization.Serializable
internal data class MediaSnapshot(
    @kotlinx.serialization.SerialName("state") val state: String = "none",
    @kotlinx.serialization.SerialName("src") val source: String = "",
    @kotlinx.serialization.SerialName("srcId") val sourceId: String = "",
    @kotlinx.serialization.SerialName("title") val title: String = "",
    @kotlinx.serialization.SerialName("artist") val artist: String = "",
    @kotlinx.serialization.SerialName("album") val album: String = "",
    @kotlinx.serialization.SerialName("pos") val positionMs: Long = 0,
    @kotlinx.serialization.SerialName("dur") val durationMs: Long = 0,
    @kotlinx.serialization.SerialName("art") val artworkBase64: String? = null,
    @kotlinx.serialization.SerialName("id") val contentId: String = "",
    @kotlinx.serialization.SerialName("cat") val category: String = "",
    @kotlinx.serialization.SerialName("live") val alwaysLive: Boolean = false
)

private const val LongFormMinMs = 60_000L
private const val ShortFormMetadataMinMs = 30_000L
private const val SocialCategory = "social-networking"
private val MediaCategoryNouns = setOf("music", "video", "entertainment", "books")

internal fun MediaSnapshot.isGenuineMedia(): Boolean {
    val noun = category.trim().substringAfterLast('.', "").lowercase()
    val hasMusicMetadata = artist.isNotBlank() || album.isNotBlank()
    val metadataDurationOk = durationMs <= 0L || durationMs >= ShortFormMetadataMinMs
    return title.isNotBlank() &&
        noun != SocialCategory &&
        (
            noun in MediaCategoryNouns ||
                alwaysLive ||
                durationMs >= LongFormMinMs ||
                (hasMusicMetadata && metadataDurationOk)
            )
}
