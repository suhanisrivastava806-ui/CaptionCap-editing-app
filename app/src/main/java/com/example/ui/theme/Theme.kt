package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioElectricBlue,
    onPrimary = Color.White,
    primaryContainer = StudioHeroBlueMid,
    onPrimaryContainer = StudioTextPrimary,
    secondary = StudioCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3D1021),
    onSecondaryContainer = Color(0xFFFFD9E2),
    tertiary = StudioPurple,
    onTertiary = Color.White,
    background = StudioBackground,
    onBackground = StudioTextPrimary,
    surface = StudioSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = StudioTextSecondary,
    outline = StudioTileBorder,
    error = Color(0xFFFF5A79),
    onError = Color.Black
)

@Composable
fun CaptionCutTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = Typography,
        content = content
    )
}
