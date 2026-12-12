package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.datasource.BuiltInAiAgents
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.ai_builtin_title
import com.starkdroid.quicknotch.generated.resources.ai_notify_done_title
import com.starkdroid.quicknotch.generated.resources.ai_notify_sound_title
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.theme.AppTypography
import com.starkdroid.quicknotch.theme.TextMuted
import org.jetbrains.compose.resources.stringResource

/**
 * The AI Agents accordion: done-notifications and built-in detection
 * toggles. Anything an agent exposes locally (process, transcripts, limits)
 * is read from disk only — no account sign-in.
 */
@Composable
internal fun AiAgentSettingsContent(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    AiNotifySection(config, onUpdate)
    AiBuiltInSection(config, onUpdate)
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
