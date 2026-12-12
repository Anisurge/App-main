package com.r3ap3redit.anisurgex.screens.reels

import com.r3ap3redit.anisurgex.data.models.ReelItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReelPlaybackTuningTest {
    private fun reel(code: String, size: Long = 7_009_281, duration: Double = 16.47, url: String? = null) =
        ReelItem(shortcode = code, videoUrl = url ?: "https://reels.mizuki.to/videos/a/$code.mp4", fileSize = size, duration = duration)

    @Test
    fun startsOnTheFirstKeyframeInsteadOfAnEpisodeBuffer() {
        for (low in listOf(false, true)) {
            val cfg = ReelPlaybackTuning.bufferConfig(low)
            assertTrue(cfg.bufferForPlaybackMs <= 500)
            assertTrue(cfg.bufferForPlaybackAfterRebufferMs <= 1_000)
            assertTrue(cfg.minBufferMs < cfg.maxBufferMs)
            assertTrue(cfg.maxBufferMs <= 15_000)
        }
        val low = ReelPlaybackTuning.bufferConfig(true)
        val normal = ReelPlaybackTuning.bufferConfig(false)
        assertTrue(low.targetBufferBytes < normal.targetBufferBytes)
        assertTrue(low.maxBufferMs < normal.maxBufferMs)
    }

    @Test
    fun prefetchCoversAboutThreeSecondsAndStaysBounded() {
        val bytes = ReelPlaybackTuning.prefetchBytes(reel("a"), lowMemory = false)
        // 7 MB / 16.47 s ≈ 425 KB/s → ~1.3 MB + moov allowance.
        assertTrue(bytes in 1_200_000L..1_500_000L, "bytes=$bytes")
        val huge = ReelPlaybackTuning.prefetchBytes(reel("b", size = 200_000_000, duration = 10.0), lowMemory = false)
        assertEquals(3L * 1024 * 1024, huge)
        val hugeLow = ReelPlaybackTuning.prefetchBytes(reel("c", size = 200_000_000, duration = 10.0), lowMemory = true)
        assertEquals(3L * 1024 * 1024 / 2, hugeLow)
        val tiny = ReelPlaybackTuning.prefetchBytes(reel("d", size = 100_000, duration = 5.0), lowMemory = false)
        assertEquals(100_000L, tiny)
        val unknown = ReelPlaybackTuning.prefetchBytes(reel("e", size = 0, duration = 0.0), lowMemory = false)
        assertEquals(2L * 1024 * 1024, unknown)
    }

    @Test
    fun upcomingTargetsAreTheNextPlayableReels() {
        val items = listOf(reel("0"), reel("1"), reel("2", url = ""), reel("3"), reel("4"))
        assertEquals(listOf("1", "3"), ReelPlaybackTuning.upcomingTargets(items, 0, false).map { it.url.substringAfterLast('/').removeSuffix(".mp4") })
        assertEquals(1, ReelPlaybackTuning.upcomingTargets(items, 0, true).size)
        assertTrue(ReelPlaybackTuning.upcomingTargets(items, 4, false).isEmpty())
        assertTrue(ReelPlaybackTuning.upcomingTargets(items, -1, false).isEmpty())
    }
}
