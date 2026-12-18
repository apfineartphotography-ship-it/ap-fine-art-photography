package com.apfineart.photography.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// One UI 9.5 Dark Luxury Obsidian & Champagne Gold Palette
val ObsidianBlack = Color(0xFF070709)
val DeepSurface = Color(0xFF0E0E13)
val CharcoalSurface = Color(0xFF14141B)
val CardElevated = Color(0xFF1B1B24)
val PillGlassFill = Color(0xEB15151D)
val FieldFillDark = Color(0xFF0C0C11)

val AntiqueGold = Color(0xFFD4AF37)
val RimLightGold = Color(0xFFF0D478)
val ChampagneSoft = Color(0x33D4AF37)
val GlassBorderSubtle = Color(0x1EFFFFFF)
val GoldBorderSubtle = Color(0x55D4AF37)

val IvoryWhite = Color(0xFFF8F7F3)
val SilverMuted = Color(0xFF9F9DA8)
val EmeraldSuccess = Color(0xFF34D399)
val AmberWarning = Color(0xFFFBBF24)
val RoseDanger = Color(0xFFF87171)
val SkyInfo = Color(0xFF60A5FA)

val GoldButtonBrush = Brush.horizontalGradient(
    colors = listOf(RimLightGold, AntiqueGold)
)

val GlassCardStrokeBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0x33FFFFFF),
        Color(0x14D4AF37),
        Color(0x08FFFFFF)
    )
)

val FeaturedGoldStrokeBrush = Brush.verticalGradient(
    colors = listOf(
        RimLightGold.copy(alpha = 0.75f),
        AntiqueGold.copy(alpha = 0.35f),
        Color(0x14D4AF37)
    )
)

private val LuxuryDarkColors = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = ObsidianBlack,
    secondary = RimLightGold,
    onSecondary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryWhite,
    surface = CharcoalSurface,
    onSurface = IvoryWhite,
    surfaceVariant = CardElevated,
    onSurfaceVariant = SilverMuted,
    outline = GoldBorderSubtle,
    error = RoseDanger
)

private val OneUiTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp,
        lineHeight = 36.sp,
        color = IvoryWhite
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
        lineHeight = 30.sp,
        color = IvoryWhite
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp,
        color = IvoryWhite
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = IvoryWhite
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = SilverMuted
    ),
    labelMedium = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp
    )
)

@Composable
fun APFineArtTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuxuryDarkColors,
        typography = OneUiTypography,
        content = content
    )
}
