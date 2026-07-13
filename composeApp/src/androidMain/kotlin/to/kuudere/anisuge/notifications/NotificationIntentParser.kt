package com.r3ap3redit.anisurgex.notifications

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import com.r3ap3redit.anisurgex.navigation.NotificationLaunch

object NotificationIntentParser {
    private const val TAG = "NotifIntentParser"
    private val APP_SCHEMES = setOf("anisurgex", "anisurge")
    private val OAUTH_HOSTS = setOf("mal", "anilist", "lunar", "tv-login")
    private val WEB_HOSTS = setOf("www.anisurge.lol", "anisurge.lol")
    private val CHAT_TYPES = setOf("CHAT", "CHAT_REPLY", "CHAT_MENTION")

    /**
     * Skip splash when the task is already alive (rotation) or any app / web deep link
     * opened the activity — avoids replaying the splash video on warm resume.
     */
    fun shouldSkipSplash(intent: Intent?, savedInstanceState: Bundle?): Boolean {
        if (savedInstanceState != null) return true
        if (parse(intent) != null) return true
        val data = intent?.data ?: return false
        val scheme = data.scheme?.lowercase() ?: return false
        if (scheme in APP_SCHEMES) return true
        if (scheme == "https" && parseWebAnimeId(data) != null) return true
        return false
    }

    fun parse(intent: Intent?): NotificationLaunch? {
        intent ?: return null
        logExtras(intent)
        val data = intent.data
        if (data != null) {
            parseUri(data, intent)?.let { return it }
        }
        return parseExtras(intent)
    }

    private fun parseUri(data: Uri, intent: Intent): NotificationLaunch? {
        val scheme = data.scheme?.lowercase() ?: return null

        // Public share links: https://www.anisurge.lol/anime/{id}
        if (scheme == "https" || scheme == "http") {
            val webAnimeId = parseWebAnimeId(data) ?: return null
            val webEpisode = parseWebEpisode(data)
            return NotificationLaunch(
                id = System.nanoTime(),
                type = if (webEpisode != null) "NEW_EPISODE" else "ANIME_INFO",
                title = extraString(intent, "title") ?: "Anisurge",
                body = extraString(intent, "body") ?: "",
                animeId = webAnimeId,
                episodeNumber = webEpisode,
                server = data.getQueryParameter("server") ?: extraString(intent, "server"),
                lang = data.getQueryParameter("lang") ?: extraString(intent, "lang"),
                actionUrl = extraString(intent, "actionUrl") ?: data.toString(),
                actionLabel = extraString(intent, "actionLabel"),
                mediaType = extraString(intent, "mediaType"),
                mediaUrl = extraString(intent, "mediaUrl"),
                imageUrl = extraString(intent, "imageUrl"),
                referenceId = extraString(intent, "referenceId"),
                campaign = extraString(intent, "campaign"),
            )
        }

        // In-app schemes after rebrand: anisurgex://… (legacy anisurge:// still accepted)
        if (scheme !in APP_SCHEMES) return null
        if (data.host in OAUTH_HOSTS) return null

        val segments = data.pathSegments.orEmpty().filter { it.isNotBlank() }
        val host = data.host?.lowercase()

        val animeId = when {
            host == "anime" && segments.isNotEmpty() -> segments[0]
            // anisurgex:///anime/21  (some clients put path only)
            segments.size >= 2 && segments[0] == "anime" -> segments[1]
            else -> extraString(intent, "animeId")
        }

        val episodeNumber = when {
            host == "anime" && segments.size >= 3 && segments[1].equals("episode", ignoreCase = true) ->
                parseEpisodeNumber(segments[2])
            segments.size >= 4 && segments[0] == "anime" && segments[2].equals("episode", ignoreCase = true) ->
                parseEpisodeNumber(segments[3])
            else -> parseEpisodeNumber(
                data.getQueryParameter("episode")
                    ?: data.getQueryParameter("ep")
                    ?: extraString(intent, "episodeNumber"),
            )
        }

        val actionUrl = extraString(intent, "actionUrl") ?: data.toString()
        val messageId = data.getQueryParameter("messageId")
            ?: data.getQueryParameter("message_id")
            ?: extraString(intent, "messageId")
            ?: extraString(intent, "referenceId")
            ?: messageIdFromActionUrl(actionUrl)

        val rawType = extraString(intent, "type")
        val type = normalizeType(
            rawType ?: when {
                animeId != null && episodeNumber != null -> "NEW_EPISODE"
                animeId != null -> "ANIME_INFO"
                host == "donate" -> "DONATION"
                host == "maintenance" -> "MAINTENANCE"
                host == "announcement" || host == "announcements" -> "ANNOUNCEMENT"
                host == "chat" || host == "live-chat" ->
                    if (!messageId.isNullOrBlank()) "CHAT_MENTION" else "CHAT"
                host == "home" -> "HOME"
                host == "search" -> "SEARCH"
                host == "watchlist" || host == "bookmarks" -> "WATCHLIST"
                host == "downloads" -> "DOWNLOADS"
                host == "settings" -> "SETTINGS"
                else -> "ANNOUNCEMENT"
            },
        )

        // Pure navigation hosts without anime still count as a launch so we can route them.
        if (animeId == null && host !in setOf(
                "donate", "maintenance", "announcement", "announcements",
                "chat", "live-chat", "home", "search", "watchlist", "bookmarks",
                "downloads", "settings", "extensions",
            ) && rawType == null
        ) {
            // Unknown host with no extras — still return a generic launch so splash is skipped
            // only when we have something useful via extras already handled above.
            return null
        }

        val server = data.getQueryParameter("server") ?: extraString(intent, "server")
        val lang = data.getQueryParameter("lang") ?: extraString(intent, "lang")

        return NotificationLaunch(
            id = System.nanoTime(),
            type = type,
            title = extraString(intent, "title") ?: defaultTitle(type),
            body = extraString(intent, "body") ?: "",
            animeId = animeId,
            episodeNumber = episodeNumber,
            server = server,
            lang = lang,
            actionUrl = actionUrl,
            actionLabel = extraString(intent, "actionLabel"),
            mediaType = extraString(intent, "mediaType"),
            mediaUrl = extraString(intent, "mediaUrl"),
            imageUrl = extraString(intent, "imageUrl"),
            referenceId = extraString(intent, "referenceId") ?: messageId,
            campaign = extraString(intent, "campaign"),
            messageId = messageId,
        )
    }

