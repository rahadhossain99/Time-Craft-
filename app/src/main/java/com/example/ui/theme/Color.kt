package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Runtime reactive switch enabling instant switching between Light Mode and Pure AMOLED Black Theme
var isBlackThemeState: Boolean by mutableStateOf(false)

// Light Theme Palette (Google Clock / Pixel Light Mode)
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

// Refined Material 3 Dark Theme Palette (Cohesive Google Pixel Clock Dark)
val DarkM3Background = Color(0xFF0E1117)             // Deep Slate-Obsidian Canvas
val DarkM3Surface = Color(0xFF0E1117)                // Unified Top Bar & Canvas Base
val DarkM3SurfaceContainerLowest = Color(0xFF090C10)
val DarkM3SurfaceContainerLow = Color(0xFF161B24)    // Elevated Dark Card Container
val DarkM3SurfaceContainer = Color(0xFF1C222D)       // Tonal Nested Surface
val DarkM3SurfaceContainerHigh = Color(0xFF232B38)   // Interactive Pill & Secondary Controls
val DarkM3SurfaceContainerHighest = Color(0xFF2C3646)

val DarkM3Primary = Color(0xFFA8C7FA)                // Luminous Google Sky Blue
val DarkM3OnPrimary = Color(0xFF062E6F)
val DarkM3PrimaryContainer = Color(0xFF1C4378)       // Rich Cobalt Blue Container Pill
val DarkM3OnPrimaryContainer = Color(0xFFD3E3FD)
val DarkM3PrimaryTint = Color(0xFF162336)            // Calm Midnight Blue Hero Wash

val DarkM3Secondary = Color(0xFF8AB4F8)
val DarkM3OnSecondary = Color(0xFF041E49)
val DarkM3SecondaryContainer = Color(0xFF214A82)
val DarkM3OnSecondaryContainer = Color(0xFFD3E3FD)

val DarkM3Tertiary = Color(0xFF7ADBA1)               // Fresh Emerald Mint Dark
val DarkM3OnTertiary = Color(0xFF06381D)
val DarkM3TertiaryContainer = Color(0xFF143D28)
val DarkM3OnTertiaryContainer = Color(0xFFC4EED0)

val DarkM3Warning = Color(0xFFFCD663)
val DarkM3WarningContainer = Color(0xFF3E2D08)
val DarkM3OnWarningContainer = Color(0xFFFFE599)

val DarkM3Error = Color(0xFFF28B82)                  // Google Coral Dark
val DarkM3OnError = Color(0xFF601410)
val DarkM3ErrorContainer = Color(0xFF4F1D1B)
val DarkM3OnErrorContainer = Color(0xFFFAD2CF)

val DarkM3OnSurface = Color(0xFFE8EAED)              // Crisp Soft-White Ink
val DarkM3OnSurfaceVariant = Color(0xFFAAB4C4)       // Clean Cool-Silver Secondary Ink
val DarkM3Outline = Color(0xFF8D96A5)
val DarkM3OutlineVariant = Color(0xFF2B3444)         // Subtle Tonal Hairline

// Dynamic Semantic Tokens consumed across all UI screens & components
val M3Background: Color get() = if (isBlackThemeState) DarkM3Background else LightM3Background
val M3Surface: Color get() = if (isBlackThemeState) DarkM3Surface else LightM3Surface
val M3SurfaceContainerLowest: Color get() = if (isBlackThemeState) DarkM3SurfaceContainerLowest else LightM3SurfaceContainerLowest
val M3SurfaceContainerLow: Color get() = if (isBlackThemeState) DarkM3SurfaceContainerLow else LightM3SurfaceContainerLow
val M3SurfaceContainer: Color get() = if (isBlackThemeState) DarkM3SurfaceContainer else LightM3SurfaceContainer
val M3SurfaceContainerHigh: Color get() = if (isBlackThemeState) DarkM3SurfaceContainerHigh else LightM3SurfaceContainerHigh
val M3SurfaceContainerHighest: Color get() = if (isBlackThemeState) DarkM3SurfaceContainerHighest else LightM3SurfaceContainerHighest

val M3Primary: Color get() = if (isBlackThemeState) DarkM3Primary else LightM3Primary
val M3OnPrimary: Color get() = if (isBlackThemeState) DarkM3OnPrimary else LightM3OnPrimary
val M3PrimaryContainer: Color get() = if (isBlackThemeState) DarkM3PrimaryContainer else LightM3PrimaryContainer
val M3OnPrimaryContainer: Color get() = if (isBlackThemeState) DarkM3OnPrimaryContainer else LightM3OnPrimaryContainer
val M3PrimaryTint: Color get() = if (isBlackThemeState) DarkM3PrimaryTint else LightM3PrimaryTint

val M3Secondary: Color get() = if (isBlackThemeState) DarkM3Secondary else LightM3Secondary
val M3OnSecondary: Color get() = if (isBlackThemeState) DarkM3OnSecondary else LightM3OnSecondary
val M3SecondaryContainer: Color get() = if (isBlackThemeState) DarkM3SecondaryContainer else LightM3SecondaryContainer
val M3OnSecondaryContainer: Color get() = if (isBlackThemeState) DarkM3OnSecondaryContainer else LightM3OnSecondaryContainer

val M3Tertiary: Color get() = if (isBlackThemeState) DarkM3Tertiary else LightM3Tertiary
val M3OnTertiary: Color get() = if (isBlackThemeState) DarkM3OnTertiary else LightM3OnTertiary
val M3TertiaryContainer: Color get() = if (isBlackThemeState) DarkM3TertiaryContainer else LightM3TertiaryContainer
val M3OnTertiaryContainer: Color get() = if (isBlackThemeState) DarkM3OnTertiaryContainer else LightM3OnTertiaryContainer

val M3Warning: Color get() = if (isBlackThemeState) DarkM3Warning else LightM3Warning
val M3WarningContainer: Color get() = if (isBlackThemeState) DarkM3WarningContainer else LightM3WarningContainer
val M3OnWarningContainer: Color get() = if (isBlackThemeState) DarkM3OnWarningContainer else LightM3OnWarningContainer

val M3Error: Color get() = if (isBlackThemeState) DarkM3Error else LightM3Error
val M3OnError: Color get() = if (isBlackThemeState) DarkM3OnError else LightM3OnError
val M3ErrorContainer: Color get() = if (isBlackThemeState) DarkM3ErrorContainer else LightM3ErrorContainer
val M3OnErrorContainer: Color get() = if (isBlackThemeState) DarkM3OnErrorContainer else LightM3OnErrorContainer

val M3OnSurface: Color get() = if (isBlackThemeState) DarkM3OnSurface else LightM3OnSurface
val M3OnSurfaceVariant: Color get() = if (isBlackThemeState) DarkM3OnSurfaceVariant else LightM3OnSurfaceVariant
val M3Outline: Color get() = if (isBlackThemeState) DarkM3Outline else LightM3Outline
val M3OutlineVariant: Color get() = if (isBlackThemeState) DarkM3OutlineVariant else LightM3OutlineVariant
