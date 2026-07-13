package com.r3ap3redit.anisurgex.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Chat message/profile avatar.
 *
 * List rows keep [playVideo]/[animateFrames] off so LazyColumn does not host
 * ExoPlayers + looping APNGs (that was the main scroll jank source).
 * Member sheets can pass both true for full cosmetics.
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
    playVideo: Boolean = false,
    animateFrames: Boolean = false,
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
