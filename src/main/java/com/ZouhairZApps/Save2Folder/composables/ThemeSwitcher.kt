package com.ZouhairZApps.Save2Folder.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Public theme selector ----------------------------------------------------
enum class AppTheme { DEFAULT, NATURE, EARTH }

// Expose which theme type is active (if you branch on type anywhere)
val LocalAppTheme = compositionLocalOf { AppTheme.DEFAULT }

// App-specific extended palette carried via CompositionLocal
@Immutable
data class ExtendedColors(

    val AccentPurple: Color,
    val AccentGreen: Color,
    val AccentGreenDark: Color,
    val AccentOrange: Color,

    val PureWhite: Color,
    val PureBlack: Color,
    val NeutralGray: Color,

    val TextPrimary: Color,
    val TextSecondary: Color,
    val TextTertiary: Color,

    val SurfaceBackground: Color,
    val SurfaceAltBackground: Color,
    val AppBackground: Color,

    val BorderLight: Color,

    val WarningBackground: Color,
    val WarningText: Color,

    val FolderHistoryBoxBackground: Color,
    val FolderHistoryBoxBorder: Color,
    val FolderHistoryBoxHeaderBackground: Color,

    val SelectRootFolderButtonBackground: Color,
    val SelectRootFolderButtonContent: Color,

    val AddFolderButtonBackground: Color,
    val AddFolderButtonIcon: Color,

    val FolderHistoryMenuButtonBackground: Color,
    val FolderHistoryMenuButtonIcon: Color,
    val PhotoPreviewIconBackground: Color,

    val PhotoPreviewEditButtonBackground: Color,

    val Transparent: Color,
    val Unspecified: Color,

)

val LocalExtendedColors = compositionLocalOf<ExtendedColors> {
    // Safe default = your DEFAULT palette
    ExtendedColors(
        AccentPurple = AccentPurple,
        AccentGreen = AccentGreen,
        AccentGreenDark = AccentGreenDark,
        AccentOrange = AccentOrange,


        PureWhite = PureWhite,
        PureBlack = PureBlack,
        NeutralGray = NeutralGray,

        TextPrimary = TextPrimary,
        TextSecondary = TextSecondary,
        TextTertiary = TextTertiary,

        SurfaceBackground = SurfaceBackground,
        SurfaceAltBackground = SurfaceAltBackground,
        AppBackground = AppBackground,

        BorderLight = BorderLight,

        WarningBackground = WarningBackground,
        WarningText = WarningText,

        FolderHistoryBoxBackground = FolderHistoryBoxBackground,
        FolderHistoryBoxBorder = FolderHistoryBoxBorder,
        FolderHistoryBoxHeaderBackground = FolderHistoryBoxHeaderBackground,

        SelectRootFolderButtonBackground = SelectRootFolderButtonBackground,
        SelectRootFolderButtonContent = SelectRootFolderButtonContent,

        AddFolderButtonBackground = AddFolderButtonBackground,
        AddFolderButtonIcon = AddFolderButtonIcon,

        FolderHistoryMenuButtonBackground = FolderHistoryMenuButtonBackground,
        FolderHistoryMenuButtonIcon = FolderHistoryMenuButtonIcon,
        PhotoPreviewEditButtonBackground = BorderLight,
        PhotoPreviewIconBackground = PhotoPreviewStripIconBackground,

        Transparent = Transparent,
        Unspecified = Unspecified
    )
}

// --- Provider -----------------------------------------------------------------
@Composable
fun AppThemeProvider(
    theme: AppTheme = AppTheme.DEFAULT,
    content: @Composable () -> Unit
) {
    when (theme) {
        AppTheme.DEFAULT -> {
            Save2FolderTheme {
                CompositionLocalProvider(
                    LocalAppTheme provides AppTheme.DEFAULT,
                    LocalExtendedColors provides extendedColorsDefault()
                ) { content() }
            }
        }
        AppTheme.NATURE -> {
            // Nature palette removed in new setup. Alias to DEFAULT to avoid crashes.
            Save2FolderTheme {
                CompositionLocalProvider(
                    LocalAppTheme provides AppTheme.NATURE,
                    LocalExtendedColors provides extendedColorsDefault()
                ) { content() }
            }
        }
        AppTheme.EARTH -> {
            EarthToneTheme {
                CompositionLocalProvider(
                    LocalAppTheme provides AppTheme.EARTH,
                    LocalExtendedColors provides extendedColorsEarth()
                ) { content() }
            }
        }
    }
}

// --- Per-theme ExtendedColors mappings ----------------------------------------
private fun extendedColorsDefault() = ExtendedColors(
    AccentPurple = AccentPurple,
    AccentGreen = AccentGreen,
    AccentGreenDark = AccentGreenDark,
    AccentOrange = AccentOrange,

    PureWhite = PureWhite,
    PureBlack = PureBlack,
    NeutralGray = NeutralGray,

    TextPrimary = TextPrimary,
    TextSecondary = TextSecondary,
    TextTertiary = TextTertiary,

    SurfaceBackground = SurfaceBackground,
    SurfaceAltBackground = SurfaceAltBackground,
    AppBackground = AppBackground,

    BorderLight = BorderLight,

    WarningBackground = WarningBackground,
    WarningText = WarningText,

    FolderHistoryBoxBackground = FolderHistoryBoxBackground,
    FolderHistoryBoxBorder = FolderHistoryBoxBorder,
    FolderHistoryBoxHeaderBackground = FolderHistoryBoxHeaderBackground,

    SelectRootFolderButtonBackground = SelectRootFolderButtonBackground,
    SelectRootFolderButtonContent = SelectRootFolderButtonContent,

    AddFolderButtonBackground = AddFolderButtonBackground,
    AddFolderButtonIcon = AddFolderButtonIcon,

    FolderHistoryMenuButtonBackground = FolderHistoryMenuButtonBackground,
    FolderHistoryMenuButtonIcon = FolderHistoryMenuButtonIcon,
    PhotoPreviewEditButtonBackground = PhotoPreviewEditButtonBackground,
    PhotoPreviewIconBackground = PhotoPreviewStripIconBackground,



    Transparent = Transparent,
    Unspecified = Unspecified
)

