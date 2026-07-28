package com.ridepulse.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = RidePulseTeal,
    onPrimary = Color_White,
    secondary = RidePulseIndigo,
    tertiary = RidePulseAmber,
    background = SurfaceLight,
    surface = SurfaceLight,
    onBackground = OnSurfaceLight,
    onSurface = OnSurfaceLight,
    error = RidePulseRed
)

private val DarkColors = darkColorScheme(
    primary = RidePulseTeal,
    onPrimary = Color_White,
    secondary = RidePulseIndigo,
    tertiary = RidePulseAmber,
    background = SurfaceDark,
    surface = SurfaceDark,
    onBackground = OnSurfaceDark,
    onSurface = OnSurfaceDark,
    error = RidePulseRed
)

// High-contrast variants: pure black/white with stronger accent saturation for accessibility.
private val HighContrastLight = lightColorScheme(
    primary = Color_Black,
    onPrimary = Color_White,
    secondary = RidePulseIndigo,
    background = Color_White,
    surface = Color_White,
    onBackground = Color_Black,
    onSurface = Color_Black,
    error = RidePulseRed
)

private val HighContrastDark = darkColorScheme(
    primary = Color_White,
    onPrimary = Color_Black,
    secondary = RidePulseYellow,
    background = Color_Black,
    surface = Color_Black,
    onBackground = Color_White,
    onSurface = Color_White,
    error = RidePulseYellow
)

@Composable
fun RidePulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = when {
        highContrast && darkTheme -> HighContrastDark
        highContrast && !darkTheme -> HighContrastLight
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        typography = ridePulseTypography(largeText),
        content = content
    )
}
