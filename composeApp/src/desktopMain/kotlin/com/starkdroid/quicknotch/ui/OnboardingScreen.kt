@file:Suppress("TooManyFunctions")

package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.calendar.GoogleCalendar
import com.starkdroid.quicknotch.datasource.AiAgentKind
import com.starkdroid.quicknotch.datasource.AiAgentSnapshot
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.datasource.InstalledAppsScanner
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.notification_grant_button
import com.starkdroid.quicknotch.generated.resources.notification_grant_hint
import com.starkdroid.quicknotch.generated.resources.onboarding_agents_subtitle
import com.starkdroid.quicknotch.generated.resources.onboarding_agents_title
import com.starkdroid.quicknotch.generated.resources.onboarding_apps_title
import com.starkdroid.quicknotch.generated.resources.onboarding_back
import com.starkdroid.quicknotch.generated.resources.onboarding_calendar_note_mac
import com.starkdroid.quicknotch.generated.resources.onboarding_calendar_note_windows
import com.starkdroid.quicknotch.generated.resources.onboarding_calendar_title
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_agents
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_day
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_dock
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_done
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_glance
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_machine
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_music
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_permission
import com.starkdroid.quicknotch.generated.resources.onboarding_chapter_yours
import com.starkdroid.quicknotch.generated.resources.onboarding_continue
import com.starkdroid.quicknotch.generated.resources.onboarding_done_subtitle
import com.starkdroid.quicknotch.generated.resources.onboarding_glance_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_glance_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_glance_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_dock_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_dock_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_dock_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_media_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_media_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_media_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_agents_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_agents_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_agents_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_day_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_day_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_day_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_system_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_system_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_system_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_style_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_style_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_style_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_permission_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_permission_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_permission_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_done_h1
import com.starkdroid.quicknotch.generated.resources.onboarding_done_h2
import com.starkdroid.quicknotch.generated.resources.onboarding_done_h3
import com.starkdroid.quicknotch.generated.resources.onboarding_done_title
import com.starkdroid.quicknotch.generated.resources.onboarding_finish
import com.starkdroid.quicknotch.generated.resources.onboarding_media_title
import com.starkdroid.quicknotch.generated.resources.onboarding_permissions_granted
import com.starkdroid.quicknotch.generated.resources.onboarding_permissions_note
import com.starkdroid.quicknotch.generated.resources.onboarding_permissions_subtitle
import com.starkdroid.quicknotch.generated.resources.onboarding_permissions_title
import com.starkdroid.quicknotch.generated.resources.onboarding_skip
import com.starkdroid.quicknotch.generated.resources.onboarding_step_of
import com.starkdroid.quicknotch.generated.resources.onboarding_style_title
import com.starkdroid.quicknotch.generated.resources.onboarding_system_subtitle_windows
import com.starkdroid.quicknotch.generated.resources.onboarding_system_title
import com.starkdroid.quicknotch.generated.resources.onboarding_theme_to_dark
import com.starkdroid.quicknotch.generated.resources.onboarding_theme_to_light
import com.starkdroid.quicknotch.generated.resources.onboarding_welcome_subtitle
import com.starkdroid.quicknotch.generated.resources.onboarding_welcome_title
import com.starkdroid.quicknotch.media.IslandNotice
import com.starkdroid.quicknotch.media.NotificationCount
import com.starkdroid.quicknotch.model.AppItem
import com.starkdroid.quicknotch.model.FavoritesRepository
import com.starkdroid.quicknotch.model.NotchStyle
import com.starkdroid.quicknotch.model.NotchSurface
import com.starkdroid.quicknotch.theme.AccentLive
import com.starkdroid.quicknotch.theme.AccentSolid
import com.starkdroid.quicknotch.theme.AppTypography
import com.starkdroid.quicknotch.theme.HardShadow
import com.starkdroid.quicknotch.theme.MonoFontFamily
import com.starkdroid.quicknotch.theme.OnDarkMuted
import com.starkdroid.quicknotch.theme.OnDarkPrimary
import com.starkdroid.quicknotch.theme.OnDarkSecondary
import com.starkdroid.quicknotch.theme.SettingsBg
import com.starkdroid.quicknotch.theme.SettingsBorder
import com.starkdroid.quicknotch.theme.SettingsBorderStrong
import com.starkdroid.quicknotch.theme.SettingsCard
import com.starkdroid.quicknotch.theme.SettingsCardHover
import com.starkdroid.quicknotch.theme.SettingsSelected
import com.starkdroid.quicknotch.theme.TextMuted
import com.starkdroid.quicknotch.theme.TextPrimary
import com.starkdroid.quicknotch.theme.TextSecondary
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class OnboardingStep(val index: Int) {
    Welcome(0),
    Dock(1),
    Media(2),
    Agents(3),
    Day(4),
    System(5),
    Style(6),
    Permissions(7),
    Finish(8)
}

