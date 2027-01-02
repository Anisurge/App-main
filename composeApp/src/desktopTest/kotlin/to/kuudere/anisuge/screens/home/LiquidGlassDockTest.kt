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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LiquidGlassDockTest {
    @Test fun darkGlassSelection() = render(AppThemeId.Default, 390, false)
    @Test fun lightGlassSelection() = render(AppThemeId.Light, 390, false)
    @Test fun wideDockKeepsSevenDestinations() = render(AppThemeId.Default, 900, false)
    @Test fun narrowDockRetainsTouchTargetsAndReachesLastTab() = render(AppThemeId.Default, 288, false)
    @Test fun narrowRtlDockRetainsTouchTargetsAndReachesLastTab() = render(AppThemeId.Light, 288, true)

    @Test
    fun destinationOrderMatchesTheSevenTabDock() {
        assertEquals(
            listOf("Home", "Tsuki", "Search", "Chat", "Watchlist", "Weekly", "Settings"),
            NAV_DESTINATIONS.map { it.label },
        )
        NAV_DESTINATIONS.forEach { destination ->
            assertTrue(destination.icon.name.isNotBlank())
        }
    }

    private fun render(theme: AppThemeId, width: Int, rtl: Boolean) = runDesktopComposeUiTest(width = width, height = 220) {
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
                            floating = true,
                            liquidGlass = theme == AppThemeId.Light,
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
                .assertWidthIsAtLeast(if (width >= 320) 44.dp else 40.dp)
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
