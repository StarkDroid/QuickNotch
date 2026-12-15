package com.starkdroid.quicknotch.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.theme.AccentHover
import com.starkdroid.quicknotch.theme.AccentSolid
import com.starkdroid.quicknotch.theme.AccentSoft
import com.starkdroid.quicknotch.theme.HardShadow
import com.starkdroid.quicknotch.theme.OnAccent
import com.starkdroid.quicknotch.theme.AppTypography
import com.starkdroid.quicknotch.theme.SettingsBorder
import com.starkdroid.quicknotch.theme.SettingsBorderStrong
import com.starkdroid.quicknotch.theme.SettingsCard
import com.starkdroid.quicknotch.theme.SettingsCardHover
import com.starkdroid.quicknotch.theme.SettingsElevated
import com.starkdroid.quicknotch.theme.SettingsSelected
import com.starkdroid.quicknotch.theme.SwitchThumbOff
import com.starkdroid.quicknotch.theme.SwitchThumbOn
import com.starkdroid.quicknotch.theme.SwitchTrackOff
import com.starkdroid.quicknotch.theme.SwitchTrackOn
import com.starkdroid.quicknotch.theme.TextMuted
import com.starkdroid.quicknotch.theme.TextPrimary
import com.starkdroid.quicknotch.theme.TextSecondary

internal class HoverPressState {
    var hovered by mutableStateOf(false)
    var pressed by mutableStateOf(false)
}

@Composable
internal fun rememberHoverPressState(): HoverPressState = remember { HoverPressState() }

@OptIn(ExperimentalComposeUiApi::class)
internal fun Modifier.trackHoverPress(state: HoverPressState): Modifier = this
    .onPointerEvent(PointerEventType.Enter) { state.hovered = true }
    .onPointerEvent(PointerEventType.Exit) { state.hovered = false; state.pressed = false }
    .onPointerEvent(PointerEventType.Press) { state.pressed = true }
    .onPointerEvent(PointerEventType.Release) { state.pressed = false }

@Composable
internal fun Modifier.plainClickable(onClick: () -> Unit): Modifier = this
    .pointerHoverIcon(PointerIcon.Hand)
    .clickable(
    interactionSource = remember { MutableInteractionSource() },
    indication = null,
    onClick = onClick
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun SettingsLinkButton(label: String, onClick: () -> Unit) {
    val hoverPress = rememberHoverPressState()
    val bg by animateColorAsState(
        targetValue = if (hoverPress.hovered) SettingsCardHover else Color.Transparent,
        animationSpec = tween(120),
        label = "linkBg"
    )
    val linkColor by animateColorAsState(
        targetValue = if (hoverPress.hovered) AccentHover else AccentSolid,
        animationSpec = tween(120),
        label = "linkColor"
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .trackHoverPress(hoverPress)
            .plainClickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = linkColor,
            fontSize = 11.sp
        )
    }
}

@Composable
internal fun hoverPressScale(
    state: HoverPressState,
    hoveredScale: Float = 1f,
    pressedScale: Float = 0.96f
): Float {
    val target = if (state.pressed) pressedScale else if (state.hovered) hoveredScale else 1f
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "hoverPressScale"
    )
    return scale
}

@Composable
internal fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .drawBehind {
                val dash = 7.dp.toPx()
                drawLine(
                    color = SettingsBorderStrong.copy(alpha = 0.55f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = size.height,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash * 0.7f), 0f)
                )
            }
    )
}

@Composable
internal fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(HardShadow)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SettingsCard),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, SettingsBorderStrong),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), content = content)
        }
    }
}