private fun onboardingSteps(): List<OnboardingStep> =
    if (HostPlatform.isMac) {
        OnboardingStep.entries.toList()
    } else {
        OnboardingStep.entries.filter { it != OnboardingStep.Permissions }
    }

private val DemoClaude = AiAgentSnapshot(
    id = "demo-claude",
    name = "Claude Code",
    kind = AiAgentKind.CLAUDE_CODE,
    running = true,
    working = true,
    limitUsedPercent = 42
)

private val DemoCodex = AiAgentSnapshot(
    id = "demo-codex",
    name = "Codex",
    kind = AiAgentKind.CODEX,
    running = true,
    working = false,
    limitUsedPercent = 18
)

private val SampleNotice = IslandNotice(
    id = -1L,
    appLabel = "Messages",
    title = "Maya",
    body = "See you at 7 tonight"
)

private val SunAmber = Color(0xFFFBBF24)


@Composable
internal fun OnboardingScreen(
    repository: FavoritesRepository
) {
    val config by repository.config.collectAsState()
    val favorites by repository.favorites.collectAsState()
    val notificationCount by NotificationCount.count.collectAsState()
    val needsNotificationPermission = HostPlatform.isMac && notificationCount == null
    val steps = remember { onboardingSteps() }
    var step by remember { mutableStateOf(OnboardingStep.Welcome) }

    fun finish() {
        repository.updateConfig { it.copy(onboardingDone = true) }
    }

    fun advance() {
        val next = steps.getOrNull(steps.indexOf(step) + 1)
        if (next != null) step = next
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SettingsBg)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingProgress(current = step, steps = steps)
        Spacer(modifier = Modifier.height(18.dp))
        StagePanel(
            step = step,
            style = config.style,
            surface = config.surface,
            favorites = favorites
        )
        Spacer(modifier = Modifier.height(20.dp))
        StepCopy(
            step = step,
            steps = steps,
            repository = repository,
            needsNotificationPermission = needsNotificationPermission,
            modifier = Modifier
                .weight(1f, fill = true)
                .fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        OnboardingButtons(
            step = step,
            steps = steps,
            onBack = {
                val prev = steps.getOrNull(steps.indexOf(step) - 1)
                if (prev != null) step = prev
            },
            onSkip = { finish() },
            onContinue = {
                if (step == OnboardingStep.Finish) finish() else advance()
            }
        )
    }
    ThemeToggleChip(
        isDark = config.themeDark,
        onClick = { repository.updateConfig { it.copy(themeDark = !config.themeDark) } },
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 14.dp, end = 20.dp)
    )
    }
}

@Composable
private fun ThemeToggleChip(isDark: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SettingsCard)
            .border(1.5.dp, SettingsBorderStrong, RoundedCornerShape(8.dp))
            .plainClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isDark) AppIcons.WbSunny else AppIcons.Moon,
                contentDescription = null,
                tint = AccentSolid,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(
                    if (isDark) Res.string.onboarding_theme_to_light
                    else Res.string.onboarding_theme_to_dark
                ),
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OnboardingProgress(current: OnboardingStep, steps: List<OnboardingStep>) {
    Row(
        modifier = Modifier.width(460.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEach { step ->
            val filled = step.index <= current.index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (filled) AccentSolid else SettingsBorder)
            )
        }
    }
}

