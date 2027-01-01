package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.theme.AnisugTheme
import com.r3ap3redit.anisurgex.theme.AppThemeId
import com.r3ap3redit.anisurgex.theme.paletteFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LiquidGlassDockTest {
    @Test fun darkGlassSelection() = render(AppThemeId.Default, 390, false)
    @Test fun lightGlassSelection() = render(AppThemeId.Light, 390, false)
    @Test fun amoledGlassSelection() = render(AppThemeId.Amoled, 390, false)
    @Test fun cinemaRedGlassSelection() = render(AppThemeId.Red, 390, false)
    @Test fun reDantotsuGlassSelection() = render(AppThemeId.ReDantotsu, 390, false)
    @Test fun wideDockKeepsSixDestinations() = render(AppThemeId.Default, 900, false)
    @Test fun narrowDockRetainsTouchTargetsAndReachesLastTab() = render(AppThemeId.Default, 288, false)
    @Test fun narrowRtlDockRetainsTouchTargetsAndReachesLastTab() = render(AppThemeId.Light, 288, true)
    @Test fun dockedBarKeepsSixDestinations() = render(AppThemeId.Amoled, 390, false, floating = false)

    @Test
    fun destinationOrderMatchesTheSixTabDock() {
        assertEquals(
            listOf("Home", "Tsuki", "Search", "Chat", "Watchlist", "Settings"),
            NAV_DESTINATIONS.map { it.label },
        )
        NAV_DESTINATIONS.forEach { destination ->
            assertTrue(destination.icon.name.isNotBlank())
        }
    }

    @Test
    fun lightDockUsesLightFrostMutedIconsAndThemeAccent() {
        val palette = paletteFor(AppThemeId.Light)
        val dock = navDockThemeColors(palette)
        assertFalse(dock.isDark)
        assertTrue(dockLuminance(dock.resolvedFill()) > 0.70f, "Light dock fill should stay light")
        assertEquals(palette.accent, dock.selectedIcon)
        assertEquals(palette.accent, dock.glow)
        assertEquals(palette.border, dock.border)
        assertTrue(dockContrast(dock.idleIcon, dock.resolvedFill()) >= 3.0f)
        assertEquals(1.dp, dock.borderWidth)
        assertTrue(dock.glowInnerAlpha >= 0.40f, "Selected glow should stay visible on a light dock")
    }

    @Test
    fun amoledDockStaysNearBlackWithMutedIdleIcons() {
        val palette = paletteFor(AppThemeId.Amoled)
        val dock = navDockThemeColors(palette)
        assertTrue(dock.isDark)
        assertTrue(dockLuminance(dock.fillMid.copy(alpha = 1f)) < 0.05f, "AMOLED dock should stay near black")
        assertEquals(palette.accent, dock.selectedIcon)
        assertEquals(palette.accent, dock.glow)
        assertTrue(dockContrast(dock.idleIcon, dock.resolvedFill()) >= 3.0f)
        assertTrue(dock.glowInnerAlpha >= 0.36f, "Selected glow should stay visible on a dark dock")
    }

    @Test
    fun cinemaRedDockTintsFromThemeSurfaceAndAccent() {
        val palette = paletteFor(AppThemeId.Red)
        val dock = navDockThemeColors(palette)
        assertTrue(dock.isDark)
        assertEquals(palette.accent, dock.selectedIcon)
        assertEquals(palette.accent, dock.glow)
        assertEquals(palette.border, dock.border)
        assertTrue(dock.fillMid.red > dock.fillMid.green, "Cinema Red frost should keep the red surface tint")
        assertTrue(dockContrast(dock.idleIcon, dock.resolvedFill()) >= 3.0f)
        assertTrue(dock.hoverIcon.red + dock.hoverIcon.green + dock.hoverIcon.blue >
            dock.idleIcon.red + dock.idleIcon.green + dock.idleIcon.blue)
    }

    @Test
    fun reDantotsuDockUsesBlueAccentAndThemeBorder() {
        val palette = paletteFor(AppThemeId.ReDantotsu)
        val dock = navDockThemeColors(palette)
        assertEquals(palette.accent, dock.selectedIcon)
        assertEquals(Color(0xFF0091FF), dock.glow)
        assertEquals(palette.border, dock.border)
        assertTrue(dock.isDark)
        assertTrue(dockContrast(dock.idleIcon, dock.resolvedFill()) >= 3.0f)
    }

    @Test
    fun highContrastDockGetsAClearerRim() {
        val highContrast = navDockThemeColors(paletteFor(AppThemeId.HighContrast))
        val mizuki = navDockThemeColors(paletteFor(AppThemeId.Default))
        assertEquals(1.5.dp, highContrast.borderWidth)
        assertEquals(1.dp, mizuki.borderWidth)
        assertEquals(paletteFor(AppThemeId.HighContrast).border, highContrast.border)
        assertEquals(paletteFor(AppThemeId.HighContrast).accent, highContrast.selectedIcon)
    }

    @Test
    fun everyThemeMapsSelectedGlowToItsAccent() {
        AppThemeId.entries.forEach { theme ->
            val palette = paletteFor(theme)
            val dock = navDockThemeColors(palette)
            assertEquals(palette.accent, dock.selectedIcon, theme.label)
            assertEquals(palette.accent, dock.glow, theme.label)
            assertTrue(
                dockContrast(dock.idleIcon, dock.resolvedFill()) >= 3.0f,
                "${theme.label} idle icons need contrast on the dock",
            )
        }
    }

    private fun render(
        theme: AppThemeId,
        width: Int,
        rtl: Boolean,
        floating: Boolean = true,
    ) = runDesktopComposeUiTest(width = width, height = 220) {
        var selected by mutableStateOf(AnisugTab.Home)
        setContent {
            AnisugTheme(theme) {
                CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .testTag("preview")
                            .background(
                                Brush.linearGradient(
                                    if (theme == AppThemeId.Light) {
                                        listOf(Color(0xFFD6E3FF), Color(0xFFFCF8EA), Color(0xFFC9EDE8))
                                    } else {
                                        listOf(Color(0xFF142C45), Color(0xFF402943), Color(0xFF0A111D))
                                    },
                                ),
                            ),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        AnisugeNavBar(
                            selectedTab = selected,
                            onTabSelect = { selected = it },
                            hazeState = null,
                            floating = floating,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        NAV_DESTINATIONS.forEach { destination ->
            onNodeWithContentDescription(destination.label)
                .assertIsDisplayed()
                .assertHeightIsAtLeast(44.dp)
                .assertWidthIsAtLeast(if (width >= 288) 44.dp else 0.dp)
        }
        runOnIdle { selected = AnisugTab.Settings }
        waitForIdle()
        onNodeWithContentDescription("Settings").assertIsDisplayed().performClick().assertIsSelected()
        onNodeWithContentDescription("Home").assertIsNotSelected()
        onNodeWithContentDescription("Search").performClick().assertIsSelected()
        onNodeWithContentDescription("Settings").assertIsNotSelected()
        onNodeWithContentDescription("Watchlist").performClick().assertIsSelected()
    }
}
