package com.r3ap3redit.anisurgex.platform

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import kotlinx.coroutines.delay
import org.junit.Assume.assumeTrue
import java.awt.Dimension
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertTrue

/** Takes over the screen briefly. Only meaningful on Windows with display scaling above 100%. */
class FullscreenRestoreIntegrationTest {
    @Test
    fun windowKeepsItsRealSizeAfterFullscreen() {
        assumeTrue("Set MIZUKI_FULLSCREEN_TEST=1 to run", System.getenv("MIZUKI_FULLSCREEN_TEST") == "1" && isWindowsOs())
        val problems = mutableListOf<String>()
        application(exitProcessOnExit = false) {
            val windowState = rememberWindowState(size = DpSize(1000.dp, 640.dp))
            Window(onCloseRequest = ::exitApplication, state = windowState, title = "Fullscreen test") {
                var fullscreen by remember { mutableStateOf(false) }
                CompositionLocalProvider(LocalWindowScope provides this, LocalWindowState provides windowState) {
                    SyncFullscreen(fullscreen)
                }
                LaunchedEffect(Unit) {
                    fun check(step: String, expected: Dimension) {
                        val native = nativeSize(window)
                        println("[FullscreenTest] $step: expected=$expected native=$native placement=${windowState.placement}")
                        if (abs(native.width - expected.width) > 2 || abs(native.height - expected.height) > 2) {
                            problems += "$step: expected $expected but was $native"
                        }
                    }
                    delay(1_000)
                    val screen = window.graphicsConfiguration.run {
                        val scale = defaultTransform.scaleX
                        Dimension((bounds.width * scale).roundToInt(), (bounds.height * scale).roundToInt())
                    }
                    suspend fun toggle(step: String, value: Boolean, expected: Dimension) {
                        val before = nativeSize(window)
                        val seen = java.util.concurrent.ConcurrentLinkedQueue<Dimension>()
                        val sampling = java.util.concurrent.atomic.AtomicBoolean(true)
                        val sampler = kotlin.concurrent.thread { while (sampling.get()) seen += nativeSize(window) }
                        fullscreen = value
                        delay(1_200)
                        sampling.set(false)
                        sampler.join()
                        check(step, expected)
                        val between = seen.distinct() - before - nativeSize(window)
                        println("[FullscreenTest] $step: in-between sizes=$between")
                        if (between.isNotEmpty()) problems += "$step: visible in-between sizes $between"
                        // Compose must follow the native window, or the player is drawn at the wrong size.
                        val scale = window.graphicsConfiguration.defaultTransform.scaleX
                        check("$step (drawn size)", Dimension((window.width * scale).roundToInt(), (window.height * scale).roundToInt()))
                    }
                    val floating = nativeSize(window)
                    repeat(2) {
                        toggle("enter from floating", true, screen)
                        toggle("back to floating", false, floating)
                    }
                    windowState.placement = WindowPlacement.Maximized
                    delay(1_000)
                    val maximized = nativeSize(window)
                    repeat(5) {
                        toggle("enter from maximized", true, screen)
                        toggle("back to maximized", false, maximized)
                    }
                    if (windowState.placement != WindowPlacement.Maximized) problems += "placement is ${windowState.placement}"
                    windowState.placement = WindowPlacement.Floating
                    delay(1_000)
                    check("un-maximize", floating)
                    exitApplication()
                }
            }
        }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    private fun nativeSize(window: java.awt.Window): Dimension {
        val (left, top, right, bottom) = IntArray(4).also {
            user32.GetWindowRect(Native.getComponentPointer(window), it)
        }
        return Dimension(right - left, bottom - top)
    }

    @Suppress("FunctionName")
    private interface User32 : Library {
        fun GetWindowRect(window: Pointer, rect: IntArray): Boolean
    }

    private val user32 by lazy { Native.load("user32", User32::class.java) }
}
