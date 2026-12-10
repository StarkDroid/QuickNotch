package com.starkdroid.quicknotch.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.datasource.formatElapsed
import com.starkdroid.quicknotch.datasource.formatTokenCount
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.ai_agent_credits_left
import com.starkdroid.quicknotch.generated.resources.ai_agent_credits_spent
import com.starkdroid.quicknotch.generated.resources.ai_agent_idle
import com.starkdroid.quicknotch.generated.resources.ai_agent_none
import com.starkdroid.quicknotch.generated.resources.ai_agent_offline
import com.starkdroid.quicknotch.generated.resources.ai_agent_tokens_today
import com.starkdroid.quicknotch.generated.resources.ai_agent_working
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Expanded agents page: one rounded logo tile per agent in a row, each with its
 * live status dot, today's tokens, and credits-or-uptime beneath. Display only;
 * the collapsed pill carries the single last-used agent as a ring instead.
 */
@Composable
internal fun AiAgentsPage(
    snapshots: List<AiAgentSnapshot>,
    softCap: Long,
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
    BoxWithConstraints(modifier.fillMaxSize()) {
        val spacing = 8.dp
        val count = snapshots.size
        val tileByRow = (maxWidth - spacing * (count - 1)) / count
        val tileSize = tileByRow.coerceAtMost(46.dp).coerceAtLeast(34.dp)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = DockLayout.ContentPadding),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            snapshots.forEach { snap ->
                AgentTile(snap, softCap, tileSize, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AgentTile(snap: AiAgentSnapshot, softCap: Long, tileSize: androidx.compose.ui.unit.Dp, modifier: Modifier) {
    val accent = agentAccent(snap.kind)
    val statusLine = agentStatusLine(snap)
    val description = stringResource(
        Res.string.ai_agent_tokens_today, formatTokenCount(snap.tokensToday)
    )
    Column(
        modifier = modifier
            .fillMaxHeight()
            .semantics(mergeDescendants = true) {
                contentDescription = "${snap.name}: $statusLine, $description"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AgentTileGlyph(snap, softCap, tileSize, accent)
        Spacer(Modifier.height(3.dp))
        Text(
            text = snap.name,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 9.sp,
            lineHeight = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = formatTokenCount(snap.tokensToday),
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = statusLine,
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 8.sp,
            lineHeight = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AgentTileGlyph(
    snap: AiAgentSnapshot,
    softCap: Long,
    tileSize: androidx.compose.ui.unit.Dp,
    accent: Color
) {
    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = agentGlyph(snap.kind),
            contentDescription = null,
            tint = if (snap.running || snap.tokensToday > 0) accent else Color.White.copy(alpha = 0.35f),
            modifier = Modifier.size(tileSize * 0.52f)
        )
        StatusDot(snap, Modifier.align(Alignment.TopEnd))
        // Usage bar along the tile's bottom edge: ring percent, as a strip.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 5.dp)
                .width(tileSize * 0.62f)
                .height(3.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            val fraction = snap.ringPercent(softCap) / 100f
            if (fraction > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .background(accent)
                )
            }
        }
    }
}

@Composable
private fun StatusDot(snap: AiAgentSnapshot, modifier: Modifier) {
    val accent = agentAccent(snap.kind)
    var bright by remember(snap.id, snap.working) { mutableStateOf(true) }
    LaunchedEffect(snap.id, snap.working) {
        if (snap.working) {
            while (true) {
                bright = !bright
                delay(450)
            }
        }
    }
    val pulse by animateFloatAsState(
        targetValue = if (snap.working && !bright) 0.35f else 1f,
        animationSpec = tween(220),
        label = "agentPulse"
    )
    val color = when {
        snap.working -> accent.copy(alpha = pulse)
        snap.running -> Color(0xFFF59E0B)
        else -> Color.White.copy(alpha = 0.25f)
    }
    Box(
        modifier = modifier
            .padding(5.dp)
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun agentStatusLine(snap: AiAgentSnapshot): String {
    val credits = snap.creditsRemaining
    val spent = snap.spentCost
    return when {
        snap.working -> stringResource(Res.string.ai_agent_working)
        credits != null -> stringResource(
            Res.string.ai_agent_credits_left, formatCredits(credits, snap.creditsUnit)
        )
        spent != null -> stringResource(
            Res.string.ai_agent_credits_spent, formatCredits(spent, "$")
        )
        snap.running -> snap.processElapsedMs?.let { formatElapsed(it) }
            ?: stringResource(Res.string.ai_agent_idle)
        else -> stringResource(Res.string.ai_agent_offline)
    }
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
