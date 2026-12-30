package com.quran.arabic.bangla.alarm

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class ReminderStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("quran_reminders", Context.MODE_PRIVATE)
    private val _reminders = MutableStateFlow(load())
    val reminders: StateFlow<List<QuranReminder>> = _reminders.asStateFlow()

    fun getAll(): List<QuranReminder> = _reminders.value

    fun getById(id: Int): QuranReminder? = _reminders.value.firstOrNull { it.id == id }

    fun save(reminder: QuranReminder) {
        val current = _reminders.value.toMutableList()
        val idx = current.indexOfFirst { it.id == reminder.id }
        if (idx >= 0) current[idx] = reminder else current.add(reminder)
        val sorted = current.sortedWith(compareBy({ it.hour }, { it.minute }))
        persist(sorted)
    }

    fun delete(id: Int) {
        val updated = _reminders.value.filterNot { it.id == id }
        persist(updated)
    }

    private fun persist(list: List<QuranReminder>) {
        val arr = JSONArray()
        for (r in list) {
            val obj = JSONObject().apply {
                put("id", r.id)
                put("label", r.label)
                put("hour", r.hour)
                put("minute", r.minute)
                put("enabled", r.enabled)
                put("soundType", r.soundType.id)
                put("soundSurah", r.soundSurah)
                put("soundAyah", r.soundAyah)
                put("openSurahId", r.openSurahId)
                val daysArr = JSONArray()
                r.daysOfWeek.forEach { daysArr.put(it) }
                put("days", daysArr)
            }
            arr.put(obj)
        }
        prefs.edit().putString("items", arr.toString()).apply()
        _reminders.value = list
    }

    private fun load(): List<QuranReminder> {
        val raw = prefs.getString("items", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<QuranReminder>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val daysArr = obj.optJSONArray("days")
                val days = HashSet<Int>()
                if (daysArr != null) {
                    for (d in 0 until daysArr.length()) days.add(daysArr.optInt(d))
                }
                list.add(
                    QuranReminder(
                        id = obj.optInt("id", i + 1),
                        label = obj.optString("label", "কুরআন তিলাওয়াতের সময়"),
                        hour = obj.optInt("hour", 5).coerceIn(0, 23),
                        minute = obj.optInt("minute", 30).coerceIn(0, 59),
                        daysOfWeek = if (days.isEmpty()) QuranReminder.ALL_DAYS else days,
                        enabled = obj.optBoolean("enabled", true),
                        soundType = AlarmSoundType.fromId(obj.optString("soundType")),
                        soundSurah = obj.optInt("soundSurah", 2).coerceIn(1, 114),
                        soundAyah = obj.optInt("soundAyah", 255).coerceAtLeast(1),
                        openSurahId = obj.optInt("openSurahId", 1).coerceIn(1, 114)
                    )
                )
            }
            list.sortedWith(compareBy({ it.hour }, { it.minute }))
        } catch (_: Exception) {
            emptyList()
        }
    }
}
