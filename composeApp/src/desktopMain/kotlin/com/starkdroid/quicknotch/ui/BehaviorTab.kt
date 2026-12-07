package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.datasource.StartupManager
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.always_on_top_title
import com.starkdroid.quicknotch.generated.resources.autostart_title_mac
import com.starkdroid.quicknotch.generated.resources.autostart_title_windows
import com.starkdroid.quicknotch.generated.resources.behavior_header
import com.starkdroid.quicknotch.generated.resources.collapse_on_launch_title
import com.starkdroid.quicknotch.generated.resources.light_mode_title
import com.starkdroid.quicknotch.generated.resources.system_accent_title
import com.starkdroid.quicknotch.generated.resources.settings_behavior_desc
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.theme.SettingsBorder
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BehaviorTab(
    repository: FavoritesRepository
) {
    // The tab owns its config subscription so toggling a switch recomposes
    // only this tab.
    val config by repository.config.collectAsState()
    val onUpdate: ((NotchConfig) -> NotchConfig) -> Unit = { transform ->
        repository.updateConfig(transform)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            TabEntrance(index = 0) {
                BehaviorSettingsCard(config, onUpdate)
            }
        }
    }
}

/** Startup, window behaviour and app theming switches. */
@Composable
private fun BehaviorSettingsCard(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    SettingsCard {
        SectionHeader(
            AppIcons.PowerSettingsNew,
            stringResource(Res.string.behavior_header),
            stringResource(Res.string.settings_behavior_desc)
        )
        Spacer(modifier = Modifier.height(10.dp))
        BehaviorSwitchRow(
            icon = AppIcons.PowerSettingsNew,
            title = stringResource(
                if (HostPlatform.isMac) Res.string.autostart_title_mac
                else Res.string.autostart_title_windows
            ),
            checked = config.autoStartOnBoot,
            onCheckedChange = { checked ->
                StartupManager.setAutoStartEnabled(checked)
                onUpdate { it.copy(autoStartOnBoot = checked) }
            }
        )

        RowDivider()
        BehaviorSwitchRow(
            icon = AppIcons.PushPin,
            title = stringResource(Res.string.always_on_top_title),
            checked = config.alwaysOnTop,
            onCheckedChange = { checked ->
                onUpdate { it.copy(alwaysOnTop = checked) }
            }
        )

        RowDivider()
        BehaviorSwitchRow(
            icon = AppIcons.Minimize,
            title = stringResource(Res.string.collapse_on_launch_title),
            checked = config.hideOnAppLaunch,
            onCheckedChange = { checked ->
                onUpdate { it.copy(hideOnAppLaunch = checked) }
            }
        )

        RowDivider()
        BehaviorSwitchRow(
            icon = AppIcons.WbSunny,
            title = stringResource(Res.string.light_mode_title),
            checked = !config.themeDark,
            onCheckedChange = { checked ->
                onUpdate { it.copy(themeDark = !checked) }
            }
        )

        RowDivider()
        BehaviorSwitchRow(
            icon = AppIcons.Tune,
            title = stringResource(Res.string.system_accent_title),
            checked = config.useSystemAccent,
            onCheckedChange = { checked ->
                onUpdate { it.copy(useSystemAccent = checked) }
            }
        )
    }
}

/** Hairline between switch rows, matching the settings card chrome. */
@Composable
private fun RowDivider() {
    HorizontalDivider(color = SettingsBorder.copy(alpha = 0.7f))
}
