package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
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
    content: @Composable () -> Unit
) {
    val isBlack = themeMode == AppThemeMode.BLACK
    isBlackThemeState = isBlack
    val colorScheme = if (isBlack) TimeCraftBlackM3ColorScheme else TimeCraftLightM3ColorScheme
    val typography = remember(isBlack) { buildTimeCraftTypography(isBlack) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = TimeCraftM3Shapes,
        content = content
    )
}
