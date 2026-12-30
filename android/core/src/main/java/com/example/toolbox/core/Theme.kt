package com.example.toolbox.core

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// One calm accent colour, flat grey cards, no shadows. Light or dark follows the phone.
// Screens use MaterialTheme.colorScheme (primary = accent, surfaceVariant = card, onSurfaceVariant = second text).

private val light = lightColorScheme(
    primary = Color(0xFF0B7BB5), onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F1F9), onPrimaryContainer = Color(0xFF05496B),
    background = Color.White, onBackground = Color(0xFF15191E),
    surface = Color.White, onSurface = Color(0xFF15191E),
    surfaceVariant = Color(0xFFF3F5F7), onSurfaceVariant = Color(0xFF66707B),
    outline = Color(0xFFA3ABB4), outlineVariant = Color(0xFFE4E8EC),
    error = Color(0xFFD14343),
)

private val dark = darkColorScheme(
    primary = Color(0xFF6CC0EC), onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF123A50), onPrimaryContainer = Color(0xFFCDE8F7),
    background = Color(0xFF101214), onBackground = Color(0xFFE6E8EB),
    surface = Color(0xFF101214), onSurface = Color(0xFFE6E8EB),
    surfaceVariant = Color(0xFF1D2125), onSurfaceVariant = Color(0xFF9AA3AD),
    outline = Color(0xFF6B747E), outlineVariant = Color(0xFF2C3237),
    error = Color(0xFFF28B82),
)

/** Four text sizes only: page title, title, body, caption. */
object Type {
    val h1 = 26.sp
    val h2 = 18.sp
    val body = 15.sp
    val cap = 13.sp
}

@Composable
fun ToolboxTheme(content: @Composable () -> Unit) {
    val scheme = if (isSystemInDarkTheme()) dark else light
    MaterialTheme(
        colorScheme = scheme,
        shapes = Shapes(small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp)),
    ) {
        Surface(color = scheme.background, contentColor = scheme.onBackground, content = content)
    }
}
