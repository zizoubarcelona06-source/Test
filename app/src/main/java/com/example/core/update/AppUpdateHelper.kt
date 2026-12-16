package com.example.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

enum class UpdateSource {
    GOOGLE_PLAY,
    REMOTE_FEED
}

data class RemoteReleaseInfo(
    val versionCode: Int,
    val versionName: String,
    val changelog: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val isMandatory: Boolean = false,
    val publishedAt: String = ""
)

sealed interface AppUpdateCheckState {
    data object Idle : AppUpdateCheckState
    data object Checking : AppUpdateCheckState
    data class UpToDate(val currentVersion: String) : AppUpdateCheckState
    data class UpdateAvailable(
        val release: RemoteReleaseInfo,
        val source: UpdateSource
    ) : AppUpdateCheckState
    data class PlayReadyToInstall(val message: String) : AppUpdateCheckState
    data class Error(val message: String) : AppUpdateCheckState
}

object AppUpdateHelper {

    private val repoSlugRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
    private val githubWebRegex = Regex("^https?://(?:www\\.)?github\\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+?)(?:\\.git)?(?:/.*)?$")

    fun normalizeFeedUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return ""

        if (repoSlugRegex.matches(trimmed)) {
            return "https://api.github.com/repos/$trimmed/releases/latest"
        }

        val ghMatch = githubWebRegex.matchEntire(trimmed)
        if (ghMatch != null) {
            val owner = ghMatch.groupValues[1]
            val repo = ghMatch.groupValues[2]
            return "https://api.github.com/repos/$owner/$repo/releases/latest"
        }

        return if (isSafeExternalUrl(trimmed)) trimmed else ""
    }

    fun isSafeExternalUrl(url: String): Boolean {
        val lower = url.trim().lowercase()
        return lower.startsWith("https://") || lower.startsWith("market://")
    }

    fun compareSemver(remoteVersion: String, currentVersion: String): Int {
        val remoteParts = extractNumericVersionParts(remoteVersion)
        val currentParts = extractNumericVersionParts(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r.compareTo(c)
        }
        return 0
    }

    private fun extractNumericVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val numericTokens = Regex("\\d+").findAll(cleaned.substringBefore("-").substringBefore("+"))
            .mapNotNull { it.value.toIntOrNull() }
            .toList()
        return if (numericTokens.isEmpty()) listOf(0) else numericTokens
    }

    fun isUpdateAvailable(
        remote: RemoteReleaseInfo,
        currentVersionCode: Int,
        currentVersionName: String
    ): Boolean {
        if (remote.versionCode > currentVersionCode && remote.versionCode > 0) return true
        return compareSemver(remote.versionName, currentVersionName) > 0
    }

    fun parseReleaseMetadata(jsonBody: String, fallbackUrl: String = ""): RemoteReleaseInfo? {
        return runCatching {
            val json = JSONObject(jsonBody)
            // 1. Check GitHub Releases API format (`tag_name` present)
            if (json.has("tag_name")) {
                val tag = json.optString("tag_name", "").trim()
                val title = json.optString("name", "").trim()
                val cleanVersion = tag.ifBlank { title }.removePrefix("v").removePrefix("V")
                if (cleanVersion.isBlank()) return@runCatching null
                val htmlUrl = json.optString("html_url", fallbackUrl).trim()
                val body = json.optString("body", "").trim()
                val publishedAt = json.optString("published_at", "").take(10)

                var apkUrl = ""
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val assetUrl = asset.optString("browser_download_url", "")
                        if (assetUrl.endsWith(".apk", ignoreCase = true) && isSafeExternalUrl(assetUrl)) {
                            apkUrl = assetUrl
                            break
                        }
                    }
                }
                val finalDownload = apkUrl.ifBlank { htmlUrl }.takeIf { isSafeExternalUrl(it) } ?: return@runCatching null
                val codeFromBody = Regex("versionCode\\s*[:=]\\s*(\\d+)", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0

                RemoteReleaseInfo(
                    versionCode = codeFromBody,
                    versionName = cleanVersion,
                    changelog = body.ifBlank { "يتوفر إصدار جديد من تطبيق BTP Manager ($cleanVersion)." },
                    downloadUrl = finalDownload,
                    releasePageUrl = htmlUrl.ifBlank { finalDownload },
                    isMandatory = body.contains("[mandatory]", ignoreCase = true) || body.contains("إلزامي"),
                    publishedAt = publishedAt
                )
            } else {
                // 2. Custom version.json format
                val versionName = json.optString("versionName", json.optString("version", "")).trim()
                    .removePrefix("v").removePrefix("V")
                val versionCode = json.optInt("versionCode", 0)
                if (versionName.isBlank() && versionCode <= 0) return@runCatching null
                val rawDownload = json.optString("downloadUrl", json.optString("apkUrl", json.optString("releaseUrl", fallbackUrl))).trim()
                val rawPage = json.optString("releaseUrl", rawDownload).trim()
                val safeDownload = rawDownload.takeIf { isSafeExternalUrl(it) } ?: return@runCatching null
                RemoteReleaseInfo(
                    versionCode = versionCode,
                    versionName = versionName.ifBlank { versionCode.toString() },
                    changelog = json.optString("changelog", json.optString("notes", "يتوفر تحديث جديد للتطبيق.")).trim(),
                    downloadUrl = safeDownload,
                    releasePageUrl = rawPage.takeIf { isSafeExternalUrl(it) } ?: safeDownload,
                    isMandatory = json.optBoolean("mandatory", false),
                    publishedAt = json.optString("publishedAt", "").take(10)
                )
            }
        }.getOrNull()
    }

    suspend fun checkRemoteUpdate(
        rawFeedUrl: String,
        currentVersionCode: Int,
        currentVersionName: String
    ): Result<RemoteReleaseInfo?> = withContext(Dispatchers.IO) {
        val feedUrl = normalizeFeedUrl(rawFeedUrl)
        if (feedUrl.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("لم يتم ضبط رابط التحديثات أو اسم مستودع GitHub بعد."))
        }
        runCatching {
            val conn = (URL(feedUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json, application/json")
                setRequestProperty("User-Agent", "BTP-Manager-Android/$currentVersionName")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    val errMsg = if (code == 404) {
                        "لا توجد إصدارات (Releases) منشورة على GitHub بعد."
                    } else {
                        "تعذر فحص التحديثات (HTTP $code)"
                    }
                    throw IllegalStateException(errMsg)
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val release = parseReleaseMetadata(body, feedUrl)
                    ?: throw IllegalStateException("صيغة بيانات التحديث غير صالحة.")
                if (isUpdateAvailable(release, currentVersionCode, currentVersionName)) {
                    release
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    fun openUpdateUrl(context: Context, url: String): Boolean {
        if (!isSafeExternalUrl(url)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
