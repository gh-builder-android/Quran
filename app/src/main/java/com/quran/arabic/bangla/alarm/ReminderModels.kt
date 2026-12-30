package com.quran.arabic.bangla.alarm

import androidx.compose.runtime.Immutable
import com.quran.arabic.bangla.data.QuranText
import java.util.Calendar
import java.util.Locale
import java.util.UUID

enum class AlarmSoundType(val id: String) {
    SYSTEM_ALARM("system"),
    PRESET_AYAH("preset"),
    CUSTOM_AYAH("custom");

    companion object {
        fun fromId(id: String?): AlarmSoundType =
            entries.firstOrNull { it.id == id } ?: SYSTEM_ALARM
    }
}

@Immutable
data class PresetAlarmSound(
    val id: String,
    val labelBn: String,
    val subtitleBn: String,
    val surah: Int,
    val ayah: Int
)

@Immutable
data class QuranReminder(
    val id: Int = (UUID.randomUUID().hashCode() and 0x7FFFFFFF),
    val label: String = "কুরআন তিলাওয়াতের সময়",
    val hour: Int = 5,
    val minute: Int = 30,
    val daysOfWeek: Set<Int> = ALL_DAYS,
    val enabled: Boolean = true,
    val soundType: AlarmSoundType = AlarmSoundType.SYSTEM_ALARM,
    val soundSurah: Int = 2,
    val soundAyah: Int = 255,
    val openSurahId: Int = 1
) {
    companion object {
        val ALL_DAYS: Set<Int> = setOf(
            Calendar.SATURDAY,
            Calendar.SUNDAY,
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY
        )

        val DAY_LABELS: List<Pair<Int, String>> = listOf(
            Calendar.SATURDAY to "শনি",
            Calendar.SUNDAY to "রবি",
            Calendar.MONDAY to "সোম",
            Calendar.TUESDAY to "মঙ্গল",
            Calendar.WEDNESDAY to "বুধ",
            Calendar.THURSDAY to "বৃহঃ",
            Calendar.FRIDAY to "শুক্র"
        )

        val PRESET_SOUNDS: List<PresetAlarmSound> = listOf(
            PresetAlarmSound("ayatul_kursi", "আয়াতুল কুরসি", "সূরা আল-বাকারা ২:২৫৫", 2, 255),
            PresetAlarmSound("fatiha", "সূরা আল-ফাতিহা (শুরু)", "১:১", 1, 1),
            PresetAlarmSound("baqarah_last", "সূরা বাকারার শেষ আয়াত", "২:২৮৫", 2, 285),
            PresetAlarmSound("ikhlas", "সূরা আল-ইখলাস", "১১২:১", 112, 1),
            PresetAlarmSound("falaq", "সূরা আল-ফালাক", "১১৩:১", 113, 1),
            PresetAlarmSound("nas", "সূরা আন-নাস", "১১৪:১", 114, 1)
        )

        fun timeOfDayBn(hour24: Int): String = when (hour24) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..14 -> "দুপুর"
            in 15..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }

        fun formatTimeDisplay(
            hour24: Int,
            minute: Int,
            use24Hour: Boolean = false,
            useBanglaDigits: Boolean = true,
            includePeriodBn: Boolean = true
        ): String {
            val raw = if (use24Hour) {
                String.format(Locale.US, "%02d:%02d", hour24, minute)
            } else {
                val period = if (hour24 < 12) "AM" else "PM"
                val h12 = when {
                    hour24 == 0 -> 12
                    hour24 > 12 -> hour24 - 12
                    else -> hour24
                }
                String.format(Locale.US, "%02d:%02d %s", h12, minute, period)
            }
            val localized = if (useBanglaDigits) {
                raw.map { if (it in '0'..'9') ('\u09E6' + (it - '0')) else it }.joinToString("")
            } else raw
            return if (includePeriodBn) "$localized (${timeOfDayBn(hour24)})" else localized
        }

        fun formatCountdownBn(deltaMillis: Long, useBanglaDigits: Boolean = true): String {
            val totalMinutes = (deltaMillis / 60_000L).coerceAtLeast(1L)
            val days = totalMinutes / (24 * 60)
            val hours = (totalMinutes % (24 * 60)) / 60
            val mins = totalMinutes % 60
            val num = { n: Long -> if (useBanglaDigits) QuranText.bnNum(n.toInt()) else n.toString() }
            return buildString {
                if (days > 0) append("${num(days)} দিন ")
                if (hours > 0) append("${num(hours)} ঘণ্টা ")
                if (mins > 0 || (days == 0L && hours == 0L)) append("${num(mins)} মিনিট")
            }.trim() + " বাকি"
        }

        fun templates(): List<QuranReminder> = listOf(
            QuranReminder(
                id = 101,
                label = "ফজর পর কুরআন তিলাওয়াত",
                hour = 5,
                minute = 30,
                daysOfWeek = ALL_DAYS,
                enabled = true,
                soundType = AlarmSoundType.SYSTEM_ALARM,
                soundSurah = 2,
                soundAyah = 255,
                openSurahId = 1
            ),
            QuranReminder(
                id = 102,
                label = "মাগরিব পর তিলাওয়াত",
                hour = 18,
                minute = 15,
                daysOfWeek = ALL_DAYS,
                enabled = true,
                soundType = AlarmSoundType.SYSTEM_ALARM,
                soundSurah = 1,
                soundAyah = 1,
                openSurahId = 56
            ),
            QuranReminder(
                id = 103,
                label = "রাতের সূরা মুলক",
                hour = 22,
                minute = 0,
                daysOfWeek = ALL_DAYS,
                enabled = true,
                soundType = AlarmSoundType.SYSTEM_ALARM,
                soundSurah = 67,
                soundAyah = 1,
                openSurahId = 67
            )
        )
    }
}
