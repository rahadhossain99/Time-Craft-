package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.util.AppThemeMode

// Runtime reactive switches enabling instant switching across Light, Dark, and Monochrome themes.
// isBlackThemeState is kept synchronized for backward compatibility and Robolectric test assertions.
var activeThemeModeState: AppThemeMode by mutableStateOf(AppThemeMode.LIGHT)
var isBlackThemeState: Boolean by mutableStateOf(false)

private inline fun selectThemeColor(light: Color, dark: Color, monochrome: Color): Color {
    return when {
        activeThemeModeState == AppThemeMode.MONOCHROME -> monochrome
        activeThemeModeState == AppThemeMode.BLACK || isBlackThemeState -> dark
        else -> light
    }
}

// =========================================================================
// 1. Light Theme Palette (Google Clock / Pixel Light Mode)
// =========================================================================
val LightM3Background = Color(0xFFFFFFFF)
val LightM3Surface = Color(0xFFFFFFFF)
val LightM3SurfaceContainerLowest = Color(0xFFFFFFFF)
val LightM3SurfaceContainerLow = Color(0xFFF3F6FC)
val LightM3SurfaceContainer = Color(0xFFEDF2FA)
val LightM3SurfaceContainerHigh = Color(0xFFE4ECF7)
val LightM3SurfaceContainerHighest = Color(0xFFD9E3F2)

val LightM3Primary = Color(0xFF1A73E8)
val LightM3OnPrimary = Color(0xFFFFFFFF)
val LightM3PrimaryContainer = Color(0xFFD3E3FD)
val LightM3OnPrimaryContainer = Color(0xFF041E49)
val LightM3PrimaryTint = Color(0xFFE8F0FE)

val LightM3Secondary = Color(0xFF0B57D0)
val LightM3OnSecondary = Color(0xFFFFFFFF)
val LightM3SecondaryContainer = Color(0xFFD3E3FD)
val LightM3OnSecondaryContainer = Color(0xFF041E49)

val LightM3Tertiary = Color(0xFF188038)
val LightM3OnTertiary = Color(0xFFFFFFFF)
val LightM3TertiaryContainer = Color(0xFFE6F4EA)
val LightM3OnTertiaryContainer = Color(0xFF0D652D)

val LightM3Warning = Color(0xFFE37400)
val LightM3WarningContainer = Color(0xFFFEF7E0)
val LightM3OnWarningContainer = Color(0xFF7A4100)

val LightM3Error = Color(0xFFD93025)
val LightM3OnError = Color(0xFFFFFFFF)
val LightM3ErrorContainer = Color(0xFFFCE8E6)
val LightM3OnErrorContainer = Color(0xFFA50E0E)

val LightM3OnSurface = Color(0xFF1F1F1F)
val LightM3OnSurfaceVariant = Color(0xFF444746)
val LightM3Outline = Color(0xFF747775)
val LightM3OutlineVariant = Color(0xFFE1E6EF)

// =========================================================================
// 2. Refined Material 3 Dark Theme Palette (Cohesive Google Pixel Clock Dark)
// =========================================================================
val DarkM3Background = Color(0xFF0E1117)
val DarkM3Surface = Color(0xFF0E1117)
val DarkM3SurfaceContainerLowest = Color(0xFF090C10)
val DarkM3SurfaceContainerLow = Color(0xFF161B24)
val DarkM3SurfaceContainer = Color(0xFF1C222D)
val DarkM3SurfaceContainerHigh = Color(0xFF232B38)
val DarkM3SurfaceContainerHighest = Color(0xFF2C3646)

val DarkM3Primary = Color(0xFFA8C7FA)
val DarkM3OnPrimary = Color(0xFF062E6F)
val DarkM3PrimaryContainer = Color(0xFF1C4378)
val DarkM3OnPrimaryContainer = Color(0xFFD3E3FD)
val DarkM3PrimaryTint = Color(0xFF162336)

val DarkM3Secondary = Color(0xFF8AB4F8)
val DarkM3OnSecondary = Color(0xFF041E49)
val DarkM3SecondaryContainer = Color(0xFF214A82)
val DarkM3OnSecondaryContainer = Color(0xFFD3E3FD)

