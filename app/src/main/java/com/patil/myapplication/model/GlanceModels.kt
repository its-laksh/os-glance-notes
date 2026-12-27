package com.patil.myapplication.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

data class NoteItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isDone: Boolean = false
)

enum class BackgroundType {
    GRADIENT,
    SOLID,
    PHOTO
}

data class GradientPreset(
    val id: String,
    val name: String,
    val colorsArgb: List<Long>,
    val hasWarmGlow: Boolean = false,
    val prefersLightInk: Boolean = true
)

data class SolidPreset(
    val id: String,
    val name: String,
    val colorArgb: Long,
    val prefersLightInk: Boolean
)

enum class WallFontStyle(val label: String) {
    CLEAN_SANS("Clean Sans"),
    ATTRACTIVE("Attractive"),
    EDITORIAL_SERIF("Editorial"),
    SERIF_BOLD("Serif Bold"),
    BOLD_CAPS("Bold Caps"),
    CONDENSED("Condensed"),
    LIGHT_THIN("Airy Light"),
    MONO("Mono"),
    MONO_BOLD("Mono Bold"),
    ITALIC_SERIF("Italic"),
    ROUNDED_SOFT("Soft")
}

enum class HighlightBoxStyle(val label: String) {
    DARK_PILL("Dark Pill"),
    LIGHT_PILL("Light Pill"),
    PLAIN_TEXT("Plain"),
    GLASS_OUTLINE("Glass"),
    ACCENT_TAG("Terracotta"),
    ACCENT_BAR("Left Bar"),
    SOFT_CREAM("Cream"),
    SAGE_TINT("Sage Pill"),
    NEON_GLOW("Obsidian Rim")
}

enum class WallTextAlignment(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right")
}

enum class WallTextSize(val label: String, val spValue: Float) {
    COMPACT("Compact", 14.5f),
    MEDIUM("Medium", 17.5f),
    LARGE("Large", 21f)
}

enum class WallVerticalPosition(val label: String, val topFraction: Float) {
    TOP("Upper", 0.34f),
    MIDDLE("Center", 0.45f),
    BOTTOM("Lower", 0.58f)
}

enum class TextInkOverride(val label: String) {
    AUTO("Auto"),
    LIGHT("White"),
    DARK("Ink"),
    CREAM("Warm Cream")
}

data class WallThemeConfig(
    val backgroundType: BackgroundType = BackgroundType.GRADIENT,
    val gradientId: String = "sunset_dusk",
    val solidId: String = "warm_linen",
    val photoPath: String? = null,
    val photoOverlayDim: Float = 0.28f,
    val fontStyle: WallFontStyle = WallFontStyle.CLEAN_SANS,
    val boxStyle: HighlightBoxStyle = HighlightBoxStyle.DARK_PILL,
    val textAlignment: WallTextAlignment = WallTextAlignment.LEFT,
    val textSize: WallTextSize = WallTextSize.MEDIUM,
    val verticalPosition: WallVerticalPosition = WallVerticalPosition.TOP,
    val showCompletedOnWall: Boolean = true,
    val showWallTitleOnWall: Boolean = false,
    val textInkOverride: TextInkOverride = TextInkOverride.AUTO
)

data class NoteWall(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val notes: List<NoteItem> = emptyList(),
    val theme: WallThemeConfig = WallThemeConfig(),
    val lastAppliedSignature: String? = null
) {
    fun computeSignature(): String {
        val notesSig = notes.joinToString("|") { "${it.id}:${it.text}:${it.isDone}" }
        val t = theme
        val themeSig = listOf(
            t.backgroundType,
            t.gradientId,
            t.solidId,
            t.photoPath.orEmpty(),
            t.photoOverlayDim,
            t.fontStyle,
            t.boxStyle,
            t.textAlignment,
            t.textSize,
            t.verticalPosition,
            t.showCompletedOnWall,
            t.showWallTitleOnWall,
            t.textInkOverride
        ).joinToString(",")
        return "$name#$notesSig#$themeSig"
    }

    val hasUnappliedChanges: Boolean
        get() = lastAppliedSignature != computeSignature()
}

