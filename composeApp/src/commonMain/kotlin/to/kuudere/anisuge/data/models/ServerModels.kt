package com.r3ap3redit.anisurgex.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform

@Serializable
enum class PlayerType {
    @SerialName("mpv")
    MPV,

    @SerialName("webview")
    WEBVIEW
}

@Serializable
data class ServerInfo(
    val id: String,
    val label: String,
    val type: String = "sub_dub",
    val active: Boolean = true,
    val playerType: PlayerType = PlayerType.MPV,
) {
    val supportsDub: Boolean
        get() = type == "sub_dub" || type == "dub"

    val supportsSub: Boolean
        get() = type == "sub_dub" || type == "sub"

    val displayName: String
        get() = when {
            label.contains("(Sub)", ignoreCase = true) || label.contains("(Dub)", ignoreCase = true) -> label
            id.endsWith("-dub", ignoreCase = true) || type == "dub" -> "$label (Dub)"
            else -> label
        }

    val baseDisplayName: String
        get() = label
            .replace(" (Sub)", "", ignoreCase = true)
            .replace("(Sub)", "", ignoreCase = true)
            .replace(" (Dub)", "", ignoreCase = true)
            .replace("(Dub)", "", ignoreCase = true)
            .replace(" - Sub", "", ignoreCase = true)
            .replace("-Sub", "", ignoreCase = true)
            .replace(" - Dub", "", ignoreCase = true)
            .replace("-Dub", "", ignoreCase = true)
            .trim()

    val isExtensionServer: Boolean
        get() = id.startsWith("ext:")
}

fun List<ServerInfo>.extensionServers(): List<ServerInfo> = filter { it.isExtensionServer }

fun List<ServerInfo>.catalogServers(): List<ServerInfo> = filterNot { it.isExtensionServer }

fun Set<String>.hidesServer(id: String): Boolean =
    any { it.equals(id, ignoreCase = true) }

/** Collapse expanded Sub/Dub priority ids (`suzu-dub`) to base catalog ids for settings UI. */
fun String.baseServerIdForSettings(): String = when {
    endsWith("-dub", ignoreCase = true) -> dropLast(4)
    endsWith(":dub", ignoreCase = true) -> dropLast(4)
    else -> this
}

fun List<String>.collapseToBaseServerPriority(): List<String> {
    val result = mutableListOf<String>()
    val seen = mutableSetOf<String>()
    for (id in this) {
        val base = id.baseServerIdForSettings()
        if (base !in seen) {
            result.add(base)
            seen.add(base)
        }
    }
    return result
}

fun Set<String>.isServerVisibleInSettings(server: ServerInfo): Boolean {
    val id = server.id.lowercase()
    if (hidesServer(id)) return false
    if (server.type == "sub_dub" && hidesServer("$id-dub")) return false
    val base = id.baseServerIdForSettings()
    if (base != id && hidesServer(base)) return false
    return true
}

fun List<ServerInfo>.excludingHidden(hiddenIds: Set<String>): List<ServerInfo> =
    if (hiddenIds.isEmpty()) this else filterNot { hiddenIds.hidesServer(it.id) }

fun List<ServerInfo>.excludingUnsupportedPlatformServers(): List<ServerInfo> = this

/**
 * Hentai / NSFW catalog rows — site labels intentionally include "hentai"
 * (e.g. `oppai-hentai`, `hanime-hentai`, `cit-hentai`). Match id or label.
 */
fun ServerInfo.isHentaiServer(): Boolean {
    val idLower = id.lowercase()
    val labelLower = label.lowercase()
    return idLower.contains("hentai") || labelLower.contains("hentai")
}

fun String.isHentaiServerId(): Boolean {
    val lower = lowercase()
    if (lower.contains("hentai")) return true
    val base = when {
        endsWith("-dub", ignoreCase = true) -> dropLast(4)
        endsWith(":dub", ignoreCase = true) -> dropLast(4)
        else -> this
    }
    return base.contains("hentai", ignoreCase = true)
}

/**
 * Donghua-specific servers — ids carry the `-CN` suffix (e.g. `foo-CN`, `foo-CN-dub`).
 * Visible only for Chinese titles, where they also take priority over generic mirrors
 * (generic mirrors may still carry the title, so they stay in the list after CN rows).
 */
