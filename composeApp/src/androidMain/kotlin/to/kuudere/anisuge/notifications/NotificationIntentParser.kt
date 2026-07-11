package com.r3ap3redit.anisurgex.notifications

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.r3ap3redit.anisurgex.navigation.NotificationLaunch

object NotificationIntentParser {
    private val APP_SCHEMES = setOf("anisurgex", "anisurge")
    private val OAUTH_HOSTS = setOf("mal", "anilist", "lunar", "tv-login")
    private val WEB_HOSTS = setOf("www.anisurge.lol", "anisurge.lol")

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
                title = intent.getStringExtra("title") ?: "Anisurge",
                body = intent.getStringExtra("body") ?: "",
                animeId = webAnimeId,
                episodeNumber = webEpisode,
                server = data.getQueryParameter("server") ?: intent.getStringExtra("server"),
                lang = data.getQueryParameter("lang") ?: intent.getStringExtra("lang"),
                actionUrl = intent.getStringExtra("actionUrl") ?: data.toString(),
                actionLabel = intent.getStringExtra("actionLabel"),
                mediaType = intent.getStringExtra("mediaType"),
                mediaUrl = intent.getStringExtra("mediaUrl"),
                imageUrl = intent.getStringExtra("imageUrl"),
                referenceId = intent.getStringExtra("referenceId"),
                campaign = intent.getStringExtra("campaign"),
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
            else -> intent.getStringExtra("animeId")
        }

        val episodeNumber = when {
            host == "anime" && segments.size >= 3 && segments[1].equals("episode", ignoreCase = true) ->
                parseEpisodeNumber(segments[2])
            segments.size >= 4 && segments[0] == "anime" && segments[2].equals("episode", ignoreCase = true) ->
                parseEpisodeNumber(segments[3])
            else -> parseEpisodeNumber(
                data.getQueryParameter("episode")
                    ?: data.getQueryParameter("ep")
                    ?: intent.getStringExtra("episodeNumber"),
            )
        }

        val messageId = data.getQueryParameter("messageId")
            ?: data.getQueryParameter("message_id")
            ?: intent.getStringExtra("messageId")
            ?: intent.getStringExtra("referenceId")

        val type = intent.getStringExtra("type") ?: when {
            animeId != null && episodeNumber != null -> "NEW_EPISODE"
            animeId != null -> "ANIME_INFO"
            host == "donate" -> "DONATION"
            host == "maintenance" -> "MAINTENANCE"
            host == "announcement" || host == "announcements" -> "ANNOUNCEMENT"
            host == "chat" || host == "live-chat" -> "CHAT"
            host == "home" -> "HOME"
            host == "search" -> "SEARCH"
            host == "watchlist" || host == "bookmarks" -> "WATCHLIST"
            host == "downloads" -> "DOWNLOADS"
            host == "settings" -> "SETTINGS"
            else -> "ANNOUNCEMENT"
        }

        // Pure navigation hosts without anime still count as a launch so we can route them.
        if (animeId == null && host !in setOf(
                "donate", "maintenance", "announcement", "announcements",
                "chat", "live-chat", "home", "search", "watchlist", "bookmarks",
                "downloads", "settings", "extensions",
            ) && intent.getStringExtra("type") == null
        ) {
            // Unknown host with no extras — still return a generic launch so splash is skipped
            // only when we have something useful via extras already handled above.
            return null
        }

        val server = data.getQueryParameter("server") ?: intent.getStringExtra("server")
        val lang = data.getQueryParameter("lang") ?: intent.getStringExtra("lang")

        return NotificationLaunch(
            id = System.nanoTime(),
            type = type,
            title = intent.getStringExtra("title") ?: defaultTitle(type),
            body = intent.getStringExtra("body") ?: "",
            animeId = animeId,
            episodeNumber = episodeNumber,
            server = server,
            lang = lang,
            actionUrl = intent.getStringExtra("actionUrl") ?: data.toString(),
            actionLabel = intent.getStringExtra("actionLabel"),
            mediaType = intent.getStringExtra("mediaType"),
            mediaUrl = intent.getStringExtra("mediaUrl"),
            imageUrl = intent.getStringExtra("imageUrl"),
            referenceId = intent.getStringExtra("referenceId") ?: messageId,
            campaign = intent.getStringExtra("campaign"),
            messageId = messageId,
        )
    }

    private fun parseExtras(intent: Intent): NotificationLaunch? {
        val type = intent.getStringExtra("type") ?: return null
        val messageId = intent.getStringExtra("messageId")
            ?: intent.getStringExtra("referenceId")
        return NotificationLaunch(
            id = System.nanoTime(),
            type = type,
            title = intent.getStringExtra("title") ?: defaultTitle(type),
            body = intent.getStringExtra("body") ?: "",
            animeId = intent.getStringExtra("animeId"),
            episodeNumber = parseEpisodeNumber(intent.getStringExtra("episodeNumber")),
            server = intent.getStringExtra("server"),
            lang = intent.getStringExtra("lang"),
            actionUrl = intent.getStringExtra("actionUrl"),
            actionLabel = intent.getStringExtra("actionLabel"),
            mediaType = intent.getStringExtra("mediaType"),
            mediaUrl = intent.getStringExtra("mediaUrl"),
            imageUrl = intent.getStringExtra("imageUrl"),
            referenceId = intent.getStringExtra("referenceId") ?: messageId,
            campaign = intent.getStringExtra("campaign"),
            messageId = messageId,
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

    private fun defaultTitle(type: String): String = when (type.uppercase()) {
        "DONATION" -> "Support Anisurge"
        "MAINTENANCE" -> "Maintenance"
        "NEW_EPISODE" -> "New Episode"
        "CHAT", "CHAT_REPLY", "CHAT_MENTION" -> "Community Chat"
        else -> "Anisurge"
    }
}
