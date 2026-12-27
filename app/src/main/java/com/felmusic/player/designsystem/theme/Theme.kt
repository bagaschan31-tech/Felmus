package com.felmusic.player.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class FelGlassColors(
    val isDark: Boolean,
    val glassSurfaceTop: Color,
    val glassSurfaceBottom: Color,
    val glassElevatedSurface: Color,
    val glassBorderHighlight: Color,
    val glassBorderEdge: Color,
    val shadowTint: Color,
    val orbLavender: Color,
    val orbSoftPink: Color,
    val orbBabyBlue: Color,
    val orbMint: Color,
    val orbCream: Color,
    val orbPeach: Color,
    val subtleText: Color,
    val navIndicatorFill: Color,
    val chipFill: Color
)

private val LightGlassColors = FelGlassColors(
    isDark = false,
    glassSurfaceTop = Color(0xCCFFFFFF),
    glassSurfaceBottom = Color(0x99FBF9FE),
    glassElevatedSurface = Color(0xE0FFFFFF),
    glassBorderHighlight = Color(0xF2FFFFFF),
    glassBorderEdge = Color(0x70D8CCFF),
    shadowTint = Color(0x308B78C9),
    orbLavender = FelColors.Lavender,
    orbSoftPink = FelColors.SoftPink,
    orbBabyBlue = FelColors.BabyBlue,
    orbMint = FelColors.Mint,
    orbCream = FelColors.Cream,
    orbPeach = FelColors.Peach,
    subtleText = FelColors.SecondaryTextLight,
    navIndicatorFill = Color(0xB8D8CCFF),
    chipFill = Color(0x88FFFFFF)
)

private val DarkGlassColors = FelGlassColors(
    isDark = true,
    glassSurfaceTop = Color(0xBA2B2640),
    glassSurfaceBottom = Color(0x9E1E1A2E),
    glassElevatedSurface = Color(0xD6262139),
    glassBorderHighlight = Color(0x47FFFFFF),
    glassBorderEdge = Color(0x38D8CCFF),
    shadowTint = Color(0x66090710),
    orbLavender = FelColors.LavenderGlowDark,
    orbSoftPink = FelColors.SoftPinkGlowDark,
    orbBabyBlue = FelColors.BabyBlueGlowDark,
    orbMint = FelColors.MintGlowDark,
    orbCream = Color(0xFF3E352B),
    orbPeach = Color(0xFF4B302C),
    subtleText = FelColors.SecondaryTextDark,
    navIndicatorFill = Color(0x47D8CCFF),
    chipFill = Color(0x52312B48)
)

val LocalFelGlassColors = staticCompositionLocalOf { LightGlassColors }

private val LightColorScheme = lightColorScheme(
    primary = FelColors.LavenderDeep,
    onPrimary = Color.White,
    primaryContainer = FelColors.Lavender,
    onPrimaryContainer = FelColors.PrimaryTextLight,
    secondary = FelColors.SoftPinkDeep,
    onSecondary = Color.White,
    secondaryContainer = FelColors.SoftPink,
    onSecondaryContainer = FelColors.PrimaryTextLight,
    tertiary = FelColors.MintDeep,
    onTertiary = Color.White,
    tertiaryContainer = FelColors.Mint,
    onTertiaryContainer = FelColors.PrimaryTextLight,
    background = FelColors.BackgroundLight,
    onBackground = FelColors.PrimaryTextLight,
    surface = Color(0xFFFDFBFF),
    onSurface = FelColors.PrimaryTextLight,
    surfaceVariant = Color(0xFFECE6F7),
    onSurfaceVariant = FelColors.SecondaryTextLight,
    outline = Color(0xFFD5CBEB),
    outlineVariant = Color(0xFFEAE3F7)
)

private val DarkColorScheme = darkColorScheme(
    primary = FelColors.Lavender,
    onPrimary = Color(0xFF231942),
    primaryContainer = FelColors.LavenderGlowDark,
    onPrimaryContainer = FelColors.PrimaryTextDark,
    secondary = FelColors.SoftPink,
    onSecondary = Color(0xFF3B1A2D),
    secondaryContainer = FelColors.SoftPinkGlowDark,
    onSecondaryContainer = FelColors.PrimaryTextDark,
    tertiary = FelColors.Mint,
    onTertiary = Color(0xFF103528),
    tertiaryContainer = FelColors.MintGlowDark,
    onTertiaryContainer = FelColors.PrimaryTextDark,
    background = FelColors.BackgroundDark,
    onBackground = FelColors.PrimaryTextDark,
    surface = FelColors.SurfaceDark,
    onSurface = FelColors.PrimaryTextDark,
    surfaceVariant = FelColors.SurfaceVariantDark,
    onSurfaceVariant = FelColors.SecondaryTextDark,
    outline = Color(0xFF474162),
    outlineVariant = Color(0xFF302B45)
)

object FelMusicThemeTokens {
    val glassColors: FelGlassColors
        @Composable
        get() = LocalFelGlassColors.current
}

@Composable
fun FelMusicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val glassColors = if (darkTheme) DarkGlassColors else LightGlassColors

    CompositionLocalProvider(LocalFelGlassColors provides glassColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FelTypography,
            shapes = FelShapes,
            content = content
        )
    }
}