@Composable
private fun StagePanel(
    step: OnboardingStep,
    style: NotchStyle,
    surface: NotchSurface,
    favorites: List<AppItem>
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(HardShadow)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SettingsCard)
                .border(1.5.dp, SettingsBorderStrong, RoundedCornerShape(20.dp))
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(60.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                StageIsland(
                    step = step,
                    style = style,
                    surface = surface,
                    favorites = favorites
                )
            }
        }
    }
}

@Composable
private fun StageIsland(
    step: OnboardingStep,
    style: NotchStyle,
    surface: NotchSurface,
    favorites: List<AppItem>
) {
    val islandWidth by animateDpAsState(
        targetValue = islandWidthFor(step, favorites.size),
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f),
        label = "onboarding-island-width"
    )
    val islandHeight by animateDpAsState(
        targetValue = islandHeightFor(step, style),
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f),
        label = "onboarding-island-height"
    )
    val expanded = step == OnboardingStep.Dock
    val shape = notchShape(expanded = expanded, style = style)
    Box(
        modifier = Modifier
            .width(islandWidth)
            .height(islandHeight)
            .clip(shape)
            .islandSurface(surface),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(160)) },
            label = "onboarding-stage-content",
            contentKey = { it }
        ) { stepForContent ->
            val ringsRevealed = transition.currentState == transition.targetState
            CompositionLocalProvider(LocalLevelRingRevealed provides ringsRevealed) {
                PreviewContent(
                    step = stepForContent,
                    style = style,
                    surface = surface,
                    favorites = favorites
                )
            }
        }
    }
}

private fun islandWidthFor(step: OnboardingStep, pinnedCount: Int): Dp = when (step) {
    OnboardingStep.Welcome -> 264.dp
    OnboardingStep.Dock -> (DockLayout.ContentPadding * 2 +
        DockLayout.iconSlot(30.dp) * pinnedCount.coerceIn(1, 6)).coerceAtLeast(160.dp)
    OnboardingStep.Media -> 248.dp
    OnboardingStep.Agents -> 196.dp
    OnboardingStep.Day -> 274.dp
    OnboardingStep.System -> 220.dp
    OnboardingStep.Style -> 176.dp
    OnboardingStep.Permissions -> 236.dp
    OnboardingStep.Finish -> 264.dp
}

private fun islandHeightFor(step: OnboardingStep, style: NotchStyle): Dp = when (step) {
    OnboardingStep.Dock -> 56.dp
    OnboardingStep.Media -> 42.dp
    OnboardingStep.Agents -> 50.dp
    OnboardingStep.Day -> 46.dp
    OnboardingStep.System -> 50.dp
    OnboardingStep.Style -> if (style == NotchStyle.DRAG_HANDLE) {
        DockLayout.DragHandleHeightDp.dp
    } else {
        34.dp
    }
    OnboardingStep.Permissions -> 32.dp
    OnboardingStep.Finish -> 50.dp
    OnboardingStep.Welcome -> 34.dp
}

@Composable
private fun PreviewContent(
    step: OnboardingStep,
    style: NotchStyle,
    surface: NotchSurface,
    favorites: List<AppItem>
) {
    when (step) {
        OnboardingStep.Welcome -> QuickViewSample()
        OnboardingStep.Dock -> OnboardingDockRow(favorites = favorites.take(6))
        OnboardingStep.Media -> MediaSample()
        OnboardingStep.Agents -> AgentsSample()
        OnboardingStep.Day -> DaySample()
        OnboardingStep.System -> SystemSample()
        OnboardingStep.Style -> StyleIslandContent(style = style, surface = surface)
        OnboardingStep.Permissions -> IslandNoticeBanner(
            notice = SampleNotice,
            surface = surface
        )
        OnboardingStep.Finish -> FinishSample(favorites = favorites)
    }
}

