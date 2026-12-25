package com.aryansh.rbxvaluecalculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkColors = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    secondary = GreenAccent,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF1E3A33),
    onSecondaryContainer = GreenAccent,
    background = DarkBackground,
    onBackground = Color(0xFFEDEAF6),
    surface = DarkSurface,
    onSurface = Color(0xFFEDEAF6),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC9C5D6),
    error = Color(0xFFFF6B6B)
)

private val LightColors = lightColorScheme(
    primary = PurplePrimaryDark,
    onPrimary = Color.White,
    secondary = GreenAccentDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F3EA),
    onSecondaryContainer = GreenAccentDark,
    background = LightBackground,
    onBackground = Color(0xFF1C1B26),
    surface = LightSurface,
    onSurface = Color(0xFF1C1B26),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF49454F),
    error = Color(0xFFD32F2F)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp)
)

@Composable
fun RbxCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}