@Composable
internal fun SettingsPageHeader(title: String, description: String?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = AppTypography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = TextPrimary
        )
        if (description != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = AppTypography.bodySmall,
                color = TextSecondary,
                fontSize = 12.5.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun SidebarNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val bg by animateColorAsState(
        targetValue = when {
            selected -> SettingsSelected
            hovered -> SettingsCardHover
            else -> Color.Transparent
        },
        animationSpec = tween(140),
        label = "navBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) AccentSolid.copy(alpha = 0.55f)
        else if (hovered) SettingsBorderStrong else Color.Transparent,
        animationSpec = tween(140),
        label = "navBorder"
    )
    val scale = hoverPressScale(hoverPress, pressedScale = 0.97f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(if (selected) 1.5.dp else 1.dp, border, RoundedCornerShape(10.dp))
            .trackHoverPress(hoverPress)
            .plainClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) AccentSoft else SettingsElevated)
                    .border(
                        1.dp,
                        if (selected) AccentSolid.copy(alpha = 0.4f) else SettingsBorder,
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) AccentSolid else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = AppTypography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.5.sp,
                color = if (selected) TextPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val bg by animateColorAsState(
        targetValue = if (hovered) AccentHover else AccentSolid,
        animationSpec = tween(120),
        label = "primaryBg"
    )
    val lift by animateDpAsState(
        targetValue = when {
            hoverPress.pressed -> 2.dp
            hovered -> (-1).dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 520f),
        label = "primaryLift"
    )
    val shadowOffset by animateDpAsState(
        targetValue = when {
            hoverPress.pressed -> 1.dp
            hovered -> 5.dp
            else -> 4.dp
        },
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 520f),
        label = "primaryShadow"
    )
    Box(
        modifier = modifier.graphicsLayer {
            translationX = lift.toPx()
            translationY = lift.toPx()
        }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(RoundedCornerShape(8.dp))
                .background(HardShadow)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(bg)
                .border(1.5.dp, HardShadow, RoundedCornerShape(8.dp))
                .trackHoverPress(hoverPress)
                .plainClickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = OnAccent
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val bg by animateColorAsState(
        targetValue = if (hovered) SettingsCardHover else SettingsCard,
        animationSpec = tween(120),
        label = "ghostBg"
    )
    val lift by animateDpAsState(
        targetValue = when {
            hoverPress.pressed -> 2.dp
            hovered -> (-1).dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 520f),
        label = "ghostLift"
    )
    val shadowOffset by animateDpAsState(
        targetValue = when {
            hoverPress.pressed -> 1.dp
            hovered -> 4.dp
            else -> 3.dp
        },
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 520f),
        label = "ghostShadow"
    )
    Box(
        modifier = modifier.graphicsLayer {
            translationX = lift.toPx()
            translationY = lift.toPx()
        }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(RoundedCornerShape(8.dp))
                .background(HardShadow)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(bg)
                .border(1.5.dp, SettingsBorderStrong, RoundedCornerShape(8.dp))
                .trackHoverPress(hoverPress)
                .plainClickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun <T> AppearanceDropdown(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "dropdownChevron"
    )
    val border by animateColorAsState(
        targetValue = when {
            expanded -> AccentSolid.copy(alpha = 0.6f)
            hovered -> SettingsBorderStrong
            else -> SettingsBorder
        },
        animationSpec = tween(140),
        label = "dropdownBorder"
    )
    Column(modifier = modifier) {
        Text(
            text = label,
            style = AppTypography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SettingsElevated)
                .border(if (expanded) 1.5.dp else 1.dp, border, RoundedCornerShape(10.dp))
                .trackHoverPress(hoverPress)
                .plainClickable(onClick = { expanded = true })
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = optionLabel(selected),
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = AppIcons.ExpandMore,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = chevron }
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(SettingsElevated)
            ) {
                options.forEach { option ->
                    val isSelected = option == selected
                    val rowHover = rememberHoverPressState()
                    val rowHovered = rowHover.hovered
                    val rowBg by animateColorAsState(
                        targetValue = when {
                            isSelected -> AccentSoft
                            rowHovered -> SettingsCardHover
                            else -> Color.Transparent
                        },
                        animationSpec = tween(110),
                        label = "dropdownRow"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .trackHoverPress(rowHover)
                            .plainClickable(
                                onClick = {
                                    onSelect(option)
                                    expanded = false
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = optionLabel(option),
                            style = AppTypography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) AccentSolid else TextSecondary
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = null,
                                tint = AccentSolid,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MinimalistSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = AppTypography.bodySmall, fontSize = 12.5.sp, color = TextSecondary)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SettingsElevated)
                    .border(1.dp, SettingsBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = valueLabel,
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    fontSize = 11.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        WavySlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun MinimalistSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 19.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "switchOffset"
    )
    val track by animateColorAsState(
        targetValue = if (checked) SwitchTrackOn else SwitchTrackOff,
        animationSpec = tween(180),
        label = "switchTrack"
    )
    val thumb by animateColorAsState(
        targetValue = if (checked) SwitchThumbOn else SwitchThumbOff,
        animationSpec = tween(180),
        label = "switchThumb"
    )
    val border by animateColorAsState(
        targetValue = when {
            checked -> AccentSolid.copy(alpha = 0.55f)
            hovered -> SettingsBorderStrong
            else -> SettingsBorder
        },
        animationSpec = tween(150),
        label = "switchBorder"
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(160),
        label = "switchCheck"
    )
    val scale = hoverPressScale(hoverPress, pressedScale = 0.96f)
    Box(
        modifier = modifier
            .width(36.dp)
            .height(20.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(10.dp))
            .background(track)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .trackHoverPress(hoverPress)
            .plainClickable(onClick = { onCheckedChange(!checked) }),
        contentAlignment = Alignment.CenterStart
    ) {
        MinimalistSwitchThumb(thumbOffset, thumb, checkAlpha)
    }
}

@Composable
private fun MinimalistSwitchThumb(offset: Dp, color: Color, checkAlpha: Float) {
    Box(
        modifier = Modifier
            .offset(x = offset)
            .size(14.dp)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        if (checkAlpha > 0.01f) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = null,
                tint = SwitchTrackOn.copy(alpha = checkAlpha),
                modifier = Modifier.size(8.dp)
            )
        }
    }
}



