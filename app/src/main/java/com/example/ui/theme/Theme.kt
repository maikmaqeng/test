package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = Color.White,
    secondary = AccentSecondary,
    onSecondary = Color.White,
    tertiary = AccentSoft,
    background = DarkBg,
    onBackground = TextLight,
    surface = DarkPanel,
    onSurface = TextLight,
    surfaceVariant = DarkPanel2,
    onSurfaceVariant = TextMuted,
    outline = DarkBorder,
    error = DangerRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default matching HTML
    dynamicColor: Boolean = false, // Use our high-fidelity industrial palette
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
