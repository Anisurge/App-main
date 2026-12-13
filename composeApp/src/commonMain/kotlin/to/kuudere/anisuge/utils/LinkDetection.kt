package com.r3ap3redit.anisurgex.utils

/**
 * Link detection shared by every place we render user-visible text that may
 * contain URLs (chat messages, reel comments). The shapes mirror what the
 * BFFs treat as a link, so text that passes moderation renders clickable.
 */
object LinkDetection {
    private val linkRe = Regex(
        """(?i)(?:https?://\S+|www\.\S+|\b[a-z0-9][a-z0-9-]*(?:\.[a-z0-9-]+)*\.(?:com|net|org|io|to|me|gg|tv|co|xyz|link|site|online|app|dev|lol|ru|in|uk|de|fr|jp|cn|info|biz|shop|store|live|cloud|space|pro|club|fun|top|cc|pw|icu|buzz|monster|quest|rest|fit|life|world|today|website|blog|page|news|art|wiki|money|cash|kim|cyou|bar|market|ly|gd|gl|be|fm|run|zone|works|tools|team|press|host)(?![a-z0-9-])(?:/\S*)?)""",
    )

    /** Trailing sentence punctuation a pasted URL never ends with. */
    private val trailingPunct = charArrayOf('.', ',', ';', ':', '!', '?', ')', ']', '>', '"', '\'', '*', '_')

    data class LinkMatch(val shown: String, val url: String)

    /**
     * Matches a link that starts exactly at [index]; returns the display text
     * (with trailing punctuation stripped) and a browser-ready URL.
     */
    fun matchAt(text: String, index: Int): LinkMatch? {
        if (index < 0 || index >= text.length) return null
        val match = linkRe.find(text, index) ?: return null
        if (match.range.first != index) return null
        val shown = match.value.trimEnd(*trailingPunct)
        if (shown.isBlank()) return null
        val url = if (shown.startsWith("http", ignoreCase = true)) shown else "https://$shown"
        return LinkMatch(shown = shown, url = url)
    }
}
