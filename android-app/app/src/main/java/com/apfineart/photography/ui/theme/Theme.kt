package com.apfineart.photography.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Legacy constant aliases kept for clean compatibility
val ObsidianBlack = Color(0xFF070709)
val DeepSurface = Color(0xFF0E0E13)
val CharcoalSurface = Color(0xFF14141B)
val CardElevated = Color(0xFF1B1B24)
val AntiqueGold = Color(0xFFD4AF37)
val RimLightGold = Color(0xFFF0D478)
val IvoryWhite = Color(0xFFF8F7F3)
val SilverMuted = Color(0xFF9F9DA8)
val EmeraldSuccess = Color(0xFF34D399)
val AmberWarning = Color(0xFFFBBF24)
val RoseDanger = Color(0xFFF87171)
val SkyInfo = Color(0xFF60A5FA)

@Immutable
data class StudioPalette(
    val isDark: Boolean,
    val bg: Color,
    val bgSecondary: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val fieldFill: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val headerInk: Color,
    val accent: Color,
    val accentLight: Color,
    val onAccent: Color,
    val ink: Color,
    val muted: Color,
    val glassBg: Color,
    val glassEdge: Color,
    val orbA: Color,
    val orbB: Color,
    val cardRadius: Dp,
    val isFrosted: Boolean,
    val showOrbs: Boolean
) {
    val accentBrush: Brush get() = Brush.linearGradient(listOf(accentLight, accent))
    val headerBrush: Brush get() = Brush.linearGradient(listOf(headerStart, headerEnd))
    val cardStrokeBrush: Brush
        get() = Brush.verticalGradient(
            listOf(
                glassEdge,
                accent.copy(alpha = if (isDark) 0.18f else 0.22f),
                glassEdge.copy(alpha = 0.25f)
            )
        )
    val featuredStrokeBrush: Brush
        get() = Brush.verticalGradient(
            listOf(
                accentLight.copy(alpha = 0.85f),
                accent.copy(alpha = 0.45f),
                accent.copy(alpha = 0.15f)
            )
        )
}

fun paletteFor(settings: AppearanceSettings): StudioPalette {
    val radius = settings.cornerPreset.cardDp.dp
    val frosted = settings.glassMode == GlassStyleMode.FROSTED_GLASS
    val orbs = settings.ambientOrbs

    return when (settings.theme) {
        StudioThemePreset.OBSIDIAN_GOLD -> StudioPalette(
            isDark = true,
            bg = Color(0xFF070709),
            bgSecondary = Color(0xFF100F14),
            surface = Color(0xFF14141B),
            surfaceElevated = Color(0xFF1C1C26),
            fieldFill = Color(0xFF0B0B10),
            headerStart = Color(0xFF161310),
            headerEnd = Color(0xFF0B0B0F),
            headerInk = Color(0xFFF8F7F3),
            accent = Color(0xFFD4AF37),
            accentLight = Color(0xFFF2D67B),
            onAccent = Color(0xFF08080A),
            ink = Color(0xFFF8F7F3),
            muted = Color(0xFFA09EA9),
            glassBg = if (frosted) Color(0xCC16161F) else Color(0xFF16161F),
            glassEdge = Color(0x38FFFFFF),
            orbA = Color(0x28D4AF37),
            orbB = Color(0x1CF2D67B),
            cardRadius = radius,
            isFrosted = frosted,
            showOrbs = orbs
        )

        StudioThemePreset.FOREST_CREAM -> StudioPalette(
            isDark = false,
            bg = Color(0xFFF7F1DE),
            bgSecondary = Color(0xFFEEE5CB),
            surface = Color(0xFFFFFDF5),
            surfaceElevated = Color(0xFFF6EFDA),
            fieldFill = Color(0xFFF4ECD4),
            headerStart = Color(0xFF0F2415),
            headerEnd = Color(0xFF1F4A2A),
            headerInk = Color(0xFFFFFDF5),
            accent = Color(0xFF1F4A2A),
            accentLight = Color(0xFF33723F),
            onAccent = Color(0xFFFFFFFF),
            ink = Color(0xFF1B2A1E),
            muted = Color(0xFF636E5E),
            glassBg = if (frosted) Color(0xD9FFFDF5) else Color(0xFFFFFDF5),
            glassEdge = Color(0xDCE3D9B8),
            orbA = Color(0x2433723F),
            orbB = Color(0x26B8923A),
            cardRadius = radius,
            isFrosted = frosted,
            showOrbs = orbs
        )

        StudioThemePreset.MIDNIGHT_EMERALD -> StudioPalette(
            isDark = true,
            bg = Color(0xFF0E1613),
            bgSecondary = Color(0xFF14201B),
            surface = Color(0xFF182520),
            surfaceElevated = Color(0xFF20312A),
            fieldFill = Color(0xFF101A16),
            headerStart = Color(0xFF162C22),
            headerEnd = Color(0xFF0D1914),
            headerInk = Color(0xFFF2FBF6),
            accent = Color(0xFF6BBF94),
            accentLight = Color(0xFF9BE0BC),
            onAccent = Color(0xFF0B1A13),
            ink = Color(0xFFF1F8F4),
            muted = Color(0xFF93AD9F),
            glassBg = if (frosted) Color(0xCC1B2B24) else Color(0xFF1B2B24),
            glassEdge = Color(0x36BBE6CF),
            orbA = Color(0x246BBF94),
            orbB = Color(0x1FD4AF37),
            cardRadius = radius,
            isFrosted = frosted,
            showOrbs = orbs
        )

        StudioThemePreset.ROYAL_ROSE -> StudioPalette(
            isDark = true,
            bg = Color(0xFF110B0E),
            bgSecondary = Color(0xFF1A1116),
            surface = Color(0xFF21161C),
            surfaceElevated = Color(0xFF2B1D25),
            fieldFill = Color(0xFF150E12),
            headerStart = Color(0xFF331824),
            headerEnd = Color(0xFF180C12),
            headerInk = Color(0xFFFFF5F8),
            accent = Color(0xFFD88CA0),
            accentLight = Color(0xFFF2B6C5),
            onAccent = Color(0xFF160B10),
            ink = Color(0xFFFDF4F7),
            muted = Color(0xFFB59BA4),
            glassBg = if (frosted) Color(0xCC24181F) else Color(0xFF24181F),
            glassEdge = Color(0x38F2B6C5),
            orbA = Color(0x26D88CA0),
            orbB = Color(0x1CD4AF37),
            cardRadius = radius,
            isFrosted = frosted,
            showOrbs = orbs
        )

        StudioThemePreset.IVORY_GALLERY -> StudioPalette(
            isDark = false,
            bg = Color(0xFFF5F4F0),
            bgSecondary = Color(0xFFEBE9E2),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFF9F8F5),
            fieldFill = Color(0xFFF0EEE8),
            headerStart = Color(0xFF141418),
            headerEnd = Color(0xFF23222A),
            headerInk = Color(0xFFFFFFFF),
            accent = Color(0xFFB8923A),
            accentLight = Color(0xFFD4AF37),
            onAccent = Color(0xFFFFFFFF),
            ink = Color(0xFF141418),
            muted = Color(0xFF6B6A72),
            glassBg = if (frosted) Color(0xDBFFFFFF) else Color(0xFFFFFFFF),
            glassEdge = Color(0xD9E2DDD0),
            orbA = Color(0x24D4AF37),
            orbB = Color(0x18141418),
            cardRadius = radius,
            isFrosted = frosted,
            showOrbs = orbs
        )
    }
}

