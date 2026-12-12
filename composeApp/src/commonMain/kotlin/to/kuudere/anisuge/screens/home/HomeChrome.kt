package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Seasonal overlays (snowfall) are skipped on Settings and on the full-bleed Reels feed. */
internal fun seasonalEffectsVisibleOn(tab: AnisugTab): Boolean =
    tab != AnisugTab.Settings && tab != AnisugTab.Reels

/**
 * How far the Reels overlay (caption, action rail, progress line) must sit above the
 * reel's bottom edge to clear the nav bar.
 *
 * A docked bar already shrinks the content area, so the reel ends right on top of it and
 * the inset is zero. A floating dock (or the desktop bar) is drawn over the reel; its
 * measured height already includes the system navigation inset and its own margins.
 */
internal fun reelsOverlayBarInset(barDrawnOverContent: Boolean, barHeight: Dp): Dp =
    if (barDrawnOverContent) barHeight.coerceAtLeast(0.dp) else 0.dp
