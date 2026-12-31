package com.quran.arabic.bangla.data

import android.content.Context
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Lightweight local SharedPreferences store for the newer Islamic features:
 * - Hifz memorized ayah keys ("s:a")
 * - Masnoon dua favorites ("dua_id")
 * - Daily reading ayah counts (for 7-day insights chart & longest streak)
 * - Jumma checklist state (auto-resets each new Friday week)
 */
class QuranFeaturesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- Hifz / Memorization ---
    fun getMemorizedKeys(): Set<String> =
        prefs.getStringSet(KEY_MEMORIZED_AYAHS, emptySet())?.toSet() ?: emptySet()

    fun toggleMemorized(surahId: Int, ayahNum: Int): Set<String> {
        val key = "$surahId:$ayahNum"
        val updated = getMemorizedKeys().toMutableSet()
        if (!updated.add(key)) updated.remove(key)
        prefs.edit().putStringSet(KEY_MEMORIZED_AYAHS, updated).apply()
        return updated
    }

    fun setRangeMemorized(surahId: Int, startAyah: Int, endAyah: Int, memorized: Boolean): Set<String> {
        val updated = getMemorizedKeys().toMutableSet()
        for (a in startAyah..endAyah) {
            val key = "$surahId:$a"
            if (memorized) updated.add(key) else updated.remove(key)
        }
        prefs.edit().putStringSet(KEY_MEMORIZED_AYAHS, updated).apply()
        return updated
    }

    // --- Masnoon Dua Favorites ---
    fun getFavoriteDuaIds(): Set<String> =
        prefs.getStringSet(KEY_FAVORITE_DUAS, emptySet())?.toSet() ?: emptySet()

    fun toggleFavoriteDua(duaId: String): Set<String> {
        val updated = getFavoriteDuaIds().toMutableSet()
        if (!updated.add(duaId)) updated.remove(duaId)
        prefs.edit().putStringSet(KEY_FAVORITE_DUAS, updated).apply()
        return updated
    }

    // --- Jumma Checklist (auto-resets each Friday week) ---
    fun currentFridayWeekKey(): String {
        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1 ... Fri=6 ... Sat=7
        val daysSinceFriday = (dow - Calendar.FRIDAY + 7) % 7
        cal.add(Calendar.DAY_OF_YEAR, -daysSinceFriday)
        return dayKey(cal.time)
    }

    fun getJummaDoneIds(): Set<String> {
        val weekKey = currentFridayWeekKey()
        val savedWeek = prefs.getString(KEY_JUMMA_WEEK, "")
        if (savedWeek != weekKey) {
            prefs.edit()
                .putString(KEY_JUMMA_WEEK, weekKey)
                .putStringSet(KEY_JUMMA_DONE, emptySet())
                .apply()
            return emptySet()
        }
        return prefs.getStringSet(KEY_JUMMA_DONE, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleJummaItem(id: String): Set<String> {
        val weekKey = currentFridayWeekKey()
        val updated = getJummaDoneIds().toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        prefs.edit()
            .putString(KEY_JUMMA_WEEK, weekKey)
            .putStringSet(KEY_JUMMA_DONE, updated)
            .apply()
        return updated
    }

    fun resetJummaChecklist(): Set<String> {
        prefs.edit()
            .putString(KEY_JUMMA_WEEK, currentFridayWeekKey())
            .putStringSet(KEY_JUMMA_DONE, emptySet())
            .apply()
        return emptySet()
    }

    // --- Reading Insights & Weekly Streak ---
    fun syncTodayAyahCount(todayAyahs: Int, currentStreak: Int) {
        if (todayAyahs < 0) return
        val today = dayKey(Date())
        val map = loadDailyMap().toMutableMap()
        val prev = map[today] ?: 0
        if (todayAyahs > prev) {
            map[today] = todayAyahs
            saveDailyMap(map)
        }
        val longest = prefs.getInt(KEY_LONGEST_STREAK, 0)
        if (currentStreak > longest) {
            prefs.edit().putInt(KEY_LONGEST_STREAK, currentStreak).apply()
        }
    }

    fun getLongestStreak(currentStreak: Int): Int {
        val stored = prefs.getInt(KEY_LONGEST_STREAK, 0)
        return maxOf(stored, currentStreak)
    }

    /** Returns last 7 days oldest -> newest as (shortLabelBn, dayKey, count). */
    fun getLast7DaysStats(todayOverrideAyahs: Int = 0): List<DailyReadingPoint> {
        val map = loadDailyMap()
        val todayKey = dayKey(Date())
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        val result = ArrayList<DailyReadingPoint>(7)
        for (i in 0 until 7) {
            val key = dayKey(cal.time)
            val saved = map[key] ?: 0
            val count = if (key == todayKey) maxOf(saved, todayOverrideAyahs) else saved
            result.add(
                DailyReadingPoint(
                    dayKey = key,
                    dayLabelBn = shortDayBn(cal.get(Calendar.DAY_OF_WEEK)),
                    ayahs = count,
                    isToday = key == todayKey
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    private fun loadDailyMap(): Map<String, Int> {
        val raw = prefs.getString(KEY_DAILY_MAP, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val out = LinkedHashMap<String, Int>()
            val iter = obj.keys()
            while (iter.hasNext()) {
                val k = iter.next()
                out[k] = obj.optInt(k, 0)
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveDailyMap(map: Map<String, Int>) {
        // Retain only most recent 35 days to keep preferences tiny
        val sortedKeys = map.keys.sorted().takeLast(35)
        val obj = JSONObject()
        for (k in sortedKeys) {
            obj.put(k, map[k] ?: 0)
        }
        prefs.edit().putString(KEY_DAILY_MAP, obj.toString()).apply()
    }

    private fun dayKey(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    private fun shortDayBn(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "শনি"
        Calendar.SUNDAY -> "রবি"
        Calendar.MONDAY -> "সোম"
        Calendar.TUESDAY -> "মঙ্গল"
        Calendar.WEDNESDAY -> "বুধ"
        Calendar.THURSDAY -> "বৃহ"
        Calendar.FRIDAY -> "শুক্র"
        else -> ""
    }

    companion object {
        private const val PREFS_NAME = "quran_features_store"
        private const val KEY_MEMORIZED_AYAHS = "hifz_memorized_ayahs"
        private const val KEY_FAVORITE_DUAS = "masnoon_favorite_duas"
        private const val KEY_JUMMA_WEEK = "jumma_week_key"
        private const val KEY_JUMMA_DONE = "jumma_done_ids"
        private const val KEY_DAILY_MAP = "daily_reading_map"
        private const val KEY_LONGEST_STREAK = "longest_streak_days"
    }
}

data class DailyReadingPoint(
    val dayKey: String,
    val dayLabelBn: String,
    val ayahs: Int,
    val isToday: Boolean
)
