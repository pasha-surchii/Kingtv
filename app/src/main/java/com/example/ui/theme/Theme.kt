package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LiaGold,
    secondary = LiaAccent,
    tertiary = LiveRed,
    background = DarkBg,
    surface = DarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = DarkOnBg,
    onSurface = Color.White,
    surfaceVariant = DarkSurfaceVariant
)

@Composable
fun MyApplicationTheme(
    themeColor: Color = Color(0xFF3B82F6),
    content: @Composable () -> Unit
) {
    // Only Dark Mode exists now. We customize the primary and secondary colors dynamically.
    val colorScheme = DarkColorScheme.copy(
        primary = themeColor,
        secondary = themeColor.copy(alpha = 0.85f),
        onPrimary = Color.White
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
