package com.r3ap3redit.anisurgex.utils

/**
 * True for transport / DNS / connectivity failures (not HTTP 4xx/5xx business errors).
 *
 * Desktop Ktor often surfaces [java.nio.channels.UnresolvedAddressException] with
 * **only the hostname** as [Throwable.message] (e.g. `"db.anisurge.qzz.io"`), so we
 * match exception class names as well as common message fragments.
 */
fun Throwable.isNetworkError(): Boolean {
    val causeChain = generateSequence(this) { it.cause }.toList()
    return causeChain.any { err ->
        val name = err::class.simpleName.orEmpty()
        val fqcn = err::class.qualifiedName.orEmpty()
        val msg = err.message.orEmpty()

        // Class-based (Ktor / java.net / okhttp)
        name.contains("UnresolvedAddress", ignoreCase = true) ||
            name.contains("UnknownHost", ignoreCase = true) ||
            name.contains("ConnectException", ignoreCase = true) ||
            name.contains("SocketTimeout", ignoreCase = true) ||
            name.contains("SocketException", ignoreCase = true) ||
            name.contains("NoRouteToHost", ignoreCase = true) ||
            name.contains("HttpRequestTimeout", ignoreCase = true) ||
            name.contains("ConnectTimeout", ignoreCase = true) ||
            name.contains("SSLHandshake", ignoreCase = true) ||
            name.contains("SSLException", ignoreCase = true) ||
            name.contains("ClosedChannel", ignoreCase = true) ||
            fqcn.contains("UnresolvedAddress", ignoreCase = true) ||
            fqcn.contains("UnknownHost", ignoreCase = true) ||
            // Message-based (stringly-typed platforms / wrapped causes)
            msg.contains("UnknownHostException", ignoreCase = true) ||
            msg.contains("ConnectException", ignoreCase = true) ||
            msg.contains("SocketTimeoutException", ignoreCase = true) ||
            msg.contains("NoRouteToHostException", ignoreCase = true) ||
            msg.contains("UnresolvedAddress", ignoreCase = true) ||
            msg.contains("Failed to connect", ignoreCase = true) ||
            msg.contains("Unable to resolve host", ignoreCase = true) ||
            msg.contains("No route to host", ignoreCase = true) ||
            msg.contains("Connection refused", ignoreCase = true) ||
            msg.contains("Connection reset", ignoreCase = true) ||
            msg.contains("Network is unreachable", ignoreCase = true) ||
            msg.contains("timed out", ignoreCase = true) ||
            // Bare hostname-only messages from UnresolvedAddressException
            msg.matches(Regex("""(?i)^([a-z0-9-]+\.)+[a-z]{2,}$"""))
    }
}

/**
 * Client DNS, TLS, and socket failures. These are the device's network, and a
 * stream probe repeats them once per server. They stay in local logs and do not
 * become Sentry issues.
 */
fun String.looksLikeClientNetworkFailure(): Boolean {
    return contains("Unable to resolve host", ignoreCase = true) ||
        contains("No address associated with hostname", ignoreCase = true) ||
        contains("UnknownHost", ignoreCase = true) ||
        contains("UnresolvedAddress", ignoreCase = true) ||
        contains("handshake_failure", ignoreCase = true) ||
        contains("Software caused connection abort", ignoreCase = true) ||
        contains("Connection reset", ignoreCase = true) ||
        contains("Connection refused", ignoreCase = true) ||
        contains("Network is unreachable", ignoreCase = true) ||
        contains("No route to host", ignoreCase = true) ||
        contains("Failed to connect", ignoreCase = true)
}
