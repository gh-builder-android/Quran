package com.quran.arabic.bangla.data

import androidx.compose.runtime.Immutable
import java.util.Calendar

@Immutable
data class CityLocation(
    val id: String,
    val nameBn: String,
    val lat: Double,
    val lon: Double,
    val tzOffsetHours: Double = 6.0
)

@Immutable
data class SajdahEntry(
    val surah: Int,
    val ayah: Int,
    val noteBn: String
)

@Immutable
data class IslamicEvent(
    val month: Int,
    val day: Int,
    val titleBn: String,
    val subtitleBn: String
)

@Immutable
data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameBn: String,
    val formattedBn: String
)

@Immutable
data class DuaCategory(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val refs: List<Pair<Int, Int>>
)

@Immutable
data class SpecialShortcut(
    val titleBn: String,
    val subtitleBn: String,
    val surahId: Int,
    val ayahNum: Int
)

object IslamicData {

    /**
     * Verified 15 Sajdah al-Tilawah ayahs across the Holy Quran.
     * Note: Surah 22:77 is recognized by Shafi'i/Hanbali scholars (marked respectfully).
     */
    val SAJDAH_AYAHS: List<SajdahEntry> = listOf(
        SajdahEntry(7, 206, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(13, 15, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(16, 50, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(17, 109, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(19, 58, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(22, 18, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(22, 77, "সুন্নাত (শাফেঈ/হাম্বলী মাযহাব)"),
        SajdahEntry(25, 60, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(27, 26, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(32, 15, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(38, 24, "হানাফী মাযহাবে ওয়াজিব / শাফেঈতে সুন্নাত"),
        SajdahEntry(41, 38, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(53, 62, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(84, 21, "ওয়াজিব / সুন্নাত (সর্বসম্মত)"),
        SajdahEntry(96, 19, "ওয়াজিব / সুন্নাত (সর্বসম্মত)")
    )

    val SAJDAH_SET: Set<String> = SAJDAH_AYAHS.map { "${it.surah}:${it.ayah}" }.toSet()

    fun isSajdahAyah(surah: Int, ayah: Int): Boolean = "$surah:$ayah" in SAJDAH_SET

    val BANGLADESH_CITIES: List<CityLocation> = listOf(
        CityLocation("dhaka", "ঢাকা", 23.8103, 90.4125),
        CityLocation("chattogram", "চট্টগ্রাম", 22.3569, 91.7832),
        CityLocation("rajshahi", "রাজশাহী", 24.3745, 88.6042),
        CityLocation("khulna", "খুলনা", 22.8456, 89.5403),
        CityLocation("barishal", "বরিশাল", 22.7010, 90.3535),
        CityLocation("sylhet", "সিলেট", 24.8949, 91.8687),
        CityLocation("rangpur", "রংপুর", 25.7439, 89.2752),
        CityLocation("mymensingh", "ময়মনসিংহ", 24.7471, 90.4203),
        CityLocation("cumilla", "কুমিল্লা", 23.4607, 91.1809),
        CityLocation("noakhali", "নোয়াখালী", 22.8696, 91.0994),
        CityLocation("coxsbazar", "কক্সবাজার", 21.4272, 92.0058),
        CityLocation("bogura", "বগুড়া", 24.8465, 89.3773),
        CityLocation("makkah", "মক্কা আল-মুকাররমা", 21.4225, 39.8262, tzOffsetHours = 3.0),
        CityLocation("madinah", "মদীনা আল-মুনাওয়ারা", 24.4672, 39.6111, tzOffsetHours = 3.0)
    )

    val HIJRI_MONTHS_BN: List<String> = listOf(
        "মুহাররম",
        "সফর",
        "রবিউল আউয়াল",
        "রবিউস সানি",
        "জমাদিউল আউয়াল",
        "জমাদিউস সানি",
        "রজব",
        "শাবান",
        "রমজান",
        "শাওয়াল",
        "জিলকদ",
        "জিলহজ"
    )

    val ISLAMIC_EVENTS: List<IslamicEvent> = listOf(
        IslamicEvent(1, 1, "হিজরি নববর্ষ", "১ মুহাররম (আনুমানিক চাঁদ দেখা সাপেক্ষে)"),
        IslamicEvent(1, 10, "পবিত্র আশুরা", "১০ মুহাররম"),
        IslamicEvent(3, 12, "ঈদে মিলাদুন্নবী (সা.)", "১২ রবিউল আউয়াল"),
        IslamicEvent(7, 27, "শবে মেরাজ", "২৭ রজব"),
        IslamicEvent(8, 15, "শবে বরাত", "১৫ শাবান"),
        IslamicEvent(9, 1, "পবিত্র রমজান শুরু", "১ রমজান (চাঁদ দেখা সাপেক্ষে)"),
        IslamicEvent(9, 27, "শবে কদর (সম্ভাব্য)", "রমজানের শেষ দশকের বিজোড় রাতসমূহ"),
        IslamicEvent(10, 1, "পবিত্র ঈদুল ফিতর", "১ শাওয়াল (চাঁদ দেখা সাপেক্ষে)"),
        IslamicEvent(12, 9, "আরাফার দিন", "৯ জিলহজ"),
        IslamicEvent(12, 10, "পবিত্র ঈদুল আজহা", "১০ জিলহজ (চাঁদ দেখা সাপেক্ষে)")
    )

    /**
     * Converts today's Gregorian date (+ manual moon-sighting offset) to Hijri using
     * standard Kuwaiti/Tabular civil algorithm (reliable offline on API 24–36+).
     */
    fun getHijriDate(offsetDays: Int = 0, useBanglaDigits: Boolean = true): HijriDateInfo {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, offsetDays)
        }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val (hy, hm, hd) = gregorianToHijriTabular(gYear, gMonth, gDay)
        val mName = HIJRI_MONTHS_BN.getOrElse(hm - 1) { "" }
        val dayStr = QuranText.formatNum(hd, useBanglaDigits)
        val yearStr = QuranText.formatNum(hy, useBanglaDigits)
        return HijriDateInfo(
            day = hd,
            month = hm,
            year = hy,
            monthNameBn = mName,
            formattedBn = "$dayStr $mName, $yearStr হি."
        )
    }

    /** Standard astronomical Julian Day -> Civil Islamic (Tabular) conversion. */
    private fun gregorianToHijriTabular(y: Int, m: Int, d: Int): Triple<Int, Int, Int> {
        val jd = if (y > 1582 || (y == 1582 && m > 10) || (y == 1582 && m == 10 && d > 14)) {
            ((1461 * (y + 4800 + ((m - 14) / 12))) / 4) +
                ((367 * (m - 2 - 12 * ((m - 14) / 12))) / 12) -
                ((3 * ((y + 4900 + ((m - 14) / 12)) / 100)) / 4) + d - 32075
        } else {
            367 * y - ((7 * (y + 5001 + ((m - 9) / 7))) / 4) + ((275 * m) / 9) + d + 1729777
        }
        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hm = (24 * l) / 709
        val hd = l - (709 * hm) / 24
        val hy = 30 * n + j - 30
        return Triple(hy, hm.coerceIn(1, 12), hd.coerceIn(1, 30))
    }

    /** Days remaining until an upcoming Hijri month/day (approximate, ±1–2 days for moon sighting). */
    fun daysUntilHijriEvent(today: HijriDateInfo, targetMonth: Int, targetDay: Int): Int {
        val todayDoy = (today.month - 1) * 29.5 + today.day
        val targetDoy = (targetMonth - 1) * 29.5 + targetDay
        val diff = if (targetDoy >= todayDoy) targetDoy - todayDoy else (354.36 - todayDoy + targetDoy)
        return kotlin.math.round(diff).toInt().coerceAtLeast(0)
    }

    /** Contextual shortcuts based on current day of week & hour (zero fabricated text). */
    fun currentSpecialShortcuts(): List<SpecialShortcut> {
        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val list = ArrayList<SpecialShortcut>()
        if (dow == Calendar.FRIDAY) {
            list.add(SpecialShortcut("জুমার দিন: সূরা আল-কাহফ", "সূরা ১৮ · ১১০ আয়াত", 18, 1))
        }
        when (hour) {
            in 4..10 -> {
                list.add(SpecialShortcut("সকালের আমল: সূরা ইয়াসিন", "সূরা ৩৬ · ৮৩ আয়াত", 36, 1))
                list.add(SpecialShortcut("আয়াতুল কুরসি", "সূরা আল-বাকারা ২:২৫৫", 2, 255))
                list.add(SpecialShortcut("সূরা আল-ইখলাস ও তিন কুল", "সূরা ১১২–১১৪", 112, 1))
            }
            in 18..23, in 0..3 -> {
                list.add(SpecialShortcut("রাতের আমল: সূরা আল-মুলক", "সূরা ৬৭ · ৩০ আয়াত", 67, 1))
                list.add(SpecialShortcut("আয়াতুল কুরসি", "সূরা আল-বাকারা ২:২৫৫", 2, 255))
                list.add(SpecialShortcut("সূরা আল-ওয়াকিয়াহ", "সূরা ৫৬ · ৯৬ আয়াত", 56, 1))
            }
            else -> {
                list.add(SpecialShortcut("আয়াতুল কুরসি", "সূরা আল-বাকারা ২:২৫৫", 2, 255))
                list.add(SpecialShortcut("সূরা আর-রহমান", "সূরা ৫৫ · ৭৮ আয়াত", 55, 1))
                list.add(SpecialShortcut("সূরা আল-মুলক", "সূরা ৬৭ · ৩০ আয়াত", 67, 1))
            }
        }
        if (dow != Calendar.FRIDAY) {
            list.add(SpecialShortcut("সূরা আল-কাহফ", "জুমার সূরা · ১৮", 18, 1))
        }
        return list.distinctBy { "${it.surahId}:${it.ayahNum}" }
    }

    /** Verified Quranic subject / Dua references pulled directly from offline quran.tsv. */
    val SUBJECT_CATEGORIES: List<DuaCategory> = listOf(
        DuaCategory(
            id = "guidance",
            titleBn = "ঈমান ও হিদায়াত",
            subtitleBn = "সঠিক পথ ও দৃঢ় ঈমানের আয়াতসমূহ",
            refs = listOf(1 to 6, 2 to 2, 2 to 255, 3 to 8, 18 to 10, 20 to 114)
        ),
        DuaCategory(
            id = "patience",
            titleBn = "ধৈর্য ও আল্লাহর সাহায্য",
            subtitleBn = "কঠিন সময়ে সান্ত্বনা ও সাহসের আয়াত",
            refs = listOf(2 to 45, 2 to 153, 2 to 250, 2 to 286, 3 to 147, 94 to 5, 94 to 6)
        ),
        DuaCategory(
            id = "forgiveness",
            titleBn = "ক্ষমা ও রহমত",
            subtitleBn = "তাওবা, মাগফিরাত ও দয়ার বাণী",
            refs = listOf(2 to 128, 3 to 16, 7 to 23, 23 to 109, 23 to 118, 39 to 53, 66 to 8)
        ),
        DuaCategory(
            id = "parents_family",
            titleBn = "পিতামাতা ও পরিবার",
            subtitleBn = "মা-বাবা ও নেক সন্তানের জন্য দোয়া",
            refs = listOf(14 to 40, 14 to 41, 17 to 23, 17 to 24, 25 to 74, 46 to 15)
        ),
        DuaCategory(
            id = "gratitude_rizq",
            titleBn = "শুকরিয়া ও রিজিক",
            subtitleBn = "কল্যাণ ও বরকতের আয়াতসমূহ",
            refs = listOf(2 to 201, 5 to 114, 14 to 7, 28 to 24, 65 to 3)
        ),
        DuaCategory(
            id = "protection",
            titleBn = "আশ্রয় ও নিরাপত্তা",
            subtitleBn = "শয়তান ও অনিষ্ট থেকে রক্ষা",
            refs = listOf(2 to 255, 2 to 285, 112 to 1, 113 to 1, 114 to 1)
        )
    )

    val TASBIH_PRESETS: List<Pair<String, String>> = listOf(
        "سُبْحَانَ اللَّهِ" to "সুবহানাল্লাহ",
        "الْحَمْدُ لِلَّهِ" to "আলহামদুলিল্লাহ",
        "اللَّهُ أَكْبَرُ" to "আল্লাহু আকবার",
        "لَا إِلَٰهَ إِلَّا اللَّهُ" to "লা ইলাহা ইল্লাল্লাহ",
        "أَسْتَغْفِرُ اللَّهَ" to "আস্তাগফিরুল্লাহ",
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to "সুবহানাল্লাহি ওয়া বিহামদিহি",
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ" to "দরুদ শরিফ"
    )
}
