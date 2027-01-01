package com.r3ap3redit.anisurgex.screens.home

import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.screens.search.SearchUiState
import com.r3ap3redit.anisurgex.screens.search.browseQueryKey
import com.r3ap3redit.anisurgex.screens.watchlist.WatchlistState
import com.r3ap3redit.anisurgex.screens.watchlist.browseQueryKey
import com.r3ap3redit.anisurgex.screens.watchlist.withStatusChange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame

class BrowseStatePolicyTest {
    private val items = (0 until 80).map { AnimeItem(animeId = "anime-$it", folder = "WATCHING") }

    @Test
    fun appendedPagesAndStatusChangesDoNotChangeTheSearchPositionKey() {
        val state = SearchUiState(keyword = "anime", results = items.take(20), currentOffset = 20)
        assertEquals(state.browseQueryKey(), state.copy(results = items, currentOffset = 80, isLoadingMore = true).browseQueryKey())
        assertNotEquals(state.browseQueryKey(), state.copy(keyword = "new query").browseQueryKey())
        assertNotEquals(state.browseQueryKey(), state.copy(includeHentai = true).browseQueryKey())
        assertEquals(state.copy(selectedGenres = listOf("Action", "Comedy")).browseQueryKey(), state.copy(selectedGenres = listOf("Comedy", "Action")).browseQueryKey())
    }

    @Test
    fun markingAnAnimeRetainsOtherRowsTheirOrderAndTheLoadedPageCursor() {
        val state = WatchlistState(items = items, currentOffset = 80, total = 140)
        val next = state.withStatusChange("anime-48", "COMPLETED")
        assertEquals(items.map { it.activeId }, next.items.map { it.activeId })
        assertEquals("COMPLETED", next.items[48].folder)
        assertSame(items[47], next.items[47])
        assertSame(items[49], next.items[49])
        assertEquals(80, next.currentOffset)
        assertEquals(140, next.total)
        assertEquals(state.browseQueryKey(), next.browseQueryKey())
    }

    @Test
    fun movingOutOfAFilteredFolderRemovesOnlyThatRowAndPreservesPagination() {
        val state = WatchlistState(selectedFolder = "WATCHING", items = items, currentOffset = 80, total = 140)
        val next = state.withStatusChange("anime-48", "COMPLETED")
        assertEquals(items.filterNot { it.activeId == "anime-48" }, next.items)
        assertEquals(79, next.currentOffset)
        assertEquals(139, next.total)
        assertEquals(state.browseQueryKey(), next.browseQueryKey())
        assertSame(next, next.withStatusChange("anime-48", "COMPLETED"))
    }

    @Test
    fun removingFromAllListsKeepsLoadedNeighboursAndUnknownChangesAreNoOps() {
        val state = WatchlistState(items = items, currentOffset = 80, total = 140)
        assertEquals(79, state.withStatusChange("anime-48", "REMOVE").items.size)
        assertSame(state, state.withStatusChange("not-loaded", "COMPLETED"))
        assertEquals(state.browseQueryKey(), state.copy(selectedFolder = "All").browseQueryKey())
        assertNotEquals(state.browseQueryKey(), state.copy(selectedFolder = "WATCHING").browseQueryKey())
    }
}
