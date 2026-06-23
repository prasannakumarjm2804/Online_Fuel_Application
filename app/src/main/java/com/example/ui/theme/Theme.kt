package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FuelColorScheme = lightColorScheme(
    primary = FuelOrange,
    secondary = GasolineGold,
    background = CharcoalDark,
    surface = SurfaceDarkCard,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = AccentSlate,
    onSurfaceVariant = TextGray,
    error = AlertRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Sleek light theme is the premium default
    content: @Composable () -> Unit
) {
    // We enforce our highly customized fuel logistics sleek light theme
    // to give it a supreme dashboard styling.
    MaterialTheme(
        colorScheme = FuelColorScheme,
        typography = Typography,
        content = content
    )
}
