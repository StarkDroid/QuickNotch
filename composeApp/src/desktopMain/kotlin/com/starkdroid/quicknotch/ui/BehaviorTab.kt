package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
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
import com.starkdroid.quicknotch.generated.resources.charge_burst_title
import com.starkdroid.quicknotch.generated.resources.charge_hover_hint
import com.starkdroid.quicknotch.generated.resources.charge_hover_title
import com.starkdroid.quicknotch.generated.resources.value_ms
import com.starkdroid.quicknotch.generated.resources.collapse_on_launch_title
import com.starkdroid.quicknotch.generated.resources.light_mode_title
import com.starkdroid.quicknotch.generated.resources.system_accent_title
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.NotchConfig
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BehaviorTab(
    repository: FavoritesRepository
) {
    val config by repository.config.collectAsState()
    val onUpdate: ((NotchConfig) -> NotchConfig) -> Unit = { transform ->
        repository.updateConfig(transform)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            TabEntrance(index = 0) {
                BehaviorSettingsCard(config, onUpdate)
            }
        }
    }
}

@Composable
private fun BehaviorSettingsCard(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    SettingsCard {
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

        SettingsDivider()
        BehaviorSwitchRow(
            icon = AppIcons.PushPin,
            title = stringResource(Res.string.always_on_top_title),
            checked = config.alwaysOnTop,
            onCheckedChange = { checked ->
                onUpdate { it.copy(alwaysOnTop = checked) }
            }
        )

        SettingsDivider()
        BehaviorSwitchRow(
            icon = AppIcons.Minimize,
            title = stringResource(Res.string.collapse_on_launch_title),
            checked = config.hideOnAppLaunch,
            onCheckedChange = { checked ->
                onUpdate { it.copy(hideOnAppLaunch = checked) }
            }
        )

        SettingsDivider()
        ChargeHoverRow(config = config, onUpdate = onUpdate)

        SettingsDivider()
        BehaviorSwitchRow(
            icon = AppIcons.WbSunny,
            title = stringResource(Res.string.light_mode_title),
            checked = !config.themeDark,
            onCheckedChange = { checked ->
                onUpdate { it.copy(themeDark = !checked) }
            }
        )

        SettingsDivider()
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

@Composable
private fun ChargeHoverRow(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    BehaviorSwitchRow(
        icon = AppIcons.Activity,
        title = stringResource(Res.string.charge_hover_title),
        subtitle = stringResource(Res.string.charge_hover_hint),
        checked = config.chargeOnHover,
        onCheckedChange = { checked ->
            onUpdate { it.copy(chargeOnHover = checked) }
        }
    )
    if (!config.chargeOnHover) return
    Spacer(modifier = Modifier.height(10.dp))
    MinimalistSliderRow(
        title = stringResource(Res.string.charge_burst_title),
        valueLabel = stringResource(Res.string.value_ms, config.chargeBurstMs.toString()),
        value = config.chargeBurstMs.toFloat(),
        valueRange = ChargeBurstMin.toFloat()..ChargeBurstMax.toFloat(),
        onValueChange = { value -> onUpdate { it.copy(chargeBurstMs = value.toInt()) } }
    )
}


