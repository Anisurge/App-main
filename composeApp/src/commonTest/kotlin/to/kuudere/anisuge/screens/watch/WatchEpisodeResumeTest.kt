package com.r3ap3redit.anisurgex.screens.watch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WatchEpisodeResumeTest {
    @Test
    fun continuesAPartlyWatchedEpisode() {
        assertEquals(1091.0, WatchEpisodeProgress(1091.0, 1420.0).resumeSeconds())
        assertEquals(300.0, WatchEpisodeProgress(300.0, 0.0).resumeSeconds())
    }

    @Test
    fun startsOverWhenBarelyStartedOrFinished() {
        assertNull(WatchEpisodeProgress(3.0, 1420.0).resumeSeconds())
        assertNull(WatchEpisodeProgress(1278.0, 1420.0).resumeSeconds())
        assertNull(WatchEpisodeProgress(1420.0, 1420.0).resumeSeconds())
        assertNull(WatchEpisodeProgress(Double.NaN, 1420.0).resumeSeconds())
    }
}
