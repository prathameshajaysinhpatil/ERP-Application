package com.example.balaji_earthmovers.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFF4F4F5),
    onPrimary = Color(0xFF18181B),
    primaryContainer = SlateNavyElevated,
    onPrimaryContainer = Color(0xFFF4F4F5),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF18181B),
    secondaryContainer = SlateNavyElevated,
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFFA1A1AA),
    onTertiary = Color(0xFF18181B),
    background = SlateNavyDark,
    onBackground = TextPrimaryDark,
    surface = SlateNavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateNavyElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = SlateNavyBorder,
    outlineVariant = Color(0xFF27272A),
    error = Color(0xFFE4E4E7),
    onError = Color(0xFF18181B),
    errorContainer = Color(0xFF27272A),
    onErrorContainer = Color(0xFFF4F4F5)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF18181B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF3F3F46),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF18181B),
    tertiary = Color(0xFF52525B),
    onTertiary = Color.White,
    background = SlateCanvasLight,
    onBackground = TextPrimaryLight,
    surface = SlateSurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = TextSecondaryLight,
    outline = SlateLightBorder,
    outlineVariant = Color(0xFFE4E4E7),
    error = Color(0xFF27272A),
    onError = Color.White,
    errorContainer = Color(0xFFE4E4E7),
    onErrorContainer = Color(0xFF18181B)
)

@Composable
fun BalajiEarthmoversTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
