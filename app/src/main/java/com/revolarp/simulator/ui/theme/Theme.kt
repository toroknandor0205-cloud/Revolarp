package com.revolarp.simulator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = RevolarpPurple,
    onPrimary = Color.White,
    secondary = RevolarpPurpleLight,
    background = RevolarpBlack,
    surface = RevolarpSurface,
    surfaceVariant = RevolarpCard,
    onBackground = RevolarpText,
    onSurface = RevolarpText,
    onSurfaceVariant = RevolarpMuted,
    error = RevolarpRed,
    outline = RevolarpGray
)

@Composable
fun RevolarpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = RevolarpTypography,
        content = content
    )
}
