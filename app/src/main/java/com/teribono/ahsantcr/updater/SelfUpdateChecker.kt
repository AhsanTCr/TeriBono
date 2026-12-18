package com.teribono.ahsantcr.updater

import com.teribono.ahsantcr.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val version: String,
    val releaseUrl: String,
    val releaseName: String
)

object SelfUpdateChecker {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun checkForUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
        val repo = BuildConfig.GITHUB_REPO.trim()
        if (repo.isBlank() || !repo.contains("/")) return@withContext null

        runCatching {
            val request = Request.Builder()
                .url("https://api.github.com/repos/$repo/releases/latest")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "TeriBono-Android")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching null
                val body = response.body?.string() ?: return@runCatching null
                val json = JSONObject(body)
                val latestTag = json.optString("tag_name").trim().removePrefix("v").removePrefix("V")
                val htmlUrl = json.optString("html_url").trim()
                val releaseName = json.optString("name", "v$latestTag").trim()

                if (latestTag.isNotBlank() &&
                    htmlUrl.isNotBlank() &&
                    isNewerVersion(latestTag, BuildConfig.VERSION_NAME)
                ) {
                    UpdateInfo(
                        version = latestTag,
                        releaseUrl = htmlUrl,
                        releaseName = releaseName
                    )
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    internal fun isNewerVersion(remote: String, current: String): Boolean {
        val remoteParts = remote.split(".").mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }
}
