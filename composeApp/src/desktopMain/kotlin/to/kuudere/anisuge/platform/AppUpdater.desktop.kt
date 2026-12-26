package com.r3ap3redit.anisurgex.platform

import androidx.compose.runtime.Composable
import com.r3ap3redit.anisurgex.utils.getCacheDirectory
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.WString
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

actual fun createAppUpdater(): AppUpdater = DesktopAppUpdater()

@Composable actual fun BindAppUpdater(updater: AppUpdater) {}

/** Updates an installed Windows copy in place. Portable copies, macOS and Linux open the download page. */
internal class DesktopAppUpdater(
    private val updateRoot: File = File(getCacheDirectory(), "updates"),
    private val installDirectory: () -> File? = ::installedAppDirectory,
    private val resolve: (OkHttpClient, UpdateArtifact) -> UpdateArtifact = ::withChecksum,
    private val openInBrowser: (String) -> Unit = ::openUrl,
) : AppUpdater {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val progress = MutableStateFlow(AppUpdateProgress())
    override val state = progress.asStateFlow()
    private val directory = File(updateRoot, UUID.randomUUID().toString())
    internal val installer = File(directory, "Mizuki-update.msi")
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS).readTimeout(45, TimeUnit.SECONDS)
        .followSslRedirects(false).build()
    private var job: Job? = null
    private var target: File? = null
    @Volatile private var call: Call? = null

    init {
        scope.launch { updateRoot.listFiles()?.filter { it != directory }?.forEach { it.deleteRecursively() } }
    }

    override fun download(artifact: UpdateArtifact) {
        if (job?.isActive == true) return
        progress.value = AppUpdateProgress(UpdatePhase.Downloading)
        job = scope.launch {
            try {
                target = installDirectory()
                if (target == null || !artifact.url.endsWith(".msi", ignoreCase = true)) {
                    openInBrowser(artifact.url)
                    progress.value = AppUpdateProgress()
                    return@launch
                }
                val verified = resolve(client, artifact)
                fetch(verified)
                progress.value = AppUpdateProgress(UpdatePhase.Ready, installer.length(), installer.length())
            } catch (e: Exception) {
                installer.delete()
                if (e is CancellationException || !coroutineContext[Job]!!.isActive) {
                    progress.value = AppUpdateProgress()
                    throw e as? CancellationException ?: CancellationException("Update cancelled")
                }
                progress.value = AppUpdateProgress(
                    UpdatePhase.Error,
                    error = if (e is IOException) "Could not download the update. Check your connection and free space, then try again."
                    else e.message ?: "Could not prepare the update. Try again.",
                )
            }
        }
    }

    private suspend fun fetch(artifact: UpdateArtifact) {
        check(directory.isDirectory || directory.mkdirs()) { "Cannot create update storage. Free some space and try again." }
        val request = client.newCall(Request.Builder().url(artifact.url).build()).also { call = it }
        val digest = MessageDigest.getInstance("SHA-256")
        var count = 0L
        request.execute().use { response ->
            check(response.isSuccessful) { "Update server returned ${response.code}. Try again later." }
            val total = response.body.contentLength().takeIf { it > 0 } ?: artifact.size?.takeIf { it > 0 }
            var lastReported = 0L
            response.body.byteStream().use { input ->
                installer.outputStream().buffered().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val n = input.read(buffer)
                        if (n < 0) break
                        output.write(buffer, 0, n)
                        digest.update(buffer, 0, n)
                        count += n
                        val now = System.nanoTime() / 1_000_000
                        if (now - lastReported >= 100) {
                            progress.value = AppUpdateProgress(UpdatePhase.Downloading, count, total)
                            lastReported = now
                        }
                    }
                }
            }
        }
        progress.value = AppUpdateProgress(UpdatePhase.Verifying, count, count)
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        check(actual.equals(artifact.sha256?.trim(), ignoreCase = true)) {
            "Update checksum verification failed. Try downloading again."
        }
    }

    override fun install() {
        val folder = target
        if (progress.value.phase != UpdatePhase.Ready || folder == null) return
        if (!installer.isFile) {
            progress.value = AppUpdateProgress(UpdatePhase.Error, error = "The downloaded update is no longer available. Download it again.")
            return
        }
        val system = File(System.getenv("SystemRoot") ?: "C:\\Windows", "System32")
        val arguments = updateArguments(File(system, "msiexec.exe"), installer, folder)
        val result = Native.load("shell32", Shell32::class.java).ShellExecuteW(
            null, WString("open"), WString(File(system, "cmd.exe").path), WString(arguments), null, SW_HIDE,
        )
        if (Pointer.nativeValue(result) <= 32) {
            progress.value = progress.value.copy(error = "Could not open the installer. Try again.")
            return
        }
        // Windows cannot replace files that are in use.
        DiscordRichPresenceManager.shutdown()
        kotlin.system.exitProcess(0)
    }

    override fun cancel() {
        job?.cancel()
        call?.cancel()
    }

    override fun dispose() {
        cancel()
        scope.cancel()
        directory.deleteRecursively()
    }

    @Suppress("FunctionName")
    private interface Shell32 : Library {
        fun ShellExecuteW(
            window: Pointer?, operation: WString, file: WString, parameters: WString, directory: WString?, show: Int,
        ): Pointer?
    }
}

