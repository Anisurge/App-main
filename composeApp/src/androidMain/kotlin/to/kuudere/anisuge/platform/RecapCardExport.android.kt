package com.r3ap3redit.anisurgex.platform

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun saveRecapCardImage(bitmap: ImageBitmap, fileName: String): String? = withContext(Dispatchers.IO) {
    val bytes = ByteArrayOutputStream().use { out ->
        bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, out)
        out.toByteArray()
    }
    val resolver = androidAppContext.contentResolver
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Mizuki")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values) ?: error("Could not create the recap image")
        try {
            resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Could not write the recap image")
        } finally {
            val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
            runCatching { resolver.update(uri, done, null, null) }
        }
        "Saved to Pictures/Mizuki"
    } else {
        val dir = File(androidAppContext.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Mizuki").apply { mkdirs() }
        val out = File(dir, "$fileName.png")
        out.writeBytes(bytes)
        "Saved to ${out.absolutePath}"
    }
}
