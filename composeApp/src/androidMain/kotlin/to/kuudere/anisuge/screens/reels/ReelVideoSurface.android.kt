@file:OptIn(UnstableApi::class)

package com.r3ap3redit.anisurgex.screens.reels

import android.content.Context
import android.view.TextureView
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.r3ap3redit.anisurgex.platform.isLowMemoryDevice
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import com.r3ap3redit.anisurgex.ui.clearFocusQuietly
import com.r3ap3redit.anisurgex.ui.wrapNonFocusableForCompose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.concurrent.Executors

/**
 * Media3 reel player.
 *
 * Reels used the shared mpv core through a SurfaceView. Inside the pager + Haze blur
 * source + AnimatedContent tab host that surface showed black while audio played, and
 * the shared core's delayed detach from the previous page could unhook the new page's
 * surface. A TextureView composites like any other view, so the frame always shows, and
 * each reel owns its own player, so no other screen can detach it.
 */
@Composable
actual fun ReelVideoSurface(
    state: VideoPlayerState,
    modifier: Modifier,
    upcoming: List<ReelPrefetchTarget>,
) {
    val context = LocalContext.current
    val url = state.config.url
    val lowMemory = remember { isLowMemoryDevice() }
    var firstFrame by remember(url) { mutableStateOf(false) }
    var videoAspect by remember(url) { mutableStateOf(0f) }

    val player = remember(url) {
        val cfg = ReelPlaybackTuning.bufferConfig(lowMemory)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                cfg.minBufferMs,
                cfg.maxBufferMs,
                cfg.bufferForPlaybackMs,
                cfg.bufferForPlaybackAfterRebufferMs,
            )
            .setTargetBufferBytes(cfg.targetBufferBytes)
            .setPrioritizeTimeOverSizeThresholds(cfg.prioritizeTimeOverSize)
            .build()
        // Fallback lets a second VP9/H.264 decoder take over when the first refuses 1080x1920.
        val renderers = DefaultRenderersFactory(context).setEnableDecoderFallback(true)
        ExoPlayer.Builder(context, renderers)
            .setMediaSourceFactory(DefaultMediaSourceFactory(ReelsMediaCache.dataSourceFactory(context, lowMemory)))
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                repeatMode = if (state.config.loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                volume = if (state.isMuted) 0f else 1f
                playWhenReady = state.config.autoPlay && !state.pauseRequested
                setMediaItem(MediaItem.fromUri(url))
                prepare()
            }
    }

    DisposableEffect(player) {
        var retried = false
        state.isBuffering = true
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                state.isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    state.hasLoadedMedia = true
                    state.error = null
                    val d = player.duration
                    if (d != C.TIME_UNSET && d > 0) state.duration = d / 1000.0
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                state.isPlaying = isPlaying
            }

            override fun onRenderedFirstFrame() {
                firstFrame = true
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    val w = videoSize.width * videoSize.pixelWidthHeightRatio
                    val h = videoSize.height.toFloat()
                    // A TextureView does not rotate frames itself; use the displayed orientation.
                    val rotated = videoSize.unappliedRotationDegrees % 180 != 0
                    videoAspect = if (rotated) h / w else w / h
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!retried) {
                    // One silent retry covers a dropped connection on a flaky mobile link.
                    retried = true
                    player.prepare()
                    return
                }
                state.isBuffering = false
                state.error = error.errorCodeName
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.clearVideoSurface()
            player.release()
            // Leaving the reel (swipe or tab switch) stops any head download still running;
            // the next active reel starts a fresh one.
            ReelPrefetcher.cancel()
            state.isPlaying = false
        }
    }

    LaunchedEffect(player) {
        while (isActive) {
            val d = player.duration
            if (d != C.TIME_UNSET && d > 0) state.duration = d / 1000.0
            state.position = player.currentPosition.coerceAtLeast(0L) / 1000.0
            state.bufferedPosition = player.bufferedPosition.coerceAtLeast(0L) / 1000.0
            delay(250)
        }
    }

    LaunchedEffect(player, state.pauseRequested) {
        player.playWhenReady = !state.pauseRequested
        state.isPaused = state.pauseRequested
    }

    LaunchedEffect(player, state.isMuted) {
        player.volume = if (state.isMuted) 0f else 1f
    }

    // Only fetch ahead once this clip shows its first frame, so the next clips never
    // compete with the one on screen for a slow link.
    LaunchedEffect(player, upcoming) {
        if (upcoming.isEmpty()) return@LaunchedEffect
        withTimeoutOrNull(5_000) { snapshotFlow { firstFrame }.first { it } }
        ReelPrefetcher.prefetch(context, upcoming, lowMemory)
    }

    AndroidView(
        factory = { ctx ->
            val frame = ReelVideoLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
            }
            val texture = TextureView(ctx).apply {
                isFocusable = false
                isFocusableInTouchMode = false
                isClickable = false
            }
            frame.addView(texture)
            wrapNonFocusableForCompose(ctx, frame).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
            }
        },
        update = { host ->
            val frame = host.getChildAt(0) as? ReelVideoLayout ?: return@AndroidView
            val texture = frame.getChildAt(0) as? TextureView ?: return@AndroidView
            if (frame.tag !== player) {
                frame.tag = player
                player.setVideoTextureView(texture)
            }
            frame.videoAspect = videoAspect
            // Thumbnail underneath stays visible until a real frame is drawn.
            host.alpha = if (firstFrame) 1f else 0f
            host.keepScreenOn = state.isPlaying || state.isBuffering
        },
    )
}

