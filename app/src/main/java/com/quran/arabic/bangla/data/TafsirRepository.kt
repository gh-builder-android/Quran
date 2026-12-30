package com.quran.arabic.bangla.data

import android.content.Context
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.IOException

/**
 * Fetches and caches verified Quran Tafsir editions from spa5k/tafsir_api via jsDelivr CDN.
 * Each surah is stored locally as a JSON file at filesDir/tafsir/{slug}/{surah}.json.
 */
class TafsirRepository(context: Context) {
    private val appContext = context.applicationContext
    // Bounded LRU cache keeps at most 10 surahs in RAM to prevent memory growth/lag
    private val memoryCache = LruCache<String, Map<Int, String>>(10)

    private fun editionDir(slug: String): File =
        File(File(appContext.filesDir, "tafsir"), slug)

    private fun surahFile(slug: String, surahId: Int): File =
        File(editionDir(slug), "$surahId.json")

    fun countDownloadedSurahs(slug: String): Int {
        val dir = editionDir(slug)
        if (!dir.exists()) return 0
        return dir.listFiles()?.count { it.isFile && it.name.endsWith(".json") && it.length() >= 2 } ?: 0
    }

    fun calculateTotalTafsirBytes(): Long {
        val root = File(appContext.filesDir, "tafsir")
        if (!root.exists()) return 0L
        return root.walkTopDown().filter { it.isFile && !it.name.endsWith(".part") }.sumOf { it.length() }
    }

    fun deleteEdition(slug: String) {
        editionDir(slug).deleteRecursively()
        synchronized(memoryCache) {
            memoryCache.snapshot().keys
                .filter { it.startsWith("$slug:") }
                .forEach { memoryCache.remove(it) }
        }
    }

    suspend fun downloadSurahTafsir(
        slug: String,
        surahId: Int,
        allowNotFound: Boolean = false
    ): File = withContext(Dispatchers.IO) {
        downloadSurahTafsirWithBytes(slug, surahId, allowNotFound).first
    }

    /** Downloads a single surah tafsir JSON using GZIP + retries, returning (File, newlyAddedBytes). */
    suspend fun downloadSurahTafsirWithBytes(
        slug: String,
        surahId: Int,
        allowNotFound: Boolean = false
    ): Pair<File, Long> = withContext(Dispatchers.IO) {
        val target = surahFile(slug, surahId)
        if (target.exists() && target.length() >= 2) return@withContext target to 0L
        target.parentFile?.mkdirs()
        val part = File("${target.path}.part")
        val remoteUrl = "${QuranConstants.TAFSIR_CDN_BASE_URL}$slug/$surahId.json"
        try {
            val bytes = DownloadEngine.downloadBytesWithRetry(remoteUrl, allowNotFound = allowNotFound)
            if (bytes == null) {
                target.writeText("[]", Charsets.UTF_8)
                return@withContext target to 2L
            }
            if (bytes.size < 2) throw IOException("Empty tafsir data")
            part.writeBytes(bytes)
            if (!part.renameTo(target)) throw IOException("Failed to save tafsir")
            target to bytes.size.toLong()
        } finally {
            part.delete()
        }
    }

    fun hasDownloadedSurah(slug: String, surahId: Int): Boolean {
        val f = surahFile(slug, surahId)
        return f.exists() && f.length() > 2
    }

    /**
     * Reads cached tafsir/Shaan-e-Nuzul ONLY from local offline storage.
     * Never triggers network download automatically.
     */
    suspend fun getLocalAyahText(slug: String, surahId: Int, ayahNum: Int): String? = withContext(Dispatchers.IO) {
        val cacheKey = "$slug:$surahId"
        val cached = synchronized(memoryCache) { memoryCache.get(cacheKey) }
        val surahMap = cached ?: run {
            val file = surahFile(slug, surahId)
            if (!file.exists() || file.length() <= 2) return@withContext null
            val parsed = parseSurahJson(file.readText(Charsets.UTF_8))
            synchronized(memoryCache) { memoryCache.put(cacheKey, parsed) }
            parsed
        }
        surahMap[ayahNum]?.trim()?.takeIf { it.isNotEmpty() }
    }

