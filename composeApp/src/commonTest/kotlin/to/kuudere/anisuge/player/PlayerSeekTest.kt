package com.r3ap3redit.anisurgex.player

import kotlin.test.Test
import kotlin.test.assertEquals

class PlayerSeekTest {
    @Test
    fun manualSkipAdvancesEightyFiveSecondsWithoutIntroTags() {
        assertEquals(205.0, manualSkipPosition(position = 120.0, duration = 1440.0))
    }

    @Test
    fun manualSkipStopsBeforeEpisodeEnd() {
        assertEquals(299.0, manualSkipPosition(position = 280.0, duration = 300.0))
    }

    @Test
    fun manualSkipWorksBeforeDurationIsKnown() {
        assertEquals(85.0, manualSkipPosition(position = 0.0, duration = 0.0))
    }

    @Test
    fun quickRepeatedSeeksAddUpAndStayInsideTheVideo() {
        val state = VideoPlayerState(VideoPlayerConfig("test.mp4")).apply {
            position = 100.0
            duration = 125.0
        }
        assertEquals(110.0, state.seekBy(10.0))
        assertEquals(120.0, state.seekBy(10.0))
        assertEquals(125.0, state.seekBy(10.0))
        state.position = 5.0
        state.seekTarget = null
        assertEquals(0.0, state.seekBy(-10.0))
    }
}
