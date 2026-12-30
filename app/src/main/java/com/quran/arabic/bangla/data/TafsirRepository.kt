package com.quran.arabic.bangla.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fetches and caches verified Quran Tafsir editions from spa5k/tafsir_api via jsDelivr CDN.
 * Each surah is stored locally as a JSON file at filesDir/tafsir/{slug}/{surah}.json.
 */
class TafsirRepository(context: Context) {
    private val appContext = context.applicationContext
    private val memoryCache = HashMap<String, Map<Int, String>>()

    private fun editionDir(slug: String): File =
        File(File(appContext.filesDir, "tafsir"), slug)

    private fun surahFile(slug: String, surahId: Int): File =
        File(editionDir(slug), "$surahId.json")

    fun countDownloadedSurahs(slug: String): Int {
        val dir = editionDir(slug)
        if (!dir.exists()) return 0
        return dir.listFiles()?.count { it.isFile && it.name.endsWith(".json") && it.length() > 2 } ?: 0
    }

    fun calculateTotalTafsirBytes(): Long {
        val root = File(appContext.filesDir, "tafsir")
        if (!root.exists()) return 0L
        return root.walkTopDown().filter { it.isFile && !it.name.endsWith(".part") }.sumOf { it.length() }
    }

    fun deleteEdition(slug: String) {
        editionDir(slug).deleteRecursively()
        synchronized(memoryCache) {
            memoryCache.keys.filter { it.startsWith("$slug:") }.toList().forEach { memoryCache.remove(it) }
        }
    }

    suspend fun downloadSurahTafsir(slug: String, surahId: Int): File = withContext(Dispatchers.IO) {
        val target = surahFile(slug, surahId)
        if (target.exists() && target.length() > 2) return@withContext target
        target.parentFile?.mkdirs()
        val part = File("${target.path}.part")
        val remoteUrl = "${QuranConstants.TAFSIR_CDN_BASE_URL}$slug/$surahId.json"
        val conn = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }
        try {
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${conn.responseCode}")
            }
            val bytes = conn.inputStream.use { it.readBytes() }
            if (bytes.size < 2) throw IOException("Empty tafsir data")
            part.writeBytes(bytes)
            if (!part.renameTo(target)) throw IOException("Failed to save tafsir")
            target
        } finally {
            part.delete()
            conn.disconnect()
        }
    }

    suspend fun getAyahTafsir(slug: String, surahId: Int, ayahNum: Int): String? = withContext(Dispatchers.IO) {
        val cacheKey = "$slug:$surahId"
        val cached = synchronized(memoryCache) { memoryCache[cacheKey] }
        val surahMap = cached ?: run {
            val file = downloadSurahTafsir(slug, surahId)
            val parsed = parseSurahJson(file.readText(Charsets.UTF_8))
            synchronized(memoryCache) { memoryCache[cacheKey] = parsed }
            parsed
        }
        surahMap[ayahNum]?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun parseSurahJson(raw: String): Map<Int, String> {
        val map = HashMap<Int, String>()
        val trimmed = raw.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            // Defensive fallback if an edition wraps list in an object
            org.json.JSONObject(trimmed).optJSONArray("ayahs") ?: JSONArray()
        }
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val ayah = obj.optInt("ayah", -1)
            val text = obj.optString("text", "")
            if (ayah > 0 && text.isNotBlank()) {
                map[ayah] = text
            }
        }
        return map
    }
}
