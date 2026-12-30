package com.quran.arabic.bangla.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionName: String,
    val tagName: String,
    val releaseNotes: String,
    val apkUrl: String?,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data object Checking : AppUpdateState
    data class UpToDate(
        val currentVersion: String,
        val latestRelease: ReleaseInfo? = null
    ) : AppUpdateState
    data class UpdateAvailable(
        val currentVersion: String,
        val release: ReleaseInfo
    ) : AppUpdateState
    data class Downloading(
        val release: ReleaseInfo,
        val percent: Int,
        val receivedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateState
    data class ReadyToInstall(
        val release: ReleaseInfo,
        val apkFile: File
    ) : AppUpdateState
    data class Error(val message: String) : AppUpdateState
}

object UpdateChecker {
    private const val REPO_PATH = "gh-builder-android/Quran"
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_PATH/releases/latest"
    private const val LATEST_RELEASE_WEB = "https://github.com/$REPO_PATH/releases/latest"
    const val DIRECT_LATEST_APK_URL = "https://github.com/$REPO_PATH/releases/latest/download/Quran-latest.apk"
    private const val USER_AGENT = "Mozilla/5.0 (Linux; Android) QuranApp/1.0"

    fun getCurrentVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    /**
     * Fetches the latest GitHub Release without hitting the strict 60/hr unauthenticated
     * `api.github.com` rate limit (HTTP 403 on mobile carrier IPs):
     * 1. Reads the HTTP redirect from `github.com/.../releases/latest` -> exact tag name
     * 2. Scrapes `github.com/.../releases/expanded_assets/<tag>` -> exact `.apk` asset URL
     * 3. Optionally enriches release notes & byte size from REST API if not rate-limited
     * 4. Falls back cleanly to REST API or direct latest APK URL if needed
     */
    suspend fun fetchLatestRelease(): ReleaseInfo = withContext(Dispatchers.IO) {
        val webRelease = fetchViaWebRedirect()
        val apiRelease = runCatching { fetchViaRestApi() }.getOrNull()

        when {
            webRelease != null && apiRelease != null -> webRelease.copy(
                releaseNotes = apiRelease.releaseNotes.ifBlank { webRelease.releaseNotes },
                apkUrl = apiRelease.apkUrl ?: webRelease.apkUrl,
                apkSizeBytes = if (apiRelease.apkSizeBytes > 0L) apiRelease.apkSizeBytes else webRelease.apkSizeBytes,
                htmlUrl = apiRelease.htmlUrl.ifBlank { webRelease.htmlUrl }
            )
            webRelease != null -> webRelease
            apiRelease != null -> apiRelease
            else -> ReleaseInfo(
                versionName = "latest",
                tagName = "latest",
                releaseNotes = "সরাসরি GitHub থেকে সর্বশেষ প্রকাশিত APK ডাউনলোড করতে নিচের বাটনে চাপ দিন।",
                apkUrl = DIRECT_LATEST_APK_URL,
                apkSizeBytes = 0L,
                htmlUrl = LATEST_RELEASE_WEB
            )
        }
    }

