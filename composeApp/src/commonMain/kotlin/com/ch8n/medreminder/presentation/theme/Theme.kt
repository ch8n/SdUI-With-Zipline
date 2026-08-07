package com.ch8n.medreminder.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Soft Retro-Minimal Palette (Vivid Retro Teal Accent)
private val RetroTeal = Color(0xFF0E7C7B)
private val RetroTealContainer = Color(0xFFD8EFEF)
private val DarkRetroTeal = Color(0xFF32D3C0)
private val DarkRetroTealContainer = Color(0xFF004D4A)

private val LightPaper = Color(0xFFF7F5F0)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceVariant = Color(0xFFEFECE6)
private val LightInk = Color(0xFF191C1E)
private val LightInkMuted = Color(0xFF686E74)

private val DarkBackground = Color(0xFF121416)
private val DarkSurface = Color(0xFF1B1E21)
private val DarkSurfaceVariant = Color(0xFF282C31)
private val DarkInk = Color(0xFFE8ECEF)
private val DarkInkMuted = Color(0xFF9BA3AF)

// Status colors - clear, vivid semantic colors
val TakenColor: Color = Color(0xFF278F59)
val PendingColor: Color = Color(0xFFD97706)
val SkippedColor: Color = Color(0xFFDC2626)

private val LightColors = lightColorScheme(
    primary = RetroTeal,
    onPrimary = Color.White,
    primaryContainer = RetroTealContainer,
    onPrimaryContainer = Color(0xFF002525),
    secondary = Color(0xFF4C6363),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFE8E8),
    onSecondaryContainer = Color(0xFF071F1F),
    tertiary = Color(0xFF6E5D4F),
    background = LightPaper,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = LightInk,
    onSurface = LightInk,
    onSurfaceVariant = LightInkMuted,
    outline = LightInk,
    outlineVariant = Color(0xFFD4CFC5),
    error = SkippedColor,
)

private val DarkColors = darkColorScheme(
    primary = DarkRetroTeal,
    onPrimary = Color(0xFF003736),
    primaryContainer = DarkRetroTealContainer,
    onPrimaryContainer = Color(0xFFB8F3ED),
    secondary = Color(0xFFB0CCCC),
    onSecondary = Color(0xFF1B3535),
    secondaryContainer = Color(0xFF324B4B),
    onSecondaryContainer = Color(0xFFCCE8E8),
    tertiary = Color(0xFFDBC2B0),
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = DarkInk,
    onSurface = DarkInk,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkInk,
    outlineVariant = Color(0xFF383E44),
    error = Color(0xFFF87171),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(6.dp),
)

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.Bold,
    ),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        typography = AppTypography,
        content = content,
    )
}
