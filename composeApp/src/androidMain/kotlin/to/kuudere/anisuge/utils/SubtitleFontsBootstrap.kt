package com.r3ap3redit.anisurgex.utils

import android.content.Context
import android.system.Os
import android.util.Log
import java.io.File

/**
 * Prepares a local directory of subtitle fonts for libass/mpv.
 *
 * Flix softsubs are styled ASS. Android mpv with `sub-font-provider=none` only sees fonts
 * we put on [sub-fonts-dir]. We **copy** (not just symlink) a real TTF whose family name is
 * [AssFontNormalize.DEFAULT_FONT_FAMILY] ("Noto Serif"), and also ship CJK coverage so
 * Japanese signs don't tofu when libass falls back to [subfont.ttf].
 */
object SubtitleFontsBootstrap {
    private const val TAG = "SubFonts"
    /** Bump to force re-bootstrap after font strategy changes. */
    private const val MARKER = ".bootstrap_v4"

    fun ensure(context: Context): String {
        val fontsDir = File(context.filesDir, "sub-fonts").apply { mkdirs() }
        val marker = File(fontsDir, MARKER)
        val configDir = context.filesDir
        val subfontFile = File(configDir, "subfont.ttf")
        val primary = File(fontsDir, "NotoSerif-Regular.ttf")

        val needsBootstrap = !marker.exists() ||
            !subfontFile.exists() ||
            subfontFile.length() == 0L ||
            !primary.exists() ||
            primary.length() < 50_000L

        if (needsBootstrap) {
            // Remove stale markers from older strategies.
            fontsDir.listFiles()?.filter { it.name.startsWith(".bootstrap") }?.forEach { it.delete() }
            placeSystemFonts(fontsDir)
            installPrimaryAndFallback(configDir, fontsDir)
            runCatching { marker.writeText(System.currentTimeMillis().toString()) }
            Log.i(
                TAG,
                "bootstrapped fontsDir=${fontsDir.absolutePath} " +
                    "files=${fontsDir.list()?.joinToString()} " +
                    "subfont=${subfontFile.length()} primary=${primary.length()}",
            )
        } else {
            // Keep CJK fallback present if user wiped files.
            if (fontsDir.list()?.none { it.contains("CJK", ignoreCase = true) } == true) {
                placeSystemFonts(fontsDir)
                installPrimaryAndFallback(configDir, fontsDir)
            }
        }
        return fontsDir.absolutePath
    }

    fun ensureWithApiDir(context: Context, apiFontsDir: String?): String {
        val base = ensure(context)
        if (apiFontsDir.isNullOrBlank()) return base
        val api = File(apiFontsDir)
        if (!api.isDirectory) return base
        if (api.absolutePath == base) return base
        api.listFiles()?.forEach { src ->
            if (!src.isFile || src.length() == 0L) return@forEach
            val dst = File(base, src.name)
            if (!dst.exists() || dst.length() != src.length()) {
                runCatching { src.copyTo(dst, overwrite = true) }
                    .onFailure { Log.w(TAG, "merge ${src.name}: ${it.message}") }
            }
        }
        return base
    }

    private fun placeSystemFonts(fontsDir: File) {
        val roots = listOf(
            File("/system/fonts"),
            File("/system/product/fonts"),
            File("/product/fonts"),
            File("/system_ext/fonts"),
        )
        // Prefer full copy for small TTFs (reliable). Symlink only huge CJK TTCs.
        val copyNames = listOf(
            "NotoSerif-Regular.ttf",
            "NotoSerif-Bold.ttf",
            "NotoSerif-Italic.ttf",
            "NotoSerif-BoldItalic.ttf",
            "Roboto-Regular.ttf",
            "Roboto-Bold.ttf",
            "DroidSans.ttf",
            "DroidSans-Bold.ttf",
            "DroidSansFallback.ttf",
            "DroidSansFallbackFull.ttf",
        )
        val linkNames = listOf(
            "NotoSansCJK-Regular.ttc",
            "NotoSerifCJK-Regular.ttc",
            "NotoSansSC-Regular.otf",
            "NotoSansJP-Regular.otf",
        )
        fun find(name: String): File? =
            roots.map { File(it, name) }.firstOrNull { it.isFile && it.length() > 0L }

        for (name in copyNames) {
            val src = find(name) ?: continue
            val dst = File(fontsDir, name)
            if (dst.exists() && dst.length() == src.length()) continue
            runCatching {
                src.copyTo(dst, overwrite = true)
                Log.i(TAG, "copied $name (${dst.length()} bytes)")
            }.onFailure { Log.w(TAG, "copy $name failed: ${it.message}") }
        }
        for (name in linkNames) {
            val src = find(name) ?: continue
            val dst = File(fontsDir, name)
            if (dst.exists() && dst.length() > 0L) continue
            if (!linkOrCopy(src, dst)) {
                Log.w(TAG, "failed to place $name")
            }
        }
    }

    private fun installPrimaryAndFallback(configDir: File, fontsDir: File) {
        // subfont.ttf = libass missing-glyph / missing-face fallback. Prefer CJK coverage.
        val subfontFile = File(configDir, "subfont.ttf")
        val cjkSources = listOf(
            File(fontsDir, "NotoSansCJK-Regular.ttc"),
            File(fontsDir, "NotoSerifCJK-Regular.ttc"),
            File("/system/fonts/NotoSansCJK-Regular.ttc"),
            File("/system/fonts/NotoSerifCJK-Regular.ttc"),
            File(fontsDir, "DroidSansFallback.ttf"),
            File("/system/fonts/DroidSansFallback.ttf"),
            File(fontsDir, "NotoSerif-Regular.ttf"),
            File("/system/fonts/NotoSerif-Regular.ttf"),
            File("/system/fonts/Roboto-Regular.ttf"),
        )
        val cjk = cjkSources.firstOrNull { it.isFile && it.length() > 0L }
        if (cjk != null) {
            val need = !subfontFile.exists() ||
                subfontFile.length() == 0L ||
                (subfontFile.length() < 4_000_000L && cjk.length() > 4_000_000L)
            if (need) {
                runCatching {
                    subfontFile.delete()
                    if (!linkOrCopy(cjk, subfontFile)) {
                        // Last resort: use serif TTF as subfont (no CJK, but better than nothing)
                        val serif = File(fontsDir, "NotoSerif-Regular.ttf")
                        if (serif.isFile) serif.copyTo(subfontFile, overwrite = true)
                    }
                    Log.i(TAG, "subfont.ttf ← ${cjk.absolutePath} (${subfontFile.length()} bytes)")
                }.onFailure { Log.w(TAG, "subfont install failed: ${it.message}") }
            }
        }

        // Ensure primary dialogue face exists as a real file (family "Noto Serif").
        val primary = File(fontsDir, "NotoSerif-Regular.ttf")
        if (!primary.isFile || primary.length() < 50_000L) {
            val src = File("/system/fonts/NotoSerif-Regular.ttf")
            if (src.isFile) {
                runCatching { src.copyTo(primary, overwrite = true) }
            }
        }
    }

    private fun linkOrCopy(src: File, dst: File): Boolean {
        dst.parentFile?.mkdirs()
        runCatching {
            if (dst.exists()) dst.delete()
            Os.symlink(src.absolutePath, dst.absolutePath)
            if (dst.exists()) return true
        }
        runCatching {
            if (dst.exists()) dst.delete()
            Os.link(src.absolutePath, dst.absolutePath)
            if (dst.exists()) return true
        }
        return runCatching {
            src.copyTo(dst, overwrite = true)
            dst.exists() && dst.length() > 0L
        }.getOrDefault(false)
    }
}
