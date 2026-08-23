package com.r3ap3redit.anisurgex.player

import java.io.File

actual object ExternalPlayer {
    actual fun supportedApps(): List<ExternalPlayerApp> {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val apps = buildList {
            add("VLC" to "vlc")
            add("mpv" to "mpv")
            if ("mac" in os) add("IINA" to "IINA")
        }
        return apps.map { (name, id) ->
            ExternalPlayerApp(name = name, id = id, installed = desktopAppInstalled(id))
        }
    }

    actual fun open(request: ExternalPlayRequest): Boolean {
        val target = request.url.removePrefix("file://")
        val sub = request.subtitlePaths.firstOrNull()?.first
        val preferred = request.preferredAppId?.trim().orEmpty()
        val candidates = buildList {
            fun addMpv() = add(listOfNotNull("mpv", target, sub?.let { "--sub-file=$it" }, "--force-window=yes"))
            fun addVlc() = add(listOfNotNull("vlc", target, sub?.let { "--sub-file=$it" }))
            fun addIina() = add(listOf("open", "-a", "IINA", target))
            when {
                preferred.equals("vlc", true) -> { addVlc(); addMpv() }
                preferred.equals("IINA", true) -> { addIina(); addMpv(); addVlc() }
                preferred.equals("mpv", true) || preferred.isBlank() -> { addMpv(); addVlc() }
                else -> { addMpv(); addVlc() }
            }
        }
        for (cmd in candidates) {
            if (tryStart(cmd)) return true
        }
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val fallback = when {
            "win" in os -> listOf("cmd", "/c", "start", "", target)
            "mac" in os -> listOf("open", target)
            else -> listOf("xdg-open", target)
        }
        return tryStart(fallback)
    }

    private fun desktopAppInstalled(id: String): Boolean {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val home = System.getProperty("user.home").orEmpty()
        val extraPaths = when {
            id.equals("vlc", true) && "win" in os -> listOf(
                "C:\\Program Files\\VideoLAN\\VLC\\vlc.exe",
                "C:\\Program Files (x86)\\VideoLAN\\VLC\\vlc.exe",
            )
            id.equals("mpv", true) && "win" in os -> listOf(
                "C:\\Program Files\\mpv\\mpv.exe",
                "$home\\AppData\\Local\\Programs\\mpv\\mpv.exe",
            )
            id.equals("vlc", true) && "mac" in os -> listOf("/Applications/VLC.app")
            id.equals("IINA", true) -> listOf("/Applications/IINA.app")
            id.equals("mpv", true) && "mac" in os -> listOf(
                "/opt/homebrew/bin/mpv",
                "/usr/local/bin/mpv",
            )
            else -> emptyList()
        }
        if (extraPaths.any { File(it).exists() }) return true
        val probe = if ("win" in os) listOf("where", id) else listOf("which", id)
        return try {
            ProcessBuilder(probe).redirectErrorStream(true).start().waitFor() == 0
        } catch (_: Exception) {
            false
        }
    }

    private fun tryStart(command: List<String>): Boolean {
        return try {
            val pb = ProcessBuilder(command)
            pb.directory(File(System.getProperty("user.home")))
            pb.redirectErrorStream(true)
            pb.start()
            true
        } catch (e: Exception) {
            println("[ExternalPlayer] ${command.firstOrNull()} failed: ${e.message}")
            false
        }
    }
}
