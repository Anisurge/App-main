package com.r3ap3redit.anisurgex.utils

/**
 * Normalizes local filesystem paths and builds `file://` URIs that work on Windows and Unix.
 */
object MediaPaths {
    fun normalizeSeparators(path: String): String = path.replace('\\', '/')

    /**
     * File name component of a local path or content URI.
     * Handles Windows backslashes — [String.substringAfterLast] on `'/'` alone keeps the full path
     * on Windows (`C:\…\file.mkv`), which then breaks publish dest paths under the download root.
     */
    fun fileName(path: String): String {
        val n = normalizeSeparators(path.trim())
        // content://…/displayName or plain path
        return n.substringAfterLast('/').ifBlank { n }
    }

    /** Safe single-segment file name for writing under the download root (Windows-illegal chars stripped). */
    fun sanitizeDownloadFileName(name: String, fallback: String = "file"): String {
        val base = fileName(name)
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .trim()
            .trimEnd('.')
        return base.ifBlank { fallback }
    }

    /** RFC 8089-style file URI (`file:///C:/…` on Windows, `file:///home/…` on Unix). */
    fun toFileUri(path: String): String {
        val n = normalizeSeparators(path.trim())
        return when {
            n.matches(Regex("^[A-Za-z]:/.*")) -> "file:///$n"
            n.startsWith("/") -> "file://$n"
            else -> "file://$n"
        }
    }

    fun isAbsoluteLocalPath(path: String): Boolean {
        val n = normalizeSeparators(path)
        return n.startsWith("/") || n.matches(Regex("^[A-Za-z]:/.*"))
    }
}
