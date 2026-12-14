package com.r3ap3redit.anisurgex.screens.reels

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddReelLinkTest {
    @Test
    fun acceptsInstagramReelsAndProfiles() {
        assertEquals(
            CleanLink("https://www.instagram.com/reel/DdhbHGrT-Ci/", "reel"),
            cleanReelLink("https://www.instagram.com/reel/DdhbHGrT-Ci/?dmpr=sender"),
        )
        assertEquals(
            CleanLink("https://www.instagram.com/some.one/", "profile"),
            cleanReelLink("https://www.instagram.com/some.one/reels/"),
        )
    }

    @Test
    fun acceptsTikTokVideosAndShareLinks() {
        assertEquals(
            CleanLink("https://www.tiktok.com/@user/video/7298359165149616942/", "tiktok"),
            cleanReelLink("https://www.tiktok.com/@user/video/7298359165149616942?is_from_webapp=1&sender_device=pc"),
        )
        assertEquals(
            CleanLink("https://www.tiktok.com/@user/photo/7298359165149616942/", "tiktok"),
            cleanReelLink("https://www.tiktok.com/@user/photo/7298359165149616942"),
        )
        assertEquals(
            CleanLink("https://vm.tiktok.com/ZSGSMhkwU/", "tiktok"),
            cleanReelLink(" https://vm.tiktok.com/ZSGSMhkwU/?_r=1 "),
        )
        assertEquals(
            CleanLink("https://vt.tiktok.com/ZSGSMhkwU/", "tiktok"),
            cleanReelLink("https://vt.tiktok.com/ZSGSMhkwU"),
        )
    }

    @Test
    fun flagsTikTokProfilesInsteadOfImportingThem() {
        assertNull(cleanReelLink("https://www.tiktok.com/@user"))
        assertTrue(isTikTokProfileLink("https://www.tiktok.com/@user"))
        assertFalse(isTikTokProfileLink("https://www.tiktok.com/@user/video/7298359165149616942"))
        assertFalse(isTikTokProfileLink("https://www.instagram.com/some.one/"))
    }

    @Test
    fun rejectsLookalikeHostsAndPlainText() {
        assertNull(cleanReelLink("https://not-tiktok.com/@user/video/7298359165149616942"))
        assertNull(cleanReelLink("https://tiktok.com.evil.example/@user/video/7298359165149616942"))
        assertNull(cleanReelLink("https://youtube.com/shorts/abc1234"))
        assertNull(cleanReelLink("hello"))
        assertNull(cleanReelLink("   "))
    }

    @Test
    fun rowLabelDropsTheHost() {
        assertEquals("@user/video/7298359165149616942", reelLinkLabel("https://www.tiktok.com/@user/video/7298359165149616942/"))
        assertEquals("reel/DdhbHGrT-Ci", reelLinkLabel("https://www.instagram.com/reel/DdhbHGrT-Ci/"))
    }
}