    /**
     * Returns all cached entries for a surah (used for Asbab al-Nuzul where only
     * certain ayahs have revelation context). Returns empty list if not downloaded.
     */
    suspend fun getLocalSurahEntries(slug: String, surahId: Int): List<Pair<Int, String>> = withContext(Dispatchers.IO) {
        val cacheKey = "$slug:$surahId"
        val cached = synchronized(memoryCache) { memoryCache.get(cacheKey) }
        val surahMap = cached ?: run {
            val file = surahFile(slug, surahId)
            if (!file.exists() || file.length() <= 2) return@withContext emptyList()
            val parsed = parseSurahJson(file.readText(Charsets.UTF_8))
            synchronized(memoryCache) { memoryCache.put(cacheKey, parsed) }
            parsed
        }
        surahMap.entries.sortedBy { it.key }.map { it.key to it.value }
    }

    suspend fun getAyahTafsir(slug: String, surahId: Int, ayahNum: Int): String? = withContext(Dispatchers.IO) {
        val cacheKey = "$slug:$surahId"
        val cached = synchronized(memoryCache) { memoryCache.get(cacheKey) }
        val surahMap = cached ?: run {
            val file = downloadSurahTafsir(slug, surahId)
            val parsed = parseSurahJson(file.readText(Charsets.UTF_8))
            synchronized(memoryCache) { memoryCache.put(cacheKey, parsed) }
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

    /**
     * Searches offline downloaded Tafsir & Shaan-e-Nuzul JSON files without touching the network.
     */
    suspend fun searchOffline(query: String, maxResults: Int = 80): List<TafsirSearchResult> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext emptyList()
        val needle = clean.lowercase()
        val root = File(appContext.filesDir, "tafsir")
        if (!root.exists()) return@withContext emptyList()

        val labelBySlug = HashMap<String, String>()
        QuranConstants.VERIFIED_TAFSIRS.forEach { labelBySlug[it.slug] = it.nameBn }
        QuranConstants.VERIFIED_NUZUL_EDITIONS.forEach { labelBySlug.putIfAbsent(it.slug, it.titleBn) }

        val results = ArrayList<TafsirSearchResult>()
        val editionDirs = root.listFiles()?.filter { it.isDirectory }?.sortedBy { it.name } ?: return@withContext emptyList()
        for (dir in editionDirs) {
            if (results.size >= maxResults) break
            val slug = dir.name
            val editionName = labelBySlug[slug] ?: slug
            val surahFiles = dir.listFiles()
                ?.filter { it.isFile && it.name.endsWith(".json") && it.length() > 2 }
                ?.sortedBy { it.nameWithoutExtension.toIntOrNull() ?: 999 }
                ?: continue
            for (file in surahFiles) {
                if (results.size >= maxResults) break
                val surahId = file.nameWithoutExtension.toIntOrNull() ?: continue
                val map = try {
                    parseSurahJson(file.readText(Charsets.UTF_8))
                } catch (_: Exception) {
                    continue
                }
                for ((ayahNum, text) in map.entries.sortedBy { it.key }) {
                    val idx = text.lowercase().indexOf(needle)
                    if (idx >= 0) {
                        val start = (idx - 40).coerceAtLeast(0)
                        val end = (idx + needle.length + 110).coerceAtMost(text.length)
                        val prefix = if (start > 0) "…" else ""
                        val suffix = if (end < text.length) "…" else ""
                        val snippet = prefix + text.substring(start, end).replace('\n', ' ').trim() + suffix
                        results.add(TafsirSearchResult(slug, editionName, surahId, ayahNum, snippet))
                        if (results.size >= maxResults) break
                    }
                }
            }
        }
        results
    }
}
