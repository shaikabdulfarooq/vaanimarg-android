package com.example.vaanimarg.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val WhiteColorScheme = lightColorScheme(
    primary = Charcoal18,
    onPrimary = White,
    primaryContainer = SurfaceF4,
    onPrimaryContainer = Text11,
    secondary = Charcoal18,
    onSecondary = White,
    secondaryContainer = SurfaceFA,
    onSecondaryContainer = Text11,
    tertiary = Charcoal18,
    onTertiary = White,
    background = White,
    onBackground = Text11,
    surface = White,
    onSurface = Text11,
    surfaceVariant = SurfaceFA,
    onSurfaceVariant = Text52,
    outline = BorderE4,
    outlineVariant = BorderE4
)

@Composable
fun VaanimargTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WhiteColorScheme,
        typography = Typography,
        content = content
    )
}