val LocalStudioPalette = staticCompositionLocalOf { paletteFor(AppearanceSettings()) }

@Composable
fun APFineArtTheme(
    settings: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    val target = paletteFor(settings)
    val animSpec = tween<Color>(durationMillis = 360)

    val bg by animateColorAsState(target.bg, animSpec, label = "bg")
    val surface by animateColorAsState(target.surface, animSpec, label = "surface")
    val surfaceElev by animateColorAsState(target.surfaceElevated, animSpec, label = "elev")
    val accent by animateColorAsState(target.accent, animSpec, label = "accent")
    val accentLight by animateColorAsState(target.accentLight, animSpec, label = "accentL")
    val ink by animateColorAsState(target.ink, animSpec, label = "ink")
    val muted by animateColorAsState(target.muted, animSpec, label = "muted")
    val glassBg by animateColorAsState(target.glassBg, animSpec, label = "glass")

    val livePalette = target.copy(
        bg = bg,
        surface = surface,
        surfaceElevated = surfaceElev,
        accent = accent,
        accentLight = accentLight,
        ink = ink,
        muted = muted,
        glassBg = glassBg
    )

    val m3Colors = if (livePalette.isDark) {
        darkColorScheme(
            primary = livePalette.accent,
            onPrimary = livePalette.onAccent,
            secondary = livePalette.accentLight,
            onSecondary = livePalette.onAccent,
            background = livePalette.bg,
            onBackground = livePalette.ink,
            surface = livePalette.surface,
            onSurface = livePalette.ink,
            surfaceVariant = livePalette.surfaceElevated,
            onSurfaceVariant = livePalette.muted,
            outline = livePalette.accent.copy(alpha = 0.4f),
            error = RoseDanger
        )
    } else {
        lightColorScheme(
            primary = livePalette.accent,
            onPrimary = livePalette.onAccent,
            secondary = livePalette.accentLight,
            onSecondary = livePalette.onAccent,
            background = livePalette.bg,
            onBackground = livePalette.ink,
            surface = livePalette.surface,
            onSurface = livePalette.ink,
            surfaceVariant = livePalette.surfaceElevated,
            onSurfaceVariant = livePalette.muted,
            outline = livePalette.accent.copy(alpha = 0.4f),
            error = RoseDanger
        )
    }

    val typography = Typography(
        headlineLarge = TextStyle(
            fontFamily = FontFamily.Serif,
            fontSize = 31.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.6).sp,
            lineHeight = 36.sp,
            color = livePalette.ink
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.Serif,
            fontSize = 25.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.4).sp,
            lineHeight = 30.sp,
            color = livePalette.ink
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.Serif,
            fontSize = 21.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
            color = livePalette.ink
        ),
        titleMedium = TextStyle(
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = livePalette.ink
        ),
        bodyMedium = TextStyle(
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 19.sp,
            color = livePalette.muted
        ),
        labelMedium = TextStyle(
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp
        )
    )

    CompositionLocalProvider(LocalStudioPalette provides livePalette) {
        MaterialTheme(
            colorScheme = m3Colors,
            typography = typography,
            content = content
        )
    }
}
