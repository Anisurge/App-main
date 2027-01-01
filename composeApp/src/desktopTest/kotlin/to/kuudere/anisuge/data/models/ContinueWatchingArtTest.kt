package com.r3ap3redit.anisurgex.data.models

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContinueWatchingArtTest {
    @Test
    fun artworkCandidatesPreferStillThenBannerThenPoster() {
        val item = ContinueWatchingItem(
            anime = AnimeItem(
                coverImage = CoverImage(extraLarge = "https://cdn.example/poster.jpg"),
                bannerImage = "https://cdn.example/banner.jpg",
            ),
            episodeThumbnail = "https://cdn.example/still.jpg",
        )
        assertEquals(
            listOf(
                "https://cdn.example/still.jpg",
                "https://cdn.example/banner.jpg",
                "https://cdn.example/poster.jpg",
            ),
            item.artworkCandidates(),
        )
    }

    @Test
    fun artworkCandidatesSkipBlankAndDuplicateUrls() {
        val item = ContinueWatchingItem(
            anime = AnimeItem(
                coverImage = CoverImage(large = "https://cdn.example/poster.jpg"),
                bannerImage = "https://cdn.example/poster.jpg",
            ),
            episodeThumbnail = "  ",
            episodeThumbnailAlt = "https://cdn.example/poster.jpg",
        )
        assertEquals(listOf("https://cdn.example/poster.jpg"), item.artworkCandidates())
    }

    @Test
    fun relativeArtworkResolvesThroughCatalogMedia() {
        val poster = resolveContinueArt("naruto.jpg", banner = false)
        val banner = resolveContinueArt("naruto.jpg", banner = true)
        assertTrue(poster!!.startsWith("http"))
        assertTrue(poster.contains("/img/poster/naruto.jpg"))
        assertTrue(banner!!.contains("/img/banner/naruto.jpg"))
        assertEquals(null, resolveContinueArt("  ", banner = false))
    }
}
