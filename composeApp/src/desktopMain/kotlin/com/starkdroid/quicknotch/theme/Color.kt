package com.starkdroid.quicknotch.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// The notch body is glass over the desktop and stays dark in every theme;
// these are its own tokens, never swapped by the app's light mode.
val NotchDeepBlack = Color(0xFF07090E)
val NotchSurface = Color(0xFF0F141F)
val NotchCard = Color(0xFF161C2B)
val NotchBorder = Color(0x33FFFFFF)

val AccentIndigo = Color(0xFF6366F1)
val AccentCyan = Color(0xFF38BDF8)
val AccentGreen = Color(0xFF22C55E)
val AccentRed = Color(0xFFEF4444)

/**
 * Theme switches behind the tokens below.
 *
 * These tokens are read everywhere - composition, draw lambdas, colours
 * handed to native bridges - so they can't be CompositionLocals without
 * threading a context through all of it. Two snapshot-backed switches keep
 * every reader reactive instead: flipping light mode or the system accent in
 * Settings re-reads exactly the places that use them. The notch's own tokens
 * above are deliberately not swapped, so the island and its blur never
 * change with the app theme.
 */
private var lightMode by mutableStateOf(false)
private var accentOverride by mutableStateOf<Color?>(null)

/** Applies the stored theme choice; call from a SideEffect at the app root. */
internal fun applyThemePreferences(darkTheme: Boolean, systemAccent: Color?) {
    lightMode = !darkTheme
    accentOverride = systemAccent
}

private fun themed(dark: Color, light: Color): Color = if (lightMode) light else dark

val TextPrimary: Color get() = themed(Color(0xFFF8FAFC), Color(0xFF0F172A))
val TextSecondary: Color get() = themed(Color(0xFF94A3B8), Color(0xFF475569))
val TextMuted: Color get() = themed(Color(0xFF64748B), Color(0xFF64748B))

// Settings and onboarding surfaces. Every token is a flat solid: deep app
// background, a slightly lifted sidebar, cards one step above, hairline
// borders, and the accent reserved for selection and the primary action.
val SettingsBg: Color get() = themed(Color(0xFF0B0D13), Color(0xFFF6F7FB))
val SettingsSidebar: Color get() = themed(Color(0xFF0E121B), Color(0xFFFFFFFF))
val SettingsCard: Color get() = themed(Color(0xFF141926), Color(0xFFFFFFFF))
val SettingsCardHover: Color get() = themed(Color(0xFF171E30), Color(0xFFF0F2F9))
val SettingsElevated: Color get() = themed(Color(0xFF1A2135), Color(0xFFEEF1F8))
val SettingsBorder: Color get() = themed(Color(0xFF232B42), Color(0xFFDDE2EC))
val SettingsBorderStrong: Color get() = themed(Color(0xFF2E3854), Color(0xFFC5CCDA))
val SettingsSelected: Color get() = themed(Color(0xFF1B2340), Color(0xFFE6EAF8))
val AccentSolid: Color get() = accentOverride ?: Color(0xFF818CF8)
val AccentSoft: Color get() = AccentSolid.copy(alpha = 0.08f)
val SwitchTrackOn: Color get() = accentOverride ?: Color(0xFF6366F1)
val SwitchTrackOff: Color get() = themed(Color(0xFF232B42), Color(0xFFE2E6EF))
val SwitchThumbOn = Color(0xFFFFFFFF)
val SwitchThumbOff: Color get() = themed(Color(0xFF5B6B8C), Color(0xFFFFFFFF))
