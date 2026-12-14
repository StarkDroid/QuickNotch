@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.datasource.BlurRadiusMax
import com.starkdroid.quicknotch.datasource.BlurRadiusMin
import com.starkdroid.quicknotch.generated.resources.ai_agents_title
import com.starkdroid.quicknotch.generated.resources.blur_intensity_title
import com.starkdroid.quicknotch.generated.resources.blur_tint_title
import com.starkdroid.quicknotch.generated.resources.calendar_section_title
import com.starkdroid.quicknotch.generated.resources.clock_24h
import com.starkdroid.quicknotch.generated.resources.clock_date_format
import com.starkdroid.quicknotch.generated.resources.clock_show_date
import com.starkdroid.quicknotch.generated.resources.clock_show_time
import com.starkdroid.quicknotch.generated.resources.clock_title
import com.starkdroid.quicknotch.generated.resources.indicator_bluetooth_battery
import com.starkdroid.quicknotch.generated.resources.indicator_laptop_battery
import com.starkdroid.quicknotch.generated.resources.indicator_notifications
import com.starkdroid.quicknotch.generated.resources.indicator_volume
import com.starkdroid.quicknotch.generated.resources.notch_style
import com.starkdroid.quicknotch.generated.resources.app_name
import com.starkdroid.quicknotch.generated.resources.notification_banners
import com.starkdroid.quicknotch.generated.resources.notification_grant_button
import com.starkdroid.quicknotch.generated.resources.notification_grant_hint
import com.starkdroid.quicknotch.generated.resources.test_notification_body
import com.starkdroid.quicknotch.generated.resources.test_notification_button
import com.starkdroid.quicknotch.generated.resources.test_notification_hint
import com.starkdroid.quicknotch.generated.resources.test_notification_title
import com.starkdroid.quicknotch.generated.resources.quickview_indicators_title
import com.starkdroid.quicknotch.generated.resources.surface_theme
import com.starkdroid.quicknotch.generated.resources.weather_section_title
import com.starkdroid.quicknotch.media.IslandNotice
import com.starkdroid.quicknotch.media.IslandNotices
import com.starkdroid.quicknotch.media.NotificationCount
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.ClockDateFormat
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.model.NotchSurface
import org.jetbrains.compose.resources.stringResource

private const val DeviceBatteryPreviewLevel = 58

private val IndicatorTileWidth = 92.dp