@Composable
private fun QuickViewSample() {
    val time = remember {
        DateTimeFormatter.ofPattern("h:mm").format(LocalTime.now())
    }
    val dateLine = remember {
        DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)
            .format(LocalDate.now()).uppercase()
    }
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = time,
                style = QuickViewClockTimeStyle,
                color = OnDarkPrimary,
                maxLines = 1
            )
            Text(
                text = dateLine,
                style = QuickViewClockDateStyle,
                color = OnDarkMuted,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = AppIcons.WbSunny,
            contentDescription = null,
            tint = SunAmber,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "23°",
            style = AppTypography.labelMedium,
            color = OnDarkSecondary
        )
        SampleBatteryRing(level = 76)
        SampleBell()
    }
}

@Composable
private fun SampleBatteryRing(level: Int) {
    LevelRing(
        level = level,
        icon = AppIcons.BatteryMedium,
        contentDescription = "Battery",
        modifier = Modifier.size(21.dp),
        tint = OnDarkPrimary,
        ringColor = OnDarkPrimary
    )
}

@Composable
private fun SampleBell() {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            imageVector = AppIcons.Bell,
            contentDescription = null,
            tint = OnDarkSecondary,
            modifier = Modifier.size(15.dp)
        )
        CountBadge(
            count = 3,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp)
        )
    }
}

@Composable
private fun OnboardingDockRow(favorites: List<AppItem>) {
    Row(
        modifier = Modifier.padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (favorites.isEmpty()) {
            Text(
                text = "· · ·",
                style = AppTypography.titleMedium,
                color = TextMuted
            )
        }
        favorites.forEach { app ->
            val bitmap = rememberAppIcon(app)
            if (bitmap != null) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = app.name,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.Medium,
                        modifier = Modifier.size(30.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(TextMuted.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                )
            }
        }
    }
}

@Composable
private fun MediaSample() {
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VinylDisc(art = null, playing = true, size = 34.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Midnight Drive",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = OnDarkPrimary,
                maxLines = 1
            )
            Text(
                text = "The Night Signals",
                style = AppTypography.bodySmall,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = OnDarkMuted,
                maxLines = 1
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { index -> MiniWaveBar(index = index) }
        }
    }
}

@Composable
private fun MiniWaveBar(index: Int) {
    val transition = rememberInfiniteTransition(label = "waveBar$index")
    val fraction by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 520 + index * 130,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveBarFraction$index"
    )
    Box(
        modifier = Modifier
            .width(3.dp)
            .height((6f + 10f * fraction).dp)
            .clip(RoundedCornerShape(1.5.dp))
            .background(AccentLive)
    )
}

@Composable
private fun AgentsSample() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AgentSampleCell(snapshot = DemoClaude, label = "Claude Code")
        AgentSampleCell(snapshot = DemoCodex, label = "Codex")
    }
}

@Composable
private fun AgentSampleCell(snapshot: AiAgentSnapshot, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AgentLevelRing(snap = snapshot, modifier = Modifier.size(34.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            fontSize = 8.sp,
            lineHeight = 10.sp,
            letterSpacing = 0.08.sp,
            color = OnDarkMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun DaySample() {
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TodayBlock()
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(28.dp)
                .background(Color.White.copy(alpha = 0.14f))
        )
        DayTile(label = "16 Dec", count = 2)
        DayTile(label = "18 Dec", count = 1)
        DayTile(label = "19 Dec", count = 3)
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = AppIcons.WbSunny,
            contentDescription = null,
            tint = SunAmber,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "23°",
            style = AppTypography.labelMedium,
            color = OnDarkSecondary
        )
    }
}

