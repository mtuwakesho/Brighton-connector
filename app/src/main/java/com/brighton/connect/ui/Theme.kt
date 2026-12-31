package com.brighton.connect.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Color(0xFF2F8CFF),
    onPrimary = Color.White,
    background = Color(0xFF071226),
    onBackground = Color(0xFFEAF2FF),
    surfaceContainerHighest = Color(0xFF10213F),
    onSurface = Color(0xFFEAF2FF),
    onSurfaceVariant = Color(0xFFA9BCDA)
)

@Composable
fun BrightonTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
