package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.datasource.BlurRadiusMax
import com.starkdroid.quicknotch.datasource.BlurRadiusMin
import com.starkdroid.quicknotch.generated.resources.base_icon_size_title
import com.starkdroid.quicknotch.generated.resources.blur_intensity_title
import com.starkdroid.quicknotch.generated.resources.blur_tint_title
import com.starkdroid.quicknotch.generated.resources.clock_24h
import com.starkdroid.quicknotch.generated.resources.clock_date_format
import com.starkdroid.quicknotch.generated.resources.clock_show_date
import com.starkdroid.quicknotch.generated.resources.clock_show_time
import com.starkdroid.quicknotch.generated.resources.clock_title
import com.starkdroid.quicknotch.generated.resources.expanded_height_title
import com.starkdroid.quicknotch.generated.resources.fisheye_title
import com.starkdroid.quicknotch.generated.resources.geometry_title
import com.starkdroid.quicknotch.generated.resources.indicator_bluetooth_battery
import com.starkdroid.quicknotch.generated.resources.indicator_laptop_battery
import com.starkdroid.quicknotch.generated.resources.indicator_notifications
import com.starkdroid.quicknotch.generated.resources.indicator_volume
import com.starkdroid.quicknotch.generated.resources.notch_style
import com.starkdroid.quicknotch.generated.resources.notification_grant_button
import com.starkdroid.quicknotch.generated.resources.notification_grant_hint
import com.starkdroid.quicknotch.generated.resources.peak_scale_title
import com.starkdroid.quicknotch.generated.resources.quickview_indicators_title
import com.starkdroid.quicknotch.generated.resources.quickview_width_title
import com.starkdroid.quicknotch.generated.resources.surface_theme
import com.starkdroid.quicknotch.generated.resources.value_dp
import com.starkdroid.quicknotch.generated.resources.value_scale
import com.starkdroid.quicknotch.media.NotificationCount
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.ClockDateFormat
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.model.NotchSurface
import java.util.Locale
import org.jetbrains.compose.resources.stringResource

private const val DockScaleMin = 1.10f
private const val DockScaleMax = 1.45f
private const val BaseIconMinDp = 32
private const val BaseIconMaxDp = 44
private const val ExpandedHeightMinDp = 70
private const val ExpandedHeightMaxDp = 86
private const val DeviceBatteryPreviewLevel = 58