fun ServerInfo.isDonghuaServer(): Boolean =
    id.contains("-CN", ignoreCase = true) || label.contains("-CN", ignoreCase = true)

fun String.isDonghuaServerId(): Boolean {
    // Strip a trailing `-dub`/`:dub` language suffix so `foo-CN-dub` still counts.
    val base = when {
        endsWith("-dub", ignoreCase = true) -> dropLast(4)
        endsWith(":dub", ignoreCase = true) -> dropLast(4)
        else -> this
    }
    return base.contains("-CN", ignoreCase = true)
}

/**
 * Server list visibility for donghua sources:
 * - Chinese title → CN servers first, then the regular catalog
 * - Non-Chinese title → CN servers hidden entirely
 */
fun List<ServerInfo>.filterForDonghua(isDonghuaContent: Boolean): List<ServerInfo> = when {
    isDonghuaContent -> sortedByDescending { it.isDonghuaServer() }
    else -> filterNot { it.isDonghuaServer() }
}

fun List<String>.filterIdsForDonghua(
    isDonghuaContent: Boolean,
    isDonghuaId: (String) -> Boolean = { it.isDonghuaServerId() },
): List<String> = when {
    isDonghuaContent -> sortedByDescending { isDonghuaId(it) }
    else -> filterNot { isDonghuaId(it) }
}

/**
 * Server picker rules for the Include Hentai preference:
 * - Adult title + preference on → only hentai-named servers
 * - Otherwise → hide all hentai-named servers (safe for the general catalog)
 */
fun List<ServerInfo>.filterForHentaiPreference(
    includeHentai: Boolean,
    isAdultContent: Boolean,
): List<ServerInfo> = when {
    includeHentai && isAdultContent -> filter { it.isHentaiServer() }
    else -> filterNot { it.isHentaiServer() }
}

fun List<String>.filterIdsForHentaiPreference(
    includeHentai: Boolean,
    isAdultContent: Boolean,
    isHentaiId: (String) -> Boolean = { it.isHentaiServerId() },
): List<String> = when {
    includeHentai && isAdultContent -> filter { isHentaiId(it) }
    else -> filterNot { isHentaiId(it) }
}

/**
 * Virtual stream source that auto-picks / auto-failovers across real servers.
 * Not a batch_scrape `source` id — never sent to the scraper as-is.
 */
const val AUTO_SERVER_ID = "auto"

fun ServerInfo.isAutoServer(): Boolean = id.equals(AUTO_SERVER_ID, ignoreCase = true)

fun String.isAutoServer(): Boolean = equals(AUTO_SERVER_ID, ignoreCase = true)

/** Built-in Auto row for the watch server picker (always first). */
val AUTO_SERVER_INFO = ServerInfo(
    id = AUTO_SERVER_ID,
    label = "Auto",
    type = "sub_dub",
    active = true,
    playerType = PlayerType.MPV,
)

/**
 * Split catalog `sub_dub` rows into separate Sub vs Dub stream source ids (`base` and `base-dub`)
 * for UI and priority. Labels stay clean (no "(Sub)"/"(Dub)" suffix — language is shown separately).
 */
fun ServerInfo.expandToSelectable(): List<ServerInfo> = when (type) {
    "sub_dub" -> listOf(
        copy(type = "sub"),
        copy(id = "${id}-dub", type = "dub"),
    )

    else -> listOf(this)
}

fun List<ServerInfo>.expandForSelection(): List<ServerInfo> = flatMap { it.expandToSelectable() }

/**
 * Stable ordering of selectable server ids for settings + playback fallback.
 * [savedPriority] may contain legacy base ids only; dub variants are inserted after sub when missing.
 */
