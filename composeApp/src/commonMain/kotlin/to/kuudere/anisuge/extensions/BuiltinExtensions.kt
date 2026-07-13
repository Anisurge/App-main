package com.r3ap3redit.anisurgex.extensions

/**
 * Built-in extension sources that scrape on-device (no Aniyomi/Sora package).
 *
 * **Anokoto** — MegaPlay chain (same as scraper `anikoto-m3`):
 * AniList (or MAL) + episode → embed `data-id` → getSources → m3u8 + VTT softsubs.
 */
object BuiltinExtensions {
    const val ANOKOTO_ID = "anokoto"
    const val ANOKOTO_NAME = "Anokoto"

    val anokoto: ExtensionSource = ExtensionSource(
        id = ANOKOTO_ID,
        name = ANOKOTO_NAME,
        engine = ExtensionEngine.BUILTIN,
        language = "all",
        version = "1.0.0",
        latestVersion = "1.0.0",
        runtimeId = ANOKOTO_ID,
        pkgName = "to.kuudere.anisuge.builtin.anokoto",
        isAnime = true,
        installed = true,
        hasUpdate = false,
        isNsfw = false,
    )

    val all: List<ExtensionSource> = listOf(anokoto)

    fun isAnokoto(source: ExtensionSource): Boolean =
        source.engine == ExtensionEngine.BUILTIN &&
            (source.id.equals(ANOKOTO_ID, ignoreCase = true) ||
                source.runtimeId.equals(ANOKOTO_ID, ignoreCase = true) ||
                source.name.equals(ANOKOTO_NAME, ignoreCase = true))

    fun isAnokotoServerId(serverId: String): Boolean {
        val parsed = parseExtensionServerId(serverId) ?: return false
        return parsed.engine == ExtensionEngine.BUILTIN &&
            parsed.sourceId.equals(ANOKOTO_ID, ignoreCase = true)
    }
}
