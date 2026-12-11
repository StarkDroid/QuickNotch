package com.starkdroid.quicknotch.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.calendar.CalendarState
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.generated.resources.ai_agents_desc
import com.starkdroid.quicknotch.generated.resources.ai_agents_title
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.base_icon_size_title
import com.starkdroid.quicknotch.generated.resources.calendar_section_title
import com.starkdroid.quicknotch.generated.resources.fisheye_title
import com.starkdroid.quicknotch.generated.resources.peak_scale_title
import com.starkdroid.quicknotch.generated.resources.value_dp
import com.starkdroid.quicknotch.generated.resources.value_scale
import com.starkdroid.quicknotch.generated.resources.game_hud_cpu
import com.starkdroid.quicknotch.generated.resources.game_hud_fps
import com.starkdroid.quicknotch.generated.resources.game_hud_gpu
import com.starkdroid.quicknotch.generated.resources.game_hud_net
import com.starkdroid.quicknotch.generated.resources.game_hud_ping
import com.starkdroid.quicknotch.generated.resources.game_metrics_title
import com.starkdroid.quicknotch.generated.resources.game_hud_fullscreen_note
import com.starkdroid.quicknotch.generated.resources.game_hud_toggle_hint
import com.starkdroid.quicknotch.generated.resources.game_hud_toggle_title
import com.starkdroid.quicknotch.generated.resources.game_transparent_hint
import com.starkdroid.quicknotch.generated.resources.game_transparent_title
import com.starkdroid.quicknotch.generated.resources.progress_border_title
import com.starkdroid.quicknotch.generated.resources.visualiser_section_title
import com.starkdroid.quicknotch.generated.resources.visualiser_style_title
import com.starkdroid.quicknotch.generated.resources.waveform_hide_title
import com.starkdroid.quicknotch.generated.resources.waveform_tint_title
import com.starkdroid.quicknotch.generated.resources.weather_section_title
import com.starkdroid.quicknotch.generated.resources.show_labels_title
import com.starkdroid.quicknotch.generated.resources.system_elements_title
import com.starkdroid.quicknotch.generated.resources.system_hint
import com.starkdroid.quicknotch.generated.resources.system_metric_battery
import com.starkdroid.quicknotch.generated.resources.system_metric_cpu
import com.starkdroid.quicknotch.generated.resources.system_metric_down
import com.starkdroid.quicknotch.generated.resources.system_metric_gpu
import com.starkdroid.quicknotch.generated.resources.system_metric_ping
import com.starkdroid.quicknotch.generated.resources.system_metric_ram
import com.starkdroid.quicknotch.generated.resources.system_metric_storage
import com.starkdroid.quicknotch.generated.resources.system_metric_up
import com.starkdroid.quicknotch.generated.resources.system_section_title
import com.starkdroid.quicknotch.generated.resources.widget_apps_title
import com.starkdroid.quicknotch.generated.resources.widget_music_title
import com.starkdroid.quicknotch.generated.resources.widget_no_session
import com.starkdroid.quicknotch.generated.resources.widget_now_playing
import com.starkdroid.quicknotch.generated.resources.widget_style_warning
import com.starkdroid.quicknotch.generated.resources.widget_unknown_artist
import com.starkdroid.quicknotch.media.MediaController
import com.starkdroid.quicknotch.media.SystemBattery
import com.starkdroid.quicknotch.model.AppItem
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.GameMetrics
import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.model.VisualiserStyle
import com.starkdroid.quicknotch.model.WaveformTint
import com.starkdroid.quicknotch.theme.AccentGreen
import com.starkdroid.quicknotch.theme.AccentSolid
import com.starkdroid.quicknotch.theme.AppTypography
import com.starkdroid.quicknotch.theme.NotchBorder
import com.starkdroid.quicknotch.theme.NotchDeepBlack
import com.starkdroid.quicknotch.theme.SettingsBorder
import com.starkdroid.quicknotch.theme.SettingsElevated
import com.starkdroid.quicknotch.theme.TextMuted
import com.starkdroid.quicknotch.theme.TextPrimary
import com.starkdroid.quicknotch.theme.TextSecondary
import com.starkdroid.quicknotch.weather.Weather
import java.util.Locale
import org.jetbrains.compose.resources.stringResource

