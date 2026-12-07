package com.starkdroid.quicknotch.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Built per composition, not cached: the accent token follows the OS accent
// when the user opts in, and the surface tokens follow light mode.
private fun darkScheme() = darkColorScheme(
    primary = AccentSolid,
    onPrimary = Color.White,
    primaryContainer = NotchCard,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCyan,
    onSecondary = Color.Black,
    background = SettingsBg,
    onBackground = TextPrimary,
    surface = SettingsCard,
    onSurface = TextPrimary,
    surfaceVariant = SettingsElevated,
    onSurfaceVariant = TextSecondary,
    outline = SettingsBorder,
    error = AccentRed,
    onError = Color.White
)

private fun lightScheme() = lightColorScheme(
    primary = AccentSolid,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8F0),
    onPrimaryContainer = Color(0xFF0F172A),
    secondary = AccentCyan,
    onSecondary = Color.White,
    background = SettingsBg,
    onBackground = TextPrimary,
    surface = SettingsCard,
    onSurface = TextPrimary,
    surfaceVariant = SettingsElevated,
    onSurfaceVariant = TextSecondary,
    outline = SettingsBorder,
    error = AccentRed,
    onError = Color.White
)

@Composable
fun QuickNotchTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkScheme() else lightScheme()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
