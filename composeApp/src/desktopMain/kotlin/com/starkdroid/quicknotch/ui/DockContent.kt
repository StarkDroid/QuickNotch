package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.calendar.CalendarState
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.datasource.AppIconLoader
import com.starkdroid.quicknotch.datasource.AppLauncher
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.music_mute
import com.starkdroid.quicknotch.generated.resources.music_unmute
import com.starkdroid.quicknotch.media.AudioDeviceBattery
import com.starkdroid.quicknotch.media.MediaController
import com.starkdroid.quicknotch.media.MediaSession
import com.starkdroid.quicknotch.media.PlaybackState
import com.starkdroid.quicknotch.media.SystemVolume
import com.starkdroid.quicknotch.model.AppItem

import com.starkdroid.quicknotch.model.NotchConfig
import com.starkdroid.quicknotch.system.SystemSnapshot
import com.starkdroid.quicknotch.weather.WeatherState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs


internal enum class WidgetPage { Apps, Music, Agents, Calendar, Weather, System, Notifications }

@Suppress("LongParameterList", "LongMethod", "CyclomaticComplexMethod")
@Composable
internal fun WidgetPages(
    pages: List<WidgetPage>,
    pagePosition: State<Float>,
    favorites: List<AppItem>,
    config: NotchConfig,
    iconBitmaps: Map<String, ImageBitmap>,
    session: MediaSession?,
    media: MediaController,
    battery: AudioDeviceBattery?,
    volumePercent: Int?,
    volumeMuted: Boolean?,
    density: Density,
    interactive: Boolean,
    discModifier: Modifier,
    titleModifier: Modifier,
    volumeRingModifier: Modifier,
    batteryRingModifier: Modifier,
    calendarState: CalendarState?,
    calendarRefreshing: Boolean,
    weatherState: WeatherState?,
    weatherFetching: Boolean,
    fahrenheit: Boolean,
    system: SystemSnapshot?,
    aiAgents: List<AiAgentSnapshot>,
    notice: com.starkdroid.quicknotch.media.IslandNotice? = null,
    pageSizes: Map<WidgetPage, DpSize> = emptyMap(),
    onRefreshWeather: () -> Unit,
    onOpenSystemMonitor: () -> Unit,
    onLaunch: (AppItem) -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        pages.forEachIndexed { index, page ->
            val isActive by remember(index) {
                derivedStateOf { abs(index - pagePosition.value) < 0.5f }
            }
            val shouldCompose by remember(index) {
                derivedStateOf { abs(index - pagePosition.value) < 1f }
            }
            if (!shouldCompose) return@forEachIndexed
            val pageSize = pageSizes[page]
            Box(
                modifier = Modifier
                    .then(
                        if (pageSize != null) {
                            Modifier.size(pageSize.width, pageSize.height).align(Alignment.TopCenter)
                        } else {
                            Modifier.fillMaxSize()
                        }
                    )
                    .graphicsLayer {
                        val relative = index - pagePosition.value
                        alpha = (1f - abs(relative)).coerceIn(0f, 1f)
                        translationY = 0.35f * relative * size.height
                    }
            ) {
                when (page) {
                    WidgetPage.Apps -> Dock(
                        favorites = favorites,
                        config = config,
                        iconBitmaps = iconBitmaps,
                        density = density,
                        interactive = interactive && isActive,
                        onLaunch = onLaunch
                    )
                    WidgetPage.Calendar -> CalendarNotchPage(
                        state = calendarState,
                        refreshing = calendarRefreshing,
                        interactive = interactive && isActive
                    )
                    WidgetPage.Weather -> WeatherNotchPage(
                        state = weatherState ?: WeatherState.Loading,
                        fetching = weatherFetching,
                        fahrenheit = fahrenheit,
                        interactive = interactive && isActive,
                        onRefresh = onRefreshWeather
                    )
                    WidgetPage.System -> SystemNotchPage(
                        system, interactive && isActive, onOpenSystemMonitor,
                        visibility = SystemTileVisibility(config.widgets)
                    )
                    WidgetPage.Agents -> AiAgentsPage(
                        snapshots = aiAgents
                    )
                    WidgetPage.Notifications -> notice?.let { IslandNoticePreviewPage(it) }
                    WidgetPage.Music -> if (session != null) {
                        MusicContent(
                            session = session,
                            media = media,
                            battery = battery,
                            volumePercent = volumePercent,
                            volumeMuted = volumeMuted,
                            interactive = interactive && isActive,
                            discModifier = discModifier,
                            titleModifier = titleModifier,
                            volumeRingModifier = volumeRingModifier,
                            batteryRingModifier = batteryRingModifier
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MusicContent(
    session: MediaSession,
    media: MediaController,
    battery: AudioDeviceBattery?,
    volumePercent: Int?,
    volumeMuted: Boolean?,
    interactive: Boolean,
    discModifier: Modifier,
    titleModifier: Modifier,
    volumeRingModifier: Modifier,
    batteryRingModifier: Modifier
) {
    val playing = session.state == PlaybackState.PLAYING
    val nowMs = rememberMediaNowMs(playing)
    val duration = session.durationMs.coerceAtLeast(0L)
    val elapsed = session.displayedPositionMs(nowMs).coerceAtLeast(0L)
        .coerceAtMost(if (duration > 0L) duration else Long.MAX_VALUE)
    val subtitle = remember(session.artist, session.album) {
        listOf(session.artist, session.album)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" — ")
    }
    val accent = session.artTint ?: LiveAccent

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(
                Brush.horizontalGradient(
                    listOf(
                        accent.copy(alpha = 0.12f),
                        accent.copy(alpha = 0.04f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = discModifier.size(66.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            )
            AnimatedContent(
                targetState = session.artwork,
                transitionSpec = {
                    (slideInHorizontally(
                        initialOffsetX = { -it * 3 },
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = 130f,
                            visibilityThreshold = IntOffset.VisibilityThreshold
                        )
                    ) + scaleIn(
                        initialScale = 0.85f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 130f)
                    ) + fadeIn(tween(260, delayMillis = 120))) togetherWith (
                        slideOutHorizontally(
                            targetOffsetX = { -it * 3 },
                            animationSpec = tween(460, easing = FastOutSlowInEasing)
                        ) + scaleOut(
                            targetScale = 0.85f,
                            animationSpec = tween(460, easing = FastOutSlowInEasing)
                        ) + fadeOut(tween(240, delayMillis = 220))
                    )
                },
                label = "vinylSwap"
            ) { art ->
                VinylDisc(
                    art = art,
                    playing = playing,
                    size = 60.dp,
                    onClick = if (interactive) {
                        { AppLauncher.openMediaProvider(session.sourceId, session.source) }
                    } else {
                        null
                    }
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (playing) LiveAccent
                        else Color.White.copy(alpha = 0.30f)
                    )
                    .border(2.dp, Color(0xFF0B0D12).copy(alpha = 0.9f), CircleShape)
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(Color.White.copy(alpha = 0.09f))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = session.contentId,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 6 }) togetherWith
                            (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 8 })
                    },
                    label = "trackTextSwap"
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MarqueeText(
                            text = session.title,
                            color = Color.White.copy(alpha = 0.97f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = titleModifier
                        )
                        if (subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                color = Color.White.copy(alpha = 0.60f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TrackTimeLabel(elapsed, frameHeight = 22.dp)
                TrackProgress(
                    fraction = session.progressFraction(nowMs),
                    durationMs = duration,
                    seekable = media.supportsSeek,
                    enabled = interactive,
                    onSeek = media::seekTo,
                    modifier = Modifier.weight(1f),
                    accent = session.artTint ?: LiveAccent
                )
                TrackTimeLabel(duration, frameHeight = 22.dp)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))
            if (volumePercent != null || battery != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.055f))
                        .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (volumePercent != null) {
                        val mutedNow = volumeMuted == true
                        val muteLabel = stringResource(
                            if (mutedNow) Res.string.music_unmute else Res.string.music_mute
                        )
                        Box(
                            modifier = volumeRingModifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .then(
                                    if (interactive) {
                                        Modifier.clickable(role = Role.Button) { SystemVolume.toggleMute() }
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            VolumeLevelRing(volumePercent, mutedNow, muteLabel, Modifier.size(28.dp))
                        }
                    }
                    if (battery != null) {
                        AudioBatteryRing(battery, batteryRingModifier.size(28.dp))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            TransportControls(
                state = session.state,
                enabled = interactive,
                media = media,
                accent = accent
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}


@Composable
internal fun LoadFavoriteIcons(
    favorites: List<AppItem>,
    iconBitmaps: MutableMap<String, ImageBitmap>
) {
    LaunchedEffect(favorites) {
        favorites.forEach { app ->
            if (app.id !in iconBitmaps) {
                launch { iconBitmaps[app.id] = AppIconLoader.loadIcon(app) }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Dock(
    favorites: List<AppItem>,
    config: NotchConfig,
    iconBitmaps: Map<String, ImageBitmap>,
    density: Density,
    interactive: Boolean,
    onLaunch: (AppItem) -> Unit
) {
    val centers = remember { mutableStateMapOf<Int, Float>() }
    val pointer = remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(interactive) {
        if (!interactive) pointer.value = null
    }
    val radiusPx = with(density) { config.baseIconSizeDp.dp.toPx() * FisheyeRadiusFactor }
    val liftPx = with(density) { IconLift.toPx() }

    val closestName: State<String?> = remember(favorites, radiusPx) {
        derivedStateOf {
            val p = pointer.value ?: return@derivedStateOf null
            var bestDistance = radiusPx
            var name: String? = null
            favorites.forEachIndexed { index, app ->
                val center = centers[index] ?: return@forEachIndexed
                val distance = abs(p - center)
                if (distance < bestDistance) {
                    bestDistance = distance
                    name = app.name
                }
            }
            name
        }
    }

    val pointerModifier = if (interactive) {
        Modifier
            .onPointerEvent(PointerEventType.Move) { change ->
                pointer.value = change.changes.firstOrNull()?.position?.x
            }
            .onPointerEvent(PointerEventType.Exit) { pointer.value = null }
    } else {
        Modifier
    }

    val shimmerProgress = rememberShimmerProgress(
        active = favorites.any { iconBitmaps[it.id] == null }
    )

    val icons: @Composable () -> Unit = {
        favorites.forEachIndexed { index, app ->
            DockIcon(
                app = app,
                iconBitmap = iconBitmaps[app.id],
                center = centers[index],
                pointer = pointer,
                radiusPx = radiusPx,
                peakScale = config.dockScaleFactor,
                liftPx = liftPx,
                baseSizeDp = config.baseIconSizeDp,
                enabled = interactive,
                revealIndex = index,
                shimmerProgress = shimmerProgress,
                onPositioned = { centers[index] = it },
                onClick = { onLaunch(app) }
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 10.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (config.showTooltips) DockLabel(closestName)
        Row(
            modifier = pointerModifier,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) { icons() }
    }
}

@Suppress("LongParameterList", "LongMethod")
@Composable
private fun DockIcon(
    app: AppItem,
    iconBitmap: ImageBitmap?,
    center: Float?,
    pointer: State<Float?>,
    radiusPx: Float,
    peakScale: Float,
    liftPx: Float,
    baseSizeDp: Int,
    enabled: Boolean,
    revealIndex: Int,
    shimmerProgress: State<Float>,
    onPositioned: (Float) -> Unit,
    onClick: () -> Unit
) {
    val cachedBitmap = remember(app.id) { AppIconLoader.getCachedIcon(app.id) }
    val shownBitmap = iconBitmap ?: cachedBitmap
    val targetScale by remember(enabled, center, radiusPx, peakScale) {
        derivedStateOf {
            if (enabled) fisheyeScale(pointer.value, center, radiusPx, peakScale) else 1f
        }
    }
    val animatedScale by animateFloatAsState(targetScale, iconSpring(), label = "dockScale")
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(enabled, revealIndex) {
        if (enabled) {
            delay(revealIndex * 16L)
            revealed = true
        } else {
            revealed = false
        }
    }
    val revealScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "dockIconReveal"
    )
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .padding(DockLayout.IconPadding)
            .size(baseSizeDp.dp)
            .onGloballyPositioned { coordinates ->
                val position = coordinates.positionInParent()
                onPositioned(position.x + coordinates.size.width / 2f)
            }
            .graphicsLayer {
                scaleX = animatedScale * revealScale
                scaleY = animatedScale * revealScale
                translationY = (animatedScale - 1f) * liftPx
            }
            .clip(RoundedCornerShape(11.dp))
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = shownBitmap,
            animationSpec = tween(220),
            label = "dockIconFade"
        ) { bitmap ->
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = app.name,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                ShimmerBox(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(11.dp),
                    progress = shimmerProgress
                )
            }
        }
    }
}

@Composable
private fun DockLabel(nameState: State<String?>) {
    val labelSize = (DockLayout.ExpandedHeightDp * DockLabelFontSizeFactor).sp
    val lineHeight = (labelSize.value * 1.15f).sp
    val slotHeight = with(LocalDensity.current) { lineHeight.toDp() }
    Box(
        modifier = Modifier
            .heightIn(min = slotHeight)
            .padding(horizontal = 8.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nameState.value.orEmpty(),
            color = Color.White.copy(alpha = 0.9f),
            fontSize = labelSize,
            lineHeight = lineHeight,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
