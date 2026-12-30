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
    data class UpToDate(val currentVersion: String) : AppUpdateState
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
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/gh-builder-android/Quran/releases/latest"

    fun getCurrentVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    suspend fun fetchLatestRelease(): ReleaseInfo = withContext(Dispatchers.IO) {
        val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Quran-Android-App")
        }
        try {
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                throw IOException("এখনো কোনো GitHub Release প্রকাশিত হয়নি।")
            }
            if (code != HttpURLConnection.HTTP_OK) {
                throw IOException("GitHub সার্ভার ত্রুটি (HTTP $code)")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            val cleanVersion = tag.removePrefix("v").removePrefix("V").trim()
            val notes = json.optString("body", "").trim()
            val htmlUrl = json.optString("html_url", "https://github.com/gh-builder-android/Quran/releases")

            var apkUrl: String? = null
            var apkSize = 0L
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
                        apkSize = asset.optLong("size", 0L)
                        break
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
        } finally {
            conn.disconnect()
        }
    }

    /** Returns true if [remote] is strictly newer than [local] using numeric segment comparison. */
    fun isNewerVersion(remote: String, local: String): Boolean {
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

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        onProgress: (percent: Int, received: Long, total: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean old updates
        dir.listFiles()?.forEach { it.delete() }
        val target = File(dir, "Quran-update.apk")
        val part = File(dir, "Quran-update.apk.part")

        val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Quran-Android-App")
        }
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
                        if (received - lastReport >= 65_536L || received == total) {
                            val pct = if (total > 0) ((received * 100) / total).toInt().coerceIn(0, 100) else 0
                            onProgress(pct, received, total)
                            lastReport = received
                        }
                    }
                }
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
