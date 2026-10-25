package com.r3ap3redit.anisurgex.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HlsPngTsStripVariantTest {
    @Test
    fun masterPlaylistExpandsToResolutionLabelsHighestFirst() {
        val master = """
            #EXTM3U
            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=1372970,RESOLUTION=1920x1080
            index-f1-v1-a1.m3u8
            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=700000,RESOLUTION=1280x720
            index-f2-v1-a1.m3u8
            #EXT-X-I-FRAME-STREAM-INF:BANDWIDTH=25565,RESOLUTION=640x360,URI="iframes.m3u8"
        """.trimIndent()

        val qualities = HlsPngTsStrip.parseHlsVariantQualities(
            master,
            "https://cdn.example/anime/0123/4567/master.m3u8",
        )

        // I-frame entries are not selectable qualities.
        assertEquals(listOf("1080p", "720p"), qualities.map { it.first })
        assertEquals("https://cdn.example/anime/0123/4567/index-f1-v1-a1.m3u8", qualities[0].second)
    }

    @Test
    fun signedMasterKeepsTokenOnRelativeVariants() {
        val master = """
            #EXTM3U
            #EXT-X-STREAM-INF:PROGRAM-ID=1,BANDWIDTH=1372970,RESOLUTION=1920x1080
            index-f1-v1-a1.m3u8
        """.trimIndent()

        val qualities = HlsPngTsStrip.parseHlsVariantQualities(
            master,
            "https://fetch.example/anime/0123/4567/master.m3u8?token=abc.def",
        )

        assertEquals(1, qualities.size)
        assertEquals(
            "https://fetch.example/anime/0123/4567/index-f1-v1-a1.m3u8?token=abc.def",
            qualities[0].second,
        )
    }

    @Test
    fun mediaPlaylistHasNoSelectableVariants() {
        val media = """
            #EXTM3U
            #EXT-X-TARGETDURATION:10
            #EXTINF:10.0,
            seg-1.ts
        """.trimIndent()

        assertTrue(
            HlsPngTsStrip.parseHlsVariantQualities(
                media,
                "https://cdn.example/anime/0123/4567/index.m3u8",
            ).isEmpty(),
        )
    }
}