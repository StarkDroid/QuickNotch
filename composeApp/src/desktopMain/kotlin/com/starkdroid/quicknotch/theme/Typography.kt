package com.starkdroid.quicknotch.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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

val AppTypography: Typography
    @Composable
    get() {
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
            ),
            displayMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 45.sp,
                lineHeight = 52.sp,
                letterSpacing = (-0.3).sp
            ),
            displaySmall = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 44.sp,
                letterSpacing = (-0.2).sp
            ),
            headlineLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.3).sp
            ),
            headlineMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.2).sp
            ),
            headlineSmall = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.2).sp
            ),
            titleLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.2).sp
            ),
            titleMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.1).sp
            ),
            titleSmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp
            ),
            bodySmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp
            ),
            labelLarge = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp
            ),
            labelMedium = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp
            ),
            labelSmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                lineHeight = 12.sp
            )
        )
    }
