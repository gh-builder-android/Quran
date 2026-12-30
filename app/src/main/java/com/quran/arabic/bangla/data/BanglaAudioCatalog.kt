package com.quran.arabic.bangla.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Automatically fetches & caches the verified 114-surah Bangla Quran translation audio catalog
 * from Internet Archive (AlQuranWithBengaliBanglaTranslation-ReciterMisharyRashidAl-Afasy)
 * so users never need to enter any URL manually.
 */
class BanglaAudioCatalog(context: Context) {
    private val appContext = context.applicationContext
    private val cacheFile: File = File(File(appContext.filesDir, "audio"), "bangla_catalog.json")

    @Volatile
    private var memoryCatalog: Map<Int, BanglaSurahAudioEntry>? = null

    suspend fun getCatalog(forceRefresh: Boolean = false): Map<Int, BanglaSurahAudioEntry> =
        withContext(Dispatchers.IO) {
            if (!forceRefresh) {
                memoryCatalog?.let { if (it.isNotEmpty()) return@withContext it }
                if (cacheFile.exists() && cacheFile.length() > 10) {
                    runCatching { parseCached(cacheFile.readText(Charsets.UTF_8)) }
                        .getOrNull()
                        ?.takeIf { it.isNotEmpty() }
                        ?.let {
                            memoryCatalog = it
                            return@withContext it
                        }
                }
            }

            val remote = fetchFromArchiveOrg()
            cacheFile.parentFile?.mkdirs()
            cacheFile.writeText(serializeCatalog(remote), Charsets.UTF_8)
            memoryCatalog = remote
            remote
        }

    private fun fetchFromArchiveOrg(): Map<Int, BanglaSurahAudioEntry> {
        val conn = (URL(QuranConstants.ARCHIVE_BANGLA_AUDIO_METADATA).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }
        try {
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(body)
            val files = root.optJSONArray("files") ?: JSONArray()
            val map = HashMap<Int, BanglaSurahAudioEntry>()
            val numRegex = Regex("^(\\d{3})\\b")

            for (i in 0 until files.length()) {
                val f = files.optJSONObject(i) ?: continue
                val source = f.optString("source", "")
                val name = f.optString("name", "")
                if (source != "original" || !name.endsWith(".mp3", ignoreCase = true)) continue
                val match = numRegex.find(name) ?: continue
                val surahId = match.groupValues[1].toIntOrNull() ?: continue
                if (surahId !in 1..114) continue
                val encoded = URLEncoder.encode(name, "UTF-8").replace("+", "%20")
                val size = f.optString("size", "0").toLongOrNull() ?: 0L
                map[surahId] = BanglaSurahAudioEntry(
                    surahId = surahId,
                    fileName = name,
                    url = QuranConstants.ARCHIVE_BANGLA_AUDIO_DOWNLOAD + encoded,
                    sizeBytes = size
                )
            }
            if (map.size < 114) {
                throw IOException("Incomplete Bangla audio catalog (${map.size}/114)")
            }
            return map
        } finally {
            conn.disconnect()
        }
    }

    private fun serializeCatalog(map: Map<Int, BanglaSurahAudioEntry>): String {
        val arr = JSONArray()
        map.values.sortedBy { it.surahId }.forEach { entry ->
            arr.put(
                JSONObject()
                    .put("surahId", entry.surahId)
                    .put("fileName", entry.fileName)
                    .put("url", entry.url)
                    .put("sizeBytes", entry.sizeBytes)
            )
        }
        return arr.toString()
    }

    private fun parseCached(raw: String): Map<Int, BanglaSurahAudioEntry> {
        val arr = JSONArray(raw)
        val map = HashMap<Int, BanglaSurahAudioEntry>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optInt("surahId", -1)
            if (id in 1..114) {
                map[id] = BanglaSurahAudioEntry(
                    surahId = id,
                    fileName = o.optString("fileName"),
                    url = o.optString("url"),
                    sizeBytes = o.optLong("sizeBytes", 0L)
                )
            }
        }
        return map
    }
}
