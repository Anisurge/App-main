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
    fun dockDestinationsStayIconOnlyWithSevenTabs() {
        assertEquals(
            listOf("Home", "Tsuki", "Search", "Chat", "Watchlist", "Weekly", "Settings"),
            NAV_DESTINATIONS.map { it.label },
        )
        assertEquals(44.dp, NAV_DOCK_TAP_SIZE)
    }

    @Test
    fun reelsOverlayClearsOnlyABarDrawnOverIt() {
        // Docked bar: the content box is already padded, so no second inset.
        assertEquals(0.dp, reelsOverlayBarInset(barDrawnOverContent = false, barHeight = 110.dp))
        // Floating dock: lift exactly by its measured height (pill + margins + system inset).
        assertEquals(132.dp, reelsOverlayBarInset(barDrawnOverContent = true, barHeight = 132.dp))
    }

    @Test
    fun dockClearanceUsesMeasuredHeightPlusGapWhenTheBarOverlaysContent() {
        assertEquals(58.dp + 16.dp, navDockFallbackHeight(floating = true))
        assertEquals(52.dp, navDockFallbackHeight(floating = false))
        assertEquals(
            78.dp,
            navDockContentClearance(
                barOverlaysContent = true,
                measuredBarHeight = 68.dp,
            ),
        )
        assertEquals(
            navDockFallbackHeight(floating = true) + NAV_DOCK_CONTENT_GAP,
            navDockContentClearance(
                barOverlaysContent = true,
                measuredBarHeight = 0.dp,
            ),
        )
    }

    @Test
    fun dockedOrHiddenNavUsesTheSmallerClearance() {
        assertEquals(
            NAV_DOCK_CONTENT_GAP,
            navDockContentClearance(
                barOverlaysContent = false,
                measuredBarHeight = 56.dp,
            ),
        )
        assertEquals(
            NAV_DOCK_HIDDEN_CLEARANCE,
            navDockContentClearance(
                barOverlaysContent = true,
                measuredBarHeight = 68.dp,
                navVisible = false,
            ),
        )
        val docked = navDockLayout(
            floating = false,
            overlaying = false,
            navVisible = true,
            measuredBarHeight = 56.dp,
        )
        assertEquals(NAV_DOCK_CONTENT_GAP, docked.contentClearance)
        val hidden = navDockLayout(
            floating = true,
            overlaying = true,
            navVisible = false,
            measuredBarHeight = 68.dp,
        )
        assertEquals(NAV_DOCK_HIDDEN_CLEARANCE, hidden.contentClearance)
    }

    @Test
    fun homeHeroAndGreetingCopy() {
        assertEquals("Aoi", homeFirstName("Aoi Tanaka", "Display", "Name"))
        assertEquals("Display", homeFirstName("  ", "Display Name", "Name"))
        assertEquals(null, homeFirstName(null, " ", null))
        assertEquals("#1 SPOTLIGHT", heroSpotlightLabel(1))
        assertEquals("Watch Episode 12", heroWatchCtaLabel(12))
        assertEquals("Watch Now", heroWatchCtaLabel(null))
        assertEquals("SUB • DUB", heroAudioBadge(12, 12))
        assertEquals("DUB", heroAudioBadge(0, 4))
        assertEquals(12, heroWatchEpisode(12, 3))
        assertEquals(8, heroWatchEpisode(null, 8))
        assertEquals(null, heroWatchEpisode(0, 0))
        assertEquals("A mage fights on.", heroSynopsisText("<p>A mage fights on.</p>"))
        assertEquals("DUB", continueLanguageBadge("dub"))
        assertEquals("SUB", continueLanguageBadge("SUB"))
    }

    @Test
    fun offlineHomeKeepsCachedRows() {
        assertTrue(homeHasCachedBrowseData(latestAired = false, trendingWeek = false, continueWatching = true, recommended = false))
        assertFalse(homeHasCachedBrowseData(latestAired = false, trendingWeek = false, continueWatching = false, recommended = false))
    }
}
