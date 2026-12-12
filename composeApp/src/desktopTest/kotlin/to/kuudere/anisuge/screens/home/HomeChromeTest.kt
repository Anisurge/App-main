package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeChromeTest {
    @Test
    fun seasonalEffectsAreHiddenOnReelsAndSettingsOnly() {
        assertFalse(seasonalEffectsVisibleOn(AnisugTab.Reels))
        assertFalse(seasonalEffectsVisibleOn(AnisugTab.Settings))
        assertTrue(seasonalEffectsVisibleOn(AnisugTab.Home))
        assertTrue(seasonalEffectsVisibleOn(AnisugTab.Search))
    }

    @Test
    fun reelsOverlayClearsOnlyABarDrawnOverIt() {
        // Docked bar: the content box is already padded, so no second inset.
        assertEquals(0.dp, reelsOverlayBarInset(barDrawnOverContent = false, barHeight = 110.dp))
        // Floating dock: lift exactly by its measured height (pill + margins + system inset).
        assertEquals(132.dp, reelsOverlayBarInset(barDrawnOverContent = true, barHeight = 132.dp))
    }
}
