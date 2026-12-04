package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = KemColors.CrimsonRed,
    secondary = KemColors.ChakraPurple,
    tertiary = KemColors.GoldCoin,
    background = KemColors.VoidBlack,
    surface = KemColors.DeepObsidian,
    surfaceVariant = KemColors.CardSurface,
    outline = KemColors.CardBorder,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = KemColors.TextPrimary,
    onSurface = KemColors.TextPrimary
)

@Composable
fun KemKageTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = KemTypography,
        content = content
    )
}