@Composable
private fun TodayBlock() {
    val today = remember { LocalDate.now() }
    val weekday = remember(today) {
        DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH).format(today).uppercase()
    }
    val month = remember(today) {
        DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH).format(today).uppercase()
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = today.dayOfMonth.toString(),
            style = AppTypography.headlineSmall,
            fontSize = 21.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AccentLive
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = weekday,
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.1.sp,
                color = OnDarkPrimary,
                maxLines = 1
            )
            Text(
                text = month,
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.1.sp,
                color = OnDarkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DayTile(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = AppTypography.bodySmall,
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = OnDarkPrimary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(3.dp))
        CountBadge(count = count)
    }
}

@Composable
private fun SystemSample() {
    val levels = listOf(34, 12, 61, 26)
    val icons = listOf(AppIcons.Cpu, AppIcons.Gpu, AppIcons.Memory, AppIcons.Download)
    val labels = listOf("CPU", "GPU", "MEM", "NET")
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icons.forEachIndexed { index, icon ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LevelRing(
                    level = levels[index],
                    icon = icon,
                    contentDescription = labels[index],
                    modifier = Modifier.size(33.dp),
                    tint = OnDarkPrimary,
                    ringColor = OnDarkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = labels[index],
                    fontFamily = MonoFontFamily,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    letterSpacing = 0.1.sp,
                    color = OnDarkMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StyleIslandContent(style: NotchStyle, surface: NotchSurface) {
    if (style == NotchStyle.DRAG_HANDLE) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 4.dp)
                .clip(CircleShape)
                .background(handleTint(surface))
        )
        return
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "9:41",
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = OnDarkPrimary
        )
        CalendarDayIndicator(count = 2)
    }
}

@Composable
private fun FinishSample(favorites: List<AppItem>) {
    var phase by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1600)
            phase = (phase + 1) % 5
        }
    }
    AnimatedContent(
        targetState = phase,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        label = "onboarding-finish-cycle"
    ) { current ->
        when (current) {
            0 -> QuickViewSample()
            1 -> OnboardingDockRow(favorites = favorites.take(6))
            2 -> MediaSample()
            3 -> AgentsSample()
            else -> DaySample()
        }
    }
}

@Composable
private fun StepCopy(
    step: OnboardingStep,
    steps: List<OnboardingStep>,
    repository: FavoritesRepository,
    needsNotificationPermission: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = step,
        transitionSpec = {
            val forward = targetState.index > initialState.index
            if (forward) {
                (slideInHorizontally(tween(360)) { it / 3 } + fadeIn(tween(360))) togetherWith
                    (slideOutHorizontally(tween(280)) { -it / 3 } + fadeOut(tween(200)))
            } else {
                (slideInHorizontally(tween(360)) { -it / 3 } + fadeIn(tween(360))) togetherWith
                    (slideOutHorizontally(tween(280)) { it / 3 } + fadeOut(tween(200)))
            }
        },
        label = "onboarding-copy",
        modifier = modifier
    ) { stepForCopy ->
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (stepForCopy == OnboardingStep.Dock) {
                Arrangement.Top
            } else {
                Arrangement.Center
            }
        ) {
            StepHeader(step = stepForCopy, position = steps.indexOf(stepForCopy) + 1)
            Spacer(modifier = Modifier.height(14.dp))
            StepHighlights(step = stepForCopy)
            Spacer(modifier = Modifier.height(16.dp))
            StepInteractiveContent(
                step = stepForCopy,
                repository = repository,
                needsNotificationPermission = needsNotificationPermission
            )
        }
    }
}

