package com.r3ap3redit.anisurgex.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DeepLinksTest {
    @Test
    fun tsukiShareUrlsOpenTheExactReel() {
        val reel = ResolvedDeepLink.Reel("Ab_c-91_")
        assertEquals(reel, resolveDeepLinkUrl(tsukiShareUrl(reel.shortcode)))
        assertEquals(reel, resolveDeepLinkUrl("anisurgex://tsuki/Ab_c-91_"))
        assertEquals(ResolvedDeepLink.None, resolveDeepLinkUrl("https://mizuki.to.example.com/tsuki/Ab_c-91_"))
        assertEquals(ResolvedDeepLink.None, resolveDeepLinkUrl("https://mizuki.to/tsuki/Ab_c-91_/other"))
    }

    @Test
    fun chatUrlKeepsExactMessageId() {
        val resolved = assertIs<ResolvedDeepLink.Chat>(
            resolveDeepLinkUrl("anisurgex://chat?messageId=msg-exact-42"),
        )

        assertEquals("msg-exact-42", resolved.messageId)
    }

    @Test
    fun explicitChatPayloadIdWinsOverActionUrl() {
        val resolved = assertIs<ResolvedDeepLink.Chat>(
            resolveDeepLink(
                NotificationLaunch(
                    id = 1L,
                    type = "CHAT_MENTION",
                    title = "Mention",
                    body = "You were tagged",
                    messageId = "current-message",
                    actionUrl = "anisurgex://chat?messageId=stale-message",
                ),
            ),
        )

        assertEquals("current-message", resolved.messageId)
    }

    @Test
    fun pinnedChatPayloadResolvesToItsMessage() {
        val resolved = assertIs<ResolvedDeepLink.Chat>(
            resolveDeepLink(
                NotificationLaunch(
                    id = 2L,
                    type = "CHAT_PINNED",
                    title = "Pinned",
                    body = "Important",
                    messageId = "pin-9",
                ),
            ),
        )

        assertEquals("pin-9", resolved.messageId)
    }
}
