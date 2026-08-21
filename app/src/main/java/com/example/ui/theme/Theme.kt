package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = BrandPurpleDark,
    onPrimaryContainer = Color.White,
    secondary = DiamondCyan,
    onSecondary = Color.Black,
    tertiary = GoldCoin,
    background = BrandVioletBackground,
    onBackground = TextWhitePrimary,
    surface = BrandSurfaceNavy,
    onSurface = TextWhitePrimary,
    surfaceVariant = BrandCardDark,
    onSurfaceVariant = TextGrayMuted,
    error = StatusErrorRed,
    onError = Color.White
)

private val LightColorScheme = darkColorScheme(
    primary = BrandPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = BrandPurpleDark,
    onPrimaryContainer = Color.White,
    secondary = DiamondCyan,
    onSecondary = Color.Black,
    tertiary = GoldCoin,
    background = BrandVioletBackground, // Elegant Dark canvas (#0A0B1E)
    onBackground = TextWhitePrimary,
    surface = BrandSurfaceNavy,         // Elegant Dark surface (#12132D)
    onSurface = TextWhitePrimary,
    surfaceVariant = BrandCardDark,     // Elegant Dark card (#16172D)
    onSurfaceVariant = TextGrayMuted,
    error = StatusErrorRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent esports purple theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
