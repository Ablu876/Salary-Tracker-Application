package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = GoogleBlue,
    onPrimary = Color.White,
    primaryContainer = GoogleBlueSecondary,
    onPrimaryContainer = GoogleBlue,
    secondary = GoogleBlue,
    onSecondary = Color.White,
    background = LightSurface,
    onBackground = OnSurfaceText,
    surface = LightBackground,
    onSurface = OnSurfaceText,
    surfaceVariant = Color(0xFFF1F3F4),
    onSurfaceVariant = OnSurfaceSecondaryText,
    outline = BorderColor,
    surfaceTint = GoogleBlue
)

private val DarkColorScheme = darkColorScheme(
    primary = GoogleBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1B3D6D),
    onPrimaryContainer = Color(0xFFD2E3FC),
    secondary = GoogleBlue,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = OnDarkSurfaceText,
    surface = DarkSurface,
    onSurface = OnDarkSurfaceText,
    surfaceVariant = Color(0xFF2D2D2D),
    onSurfaceVariant = OnDarkSurfaceSecondaryText,
    outline = DarkBorderColor,
    surfaceTint = GoogleBlue
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
