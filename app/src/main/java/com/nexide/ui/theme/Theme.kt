package com.nexide.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NexDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    secondary = CyberCyan,
    background = EditorBackground,
    surface = EditorSurface,
    onPrimary = Color.White,
    onBackground = EditorText,
    onSurface = EditorText
)

@Composable
fun NexIDETheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NexDarkColorScheme,
        typography = Typography,
        content = content
    )
}