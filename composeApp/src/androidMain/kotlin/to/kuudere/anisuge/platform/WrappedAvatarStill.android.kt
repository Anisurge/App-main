package com.r3ap3redit.anisurgex.platform

import android.media.MediaMetadataRetriever
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.r3ap3redit.anisurgex.ui.isProfileVideoUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

actual suspend fun loadWrappedAvatarStill(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        if (isProfileVideoUrl(url)) {
            MediaMetadataRetriever().use { retriever ->
                retriever.setDataSource(url, HashMap())
                retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.asImageBitmap()
            }
        } else {
            decodeImageBitmap(URL(url).openStream().use { it.readBytes() })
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
