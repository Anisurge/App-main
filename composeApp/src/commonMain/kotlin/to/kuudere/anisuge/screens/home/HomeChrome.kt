package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.runtime.compositionLocalOf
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

/** Compact floating capsule. Icon-only, so the pill hugs the 44.dp tap targets. */
internal val NAV_DOCK_FLOATING_PILL_HEIGHT = 52.dp

/** Air above and below the floating capsule. Replaces the previous 16.dp vertical pad. */
internal val NAV_DOCK_FLOATING_VERTICAL_PAD = 8.dp

/** Docked bar height when floating navigation is off. Icon-only, same hug as the capsule. */
internal val NAV_DOCK_DOCKED_HEIGHT = 52.dp

/** Extra scroll room so the last row sits fully above the dock. */
internal val NAV_DOCK_CONTENT_GAP = 10.dp

/** Bottom pad when the nav bar is hidden (chat, mobile settings detail). */
internal val NAV_DOCK_HIDDEN_CLEARANCE = 16.dp

/**
 * Estimated overlay height before the bar is measured.
 * Floating height is pill plus the vertical margins around it. System insets are
 * added later by the measured bar.
 */
internal fun navDockFallbackHeight(floating: Boolean, immersive: Boolean = false): Dp {
    val pill = when {
        immersive -> 50.dp
        floating -> NAV_DOCK_FLOATING_PILL_HEIGHT
        else -> NAV_DOCK_DOCKED_HEIGHT
    }
    val pad = if (floating) NAV_DOCK_FLOATING_VERTICAL_PAD * 2 else 0.dp
    return pill + pad
}

/**
 * Scroll clearance so the last row can sit fully above the dock.
 *
 * Overlaying bars (floating dock, or any desktop bar drawn over content) use the
 * measured bar height plus [NAV_DOCK_CONTENT_GAP]. A docked mobile bar already
 * shrinks the content box, so lists only need the gap. A hidden bar uses a small
 * page pad instead of dock clearance.
 */
internal fun navDockContentClearance(
    barOverlaysContent: Boolean,
    measuredBarHeight: Dp,
    fallbackBarHeight: Dp = navDockFallbackHeight(floating = true),
    navVisible: Boolean = true,
): Dp {
    if (!navVisible) return NAV_DOCK_HIDDEN_CLEARANCE
    if (!barOverlaysContent) return NAV_DOCK_CONTENT_GAP
    val bar = if (measuredBarHeight > 0.dp) measuredBarHeight else fallbackBarHeight
    return bar.coerceAtLeast(0.dp) + NAV_DOCK_CONTENT_GAP
}

internal data class NavDockLayout(
    val floating: Boolean,
    val overlaying: Boolean,
    val navVisible: Boolean,
    val measuredBarHeight: Dp,
    val contentClearance: Dp,
)

internal fun navDockLayout(
    floating: Boolean,
    overlaying: Boolean,
    navVisible: Boolean,
    measuredBarHeight: Dp,
    immersive: Boolean = false,
): NavDockLayout {
    val fallback = navDockFallbackHeight(floating, immersive)
    val measured = if (measuredBarHeight > 0.dp) measuredBarHeight else fallback
    return NavDockLayout(
        floating = floating,
        overlaying = overlaying,
        navVisible = navVisible,
        measuredBarHeight = measured,
        contentClearance = navDockContentClearance(
            barOverlaysContent = overlaying,
            measuredBarHeight = measured,
            fallbackBarHeight = fallback,
            navVisible = navVisible,
        ),
    )
}

/** Provided by [HomeScreen] from the measured dock. Tabs read [NavDockLayout.contentClearance]. */
internal val LocalNavDockLayout = compositionLocalOf {
    navDockLayout(
        floating = true,
        overlaying = true,
        navVisible = true,
        measuredBarHeight = navDockFallbackHeight(floating = true),
    )
}

/** First token of the signed-in name, or null when the profile has no usable name. */
internal fun homeFirstName(username: String?, displayName: String?, name: String?): String? {
    val raw = username?.trim()?.takeIf { it.isNotEmpty() }
        ?: displayName?.trim()?.takeIf { it.isNotEmpty() }
        ?: name?.trim()?.takeIf { it.isNotEmpty() }
        ?: return null
    return raw.split(" ", limit = 2).firstOrNull()?.takeIf { it.isNotBlank() } ?: raw
}

internal fun heroSpotlightLabel(rank: Int): String = "#${rank.coerceAtLeast(1)} SPOTLIGHT"

internal fun heroWatchCtaLabel(episodeNumber: Int?): String {
    val episode = episodeNumber?.takeIf { it > 0 }
    return if (episode != null) "Watch Episode $episode" else "Watch Now"
}

internal fun heroAudioBadge(subbed: Int, dubbed: Int): String = when {
    dubbed > 0 && subbed > 0 -> "SUB • DUB"
    dubbed > 0 -> "DUB"
    else -> "SUB"
}

internal fun heroWatchEpisode(itemEpisode: Int?, latestEpisode: Int?): Int? =
    itemEpisode?.takeIf { it > 0 } ?: latestEpisode?.takeIf { it > 0 }

internal fun heroSynopsisText(raw: String): String =
    raw.replace(Regex("<[^>]*>"), " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("\n", " ")
        .replace(Regex("\\s+"), " ")
        .trim()

internal fun continueLanguageBadge(language: String?): String? = when (language?.trim()?.lowercase()) {
    "dub" -> "DUB"
    "sub" -> "SUB"
    else -> language?.trim()?.takeIf { it.isNotEmpty() }?.uppercase()
}

/** Catalog or local continue-watching rows that Home can still paint while offline. */
internal fun homeHasCachedBrowseData(
    latestAired: Boolean,
    trendingWeek: Boolean,
    continueWatching: Boolean,
    recommended: Boolean,
): Boolean = latestAired || trendingWeek || continueWatching || recommended