@Composable
private fun ColumnScope.StepHeader(step: OnboardingStep, position: Int) {
    Text(
        text = chapterLine(step, position),
        fontFamily = MonoFontFamily,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.18.sp,
        color = AccentSolid
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stepTitle(step),
        style = AppTypography.headlineSmall,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        textAlign = TextAlign.Center
    )
    stepSubtitle(step)?.let { subtitle ->
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = AppTypography.bodySmall,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun ColumnScope.StepInteractiveContent(
    step: OnboardingStep,
    repository: FavoritesRepository,
    needsNotificationPermission: Boolean
) {
    val config by repository.config.collectAsState()
    val calendarState by GoogleCalendar.state.collectAsState()
    val calendarRefreshing by GoogleCalendar.refreshing.collectAsState()
    LaunchedEffect(step) {
        if (step == OnboardingStep.Permissions) NotificationCount.poke()
    }
    when (step) {
        OnboardingStep.Dock -> DockStepContent(
            repository = repository,
            modifier = Modifier.weight(1f, fill = true).fillMaxWidth()
        )
        OnboardingStep.Day -> DayConnectCard(
            state = calendarState,
            refreshing = calendarRefreshing
        )
        OnboardingStep.Style -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            StyleCards(
                selected = config.style,
                onSelect = { style ->
                    repository.updateConfig { it.copy(style = style) }
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
            SurfaceChips(
                selected = config.surface,
                onSelect = { selected ->
                    repository.updateConfig { it.copy(surface = selected) }
                }
            )
        }
        OnboardingStep.Permissions -> PermissionsCard(needs = needsNotificationPermission)
        else -> Unit
    }
}

@Composable
private fun DockStepContent(repository: FavoritesRepository, modifier: Modifier = Modifier) {
    val favorites by repository.favorites.collectAsState()
    var scannedApps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        if (scannedApps.isEmpty()) {
            isScanning = true
            scannedApps = InstalledAppsScanner.scanAllInstalledApps()
            isScanning = false
        }
    }
    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = 0.82f
                scaleY = 0.82f
                transformOrigin = TransformOrigin(0.5f, 0f)
            }
        ) {
            PinnedAppsTab(
                favorites = favorites,
                scannedApps = scannedApps,
                searchQuery = searchQuery,
                isScanning = isScanning,
                onSearchQueryChange = { searchQuery = it },
                onAddFavorite = repository::addFavorite,
                onRemoveFavorite = repository::removeFavorite,
                onMove = repository::reorderFavorites,
                onResetDefaults = {},
                fixedHeight = false
            )
        }
    }
}


