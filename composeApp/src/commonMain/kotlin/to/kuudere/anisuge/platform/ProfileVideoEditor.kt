package com.r3ap3redit.anisurgex.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.min
import kotlin.math.roundToInt

/** Coordinates refer to the displayed, auto-rotated source. Side is a fraction of its shorter edge. */
data class ProfileVideoCrop(val left: Double, val top: Double, val side: Double = 1.0) {
    fun bounded(meta: ProfileVideoMetadata): ProfileVideoCrop {
        require(left.isFinite() && top.isFinite() && side.isFinite()) { "Choose a valid square crop" }
        val size = side.coerceIn(0.1, 1.0)
        val pixels = min(meta.width, meta.height) * size
        return ProfileVideoCrop(left.coerceIn(0.0, 1.0 - pixels / meta.width),
            top.coerceIn(0.0, 1.0 - pixels / meta.height), size)
    }
    companion object {
        fun centered(meta: ProfileVideoMetadata): ProfileVideoCrop {
            val side = min(meta.width, meta.height).toDouble()
            return ProfileVideoCrop((meta.width - side) / 2 / meta.width,
                (meta.height - side) / 2 / meta.height)
        }
    }
}

data class ProfileVideoMetadata(val durationSeconds: Double, val width: Int, val height: Int) {
    init { require(durationSeconds.isFinite() && durationSeconds > 0 && width >= 2 && height >= 2) {
        "Could not read this video. Choose another MP4 or WebM file."
    } }
}
data class ProfileVideoSelection(val startSeconds: Double, val endSeconds: Double, val crop: ProfileVideoCrop) {
    fun validated(meta: ProfileVideoMetadata): ProfileVideoSelection {
        require(startSeconds.isFinite() && endSeconds.isFinite())
        val start = startSeconds.coerceIn(0.0, meta.durationSeconds)
        val end = endSeconds.coerceIn(start, meta.durationSeconds)
        require(end - start >= min(0.5, meta.durationSeconds) - 0.001 &&
            end - start <= PROFILE_VIDEO_MAX_SECONDS + 0.001) { "Select between 0.5 and 10 seconds" }
        return copy(startSeconds = start, endSeconds = end, crop = crop.bounded(meta))
    }
}
data class PreparedProfileVideo(val previewUrl: String, val pick: ChatImagePick, val metadata: ProfileVideoMetadata)

/** Avatar players yield their native resources while the dedicated editor is open. */
object ProfileVideoEditorPlayback { val active = MutableStateFlow(false) }

expect fun profileVideoCacheDirectory(): String
expect suspend fun readProfileVideoMetadata(path: String): ProfileVideoMetadata
/** Cancel only this export; never interrupt an unrelated episode download. */
expect suspend fun encodeProfileVideo(input: String, output: String, meta: ProfileVideoMetadata,
    selection: ProfileVideoSelection, scale: Int, crf: Int, vp9: Boolean): Int

@Composable
expect fun ProfileVideoEditorPlayer(
    url: String, start: Double, end: Double, seek: Double?, playing: Boolean,
    onPosition: (Double) -> Unit, onError: (String) -> Unit, modifier: Modifier = Modifier,
)

internal fun profileVideoExportArguments(input: String, output: String, meta: ProfileVideoMetadata,
    selection: ProfileVideoSelection, scale: Int, crf: Int, vp9: Boolean): List<String> {
    val edit = selection.validated(meta)
    val side = ((min(meta.width, meta.height) * edit.crop.side).toInt() / 2 * 2).coerceAtLeast(2)
    val x = ((edit.crop.left * meta.width).roundToInt() / 2 * 2).coerceIn(0, meta.width - side)
    val y = ((edit.crop.top * meta.height).roundToInt() / 2 * 2).coerceIn(0, meta.height - side)
    return listOf("-y", "-ss", edit.startSeconds.toString(), "-i", input,
        "-t", (edit.endSeconds - edit.startSeconds).toString(), "-map", "0:v:0", "-vf",
        "crop=$side:$side:$x:$y,scale=$scale:$scale,setsar=1,fps=24", "-an", "-sn", "-dn",
        "-map_metadata", "-1", "-metadata:s:v:0", "rotate=0", "-c:v", if (vp9) "libvpx-vp9" else "libvpx",
        "-b:v", if (vp9) "0" else "700k", "-crf", crf.toString(), "-pix_fmt", "yuv420p",
        "-deadline", "good", "-cpu-used", "4", "-auto-alt-ref", "0", "-f", "webm", output)
}

