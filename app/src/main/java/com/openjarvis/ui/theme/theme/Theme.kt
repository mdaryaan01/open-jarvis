package com.openjarvis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object VoidColor {
    val Void950 = Color(0xFF06060A)
    val Void900 = Color(0xFF0D0D14)
    val Void800 = Color(0xFF151521)
    val Void700 = Color(0xFF1E1E2E)
    val Void600 = Color(0xFF2A2A3E)

    val BorderSubtle = Color(0xFF27273A)
    val BorderGlow = Color(0xFF7C3AED)

    val TextPrimary = Color(0xFFF4F4F8)
    val TextSecondary = Color(0xFFA1A1B5)
    val TextDisabled = Color(0xFF63637A)

    val Violet = Color(0xFF8B5CF6)
    val VioletDim = Color(0xFF4C1D95)
    val Cyan = Color(0xFF06B6D4)
    val Green = Color(0xFF10B981)
    val Amber = Color(0xFFF59E0B)
    val Red = Color(0xFFEF4444)
}

private val JarvisDarkColorScheme = darkColorScheme(
    primary = VoidColor.Violet,
    secondary = VoidColor.Cyan,
    background = VoidColor.Void950,
    surface = VoidColor.Void900,
    surfaceVariant = VoidColor.Void800,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = VoidColor.TextPrimary,
    onSurface = VoidColor.TextPrimary,
    error = VoidColor.Red
)

@Composable
fun OpenJarvisTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JarvisDarkColorScheme,
        content = content
    )
}

