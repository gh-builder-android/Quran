package com.quran.arabic.bangla.analytics

import android.content.Context
import android.os.Build
import com.quran.arabic.bangla.update.UpdateChecker
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Lightweight, privacy-first anonymous heartbeat for counting active installs
 * (including APK copies shared directly between users via messengers/file transfer).
 *
 * - Never collects name, email, phone number, ANDROID_ID, location, or reading data.
 * - Sends at most ONE tiny write per calendar day (UTC+6) via Firestore REST API.
 * - Fails silently when offline or before Firestore is enabled in Firebase Console.
 */
object ActiveUserTracker {
    private const val PREFS_NAME = "quran_active_user_stats"
    private const val KEY_INSTALL_ID = "install_id"
    private const val KEY_FIRST_SEEN_DATE = "first_seen_date"
    private const val KEY_LAST_PING_DATE = "last_ping_date"
    private const val KEY_LAST_PING_VERSION = "last_ping_version"
    private const val COLLECTION_NAME = "active_users"

    private val isSending = AtomicBoolean(false)

    private fun todayBd(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("GMT+06:00")
        return sdf.format(Date())
    }

    private fun getResourceStringByName(context: Context, name: String): String {
        val resId = context.resources.getIdentifier(name, "string", context.packageName)
        return if (resId != 0) context.getString(resId).trim() else ""
    }

    fun pingIfNeeded(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayBd()
        val version = UpdateChecker.getCurrentVersionName(appContext)
            .trim()
            .take(24)
            .ifBlank { "1.0" }

        val lastDate = prefs.getString(KEY_LAST_PING_DATE, null)
        val lastVersion = prefs.getString(KEY_LAST_PING_VERSION, null)
        if (lastDate == today && lastVersion == version) return
        if (!isSending.compareAndSet(false, true)) return

        Thread({
            var conn: HttpURLConnection? = null
            try {
                val projectId = getResourceStringByName(appContext, "project_id")
                val apiKey = getResourceStringByName(appContext, "google_api_key")
                if (projectId.isBlank() || apiKey.isBlank()) return@Thread

                var installId = prefs.getString(KEY_INSTALL_ID, null)?.trim()
                if (installId.isNullOrBlank()) {
                    installId = UUID.randomUUID().toString().lowercase(Locale.US)
                    prefs.edit().putString(KEY_INSTALL_ID, installId).apply()
                }

                var firstSeenDate = prefs.getString(KEY_FIRST_SEEN_DATE, null)?.trim()
                if (firstSeenDate.isNullOrBlank()) {
                    firstSeenDate = today
                    prefs.edit().putString(KEY_FIRST_SEEN_DATE, firstSeenDate).apply()
                }

                val sdkInt = Build.VERSION.SDK_INT.coerceIn(21, 45)
                val docName = "projects/$projectId/databases/(default)/documents/$COLLECTION_NAME/$installId"
                val endpoint = "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents:commit?key=$apiKey"

                val fields = JSONObject().apply {
                    put("install_id", JSONObject().put("stringValue", installId))
                    put("first_seen_date", JSONObject().put("stringValue", firstSeenDate))
                    put("last_active_date", JSONObject().put("stringValue", today))
                    put("version", JSONObject().put("stringValue", version))
                    put("sdk_int", JSONObject().put("integerValue", sdkInt.toString()))
                }
                val writeObj = JSONObject().apply {
                    put(
                        "update",
                        JSONObject().apply {
                            put("name", docName)
                            put("fields", fields)
                        }
                    )
                    put(
                        "updateTransforms",
                        JSONArray().put(
                            JSONObject().apply {
                                put("fieldPath", "updated_at")
                                put("setToServerValue", "REQUEST_TIME")
                            }
                        )
                    )
                }
                val payload = JSONObject().put("writes", JSONArray().put(writeObj)).toString()

                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("X-Android-Package", appContext.packageName)
                }
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }

                val code = conn.responseCode
                if (code in 200..299) {
                    prefs.edit()
                        .putString(KEY_LAST_PING_DATE, today)
                        .putString(KEY_LAST_PING_VERSION, version)
                        .apply()
                }
            } catch (_: Exception) {
                // Silent failure when offline or Firestore isn't enabled yet; retries next launch.
            } finally {
                conn?.disconnect()
                isSending.set(false)
            }
        }, "active-user-ping").apply {
            isDaemon = true
            start()
        }
    }
}
