package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.datasource.AiAgentKind
import com.starkdroid.quicknotch.datasource.BuiltInAiAgents
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.ai_builtin_title
import com.starkdroid.quicknotch.generated.resources.ai_custom_add
import com.starkdroid.quicknotch.generated.resources.ai_custom_credits
import com.starkdroid.quicknotch.generated.resources.ai_custom_dir
import com.starkdroid.quicknotch.generated.resources.ai_custom_hint
import com.starkdroid.quicknotch.generated.resources.ai_custom_name
import com.starkdroid.quicknotch.generated.resources.ai_custom_process
import com.starkdroid.quicknotch.generated.resources.ai_custom_title
import com.starkdroid.quicknotch.generated.resources.ai_notify_done_title
import com.starkdroid.quicknotch.generated.resources.ai_notify_sound_title
import com.starkdroid.quicknotch.generated.resources.ai_remove_agent
import com.starkdroid.quicknotch.model.CustomAiAgent
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.theme.AppTypography
import com.starkdroid.quicknotch.theme.TextMuted
import com.starkdroid.quicknotch.theme.TextPrimary
import com.starkdroid.quicknotch.theme.TextSecondary
import org.jetbrains.compose.resources.stringResource
import java.util.UUID

/**
 * The AI Agents accordion: done-notifications, built-in detection toggles, and
 * user-defined agents. Anything an agent exposes locally (process, transcripts,
 * a credits command) is read from disk/commands only — no account sign-in.
 */
@Composable
internal fun AiAgentSettingsContent(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    AiNotifySection(config, onUpdate)
    AiBuiltInSection(config, onUpdate)
    AiCustomSection(config, onUpdate)
}

@Composable
private fun AiNotifySection(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    val widgets = config.widgets
    BehaviorSwitchRow(
        icon = AppIcons.Bell,
        title = stringResource(Res.string.ai_notify_done_title),
        checked = widgets.aiNotifyOnDone,
        onCheckedChange = { checked ->
            onUpdate { it.copy(widgets = it.widgets.copy(aiNotifyOnDone = checked)) }
        }
    )
    BehaviorSwitchRow(
        icon = AppIcons.Volume,
        title = stringResource(Res.string.ai_notify_sound_title),
        checked = widgets.aiNotifySound,
        onCheckedChange = { checked ->
            onUpdate { it.copy(widgets = it.widgets.copy(aiNotifySound = checked)) }
        }
    )
}

@Composable
private fun AiBuiltInSection(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    Spacer(Modifier.height(10.dp))
    SettingsDivider()
    Spacer(Modifier.height(10.dp))
    Text(
        text = stringResource(Res.string.ai_builtin_title),
        style = AppTypography.labelSmall,
        color = TextMuted,
        fontSize = 10.5.sp
    )
    BuiltInAiAgents.forEach { def ->
        val enabled = def.id !in config.widgets.disabledAiAgents
        BehaviorSwitchRow(
            icon = agentGlyph(def.kind),
            title = def.name,
            checked = enabled,
            onCheckedChange = { on ->
                onUpdate {
                    val disabled = it.widgets.disabledAiAgents
                    it.copy(
                        widgets = it.widgets.copy(
                            disabledAiAgents = if (on) disabled - def.id else disabled + def.id
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun AiCustomSection(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    Spacer(Modifier.height(10.dp))
    SettingsDivider()
    Spacer(Modifier.height(10.dp))
    Text(
        text = stringResource(Res.string.ai_custom_title),
        style = AppTypography.labelSmall,
        color = TextMuted,
        fontSize = 10.5.sp
    )
    config.widgets.customAiAgents.forEach { custom ->
        AiCustomAgentRow(custom) {
            onUpdate {
                it.copy(widgets = it.widgets.copy(customAiAgents = it.widgets.customAiAgents - custom))
            }
        }
    }
    AiCustomAgentForm(onUpdate)
    Spacer(Modifier.height(8.dp))
    Text(
        text = stringResource(Res.string.ai_custom_hint),
        style = AppTypography.bodySmall,
        color = TextMuted,
        fontSize = 10.5.sp,
        lineHeight = 15.sp
    )
}


@Composable
private fun AiCustomAgentRow(custom: CustomAiAgent, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = agentGlyph(AiAgentKind.CUSTOM),
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.size(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = custom.name,
                style = AppTypography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                fontSize = 12.5.sp,
                maxLines = 1
            )
            Text(
                text = custom.processMatch,
                style = AppTypography.bodySmall,
                color = TextMuted,
                fontSize = 10.5.sp,
                maxLines = 1
            )
        }
        val removeLabel = stringResource(Res.string.ai_remove_agent, custom.name)
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = AppIcons.Close,
                contentDescription = removeLabel,
                tint = TextMuted,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun AiCustomAgentForm(onUpdate: ((NotchConfig) -> NotchConfig) -> Unit) {
    var name by remember { mutableStateOf("") }
    var process by remember { mutableStateOf("") }
    var dir by remember { mutableStateOf("") }
    var credits by remember { mutableStateOf("") }
    Spacer(Modifier.height(8.dp))
    AgentTextField(
        value = name,
        onValueChange = { name = it },
        label = stringResource(Res.string.ai_custom_name)
    )
    AgentTextField(
        value = process,
        onValueChange = { process = it },
        label = stringResource(Res.string.ai_custom_process)
    )
    AgentTextField(
        value = dir,
        onValueChange = { dir = it },
        label = stringResource(Res.string.ai_custom_dir)
    )
    AgentTextField(
        value = credits,
        onValueChange = { credits = it },
        label = stringResource(Res.string.ai_custom_credits)
    )
    Spacer(Modifier.height(8.dp))
    PrimaryButton(
        text = stringResource(Res.string.ai_custom_add),
        onClick = {
            val agentName = name.trim()
            val match = process.trim()
            if (agentName.isNotBlank() && match.isNotBlank()) {
                val custom = CustomAiAgent(
                    id = "custom_" + UUID.randomUUID(),
                    name = agentName,
                    processMatch = match.lowercase(),
                    transcriptDir = dir.trim(),
                    creditsCommand = credits.trim()
                )
                onUpdate { it.copy(widgets = it.widgets.copy(customAiAgents = it.widgets.customAiAgents + custom)) }
                name = ""
                process = ""
                dir = ""
                credits = ""
            }
        }
    )
}

@Composable
private fun AgentTextField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    )
}