@Composable
internal fun SectionHeader(icon: ImageVector, title: String, subtitle: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SettingsElevated)
                .border(1.dp, SettingsBorder, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AccentSolid,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = AppTypography.titleMedium,
                fontSize = 15.sp,
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = AppTypography.bodySmall,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun IndicatorToggleBox(
    title: String,
    icon: ImageVector,
    level: Int,
    checked: Boolean,
    onClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    IndicatorCell(title = title, checked = checked, onClick = onClick, modifier = modifier) {
        LevelRing(
            level = level,
            icon = icon,
            contentDescription = title,
            modifier = Modifier.size(26.dp),
            tint = if (checked) AccentSolid else TextMuted.copy(alpha = 0.6f),
            ringColor = if (checked) AccentSolid else TextMuted.copy(alpha = 0.5f),
            trackColor = if (checked) SettingsBorderStrong.copy(alpha = 0.45f) else SettingsBorder,
            strokeWidth = 2.5.dp,
            iconFraction = 0.56f
        )
    }
}

@Composable
internal fun NotificationToggleBox(
    title: String,
    checked: Boolean,
    onClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    IndicatorCell(title = title, checked = checked, onClick = onClick, modifier = modifier) {
        Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = AppIcons.Bell,
                contentDescription = null,
                tint = if (checked) AccentSolid else TextMuted.copy(alpha = 0.6f),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun IndicatorCell(
    title: String,
    checked: Boolean,
    onClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit
) {
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val bg by animateColorAsState(
        targetValue = when {
            checked -> SettingsSelected
            hovered -> SettingsCardHover
            else -> SettingsCard
        },
        animationSpec = tween(130),
        label = "indicatorBg"
    )
    val border by animateColorAsState(
        targetValue = when {
            checked -> AccentSolid.copy(alpha = 0.65f)
            hovered -> SettingsBorderStrong
            else -> SettingsBorder
        },
        animationSpec = tween(130),
        label = "indicatorBorder"
    )
    val scale = hoverPressScale(hoverPress, hoveredScale = 1.02f)
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(if (checked) 1.5.dp else 1.dp, border, RoundedCornerShape(10.dp))
            .trackHoverPress(hoverPress)
            .plainClickable(onClick = { onClick(!checked) })
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            preview()
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = title,
                style = AppTypography.labelSmall,
                fontSize = 9.5.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (checked) TextPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NotificationGrantRow(
    hint: String,
    button: String,
    onGrant: () -> Unit
) {
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val btnBg by animateColorAsState(
        targetValue = if (hovered) AccentHover else AccentSolid,
        animationSpec = tween(120),
        label = "grantBg"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = hint,
            style = AppTypography.bodySmall,
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(btnBg)
                .border(1.5.dp, HardShadow, RoundedCornerShape(8.dp))
                .trackHoverPress(hoverPress)
                .plainClickable(onClick = onGrant)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = button,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = OnAccent
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NotificationTestRow(
    hint: String,
    button: String,
    onClick: () -> Unit
) {
    val hoverPress = rememberHoverPressState()
    val buttonColor by animateColorAsState(
        targetValue = if (hoverPress.hovered) AccentHover else AccentSolid,
        animationSpec = tween(120),
        label = "testButtonColor"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = hint,
            style = AppTypography.bodySmall,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .trackHoverPress(hoverPress)
                .plainClickable(onClick = onClick)
                .padding(vertical = 3.dp)
        ) {
            Text(
                text = button,
                style = AppTypography.labelSmall,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = buttonColor
            )
        }
    }
}

internal val SwitchTitleIndent = 41.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun BehaviorSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    subtitle: String? = null
) {
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val rowBg by animateColorAsState(
        targetValue = if (hovered) SettingsCardHover else Color.Transparent,
        animationSpec = tween(120),
        label = "switchRowBg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg)
            .trackHoverPress(hoverPress)
            .plainClickable(onClick = { onCheckedChange(!checked) })
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SettingsElevated)
                    .border(1.dp, SettingsBorder, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AccentSolid,
                    modifier = Modifier.size(13.dp)
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = AppTypography.bodyLarge,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = AppTypography.bodySmall,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
        MinimalistSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun WidgetAccordion(
    icon: ImageVector,
    title: String,
    enabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val hoverPress = rememberHoverPressState()
    val hovered = hoverPress.hovered
    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 480f),
        label = "accordionChevron"
    )
    val border by animateColorAsState(
        targetValue = if (expanded) SettingsBorderStrong else SettingsBorder,
        animationSpec = tween(150),
        label = "accordionBorder"
    )
    val headerBg by animateColorAsState(
        targetValue = if (hovered) SettingsCardHover else Color.Transparent,
        animationSpec = tween(120),
        label = "accordionHeaderBg"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SettingsCard),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, border),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .trackHoverPress(hoverPress)
                    .plainClickable(onClick = { expanded = !expanded })
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(SettingsElevated)
                        .border(1.dp, SettingsBorder, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AccentSolid,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = AppTypography.titleSmall,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                MinimalistSwitch(checked = enabled, onCheckedChange = onToggleEnabled)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = AppIcons.ExpandMore,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier
                        .size(17.dp)
                        .graphicsLayer { rotationZ = chevron }
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f)
                ) + fadeIn(tween(180)),
                exit = shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f)
                ) + fadeOut(tween(140))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) { content() }
            }
        }
    }
}

@Composable
internal fun TabEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(220, delayMillis = index * 55)) +
            expandVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f),
                expandFrom = Alignment.Top
            ),
        exit = fadeOut(tween(120)),
        label = "tabEntrance$index"
    ) {
        content()
    }
}