@Composable
internal fun DockSizingTab(
    repository: FavoritesRepository
) {
    // The tab owns its config subscription so a slider drag (or any other
    // config write) recomposes only this tab — never the settings screen or
    // the other tabs.
    val config by repository.config.collectAsState()
    val onUpdate: ((NotchConfig) -> NotchConfig) -> Unit = { transform ->
        repository.updateConfig(transform)
    }


    // A desktop has no battery; only offer the device-battery toggle where it
    // can actually do something.
    val hasDeviceBattery by SystemBattery.hasBattery.collectAsState()

    // Live unread count drives the notification helper row below the indicator
    // grid: null on macOS means Full Disk Access is still missing, so the row
    // offers the Grant button that opens the Privacy & Security pane. Once the
    // store is readable there is nothing left to configure, so the row hides.
    val notificationCount by NotificationCount.count.collectAsState()
    val notificationNeedsPermission = HostPlatform.isMac && notificationCount == null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            TabEntrance(index = 0) {
                SettingsCard {
                    SectionHeader(
                        AppIcons.ZoomIn,
                        stringResource(Res.string.notch_style)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AppearanceDropdown(
                        label = stringResource(Res.string.notch_style),
                        options = NotchStyle.entries.toList(),
                        selected = config.style,
                        optionLabel = { it.label() },
                        onSelect = { style -> onUpdate { it.copy(style = style) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    AppearanceDropdown(
                        label = stringResource(Res.string.surface_theme),
                        options = NotchSurface.entries.toList(),
                        selected = config.surface,
                        optionLabel = { it.label() },
                        onSelect = { surface -> onUpdate { it.copy(surface = surface) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (config.surface == NotchSurface.TRANSLUCENT) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val blur = config.blurRadius.coerceIn(BlurRadiusMin, BlurRadiusMax)
                        MinimalistSliderRow(
                            title = stringResource(Res.string.blur_intensity_title),
                            valueLabel = blur.toString(),
                            value = blur.toFloat(),
                            valueRange = BlurRadiusMin.toFloat()..BlurRadiusMax.toFloat(),
                            onValueChange = { onUpdate { cfg -> cfg.copy(blurRadius = it.toInt()) } }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        BehaviorSwitchRow(
                            title = stringResource(Res.string.blur_tint_title),
                            checked = config.blurTint,
                            onCheckedChange = { checked ->
                                onUpdate { cfg -> cfg.copy(blurTint = checked) }
                            }
                        )
                    }
                }
            }
        }

        item {
            TabEntrance(index = 1) {
                SettingsCard {
                    SectionHeader(AppIcons.ZoomIn, stringResource(Res.string.fisheye_title))

                    Spacer(modifier = Modifier.height(16.dp))

                    val dockScale = config.dockScaleFactor.coerceIn(DockScaleMin, DockScaleMax)
                    MinimalistSliderRow(
                        title = stringResource(Res.string.peak_scale_title),
                        valueLabel = stringResource(
                            Res.string.value_scale,
                            String.format(Locale.ROOT, "%.2f", dockScale)
                        ),
                        value = dockScale,
                        valueRange = DockScaleMin..DockScaleMax,
                        onValueChange = { onUpdate { cfg -> cfg.copy(dockScaleFactor = it) } }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val baseIconSize = config.baseIconSizeDp.coerceIn(BaseIconMinDp, BaseIconMaxDp)
                    MinimalistSliderRow(
                        title = stringResource(Res.string.base_icon_size_title),
                        valueLabel = stringResource(Res.string.value_dp, baseIconSize.toString()),
                        value = baseIconSize.toFloat(),
                        valueRange = BaseIconMinDp.toFloat()..BaseIconMaxDp.toFloat(),
                        onValueChange = { onUpdate { cfg -> cfg.copy(baseIconSizeDp = it.toInt()) } }
                    )
                }
            }
        }

        item {
            TabEntrance(index = 2) {
                SettingsCard {
                    SectionHeader(AppIcons.Straighten, stringResource(Res.string.geometry_title))

                    Spacer(modifier = Modifier.height(16.dp))

                    val quickViewWidth = config.quickViewWidthDp.coerceIn(
                        DockLayout.QuickViewWidthMinDp, DockLayout.QuickViewWidthMaxDp
                    )
                    MinimalistSliderRow(
                        title = stringResource(Res.string.quickview_width_title),
                        valueLabel = stringResource(Res.string.value_dp, quickViewWidth.toString()),
                        value = quickViewWidth.toFloat(),
                        valueRange = DockLayout.QuickViewWidthMinDp.toFloat()..DockLayout.QuickViewWidthMaxDp.toFloat(),
                        onValueChange = { onUpdate { cfg -> cfg.copy(quickViewWidthDp = it.toInt()) } }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val expandedHeight =
                        config.expandedNotchHeightDp.coerceIn(ExpandedHeightMinDp, ExpandedHeightMaxDp)
                    MinimalistSliderRow(
                        title = stringResource(Res.string.expanded_height_title),
                        valueLabel = stringResource(Res.string.value_dp, expandedHeight.toString()),
                        value = expandedHeight.toFloat(),
                        valueRange = ExpandedHeightMinDp.toFloat()..ExpandedHeightMaxDp.toFloat(),
                        onValueChange = { onUpdate { cfg -> cfg.copy(expandedNotchHeightDp = it.toInt()) } }
                    )
                }
            }
        }

        item {
            TabEntrance(index = 3) {
                SettingsCard {
                    SectionHeader(AppIcons.Sensors, stringResource(Res.string.quickview_indicators_title))

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IndicatorToggleBox(
                            title = stringResource(Res.string.indicator_volume),
                            icon = AppIcons.Volume,
                            level = 72,
                            checked = config.widgets.showCollapsedVolume,
                            modifier = Modifier.weight(1f),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedVolume = checked)) }
                            }
                        )
                        IndicatorToggleBox(
                            title = stringResource(Res.string.indicator_bluetooth_battery),
                            icon = batteryIcon(isAudio = true),
                            level = 68,
                            checked = config.widgets.showCollapsedBattery,
                            modifier = Modifier.weight(1f),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedBattery = checked)) }
                            }
                        )
                        if (hasDeviceBattery) {
                            IndicatorToggleBox(
                                title = stringResource(Res.string.indicator_laptop_battery),
                                icon = systemBatteryIcon(level = DeviceBatteryPreviewLevel, charging = false),
                                level = DeviceBatteryPreviewLevel,
                                checked = config.widgets.showCollapsedDeviceBattery,
                                modifier = Modifier.weight(1f),
                                onClick = { checked ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedDeviceBattery = checked)) }
                                }
                            )
                        }
                        NotificationToggleBox(
                            title = stringResource(Res.string.indicator_notifications),
                            checked = config.widgets.showCollapsedNotifications,
                            modifier = Modifier.weight(1f),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedNotifications = checked)) }
                            }
                        )
                    }

                    if (config.widgets.showCollapsedNotifications && notificationNeedsPermission) {
                        Spacer(modifier = Modifier.height(14.dp))
                        SettingsDivider()
                        Spacer(modifier = Modifier.height(12.dp))
                        NotificationGrantRow(
                            hint = stringResource(Res.string.notification_grant_hint),
                            button = stringResource(Res.string.notification_grant_button),
                            onGrant = { NotificationCount.openPermissionSettings() }
                        )
                    }
                }
            }
        }

        item {
            TabEntrance(index = 4) {
                SettingsCard {
                    SectionHeader(AppIcons.Schedule, stringResource(Res.string.clock_title))

                    Spacer(modifier = Modifier.height(10.dp))

                    BehaviorSwitchRow(
                        title = stringResource(Res.string.clock_show_date),
                        checked = config.clockDate,
                        onCheckedChange = { checked -> onUpdate { it.copy(clockDate = checked) } }
                    )

                    BehaviorSwitchRow(
                        title = stringResource(Res.string.clock_show_time),
                        checked = config.clockTime,
                        onCheckedChange = { checked -> onUpdate { it.copy(clockTime = checked) } }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsDivider()
                    Spacer(modifier = Modifier.height(6.dp))

                    BehaviorSwitchRow(
                        title = stringResource(Res.string.clock_24h),
                        checked = config.clock24Hour,
                        onCheckedChange = { checked -> onUpdate { it.copy(clock24Hour = checked) } }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AppearanceDropdown(
                        label = stringResource(Res.string.clock_date_format),
                        options = ClockDateFormat.entries.toList(),
                        selected = config.clockDateFormat,
                        optionLabel = { formatClockDate(it) },
                        onSelect = { format -> onUpdate { it.copy(clockDateFormat = format) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
