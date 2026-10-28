@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.r3ap3redit.anisurgex.platform

import android.media.MediaCodec
import android.media.MediaMuxer
import android.os.Handler
import android.os.Looper
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.Metadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.MediaFormatUtil
import androidx.media3.effect.Crop
import androidx.media3.effect.FrameDropEffect
import androidx.media3.effect.Presentation
import androidx.media3.muxer.Muxer
import androidx.media3.transformer.*
import com.google.common.collect.ImmutableList
import java.nio.ByteBuffer
import kotlin.coroutines.resume
import kotlinx.coroutines.*

/** RxFFmpeg 4.9.0 has no libvpx. Media3 uses Android's VP9/VP8 encoders and an actual WebM muxer. */
internal suspend fun encodeProfileWebm(input: String, output: String, meta: ProfileVideoMetadata,
    selection: ProfileVideoSelection, scale: Int, vp9: Boolean): Int = withContext(Dispatchers.Main.immediate) {
    val mime = if (vp9) MimeTypes.VIDEO_VP9 else MimeTypes.VIDEO_VP8
    if (EncoderSelector.DEFAULT.selectEncoderInfos(mime).isEmpty()) return@withContext -2
    val edit = selection.validated(meta)
    val side = (kotlin.math.min(meta.width, meta.height) * edit.crop.side).toInt() / 2 * 2
    val x = (edit.crop.left * meta.width).toInt() / 2 * 2
    val y = (edit.crop.top * meta.height).toInt() / 2 * 2
    val crop = Crop((2.0 * x / meta.width - 1).toFloat(), (2.0 * (x + side) / meta.width - 1).toFloat(),
        (1 - 2.0 * (y + side) / meta.height).toFloat(), (1 - 2.0 * y / meta.height).toFloat())
    val item = MediaItem.Builder().setUri(java.io.File(input).toURI().toString())
        .setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs((edit.startSeconds * 1000).toLong())
            .setEndPositionMs((edit.endSeconds * 1000).toLong()).build()).build()
    val edited = EditedMediaItem.Builder(item).setRemoveAudio(true).setFrameRate(24)
        .setEffects(Effects(emptyList(), listOf(crop,
            Presentation.createForWidthAndHeight(scale, scale, Presentation.LAYOUT_SCALE_TO_FIT),
            FrameDropEffect.createDefaultFrameDropEffect(24f)))).build()
    val bitrate = when { scale >= 512 -> 700_000; scale >= 384 -> 500_000; scale >= 320 -> 350_000; else -> 250_000 }
    suspendCancellableCoroutine { continuation ->
        val transformer = Transformer.Builder(androidAppContext)
            .setVideoMimeType(mime)
            .setEncoderFactory(DefaultEncoderFactory.Builder(androidAppContext).setEnableFallback(false)
                .setRequestedVideoEncoderSettings(VideoEncoderSettings.Builder().setBitrate(bitrate).build()).build())
            .setMuxerFactory(ProfileWebmMuxerFactory())
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    if (continuation.isActive) continuation.resume(0)
                }
                override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                    android.util.Log.w("ProfileWebm", "WebM export failed", exportException)
                    if (continuation.isActive) continuation.resume(1)
                }
            }).build()
        continuation.invokeOnCancellation {
            // Transformer operations must run on its application looper, including cancellation.
            if (Looper.myLooper() == Looper.getMainLooper()) transformer.cancel()
            else Handler(Looper.getMainLooper()).post { transformer.cancel() }
        }
        try { transformer.start(edited, output) }
        catch (e: Exception) {
            transformer.cancel()
            if (continuation.isActive) continuation.resume(1)
        }
    }
}

private class ProfileWebmMuxerFactory : Muxer.Factory {
    override fun create(path: String): Muxer = try { ProfileWebmMuxer(path) }
        catch (e: Exception) { throw Muxer.MuxerException("Could not create WebM", e) }
    override fun getSupportedSampleMimeTypes(trackType: Int): ImmutableList<String> =
        if (trackType == C.TRACK_TYPE_VIDEO) ImmutableList.of(MimeTypes.VIDEO_VP9, MimeTypes.VIDEO_VP8) else ImmutableList.of()
}

/** Single video track only: audio has already been removed by EditedMediaItem. */
private class ProfileWebmMuxer(path: String) : Muxer {
    private val muxer = MediaMuxer(path, MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM)
    private data class Track(val index: Int) : Muxer.TrackToken
    private var started = false
    private var closed = false
    override fun addTrack(format: Format): Muxer.TrackToken = try {
        check(!started && !closed)
        check(format.sampleMimeType == MimeTypes.VIDEO_VP9 || format.sampleMimeType == MimeTypes.VIDEO_VP8)
        val track = Track(muxer.addTrack(MediaFormatUtil.createMediaFormatFromFormat(format)))
        muxer.start(); started = true
        track
    } catch (e: Exception) { throw Muxer.MuxerException("Could not start WebM", e) }
    override fun writeSampleData(trackToken: Muxer.TrackToken, byteBuffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo) {
        try { muxer.writeSampleData((trackToken as Track).index, byteBuffer, bufferInfo) }
        catch (e: Exception) { throw Muxer.MuxerException("Could not write WebM", e) }
    }
    override fun addMetadataEntry(metadataEntry: Metadata.Entry) = Unit
    override fun close() {
        if (closed) return
        closed = true
        try { if (started) muxer.stop() }
        catch (e: Exception) { throw Muxer.MuxerException("Could not finish WebM", e) }
        finally { muxer.release() }
    }
}
