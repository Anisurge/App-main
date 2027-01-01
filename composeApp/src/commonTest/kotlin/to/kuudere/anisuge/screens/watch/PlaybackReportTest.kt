package com.r3ap3redit.anisurgex.screens.watch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlaybackReportTest {
    @Test
    fun urlKeepsOnlyHostAndShortPath() {
        assertEquals(
            "cdn.example.com/a/b/…",
            PlaybackReport.sanitizeUrl("https://cdn.example.com/a/b/c/master.m3u8?token=SECRET#frag"),
        )
    }

    @Test
    fun urlDropsCredentialsAndQuery() {
        val out = PlaybackReport.sanitizeUrl("https://user:pw@host.tv/x?sig=abc")!!
        assertFalse("pw" in out || "user" in out || "sig" in out || "abc" in out, out)
        assertEquals("host.tv/x", out)
    }

    @Test
    fun urlRedactsLongTokenSegments() {
        val token = "A".repeat(40)
        val out = PlaybackReport.sanitizeUrl("https://host.tv/$token/seg")!!
        assertFalse(token in out, out)
        assertTrue("<id>" in out, out)
    }

    @Test
    fun localPathsAreNeverLeaked() {
        assertEquals("<local file>", PlaybackReport.sanitizeUrl("file:///home/user/video.mp4"))
        assertEquals("<local file>", PlaybackReport.sanitizeUrl("/storage/emulated/0/x.mp4"))
        assertEquals("<local file>", PlaybackReport.sanitizeUrl("content://media/1"))
    }

    @Test
    fun blankInputIsNull() {
        assertNull(PlaybackReport.sanitizeUrl("   "))
        assertNull(PlaybackReport.sanitizeUrl(null))
        assertNull(PlaybackReport.sanitizeText(""))
    }

    @Test
    fun textScrubsUrlsEmailsAndTokens() {
        val token = "Z".repeat(35)
        val out = PlaybackReport.sanitizeText(
            "Failed https://cdn.x.com/v/master.m3u8?key=SECRET for me@mail.com token=$token",
        )!!
        assertFalse("SECRET" in out, out)
        assertFalse("me@mail.com" in out, out)
        assertFalse(token in out, out)
        assertTrue("cdn.x.com" in out, out)
    }

    @Test
    fun textIsLengthBounded() {
        assertTrue(PlaybackReport.sanitizeText("x ".repeat(1000))!!.length <= 400)
    }
}
