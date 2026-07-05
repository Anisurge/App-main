package com.r3ap3redit.anisurgex.data.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import com.r3ap3redit.anisurgex.data.models.UpdateFileInfo
import com.r3ap3redit.anisurgex.data.models.UpdateResponse
import com.r3ap3redit.anisurgex.platform.AppBuildNumber
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.UpdateFileKey
import com.r3ap3redit.anisurgex.platform.UpdatePlatform
import com.r3ap3redit.anisurgex.platform.UpdateVariant

class UpdateService(
    private val httpClient: HttpClient
) {
    companion object {
        private const val BASE_URL = "https://www.anisurge.lol/api/app/updates"
        private const val CHANNEL = "stable"
    }

    suspend fun checkUpdate(): UpdateResponse? {
        return try {
            val response = httpClient.get(BASE_URL) {
                parameter("app", "anisurge")
                parameter("platform", UpdatePlatform)
                parameter("variant", UpdateVariant)
                parameter("channel", CHANNEL)
                parameter("currentVersion", AppVersion)
                parameter("currentBuild", AppBuildNumber)
                parameter("buildNumber", AppBuildNumber)
            }.body<UpdateResponse>()

            response.copy(downloadUrl = response.pickDownloadUrl() ?: response.downloadUrl)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun UpdateResponse.pickDownloadUrl(): String? {
        val keyedFiles = files.orEmpty()
        return keyedFiles[UpdateFileKey]?.url
            ?: keyedFiles["universal"]?.url
            ?: fileList.orEmpty().firstMatchingFile()?.url
    }

    private fun List<UpdateFileInfo>.firstMatchingFile(): UpdateFileInfo? {
        return firstOrNull { it.key == UpdateFileKey }
            ?: firstOrNull { it.arch == UpdateFileKey }
            ?: firstOrNull { it.key == "universal" }
            ?: firstOrNull { !it.url.isNullOrBlank() }
    }
}
