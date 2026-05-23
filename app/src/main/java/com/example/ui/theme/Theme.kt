package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = White,
    onPrimary = DarkCharcoal,
    secondary = SlateGrey,
    tertiary = GoldAccent,
    background = DarkCharcoal,
    surface = Color(0xFF1E2638),
    onBackground = White,
    onSurface = White
)

private val LightColorScheme = lightColorScheme(
    primary = DarkCharcoal,
    onPrimary = White,
    secondary = SlateGrey,
    tertiary = GoldAccent,
    background = White,
    surface = LightSurface,
    onBackground = DarkCharcoal,
    onSurface = DarkCharcoal
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep it custom-branded to match the design 100% perfectly
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
