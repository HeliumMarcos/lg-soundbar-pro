package com.s95tr.controller.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0B0C10)
val SurfaceCard = Color(0xFF1A1D24)
val SurfaceCardElevated = Color(0xFF232732)
val AccentPeriwinkle = Color(0xFF8B9BFF)
val AccentIndigo = Color(0xFF4F5FD8)
val StatusGreen = Color(0xFF34D399)
val StatusAmber = Color(0xFFFBBF24)
val StatusRed = Color(0xFFF87171)
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFF9CA3AF)

private val DarkColors = darkColorScheme(
    primary = AccentPeriwinkle,
    onPrimary = Color(0xFF0B0C10),
    primaryContainer = AccentIndigo,
    onPrimaryContainer = TextPrimary,
    secondary = StatusGreen,
    onSecondary = Color(0xFF0B0C10),
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = TextSecondary,
    error = StatusRed,
    onError = Color(0xFF0B0C10)
)

@Composable
fun S95TRTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