@Composable
private fun StepHighlights(step: OnboardingStep) {
    val items = highlightStrings(step)
    Column(
        modifier = Modifier.width(430.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    tint = AccentSolid,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = item,
                    style = AppTypography.bodySmall,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun highlightStrings(step: OnboardingStep): List<String> = when (step) {
    OnboardingStep.Welcome -> listOf(
        stringResource(Res.string.onboarding_glance_h1),
        stringResource(Res.string.onboarding_glance_h2),
        stringResource(Res.string.onboarding_glance_h3)
    )
    OnboardingStep.Dock -> listOf(
        stringResource(Res.string.onboarding_dock_h1),
        stringResource(Res.string.onboarding_dock_h2),
        stringResource(Res.string.onboarding_dock_h3)
    )
    OnboardingStep.Media -> listOf(
        stringResource(Res.string.onboarding_media_h1),
        stringResource(Res.string.onboarding_media_h2),
        stringResource(Res.string.onboarding_media_h3)
    )
    OnboardingStep.Agents -> listOf(
        stringResource(Res.string.onboarding_agents_h1),
        stringResource(Res.string.onboarding_agents_h2),
        stringResource(Res.string.onboarding_agents_h3)
    )
    OnboardingStep.Day -> listOf(
        stringResource(Res.string.onboarding_day_h1),
        stringResource(Res.string.onboarding_day_h2),
        stringResource(Res.string.onboarding_day_h3)
    )
    OnboardingStep.System -> listOf(
        stringResource(Res.string.onboarding_system_h1),
        stringResource(Res.string.onboarding_system_h2),
        stringResource(Res.string.onboarding_system_h3)
    )
    OnboardingStep.Style -> listOf(
        stringResource(Res.string.onboarding_style_h1),
        stringResource(Res.string.onboarding_style_h2),
        stringResource(Res.string.onboarding_style_h3)
    )
    OnboardingStep.Permissions -> listOf(
        stringResource(Res.string.onboarding_permission_h1),
        stringResource(Res.string.onboarding_permission_h2),
        stringResource(Res.string.onboarding_permission_h3)
    )
    OnboardingStep.Finish -> listOf(
        stringResource(Res.string.onboarding_done_h1),
        stringResource(Res.string.onboarding_done_h2),
        stringResource(Res.string.onboarding_done_h3)
    )
}

@Composable
private fun chapterLine(step: OnboardingStep, position: Int): String {
    val label = stringResource(
        when (step) {
            OnboardingStep.Welcome -> Res.string.onboarding_chapter_glance
            OnboardingStep.Dock -> Res.string.onboarding_chapter_dock
            OnboardingStep.Media -> Res.string.onboarding_chapter_music
            OnboardingStep.Agents -> Res.string.onboarding_chapter_agents
            OnboardingStep.Day -> Res.string.onboarding_chapter_day
            OnboardingStep.System -> Res.string.onboarding_chapter_machine
            OnboardingStep.Style -> Res.string.onboarding_chapter_yours
            OnboardingStep.Permissions -> Res.string.onboarding_chapter_permission
            OnboardingStep.Finish -> Res.string.onboarding_chapter_done
        }
    )
    return "%02d · %s".format(position, label.uppercase())
}

@Composable
private fun stepTitle(step: OnboardingStep): String = stringResource(
    when (step) {
        OnboardingStep.Welcome -> Res.string.onboarding_welcome_title
        OnboardingStep.Dock -> Res.string.onboarding_apps_title
        OnboardingStep.Media -> Res.string.onboarding_media_title
        OnboardingStep.Agents -> Res.string.onboarding_agents_title
        OnboardingStep.Day -> Res.string.onboarding_calendar_title
        OnboardingStep.System -> Res.string.onboarding_system_title
        OnboardingStep.Style -> Res.string.onboarding_style_title
        OnboardingStep.Permissions -> Res.string.onboarding_permissions_title
        OnboardingStep.Finish -> Res.string.onboarding_done_title
    }
)

@Composable
private fun stepSubtitle(step: OnboardingStep): String? = when (step) {
    OnboardingStep.Welcome -> stringResource(Res.string.onboarding_welcome_subtitle)
    OnboardingStep.Agents -> stringResource(Res.string.onboarding_agents_subtitle)
    OnboardingStep.System -> if (HostPlatform.isMac) {
        null
    } else {
        stringResource(Res.string.onboarding_system_subtitle_windows)
    }
    OnboardingStep.Permissions -> stringResource(Res.string.onboarding_permissions_subtitle)
    OnboardingStep.Finish -> stringResource(Res.string.onboarding_done_subtitle)
    else -> null
}

@Composable
private fun DayConnectCard(
    state: com.starkdroid.quicknotch.calendar.CalendarState,
    refreshing: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(520.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SettingsCard)
                .border(1.5.dp, SettingsBorderStrong, RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {
            CalendarConnectRow(
                state = state,
                refreshing = refreshing,
                onConnect = GoogleCalendar::connect,
                onCancel = GoogleCalendar::cancelConnect,
                onDisconnect = GoogleCalendar::disconnect,
                onRefresh = GoogleCalendar::refresh
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(
                if (HostPlatform.isMac) Res.string.onboarding_calendar_note_mac
                else Res.string.onboarding_calendar_note_windows
            ),
            style = AppTypography.bodySmall,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PermissionsCard(needs: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(520.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SettingsCard)
                .border(1.5.dp, SettingsBorderStrong, RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {
            if (needs) {
                NotificationGrantRow(
                    hint = stringResource(Res.string.notification_grant_hint),
                    button = stringResource(Res.string.notification_grant_button),
                    onGrant = { NotificationCount.openPermissionSettings() }
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        tint = AccentSolid,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(Res.string.onboarding_permissions_granted),
                        style = AppTypography.bodySmall,
                        fontSize = 12.5.sp,
                        color = TextPrimary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.onboarding_permissions_note),
            style = AppTypography.bodySmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun SurfaceChips(selected: NotchSurface, onSelect: (NotchSurface) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NotchSurface.entries.forEach { surface ->
            val isSelected = surface == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) SettingsSelected else SettingsCard)
                    .border(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) AccentSolid.copy(alpha = 0.7f) else SettingsBorder,
                        RoundedCornerShape(10.dp)
                    )
                    .plainClickable(onClick = { onSelect(surface) })
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surface.label(),
                    style = AppTypography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) TextPrimary else TextSecondary
                )
            }
        }
    }
}

@Composable
private fun StyleCards(
    selected: NotchStyle,
    onSelect: (NotchStyle) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NotchStyle.entries.forEachIndexed { index, style ->
            val isSelected = style == selected
            TabEntrance(index = index) {
                val hoverPress = rememberHoverPressState()
                val hovered = hoverPress.hovered
                val pressed = hoverPress.pressed
                val scale = hoverPressScale(hoverPress, pressedScale = 0.97f)
                val lift by animateDpAsState(
                    targetValue = if (hovered && !pressed) (-2).dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
                    label = "styleCardLift"
                )
                Column(
                    modifier = Modifier
                        .width(188.dp)
                        .offset(y = lift)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) SettingsSelected else SettingsCard)
                        .border(
                            if (isSelected) 1.5.dp else 1.dp,
                            when {
                                isSelected -> AccentSolid.copy(alpha = 0.7f)
                                hovered -> SettingsBorderStrong
                                else -> SettingsBorder
                            },
                            RoundedCornerShape(16.dp)
                        )
                        .trackHoverPress(hoverPress)
                        .plainClickable(onClick = { onSelect(style) })
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.height(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (style == NotchStyle.DRAG_HANDLE) {
                            Box(
                                modifier = Modifier
                                    .width(150.dp)
                                    .height(DockLayout.DragHandleHeightDp.dp)
                                    .clip(notchShape(expanded = false, style = style))
                                    .islandSurface(NotchSurface.SOLID),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 36.dp, height = 4.dp)
                                        .clip(CircleShape)
                                        .background(handleTint(NotchSurface.SOLID))
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(150.dp)
                                    .height(30.dp)
                                    .clip(notchShape(expanded = false, style = style))
                                    .islandSurface(NotchSurface.SOLID),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "9:41",
                                        style = AppTypography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OnDarkPrimary
                                    )
                                    CalendarDayIndicator(count = 2)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = style.label(),
                        style = AppTypography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) TextPrimary else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingButtons(
    step: OnboardingStep,
    steps: List<OnboardingStep>,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (step != steps.first()) {
            val backHover = rememberHoverPressState()
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (backHover.hovered) SettingsCardHover else Color.Transparent)
                    .trackHoverPress(backHover)
                    .plainClickable(onClick = onBack)
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = AppIcons.ArrowBack,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(Res.string.onboarding_back),
                        style = AppTypography.labelLarge,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = stringResource(
                Res.string.onboarding_step_of,
                (steps.indexOf(step) + 1).toString(),
                steps.size.toString()
            ),
            style = AppTypography.labelSmall,
            fontFamily = MonoFontFamily,
            color = TextMuted
        )
        Spacer(modifier = Modifier.weight(1f))
        GhostButton(
            text = stringResource(Res.string.onboarding_skip),
            onClick = onSkip
        )
        Spacer(modifier = Modifier.width(8.dp))
        PrimaryButton(
            text = stringResource(
                if (step == OnboardingStep.Finish) Res.string.onboarding_finish
                else Res.string.onboarding_continue
            ),
            onClick = onContinue
        )
    }
}