val DarkM3Tertiary = Color(0xFF7ADBA1)
val DarkM3OnTertiary = Color(0xFF06381D)
val DarkM3TertiaryContainer = Color(0xFF143D28)
val DarkM3OnTertiaryContainer = Color(0xFFC4EED0)

val DarkM3Warning = Color(0xFFFCD663)
val DarkM3WarningContainer = Color(0xFF3E2D08)
val DarkM3OnWarningContainer = Color(0xFFFFE599)

val DarkM3Error = Color(0xFFF28B82)
val DarkM3OnError = Color(0xFF601410)
val DarkM3ErrorContainer = Color(0xFF4F1D1B)
val DarkM3OnErrorContainer = Color(0xFFFAD2CF)

val DarkM3OnSurface = Color(0xFFE8EAED)
val DarkM3OnSurfaceVariant = Color(0xFFAAB4C4)
val DarkM3Outline = Color(0xFF8D96A5)
val DarkM3OutlineVariant = Color(0xFF2B3444)

// =========================================================================
// 3. Google Material You Editorial Monochrome Palette (Pure Ink & Porcelain)
// =========================================================================
val MonoM3Background = Color(0xFFFAFAFA)
val MonoM3Surface = Color(0xFFFAFAFA)
val MonoM3SurfaceContainerLowest = Color(0xFFFFFFFF)
val MonoM3SurfaceContainerLow = Color(0xFFF1F2F4)
val MonoM3SurfaceContainer = Color(0xFFE9EBEE)
val MonoM3SurfaceContainerHigh = Color(0xFFE0E3E7)
val MonoM3SurfaceContainerHighest = Color(0xFFD5D9DF)

val MonoM3Primary = Color(0xFF141416)
val MonoM3OnPrimary = Color(0xFFFFFFFF)
val MonoM3PrimaryContainer = Color(0xFFDCDFE5)
val MonoM3OnPrimaryContainer = Color(0xFF111113)
val MonoM3PrimaryTint = Color(0xFFEDEFF2)

val MonoM3Secondary = Color(0xFF3A3D45)
val MonoM3OnSecondary = Color(0xFFFFFFFF)
val MonoM3SecondaryContainer = Color(0xFFE4E6EB)
val MonoM3OnSecondaryContainer = Color(0xFF181A1F)

val MonoM3Tertiary = Color(0xFF24262B)
val MonoM3OnTertiary = Color(0xFFFFFFFF)
val MonoM3TertiaryContainer = Color(0xFFE5E7EC)
val MonoM3OnTertiaryContainer = Color(0xFF141518)

val MonoM3Warning = Color(0xFF474A52)
val MonoM3WarningContainer = Color(0xFFECEEF2)
val MonoM3OnWarningContainer = Color(0xFF1C1E22)

val MonoM3Error = Color(0xFFB3261E)
val MonoM3OnError = Color(0xFFFFFFFF)
val MonoM3ErrorContainer = Color(0xFFF9E6E5)
val MonoM3OnErrorContainer = Color(0xFF601410)

val MonoM3OnSurface = Color(0xFF121316)
val MonoM3OnSurfaceVariant = Color(0xFF4C4F57)
val MonoM3Outline = Color(0xFF747882)
val MonoM3OutlineVariant = Color(0xFFD7DBE2)

// =========================================================================
// Dynamic Semantic Tokens consumed across all UI screens & components
// =========================================================================
val M3Background: Color get() = selectThemeColor(LightM3Background, DarkM3Background, MonoM3Background)
val M3Surface: Color get() = selectThemeColor(LightM3Surface, DarkM3Surface, MonoM3Surface)
val M3SurfaceContainerLowest: Color get() = selectThemeColor(LightM3SurfaceContainerLowest, DarkM3SurfaceContainerLowest, MonoM3SurfaceContainerLowest)
val M3SurfaceContainerLow: Color get() = selectThemeColor(LightM3SurfaceContainerLow, DarkM3SurfaceContainerLow, MonoM3SurfaceContainerLow)
val M3SurfaceContainer: Color get() = selectThemeColor(LightM3SurfaceContainer, DarkM3SurfaceContainer, MonoM3SurfaceContainer)
val M3SurfaceContainerHigh: Color get() = selectThemeColor(LightM3SurfaceContainerHigh, DarkM3SurfaceContainerHigh, MonoM3SurfaceContainerHigh)
val M3SurfaceContainerHighest: Color get() = selectThemeColor(LightM3SurfaceContainerHighest, DarkM3SurfaceContainerHighest, MonoM3SurfaceContainerHighest)