// Fisheye magnification range (moved here from Appearance: it only ever
// applied to the pinned-apps dock, so it lives with that widget now).
private const val DockScaleMin = 1.10f
private const val DockScaleMax = 1.45f
private const val BaseIconMinDp = 32
private const val BaseIconMaxDp = 44

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetsTab(
    repository: FavoritesRepository,
    media: MediaController,
    scannedApps: List<AppItem>,
    searchQuery: String,
    isScanning: Boolean,
    onSearchQueryChange: (String) -> Unit,
    calendarState: CalendarState,
    calendarRefreshing: Boolean,
    onConnectCalendar: () -> Unit,
    onCancelCalendar: () -> Unit,
    onDisconnectCalendar: () -> Unit,
    onRefreshCalendar: () -> Unit
) {
    // The tab owns its state subscriptions: config drives the accordions and
    // the label switch; favorites drive the pinned list. Neither the settings
    // screen nor the other tabs recompose for these.
    val config by repository.config.collectAsState()
    val favorites by repository.favorites.collectAsState()
    val hasBattery by SystemBattery.hasBattery.collectAsState()
    val onUpdate: ((NotchConfig) -> NotchConfig) -> Unit = { transform ->
        repository.updateConfig(transform)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        item(key = "pinnedApps") {
            TabEntrance(index = 0) {
                WidgetAccordion(
                    icon = AppIcons.Apps,
                    title = stringResource(Res.string.widget_apps_title),
                    enabled = config.widgets.pinnedAppsEnabled,
                    onToggleEnabled = { enabled ->
                        onUpdate { it.copy(widgets = it.widgets.copy(pinnedAppsEnabled = enabled)) }
                    }
                ) {
                    Column {
                        PinnedAppsTab(
                            favorites = favorites,
                            scannedApps = scannedApps,
                            searchQuery = searchQuery,
                            isScanning = isScanning,
                            onSearchQueryChange = onSearchQueryChange,
                            onAddFavorite = { repository.addFavorite(it) },
                            onRemoveFavorite = { repository.removeFavorite(it) },
                            onMove = { from, to -> repository.reorderFavorites(from, to) },
                            onResetDefaults = { repository.resetToDefaults() },
                            fixedHeight = true
                        )

                        SettingsDivider()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            BehaviorSwitchRow(
                                icon = AppIcons.Label,
                                title = stringResource(Res.string.show_labels_title),
                                checked = config.showTooltips,
                                onCheckedChange = { checked ->
                                    onUpdate { it.copy(showTooltips = checked) }
                                }
                            )
                        }

                        SettingsDivider()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column {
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
                                    valueLabel = stringResource(
                                        Res.string.value_dp, baseIconSize.toString()
                                    ),
                                    value = baseIconSize.toFloat(),
                                    valueRange = BaseIconMinDp.toFloat()..BaseIconMaxDp.toFloat(),
                                    onValueChange = { onUpdate { cfg -> cfg.copy(baseIconSizeDp = it.toInt()) } }
                                )
                            }
                        }
                    }
                }
            }
        }
        item(key = "nowPlaying") {
            TabEntrance(index = 1) {
                WidgetAccordion(
                    icon = AppIcons.MusicNote,
                    title = stringResource(Res.string.widget_music_title),
                    enabled = config.widgets.nowPlayingEnabled,
                    onToggleEnabled = { enabled ->
                        onUpdate { it.copy(widgets = it.widgets.copy(nowPlayingEnabled = enabled)) }
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NowPlayingStatus(config = config, media = media)

                        SettingsDivider()

                        // Visualiser lives inside Now Playing: it is the
                        // collapsed face of this widget, not a widget of its
                        // own — the toggle, shape, colour, preview and title
                        // switch all sit together here.
                        BehaviorSwitchRow(
                            icon = AppIcons.BarChart,
                            title = stringResource(Res.string.visualiser_section_title),
                            checked = config.widgets.showCollapsedWaveform,
                            onCheckedChange = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showCollapsedWaveform = checked)) }
                            }
                        )

                        // Mini-pill preview of the real bars at a frozen phase, parked left so the
                        // picker matches the pill.
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier
                                    .width(220.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(17.dp))
                                    .background(NotchDeepBlack)
                                    .border(1.dp, NotchBorder, RoundedCornerShape(17.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VinylDisc(
                                    art = null,
                                    playing = true,
                                    animate = false,
                                    size = 20.dp
                                )
                                MusicWaveform(
                                    playing = true,
                                    animate = false,
                                    color = if (config.widgets.showCollapsedWaveform) WaveformWhite
                                    else WaveformWhite.copy(alpha = 0.42f),
                                    style = config.widgets.visualiserStyle,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(18.dp)
                                )
                            }
                        }

                        AppearanceDropdown(
                            label = stringResource(Res.string.visualiser_style_title),
                            options = VisualiserStyle.entries.toList(),
                            selected = config.widgets.visualiserStyle,
                            optionLabel = { it.label() },
                            onSelect = { style ->
                                onUpdate { it.copy(widgets = it.widgets.copy(visualiserStyle = style)) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        AppearanceDropdown(
                            label = stringResource(Res.string.waveform_tint_title),
                            options = WaveformTint.entries.toList(),
                            selected = config.widgets.waveformTint,
                            optionLabel = { it.label() },
                            onSelect = { tint ->
                                onUpdate { it.copy(widgets = it.widgets.copy(waveformTint = tint)) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Hiding the title only means something while the bars
                        // are on screen, so it lives with them rather than as a
                        // dead switch elsewhere.
                        BehaviorSwitchRow(
                            icon = AppIcons.VisibilityOff,
                            title = stringResource(Res.string.waveform_hide_title),
                            checked = config.widgets.waveformHidesTitle,
                            onCheckedChange = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(waveformHidesTitle = checked)) }
                            }
                        )

                        BehaviorSwitchRow(
                            icon = AppIcons.Timeline,
                            title = stringResource(Res.string.progress_border_title),
                            checked = config.widgets.showProgressBorder,
                            onCheckedChange = { checked ->
                                onUpdate { it.copy(widgets = it.widgets.copy(showProgressBorder = checked)) }
                            }
                        )

                        SettingsDivider()

                        if (!isStyleEligibleForLiveActivity(config)) {
                            Text(
                                text = stringResource(Res.string.widget_style_warning),
                                style = AppTypography.bodySmall,
                                color = TextMuted,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
        item(key = "calendar") {
            TabEntrance(index = 2) {
                WidgetAccordion(
                    icon = AppIcons.CalendarMonth,
                    title = stringResource(Res.string.calendar_section_title),
                    enabled = config.widgets.showCalendar,
                    onToggleEnabled = { enabled ->
                        onUpdate { it.copy(widgets = it.widgets.copy(showCalendar = enabled)) }
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp)
                    ) {
                        CalendarConnectRow(
                            state = calendarState,
                            refreshing = calendarRefreshing,
                            onConnect = onConnectCalendar,
                            onCancel = onCancelCalendar,
                            onDisconnect = onDisconnectCalendar,
                            onRefresh = onRefreshCalendar
                        )
                    }
                }
            }
        }
        item(key = "weather") {
            val weatherState by Weather.state.collectAsState()
            val weatherFetching by Weather.fetching.collectAsState()
            TabEntrance(index = 3) {
                WidgetAccordion(
                    icon = AppIcons.WbSunny,
                    title = stringResource(Res.string.weather_section_title),
                    enabled = config.widgets.showWeather,
                    onToggleEnabled = { enabled ->
                        onUpdate { it.copy(widgets = it.widgets.copy(showWeather = enabled)) }
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp)
                    ) {
                        WeatherSettings(
                            state = weatherState,
                            fetching = weatherFetching,
                            manualPlace = config.widgets.weatherPlace,
                            onSelectPlace = { place ->
                                onUpdate { it.copy(widgets = it.widgets.copy(weatherPlace = place)) }
                            },
                            fahrenheit = config.widgets.weatherFahrenheit,
                            onFahrenheitChange = { enabled ->
                                onUpdate { it.copy(widgets = it.widgets.copy(weatherFahrenheit = enabled)) }
                            },
                            onRefresh = Weather::refresh
                        )
                    }
                }
            }
        }
        item(key = "system") {
            // No live readout here on purpose: the readings belong to the notch
            // page, not to the settings card. A settings tab that ticked with
            // every sample also re-wrote itself for data it cannot act on.
            TabEntrance(index = 4) {
                Column {
                    WidgetAccordion(
                        icon = AppIcons.Memory,
                        title = stringResource(Res.string.system_section_title),
                        enabled = config.widgets.showSystem,
                        onToggleEnabled = { enabled ->
                            onUpdate { it.copy(widgets = it.widgets.copy(showSystem = enabled)) }
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.system_hint),
                                style = AppTypography.bodySmall,
                                color = TextSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )

                            Text(
                                text = stringResource(Res.string.system_elements_title),
                                style = AppTypography.labelSmall,
                                color = TextMuted,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(start = SwitchTitleIndent, end = 8.dp)
                            )

                            SystemElementRow(
                                icon = AppIcons.Cpu,
                                title = stringResource(Res.string.system_metric_cpu),
                                checked = config.widgets.showSystemCpu,
                                onCheckedChange = { enabled ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showSystemCpu = enabled)) }
                                }
                            )
                            SystemElementRow(
                                icon = AppIcons.Gpu,
                                title = stringResource(Res.string.system_metric_gpu),
                                checked = config.widgets.showSystemGpu,
                                onCheckedChange = { enabled ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showSystemGpu = enabled)) }
                                }
                            )
                            SystemElementRow(
                                icon = AppIcons.MemoryStick,
                                title = stringResource(Res.string.system_metric_ram),
                                checked = config.widgets.showSystemRam,
                                onCheckedChange = { enabled ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showSystemRam = enabled)) }
                                }
                            )
                            SystemElementRow(
                                icon = AppIcons.HardDrive,
                                title = stringResource(Res.string.system_metric_storage),
                                checked = config.widgets.showSystemStorage,
                                onCheckedChange = { enabled ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showSystemStorage = enabled)) }
                                }
                            )
                            SystemElementRow(
                                icon = AppIcons.Download,
                                title = stringResource(Res.string.system_metric_down),
                                checked = config.widgets.showSystemDown,
                                onCheckedChange = { enabled ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showSystemDown = enabled)) }
                                }
                            )
                            SystemElementRow(
                                icon = AppIcons.Upload,
                                title = stringResource(Res.string.system_metric_up),
                                checked = config.widgets.showSystemUp,
                                onCheckedChange = { enabled ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showSystemUp = enabled)) }
                                }
                            )
                            SystemElementRow(
                                icon = AppIcons.Activity,
                                title = stringResource(Res.string.system_metric_ping),
                                checked = config.widgets.showSystemPing,
                                onCheckedChange = { enabled ->
                                    onUpdate { it.copy(widgets = it.widgets.copy(showSystemPing = enabled)) }
                                }
                            )
                            if (hasBattery) {
                                SystemElementRow(
                                    icon = systemBatteryIcon(level = 58, charging = false),
                                    title = stringResource(Res.string.system_metric_battery),
                                    checked = config.widgets.showSystemBattery,
                                    onCheckedChange = { enabled ->
                                        onUpdate { it.copy(widgets = it.widgets.copy(showSystemBattery = enabled)) }
                                    }
                                )
                            }

                            // The gaming HUD is fed by the same poller (a game
                            // force-enables it even when the System page is
                            // off), so its switches live in this widget rather
                            // than in the Behavior tab. Windows only: the
                            // detector and PresentMon have no macOS twin.
                            if (HostPlatform.isWindows) {
                                GamingWidgetRows(config = config, onUpdate = onUpdate)
                            }
                        }
                    }
                }
            }
        }
        item(key = "agents") {
            TabEntrance(index = 5) {
                WidgetAccordion(
                    icon = AppIcons.Bot,
                    title = stringResource(Res.string.ai_agents_title),
                    enabled = config.widgets.showAiAgents,
                    onToggleEnabled = { enabled ->
                        onUpdate { it.copy(widgets = it.widgets.copy(showAiAgents = enabled)) }
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.ai_agents_desc),
                            style = AppTypography.bodySmall,
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                        AiAgentSettingsContent(config = config, onUpdate = onUpdate)
                    }
                }
            }
        }

    }
}

