package com.quran.arabic.bangla.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class PreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("quran", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readAll())
    val state: StateFlow<UserPreferences> = _state.asStateFlow()

    private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    private fun readAll(): UserPreferences {
        val allEntries = prefs.all
        val bookmarks = allEntries.entries
            .filter { (key, value) -> key.startsWith("b") && key.contains(':') && !key.startsWith("bm_") && value == true }
            .map { it.key }
            .toSet()

        val metaMap = HashMap<String, BookmarkMeta>()
        for (key in bookmarks) {
            val suffix = key.removePrefix("b")
            val category = prefs.getString("bm_cat_$suffix", "সাধারণ") ?: "সাধারণ"
            val note = prefs.getString("bm_note_$suffix", "") ?: ""
            if (category != "সাধারণ" || note.isNotEmpty()) {
                metaMap[key] = BookmarkMeta(category = category, note = note)
            }
        }

        val savedThemeId = prefs.getString("themeMode", null)
        val themeMode = if (savedThemeId != null) {
            AppThemeMode.fromId(savedThemeId)
        } else if (prefs.getBoolean("dark", false)) {
            AppThemeMode.DARK
        } else {
            AppThemeMode.LIGHT
        }

        val reciterId = prefs.getString("reciterId", QuranConstants.DEFAULT_RECITER_ID)
            ?.takeIf { id -> QuranConstants.VERIFIED_RECITERS.any { it.id == id } }
            ?: QuranConstants.DEFAULT_RECITER_ID

        val primaryTafsir = prefs.getString("primaryTafsir", QuranConstants.DEFAULT_PRIMARY_TAFSIR)
            ?.takeIf { slug -> QuranConstants.VERIFIED_TAFSIRS.any { it.slug == slug } }
            ?: QuranConstants.DEFAULT_PRIMARY_TAFSIR

        val secondaryTafsir = prefs.getString("secondaryTafsir", QuranConstants.DEFAULT_SECONDARY_TAFSIR)
            ?.takeIf { slug -> QuranConstants.VERIFIED_TAFSIRS.any { it.slug == slug } }
            ?: QuranConstants.DEFAULT_SECONDARY_TAFSIR

        val history = readHistory()
        val today = currentEpochDay()
        val lastDay = prefs.getLong("khatamLastReadDay", 0L)
        val todayAyahs = if (lastDay == today) prefs.getInt("khatamTodayAyahs", 0) else 0
        val streakRaw = prefs.getInt("khatamStreakDays", 0)
        val streak = if (lastDay == today || lastDay == today - 1L) streakRaw else 0

        return UserPreferences(
            setupCompleted = prefs.getBoolean("setupCompleted", false),
            themeMode = themeMode,
            arabicFont = ArabicFontOption.fromId(prefs.getString("arabicFont", null)),
            showBangla = prefs.getBoolean("bn", true),
            showEnglish = prefs.getBoolean("en", false),
            keepScreenOn = prefs.getBoolean("keepScreenOn", false),
            use24HourTime = prefs.getBoolean("use24HourTime", false),
            useBanglaDigits = prefs.getBoolean("useBanglaDigits", true),
            hijriOffsetDays = prefs.getInt("hijriOffsetDays", 0).coerceIn(-2, 2),
            autoPlayBanglaAfterArabic = prefs.getBoolean("autoPlayBanglaAfterArabic", false),
            arabicFontSize = prefs.getInt("arSize", QuranConstants.DEFAULT_ARABIC_SIZE)
                .coerceIn(QuranConstants.MIN_ARABIC_SIZE, QuranConstants.MAX_ARABIC_SIZE),
            textFontSize = prefs.getInt("textSize", QuranConstants.DEFAULT_TEXT_SIZE)
                .coerceIn(QuranConstants.MIN_TEXT_SIZE, QuranConstants.MAX_TEXT_SIZE),
            lastSurah = prefs.getInt("lastSurah", 0),
            lastAyah = prefs.getInt("lastAyah", 1),
            reciterId = reciterId,
            audioMode = AudioMode.fromId(prefs.getString("audioMode", null)),
            repeatCount = prefs.getInt("repeatCount", 1).takeIf { it in QuranConstants.REPEAT_OPTIONS } ?: 1,
            playbackSpeed = prefs.getFloat("playbackSpeed", 1.0f).takeIf { it in QuranConstants.SPEED_OPTIONS } ?: 1.0f,
            singleAyahMode = prefs.getBoolean("singleAyahMode", false),
            sleepTimer = SleepTimerOption.fromId(prefs.getString("sleepTimer", null)),
            primaryTafsirSlug = primaryTafsir,
            secondaryTafsirSlug = secondaryTafsir,
            tafsirDisplayMode = TafsirDisplayMode.fromId(prefs.getString("tafsirDisplayMode", null)),
            bookmarks = bookmarks,
            bookmarkMeta = metaMap,
            readingHistory = history,
            khatamGoalDays = prefs.getInt("khatamGoalDays", 30).coerceIn(1, 365),
            khatamStartEpochDay = prefs.getLong("khatamStartEpochDay", 0L),
            khatamTotalAyahsRead = prefs.getInt("khatamTotalAyahsRead", 0).coerceIn(0, 6236),
            khatamTodayAyahs = todayAyahs,
            khatamLastReadDay = lastDay,
            khatamStreakDays = streak,
            tasbihDhikrIndex = prefs.getInt("tasbihDhikrIndex", 0).coerceIn(0, IslamicData.TASBIH_PRESETS.lastIndex),
            tasbihCustomDhikr = prefs.getString("tasbihCustomDhikr", "") ?: "",
            tasbihCount = prefs.getInt("tasbihCount", 0).coerceAtLeast(0),
            tasbihTarget = prefs.getInt("tasbihTarget", 33).coerceAtLeast(0),
            tasbihLifetimeTotal = prefs.getInt("tasbihLifetimeTotal", 0).coerceAtLeast(0),
            prayerCityId = prefs.getString("prayerCityId", "dhaka") ?: "dhaka",
            prayerLat = java.lang.Double.longBitsToDouble(
                prefs.getLong("prayerLatBits", java.lang.Double.doubleToRawLongBits(23.8103))
            ),
            prayerLon = java.lang.Double.longBitsToDouble(
                prefs.getLong("prayerLonBits", java.lang.Double.doubleToRawLongBits(90.4125))
            ),
            prayerCityLabel = prefs.getString("prayerCityLabel", "ঢাকা") ?: "ঢাকা",
            prayerMethodId = prefs.getString("prayerMethodId", "karachi") ?: "karachi",
            prayerAsrHanafi = prefs.getBoolean("prayerAsrHanafi", true),
            enabledPrayerAlerts = prefs.getStringSet("enabledPrayerAlerts", emptySet())?.toSet() ?: emptySet(),
            dailyAyahNotificationEnabled = prefs.getBoolean("dailyAyahNotificationEnabled", false),
            ramadanFastedDays = prefs.getStringSet("ramadanFastedDays", emptySet())
                ?.mapNotNull { it.toIntOrNull() }
                ?.filter { it in 1..30 }
                ?.toSet() ?: emptySet(),
            dailyAmalDoneIds = run {
                val todayKey = currentDateKey()
                val savedKey = prefs.getString("dailyAmalDateKey", "") ?: ""
                if (savedKey == todayKey) {
                    prefs.getStringSet("dailyAmalDoneIds", emptySet())?.toSet() ?: emptySet()
                } else {
                    emptySet()
                }
            },
            dailyAmalDateKey = currentDateKey(),
            continuousSurahPlaylist = prefs.getBoolean("continuousSurahPlaylist", false),
            swipeToChangeSurah = prefs.getBoolean("swipeToChangeSurah", true),
            searchHistory = readSearchHistory()
        )
    }

    private fun currentDateKey(): String {
        val cal = java.util.Calendar.getInstance()
        return "${cal.get(java.util.Calendar.YEAR)}_${cal.get(java.util.Calendar.DAY_OF_YEAR)}"
    }

    private fun readSearchHistory(): List<String> {
        val raw = prefs.getString("searchHistoryJson", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val q = arr.optString(i, "").trim()
                    if (q.isNotEmpty()) add(q)
                }
            }.take(5)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistSearchHistory(list: List<String>) {
        val arr = JSONArray()
        list.take(5).forEach { arr.put(it) }
        prefs.edit().putString("searchHistoryJson", arr.toString()).apply()
    }

    private fun readHistory(): List<HistoryEntry> {
        val raw = prefs.getString("readingHistoryJson", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<HistoryEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val s = obj.optInt("surah", 0)
                val a = obj.optInt("ayah", 1)
                if (s in 1..114) list.add(HistoryEntry(s, a, obj.optLong("ts", 0L)))
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistHistory(list: List<HistoryEntry>) {
        val arr = JSONArray()
        for (h in list) {
            arr.put(JSONObject().apply {
                put("surah", h.surah)
                put("ayah", h.ayah)
                put("ts", h.timestampMs)
            })
        }
        prefs.edit().putString("readingHistoryJson", arr.toString()).apply()
    }

    fun setSetupCompleted(done: Boolean) {
        prefs.edit().putBoolean("setupCompleted", done).apply()
        _state.value = _state.value.copy(setupCompleted = done)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString("themeMode", mode.id).putBoolean("dark", mode.isDark).apply()
        _state.value = _state.value.copy(themeMode = mode)
    }

    fun setArabicFont(font: ArabicFontOption) {
        prefs.edit().putString("arabicFont", font.id).apply()
        _state.value = _state.value.copy(arabicFont = font)
    }

    fun setShowBangla(enabled: Boolean) {
        prefs.edit().putBoolean("bn", enabled).apply()
        _state.value = _state.value.copy(showBangla = enabled)
    }

    fun setShowEnglish(enabled: Boolean) {
        prefs.edit().putBoolean("en", enabled).apply()
        _state.value = _state.value.copy(showEnglish = enabled)
    }

    fun setKeepScreenOn(enabled: Boolean) {
        prefs.edit().putBoolean("keepScreenOn", enabled).apply()
        _state.value = _state.value.copy(keepScreenOn = enabled)
    }

    fun setUse24HourTime(enabled: Boolean) {
        prefs.edit().putBoolean("use24HourTime", enabled).apply()
        _state.value = _state.value.copy(use24HourTime = enabled)
    }

    fun setUseBanglaDigits(enabled: Boolean) {
        prefs.edit().putBoolean("useBanglaDigits", enabled).apply()
        _state.value = _state.value.copy(useBanglaDigits = enabled)
    }

    fun setHijriOffsetDays(offset: Int) {
        val clamped = offset.coerceIn(-2, 2)
        prefs.edit().putInt("hijriOffsetDays", clamped).apply()
        _state.value = _state.value.copy(hijriOffsetDays = clamped)
    }

    fun setAutoPlayBanglaAfterArabic(enabled: Boolean) {
        prefs.edit().putBoolean("autoPlayBanglaAfterArabic", enabled).apply()
        _state.value = _state.value.copy(autoPlayBanglaAfterArabic = enabled)
    }

    fun setArabicFontSize(size: Int) {
        val clamped = size.coerceIn(QuranConstants.MIN_ARABIC_SIZE, QuranConstants.MAX_ARABIC_SIZE)
        prefs.edit().putInt("arSize", clamped).apply()
        _state.value = _state.value.copy(arabicFontSize = clamped)
    }

    fun setTextFontSize(size: Int) {
        val clamped = size.coerceIn(QuranConstants.MIN_TEXT_SIZE, QuranConstants.MAX_TEXT_SIZE)
        prefs.edit().putInt("textSize", clamped).apply()
        _state.value = _state.value.copy(textFontSize = clamped)
    }

    fun setReciterId(reciterId: String) {
        prefs.edit().putString("reciterId", reciterId).apply()
        _state.value = _state.value.copy(reciterId = reciterId)
    }

    fun setAudioMode(mode: AudioMode) {
        prefs.edit().putString("audioMode", mode.id).apply()
        _state.value = _state.value.copy(audioMode = mode)
    }

    fun setRepeatCount(count: Int) {
        prefs.edit().putInt("repeatCount", count).apply()
        _state.value = _state.value.copy(repeatCount = count)
    }

    fun setPlaybackSpeed(speed: Float) {
        prefs.edit().putFloat("playbackSpeed", speed).apply()
        _state.value = _state.value.copy(playbackSpeed = speed)
    }

    fun setSingleAyahMode(singleOnly: Boolean) {
        prefs.edit().putBoolean("singleAyahMode", singleOnly).apply()
        _state.value = _state.value.copy(singleAyahMode = singleOnly)
    }

    fun setSleepTimer(option: SleepTimerOption) {
        prefs.edit().putString("sleepTimer", option.id).apply()
        _state.value = _state.value.copy(sleepTimer = option)
    }

    fun setPrimaryTafsir(slug: String) {
        prefs.edit().putString("primaryTafsir", slug).apply()
        _state.value = _state.value.copy(primaryTafsirSlug = slug)
    }

    fun setSecondaryTafsir(slug: String) {
        prefs.edit().putString("secondaryTafsir", slug).apply()
        _state.value = _state.value.copy(secondaryTafsirSlug = slug)
    }

    fun setTafsirDisplayMode(mode: TafsirDisplayMode) {
        prefs.edit().putString("tafsirDisplayMode", mode.id).apply()
        _state.value = _state.value.copy(tafsirDisplayMode = mode)
    }

    fun saveLastRead(surah: Int, ayah: Int) {
        val safeAyah = ayah.coerceAtLeast(1)
        val now = System.currentTimeMillis()
        val updatedHistory = (listOf(HistoryEntry(surah, safeAyah, now)) +
            _state.value.readingHistory.filterNot { it.surah == surah })
            .take(12)
        prefs.edit()
            .putInt("lastSurah", surah)
            .putInt("lastAyah", safeAyah)
            .apply()
        persistHistory(updatedHistory)
        _state.value = _state.value.copy(
            lastSurah = surah,
            lastAyah = safeAyah,
            readingHistory = updatedHistory
        )
    }

    fun restoreReadingHistory(entries: List<HistoryEntry>) {
        val trimmed = entries.take(12)
        persistHistory(trimmed)
        _state.value = _state.value.copy(readingHistory = trimmed)
    }

    fun clearReadingHistory() {
        prefs.edit().remove("readingHistoryJson").apply()
        _state.value = _state.value.copy(readingHistory = emptyList())
    }

    // ---- Khatam Planner ----
    fun setKhatamGoalDays(days: Int) {
        val clamped = days.coerceIn(1, 365)
        val startDay = if (_state.value.khatamStartEpochDay == 0L) currentEpochDay() else _state.value.khatamStartEpochDay
        prefs.edit()
            .putInt("khatamGoalDays", clamped)
            .putLong("khatamStartEpochDay", startDay)
            .apply()
        _state.value = _state.value.copy(khatamGoalDays = clamped, khatamStartEpochDay = startDay)
    }

    fun logKhatamAyahs(deltaAyahs: Int) {
        val today = currentEpochDay()
        val cur = _state.value
        val newToday = ((if (cur.khatamLastReadDay == today) cur.khatamTodayAyahs else 0) + deltaAyahs).coerceAtLeast(0)
        val newTotal = (cur.khatamTotalAyahsRead + deltaAyahs).coerceIn(0, 6236)
        val newStreak = when {
            deltaAyahs <= 0 -> cur.khatamStreakDays
            cur.khatamLastReadDay == today -> cur.khatamStreakDays.coerceAtLeast(1)
            cur.khatamLastReadDay == today - 1L -> cur.khatamStreakDays + 1
            else -> 1
        }
        val startDay = if (cur.khatamStartEpochDay == 0L) today else cur.khatamStartEpochDay
        prefs.edit()
            .putLong("khatamStartEpochDay", startDay)
            .putLong("khatamLastReadDay", today)
            .putInt("khatamTodayAyahs", newToday)
            .putInt("khatamTotalAyahsRead", newTotal)
            .putInt("khatamStreakDays", newStreak)
            .apply()
        _state.value = cur.copy(
            khatamStartEpochDay = startDay,
            khatamLastReadDay = today,
            khatamTodayAyahs = newToday,
            khatamTotalAyahsRead = newTotal,
            khatamStreakDays = newStreak
        )
    }

    fun resetKhatam() {
        val today = currentEpochDay()
        prefs.edit()
            .putLong("khatamStartEpochDay", today)
            .putLong("khatamLastReadDay", 0L)
            .putInt("khatamTodayAyahs", 0)
            .putInt("khatamTotalAyahsRead", 0)
            .putInt("khatamStreakDays", 0)
            .apply()
        _state.value = _state.value.copy(
            khatamStartEpochDay = today,
            khatamLastReadDay = 0L,
            khatamTodayAyahs = 0,
            khatamTotalAyahsRead = 0,
            khatamStreakDays = 0
        )
    }

    fun restoreKhatam(goalDays: Int, startEpochDay: Long, totalRead: Int, streak: Int) {
        prefs.edit()
            .putInt("khatamGoalDays", goalDays.coerceIn(1, 365))
            .putLong("khatamStartEpochDay", startEpochDay)
            .putInt("khatamTotalAyahsRead", totalRead.coerceIn(0, 6236))
            .putInt("khatamStreakDays", streak.coerceAtLeast(0))
            .apply()
        _state.value = _state.value.copy(
            khatamGoalDays = goalDays.coerceIn(1, 365),
            khatamStartEpochDay = startEpochDay,
            khatamTotalAyahsRead = totalRead.coerceIn(0, 6236),
            khatamStreakDays = streak.coerceAtLeast(0)
        )
    }

    // ---- Tasbih ----
    fun incrementTasbih() {
        val cur = _state.value
        val nextCount = cur.tasbihCount + 1
        val nextLife = cur.tasbihLifetimeTotal + 1
        prefs.edit()
            .putInt("tasbihCount", nextCount)
            .putInt("tasbihLifetimeTotal", nextLife)
            .apply()
        _state.value = cur.copy(tasbihCount = nextCount, tasbihLifetimeTotal = nextLife)
    }

    fun resetTasbihCount() {
        prefs.edit().putInt("tasbihCount", 0).apply()
        _state.value = _state.value.copy(tasbihCount = 0)
    }

    fun setTasbihDhikr(index: Int, customLabel: String = _state.value.tasbihCustomDhikr) {
        val safeIdx = index.coerceIn(0, IslamicData.TASBIH_PRESETS.lastIndex)
        prefs.edit()
            .putInt("tasbihDhikrIndex", safeIdx)
            .putString("tasbihCustomDhikr", customLabel.trim())
            .apply()
        _state.value = _state.value.copy(tasbihDhikrIndex = safeIdx, tasbihCustomDhikr = customLabel.trim())
    }

    fun setTasbihTarget(target: Int) {
        prefs.edit().putInt("tasbihTarget", target.coerceAtLeast(0)).apply()
        _state.value = _state.value.copy(tasbihTarget = target.coerceAtLeast(0))
    }

    fun restoreTasbih(dhikrIndex: Int, customDhikr: String, count: Int, target: Int, lifetime: Int) {
        prefs.edit()
            .putInt("tasbihDhikrIndex", dhikrIndex.coerceIn(0, IslamicData.TASBIH_PRESETS.lastIndex))
            .putString("tasbihCustomDhikr", customDhikr)
            .putInt("tasbihCount", count.coerceAtLeast(0))
            .putInt("tasbihTarget", target.coerceAtLeast(0))
            .putInt("tasbihLifetimeTotal", lifetime.coerceAtLeast(0))
            .apply()
        _state.value = _state.value.copy(
            tasbihDhikrIndex = dhikrIndex.coerceIn(0, IslamicData.TASBIH_PRESETS.lastIndex),
            tasbihCustomDhikr = customDhikr,
            tasbihCount = count.coerceAtLeast(0),
            tasbihTarget = target.coerceAtLeast(0),
            tasbihLifetimeTotal = lifetime.coerceAtLeast(0)
        )
    }

    // ---- Prayer Location & Method ----
    fun setPrayerLocation(cityId: String, label: String, lat: Double, lon: Double) {
        prefs.edit()
            .putString("prayerCityId", cityId)
            .putString("prayerCityLabel", label)
            .putLong("prayerLatBits", java.lang.Double.doubleToRawLongBits(lat))
            .putLong("prayerLonBits", java.lang.Double.doubleToRawLongBits(lon))
            .apply()
        _state.value = _state.value.copy(
            prayerCityId = cityId,
            prayerCityLabel = label,
            prayerLat = lat,
            prayerLon = lon
        )
    }

    fun setPrayerMethod(methodId: String) {
        prefs.edit().putString("prayerMethodId", methodId).apply()
        _state.value = _state.value.copy(prayerMethodId = methodId)
    }

    fun setPrayerAsrHanafi(hanafi: Boolean) {
        prefs.edit().putBoolean("prayerAsrHanafi", hanafi).apply()
        _state.value = _state.value.copy(prayerAsrHanafi = hanafi)
    }

    fun toggleBookmark(surah: Int, ayah: Int) {
        val key = QuranText.bookmarkKey(surah, ayah)
        val currentlyBookmarked = key in _state.value.bookmarks
        val next = !currentlyBookmarked
        val editor = prefs.edit().putBoolean(key, next)
        val updatedMeta = if (next) {
            _state.value.bookmarkMeta
        } else {
            val suffix = key.removePrefix("b")
            editor.remove("bm_cat_$suffix").remove("bm_note_$suffix")
            _state.value.bookmarkMeta - key
        }
        editor.apply()
        val updated = if (next) _state.value.bookmarks + key else _state.value.bookmarks - key
        _state.value = _state.value.copy(bookmarks = updated, bookmarkMeta = updatedMeta)
    }

    fun saveBookmarkMeta(surah: Int, ayah: Int, category: String, note: String) {
        val key = QuranText.bookmarkKey(surah, ayah)
        val suffix = key.removePrefix("b")
        val cleanNote = note.trim()
        prefs.edit()
            .putBoolean(key, true)
            .putString("bm_cat_$suffix", category)
            .putString("bm_note_$suffix", cleanNote)
            .apply()
        val updatedBookmarks = _state.value.bookmarks + key
        val updatedMeta = _state.value.bookmarkMeta + (key to BookmarkMeta(category, cleanNote))
        _state.value = _state.value.copy(bookmarks = updatedBookmarks, bookmarkMeta = updatedMeta)
    }

    // ---- Prayer Alerts ----
    fun togglePrayerAlert(alertId: String) {
        val current = _state.value.enabledPrayerAlerts
        val updated = if (alertId in current) current - alertId else current + alertId
        prefs.edit().putStringSet("enabledPrayerAlerts", updated).apply()
        _state.value = _state.value.copy(enabledPrayerAlerts = updated)
    }

    fun setDailyAyahNotificationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("dailyAyahNotificationEnabled", enabled).apply()
        _state.value = _state.value.copy(dailyAyahNotificationEnabled = enabled)
    }

    // ---- Ramadan Fasting Checklist ----
    fun toggleRamadanDay(day: Int) {
        if (day !in 1..30) return
        val current = _state.value.ramadanFastedDays
        val updated = if (day in current) current - day else current + day
        prefs.edit().putStringSet("ramadanFastedDays", updated.map { it.toString() }.toSet()).apply()
        _state.value = _state.value.copy(ramadanFastedDays = updated)
    }

    fun resetRamadanDays() {
        prefs.edit().putStringSet("ramadanFastedDays", emptySet()).apply()
        _state.value = _state.value.copy(ramadanFastedDays = emptySet())
    }

    // ---- Daily Amal Checklist (auto-resets on a new calendar day) ----
    fun toggleDailyAmal(id: String) {
        val todayKey = currentDateKey()
        val current = if (_state.value.dailyAmalDateKey == todayKey) _state.value.dailyAmalDoneIds else emptySet()
        val updated = if (id in current) current - id else current + id
        prefs.edit()
            .putString("dailyAmalDateKey", todayKey)
            .putStringSet("dailyAmalDoneIds", updated)
            .apply()
        _state.value = _state.value.copy(dailyAmalDoneIds = updated, dailyAmalDateKey = todayKey)
    }

    fun resetDailyAmal() {
        val todayKey = currentDateKey()
        prefs.edit()
            .putString("dailyAmalDateKey", todayKey)
            .putStringSet("dailyAmalDoneIds", emptySet())
            .apply()
        _state.value = _state.value.copy(dailyAmalDoneIds = emptySet(), dailyAmalDateKey = todayKey)
    }

    // ---- Playlist, Swipe & Search History ----
    fun setContinuousSurahPlaylist(enabled: Boolean) {
        prefs.edit().putBoolean("continuousSurahPlaylist", enabled).apply()
        _state.value = _state.value.copy(continuousSurahPlaylist = enabled)
    }

    fun setSwipeToChangeSurah(enabled: Boolean) {
        prefs.edit().putBoolean("swipeToChangeSurah", enabled).apply()
        _state.value = _state.value.copy(swipeToChangeSurah = enabled)
    }

    fun addSearchHistory(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        val updated = (listOf(clean) + _state.value.searchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(5)
        persistSearchHistory(updated)
        _state.value = _state.value.copy(searchHistory = updated)
    }

    fun clearSearchHistory() {
        prefs.edit().remove("searchHistoryJson").apply()
        _state.value = _state.value.copy(searchHistory = emptyList())
    }
}
