package com.nexide.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NexDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = OnSurface,
    secondary = CyberCyan,
    onSecondary = MidnightNavy,
    background = MidnightNavy,
    onBackground = OnSurface,
    surface = SurfaceDark,
    onSurface = OnSurface,
    error = ErrorRed,
    onError = OnSurface
)

@Composable
fun NexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexDarkColorScheme,
        typography = NexTypography,
        shapes = NexShapes,
        content = content
    )
}