@Composable
internal fun DockSizingTab(
    repository: FavoritesRepository
) {
    val config by repository.config.collectAsState()
    val onUpdate: ((NotchConfig) -> NotchConfig) -> Unit = { transform ->
        repository.updateConfig(transform)
    }


    val hasDeviceBattery by SystemBattery.hasBattery.collectAsState()

    val notificationCount by NotificationCount.count.collectAsState()
    val notificationNeedsPermission = HostPlatform.isMac && notificationCount == null
    LaunchedEffect(notificationNeedsPermission) {
        if (notificationNeedsPermission) NotificationCount.poke()
    }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AppearanceDropdown(
                            label = stringResource(Res.string.notch_style),
                            options = NotchStyle.entries.toList(),
                            selected = config.style,
                            optionLabel = { it.label() },
                            onSelect = { style -> onUpdate { it.copy(style = style) } },
                            modifier = Modifier.weight(1f)
                        )
                        AppearanceDropdown(
                            label = stringResource(Res.string.surface_theme),
                            options = NotchSurface.entries.toList(),
                            selected = config.surface,
                            optionLabel = { it.label() },
                            onSelect = { surface -> onUpdate { it.copy(surface = surface) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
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
                    SectionHeader(AppIcons.Sensors, stringResource(Res.string.quickview_indicators_title))

                    Spacer(modifier = Modifier.height(14.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IndicatorToggleBox(
                            title = stringResource(Res.string.indicator_volume),
                            icon = AppIcons.Volume,
                            level = 72,
                            checked = config.widgets.showCollapsedVolume,
                            modifier = Modifier.width(IndicatorTileWidth),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedVolume = checked)) }
                            }
                        )
                        IndicatorToggleBox(
                            title = stringResource(Res.string.indicator_bluetooth_battery),
                            icon = batteryIcon(isAudio = true),
                            level = 68,
                            checked = config.widgets.showCollapsedBattery,
                            modifier = Modifier.width(IndicatorTileWidth),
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
                                modifier = Modifier.width(IndicatorTileWidth),
                                onClick = { checked ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedDeviceBattery = checked)) }
                                }
                            )
                        }
                        NotificationToggleBox(
                            title = stringResource(Res.string.indicator_notifications),
                            checked = config.widgets.showCollapsedNotifications,
                            modifier = Modifier.width(IndicatorTileWidth),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedNotifications = checked)) }
                            }
                        )
                        IndicatorToggleBox(
                            title = stringResource(Res.string.weather_section_title),
                            icon = AppIcons.WbSunny,
                            level = 72,
                            checked = config.widgets.showCollapsedWeather,
                            modifier = Modifier.width(IndicatorTileWidth),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedWeather = checked)) }
                            }
                        )
                        IndicatorToggleBox(
                            title = stringResource(Res.string.ai_agents_title),
                            icon = AppIcons.Bot,
                            level = 64,
                            checked = config.widgets.showCollapsedAiAgent,
                            modifier = Modifier.width(IndicatorTileWidth),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedAiAgent = checked)) }
                            }
                        )
                        IndicatorToggleBox(
                            title = stringResource(Res.string.calendar_section_title),
                            icon = AppIcons.CalendarMonth,
                            level = 35,
                            checked = config.widgets.showCollapsedCalendar,
                            modifier = Modifier.width(IndicatorTileWidth),
                            onClick = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedCalendar = checked)) }
                            }
                        )
                        IndicatorToggleBox(
                            title = stringResource(Res.string.clock_show_date),
                            icon = AppIcons.Today,
                            level = 45,
                            checked = config.clockDate,
                            modifier = Modifier.width(IndicatorTileWidth),
                            onClick = { checked -> onUpdate { it.copy(clockDate = checked) } }
                        )
                        IndicatorToggleBox(
                            title = stringResource(Res.string.clock_show_time),
                            icon = AppIcons.Schedule,
                            level = 65,
                            checked = config.clockTime,
                            modifier = Modifier.width(IndicatorTileWidth),
                            onClick = { checked -> onUpdate { it.copy(clockTime = checked) } }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    BehaviorSwitchRow(
                        title = stringResource(Res.string.notification_banners),
                        checked = config.widgets.showNotificationBanners,
                        onCheckedChange = { checked ->
                            onUpdate { it.copy(widgets = it.widgets.copy(showNotificationBanners = checked)) }
                        }
                    )

                    if (config.widgets.showNotificationBanners) {
                        val testApp = stringResource(Res.string.app_name)
                        val testTitle = stringResource(Res.string.test_notification_title)
                        val testBody = stringResource(Res.string.test_notification_body)
                        Spacer(modifier = Modifier.height(8.dp))
                        NotificationTestRow(
                            hint = stringResource(Res.string.test_notification_hint),
                            button = stringResource(Res.string.test_notification_button),
                            onClick = {
                                IslandNotices.publish(
                                    IslandNotice(
                                        id = System.nanoTime(),
                                        appLabel = testApp,
                                        title = testTitle,
                                        body = testBody,
                                        receivedAtMillis = System.currentTimeMillis()
                                    )
                                )
                            }
                        )
                    }

                    if ((config.widgets.showCollapsedNotifications ||
                        config.widgets.showNotificationBanners) && notificationNeedsPermission) {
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

        if (config.clockDate || config.clockTime) {
            item {
                TabEntrance(index = 2) {
                    SettingsCard {
                        SectionHeader(AppIcons.Schedule, stringResource(Res.string.clock_title))

                        Spacer(modifier = Modifier.height(10.dp))

                        if (config.clockTime) {
                            BehaviorSwitchRow(
                                title = stringResource(Res.string.clock_24h),
                                checked = config.clock24Hour,
                                onCheckedChange = { checked ->
                                    onUpdate { it.copy(clock24Hour = checked) }
                                }
                            )
                        }

                        if (config.clockDate) {
                            if (config.clockTime) {
                                Spacer(modifier = Modifier.height(6.dp))
                                SettingsDivider()
                                Spacer(modifier = Modifier.height(6.dp))
                            }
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
    }
}
