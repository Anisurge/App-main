package com.r3ap3redit.anisurgex.utils

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import ws.schild.jave.process.ffmpeg.DefaultFFMPEGLocator

class FfmpegLookupTest {
    @Test
    fun onlyAnFfmpegThatStartsIsUsed() {
        val broken = File.createTempFile("ffmpeg", ".exe").apply { writeText("not a program") }
        try {
            assertFalse(ffmpegStarts(broken))
            assertFalse(ffmpegStarts(File(broken.parentFile, "missing-ffmpeg.exe")))
            assertTrue(ffmpegStarts(File(DefaultFFMPEGLocator().executablePath)))
        } finally {
            broken.delete()
        }
    }
}
