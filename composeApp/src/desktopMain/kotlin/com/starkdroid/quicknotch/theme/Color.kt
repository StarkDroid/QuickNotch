package com.starkdroid.quicknotch.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val NotchDeepBlack = Color(0xFF000000)
val NotchSurface = Color(0xFF14110C)
val NotchCard = Color(0xFF211C13)
val NotchBorder = Color(0x33FFFFFF)

val AccentCyan: Color get() = accentOverride ?: Color(0xFF4A6EFF)
val AccentGreen: Color get() = themed(Color(0xFF22C55E), Color(0xFF178A46))
val AccentRed: Color get() = accentOverride ?: Color(0xFFE8481C)
val AccentLive: Color get() = accentOverride ?: Color(0xFFE8481C)

val OnDarkPrimary = Color(0xFFF5F2EA)
val OnDarkSecondary = Color(0xFFB9B2A2)
val OnDarkMuted = Color(0xFF9A9284)

private var lightMode by mutableStateOf(false)
private var accentOverride by mutableStateOf<Color?>(null)

internal fun applyThemePreferences(darkTheme: Boolean, systemAccent: Color?) {
    lightMode = !darkTheme
    accentOverride = systemAccent
}

private fun themed(dark: Color, light: Color): Color = if (lightMode) light else dark

val TextPrimary: Color get() = themed(Color(0xFFF5F2EA), Color(0xFF211C13))
val TextSecondary: Color get() = themed(Color(0xFFB9B2A2), Color(0xFF4C4437))
val TextMuted: Color get() = themed(Color(0xFF9A9284), Color(0xFF6B6355))

val SettingsBg: Color get() = themed(Color(0xFF16120C), Color(0xFFF9F3E7))
val SettingsSidebar: Color get() = themed(Color(0xFF211C13), Color(0xFFF1E8D6))
val SettingsCard: Color get() = themed(Color(0xFF292219), Color(0xFFFFFDF6))
val SettingsCardHover: Color get() = themed(Color(0xFF332A1E), Color(0xFFF3EAD3))
val SettingsElevated: Color get() = themed(Color(0xFF352C1F), Color(0xFFF7EFDB))
val SettingsBorder: Color get() = themed(Color(0x24F5F2EA), Color(0x291211C13))
val SettingsBorderStrong: Color get() = themed(Color(0x47F5F2EA), Color(0x611211C13))
val SettingsSelected: Color
    get() = lerp(
        if (lightMode) Color(0xFFFFFDF6) else Color(0xFF292219),
        AccentSolid,
        if (lightMode) 0.08f else 0.10f
    )
val AccentSolid: Color get() = accentOverride ?: themed(Color(0xFFE8481C), Color(0xFFC93A12))
val AccentHover: Color
    get() = accentOverride?.let { lerp(it, Color.White, 0.16f) }
        ?: themed(Color(0xFFF25C28), Color(0xFFB83A10))
val AccentSoft: Color get() = AccentSolid.copy(alpha = if (lightMode) 0.10f else 0.18f)
val OnAccent = Color(0xFFFFF6EA)
val HardShadow: Color get() = themed(Color(0x8C000000), Color(0xD9211C13))
val SwitchTrackOn: Color get() = accentOverride ?: themed(Color(0xFFE8481C), Color(0xFFC93A12))
val SwitchTrackOff: Color get() = themed(Color(0xFF33291B), Color(0xFFE7DCC4))
val SwitchThumbOn = Color(0xFFFFFFFF)
val SwitchThumbOff: Color get() = themed(Color(0xFF9A9284), Color(0xFFFFFDF6))
