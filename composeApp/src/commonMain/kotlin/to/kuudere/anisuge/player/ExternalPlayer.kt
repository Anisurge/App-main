package com.r3ap3redit.anisurgex.player

data class ExternalPlayRequest(
    val url: String,
    val title: String,
    val isLocalFile: Boolean,
    val mimeType: String,
    val headers: Map<String, String>?,
    val subtitlePaths: List<Pair<String, String>>,
    val startPositionMs: Long,
    /** Package name (Android) or command id (desktop) to open directly. Null = system picker. */
    val preferredAppId: String? = null,
)

data class ExternalPlayerApp(
    val name: String,
    val id: String,
    val installed: Boolean,
)

expect object ExternalPlayer {
    fun open(request: ExternalPlayRequest): Boolean
    fun supportedApps(): List<ExternalPlayerApp>
}
