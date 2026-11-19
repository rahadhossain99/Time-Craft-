package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.example.util.AppLanguage
import com.example.util.AppThemeMode

private val TimeCraftLightM3ColorScheme = lightColorScheme(
    primary = LightM3Primary,
    onPrimary = LightM3OnPrimary,
    primaryContainer = LightM3PrimaryContainer,
    onPrimaryContainer = LightM3OnPrimaryContainer,
    secondary = LightM3Secondary,
    onSecondary = LightM3OnSecondary,
    secondaryContainer = LightM3SecondaryContainer,
    onSecondaryContainer = LightM3OnSecondaryContainer,
    tertiary = LightM3Tertiary,
    onTertiary = LightM3OnTertiary,
    tertiaryContainer = LightM3TertiaryContainer,
    onTertiaryContainer = LightM3OnTertiaryContainer,
    background = LightM3Background,
    onBackground = LightM3OnSurface,
    surface = LightM3Surface,
    onSurface = LightM3OnSurface,
    surfaceVariant = LightM3SurfaceContainer,
    onSurfaceVariant = LightM3OnSurfaceVariant,
    surfaceContainerLowest = LightM3SurfaceContainerLowest,
    surfaceContainerLow = LightM3SurfaceContainerLow,
    surfaceContainer = LightM3SurfaceContainer,
    surfaceContainerHigh = LightM3SurfaceContainerHigh,
    surfaceContainerHighest = LightM3SurfaceContainerHighest,
    outline = LightM3Outline,
    outlineVariant = LightM3OutlineVariant,
    error = LightM3Error,
    onError = LightM3OnError,
    errorContainer = LightM3ErrorContainer,
    onErrorContainer = LightM3OnErrorContainer
)

private val TimeCraftBlackM3ColorScheme = darkColorScheme(
    primary = DarkM3Primary,
    onPrimary = DarkM3OnPrimary,
    primaryContainer = DarkM3PrimaryContainer,
    onPrimaryContainer = DarkM3OnPrimaryContainer,
    secondary = DarkM3Secondary,
    onSecondary = DarkM3OnSecondary,
    secondaryContainer = DarkM3SecondaryContainer,
    onSecondaryContainer = DarkM3OnSecondaryContainer,
    tertiary = DarkM3Tertiary,
    onTertiary = DarkM3OnTertiary,
    tertiaryContainer = DarkM3TertiaryContainer,
    onTertiaryContainer = DarkM3OnTertiaryContainer,
    background = DarkM3Background,
    onBackground = DarkM3OnSurface,
    surface = DarkM3Surface,
    onSurface = DarkM3OnSurface,
    surfaceVariant = DarkM3SurfaceContainer,
    onSurfaceVariant = DarkM3OnSurfaceVariant,
    surfaceContainerLowest = DarkM3SurfaceContainerLowest,
    surfaceContainerLow = DarkM3SurfaceContainerLow,
    surfaceContainer = DarkM3SurfaceContainer,
    surfaceContainerHigh = DarkM3SurfaceContainerHigh,
    surfaceContainerHighest = DarkM3SurfaceContainerHighest,
    outline = DarkM3Outline,
    outlineVariant = DarkM3OutlineVariant,
    error = DarkM3Error,
    onError = DarkM3OnError,
    errorContainer = DarkM3ErrorContainer,
    onErrorContainer = DarkM3OnErrorContainer
)

private val TimeCraftMonochromeM3ColorScheme = lightColorScheme(
    primary = MonoM3Primary,
    onPrimary = MonoM3OnPrimary,
    primaryContainer = MonoM3PrimaryContainer,
    onPrimaryContainer = MonoM3OnPrimaryContainer,
    secondary = MonoM3Secondary,
    onSecondary = MonoM3OnSecondary,
    secondaryContainer = MonoM3SecondaryContainer,
    onSecondaryContainer = MonoM3OnSecondaryContainer,
    tertiary = MonoM3Tertiary,
    onTertiary = MonoM3OnTertiary,
    tertiaryContainer = MonoM3TertiaryContainer,
    onTertiaryContainer = MonoM3OnTertiaryContainer,
    background = MonoM3Background,
    onBackground = MonoM3OnSurface,
    surface = MonoM3Surface,
    onSurface = MonoM3OnSurface,
    surfaceVariant = MonoM3SurfaceContainer,
    onSurfaceVariant = MonoM3OnSurfaceVariant,
    surfaceContainerLowest = MonoM3SurfaceContainerLowest,
    surfaceContainerLow = MonoM3SurfaceContainerLow,
    surfaceContainer = MonoM3SurfaceContainer,
    surfaceContainerHigh = MonoM3SurfaceContainerHigh,
    surfaceContainerHighest = MonoM3SurfaceContainerHighest,
    outline = MonoM3Outline,
    outlineVariant = MonoM3OutlineVariant,
    error = MonoM3Error,
    onError = MonoM3OnError,
    errorContainer = MonoM3ErrorContainer,
    onErrorContainer = MonoM3OnErrorContainer
)

val TimeCraftM3Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TimeCraftTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    appLanguage: AppLanguage = activeAppLanguageState,
    content: @Composable () -> Unit
) {
    activeThemeModeState = themeMode
    isBlackThemeState = themeMode == AppThemeMode.BLACK
    activeAppLanguageState = appLanguage

    val colorScheme = when (themeMode) {
        AppThemeMode.BLACK -> TimeCraftBlackM3ColorScheme
        AppThemeMode.MONOCHROME -> TimeCraftMonochromeM3ColorScheme
        AppThemeMode.LIGHT -> TimeCraftLightM3ColorScheme
    }
    val typography = remember(themeMode, appLanguage) {
        buildTimeCraftTypography(themeMode = themeMode, appLanguage = appLanguage)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = TimeCraftM3Shapes,
        content = content
    )
}
