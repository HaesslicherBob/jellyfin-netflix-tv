package com.haesslicherbob.jellyfinnetflixtv.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NetflixRed = Color(0xFFE50914)
val NetflixBackground = Color(0xFF141414)
val NetflixCard = Color(0xFF1F1F1F)
val NetflixText = Color(0xFFE5E5E5)
val NetflixMuted = Color(0xFF8C8C8C)

private val DarkColors = darkColorScheme(
    primary = NetflixRed,
    background = NetflixBackground,
    surface = NetflixCard,
    onBackground = NetflixText,
    onSurface = NetflixText,
    onPrimary = Color.White,
)

@Composable
fun NetflixTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
