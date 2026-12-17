package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.player.VideoPlayerState

/** Head of an upcoming reel to pull into the disk cache before the user swipes to it. */
data class ReelPrefetchTarget(val url: String, val bytes: Long)

/** Player buffer thresholds for short clips. Values mirror Media3's DefaultLoadControl knobs. */
data class ReelBufferConfig(
    val minBufferMs: Int,
    val maxBufferMs: Int,
    val bufferForPlaybackMs: Int,
    val bufferForPlaybackAfterRebufferMs: Int,
    /** Hard byte cap on the in-memory buffer; keeps 1080p VP9 inside a small heap. */
    val targetBufferBytes: Int,
    val prioritizeTimeOverSize: Boolean,
)

/**
 * Reels start on the first keyframe instead of filling an episode-sized buffer,
 * and only the first seconds of the next clips are fetched ahead (to disk, not RAM).
 */
object ReelPlaybackTuning {
    const val CACHE_BYTES: Long = 128L * 1024 * 1024
    const val LOW_MEMORY_CACHE_BYTES: Long = 64L * 1024 * 1024

    /** Seconds of each upcoming clip worth caching: enough for an instant start. */
    private const val PREFETCH_SECONDS = 3.0
    private const val MIN_PREFETCH_BYTES: Long = 512L * 1024
    private const val MAX_PREFETCH_BYTES: Long = 3L * 1024 * 1024
    private const val LOW_MEMORY_MAX_PREFETCH_BYTES: Long = 3L * 1024 * 1024 / 2
    /** Used when the feed does not report size/duration (~5.6 Mbps clips today). */
    private const val FALLBACK_PREFETCH_BYTES: Long = 2L * 1024 * 1024

    fun cacheBytes(lowMemory: Boolean): Long = if (lowMemory) LOW_MEMORY_CACHE_BYTES else CACHE_BYTES

    fun bufferConfig(lowMemory: Boolean): ReelBufferConfig = if (lowMemory) {
        ReelBufferConfig(
            minBufferMs = 2_000,
            maxBufferMs = 6_000,
            bufferForPlaybackMs = 300,
            bufferForPlaybackAfterRebufferMs = 800,
            targetBufferBytes = 6 * 1024 * 1024,
            prioritizeTimeOverSize = false,
        )
    } else {
        ReelBufferConfig(
            minBufferMs = 3_000,
            maxBufferMs = 12_000,
            bufferForPlaybackMs = 400,
            bufferForPlaybackAfterRebufferMs = 1_000,
            targetBufferBytes = 16 * 1024 * 1024,
            prioritizeTimeOverSize = false,
        )
    }

    /** Posters (~150 KB JPEGs) preloaded past the current reel. */
    fun posterPrefetchCount(lowMemory: Boolean): Int = if (lowMemory) 2 else 4

    /** How many reels after the current one get their head cached. */
    fun prefetchCount(lowMemory: Boolean): Int = if (lowMemory) 1 else 2

    /** Bytes covering the moov box plus the first [PREFETCH_SECONDS] of [item]. */
    fun prefetchBytes(item: ReelItem, lowMemory: Boolean): Long {
        val cap = if (lowMemory) LOW_MEMORY_MAX_PREFETCH_BYTES else MAX_PREFETCH_BYTES
        val estimate = if (item.fileSize > 0 && item.duration > 0.5) {
            val bytesPerSecond = item.fileSize / item.duration
            (bytesPerSecond * PREFETCH_SECONDS).toLong() + 64L * 1024
        } else {
            FALLBACK_PREFETCH_BYTES
        }
        val bounded = estimate.coerceIn(MIN_PREFETCH_BYTES, cap)
        return if (item.fileSize > 0) minOf(bounded, item.fileSize) else bounded
    }

    /** The next reels after [current] that have a playable URL, nearest first. */
    fun upcomingTargets(items: List<ReelItem>, current: Int, lowMemory: Boolean): List<ReelPrefetchTarget> {
        if (current < 0) return emptyList()
        return items
            .drop(current + 1)
            .asSequence()
            .filter { it.videoUrl.startsWith("http://") || it.videoUrl.startsWith("https://") }
            .take(prefetchCount(lowMemory))
            .map { ReelPrefetchTarget(it.videoUrl, prefetchBytes(it, lowMemory)) }
            .toList()
    }
}

/**
 * Renders one reel. Android plays through Media3 into a TextureView with a disk cache and
 * head-of-next-clip prefetch; other platforms use the shared mpv surface.
 */
@Composable
expect fun ReelVideoSurface(
    state: VideoPlayerState,
    modifier: Modifier,
    upcoming: List<ReelPrefetchTarget>,
)

/** Where the video view sits inside its reel viewport, in pixels. May extend past the viewport when cropping. */
data class ReelVideoPlacement(val left: Int, val top: Int, val width: Int, val height: Int)

/**
 * Places a video of [videoAspect] (display width / height) inside a [viewWidth] x [viewHeight] viewport,
 * always centred on both axes.
 *
 * [crop] scales until the viewport is covered (portrait reels, like Instagram), so the overflow is split
 * evenly between left/right or top/bottom. Otherwise the whole frame is letterboxed, centred.
 */
fun reelVideoPlacement(
    viewWidth: Int,
    viewHeight: Int,
    videoAspect: Float,
    crop: Boolean,
): ReelVideoPlacement {
    if (viewWidth <= 0 || viewHeight <= 0) return ReelVideoPlacement(0, 0, viewWidth.coerceAtLeast(0), viewHeight.coerceAtLeast(0))
    if (videoAspect <= 0f || videoAspect.isNaN() || videoAspect.isInfinite()) {
        return ReelVideoPlacement(0, 0, viewWidth, viewHeight)
    }
    val viewAspect = viewWidth.toFloat() / viewHeight
    val videoWiderThanView = videoAspect > viewAspect
    // Cover: grow along the axis where the video overflows. Contain: shrink along the other axis.
    val fitWidth = if (crop) !videoWiderThanView else videoWiderThanView
    val w: Int
    val h: Int
    if (fitWidth) {
        w = viewWidth
        h = Math.round(viewWidth / videoAspect)
    } else {
        h = viewHeight
        w = Math.round(viewHeight * videoAspect)
    }
    return ReelVideoPlacement(
        left = Math.floorDiv(viewWidth - w, 2),
        top = Math.floorDiv(viewHeight - h, 2),
        width = w,
        height = h,
    )
}

/** Fill the viewport for portrait reels. Keep landscape and square frames intact. */
internal fun portraitReelPlacement(viewWidth: Int, viewHeight: Int, videoAspect: Float): ReelVideoPlacement =
    reelVideoPlacement(viewWidth, viewHeight, videoAspect, crop = videoAspect > 0f && videoAspect < 1f)

/** Display width divided by height, including the pixel shape and any rotation still to apply. */
internal fun reelDisplayAspect(width: Int, height: Int, pixelAspect: Float, rotationDegrees: Int): Float? {
    if (width <= 0 || height <= 0 || pixelAspect <= 0f || !pixelAspect.isFinite()) return null
    val aspect = width * pixelAspect / height
    return if (rotationDegrees % 180 == 0) aspect else 1f / aspect
}
