package com.r3ap3redit.anisurgex.platform

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.net.InetSocketAddress
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopAppUpdaterTest {
    private val root = Files.createTempDirectory("mizuki-updater").toFile()
    private val payload = ByteArray(300_000) { (it % 251).toByte() }
    private val hash = MessageDigest.getInstance("SHA-256").digest(payload).joinToString("") { "%02x".format(it) }
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/app.msi") { exchange ->
            exchange.sendResponseHeaders(200, payload.size.toLong())
            exchange.responseBody.use { it.write(payload) }
        }
        start()
    }
    private val url = "http://127.0.0.1:${server.address.port}/app.msi"
    private val opened = mutableListOf<String>()

    @AfterTest
    fun cleanUp() {
        server.stop(0)
        root.deleteRecursively()
    }

    private fun updater(folder: File?) =
        DesktopAppUpdater(root, installDirectory = { folder }, resolve = { _, artifact -> artifact }, openInBrowser = { opened += it })

    private fun DesktopAppUpdater.finish(sha256: String) = runBlocking {
        download(UpdateArtifact(url, sha256 = sha256))
        withTimeout(10_000) { state.first { !it.busy } }
    }

    @Test
    fun verifiedDownloadIsReadyToInstall() {
        val updater = updater(root)
        assertEquals(UpdatePhase.Ready, updater.finish(hash).phase)
        assertContentEquals(payload, updater.installer.readBytes())
        updater.dispose()
        assertFalse(updater.installer.exists())
    }

    @Test
    fun wrongChecksumIsRejectedAndDeleted() {
        val updater = updater(root)
        assertEquals(UpdatePhase.Error, updater.finish("0".repeat(64)).phase)
        assertFalse(updater.installer.exists())
        updater.dispose()
    }

    @Test
    fun portableCopyOpensTheBrowserInstead() {
        val updater = updater(null)
        assertEquals(UpdatePhase.Idle, updater.finish(hash).phase)
        assertEquals(listOf(url), opened)
        updater.dispose()
    }

    @Test
    fun checksumComesFromTheMatchingReleaseFile() {
        val latest = "https://github.com/Anisurge/App/releases/latest/download/Mizuki-win-x64.msi"
        assertEquals("https://api.github.com/repos/Anisurge/App/releases/latest", githubReleaseApi(latest))
        assertEquals(
            "https://api.github.com/repos/Anisurge/App/releases/tags/v1.0",
            githubReleaseApi("https://github.com/Anisurge/App/releases/download/v1.0/Mizuki-win-x64.msi"),
        )
        assertNull(githubReleaseApi("https://example.org/Mizuki-win-x64.msi"))

        val pinned = "https://github.com/Anisurge/App/releases/download/v1.0/Mizuki-win-x64.msi"
        val json = """{"assets":[{"name":"other.msi","digest":"sha256:bad","size":1,"browser_download_url":"https://x"},
            {"name":"Mizuki-win-x64.msi","digest":"sha256:$hash","size":5,"browser_download_url":"$pinned"}]}"""
        assertEquals(UpdateArtifact(pinned, 5, hash), githubArtifact(json, UpdateArtifact(latest)))
        assertFailsWith<IllegalStateException> { githubArtifact("""{"assets":[]}""", UpdateArtifact(latest)) }
    }

    @Test
    fun installerKeepsTheCurrentFolderAndReopensTheApp() {
        if (!isWindowsOs()) return
        assertEquals(
            "/d /s /c \"start \"\" /wait \"C:\\W\\msiexec.exe\" /i \"C:\\My Temp\\u.msi\" /qb- /norestart " +
                "INSTALLDIR=\"E:\\My Games\\MIZUKI\" & start \"\" \"E:\\My Games\\MIZUKI\\Mizuki.exe\"\"",
            updateArguments(File("C:\\W\\msiexec.exe"), File("C:\\My Temp\\u.msi"), File("E:\\My Games\\MIZUKI\\")),
        )
        val registry = "    RM_X    REG_SZ    E:\\GAMES\\MIZUKI\\\r\n"
        assertTrue(isRegisteredFolder(registry, File("e:\\games\\mizuki")))
        assertFalse(isRegisteredFolder(registry, File("D:\\Portable\\Mizuki")))
    }
}
