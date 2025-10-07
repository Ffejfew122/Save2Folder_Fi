package com.ZouhairZApps.Save2Folder.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Brand Colors - Enhanced contrast while keeping your identity
val SageGreen = Color(0xFF97A78D)      // Main brand color - sophisticated sage
val WarmTan = Color(0xFFAA9165)        // Secondary brand color - warm earth tone
val ForestGreen = Color(0xFF4A5940)    // Deepened for better contrast - rich forest

// Extended palette - Enhanced for modern contrast standards
val SageGreenLight = Color(0xFFB8C7AD)  // Brighter light sage
val SageGreenDark = Color(0xFF6B7A62)   // Much darker sage for strong contrast
val WarmTanLight = Color(0xFFD4B788)    // Warmer, more saturated light tan
val WarmTanDark = Color(0xFF7A6642)     // Deeper tan for strong emphasis
val ForestGreenLight = Color(0xFF758066) // Balanced forest green
val ForestGreenDark = Color(0xFF3A4432)  // Very deep forest for maximum impact

// Background System - Modern layered approach
val AppBackground = Color(0xFFFCFCFB)        // Pure, crisp white with warmth
val SurfaceBackground = Color(0xFFF8F7F5)    // Slightly deeper warm surface
val SurfaceAltBackground = Color(0xFFF4F3F0)  // More pronounced surface variation
val SurfaceElevated = Color(0xFFFFFFFF)      // Pure white for elevated elements
val WarningBackground = Color(0xFFFEF6E7)    // More saturated warning background

// Border System - Stronger definition
val BorderLight = Color(0xFFDDD9D2)          // More visible light borders
val BorderMedium = Color(0xFFC8C3BA)         // New medium border for definition
val BorderStrong = Color(0xFFB5AFA4)         // Strong borders for emphasis
val BorderSubtle = Color(0xFFE8E4DF)         // Keep subtle but visible
val DividerColor = BorderMedium              // Use medium border for dividers

// Text System - Enhanced hierarchy and contrast
val TextPrimary = Color(0xFF1F2E20)          // Much darker primary text
val TextSecondary = Color(0xFF3A4432)       // Stronger secondary text
val TextTertiary = Color(0xFF5A6555)        // More defined tertiary text
val TextDisabled = Color(0xFF8B9186)        // Clearer disabled state
val TextOnSurface = Color(0xFF2A3529)       // Specific text for surfaces
val WarningText = Color(0xFF8B4513)         // Stronger warning text

// Interactive Elements - Enhanced presence
val AccentPrimary = SageGreen               // Your main sage green
val AccentSecondary = WarmTan              // Your warm tan
val AccentPurple = Color(0xFF8A9A80)       // Slightly deeper sage variant
val AccentGreen = Color(0xFF5F7E4F)        // Stronger positive green
val AccentGreenDark = Color(0xFF4D6B3E)    // Much darker success
val AccentOrange = Color(0xFFB8955A)       // Enhanced warm accent
val AccentPink = Color(0xFFD4A574)         // Keep the warm peachy tone
val DangerRed = Color(0xFFB04A47)          // Stronger, more serious red

// State Colors - Clear feedback system
val AccentSuccess = AccentGreen
val AccentSuccessDark = AccentGreenDark
val AccentWarning = Color(0xFFD4941C)      // More vibrant warning
val AccentDanger = DangerRed
val AccentInfo = Color(0xFF6B8DA6)         // New info blue with earth tones

// Foundation Colors
val PureWhite = Color(0xFFFFFFFF)
val PureBlack = Color(0xFF000000)
val NeutralGray = Color(0xFF75786F)         // Stronger neutral
val NeutralDarkGray = Color(0xFF9B9E95)     // Better contrast dark gray
val FlashYellow = Color(0xFFE6D55A)         // Keep the complementary yellow
val Transparent = Color(0x00000000)
val Unspecified = Color.Unspecified

// Component-Specific Colors - Enhanced definition

// FolderHistoryBox - Modern card design
val FolderHistoryBoxBackground = SurfaceElevated
val FolderHistoryBoxBorder = BorderMedium   // Stronger border
val FolderHistoryBoxHeaderBackground = SurfaceBackground
val FolderHistoryBoxShadow = Color(0x0A000000)  // Subtle shadow for depth
val AddFolderButtonBackground = SageGreen
val AddFolderButtonBackgroundPressed = SageGreenDark  // Pressed state
val AddFolderButtonIcon = PureWhite
val SelectRootFolderButtonBackground = ForestGreen
val SelectRootFolderButtonBackgroundPressed = ForestGreenDark
val SelectRootFolderButtonContent = PureWhite
val FolderHistoryMenuButtonBackground = SurfaceAltBackground  // More defined
val FolderHistoryMenuButtonBackgroundPressed = BorderLight
val FolderHistoryMenuButtonIcon = TextSecondary  // Stronger icon color

// PhotoPreviewStrip - Enhanced visual hierarchy
val PhotoPreviewStripHeaderBackground = SurfaceBackground
val PhotoPreviewStripIconBackground = SageGreen.copy(alpha = 0.15f)  // Slightly stronger
val PhotoPreviewStripIcon = SageGreenDark      // Darker for better contrast
val PhotoPreviewStripCancelChipBackground = WarmTanLight.copy(alpha = 0.4f)
val PhotoPreviewStripCancelChipBackgroundPressed = WarmTanLight.copy(alpha = 0.6f)
val PhotoPreviewStripCancelChipText = ForestGreenDark  // Much stronger text
val PhotoPreviewStripTitleText = TextPrimary
val PhotoPreviewStripSubtitleText = TextSecondary  // Upgraded from tertiary
val PhotoPreviewStripInactiveIcon = TextTertiary
val PhotoPreviewStripLoadingIndicator = SageGreenDark  // Stronger loading indicator
val PhotoPreviewEditButtonBackground = SurfaceAltBackground  // More defined
val PhotoPreviewEditButtonBackgroundPressed = BorderLight
val PhotoPreviewEditButtonIcon = TextSecondary  // Clear icon visibility

// Elevation and Shadows - Modern depth system
val ShadowLight = Color(0x05000000)         // Very subtle shadow
val ShadowMedium = Color(0x08000000)        // Card shadows
val ShadowStrong = Color(0x0D000000)        // Dialog/modal shadows
val ShadowFocus = SageGreen.copy(alpha = 0.25f)  // Focus ring color

// Interactive States - Complete feedback system
val RippleLight = SageGreen.copy(alpha = 0.12f)
val RippleMedium = SageGreen.copy(alpha = 0.20f)
val RippleStrong = SageGreen.copy(alpha = 0.28f)

// Selection and Highlight
val SelectionBackground = SageGreen.copy(alpha = 0.08f)
val SelectionBorder = SageGreen.copy(alpha = 0.3f)
val HighlightBackground = WarmTan.copy(alpha = 0.12f)
val HighlightBorder = WarmTan.copy(alpha = 0.4f)