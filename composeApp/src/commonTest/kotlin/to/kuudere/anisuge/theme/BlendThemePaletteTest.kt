package com.r3ap3redit.anisurgex.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BlendThemePaletteTest {
    @Test
    fun everyThemeIdResolvesAPalette() {
        AppThemeId.entries.forEach { theme ->
            val palette = paletteFor(theme)
            assertEquals(theme != AppThemeId.Light, palette.isDark, theme.id)
        }
    }

    @Test
    fun blendThemesCarryTwoPreviewColors() {
        assertTrue(AppThemeId.blendThemes.isNotEmpty())
        AppThemeId.blendThemes.forEach { theme ->
            assertNotNull(theme.previewEnd, theme.id)
            assertNotEquals(theme.preview, theme.previewEnd, theme.id)
            assertTrue(theme.isBlend, theme.id)
        }
        AppThemeId.solidThemes.forEach { theme ->
            assertTrue(!theme.isBlend, theme.id)
        }
    }

    @Test
    fun sunsetIdRoundTrips() {
        assertEquals(AppThemeId.Sunset, AppThemeId.fromId("sunset"))
        assertEquals(AppThemeId.Default, AppThemeId.fromId("missing-theme"))
    }
}