val M3Primary: Color get() = selectThemeColor(LightM3Primary, DarkM3Primary, MonoM3Primary)
val M3OnPrimary: Color get() = selectThemeColor(LightM3OnPrimary, DarkM3OnPrimary, MonoM3OnPrimary)
val M3PrimaryContainer: Color get() = selectThemeColor(LightM3PrimaryContainer, DarkM3PrimaryContainer, MonoM3PrimaryContainer)
val M3OnPrimaryContainer: Color get() = selectThemeColor(LightM3OnPrimaryContainer, DarkM3OnPrimaryContainer, MonoM3OnPrimaryContainer)
val M3PrimaryTint: Color get() = selectThemeColor(LightM3PrimaryTint, DarkM3PrimaryTint, MonoM3PrimaryTint)

val M3Secondary: Color get() = selectThemeColor(LightM3Secondary, DarkM3Secondary, MonoM3Secondary)
val M3OnSecondary: Color get() = selectThemeColor(LightM3OnSecondary, DarkM3OnSecondary, MonoM3OnSecondary)
val M3SecondaryContainer: Color get() = selectThemeColor(LightM3SecondaryContainer, DarkM3SecondaryContainer, MonoM3SecondaryContainer)
val M3OnSecondaryContainer: Color get() = selectThemeColor(LightM3OnSecondaryContainer, DarkM3OnSecondaryContainer, MonoM3OnSecondaryContainer)

val M3Tertiary: Color get() = selectThemeColor(LightM3Tertiary, DarkM3Tertiary, MonoM3Tertiary)
val M3OnTertiary: Color get() = selectThemeColor(LightM3OnTertiary, DarkM3OnTertiary, MonoM3OnTertiary)
val M3TertiaryContainer: Color get() = selectThemeColor(LightM3TertiaryContainer, DarkM3TertiaryContainer, MonoM3TertiaryContainer)
val M3OnTertiaryContainer: Color get() = selectThemeColor(LightM3OnTertiaryContainer, DarkM3OnTertiaryContainer, MonoM3OnTertiaryContainer)

val M3Warning: Color get() = selectThemeColor(LightM3Warning, DarkM3Warning, MonoM3Warning)
val M3WarningContainer: Color get() = selectThemeColor(LightM3WarningContainer, DarkM3WarningContainer, MonoM3WarningContainer)
val M3OnWarningContainer: Color get() = selectThemeColor(LightM3OnWarningContainer, DarkM3OnWarningContainer, MonoM3OnWarningContainer)

val M3Error: Color get() = selectThemeColor(LightM3Error, DarkM3Error, MonoM3Error)
val M3OnError: Color get() = selectThemeColor(LightM3OnError, DarkM3OnError, MonoM3OnError)
val M3ErrorContainer: Color get() = selectThemeColor(LightM3ErrorContainer, DarkM3ErrorContainer, MonoM3ErrorContainer)
val M3OnErrorContainer: Color get() = selectThemeColor(LightM3OnErrorContainer, DarkM3OnErrorContainer, MonoM3OnErrorContainer)

val M3OnSurface: Color get() = selectThemeColor(LightM3OnSurface, DarkM3OnSurface, MonoM3OnSurface)
val M3OnSurfaceVariant: Color get() = selectThemeColor(LightM3OnSurfaceVariant, DarkM3OnSurfaceVariant, MonoM3OnSurfaceVariant)
val M3Outline: Color get() = selectThemeColor(LightM3Outline, DarkM3Outline, MonoM3Outline)
val M3OutlineVariant: Color get() = selectThemeColor(LightM3OutlineVariant, DarkM3OutlineVariant, MonoM3OutlineVariant)
