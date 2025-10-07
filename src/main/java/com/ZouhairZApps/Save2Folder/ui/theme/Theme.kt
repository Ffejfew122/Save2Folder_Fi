package com.ZouhairZApps.Save2Folder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Enhanced Light Theme - Modern contrast with your brand identity
private val LightColorPalette = lightColors(
    primary = SageGreen,              // Your signature sage green
    primaryVariant = SageGreenDark,   // Much darker for strong contrast
    secondary = WarmTan,              // Your warm tan secondary
    secondaryVariant = WarmTanDark,   // Deeper tan for definition
    background = AppBackground,       // Crisp warm white
    surface = SurfaceElevated,        // Pure white surfaces for clarity
    error = DangerRed,               // Enhanced error red
    onPrimary = PureWhite,           // High contrast white on sage
    onSecondary = PureWhite,         // High contrast white on tan
    onBackground = TextPrimary,      // Much darker text for readability
    onSurface = TextOnSurface,       // Optimized surface text
    onError = PureWhite              // High contrast on error
)

// Enhanced Dark Theme - Rich, sophisticated dark mode
private val DarkColorPalette = darkColors(
    primary = SageGreenLight,         // Brighter sage for dark backgrounds
    primaryVariant = SageGreen,       // Your original sage as accent
    secondary = WarmTanLight,         // Brighter tan for visibility
    secondaryVariant = WarmTan,       // Your original tan for depth
    background = Color(0xFF151815),   // Rich, deep forest background
    surface = Color(0xFF1F221E),      // Elevated dark surfaces
    error = Color(0xFFE57373),       // Softer error for dark theme
    onPrimary = Color(0xFF151815),   // Dark text on light sage
    onSecondary = Color(0xFF151815), // Dark text on light tan
    onBackground = Color(0xFFE8E6E1), // Warm light text
    onSurface = Color(0xFFDDD9D2),   // Slightly muted for surfaces
    onError = Color(0xFF151815)      // Dark text on error
)

@Composable
fun Save2FolderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorPalette else LightColorPalette

    MaterialTheme(
        colors = colors,
        typography = Typography,
        shapes = Shapes(),
        content = content
    )
}

// Extension functions for easy access to enhanced colors
@Composable
fun MaterialTheme.enhancedColors(): EnhancedColors = EnhancedColors()

// Enhanced color system for modern UI patterns
class EnhancedColors {
    // Surface system
    val surfaceBackground = SurfaceBackground
    val surfaceElevated = SurfaceElevated
    val surfaceAlt = SurfaceAltBackground

    // Border system
    val borderLight = BorderLight
    val borderMedium = BorderMedium
    val borderStrong = BorderStrong
    val borderSubtle = BorderSubtle

    // Text hierarchy
    val textPrimary = TextPrimary
    val textSecondary = TextSecondary
    val textTertiary = TextTertiary
    val textDisabled = TextDisabled
    val textOnSurface = TextOnSurface

    // Interactive states
    val rippleLight = RippleLight
    val rippleMedium = RippleMedium
    val rippleStrong = RippleStrong

    // Shadows and elevation
    val shadowLight = ShadowLight
    val shadowMedium = ShadowMedium
    val shadowStrong = ShadowStrong
    val shadowFocus = ShadowFocus

    // Selection and highlighting
    val selectionBackground = SelectionBackground
    val selectionBorder = SelectionBorder
    val highlightBackground = HighlightBackground
    val highlightBorder = HighlightBorder
}