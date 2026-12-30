package com.quran.arabic.bangla.data

import android.content.Context
import android.net.Uri
import com.quran.arabic.bangla.alarm.AlarmSoundType
import com.quran.arabic.bangla.alarm.QuranReminder
import com.quran.arabic.bangla.alarm.ReminderScheduler
import com.quran.arabic.bangla.alarm.ReminderStore
import com.quran.arabic.bangla.notifications.InboxNotification
import com.quran.arabic.bangla.notifications.NotificationStoreHolder
import com.quran.arabic.bangla.widget.WidgetConfigStore
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    fun exportToUri(context: Context, uri: Uri, prefsStore: PreferencesStore): Result<String> = runCatching {
        val prefs = prefsStore.state.value
        val reminders = ReminderStore(context).getAll()
        val widgetConfig = WidgetConfigStore(context).load()

        val root = JSONObject().apply {
            put("app", "Quran Arabic Bangla")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())

            put("preferences", JSONObject().apply {
                put("themeMode", prefs.themeMode.id)
                put("arabicFont", prefs.arabicFont.id)
                put("showBangla", prefs.showBangla)
                put("showEnglish", prefs.showEnglish)
                put("keepScreenOn", prefs.keepScreenOn)
                put("use24HourTime", prefs.use24HourTime)
                put("useBanglaDigits", prefs.useBanglaDigits)
                put("hijriOffsetDays", prefs.hijriOffsetDays)
                put("autoPlayBanglaAfterArabic", prefs.autoPlayBanglaAfterArabic)
                put("arabicFontSize", prefs.arabicFontSize)
                put("textFontSize", prefs.textFontSize)
                put("lastSurah", prefs.lastSurah)
                put("lastAyah", prefs.lastAyah)
                put("reciterId", prefs.reciterId)
                put("primaryTafsirSlug", prefs.primaryTafsirSlug)
                put("secondaryTafsirSlug", prefs.secondaryTafsirSlug)
                put("khatamGoalDays", prefs.khatamGoalDays)
                put("khatamStartEpochDay", prefs.khatamStartEpochDay)
                put("khatamTotalAyahsRead", prefs.khatamTotalAyahsRead)
                put("khatamStreakDays", prefs.khatamStreakDays)
                put("tasbihDhikrIndex", prefs.tasbihDhikrIndex)
                put("tasbihCustomDhikr", prefs.tasbihCustomDhikr)
                put("tasbihCount", prefs.tasbihCount)
                put("tasbihTarget", prefs.tasbihTarget)
                put("tasbihLifetimeTotal", prefs.tasbihLifetimeTotal)
                put("prayerCityId", prefs.prayerCityId)
                put("prayerLat", prefs.prayerLat)
                put("prayerLon", prefs.prayerLon)
                put("prayerCityLabel", prefs.prayerCityLabel)
                put("prayerMethodId", prefs.prayerMethodId)
                put("prayerAsrHanafi", prefs.prayerAsrHanafi)
            })

            val bmArr = JSONArray()
            prefs.bookmarks.forEach { key ->
                val meta = prefs.bookmarkMeta[key]
                bmArr.put(JSONObject().apply {
                    put("key", key)
                    put("category", meta?.category ?: "সাধারণ")
                    put("note", meta?.note ?: "")
                })
            }
            put("bookmarks", bmArr)

            val histArr = JSONArray()
            prefs.readingHistory.forEach { h ->
                histArr.put(JSONObject().apply {
                    put("surah", h.surah)
                    put("ayah", h.ayah)
                    put("ts", h.timestampMs)
                })
            }
            put("history", histArr)

            val remArr = JSONArray()
            reminders.forEach { r ->
                remArr.put(JSONObject().apply {
                    put("id", r.id)
                    put("label", r.label)
                    put("hour", r.hour)
                    put("minute", r.minute)
                    put("enabled", r.enabled)
                    put("soundType", r.soundType.id)
                    put("soundSurah", r.soundSurah)
                    put("soundAyah", r.soundAyah)
                    put("openSurahId", r.openSurahId)
                    put("days", JSONArray().apply { r.daysOfWeek.forEach { put(it) } })
                })
            }
            put("reminders", remArr)

            put("widget", widgetConfig.toJson())

            val notifArr = JSONArray()
            NotificationStoreHolder.get(context).items.value.take(100).forEach { n ->
                notifArr.put(n.toJson())
            }
            put("notifications", notifArr)
        }

        val stream = context.contentResolver.openOutputStream(uri)
            ?: error("ফাইল লেখা যায়নি")
        stream.bufferedWriter(Charsets.UTF_8).use { it.write(root.toString(2)) }
        "ব্যাকআপ সফলভাবে সংরক্ষিত হয়েছে"
    }

    fun importFromUri(context: Context, uri: Uri, prefsStore: PreferencesStore): Result<String> = runCatching {
        val stream = context.contentResolver.openInputStream(uri)
            ?: error("ফাইল পড়া যায়নি")
        val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(text)

        root.optJSONObject("preferences")?.let { p ->
            if (p.has("themeMode")) prefsStore.setThemeMode(AppThemeMode.fromId(p.optString("themeMode")))
            if (p.has("arabicFont")) prefsStore.setArabicFont(ArabicFontOption.fromId(p.optString("arabicFont")))
            if (p.has("showBangla")) prefsStore.setShowBangla(p.optBoolean("showBangla", true))
            if (p.has("showEnglish")) prefsStore.setShowEnglish(p.optBoolean("showEnglish", false))
            if (p.has("keepScreenOn")) prefsStore.setKeepScreenOn(p.optBoolean("keepScreenOn", false))
            if (p.has("use24HourTime")) prefsStore.setUse24HourTime(p.optBoolean("use24HourTime", false))
            if (p.has("useBanglaDigits")) prefsStore.setUseBanglaDigits(p.optBoolean("useBanglaDigits", true))
            if (p.has("hijriOffsetDays")) prefsStore.setHijriOffsetDays(p.optInt("hijriOffsetDays", 0))
            if (p.has("autoPlayBanglaAfterArabic")) {
                prefsStore.setAutoPlayBanglaAfterArabic(p.optBoolean("autoPlayBanglaAfterArabic", false))
            }
            if (p.has("arabicFontSize")) prefsStore.setArabicFontSize(p.optInt("arabicFontSize", 28))
            if (p.has("textFontSize")) prefsStore.setTextFontSize(p.optInt("textFontSize", 17))
            if (p.has("lastSurah") && p.optInt("lastSurah") in 1..114) {
                prefsStore.saveLastRead(p.optInt("lastSurah"), p.optInt("lastAyah", 1))
            }
            if (p.has("reciterId")) prefsStore.setReciterId(p.optString("reciterId"))
            if (p.has("primaryTafsirSlug")) prefsStore.setPrimaryTafsir(p.optString("primaryTafsirSlug"))
            if (p.has("secondaryTafsirSlug")) prefsStore.setSecondaryTafsir(p.optString("secondaryTafsirSlug"))
            if (p.has("khatamGoalDays")) {
                prefsStore.restoreKhatam(
                    goalDays = p.optInt("khatamGoalDays", 30),
                    startEpochDay = p.optLong("khatamStartEpochDay", 0L),
                    totalRead = p.optInt("khatamTotalAyahsRead", 0),
                    streak = p.optInt("khatamStreakDays", 0)
                )
            }
            if (p.has("tasbihLifetimeTotal")) {
                prefsStore.restoreTasbih(
                    dhikrIndex = p.optInt("tasbihDhikrIndex", 0),
                    customDhikr = p.optString("tasbihCustomDhikr", ""),
                    count = p.optInt("tasbihCount", 0),
                    target = p.optInt("tasbihTarget", 33),
                    lifetime = p.optInt("tasbihLifetimeTotal", 0)
                )
            }
            if (p.has("prayerLat") && p.has("prayerLon")) {
                prefsStore.setPrayerLocation(
                    cityId = p.optString("prayerCityId", "dhaka"),
                    label = p.optString("prayerCityLabel", "ঢাকা"),
                    lat = p.optDouble("prayerLat", 23.8103),
                    lon = p.optDouble("prayerLon", 90.4125)
                )
            }
            if (p.has("prayerMethodId")) prefsStore.setPrayerMethod(p.optString("prayerMethodId", "karachi"))
            if (p.has("prayerAsrHanafi")) prefsStore.setPrayerAsrHanafi(p.optBoolean("prayerAsrHanafi", true))
        }

        root.optJSONArray("bookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("key")
                val parts = key.removePrefix("b").split(":")
                val s = parts.getOrNull(0)?.toIntOrNull() ?: continue
                val a = parts.getOrNull(1)?.toIntOrNull() ?: continue
                prefsStore.saveBookmarkMeta(s, a, obj.optString("category", "সাধারণ"), obj.optString("note", ""))
            }
        }

        root.optJSONArray("history")?.let { arr ->
            val list = ArrayList<HistoryEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val s = obj.optInt("surah", 0)
                val a = obj.optInt("ayah", 1)
                if (s in 1..114) list.add(HistoryEntry(s, a, obj.optLong("ts", System.currentTimeMillis())))
            }
            if (list.isNotEmpty()) prefsStore.restoreReadingHistory(list)
        }

        root.optJSONArray("reminders")?.let { arr ->
            val store = ReminderStore(context)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val daysArr = obj.optJSONArray("days")
                val days = HashSet<Int>()
                if (daysArr != null) {
                    for (d in 0 until daysArr.length()) days.add(daysArr.optInt(d))
                }
                val rem = QuranReminder(
                    id = obj.optInt("id", i + 1),
                    label = obj.optString("label", "কুরআন তিলাওয়াত"),
                    hour = obj.optInt("hour", 5).coerceIn(0, 23),
                    minute = obj.optInt("minute", 30).coerceIn(0, 59),
                    daysOfWeek = if (days.isEmpty()) QuranReminder.ALL_DAYS else days,
                    enabled = obj.optBoolean("enabled", true),
                    soundType = AlarmSoundType.fromId(obj.optString("soundType")),
                    soundSurah = obj.optInt("soundSurah", 2).coerceIn(1, 114),
                    soundAyah = obj.optInt("soundAyah", 255).coerceAtLeast(1),
                    openSurahId = obj.optInt("openSurahId", 1).coerceIn(1, 114)
                )
                store.save(rem)
                ReminderScheduler.schedule(context, rem)
            }
        }

        root.optJSONObject("widget")?.let { w ->
            WidgetConfigStore(context).saveFromJson(w)
        }

        root.optJSONArray("notifications")?.let { arr ->
            val store = NotificationStoreHolder.get(context)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                store.add(InboxNotification.fromJson(obj))
            }
        }

        "ব্যাকআপ সফলভাবে রিস্টোর হয়েছে"
    }
}
