package com.r3ap3redit.anisurgex.screens.reels

/** Viewport width at which Tsuki switches from a full-bleed phone reel to a cinematic desktop stage. */
internal const val TSUKI_COMPACT_MAX_WIDTH = 840f

/** Width reserved beside the cinematic stage for the action rail. */
internal const val TSUKI_ACTION_DOCK_WIDTH = 68f

/** Space reserved above the stage for the compact corner header. */
internal const val TSUKI_TOP_RESERVE = 52f

data class TsukiStageSize(val width: Float, val height: Float)

internal fun tsukiUsesCinematicStage(viewportWidth: Float): Boolean =
    viewportWidth >= TSUKI_COMPACT_MAX_WIDTH

/** Display aspect (width / height). Prefer decoded frame size, then feed metadata. */
internal fun reelStageAspect(
    width: Int,
    height: Int,
    decodedWidth: Int = 0,
    decodedHeight: Int = 0,
): Float {
    val w = if (decodedWidth > 0) decodedWidth else width
    val h = if (decodedHeight > 0) decodedHeight else height
    if (w <= 0 || h <= 0) return 9f / 16f
    val aspect = w.toFloat() / h.toFloat()
    return if (aspect.isFinite() && aspect > 0f) aspect else 9f / 16f
}

/**
 * Fits a clip of [videoAspect] (width / height) into the desktop cinematic stage.
 *
 * Portrait clips take about 90% of the available viewing height. Landscape clips
 * use a wider cinematic frame. The original aspect ratio is never stretched.
 */
internal fun tsukiCinematicStage(
    viewportWidth: Float,
    viewportHeight: Float,
    videoAspect: Float,
    bottomInset: Float,
    immersive: Boolean = false,
): TsukiStageSize {
    val aspect = if (videoAspect.isFinite() && videoAspect > 0f) videoAspect else 9f / 16f
    val top = if (immersive) 10f else TSUKI_TOP_RESERVE
    val bottom = if (immersive) 16f else (bottomInset + 6f).coerceAtLeast(12f)
    val side = if (immersive) 16f else 28f
    val rail = if (immersive) 0f else TSUKI_ACTION_DOCK_WIDTH + 16f
    val availW = (viewportWidth - side * 2f - rail).coerceAtLeast(200f)
    val availH = (viewportHeight - top - bottom).coerceAtLeast(280f)
    val targetH = availH * if (immersive) 0.96f else 0.90f

    val width: Float
    val height: Float
    if (aspect >= 1f) {
        var w = availW * 0.94f
        var h = w / aspect
        if (h > targetH) {
            h = targetH
            w = h * aspect
        }
        width = w
        height = h
    } else {
        var h = targetH
        var w = h * aspect
        if (w > availW) {
            w = availW
            h = w / aspect
        }
        width = w
        height = h
    }
    return TsukiStageSize(
        width = width.coerceAtLeast(140f),
        height = height.coerceAtLeast(180f),
    )
}
