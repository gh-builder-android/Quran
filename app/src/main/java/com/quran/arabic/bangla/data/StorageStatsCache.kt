package com.quran.arabic.bangla.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight persistent index of downloaded audio & tafsir stats.
 * Eliminates expensive filesystem walkTopDown() scans across 37,000+ MP3 files,
 * keeping storage panels and screens instant even when everything is downloaded.
 */
class StorageStatsCache(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("storage_stats_cache", Context.MODE_PRIVATE)

    @Synchronized
    fun isInitializedFor(reciterId: String): Boolean =
        prefs.getBoolean("init_$reciterId", false)

    @Synchronized
    fun isTafsirInitialized(): Boolean =
        prefs.getBoolean("init_tafsir", false)

    @Synchronized
    fun getTotalAudioBytes(): Long = prefs.getLong("total_audio_bytes", 0L)

    @Synchronized
    fun getTotalTafsirBytes(): Long = prefs.getLong("total_tafsir_bytes", 0L)

    @Synchronized
    fun getArabicCounts(reciterId: String): Map<Int, Int> {
        val raw = prefs.getString("ar_counts_$reciterId", null) ?: return emptyMap()
        return parseIntMap(raw)
    }

    @Synchronized
    fun getBanglaSurahs(): Set<Int> {
        val raw = prefs.getString("bn_surahs", null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.getInt(i))
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    @Synchronized
    fun getTafsirCounts(): Map<String, Int> {
        val raw = prefs.getString("tafsir_counts", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k ->
                    val v = obj.optInt(k, 0)
                    if (v > 0) put(k, v)
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    @Synchronized
    fun saveFullAudioSnapshot(
        reciterId: String,
        arabicCounts: Map<Int, Int>,
        banglaSurahs: Set<Int>,
        totalAudioBytes: Long
    ) {
        prefs.edit()
            .putBoolean("init_$reciterId", true)
            .putString("ar_counts_$reciterId", encodeIntMap(arabicCounts))
            .putString("bn_surahs", JSONArray(banglaSurahs.toList()).toString())
            .putLong("total_audio_bytes", totalAudioBytes.coerceAtLeast(0L))
            .apply()
    }

    @Synchronized
    fun saveFullTafsirSnapshot(tafsirCounts: Map<String, Int>, totalTafsirBytes: Long) {
        val obj = JSONObject()
        tafsirCounts.forEach { (k, v) -> if (v > 0) obj.put(k, v) }
        prefs.edit()
            .putBoolean("init_tafsir", true)
            .putString("tafsir_counts", obj.toString())
            .putLong("total_tafsir_bytes", totalTafsirBytes.coerceAtLeast(0L))
            .apply()
    }

    @Synchronized
    fun recordArabicSurah(reciterId: String, surahId: Int, ayahCount: Int, addedBytes: Long) {
        val map = getArabicCounts(reciterId).toMutableMap()
        map[surahId] = ayahCount
        prefs.edit()
            .putString("ar_counts_$reciterId", encodeIntMap(map))
            .putLong("total_audio_bytes", (getTotalAudioBytes() + addedBytes).coerceAtLeast(0L))
            .apply()
    }

    @Synchronized
    fun recordBanglaSurah(surahId: Int, addedBytes: Long) {
        val set = getBanglaSurahs().toMutableSet()
        set.add(surahId)
        prefs.edit()
            .putString("bn_surahs", JSONArray(set.toList()).toString())
            .putLong("total_audio_bytes", (getTotalAudioBytes() + addedBytes).coerceAtLeast(0L))
            .apply()
    }

    @Synchronized
    fun recordTafsirEdition(slug: String, count: Int, addedBytes: Long) {
        val map = getTafsirCounts().toMutableMap()
        if (count > 0) map[slug] = count else map.remove(slug)
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit()
            .putString("tafsir_counts", obj.toString())
            .putLong("total_tafsir_bytes", (getTotalTafsirBytes() + addedBytes).coerceAtLeast(0L))
            .apply()
    }

    @Synchronized
    fun invalidateAudio() {
        val editor = prefs.edit()
        prefs.all.keys.filter { it.startsWith("init_") && it != "init_tafsir" }.forEach {
            editor.remove(it)
        }
        editor.apply()
    }

    @Synchronized
    fun invalidateTafsir() {
        prefs.edit().putBoolean("init_tafsir", false).apply()
    }

    private fun encodeIntMap(map: Map<Int, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> if (v > 0) obj.put(k.toString(), v) }
        return obj.toString()
    }

    private fun parseIntMap(raw: String): Map<Int, Int> {
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k ->
                    val id = k.toIntOrNull()
                    val v = obj.optInt(k, 0)
                    if (id != null && v > 0) put(id, v)
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