private fun extendedColorsEarth() = ExtendedColors(
    AccentPurple = AccentPrimaryEarth,       // sensible fallback
    AccentGreen = AccentPrimaryEarth,
    AccentGreenDark = WarmTaupeDark,
    AccentOrange = AccentOrangeEarth,

    PureWhite = PureWhiteEarth,
    PureBlack = PureBlackEarth,
    NeutralGray = NeutralGrayEarth,

    TextPrimary = TextPrimaryEarth,
    TextSecondary = TextSecondaryEarth,
    TextTertiary = TextTertiaryEarth,

    SurfaceBackground = SurfaceBackgroundEarth,
    SurfaceAltBackground = SurfaceAltBackgroundEarth,
    AppBackground = AppBackgroundEarth,

    BorderLight = BorderLightEarth,

    WarningBackground = WarningBackgroundEarth,
    WarningText = WarningTextEarth,

    FolderHistoryBoxBackground = FolderHistoryBoxBackgroundEarth,
    FolderHistoryBoxBorder = FolderHistoryBoxBorderEarth,
    FolderHistoryBoxHeaderBackground = FolderHistoryBoxHeaderBackgroundEarth,

    SelectRootFolderButtonBackground = SelectRootFolderButtonBackgroundEarth,
    SelectRootFolderButtonContent = SelectRootFolderButtonContentEarth,

    AddFolderButtonBackground = AddFolderButtonBackgroundEarth,
    AddFolderButtonIcon = AddFolderButtonIconEarth,

    FolderHistoryMenuButtonBackground = FolderHistoryMenuButtonBackgroundEarth,
    FolderHistoryMenuButtonIcon = FolderHistoryMenuButtonIconEarth,
    PhotoPreviewEditButtonBackground = PhotoPreviewEditButtonBackgroundEarth,
    PhotoPreviewIconBackground = PhotoPreviewIconBackgroundEarth,

    Transparent = TransparentEarth,
    Unspecified = UnspecifiedEarth
)

// --- App-facing API -----------------------------------------------------------
object ThemeColors {
    val PhotoPreviewIconBackground: Color @Composable get() = LocalExtendedColors.current.PhotoPreviewIconBackground

    val PhotoPreviewEditButtonBackground: Color @Composable get() = LocalExtendedColors.current.PhotoPreviewEditButtonBackground

    val AccentPurple: Color @Composable get() = LocalExtendedColors.current.AccentPurple
    val AccentGreen: Color @Composable get() = LocalExtendedColors.current.AccentGreen
    val AccentGreenDark: Color @Composable get() = LocalExtendedColors.current.AccentGreenDark
    val AccentOrange: Color @Composable get() = LocalExtendedColors.current.AccentOrange

    val PureWhite: Color @Composable get() = LocalExtendedColors.current.PureWhite
    val PureBlack: Color @Composable get() = LocalExtendedColors.current.PureBlack
    val NeutralGray: Color @Composable get() = LocalExtendedColors.current.NeutralGray


    val TextPrimary: Color @Composable get() = LocalExtendedColors.current.TextPrimary
    val TextSecondary: Color @Composable get() = LocalExtendedColors.current.TextSecondary
    val TextTertiary: Color @Composable get() = LocalExtendedColors.current.TextTertiary

    val SurfaceBackground: Color @Composable get() = LocalExtendedColors.current.SurfaceBackground
    val SurfaceAltBackground: Color @Composable get() = LocalExtendedColors.current.SurfaceAltBackground
    val AppBackground: Color @Composable get() = LocalExtendedColors.current.AppBackground

    val BorderLight: Color @Composable get() = LocalExtendedColors.current.BorderLight

    val WarningBackground: Color @Composable get() = LocalExtendedColors.current.WarningBackground
    val WarningText: Color @Composable get() = LocalExtendedColors.current.WarningText

    val FolderHistoryBoxBackground: Color @Composable get() = LocalExtendedColors.current.FolderHistoryBoxBackground
    val FolderHistoryBoxBorder: Color @Composable get() = LocalExtendedColors.current.FolderHistoryBoxBorder
    val FolderHistoryBoxHeaderBackground: Color @Composable get() = LocalExtendedColors.current.FolderHistoryBoxHeaderBackground

    val SelectRootFolderButtonBackground: Color @Composable get() = LocalExtendedColors.current.SelectRootFolderButtonBackground
    val SelectRootFolderButtonContent: Color @Composable get() = LocalExtendedColors.current.SelectRootFolderButtonContent

    val AddFolderButtonBackground: Color @Composable get() = LocalExtendedColors.current.AddFolderButtonBackground
    val AddFolderButtonIcon: Color @Composable get() = LocalExtendedColors.current.AddFolderButtonIcon

    val FolderHistoryMenuButtonBackground: Color @Composable get() = LocalExtendedColors.current.FolderHistoryMenuButtonBackground
    val FolderHistoryMenuButtonIcon: Color @Composable get() = LocalExtendedColors.current.FolderHistoryMenuButtonIcon

    val Transparent: Color @Composable get() = LocalExtendedColors.current.Transparent
    val Unspecified: Color @Composable get() = LocalExtendedColors.current.Unspecified
}
