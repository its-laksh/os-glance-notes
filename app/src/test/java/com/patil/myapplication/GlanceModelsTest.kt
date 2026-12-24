package com.patil.myapplication

import com.patil.myapplication.model.*
import org.junit.Assert.*
import org.junit.Test

class GlanceModelsTest {

    @Test
    fun wallSignatureDetectsChangesAndAppliedState() {
        val wall = NoteWall(
            id = "w1",
            name = "Home",
            notes = listOf(NoteItem(id = "n1", text = "Call mom back", isDone = false))
        )
        assertTrue(wall.hasUnappliedChanges)

        val applied = wall.copy(lastAppliedSignature = wall.computeSignature())
        assertFalse(applied.hasUnappliedChanges)

        val editedNote = applied.copy(
            notes = listOf(NoteItem(id = "n1", text = "Call mom back", isDone = true))
        )
        assertTrue(editedNote.hasUnappliedChanges)

        val editedTheme = applied.copy(
            theme = applied.theme.copy(fontStyle = WallFontStyle.EDITORIAL_SERIF)
        )
        assertTrue(editedTheme.hasUnappliedChanges)
    }

    @Test
    fun wallPresetsContainExpandedFontsBoxesAndColors() {
        assertEquals(10, WallFontStyle.entries.size)
        assertEquals(9, HighlightBoxStyle.entries.size)
        assertEquals(16, WallPresets.gradients.size)
        assertEquals(16, WallPresets.solids.size)
    }

    @Test
    fun prefersLightInkRespectsOverrideAndBackground() {
        val darkGradientTheme = WallThemeConfig(
            backgroundType = BackgroundType.GRADIENT,
            gradientId = "sunset_dusk",
            textInkOverride = TextInkOverride.AUTO
        )
        assertTrue(WallPresets.prefersLightInk(darkGradientTheme))

        val lightGradientTheme = darkGradientTheme.copy(gradientId = "sage_breeze")
        assertFalse(WallPresets.prefersLightInk(lightGradientTheme))

        val forcedLight = lightGradientTheme.copy(textInkOverride = TextInkOverride.LIGHT)
        assertTrue(WallPresets.prefersLightInk(forcedLight))

        val forcedCream = lightGradientTheme.copy(textInkOverride = TextInkOverride.CREAM)
        assertTrue(WallPresets.prefersLightInk(forcedCream))
    }
}
