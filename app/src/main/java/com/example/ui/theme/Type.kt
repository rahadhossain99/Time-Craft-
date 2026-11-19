package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.AppLanguage
import com.example.util.AppThemeMode

// Reactive language state so typography automatically selects Noto Serif Bengali in Bengali mode
// and crisp geometric Google Clock typography (Outfit + Plus Jakarta Sans) in English mode.
var activeAppLanguageState: AppLanguage by mutableStateOf(AppLanguage.BENGALI)

// Authentic Google Noto Serif Bengali — elegant editorial serif crafted specifically for Bengali script & numerals
val NotoSerifBengaliFontFamily = FontFamily(
    Font(R.font.noto_serif_bengali, FontWeight.Normal),
    Font(R.font.noto_serif_bengali, FontWeight.Medium),
    Font(R.font.noto_serif_bengali, FontWeight.SemiBold),
    Font(R.font.noto_serif_bengali, FontWeight.Bold)
)

// Geometric Google Display & Clock Numerals font for English UI
val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

// Crisp, legible humanist-geometric UI font for English body & labels
val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val DisplayGoogleFontFamily: FontFamily
    get() = if (activeAppLanguageState == AppLanguage.ENGLISH) OutfitFontFamily else NotoSerifBengaliFontFamily

val BodyGoogleFontFamily: FontFamily
    get() = if (activeAppLanguageState == AppLanguage.ENGLISH) PlusJakartaSansFontFamily else NotoSerifBengaliFontFamily

val MonoDigitsFontFamily: FontFamily
    get() = if (activeAppLanguageState == AppLanguage.ENGLISH) OutfitFontFamily else NotoSerifBengaliFontFamily

fun buildTimeCraftTypography(
    themeMode: AppThemeMode,
    appLanguage: AppLanguage = activeAppLanguageState
): Typography {
    val primaryInk = when (themeMode) {
        AppThemeMode.BLACK -> DarkM3OnSurface
        AppThemeMode.MONOCHROME -> MonoM3OnSurface
        AppThemeMode.LIGHT -> LightM3OnSurface
    }
    val secondaryInk = when (themeMode) {
        AppThemeMode.BLACK -> DarkM3OnSurfaceVariant
        AppThemeMode.MONOCHROME -> MonoM3OnSurfaceVariant
        AppThemeMode.LIGHT -> LightM3OnSurfaceVariant
    }
    val isEn = appLanguage == AppLanguage.ENGLISH
    val displayFamily = if (isEn) OutfitFontFamily else NotoSerifBengaliFontFamily
    val bodyFamily = if (isEn) PlusJakartaSansFontFamily else NotoSerifBengaliFontFamily

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 52.sp,
            lineHeight = 60.sp,
            letterSpacing = if (isEn) (-0.5).sp else 0.sp,
            fontFeatureSettings = "tnum",
            color = primaryInk
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 42.sp,
            lineHeight = 50.sp,
            letterSpacing = if (isEn) (-0.25).sp else 0.sp,
            fontFeatureSettings = "tnum",
            color = primaryInk
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 34.sp,
            lineHeight = 42.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = "tnum",
            color = primaryInk
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = if (isEn) (-0.2).sp else 0.sp,
            color = primaryInk
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
            color = primaryInk
        ),
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = if (isEn) 0.1.sp else 0.sp,
            color = primaryInk
        ),
        titleSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = if (isEn) 0.1.sp else 0.sp,
            color = primaryInk
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = if (isEn) 0.15.sp else 0.sp,
            color = primaryInk
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = if (isEn) 0.15.sp else 0.sp,
            color = primaryInk
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = if (isEn) 0.2.sp else 0.sp,
            color = secondaryInk
        ),
        labelLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = if (isEn) 0.1.sp else 0.sp,
            color = primaryInk
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = if (isEn) 0.25.sp else 0.sp,
            color = primaryInk
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = if (isEn) 0.25.sp else 0.sp,
            color = secondaryInk
        )
    )
}

fun buildTimeCraftTypography(isBlackTheme: Boolean): Typography {
    return buildTimeCraftTypography(
        themeMode = if (isBlackTheme) AppThemeMode.BLACK else AppThemeMode.LIGHT,
        appLanguage = activeAppLanguageState
    )
}

val Typography: Typography
    get() = buildTimeCraftTypography(activeThemeModeState, activeAppLanguageState)