private const val SW_HIDE = 0

/**
 * cmd.exe arguments that install with only a progress window, then reopen Mizuki even if the user cancels.
 * jpackage installers forget a custom folder on upgrade, so the current one is always passed.
 * The "-" in /qb- matters: outside drive C:, Windows otherwise shows a harmless warning for every file.
 */
internal fun updateArguments(msiexec: File, installer: File, installDirectory: File): String {
    val folder = installDirectory.absolutePath.trimEnd('\\')
    return "/d /s /c \"start \"\" /wait \"${msiexec.path}\" /i \"${installer.absolutePath}\" /qb- /norestart " +
        "INSTALLDIR=\"$folder\" & start \"\" \"$folder\\Mizuki.exe\"\""
}

/** Folder of this copy if the Windows installer put it there; null for portable and development copies. */
private fun installedAppDirectory(): File? {
    if (!isWindowsOs()) return null
    val folder = System.getProperty("jpackage.app-path")?.let { File(it).parentFile } ?: return null
    val process = ProcessBuilder("reg", "query", "HKCU\\Software\\Mizuki\\Mizuki", "/s").redirectErrorStream(true).start()
    val registered = process.inputStream.bufferedReader().readText()
    return folder.takeIf { process.waitFor() == 0 && isRegisteredFolder(registered, it) }
}

internal fun isRegisteredFolder(registryOutput: String, folder: File): Boolean =
    registryOutput.lines().any {
        it.substringAfter("REG_SZ", "").trim().trimEnd('\\').equals(folder.absolutePath.trimEnd('\\'), ignoreCase = true)
    }

/** The update service has no checksums, so take the one GitHub publishes for the same release file. */
private fun withChecksum(client: OkHttpClient, artifact: UpdateArtifact): UpdateArtifact {
    require(artifact.url.startsWith("https://")) { "The update download must use HTTPS." }
    if (!artifact.sha256.isNullOrBlank()) return artifact
    val api = githubReleaseApi(artifact.url) ?: error("This update has no checksum, so it cannot be verified.")
    client.newCall(Request.Builder().url(api).header("User-Agent", "Mizuki").build()).execute().use { response ->
        check(response.isSuccessful) { "Could not verify the update (${response.code}). Try again later." }
        return githubArtifact(response.body.string(), artifact)
    }
}

internal fun githubReleaseApi(url: String): String? {
    val match = Regex("https://github\\.com/([^/]+/[^/]+)/releases/(?:latest/download|download/([^/]+))/[^/]+").matchEntire(url)
        ?: return null
    val (repo, tag) = match.destructured
    return "https://api.github.com/repos/$repo/releases/" + if (tag.isEmpty()) "latest" else "tags/$tag"
}

internal fun githubArtifact(releaseJson: String, artifact: UpdateArtifact): UpdateArtifact {
    val name = artifact.url.substringAfterLast('/')
    val asset = Json.parseToJsonElement(releaseJson).jsonObject["assets"]?.jsonArray?.map { it.jsonObject }
        ?.firstOrNull { it["name"]?.jsonPrimitive?.contentOrNull == name }
    val digest = asset?.get("digest")?.jsonPrimitive?.contentOrNull
    // Use the release's own link: "latest" could move to another release before the download starts.
    val url = asset?.get("browser_download_url")?.jsonPrimitive?.contentOrNull
    check(digest?.startsWith("sha256:") == true && url?.startsWith("https://") == true) {
        "This update has no checksum, so it cannot be verified."
    }
    return artifact.copy(url = url, sha256 = digest.removePrefix("sha256:"), size = asset["size"]?.jsonPrimitive?.longOrNull)
}
