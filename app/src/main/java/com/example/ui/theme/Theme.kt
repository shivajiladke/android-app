package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CyberViolet,
    secondary = CyberCyan,
    tertiary = NeonGreen,
    background = SpaceObsidian,
    surface = DeepSlate,
    surfaceVariant = DarkCard,
    onPrimary = Color.White,
    onSecondary = SpaceObsidian,
    onBackground = IceWhite,
    onSurface = IceWhite,
    onSurfaceVariant = GrayText,
    outline = DarkOutline
)

private val LightColorScheme = darkColorScheme( // Force dark theme by default for cinematic editor aesthetic
    primary = CyberViolet,
    secondary = CyberCyan,
    tertiary = NeonGreen,
    background = SpaceObsidian,
    surface = DeepSlate,
    surfaceVariant = DarkCard,
    onPrimary = Color.White,
    onSecondary = SpaceObsidian,
    onBackground = IceWhite,
    onSurface = IceWhite,
    onSurfaceVariant = GrayText,
    outline = DarkOutline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable system dynamic color to enforce our premium custom brand color consistency
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
