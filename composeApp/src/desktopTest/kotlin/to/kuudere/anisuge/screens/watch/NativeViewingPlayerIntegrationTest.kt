package com.r3ap3redit.anisurgex.screens.watch

import androidx.compose.runtime.snapshots.Snapshot
import com.r3ap3redit.anisurgex.player.MpvPlayer
import com.r3ap3redit.anisurgex.player.VideoPlayerConfig
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import com.sun.jna.NativeLibrary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assume.assumeTrue
import java.io.File
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.TimeSource

class NativeViewingPlayerIntegrationTest {
    @Test
    fun realNativePlayerFeedsMeasuredIntervalsWithoutHandWrittenPlayingFlags() = runBlocking {
        val fixture = System.getenv("MIZUKI_VIEWING_TEST_VIDEO").orEmpty()
        assumeTrue("Provide MIZUKI_VIEWING_TEST_VIDEO for actual libmpv playback", fixture.isNotBlank())
        require(File(fixture).isFile)
        NativeLibrary.getInstance("c").getFunction("setlocale").invokeString(arrayOf<Any>(1, "C"), false)
        val config = VideoPlayerConfig(fixture, muted = true, hwdec = "no", showControls = false)
        val state = VideoPlayerState(config)
        val player = MpvPlayer(config, state)
        assertTrue(player.isAvailable, "libmpv is required")
        val identity = WatchTimeIdentity("account", 1, 1, UUID.randomUUID().toString(), "native-fixture-title", "ep-1", "Native fixture title", listOf("Test"))
        val recorder = WatchTimeRecorder(identity) { UUID.randomUUID().toString() }
        val permission = WatchTimePermission(true, 1)
        val started = TimeSource.Monotonic.markNow()
        var countable = 0
        var samples = 0
        try {
            player.initAndPlay(fixture)
            while (started.elapsedNow().inWholeSeconds < 14) {
                player.renderFrame(320, 180) { }
                withContext(Dispatchers.Main) {
                    Snapshot.sendApplyNotifications()
                    val observation = nativePlaybackObservation(state, false, Clock.System.now().toEpochMilliseconds())
                    if (observation.canCount) countable++
                    samples++
                    recorder.observe(observation, started.elapsedNow().inWholeMilliseconds, Clock.System.now().toString(), permission)
                }
                delay(100)
            }
            val events = recorder.finish(Clock.System.now().toString(), permission)
            val measured = events.sumOf { it.playedSeconds }
            println("Native measurement: samples=$samples countable=$countable measuredSeconds=$measured loaded=${state.hasLoadedMedia} playing=${state.isPlaying} paused=${state.isPaused} pauseRequested=${state.pauseRequested} buffering=${state.isBuffering} error=${state.error} position=${state.position}")
            File("/tmp/mizuki-actual-native-events.json").writeText(Json.encodeToString(mapOf("events" to events)))
            assertTrue(countable > 30, "Native player never entered a countable state")
            assertTrue(measured >= 5.0, "Actual native playback did not produce measured events")
            assertTrue(measured <= started.elapsedNow().inWholeMilliseconds / 1000.0)
        } finally {
            player.destroy()
            delay(1000)
        }
    }
}
