package com.r3ap3redit.anisurgex.ui

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.scale
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
actual fun ProfileVideoPoster(
    url: String,
    modifier: Modifier,
    contentDescription: String?,
) {
    val cacheDir = LocalContext.current.cacheDir
    var bitmap by remember(url) { mutableStateOf(VideoPosterCache.peek(url)) }

    LaunchedEffect(url) {
        if (bitmap != null) return@LaunchedEffect
        bitmap = VideoPosterCache.load(url, cacheDir)
    }

    val frame = bitmap
    if (frame != null) {
        Image(
            bitmap = frame.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(modifier.background(Color(0xFF2A2A2A)), contentAlignment = Alignment.Center) {
            Icon(
                Icons.Default.Person,
                contentDescription = contentDescription,
                tint = Color.White.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxSize(0.55f),
            )
        }
    }
}

private object VideoPosterCache {
    private const val MAX_POSTER_SOURCE_BYTES = 8 * 1024 * 1024
    private const val MAX_ENTRIES = 48
    private val cache = object : LruCache<String, Bitmap>(MAX_ENTRIES) {
        override fun sizeOf(key: String, value: Bitmap): Int = 1
    }

    fun peek(url: String): Bitmap? = synchronized(cache) { cache.get(url) }

    suspend fun load(url: String, cacheDir: File): Bitmap? = withContext(Dispatchers.IO) {
        synchronized(cache) { cache.get(url) }?.let { return@withContext it }
        val frame = runCatching {
            MediaMetadataRetriever().use { retriever ->
                retriever.setDataSource(url, HashMap())
                retriever.getFrameAtTime(
                    0L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                )
            }
        }.getOrNull() ?: loadFromLocalFile(url, cacheDir) ?: return@withContext null
        // Downscale for chat-size avatars to keep memory low.
        val scaled = if (frame.width > 256 || frame.height > 256) {
            val scale = 256f / maxOf(frame.width, frame.height)
            val w = (frame.width * scale).toInt().coerceAtLeast(1)
            val h = (frame.height * scale).toInt().coerceAtLeast(1)
            (frame).scale(w, h, true).also {
                if (it !== frame) frame.recycle()
            }
        } else {
            frame
        }
        synchronized(cache) { cache.put(url, scaled) }
        scaled
    }

    // Some Android decoders can extract a WebM frame only from a seekable local file.
    private fun loadFromLocalFile(url: String, cacheDir: File): Bitmap? = runCatching {
        val file = File.createTempFile("profile-poster-", ".video", cacheDir)
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                connection.inputStream.use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var size = 0
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            size += count
                            if (size > MAX_POSTER_SOURCE_BYTES) return null
                            output.write(buffer, 0, count)
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }
            MediaMetadataRetriever().use { retriever ->
                retriever.setDataSource(file.absolutePath)
                retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            }
        } finally {
            file.delete()
        }
    }.getOrNull()
}

private inline fun <T> MediaMetadataRetriever.use(block: (MediaMetadataRetriever) -> T): T {
    try {
        return block(this)
    } finally {
        runCatching { release() }
    }
}
