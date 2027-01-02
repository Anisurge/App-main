package com.r3ap3redit.anisurgex.player

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import com.r3ap3redit.anisurgex.platform.LocalWindowScope
import org.junit.Assume.assumeFalse
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals

class DesktopPlayerControlsTest {
    @get:Rule
    val compose = createComposeRule()

    private var fullscreen by mutableStateOf(false)

    private val state = VideoPlayerState(VideoPlayerConfig("test.mp4")).apply {
        isPlaying = true
        isBuffering = false
        position = 10.0
        duration = 100.0
    }

    private fun showPlayer() {
        val surface = FocusRequester()
        assumeFalse(java.awt.GraphicsEnvironment.isHeadless())
        val scope = object : WindowScope { override val window = java.awt.Frame() }
        compose.setContent {
            CompositionLocalProvider(LocalWindowScope provides scope) { Box(Modifier.size(1280.dp, 720.dp).testTag("surface").focusRequester(surface).focusable()) {
                PlayerControls(playerState = state, isFullscreen = fullscreen, playerFocusRequester = surface)
            } }
        }
    }

    @Test
    fun shortcutsGetFocusBackWhenControlsHide() {
        compose.mainClock.autoAdvance = false
        showPlayer()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithContentDescription("Settings").requestFocus()
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithContentDescription("Settings").assertIsFocused()
        compose.mainClock.advanceTimeBy(5_000)
        compose.onNodeWithTag("surface").assertIsFocused()
    }

    @Test
    fun shortcutsGetFocusBackAfterFullscreenChanges() {
        compose.mainClock.autoAdvance = false
        showPlayer()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithContentDescription("Settings").requestFocus()
        fullscreen = true
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag("surface").assertIsFocused()
    }

    @Test
    fun shortcutsGetFocusBackWhenSpinnerReplacesClickedButton() {
        compose.mainClock.autoAdvance = false
        showPlayer()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithContentDescription("Pause").requestFocus()
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithContentDescription("Pause").assertIsFocused()
        state.isBuffering = true
        compose.mainClock.advanceTimeBy(200)
        compose.onNodeWithContentDescription("Pause").assertDoesNotExist()
        compose.onNodeWithTag("surface").assertIsFocused()
    }

    @Test
    fun volumeTextStaysWhileFadingOut() {
        compose.mainClock.autoAdvance = false
        showPlayer()
        state.indicatorText = "Volume: 50%"
        compose.mainClock.advanceTimeBy(500)
        state.indicatorText = null
        compose.mainClock.advanceTimeBy(64)
        compose.onNodeWithText("Volume: 50%").assertExists()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("Volume: 50%").assertDoesNotExist()
    }

    @Test
    fun bufferBarUsesAbsoluteCacheTime() {
        assertEquals(630.0, bufferedUntil(position = 600.0, cacheTime = 630.0, cacheDuration = 30.0))
        assertEquals(630.0, bufferedUntil(position = 600.0, cacheTime = null, cacheDuration = 30.0))
        assertEquals(600.0, bufferedUntil(position = 600.0, cacheTime = null, cacheDuration = null))
    }
}
