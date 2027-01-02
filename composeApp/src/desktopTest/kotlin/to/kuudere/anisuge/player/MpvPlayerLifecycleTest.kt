package com.r3ap3redit.anisurgex.player

import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import java.lang.reflect.Proxy
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MpvPlayerLifecycleTest {
    @Test
    fun destroyWaitsForRenderAndDoesNotAcceptLateFrames() {
        val native = FakeMpv()
        val config = VideoPlayerConfig("memory-test.mp4", muted = true)
        val player = MpvPlayer(config, VideoPlayerState(config), lib = native.library)
        val workers = Executors.newSingleThreadExecutor()
        try {
            player.initAndPlay(config.url)
            native.blockRender = true
            val rendering = workers.submit<Boolean> { player.renderFrame(16, 16) {} }
            assertTrue(native.renderEntered.await(5, TimeUnit.SECONDS))
            player.destroy()
            player.destroy()
            assertFalse(native.renderFreed.await(100, TimeUnit.MILLISECONDS))
            native.releaseRender.countDown()
            assertTrue(rendering.get(5, TimeUnit.SECONDS))
            assertTrue(native.terminated.await(5, TimeUnit.SECONDS))
            assertEquals(1, native.freeCount.get())
            assertEquals(1, native.terminateCount.get())
            assertFalse(player.renderFrame(16, 16) { error("Disposed player published a frame") })
        } finally {
            native.releaseRender.countDown()
            player.destroy()
            workers.shutdownNow()
            native.terminated.await(5, TimeUnit.SECONDS)
            native.close()
        }
    }

    @Test
    fun unchangedPausedFramesAreSkippedButResizeRedraws() {
        val native = FakeMpv()
        val config = VideoPlayerConfig("memory-test.mp4", muted = true)
        val state = VideoPlayerState(config).apply { isPaused = true }
        val player = MpvPlayer(config, state, lib = native.library)
        try {
            player.initAndPlay(config.url)
            native.frameFlags = 0L
            assertTrue(player.renderFrame(16, 16) { assertEquals(16 * 16 * 4, it.size) })
            repeat(10) { assertFalse(player.renderFrame(16, 16) {}) }
            assertTrue(player.renderFrame(32, 16) { assertEquals(32 * 16 * 4, it.size) })
            assertEquals(2, native.renderCount.get())
        } finally {
            player.destroy()
            assertTrue(native.terminated.await(5, TimeUnit.SECONDS))
            native.close()
        }
    }

    @Test
    fun destroyDuringInitializationDoesNotResurrectPlayer() {
        val native = FakeMpv().apply { blockInitialize = true }
        val config = VideoPlayerConfig("memory-test.mp4", muted = true)
        val player = MpvPlayer(config, VideoPlayerState(config), lib = native.library)
        val workers = Executors.newSingleThreadExecutor()
        try {
            val initialization = workers.submit { player.initAndPlay(config.url) }
            assertTrue(native.initializeEntered.await(5, TimeUnit.SECONDS))
            player.destroy()
            native.releaseInitialize.countDown()
            initialization.get(5, TimeUnit.SECONDS)
            assertTrue(native.terminated.await(5, TimeUnit.SECONDS))
            player.initAndPlay(config.url)
            assertEquals(1, native.createCount.get())
            assertEquals(0, native.loadCount.get())
            assertFalse(player.renderFrame(16, 16) {})
        } finally {
            native.releaseInitialize.countDown()
            player.destroy()
            workers.shutdownNow()
            native.terminated.await(5, TimeUnit.SECONDS)
            native.close()
        }
    }

    @Test
    fun droppedStreamContinuesOnceTheServerAnswersAgain() {
        val native = FakeMpv()
        val status = AtomicInteger(502)
        val asked = CountDownLatch(1)
        val server = com.sun.net.httpserver.HttpServer.create(java.net.InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") {
            it.sendResponseHeaders(status.get(), -1)
            it.close()
            asked.countDown()
        }
        server.start()
        val config = VideoPlayerConfig("http://127.0.0.1:${server.address.port}/video.m3u8", muted = true)
        val state = VideoPlayerState(config)
        val player = MpvPlayer(config, state, lib = native.library)
        try {
            native.properties += mapOf("duration" to "1400", "time-pos" to "300", "pause" to "no")
            player.initAndPlay(config.url)
            native.loadFile()
            val loaded = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
            while (state.position < 300.0 && System.nanoTime() < loaded) Thread.sleep(20)
            native.properties["eof-reached"] = "yes"
            assertTrue(asked.await(10, TimeUnit.SECONDS))
            Thread.sleep(300)
            assertTrue(state.isBuffering)
            assertFalse(state.isPaused)
            assertFalse("drop-buffers" in native.commands)
            status.set(200)
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
            while ("seek 300.0 absolute" !in native.commands && System.nanoTime() < deadline) Thread.sleep(20)
            val commands = native.commands.toList()
            assertTrue("seek 300.0 absolute" in commands, commands.toString())
            assertTrue(commands.indexOf("drop-buffers") in 0 until commands.indexOf("seek 300.0 absolute"))
        } finally {
            player.destroy()
            native.terminated.await(5, TimeUnit.SECONDS)
            native.close()
            server.stop(0)
        }
    }

    @Test
    fun reloadBringsBackTheChosenSubtitle() {
        val native = FakeMpv()
        val dir = java.nio.file.Files.createTempDirectory("subs").toFile()
        fun subtitle(name: String) = java.io.File(dir, "$name.srt").apply {
            writeText("1\n00:00:00,000 --> 00:00:10,000\n$name\n")
        }.absolutePath
        val spanish = subtitle("Spanish")
        val english = subtitle("English")
        val config = VideoPlayerConfig("memory-test.mp4", muted = true)
        val state = VideoPlayerState(config)
        val player = MpvPlayer(config, state, lib = native.library)
        fun waitFor(what: String, count: Int = 1) {
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
            while (native.commands.count { what in it } < count && System.nanoTime() < deadline) Thread.sleep(20)
            assertTrue(native.commands.count { what in it } >= count, "$what: ${native.commands}")
        }
        try {
            state.allSubUrls = listOf(Triple(spanish, "Spanish", true), Triple(english, "English", false))
            player.initAndPlay(config.url)
            native.loadFile()
            waitFor("auto English")
            state.subFileName = "English"
            state.subFileUrl = english
            waitFor("select English")
            native.commands.clear()
            native.loadFile()
            waitFor("select English")
            waitFor("auto Spanish")
        } finally {
            player.destroy()
            native.terminated.await(5, TimeUnit.SECONDS)
            native.close()
            dir.deleteRecursively()
        }
    }

    @Test
    fun darkSceneAfterARealPictureDoesNotReload() {
        val native = FakeMpv()
        val config = VideoPlayerConfig("memory-test.mp4", muted = true)
        val state = VideoPlayerState(config).apply { isPlaying = true }
        val player = MpvPlayer(config, state, lib = native.library)
        try {
            player.initAndPlay(config.url)
            var brightness: Byte = 120
            native.onRender = {
                val buffer = MpvPlayer::class.java.getDeclaredField("renderBuffer")
                    .apply { isAccessible = true }.get(player) as MpvSoftwareRenderBuffer
                buffer.params[3].data!!.setMemory(0, 16L * 16 * 4, brightness)
            }
            assertTrue(player.renderFrame(16, 16) {})
            brightness = 0
            repeat(60) { player.renderFrame(16, 16) {} }
            Thread.sleep(300)
            assertEquals(1, native.loadCount.get())
        } finally {
            player.destroy()
            native.terminated.await(5, TimeUnit.SECONDS)
            native.close()
        }
    }

    @Test
    fun onlyOnlineVideosThatStopWellBeforeTheEndCountAsDropped() {
        assertTrue(stoppedEarly("https://cdn.test/a.m3u8", 300.0, 1400.0))
        assertTrue(stoppedEarly("https://cdn.test/a.m3u8", 1390.0, 1400.0))
        assertFalse(stoppedEarly("https://cdn.test/a.m3u8", 1395.0, 1400.0))
        assertFalse(stoppedEarly("https://cdn.test/live.m3u8", 300.0, 0.0))
        assertFalse(stoppedEarly("C:/videos/a.mp4", 300.0, 1400.0))
    }

    private class FakeMpv : AutoCloseable {
        val properties = java.util.concurrent.ConcurrentHashMap<String, String>()
        val commands = java.util.concurrent.CopyOnWriteArrayList<String>()
        private val fileLoaded = java.util.concurrent.atomic.AtomicBoolean(false)
        private val loadedEvent = Memory(32).apply { clear(); setInt(0, LibMpv.MPV_EVENT_FILE_LOADED) }
        fun loadFile() = fileLoaded.set(true)
        val createCount = AtomicInteger()
        val renderCount = AtomicInteger()
        val freeCount = AtomicInteger()
        val terminateCount = AtomicInteger()
        val loadCount = AtomicInteger()
        val renderEntered = CountDownLatch(1)
        val releaseRender = CountDownLatch(1)
        val renderFreed = CountDownLatch(1)
        val terminated = CountDownLatch(1)
        val initializeEntered = CountDownLatch(1)
        val releaseInitialize = CountDownLatch(1)
        @Volatile var blockRender = false
        @Volatile var blockInitialize = false
        @Volatile var frameFlags = 1L
        @Volatile var onRender: () -> Unit = {}
        private val event = Memory(32).apply { clear() }

        val library = Proxy.newProxyInstance(
            LibMpv::class.java.classLoader,
            arrayOf(LibMpv::class.java),
        ) { _, method, args ->
            when (method.name) {
                "mpv_create" -> {
                    createCount.incrementAndGet()
                    Pointer(1)
                }
                "mpv_initialize" -> {
                    initializeEntered.countDown()
                    if (blockInitialize) check(releaseInitialize.await(5, TimeUnit.SECONDS))
                    0
                }
                "mpv_render_context_create" -> {
                    (args!![0] as PointerByReference).value = Pointer(2)
                    0
                }
                "mpv_render_context_update" -> frameFlags
                "mpv_render_context_render" -> {
                    renderCount.incrementAndGet()
                    onRender()
                    renderEntered.countDown()
                    if (blockRender) check(releaseRender.await(5, TimeUnit.SECONDS))
                    0
                }
                "mpv_render_context_free" -> {
                    freeCount.incrementAndGet()
                    renderFreed.countDown()
                    null
                }
                "mpv_terminate_destroy" -> {
                    terminateCount.incrementAndGet()
                    terminated.countDown()
                    null
                }
                "mpv_command" -> {
                    commands += (args!![1] as Array<*>).filterNotNull().joinToString(" ")
                    if ((args[1] as Array<*>).firstOrNull() == "loadfile") loadCount.incrementAndGet()
                    0
                }
                "mpv_wait_event" -> {
                    Thread.sleep(5)
                    if (fileLoaded.getAndSet(false)) loadedEvent else event
                }
                // Never freed by the fake, so each value stays valid until the GC collects it.
                "mpv_get_property_string" -> properties[args!![1] as String]?.let { value ->
                    Memory(value.length + 1L).apply { setString(0, value) }
                }
                "mpv_error_string" -> "test error"
                "mpv_free", "mpv_render_context_set_update_callback" -> null
                else -> 0
            }
        } as LibMpv

        override fun close() {
            event.close()
            loadedEvent.close()
        }
    }
}