enum class WallpaperTarget(val label: String) {
    LOCK_SCREEN("Lock screen"),
    HOME_SCREEN("Home screen"),
    BOTH("Both screens")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class GlanceAppState(
    val walls: List<NoteWall> = emptyList(),
    val activeWallId: String = "",
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val defaultTarget: WallpaperTarget = WallpaperTarget.LOCK_SCREEN
) {
    val activeWall: NoteWall?
        get() = walls.firstOrNull { it.id == activeWallId } ?: walls.firstOrNull()
}

object WallPresets {
    val gradients: List<GradientPreset> = listOf(
        GradientPreset(
            id = "sunset_dusk",
            name = "Sunset Dusk",
            colorsArgb = listOf(0xFFB37A62, 0xFF4F3E52, 0xFF202535, 0xFF161A26),
            hasWarmGlow = true,
            prefersLightInk = true
        ),
        GradientPreset(
            id = "peach_lavender",
            name = "Peach Mist",
            colorsArgb = listOf(0xFFF3CFC0, 0xFFD9C7DA, 0xFFBAC4E6),
            prefersLightInk = false
        ),
        GradientPreset(
            id = "sage_breeze",
            name = "Sage Breeze",
            colorsArgb = listOf(0xFFE1EBD9, 0xFFD0DEC7, 0xFFC5D6BC),
            prefersLightInk = false
        ),
        GradientPreset(
            id = "cobalt_depth",
            name = "Cobalt",
            colorsArgb = listOf(0xFF1435E0, 0xFF1028C0, 0xFF0A1985),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "warm_alabaster",
            name = "Warm Paper",
            colorsArgb = listOf(0xFFEBE6DF, 0xFFE3DDD4, 0xFFD9D2C8),
            prefersLightInk = false
        ),
        GradientPreset(
            id = "midnight_ink",
            name = "Midnight",
            colorsArgb = listOf(0xFF19191D, 0xFF111217, 0xFF09090D),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "forest_pine",
            name = "Forest Pine",
            colorsArgb = listOf(0xFF284136, 0xFF1A2D26, 0xFF0F1C18),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "terracotta_glow",
            name = "Terracotta",
            colorsArgb = listOf(0xFFD25A2C, 0xFF8F341A, 0xFF421A14),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "nordic_sky",
            name = "Nordic Sky",
            colorsArgb = listOf(0xFF2F4858, 0xFF33658A, 0xFF1D2D3B),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "aurora_teal",
            name = "Aurora Teal",
            colorsArgb = listOf(0xFF0F3D3E, 0xFF1A6B68, 0xFF0D262B),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "rosewood",
            name = "Rosewood",
            colorsArgb = listOf(0xFF5E2A3A, 0xFF9E4758, 0xFF2A1520),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "cyber_violet",
            name = "Violet",
            colorsArgb = listOf(0xFF3B1D7A, 0xFF7A3EB1, 0xFF1B1038),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "golden_hour",
            name = "Golden Hour",
            colorsArgb = listOf(0xFFF4A261, 0xFFE76F51, 0xFF6D2E46),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "matcha_cream",
            name = "Matcha",
            colorsArgb = listOf(0xFFF4F1DE, 0xFFDDE5B6, 0xFFADC178),
            prefersLightInk = false
        ),
        GradientPreset(
            id = "oceanic",
            name = "Oceanic",
            colorsArgb = listOf(0xFF03045E, 0xFF0077B6, 0xFF00B4D8),
            prefersLightInk = true
        ),
        GradientPreset(
            id = "espresso",
            name = "Espresso",
            colorsArgb = listOf(0xFF3D2B1F, 0xFF241712, 0xFF120B08),
            prefersLightInk = true
        )
    )

    val solids: List<SolidPreset> = listOf(
        SolidPreset("warm_linen", "Linen", 0xFFE8E3DC, prefersLightInk = false),
        SolidPreset("sage_whisper", "Sage", 0xFFDCE6D5, prefersLightInk = false),
        SolidPreset("blush_sand", "Blush", 0xFFF2DDD1, prefersLightInk = false),
        SolidPreset("butter_cream", "Butter", 0xFFF5E6B8, prefersLightInk = false),
        SolidPreset("sky_mist", "Sky", 0xFFD6E6F2, prefersLightInk = false),
        SolidPreset("lavender_soft", "Lavender", 0xFFE4DCF2, prefersLightInk = false),
        SolidPreset("pure_black", "AMOLED", 0xFF000000, prefersLightInk = true),
        SolidPreset("obsidian", "Obsidian", 0xFF141312, prefersLightInk = true),
        SolidPreset("charcoal", "Charcoal", 0xFF262422, prefersLightInk = true),
        SolidPreset("cobalt_solid", "Cobalt", 0xFF122CC7, prefersLightInk = true),
        SolidPreset("slate_navy", "Slate", 0xFF222D3D, prefersLightInk = true),
        SolidPreset("burnt_clay", "Clay", 0xFFB8431B, prefersLightInk = true),
        SolidPreset("matcha_dark", "Moss", 0xFF3A5A40, prefersLightInk = true),
        SolidPreset("burgundy", "Burgundy", 0xFF6B1D2F, prefersLightInk = true),
        SolidPreset("plum_deep", "Plum", 0xFF3E2449, prefersLightInk = true),
        SolidPreset("deep_teal", "Teal", 0xFF165B63, prefersLightInk = true)
    )

    fun gradientById(id: String): GradientPreset =
        gradients.firstOrNull { it.id == id } ?: gradients.first()

    fun solidById(id: String): SolidPreset =
        solids.firstOrNull { it.id == id } ?: solids.first()

    fun prefersLightInk(theme: WallThemeConfig): Boolean {
        return when (theme.textInkOverride) {
            TextInkOverride.LIGHT, TextInkOverride.CREAM -> true
            TextInkOverride.DARK -> false
            TextInkOverride.AUTO -> when (theme.backgroundType) {
                BackgroundType.GRADIENT -> gradientById(theme.gradientId).prefersLightInk
                BackgroundType.SOLID -> solidById(theme.solidId).prefersLightInk
                BackgroundType.PHOTO -> true
            }
        }
    }

    fun gradientComposeColors(preset: GradientPreset): List<Color> =
        preset.colorsArgb.map { Color(it.toInt()) }
}