class ProfileVideoSource private constructor(
    private val directory: File, private val input: File, val metadata: ProfileVideoMetadata, private val name: String,
) {
    val previewUrl: String get() = input.toURI().toString()
    private val mutex = Mutex()
    private var closed = false

    suspend fun prepare(selection: ProfileVideoSelection): PreparedProfileVideo = mutex.withLock {
        withContext(Dispatchers.IO) {
            check(!closed)
            val edit = selection.validated(metadata)
            val candidate = File(directory, "attempt.webm")
            val best = File(directory, "preview.webm")
            best.delete()
            var lastError: String? = null
            try {
                codec@ for (vp9 in listOf(true, false)) {
                    for ((scale, crf) in listOf(512 to 36, 384 to 40, 320 to 42, 256 to 45)) {
                        currentCoroutineContext().ensureActive()
                        candidate.delete()
                        val rc = encodeProfileVideo(input.absolutePath, candidate.absolutePath, metadata, edit, scale, crf, vp9)
                        currentCoroutineContext().ensureActive()
                        if (rc != 0 || !candidate.exists() || candidate.length() == 0L) {
                            lastError = if (rc == -2) "WebM encoding is unavailable on this device. Try updating the app or using another device."
                                else "The encoder could not finish this clip. Try a shorter selection."
                            // A missing codec will not become available at a lower resolution.
                            if (rc == -2) break else continue
                        }
                        if (candidate.length() <= PROFILE_VIDEO_MAX_BYTES &&
                            (!best.exists() || candidate.length() < best.length())) candidate.copyTo(best, overwrite = true)
                        if (best.exists() && best.length() <= 1024 * 1024) break@codec
                    }
                    if (best.exists()) break@codec
                }
                check(best.exists()) { lastError ?: "Could not create a WebM under 3 MB. Try a shorter clip." }
                val outputMeta = readProfileVideoMetadata(best.absolutePath)
                check(outputMeta.width == outputMeta.height && outputMeta.durationSeconds <= PROFILE_VIDEO_MAX_SECONDS + 0.15 &&
                    kotlin.math.abs(outputMeta.durationSeconds - (edit.endSeconds - edit.startSeconds)) <= 0.15) {
                    "The video export could not be verified. Try another clip."
                }
                val bytes = best.readBytes()
                PreparedProfileVideo(best.toURI().toString(), ChatImagePick(bytes, "video/webm",
                    "$name-square.webm", bytes.size.toLong()), outputMeta)
            } finally { candidate.delete() }
        }
    }

    suspend fun close() = withContext(NonCancellable + Dispatchers.IO) {
        mutex.withLock {
            closed = true
            // Native player disposal can briefly retain an open file, especially on Windows.
            repeat(5) { if (directory.deleteRecursively()) return@withLock else delay(100) }
        }
    }

    companion object {
        suspend fun open(pick: ChatImagePick): ProfileVideoSource {
            var opened: ProfileVideoSource? = null
            try {
                return withContext(Dispatchers.IO) {
                    require(isProfileVideoMime(pick.mimeType) && pick.bytes.isNotEmpty() && pick.bytes.size <= PROFILE_VIDEO_RAW_MAX_BYTES) {
                        "Choose an MP4 or WebM video under 100 MB"
                    }
                    val root = File(profileVideoCacheDirectory()).apply { mkdirs() }
                    val directory = File.createTempFile("profile-editor-", "", root).apply { delete(); mkdirs() }
                    try {
                        val input = File(directory, if (pick.mimeType == "video/webm") "input.webm" else "input.mp4")
                        input.writeBytes(pick.bytes)
                        val meta = readProfileVideoMetadata(input.absolutePath)
                        currentCoroutineContext().ensureActive()
                        ProfileVideoSource(directory, input, meta, pick.fileName.substringBeforeLast('.').ifBlank { "profile" })
                            .also { opened = it }
                    } catch (e: Throwable) { directory.deleteRecursively(); throw e }
                }
            } catch (e: Throwable) {
                // withContext has prompt cancellation on its return; clean even if ownership
                // could not be handed back to the editor after the file was opened.
                opened?.close()
                throw e
            }
        }
    }
}
