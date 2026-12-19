package com.starkdroid.quicknotch.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.FontHinting
import androidx.compose.ui.text.FontRasterizationSettings
import androidx.compose.ui.text.FontSmoothing
import androidx.compose.ui.text.PlatformParagraphStyle
import androidx.compose.ui.text.PlatformSpanStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.starkdroid.quicknotch.datasource.HostPlatform
import com.starkdroid.quicknotch.generated.resources.Res
import com.starkdroid.quicknotch.generated.resources.fraunces_bold
import com.starkdroid.quicknotch.generated.resources.fraunces_semibold
import com.starkdroid.quicknotch.generated.resources.inter_bold
import com.starkdroid.quicknotch.generated.resources.inter_medium
import com.starkdroid.quicknotch.generated.resources.inter_regular
import com.starkdroid.quicknotch.generated.resources.inter_semibold
import com.starkdroid.quicknotch.generated.resources.space_mono_bold
import com.starkdroid.quicknotch.generated.resources.space_mono_regular
import org.jetbrains.compose.resources.Font

@OptIn(ExperimentalTextApi::class)
private fun TextStyle.smoothOnWindows(raster: FontRasterizationSettings?): TextStyle {
    if (raster == null) return this
    return copy(
        platformStyle = PlatformTextStyle(
            PlatformSpanStyle(),
            PlatformParagraphStyle(raster)
        )
    )
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun windowsRasterization(density: Float): FontRasterizationSettings? {
    if (!HostPlatform.isWindows || density > 1.25f) return null
    return FontRasterizationSettings(
        smoothing = FontSmoothing.AntiAlias,
        hinting = FontHinting.None,
        subpixelPositioning = true,
        autoHintingForced = false
    )
}

val DisplayFontFamily: FontFamily
    @Composable
    get() = FontFamily(
        Font(Res.font.fraunces_semibold, FontWeight.SemiBold),
        Font(Res.font.fraunces_bold, FontWeight.Bold)
    )

val MonoFontFamily: FontFamily
    @Composable
    get() = FontFamily(
        Font(Res.font.space_mono_regular),
        Font(Res.font.space_mono_bold, FontWeight.Bold)
    )

@OptIn(ExperimentalTextApi::class)
val AppTypography: Typography
    @Composable
    get() {
        val raster = windowsRasterization(LocalDensity.current.density)
        val display = DisplayFontFamily
        val body = FontFamily(
            Font(Res.font.inter_regular),
            Font(Res.font.inter_medium, FontWeight.Medium),
            Font(Res.font.inter_semibold, FontWeight.SemiBold),
            Font(Res.font.inter_bold, FontWeight.Bold)
        )
        return Typography(
            displayLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 57.sp,
                lineHeight = 64.sp,
                letterSpacing = (-0.4).sp
            ).smoothOnWindows(raster),
            displayMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 45.sp,
                lineHeight = 52.sp,
                letterSpacing = (-0.3).sp
            ).smoothOnWindows(raster),
            displaySmall = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 44.sp,
                letterSpacing = (-0.2).sp
            ).smoothOnWindows(raster),
            headlineLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.3).sp
            ).smoothOnWindows(raster),
            headlineMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.2).sp
            ).smoothOnWindows(raster),
            headlineSmall = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.2).sp
            ).smoothOnWindows(raster),
            titleLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.2).sp
            ).smoothOnWindows(raster),
            titleMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.1).sp
            ).smoothOnWindows(raster),
            titleSmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ).smoothOnWindows(raster),
            bodyLarge = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ).smoothOnWindows(raster),
            bodyMedium = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp
            ).smoothOnWindows(raster),
            bodySmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp
            ).smoothOnWindows(raster),
            labelLarge = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp
            ).smoothOnWindows(raster),
            labelMedium = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp
            ).smoothOnWindows(raster),
            labelSmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                lineHeight = 12.sp
            ).smoothOnWindows(raster)
        )
    }
