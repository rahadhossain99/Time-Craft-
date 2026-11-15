package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// System SansSerif natively pairs Google Roboto/Google Sans with Android's built-in Noto Sans Bengali,
// preventing custom-TTF fallback width miscalculation that clipped the 4th digit in Bengali times (e.g. ০৭:৪৫).
val DisplayGoogleFontFamily = FontFamily.SansSerif
val BodyGoogleFontFamily = FontFamily.SansSerif
val MonoDigitsFontFamily = FontFamily.SansSerif

fun buildTimeCraftTypography(isBlackTheme: Boolean): Typography {
    val primaryInk = if (isBlackTheme) DarkM3OnSurface else LightM3OnSurface
    val secondaryInk = if (isBlackTheme) DarkM3OnSurfaceVariant else LightM3OnSurfaceVariant
    return Typography(
        displayLarge = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 52.sp,
            lineHeight = 60.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        displayMedium = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 42.sp,
            lineHeight = 50.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        displaySmall = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 34.sp,
            lineHeight = 42.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        headlineLarge = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        headlineMedium = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        headlineSmall = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        titleLarge = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        titleMedium = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        titleSmall = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        bodyLarge = TextStyle(
            fontFamily = BodyGoogleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        bodyMedium = TextStyle(
            fontFamily = BodyGoogleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        bodySmall = TextStyle(
            fontFamily = BodyGoogleFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp,
            color = secondaryInk
        ),
        labelLarge = TextStyle(
            fontFamily = DisplayGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        labelMedium = TextStyle(
            fontFamily = BodyGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        labelSmall = TextStyle(
            fontFamily = BodyGoogleFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp,
            color = secondaryInk
        )
    )
}

val Typography: Typography get() = buildTimeCraftTypography(isBlackThemeState)