/** One System-page element switch in the System accordion. */
@Composable
private fun SystemElementRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    BehaviorSwitchRow(
        icon = icon,
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange
    )
}

@Composable
private fun GamingWidgetRows(
    config: NotchConfig,
    onUpdate: ((NotchConfig) -> NotchConfig) -> Unit
) {
    SettingsDivider()

    BehaviorSwitchRow(
        icon = AppIcons.SportsEsports,
        title = stringResource(Res.string.game_hud_toggle_title),
        subtitle = stringResource(Res.string.game_hud_toggle_hint),
        checked = config.widgets.showGameHud,
        onCheckedChange = { checked ->
            onUpdate { it.copy(widgets = it.widgets.copy(showGameHud = checked)) }
        }
    )

    // The one thing the HUD cannot do belongs directly under its switch: a
    // true exclusive-fullscreen swap chain bypasses DWM, so no ordinary window
    // can draw over it. Kept inside the accordion with the switch it qualifies.
    Text(
        text = stringResource(Res.string.game_hud_fullscreen_note),
        style = AppTypography.bodySmall,
        color = TextMuted,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        // Aligned with the switch titles above (see SwitchTitleIndent).
        modifier = Modifier.padding(start = SwitchTitleIndent, end = 8.dp)
    )

    if (config.widgets.showGameHud) {
        GameMetricRow(config = config, onUpdate = onUpdate)
    }

    SettingsDivider()

    BehaviorSwitchRow(
        icon = AppIcons.Visibility,
        title = stringResource(Res.string.game_transparent_title),
        subtitle = stringResource(Res.string.game_transparent_hint),
        checked = config.transparentInGame,
        onCheckedChange = { checked ->
            onUpdate { it.copy(transparentInGame = checked) }
        }
    )
}