/** Disk LRU shared by the reel player and the prefetcher. Holds clip bytes on disk, not in RAM. */
private object ReelsMediaCache {
    @Volatile private var cache: SimpleCache? = null

    private fun cache(context: Context, lowMemory: Boolean): SimpleCache {
        cache?.let { return it }
        return synchronized(this) {
            cache ?: run {
                val appContext = context.applicationContext
                SimpleCache(
                    File(appContext.cacheDir, "reels_cache"),
                    LeastRecentlyUsedCacheEvictor(ReelPlaybackTuning.cacheBytes(lowMemory)),
                    StandaloneDatabaseProvider(appContext),
                ).also { cache = it }
            }
        }
    }

    fun dataSourceFactory(context: Context, lowMemory: Boolean): CacheDataSource.Factory {
        val upstream = DefaultHttpDataSource.Factory()
            .setUserAgent("AniSurge/Reels")
            .setConnectTimeoutMs(6_000)
            .setReadTimeoutMs(8_000)
            .setAllowCrossProtocolRedirects(true)
            .setKeepPostFor302Redirects(false)
        return CacheDataSource.Factory()
            .setCache(cache(context, lowMemory))
            .setUpstreamDataSourceFactory(upstream)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }
}

/**
 * Pulls the head of upcoming reels into [ReelsMediaCache] on one low-priority thread.
 * A new request (the user swiped) cancels whatever is still downloading.
 */
private object ReelPrefetcher {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "reels-prefetch").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
        }
    }
    private val lock = Any()
    private var generation = 0
    private var active: CacheWriter? = null

    fun cancel() {
        synchronized(lock) {
            generation += 1
            active?.cancel()
            active = null
        }
    }

    fun prefetch(context: Context, targets: List<ReelPrefetchTarget>, lowMemory: Boolean) {
        val appContext = context.applicationContext
        val gen = synchronized(lock) {
            generation += 1
            active?.cancel()
            active = null
            generation
        }
        executor.execute {
            val factory = ReelsMediaCache.dataSourceFactory(appContext, lowMemory)
            for (target in targets) {
                val writer = synchronized(lock) {
                    if (gen != generation) return@execute
                    CacheWriter(
                        factory.createDataSource(),
                        DataSpec.Builder()
                            .setUri(target.url)
                            .setPosition(0)
                            .setLength(target.bytes)
                            .build(),
                        null,
                        null,
                    ).also { active = it }
                }
                try {
                    writer.cache()
                } catch (_: Exception) {
                    // Cancelled or network error: the player simply streams it later.
                } finally {
                    synchronized(lock) { if (active === writer) active = null }
                }
            }
        }
    }
}

/**
 * Keeps the TextureView always centred and cropped/letterboxed per [reelVideoPlacement].
 *
 * Media3's AspectRatioFrameLayout resizes *itself* in ZOOM mode (on a 20:9 phone a 9:16 clip
 * becomes ~25% wider than the screen). The Compose AndroidView holder cannot lay out a child
 * larger than itself, so that extra width all spilled off the right edge. This layout always
 * measures to the viewport and places the TextureView centred, overflowing evenly.
 */
private class ReelVideoLayout(context: Context) : ViewGroup(context) {
    var videoAspect: Float = 0f
        set(value) {
            if (field != value) {
                field = value
                requestLayout()
            }
        }

    init {
        clipChildren = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(w, h)
        val p = reelVideoPlacement(w, h, videoAspect, crop = videoAspect > 0f && videoAspect < PORTRAIT_CROP_MAX_ASPECT)
        for (i in 0 until childCount) {
            getChildAt(i).measure(
                MeasureSpec.makeMeasureSpec(p.width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(p.height, MeasureSpec.EXACTLY),
            )
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val w = r - l
        val h = b - t
        val p = reelVideoPlacement(w, h, videoAspect, crop = videoAspect > 0f && videoAspect < PORTRAIT_CROP_MAX_ASPECT)
        for (i in 0 until childCount) {
            getChildAt(i).layout(p.left, p.top, p.left + p.width, p.top + p.height)
        }
    }

    private companion object {
        /** Portrait clips fill the screen like Instagram; landscape and square ones letterbox. */
        const val PORTRAIT_CROP_MAX_ASPECT = 0.8f
    }
}