    /**
     * Cold-start FCM taps (notification + data payload) land here: no data URI, only extras
     * from the FCM data map. Also used when our own PendingIntent only put extras.
     */
    private fun parseExtras(intent: Intent): NotificationLaunch? {
        val actionUrl = extraString(intent, "actionUrl")
        val messageId = extraString(intent, "messageId")
            ?: extraString(intent, "referenceId")
            ?: messageIdFromActionUrl(actionUrl)

        val rawType = extraString(intent, "type")
        val inferredFromAction = typeFromActionUrl(actionUrl)
        val type = normalizeType(
            when {
                !rawType.isNullOrBlank() -> rawType
                inferredFromAction != null -> inferredFromAction
                // Chat mention/reply pushes always carry messageId + actionUrl
                !messageId.isNullOrBlank() && !actionUrl.isNullOrBlank() &&
                    actionUrl.contains("chat", ignoreCase = true) -> "CHAT_MENTION"
                else -> return null
            },
        )

        return NotificationLaunch(
            id = System.nanoTime(),
            type = type,
            title = extraString(intent, "title") ?: defaultTitle(type),
            body = extraString(intent, "body") ?: "",
            animeId = extraString(intent, "animeId"),
            episodeNumber = parseEpisodeNumber(extraString(intent, "episodeNumber")),
            server = extraString(intent, "server"),
            lang = extraString(intent, "lang"),
            actionUrl = actionUrl,
            actionLabel = extraString(intent, "actionLabel"),
            mediaType = extraString(intent, "mediaType"),
            mediaUrl = extraString(intent, "mediaUrl"),
            imageUrl = extraString(intent, "imageUrl"),
            referenceId = extraString(intent, "referenceId") ?: messageId,
            campaign = extraString(intent, "campaign"),
            messageId = messageId,
        )
    }

    /** FCM and some OEMs store extras as non-String CharSequence; coerce safely. */
    private fun extraString(intent: Intent, key: String): String? {
        val extras = intent.extras ?: return null
        if (!extras.containsKey(key)) {
            // Case-insensitive fallback (rare OEM remaps)
            val match = extras.keySet().firstOrNull { it.equals(key, ignoreCase = true) } ?: return null
            return coerceExtraString(extras, match)
        }
        return coerceExtraString(extras, key)
    }

