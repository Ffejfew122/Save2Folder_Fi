package com.ZouhairZApps.Save2Folder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightEarthColorPalette = lightColors(
    primary = WarmTaupe,
    primaryVariant = WarmTaupeDark,
    secondary = CharcoalBrown,
    secondaryVariant = CharcoalBrownDark,
    background = AppBackgroundEarth,
    surface = SurfaceBackgroundEarth,
    error = DangerRedEarth,
    onPrimary = PureWhiteEarth,
    onSecondary = PureWhiteEarth,
    onBackground = TextPrimaryEarth,
    onSurface = TextPrimaryEarth,
    onError = PureWhiteEarth
)

private val DarkEarthColorPalette = darkColors(
    primary = WarmTaupeLight,
    primaryVariant = WarmTaupe,
    secondary = CharcoalBrownLight,
    secondaryVariant = CharcoalBrown,
    background = Color(0xFF2B271F),           // Deep warm dark background
    surface = Color(0xFF38342A),              // Warm dark surface
    error = Color(0xFFE6A081),                // Light terracotta for dark theme
    onPrimary = EspressoBrownDark,
    onSecondary = EspressoBrownDark,
    onBackground = ParchmentBeigeLight,
    onSurface = ParchmentBeigeLight,
    onError = Color(0xFF4A2C1A)               // Dark brown for error text
)

@Composable
fun EarthToneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkEarthColorPalette else LightEarthColorPalette

    MaterialTheme(
        colors = colors,
        typography = Typography,
        shapes = Shapes(),
        content = content
    )
}