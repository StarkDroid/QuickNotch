@file:Suppress("TooManyFunctions")

package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.datasource.AppIconLoader
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.agent_finished_headline
import com.starkdroid.quicknotch.generated.resources.agent_finished_work
import com.starkdroid.quicknotch.media.IslandNotice
import com.starkdroid.quicknotch.model.AppItem
import com.starkdroid.quicknotch.model.NotchSurface
import com.starkdroid.quicknotch.theme.TextMuted
import com.starkdroid.quicknotch.theme.TextPrimary
import com.starkdroid.quicknotch.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Notices in the island: the collapsed banner (sender's mark + headline +
 * one-line message) and the expanded preview the hover opens (app icon and
 * label on top, headline, then the message truncated to fit — the preview
 * rides at the default expanded size, so its text budget is fixed).
 */

/** Headline for the banner and preview: agents read as a finished task. */
@Composable
private fun noticeHeadline(notice: IslandNotice): String = when {
    notice.isAgentFinished -> stringResource(Res.string.agent_finished_work, notice.appLabel)
    notice.title.isNotEmpty() -> notice.title
    else -> notice.appLabel
}

/** Sender's mark: agent brand glyph, real app icon, or the bell fallback. */
@Composable
private fun NoticeAppIcon(notice: IslandNotice, iconSize: Dp) {
    val kind = notice.agentKind
    if (kind != null) {
        Icon(
            imageVector = agentGlyph(kind),
            contentDescription = null,
            tint = agentAccent(kind),
            modifier = Modifier.size(iconSize)
        )
        return
    }
    val bitmap = rememberNoticeAppIcon(notice)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape(iconSize * 0.24f))
        )
    } else {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape(iconSize * 0.24f))
                .background(Color.White.copy(alpha = 0.09f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AppIcons.Bell,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(iconSize * 0.62f)
            )
        }
    }
}

/** Loads the source app's icon once per notice; null while loading. */
@Composable
private fun rememberNoticeAppIcon(notice: IslandNotice): ImageBitmap? {
    var bitmap by remember(notice.id) { mutableStateOf<ImageBitmap?>(null) }
    // Keyed on appPath too: the async Spotlight resolve republishes the same
    // notice with its path, and the real icon should replace the monogram.
    LaunchedEffect(notice.id, notice.appPath) {
        val bundleId = notice.bundleId ?: return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) {
            val path = notice.appPath
            if (path == null) {
                AppIconLoader.generateMonogramIcon(notice.appLabel)
            } else {
                AppIconLoader.loadIcon(
                    AppItem(
                        id = "notice_" + bundleId.lowercase(),
                        name = notice.appLabel,
                        executablePath = path,
                        iconPath = path
                    )
                )
            }
        }
    }
    return bitmap
}

/**
 * Collapsed banner: the sender's mark and headline lead, the message trails
 * truncated to one line (the pill hugs up to the window width, never past).
 * Text follows the surface tint like the idle clock row.
 */
@Composable
internal fun IslandNoticeBanner(
    notice: IslandNotice,
    surface: NotchSurface,
    modifier: Modifier = Modifier
) {
    val tint = islandTint(surface)
    val headline = noticeHeadline(notice)
    val detail = notice.compactDetail
    // Wraps its content (no weights): the hug reporter must read the banner's
    // real width, not the island it is laid out in, or each report would grow
    // the island by another padding step until it hit the window.
    Row(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NoticeAppIcon(notice, iconSize = 20.dp)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(headline) }
                if (detail.isNotEmpty()) {
                    append("  ")
                    withStyle(SpanStyle(color = tint.copy(alpha = tint.alpha * 0.72f))) {
                        append(detail)
                    }
                }
            },
            color = tint,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Expanded preview, held open while the pointer is over the island during
 * the banner: app icon + label header, headline, and the message below
 * truncated to two lines so the page keeps the default expanded size.
 */
@Composable
internal fun IslandNoticePreviewPage(
    notice: IslandNotice,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 7.dp)
    ) {
        NoticePreviewHeader(notice)
        Spacer(modifier = Modifier.height(4.dp))
        val headline = if (notice.isAgentFinished) {
            stringResource(Res.string.agent_finished_headline)
        } else {
            noticeHeadline(notice)
        }
        Text(
            text = headline,
            color = TextPrimary,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        val detail = if (notice.isAgentFinished) {
            notice.body
        } else {
            listOf(notice.subtitle, notice.body).filter { it.isNotEmpty() }.joinToString(" · ")
        }
        if (detail.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                color = TextPrimary.copy(alpha = 0.82f),
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Preview header: sender's mark and label, arrival time at the end. */
@Composable
private fun NoticePreviewHeader(notice: IslandNotice) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        NoticeAppIcon(notice, iconSize = 20.dp)
        Text(
            text = notice.appLabel,
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (notice.receivedAtMillis > 0L) {
            Text(
                text = remember(notice.receivedAtMillis) {
                    noticeTimeLabel(notice.receivedAtMillis)
                },
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 1
            )
        }
    }
}

/** Local arrival time, HH:mm. */
private fun noticeTimeLabel(epochMillis: Long): String =
    DateTimeFormatter.ofPattern("HH:mm").format(
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
    )
