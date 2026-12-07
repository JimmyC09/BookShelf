package com.example.bookshelf.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BookShelfColors = darkColorScheme(
    primary = Color(0xFFE1BD82),
    onPrimary = Color(0xFF292015),
    primaryContainer = Color(0xFF493A25),
    onPrimaryContainer = Color(0xFFFFDFA6),
    secondary = Color(0xFFC5B49A),
    background = Color(0xFF121722),
    onBackground = Color(0xFFF5F1E8),
    surface = Color(0xFF202735),
    onSurface = Color(0xFFF5F1E8),
    surfaceVariant = Color(0xFF2D3545),
    onSurfaceVariant = Color(0xFFADB4C3),
    outline = Color(0xFF596273),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF601410),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun BookShelfTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BookShelfColors,
        typography = Typography,
        content = content
    )
}