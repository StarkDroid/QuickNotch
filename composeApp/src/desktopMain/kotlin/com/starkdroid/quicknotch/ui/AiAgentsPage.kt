package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.datasource.formatElapsed
import com.starkdroid.quicknotch.datasource.formatTokenCount
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.ai_agent_credits_left_label
import com.starkdroid.quicknotch.generated.resources.ai_agent_credits_spent
import com.starkdroid.quicknotch.generated.resources.ai_agent_none
import com.starkdroid.quicknotch.generated.resources.ai_agent_spent_label
import com.starkdroid.quicknotch.generated.resources.ai_agent_time_used
import com.starkdroid.quicknotch.generated.resources.ai_agent_tokens_today
import com.starkdroid.quicknotch.generated.resources.ai_agent_tokens_today_label
import com.starkdroid.quicknotch.generated.resources.ai_agent_tokens_total
import com.starkdroid.quicknotch.generated.resources.ai_agent_tokens_total_label
import org.jetbrains.compose.resources.stringResource

/**
 * Expanded agents page: one usage tile per agent in a row — name and small logo
 * across the top, the headline usage figure (credits when known, else today's
 * tokens, else spend) in the centre with a different secondary figure under
 * it (never the same number twice), and time spent at the bottom. No
 * live-status chrome: this page is about consumption, the pill ring carries
 * the live signal.
 */
@Composable
internal fun AiAgentsPage(
    snapshots: List<AiAgentSnapshot>,
    modifier: Modifier = Modifier
) {
    if (snapshots.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.ai_agent_none),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                lineHeight = 13.sp
            )
        }
        return
    }
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = DockLayout.ContentPadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(DockLayout.AgentsTileGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        snapshots.forEach { snap ->
            AgentTile(snap)
        }
    }
}

private data class CenterMetric(val value: String, val caption: String)

@Composable
private fun centerMetric(snap: AiAgentSnapshot): CenterMetric {
    val credits = snap.creditsRemaining
    val spent = snap.spentCost
    // The caption under the headline figure always carries a different metric
    // (tokens when the headline is money/credits, spend when it is tokens);
    // with nothing else available it degrades to a bare label instead of
    // repeating the headline number.
    val tokensCaption = when {
        snap.tokensToday > 0 -> stringResource(
            Res.string.ai_agent_tokens_today, formatTokenCount(snap.tokensToday)
        )
        snap.tokensTotal > 0 -> stringResource(
            Res.string.ai_agent_tokens_total, formatTokenCount(snap.tokensTotal)
        )
        else -> null
    }
    return when {
        credits != null -> CenterMetric(
            value = formatCredits(credits, snap.creditsUnit),
            caption = tokensCaption ?: stringResource(Res.string.ai_agent_credits_left_label)
        )
        snap.tokensToday > 0 -> CenterMetric(
            value = formatTokenCount(snap.tokensToday),
            caption = spent?.let {
                stringResource(Res.string.ai_agent_credits_spent, formatCredits(it, "$"))
            } ?: stringResource(Res.string.ai_agent_tokens_today_label)
        )
        spent != null -> CenterMetric(
            value = formatCredits(spent, "$"),
            caption = tokensCaption ?: stringResource(Res.string.ai_agent_spent_label)
        )
        snap.tokensTotal > 0 -> CenterMetric(
            value = formatTokenCount(snap.tokensTotal),
            caption = stringResource(Res.string.ai_agent_tokens_total_label)
        )
        else -> CenterMetric(
            value = "0",
            caption = stringResource(Res.string.ai_agent_tokens_today_label)
        )
    }
}

@Composable
private fun AgentTile(snap: AiAgentSnapshot) {
    val accent = agentAccent(snap.kind)
    val metric = centerMetric(snap)
    // Daily cumulative runtime (persisted across restarts), falling back to
    // this process's uptime until today's accumulation has anything in it.
    val shownMs = snap.usedTodayMs.takeIf { it > 0 } ?: snap.processElapsedMs
    val timeLine = shownMs?.let {
        stringResource(Res.string.ai_agent_time_used, formatElapsed(it))
    } ?: "—"
    Column(
        modifier = Modifier
            .width(DockLayout.AgentsTileWidth)
            .height(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .padding(10.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "${snap.name}: ${metric.value} ${metric.caption}, $timeLine"
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = snap.name,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = agentGlyph(snap.kind),
                contentDescription = null,
                tint = if (snap.running || snap.tokensToday > 0) accent else Color.White.copy(alpha = 0.35f),
                // Filled brand marks carry more visual weight than stroke
                // glyphs at the same size, so the logo runs small.
                modifier = Modifier.size(14.dp)
            )
        }
        AgentTileCenter(metric, timeLine)
    }
}

@Composable
private fun ColumnScope.AgentTileCenter(metric: CenterMetric, timeLine: String) {
    Spacer(Modifier.weight(1f))
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = metric.value,
            color = Color.White.copy(alpha = 0.97f),
            fontSize = 20.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = metric.caption,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 8.sp,
            lineHeight = 9.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    Spacer(Modifier.weight(1f))
    Text(
        text = timeLine,
        color = Color.White.copy(alpha = 0.55f),
        fontSize = 9.5.sp,
        lineHeight = 11.sp,
        maxLines = 1
    )
}

private fun formatCredits(value: Double, unit: String?): String {
    val number = if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        "%.2f".format(value).trimEnd('0').trimEnd('.')
    }
    return when (unit) {
        "%" -> "$number%"
        "$" -> "$$number"
        else -> "$number ${unit ?: "credits"}"
    }
}
