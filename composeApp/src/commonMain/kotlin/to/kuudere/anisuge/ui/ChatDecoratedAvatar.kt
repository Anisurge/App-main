package com.r3ap3redit.anisurgex.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Chat message/profile avatar.
 *
 * Defaults play looping video PFPs + APNG frames. Call sites that mount many
 * avatars at once (dense grids) can still pass false for either flag.
 * Community chat only shows one avatar per user group, so playback is fine.
 */
@Composable
fun ChatDecoratedAvatar(
    avatarUrl: String?,
    frameUrl: String?,
    outerFrameUrl: String?,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 36.dp,
    contentDescription: String? = null,
    /** Used to warm frame cache for this chatter's ring frame. */
    userId: String? = null,
    playVideo: Boolean = true,
    animateFrames: Boolean = true,
) {
    // Never key ShopFrameCache by userId alone — that freezes the first equipped
    // frame forever after the user swaps cosmetics. URL-keyed cache is enough.
    ProfileAvatar(
        url = avatarUrl,
        avatarSize = avatarSize,
        frameUrl = frameUrl,
        outerFrameUrl = outerFrameUrl,
        frameCacheKey = null,
        outerFrameCacheKey = null,
        modifier = modifier,
        contentDescription = contentDescription,
        showBundledTestFrame = false,
        playVideo = playVideo,
        animateFrames = animateFrames,
    )
}
