package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = VoltEmeraldDark,
    onPrimary = VoltOnEmeraldDark,
    primaryContainer = VoltEmeraldContainerDark,
    onPrimaryContainer = VoltOnEmeraldContainerDark,
    secondary = CarbonSlateDark,
    onSecondary = OnCarbonSlateDark,
    secondaryContainer = CarbonContainerDark,
    onSecondaryContainer = OnCarbonContainerDark,
    tertiary = VoltAmberDark,
    onTertiary = OnVoltAmberDark,
    tertiaryContainer = VoltAmberContainerDark,
    onTertiaryContainer = OnVoltAmberContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainerHigh = SurfaceVariantDark,
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = VoltEmeraldLight,
    onPrimary = VoltOnEmeraldLight,
    primaryContainer = VoltEmeraldContainerLight,
    onPrimaryContainer = VoltOnEmeraldContainerLight,
    secondary = CarbonSlateLight,
    onSecondary = OnCarbonSlateLight,
    secondaryContainer = CarbonContainerLight,
    onSecondaryContainer = OnCarbonContainerLight,
    tertiary = VoltAmberLight,
    onTertiary = OnVoltAmberLight,
    tertiaryContainer = VoltAmberContainerLight,
    onTertiaryContainer = OnVoltAmberContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainerHigh = SurfaceVariantLight,
    outline = OutlineLight
)

val VoltBikeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VoltBikeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VoltBikeTypography,
        shapes = VoltBikeShapes,
        content = content
    )
}
