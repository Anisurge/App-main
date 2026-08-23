package com.r3ap3redit.anisurgex.player

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.r3ap3redit.anisurgex.platform.androidAppContext
import java.io.File

actual object ExternalPlayer {
    private val knownApps = listOf(
        "VLC" to "org.videolan.vlc",
        "MX Player" to "com.mxtech.videoplayer.ad",
        "MX Player Pro" to "com.mxtech.videoplayer.pro",
        "mpv" to "is.xyz.mpv",
        "mpvKt" to "live.mehiz.mpvkt",
        "Just Player" to "com.brouken.player",
        "Next Player" to "dev.anilbeesetti.nextplayer",
    )

    actual fun supportedApps(): List<ExternalPlayerApp> {
        val pm = androidAppContext.packageManager
        return knownApps.map { (name, pkg) ->
            val installed = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            }.getOrDefault(false)
            ExternalPlayerApp(name = name, id = pkg, installed = installed)
        }
    }

    actual fun open(request: ExternalPlayRequest): Boolean {
        val context = androidAppContext
        val uri = uriFor(request) ?: return false
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, request.mimeType.ifBlank { "video/*" })
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra("title", request.title)
            putExtra("position", request.startPositionMs.toInt())
            putExtra("return_result", true)
            putExtra("secure_uri", true)
            val subUris = request.subtitlePaths.mapNotNull { (path, _) -> uriFromPath(path) }.toTypedArray()
            val subNames = request.subtitlePaths.map { it.second }.toTypedArray()
            if (subUris.isNotEmpty()) {
                putExtra("subs", subUris)
                putExtra("subs.name", subNames)
                putExtra("subs.enable", arrayOf(subUris.first()))
                putExtra("subtitles_location", subUris.first().toString())
            }
            request.headers?.takeIf { it.isNotEmpty() }?.let { headers ->
                val flat = headers.flatMap { listOf(it.key, it.value) }.toTypedArray()
                putExtra("headers", flat)
                putExtra("http-header-fields", headers.entries.joinToString("\r\n") { "${it.key}: ${it.value}" })
            }
        }
        val preferred = request.preferredAppId?.trim().orEmpty()
        return try {
            if (preferred.isNotBlank()) {
                applyPreferredPackage(intent, preferred)
                runCatching {
                    context.grantUriPermission(preferred, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(intent)
            } else {
                context.startActivity(Intent.createChooser(intent, "Play with"))
            }
            true
        } catch (e: Exception) {
            println("[ExternalPlayer] start failed pkg=${preferred.ifBlank { "chooser" }}: ${e.message}")
            if (preferred.isNotBlank()) {
                return try {
                    intent.component = null
                    intent.setPackage(null)
                    context.startActivity(Intent.createChooser(intent, "Play with"))
                    true
                } catch (e2: Exception) {
                    println("[ExternalPlayer] chooser fallback failed: ${e2.message}")
                    false
                }
            }
            false
        }
    }

    private fun applyPreferredPackage(intent: Intent, pkg: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && pkg.contains("vlc")) {
            intent.setPackage(pkg)
            return
        }
        val component = when (pkg) {
            "is.xyz.mpv" -> ComponentName(pkg, "$pkg.MPVActivity")
            "com.mxtech.videoplayer.ad", "com.mxtech.videoplayer.pro", "com.mxtech.videoplayer" ->
                ComponentName(pkg, "$pkg.ActivityScreen")
            "org.videolan.vlc" -> ComponentName(pkg, "$pkg.gui.video.VideoPlayerActivity")
            "live.mehiz.mpvkt", "live.mehiz.mpvkt.preview" ->
                ComponentName(pkg, "live.mehiz.mpvkt.ui.player.PlayerActivity")
            "com.brouken.player" -> ComponentName(pkg, "$pkg.PlayerActivity")
            "dev.anilbeesetti.nextplayer" -> ComponentName(pkg, "$pkg.feature.player.PlayerActivity")
            else -> null
        }
        if (component != null) intent.component = component else intent.setPackage(pkg)
    }

    private fun uriFor(request: ExternalPlayRequest): Uri? {
        if (!request.isLocalFile) return Uri.parse(request.url)
        return uriFromPath(request.url)
    }

    private fun uriFromPath(path: String): Uri? {
        return try {
            when {
                path.startsWith("content://") || path.startsWith("http://") || path.startsWith("https://") ->
                    Uri.parse(path)
                path.startsWith("file://") -> {
                    val file = File(Uri.parse(path).path ?: return null)
                    FileProvider.getUriForFile(
                        androidAppContext,
                        androidAppContext.packageName + ".fileprovider",
                        file,
                    )
                }
                else -> {
                    val file = File(path)
                    if (!file.exists()) return Uri.parse(path)
                    FileProvider.getUriForFile(
                        androidAppContext,
                        androidAppContext.packageName + ".fileprovider",
                        file,
                    )
                }
            }
        } catch (e: Exception) {
            println("[ExternalPlayer] uri failed for $path: ${e.message}")
            null
        }
    }
}
