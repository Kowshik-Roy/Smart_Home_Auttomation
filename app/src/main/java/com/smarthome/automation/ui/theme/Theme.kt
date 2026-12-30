package com.smarthome.automation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF00796B)
val EmeraldDark = Color(0xFF004D40)
val AmberAccent = Color(0xFFFFA000)
val EmergencyRed = Color(0xFFD32F2F)
val SurfaceLight = Color(0xFFF6F9F8)
val CardSurface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF10201E)
val TextSecondary = Color(0xFF546E6A)

private val AppColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = EmeraldDark,
    secondary = AmberAccent,
    onSecondary = Color.Black,
    error = EmergencyRed,
    background = SurfaceLight,
    surface = CardSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun SmartHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}