    private fun fetchViaWebRedirect(): ReleaseInfo? {
        val conn = (URL(LATEST_RELEASE_WEB).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
            requestMethod = "GET"
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "text/html,application/xhtml+xml")
        }
        return try {
            val code = conn.responseCode
            val location = conn.getHeaderField("Location").orEmpty()
            val resolvedTag = when {
                code in 300..399 && location.contains("/releases/tag/") -> {
                    location.substringAfter("/releases/tag/").substringBefore("?").substringBefore("#").trim()
                }
                else -> return null
            }
            if (resolvedTag.isBlank()) return null

            val cleanVersion = resolvedTag.removePrefix("v").removePrefix("V").trim()
            val apkUrl = fetchApkUrlFromExpandedAssets(resolvedTag)
                ?: "https://github.com/$REPO_PATH/releases/download/$resolvedTag/Quran-$cleanVersion.apk"
            val htmlUrl = if (location.startsWith("http")) location else "https://github.com$location"

            ReleaseInfo(
                versionName = cleanVersion.ifBlank { resolvedTag },
                tagName = resolvedTag,
                releaseNotes = "",
                apkUrl = apkUrl,
                apkSizeBytes = 0L,
                htmlUrl = htmlUrl
            )
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchApkUrlFromExpandedAssets(tag: String): String? {
        val url = "https://github.com/$REPO_PATH/releases/expanded_assets/$tag"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 15_000
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "text/html,*/*")
        }
        return try {
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return null
            val html = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val match = Regex("""href="([^"]*/releases/download/[^"]+\.apk)"""").findAll(html)
                .map { it.groupValues[1] }
                .toList()
            // Prefer versioned APK (e.g., Quran-1.9.apk) over generic alias if both exist
            val picked = match.firstOrNull { !it.endsWith("Quran-latest.apk", ignoreCase = true) }
                ?: match.firstOrNull()
                ?: return null
            if (picked.startsWith("http")) picked else "https://github.com$picked"
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchViaRestApi(): ReleaseInfo? {
        val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 15_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        return try {
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return null
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            if (tag.isBlank()) return null
            val cleanVersion = tag.removePrefix("v").removePrefix("V").trim()
            val notes = json.optString("body", "").trim()
            val htmlUrl = json.optString("html_url", LATEST_RELEASE_WEB)

            var apkUrl: String? = null
            var apkSize = 0L
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        val candidate = asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
                        if (apkUrl == null || !name.equals("Quran-latest.apk", ignoreCase = true)) {
                            apkUrl = candidate
                            apkSize = asset.optLong("size", 0L)
                        }
                        if (!name.equals("Quran-latest.apk", ignoreCase = true)) break
                    }
                }
            }

            ReleaseInfo(
                versionName = cleanVersion.ifBlank { tag },
                tagName = tag,
                releaseNotes = notes,
                apkUrl = apkUrl,
                apkSizeBytes = apkSize,
                htmlUrl = htmlUrl
            )
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    /** Returns true if [remote] is strictly newer than [local] using numeric segment comparison. */
    fun isNewerVersion(remote: String, local: String): Boolean {
        if (remote.equals("latest", ignoreCase = true)) return false
        val rParts = remote.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val lParts = local.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    private fun openWithRedirects(initialUrl: String, maxHops: Int = 6): HttpURLConnection {
        var current = initialUrl
        repeat(maxHops) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/octet-stream,*/*")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) throw IOException("ডাউনলোড রিডাইরেক্ট ত্রুটি (HTTP $code)")
                current = if (loc.startsWith("http")) loc else URL(URL(current), loc).toString()
            } else {
                return conn
            }
        }
        throw IOException("ডাউনলোড করতে অতিরিক্ত রিডাইরেক্ট হয়েছে")
    }

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        onProgress: (percent: Int, received: Long, total: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val target = File(dir, "Quran-update.apk")
        val part = File(dir, "Quran-update.apk.part")

        val conn = openWithRedirects(apkUrl)
        try {
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("ডাউনলোড ব্যর্থ হয়েছে (HTTP ${conn.responseCode})")
            }
            val total = conn.contentLengthLong
            var received = 0L
            var lastReport = 0L
            conn.inputStream.use { input ->
                FileOutputStream(part).use { out ->
                    val buf = ByteArray(16_384)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        received += n
                        if (received - lastReport >= 65_536L || (total > 0 && received == total)) {
                            val pct = if (total > 0) ((received * 100) / total).toInt().coerceIn(0, 100) else 0
                            onProgress(pct, received, total)
                            lastReport = received
                        }
                    }
                }
            }
            if (received < 500_000L) {
                throw IOException("সঠিক APK ফাইল পাওয়া যায়নি। কিছুক্ষণ পর আবার চেষ্টা করুন।")
            }
            if (!part.renameTo(target)) throw IOException("ফাইল সংরক্ষণ করা যায়নি")
            target
        } finally {
            part.delete()
            conn.disconnect()
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
