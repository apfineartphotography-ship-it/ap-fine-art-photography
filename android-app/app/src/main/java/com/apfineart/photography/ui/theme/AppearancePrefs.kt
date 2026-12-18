package com.apfineart.photography.ui.theme

import android.content.Context
import androidx.compose.runtime.Immutable

enum class StudioThemePreset(val label: String, val isDark: Boolean) {
    OBSIDIAN_GOLD("Obsidian Gold", true),
    FOREST_CREAM("Forest Cream", false),
    MIDNIGHT_EMERALD("Midnight Jade", true),
    ROYAL_ROSE("Velvet Rose", true),
    IVORY_GALLERY("Ivory Editorial", false)
}

enum class GlassStyleMode(val label: String) {
    FROSTED_GLASS("Frosted Glass"),
    SOLID_MATTE("Solid Matte")
}

enum class CornerPreset(val label: String, val cardDp: Int) {
    SOFT("Soft", 20),
    ONE_UI("One UI", 28),
    ULTRA("Ultra", 34)
}

@Immutable
data class AppearanceSettings(
    val theme: StudioThemePreset = StudioThemePreset.OBSIDIAN_GOLD,
    val glassMode: GlassStyleMode = GlassStyleMode.FROSTED_GLASS,
    val cornerPreset: CornerPreset = CornerPreset.ONE_UI,
    val ambientOrbs: Boolean = true,
    val compactLabels: Boolean = false
)

class AppearanceStore(context: Context) {
    private val prefs = context.getSharedPreferences("ap_studio_appearance_v1", Context.MODE_PRIVATE)

    fun load(): AppearanceSettings {
        val themeName = prefs.getString("theme", StudioThemePreset.OBSIDIAN_GOLD.name)
        val glassName = prefs.getString("glass", GlassStyleMode.FROSTED_GLASS.name)
        val cornerName = prefs.getString("corner", CornerPreset.ONE_UI.name)
        return AppearanceSettings(
            theme = StudioThemePreset.entries.firstOrNull { it.name == themeName } ?: StudioThemePreset.OBSIDIAN_GOLD,
            glassMode = GlassStyleMode.entries.firstOrNull { it.name == glassName } ?: GlassStyleMode.FROSTED_GLASS,
            cornerPreset = CornerPreset.entries.firstOrNull { it.name == cornerName } ?: CornerPreset.ONE_UI,
            ambientOrbs = prefs.getBoolean("orbs", true),
            compactLabels = prefs.getBoolean("compact", false)
        )
    }

    fun save(settings: AppearanceSettings) {
        prefs.edit()
            .putString("theme", settings.theme.name)
            .putString("glass", settings.glassMode.name)
            .putString("corner", settings.cornerPreset.name)
            .putBoolean("orbs", settings.ambientOrbs)
            .putBoolean("compact", settings.compactLabels)
            .apply()
    }
}
