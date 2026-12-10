package com.starkdroid.quicknotch.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Built per composition, not cached: the accent token follows the OS accent
// when the user opts in, and the surface tokens follow light mode.
private fun colorScheme(darkTheme: Boolean): ColorScheme {
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = AccentSolid,
        onPrimary = Color.White,
        primaryContainer = if (darkTheme) NotchCard else Color(0xFFE2E8F0),
        onPrimaryContainer = TextPrimary,
        secondary = AccentCyan,
        onSecondary = if (darkTheme) Color.Black else Color.White,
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
}

@Composable
fun QuickNotchTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = colorScheme(darkTheme)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