@Composable
private fun GameMetricRow(config: NotchConfig, onUpdate: ((NotchConfig) -> NotchConfig) -> Unit) {
    val metrics = config.widgets.gameMetrics
    val setMetric: ((GameMetrics) -> GameMetrics) -> Unit = { update ->
        onUpdate {
            it.copy(widgets = it.widgets.copy(gameMetrics = update(it.widgets.gameMetrics)))
        }
    }

    Text(
        text = stringResource(Res.string.game_metrics_title),
        style = AppTypography.labelSmall,
        color = TextMuted,
        fontSize = 10.5.sp,
        modifier = Modifier.padding(start = SwitchTitleIndent, end = 8.dp)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 41.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GameMetricChip(stringResource(Res.string.game_hud_fps), metrics.fps) { on ->
            setMetric { it.copy(fps = on) }
        }
        GameMetricChip(stringResource(Res.string.game_hud_cpu), metrics.cpu) { on ->
            setMetric { it.copy(cpu = on) }
        }
        GameMetricChip(stringResource(Res.string.game_hud_gpu), metrics.gpu) { on ->
            setMetric { it.copy(gpu = on) }
        }
        GameMetricChip(stringResource(Res.string.game_hud_ping), metrics.ping) { on ->
            setMetric { it.copy(ping = on) }
        }
        GameMetricChip(stringResource(Res.string.game_hud_net), metrics.net) { on ->
            setMetric { it.copy(net = on) }
        }
    }
}

