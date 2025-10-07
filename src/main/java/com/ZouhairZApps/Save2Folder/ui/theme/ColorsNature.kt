package com.ZouhairZApps.Save2Folder.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Brand Colors - Earth tone inspired palette from Coolors.co
val WarmTaupe = Color(0xFFA39594)             // Main brand color - sophisticated warm taupe
val CharcoalBrown = Color(0xFF6E675F)         // Secondary brand color - rich charcoal brown
val GoldenAmber = Color(0xFFE3B23C)           // Accent brand color - warm golden amber
val ParchmentBeige = Color(0xFFEDEBD7)        // Light brand color - soft parchment beige
val EspressoBrown = Color(0xFF423E37)         // Dark brand color - deep espresso brown

// Extended palette derived from your brand colors
val WarmTaupeLight = Color(0xFFB5AAA9)        // Lighter taupe for subtle backgrounds
val WarmTaupeDark = Color(0xFF8F807F)         // Darker taupe for emphasis
val WarmTaupeDeep = Color(0xFF7A6B6A)         // Deep taupe for strong emphasis
val CharcoalBrownLight = Color(0xFF857C73)    // Lighter charcoal brown
val CharcoalBrownDark = Color(0xFF5A514B)     // Darker charcoal brown for emphasis
val CharcoalBrownDeep = Color(0xFF4A423D)     // Deep charcoal brown
val GoldenAmberLight = Color(0xFFE8C05A)      // Lighter golden amber
val GoldenAmberDark = Color(0xFFD49F1E)       // Darker golden amber for emphasis
val GoldenAmberDeep = Color(0xFFC28B0A)       // Deep golden amber
val ParchmentBeigeLight = Color(0xFFF2F0E3)   // Lighter parchment beige
val ParchmentBeigeDark = Color(0xFFE0DDC8)    // Darker parchment beige
val EspressoBrownLight = Color(0xFF564F46)    // Lighter espresso brown
val EspressoBrownDark = Color(0xFF36322B)     // Darker espresso brown

// Neutral colors - Inspired by earth tones
val AppBackgroundEarth = Color(0xFFFBFAF7)            // Very light warm background
val SurfaceBackgroundEarth = Color(0xFFF5F3EE)        // Light warm surface
val SurfaceAltBackgroundEarth = Color(0xFFEFECE5)     // Alternate warm surface
val WarningBackgroundEarth = Color(0xFFF8F6F1)        // Warm warning background

val BorderLightEarth = Color(0xFFE0DDC8)              // Light parchment border
val BorderSubtleEarth = Color(0xFFEFECE5)             // Extra subtle border
val DividerColorEarth = BorderLightEarth               // Consistent divider color

// Text colors - Enhanced contrast with earth palette
val TextPrimaryEarth = Color(0xFF423E37)              // Deep espresso for primary text
val TextSecondaryEarth = Color(0xFF5A514B)            // Charcoal brown for secondary text
val TextTertiaryEarth = Color(0xFF6E675F)             // Charcoal brown for tertiary text
val TextDisabledEarth = Color(0xFF8F807F)             // Disabled text (warm taupe)
val WarningTextEarth = Color(0xFF6E675F)              // Charcoal brown for warnings

// Accent colors - Harmonized with earth palette
val AccentPrimaryEarth = WarmTaupe                     // Main warm taupe
val AccentSecondaryEarth = CharcoalBrown               // Rich charcoal brown
val AccentGoldenEarth = GoldenAmber                    // Warm golden amber
val AccentGreenEarth = Color(0xFF8B9456)               // Earth-toned green (olive)
val AccentGreenDarkEarth = Color(0xFF6B7339)           // Darker olive green
val AccentOrangeEarth = Color(0xFFD4954A)              // Warm earth orange
val AccentPinkEarth = Color(0xFFC49B94)                // Dusty rose that complements earth tones
val DangerRedEarth = Color(0xFFC67B5C)                 // Muted terracotta red

// Legacy color mappings for compatibility
val AccentSuccessEarth = AccentGreenEarth
val AccentSuccessDarkEarth = AccentGreenDarkEarth
val AccentWarningEarth = GoldenAmber                   // Golden amber for warnings
val AccentDangerEarth = DangerRedEarth

// Base colors
val PureWhiteEarth = Color(0xFFFFFFFF)
val PureBlackEarth = Color(0xFF000000)
val NeutralGrayEarth = Color(0xFF9B8F87)               // Natural gray with warm tint
val NeutralDarkGrayEarth = Color(0xFF6E675F)           // Dark gray with earth tint
val FlashYellowEarth = Color(0xFFF2F0E3)               // Soft parchment yellow
val TransparentEarth = Color(0x00000000)
val UnspecifiedEarth = Color.Unspecified

// FolderHistoryBox colors - Updated with earth palette
val FolderHistoryBoxBackgroundEarth = PureWhiteEarth
val FolderHistoryBoxBorderEarth = BorderLightEarth
val FolderHistoryBoxHeaderBackgroundEarth = SurfaceBackgroundEarth
val AddFolderButtonBackgroundEarth = AccentPrimaryEarth              // Warm taupe
val AddFolderButtonIconEarth = PureWhiteEarth
val SelectRootFolderButtonBackgroundEarth = CharcoalBrown            // Rich charcoal brown
val SelectRootFolderButtonContentEarth = PureWhiteEarth
val FolderHistoryMenuButtonBackgroundEarth = SurfaceAltBackgroundEarth
val FolderHistoryMenuButtonIconEarth = TextTertiaryEarth

// PhotoPreviewStrip colors - Updated with earth palette
val PhotoPreviewStripHeaderBackgroundEarth = SurfaceBackgroundEarth
val PhotoPreviewStripIconBackgroundEarth = AccentPrimaryEarth.copy(alpha = 0.12f)  // Subtle warm taupe tint
val PhotoPreviewStripIconEarth = AccentPrimaryEarth                  // Warm taupe
val PhotoPreviewStripCancelChipBackgroundEarth = ParchmentBeigeLight.copy(alpha = 0.6f)  // Soft parchment background
val PhotoPreviewStripCancelChipTextEarth = CharcoalBrown
val PhotoPreviewStripTitleTextEarth = TextPrimaryEarth
val PhotoPreviewStripSubtitleTextEarth = TextTertiaryEarth
val PhotoPreviewStripInactiveIconEarth = TextTertiaryEarth
val PhotoPreviewStripLoadingIndicatorEarth = AccentPrimaryEarth
val PhotoPreviewEditButtonBackgroundEarth = FolderHistoryMenuButtonBackgroundEarth
val PhotoPreviewIconBackgroundEarth = FolderHistoryMenuButtonBackgroundEarth// Warm taupe