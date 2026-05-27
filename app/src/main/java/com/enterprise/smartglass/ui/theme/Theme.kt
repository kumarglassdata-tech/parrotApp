package com.enterprise.smartglass.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ─── Neon Medical Palette ─────────────────────────────────────────────────────
object MedColors {
    val Background    = Color(0xFF050A14)
    val Surface       = Color(0xFF0B1628)
    val SurfaceAlt    = Color(0xFF0D1F3C)
    val CardBg        = Color(0xFF0F2040)
    val CardBorder    = Color(0xFF1A3A6A)

    val NeonCyan      = Color(0xFF00E5FF)
    val NeonBlue      = Color(0xFF2979FF)
    val NeonGreen     = Color(0xFF00E676)
    val NeonYellow    = Color(0xFFFFD600)
    val NeonOrange    = Color(0xFFFF6D00)
    val NeonRed       = Color(0xFFFF1744)
    val NeonPurple    = Color(0xFFD500F9)

    val TextPrimary   = Color(0xFFE8F4FD)
    val TextSecondary = Color(0xFF7BA7CC)
    val TextMuted     = Color(0xFF3D6A8A)

    val ActivePulse   = Color(0xFF00E5FF)
    val GridLine      = Color(0xFF0D2040)

    // Criticality
    val CritLow      = NeonCyan
    val CritModerate = NeonYellow
    val CritHigh     = NeonOrange
    val CritCritical = NeonRed
}

private val DarkColorScheme = darkColorScheme(
    primary = MedColors.NeonCyan,
    secondary = MedColors.NeonBlue,
    tertiary = MedColors.NeonGreen,
    background = MedColors.Background,
    surface = MedColors.Surface,
    onPrimary = MedColors.Background,
    onSecondary = MedColors.TextPrimary,
    onBackground = MedColors.TextPrimary,
    onSurface = MedColors.TextPrimary,
)

@Composable
fun SmartGlassTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
