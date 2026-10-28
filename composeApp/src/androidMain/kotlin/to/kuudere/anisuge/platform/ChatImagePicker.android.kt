package com.r3ap3redit.anisurgex.platform

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.r3ap3redit.anisurgex.platform.androidAppContext

@Composable
actual fun rememberChatImagePicker(
    allowVideo: Boolean,
    onError: (String) -> Unit,
    onResult: (ChatImagePick?) -> Unit,
): () -> Unit {
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        // Always end suppress after the system picker returns (success or cancel).
        AppLockController.endTransientLeave()
        if (uri == null) {
            onResult(null)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val pick = withContext(Dispatchers.IO) { readChatImage(uri, allowVideo) }
            if (pick != null) {
                onResult(pick)
            } else {
                onError("Could not prepare that image (convert failed or file too large)")
            }
        }
    }
    return {
        // Gallery / documents leave the process (ProcessLifecycle onStop) — don't treat as lock.
        AppLockController.beginTransientLeave()
        launcher.launch(if (allowVideo) "*/*" else "image/*")
    }
}

private fun readChatImage(uri: Uri, allowVideo: Boolean): ChatImagePick? {
    val resolver = androidAppContext.contentResolver
    val mime = resolver.getType(uri)?.lowercase() ?: "image/jpeg"
    val allowedImages = setOf("image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp", "image/heic", "image/heif")
    val allowedVideo = allowVideo && isProfileVideoMime(mime)
    if (mime !in allowedImages && !allowedVideo) {
        // Some pickers return application/octet-stream; fall back on extension for video.
        val nameHint = queryDisplayName(uri)?.lowercase().orEmpty()
        val extVideo = allowVideo && (
            nameHint.endsWith(".mp4") || nameHint.endsWith(".webm") || nameHint.endsWith(".m4v")
        )
        if (!extVideo) return null
    }

    var name = queryDisplayName(uri) ?: "image.jpg"
    val resolvedMime = when {
        isProfileVideoMime(mime) -> mime
        name.lowercase().endsWith(".webm") && allowVideo -> "video/webm"
        (name.lowercase().endsWith(".mp4") || name.lowercase().endsWith(".m4v")) && allowVideo -> "video/mp4"
        else -> mime
    }

    // Cap full-file buffering — unlimited readBytes() OOM'd 512MB heaps on large gallery picks.
    val maxRead = if (isProfileVideoMime(resolvedMime)) {
        PROFILE_VIDEO_RAW_MAX_BYTES.toInt()
    } else {
        com.r3ap3redit.anisurgex.utils.CappedByteRead.MAX_CHAT_MEDIA_BYTES
    }
    val bytes = resolver.openInputStream(uri)?.use { input ->
        val out = java.io.ByteArrayOutputStream(minOf(maxRead, 256 * 1024))
        val buf = ByteArray(16 * 1024)
        var total = 0
        while (total < maxRead) {
            val r = input.read(buf, 0, minOf(buf.size, maxRead - total))
            if (r < 0) break
            out.write(buf, 0, r)
            total += r
        }
        // Truncated by cap — reject rather than upload partial corrupt media.
        if (input.read() != -1) null else out.toByteArray()
    } ?: return null
    if (bytes.isEmpty()) return null

    if (isProfileVideoMime(resolvedMime)) {
        if (bytes.size.toLong() > PROFILE_VIDEO_RAW_MAX_BYTES) return null
        return ChatImagePick(bytes, resolvedMime, name, bytes.size.toLong())
    }

    // Convert to WebP (or keep small GIF) so ~2–20 MB photos still upload under the BFF cap.
    return prepareChatImageForUpload(bytes, resolvedMime, name)
}

private fun queryDisplayName(uri: Uri): String? {
    val resolver = androidAppContext.contentResolver
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0) return cursor.getString(idx)
        }
    }
    return null
}