    private fun coerceExtraString(extras: Bundle, key: String): String? {
        return when (val value = extras.get(key)) {
            null -> null
            is String -> value.takeIf { it.isNotBlank() }
            is CharSequence -> value.toString().takeIf { it.isNotBlank() }
            is Number -> value.toString()
            else -> value.toString().takeIf { it.isNotBlank() && it != "null" }
        }
    }

    private fun normalizeType(type: String): String {
        val t = type.trim().uppercase().replace('-', '_')
        return when (t) {
            "LIVE_CHAT", "LIVECHAT", "COMMUNITY_CHAT" -> "CHAT"
            "MENTION", "CHATMENTION" -> "CHAT_MENTION"
            "REPLY", "CHATREPLY" -> "CHAT_REPLY"
            else -> t
        }
    }

    private fun messageIdFromActionUrl(actionUrl: String?): String? {
        if (actionUrl.isNullOrBlank()) return null
        return runCatching {
            val uri = Uri.parse(actionUrl)
            uri.getQueryParameter("messageId")
                ?: uri.getQueryParameter("message_id")
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun typeFromActionUrl(actionUrl: String?): String? {
        if (actionUrl.isNullOrBlank()) return null
        val uri = runCatching { Uri.parse(actionUrl) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme !in APP_SCHEMES) return null
        return when (uri.host?.lowercase()) {
            "chat", "live-chat" ->
                if (!messageIdFromActionUrl(actionUrl).isNullOrBlank()) "CHAT_MENTION" else "CHAT"
            "anime" -> "ANIME_INFO"
            "donate" -> "DONATION"
            "maintenance" -> "MAINTENANCE"
            "announcement", "announcements" -> "ANNOUNCEMENT"
            "home" -> "HOME"
            "search" -> "SEARCH"
            "watchlist", "bookmarks" -> "WATCHLIST"
            "downloads" -> "DOWNLOADS"
            "settings" -> "SETTINGS"
            else -> null
        }
    }

    private fun logExtras(intent: Intent) {
        val extras = intent.extras
        if (extras == null || extras.isEmpty) {
            Log.d(TAG, "parse intent data=${intent.data} extras=<none>")
            return
        }
        val keys = extras.keySet().joinToString(",")
        Log.d(
            TAG,
            "parse intent data=${intent.data} type=${extraString(intent, "type")} " +
                "messageId=${extraString(intent, "messageId")} actionUrl=${extraString(intent, "actionUrl")} keys=$keys",
        )
    }

    /** https://www.anisurge.lol/anime/{id}[/episode/{n}] */
    private fun parseWebAnimeId(data: Uri): String? {
        val host = data.host?.lowercase() ?: return null
        if (host !in WEB_HOSTS) return null
        val segments = data.pathSegments.orEmpty().filter { it.isNotBlank() }
        if (segments.size < 2 || !segments[0].equals("anime", ignoreCase = true)) return null
        return segments[1].takeIf { it.isNotBlank() }
    }

    private fun parseWebEpisode(data: Uri): Int? {
        val segments = data.pathSegments.orEmpty().filter { it.isNotBlank() }
        if (segments.size >= 4 &&
            segments[0].equals("anime", ignoreCase = true) &&
            segments[2].equals("episode", ignoreCase = true)
        ) {
            return parseEpisodeNumber(segments[3])
        }
        return parseEpisodeNumber(
            data.getQueryParameter("episode") ?: data.getQueryParameter("ep"),
        )
    }

    /** Accepts `12`, `ep-4`, etc. from FCM / notification extras. */
    private fun parseEpisodeNumber(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        raw.trim().toIntOrNull()?.let { return it }
        val s = raw.trim()
        if (s.startsWith("ep-", ignoreCase = true)) {
            return s.substring(3).trim().toIntOrNull()
        }
        return null
    }

    private fun defaultTitle(type: String): String = when (normalizeType(type)) {
        "DONATION" -> "Support Anisurge"
        "MAINTENANCE" -> "Maintenance"
        "NEW_EPISODE" -> "New Episode"
        in CHAT_TYPES -> "Community Chat"
        else -> "Anisurge"
    }
}
