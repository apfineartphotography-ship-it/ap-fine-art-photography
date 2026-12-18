package com.apfineart.photography.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBlack = Color(0xFF08080A)
val CharcoalSurface = Color(0xFF131318)
val CardElevated = Color(0xFF1A1A22)
val AntiqueGold = Color(0xFFD4AF37)
val RimLightGold = Color(0xFFE8CA67)
val IvoryWhite = Color(0xFFF7F6F2)
val SilverMuted = Color(0xFFA2A0AA)
val EmeraldSuccess = Color(0xFF34D399)
val AmberWarning = Color(0xFFFBBF24)
val RoseDanger = Color(0xFFF87171)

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
    outline = Color(0x47D4AF37),
    error = RoseDanger
)

@Composable
fun APFineArtTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuxuryDarkColors,
        content = content
    )
}
