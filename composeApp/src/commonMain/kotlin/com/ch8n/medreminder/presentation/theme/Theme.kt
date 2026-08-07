package com.ch8n.medreminder.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Mint = Color(0xFF087F72)
private val MintContainer = Color(0xFFB7F2E7)
private val Ink = Color(0xFF17302D)
private val WarmBackground = Color(0xFFF6FBF9)
private val TakenGreen = Color(0xFF247A4D)
private val PendingAmber = Color(0xFF9A6700)
private val SkippedRed = Color(0xFFB84D55)

private val LightColors = lightColorScheme(
    primary = Mint,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = Ink,
    secondary = Color(0xFF4D665F),
    tertiary = Color(0xFF7B5B35),
    background = WarmBackground,
    surface = Color.White,
    surfaceVariant = Color(0xFFE4F0EC),
    onBackground = Ink,
    onSurface = Ink,
    error = SkippedRed,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF63D9C7),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF005148),
    onPrimaryContainer = Color(0xFFB7F2E7),
    secondary = Color(0xFFB5CCC4),
    tertiary = Color(0xFFE7C28F),
    background = Color(0xFF0D1917),
    surface = Color(0xFF132320),
    surfaceVariant = Color(0xFF30403C),
    onBackground = Color(0xFFE2F3EF),
    onSurface = Color(0xFFE2F3EF),
    error = Color(0xFFFFB3B8),
)

val TakenColor: Color get() = TakenGreen
val PendingColor: Color get() = PendingAmber
val SkippedColor: Color get() = SkippedRed

private val AppTypography = Typography(
    displaySmall = androidx.compose.ui.text.TextStyle(
        fontSize = 36.sp,
        lineHeight = 42.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        lineHeight = 23.sp,
    ),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
