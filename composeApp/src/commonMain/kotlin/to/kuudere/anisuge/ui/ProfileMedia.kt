package com.r3ap3redit.anisurgex.ui

import com.r3ap3redit.anisurgex.AppComponent

/** Hosts that used to serve sticker and profile files before the API moved. */
private val retiredMediaHosts = listOf(
    "db.anisurge.qzz.io",
    "go-mi.n92dev.us.kg",
)

/** Resolve profile / custom pfp URLs from the Anisurge BFF or absolute CDN links. */
fun resolveProfileMediaUrl(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val trimmed = raw.trim()
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return rewriteRetiredMediaHost(trimmed)
    }
    if (trimmed.startsWith("//")) {
        return "https:$trimmed"
    }
    val base = AppComponent.ANISURGE_API_URL.trimEnd('/')
        .removeSuffix("/v1")
        .ifBlank { "https://go-mi.n92dev.us.kg" }
    return "$base${if (trimmed.startsWith("/")) trimmed else "/$trimmed"}"
}

/** Stickers, frames, and pfps stored the old origin in the database. That host is down. */
private fun rewriteRetiredMediaHost(url: String): String {
    val scheme = url.indexOf("://")
    if (scheme < 0) return url
    val hostStart = scheme + 3
    val pathStart = url.indexOf('/', hostStart).let { if (it < 0) url.length else it }
    val host = url.substring(hostStart, pathStart).substringBefore(':').lowercase()
    if (host !in retiredMediaHosts) return url
    val base = AppComponent.ANISURGE_API_URL.trimEnd('/').removeSuffix("/v1")
    return base + url.substring(pathStart)
}

fun isProfileVideoUrl(url: String): Boolean {
    val path = url.substringBefore('?').substringBefore('#').lowercase()
    return path.endsWith(".mp4") ||
        path.endsWith(".webm") ||
        path.endsWith(".m4v") ||
        ".mp4/" in path ||
        "/video/" in path
}

fun isProfileGifUrl(url: String): Boolean {
    val path = url.substringBefore('?').lowercase()
    return path.endsWith(".gif")
}

fun isProfileApngUrl(url: String): Boolean {
    val path = url.substringBefore('?').lowercase()
    return path.endsWith(".apng")
}

/** Shop / equipped frames are APNG bytes served as `.png` under `/pfp-animated/`. */
fun isAnimatedFrameAssetUrl(url: String): Boolean {
    val path = url.substringBefore('?').lowercase()
    if (path.endsWith(".gif") || path.endsWith(".apng")) return true
    return path.endsWith(".png") &&
        ("/pfp-animated/" in path || path.contains("pfp-animated") || "/stickers/" in path)
}

fun isAnimatedProfileOverlayUrl(url: String): Boolean =
    isProfileGifUrl(url) || isProfileApngUrl(url) || isAnimatedFrameAssetUrl(url)