/**
 * One metric in the HUD's per-cell switch row: a compact chip that reads as a
 * checkbox (selected = accent fill and border), so five of them fit on one line
 * instead of five full switch rows.
 */
@Composable
private fun GameMetricChip(label: String, selected: Boolean, onToggle: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) AccentSolid.copy(alpha = 0.18f) else SettingsElevated)
            .border(
                1.dp,
                if (selected) AccentSolid.copy(alpha = 0.85f) else SettingsBorder,
                RoundedCornerShape(8.dp)
            )
            .toggleable(
                value = selected,
                onValueChange = onToggle,
                role = Role.Checkbox,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = if (selected) TextPrimary else TextMuted
        )
    }
}

@Composable
internal fun NowPlayingStatus(
    config: NotchConfig,
    media: MediaController
) {
    val liveSession by media.session.collectAsState()
    // Local copy so the smart cast below compiles (delegated state can't).
    val session = liveSession
    val live = isMusicLive(config, session)
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SettingsElevated)
            .border(1.dp, SettingsBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Solid green dot with a soft outer ring when live, flat grey otherwise.
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (live) AccentGreen else TextMuted.copy(alpha = 0.4f))
                .then(
                    if (live) Modifier.border(
                        2.dp,
                        AccentGreen.copy(alpha = 0.25f),
                        CircleShape
                    ) else Modifier
                )
        )
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = if (live && session != null) {
                stringResource(Res.string.widget_now_playing, session.title, session.artist.ifBlank { stringResource(Res.string.widget_unknown_artist) })
            } else {
                stringResource(Res.string.widget_no_session)
            },
            style = AppTypography.bodySmall,
            color = if (live) TextPrimary else TextSecondary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}