fun orderSelectableServerIds(
    catalog: List<ServerInfo>,
    savedPriority: List<String>,
    defaultBaseOrder: List<String>,
): List<String> {
    val expanded = catalog.expandForSelection()
    val expandedIdsList = expanded.map { it.id }
    if (expandedIdsList.isEmpty()) return emptyList()
    val expandedSet = expandedIdsList.toSet()
    if (savedPriority.isEmpty()) {
        val priority = mutableListOf<String>()
        for (s in catalog) {
            when (s.type) {
                "sub_dub" -> {
                    priority.add(s.id)
                    priority.add("${s.id}-dub")
                }

                else -> priority.add(s.id)
            }
        }
        for (id in expandedIdsList) {
            if (id !in priority) priority.add(id)
        }
        return priority
    }
    val result = mutableListOf<String>()
    val seen = mutableSetOf<String>()
    for (pid in savedPriority) {
        if (pid !in expandedSet || pid in seen) continue
        result.add(pid)
        seen.add(pid)
        if (!pid.endsWith("-dub", ignoreCase = true)) {
            val s = catalog.find { it.id == pid }
            if (s?.type == "sub_dub") {
                val dubId = "${pid}-dub"
                if (dubId in expandedSet && dubId !in seen && savedPriority.none {
                        it.equals(
                            dubId,
                            ignoreCase = true
                        )
                    }) {
                    result.add(dubId)
                    seen.add(dubId)
                }
            }
        }
    }
    for (id in expandedIdsList) {
        if (id !in seen) {
            result.add(id)
            seen.add(id)
        }
    }
    return result
}

/** Offline fallback catalog — mirrors live GET /api/v1/streaming/servers only.
 *  Do not list dead alias/local-only sources (bonk, anibd, senshi, kaa, …); they
 *  were never on the site catalog and only cluttered the picker when merge kept local-only rows.
 *  one `source` id per provider; batch_scrape returns both `sub` and `dub`. */
/**
 * Built-in default **native** stream source.
 * - `flix` → batch_scrape m3u8 → MPV/Exo (never iframe)
 * - `flix-if` → separate WebView server that returns an embed URL
 */
val BUILTIN_DEFAULT_STREAM_SOURCE_ID = "flix"

val FALLBACK_SERVERS = listOf(
    ServerInfo(id = "animekai", label = "animekai", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "anikoto-m3", label = "anikoto-m3", type = "sub_dub", active = true),
    ServerInfo(id = "aniko-sc", label = "Aniko-stream", type = "sub_dub", active = true),
    ServerInfo(id = "miruro", label = "miruro", type = "sub_dub", active = true),
    ServerInfo(id = "anikage", label = "Anikage", type = "sub_dub", active = true),
    ServerInfo(id = "anitaku", label = "Anitaku", type = "sub", active = true),
    ServerInfo(id = "anitaku-1", label = "Anitaku 1", type = "sub", active = true),
    ServerInfo(id = "anitaku-2", label = "anitaku-2 HD", type = "sub_dub", active = true),
    ServerInfo(id = "anidb", label = "AniDB", type = "sub_dub", active = true),
    ServerInfo(id = "allmanga", label = "All anime", type = "sub_dub", active = true),
    ServerInfo(id = "suzu", label = "Suzu", type = "sub_dub", active = true),
    // Iframe-only Flix player (embed URL) — not the same as native `flix`.
    ServerInfo(id = "flix-if", label = "Flix-IF", type = "sub_dub", active = true, playerType = PlayerType.WEBVIEW),
    ServerInfo(id = "megaplay", label = "Megaplay", type = "sub_dub", active = true, playerType = PlayerType.WEBVIEW),
    ServerInfo(id = "anikoto", label = "Aniko", type = "sub_dub", active = true, playerType = PlayerType.WEBVIEW),
    ServerInfo(id = "2dhive", label = "2d dive", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "animeya", label = "animeya", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "anineko", label = "anineko", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "twodhive", label = "2dive", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "animeheaven", label = "animeheaven", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "mkissa", label = "mkissa", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "flix", label = "flix", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    // NSFW — only shown when Preferences → Include Hentai is on and the title is adult.
    ServerInfo(id = "oppai", label = "oppai-hentai", type = "sub_dub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "hanime", label = "hanime-hentai", type = "sub", active = true, playerType = PlayerType.MPV),
    ServerInfo(id = "hentaicity", label = "cit-hentai", type = "sub_dub", active = true, playerType = PlayerType.MPV),
)
