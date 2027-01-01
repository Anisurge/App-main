package com.r3ap3redit.anisurgex.screens.watch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WatchTimeRecorderTest {
    private val permission = WatchTimePermission(true, 1)
    private val identity = WatchTimeIdentity("account", 1, 1, "playback", "title", "ep-1", "Title", emptyList())
    private fun player(position: Double, speed: Double = 1.0) = NativePlaybackObservation(true, true, positionSeconds = position, playbackSpeed = speed)

    @Test
    fun fastPlaybackCountsWallTimeNotTimelineDistance() {
        val recorder = WatchTimeRecorder(identity) { "event" }
        for (second in 0..30) recorder.observe(player(second * 2.0, 2.0), second * 1000L, "2026-09-28T12:00:30Z", permission)
        assertEquals(30.0, recorder.pendingEvents(permission).sumOf { it.playedSeconds })
    }

    @Test
    fun pausesBuffersAndSeekDiscontinuitiesDoNotAddTime() {
        val recorder = WatchTimeRecorder(identity) { "event" }
        recorder.observe(player(0.0), 0, "2026-09-28T12:00:00Z", permission)
        recorder.observe(player(1.0), 1000, "2026-09-28T12:00:01Z", permission)
        recorder.observe(player(1.0).copy(paused = true), 2000, "2026-09-28T12:00:02Z", permission)
        recorder.observe(player(1.0).copy(buffering = true), 3000, "2026-09-28T12:00:03Z", permission)
        recorder.observe(player(100.0).copy(seeking = true), 4000, "2026-09-28T12:00:04Z", permission)
        recorder.observe(player(100.0), 5000, "2026-09-28T12:00:05Z", permission)
        recorder.observe(player(101.0), 6000, "2026-09-28T12:00:06Z", permission)
        assertEquals(2.0, recorder.finish("2026-09-28T12:00:06Z", permission).sumOf { it.playedSeconds })
    }

    @Test
    fun longBackgroundGapAndRemoteCastingAreNotViewingTime() {
        val recorder = WatchTimeRecorder(identity) { "event" }
        recorder.observe(player(0.0), 0, "2026-09-28T12:00:00Z", permission)
        recorder.observe(player(120.0), 120_000, "2026-09-28T12:02:00Z", permission)
        recorder.observe(player(121.0).copy(remoteCasting = true), 121_000, "2026-09-28T12:02:01Z", permission)
        assertTrue(recorder.finish("2026-09-28T12:02:01Z", permission).isEmpty())
    }

    @Test
    fun permissionChangeDiscardsUnsentDataPermanently() {
        val recorder = WatchTimeRecorder(identity) { "event" }
        for (second in 0..30) recorder.observe(player(second.toDouble()), second * 1000L, "2026-09-28T12:00:30Z", permission)
        assertTrue(recorder.pendingEvents(permission.copy(enabled = false)).isEmpty())
        assertTrue(recorder.isDiscarded)
        assertTrue(recorder.pendingEvents(permission).isEmpty())
    }

    @Test
    fun authoritativeResumeIncludesZeroAndNeverUsesOldMaximum() {
        assertEquals(0.0, resolveWatchResume(300.0, 600.0, 0.0))
        assertEquals(0.25, resolveWatchResume(300.0, 600.0, 0.25))
        assertEquals(300.0, resolveWatchResume(300.0, 600.0, null))
    }
}
