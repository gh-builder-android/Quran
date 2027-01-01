package com.quran.arabic.bangla.data

import androidx.compose.runtime.Immutable

@Immutable
data class Ayah(
    val surah: Int,
    val num: Int,
    val ar: String,
    val bn: String,
    val en: String,
    @Volatile var plain: String? = null
)

@Immutable
data class Surah(
    val id: Int,
    val count: Int,
    val ar: String,
    val bn: String,
    val en: String,
    val meaning: String,
    val meccan: Boolean,
    val ayahs: List<Ayah>
)

@Immutable
data class HomeRow(
    val key: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val arabic: String? = null,
    val surah: Int = 0,
    val ayah: Int = 0,
    val categoryTag: String? = null,
    val note: String? = null
)

enum class HomeTab {
    SURAH,
    JUZ
}

enum class AppThemeMode(val id: String, val labelBn: String, val isDark: Boolean) {
    LIGHT("light", "আলো (পার্কমেন্ট)", false),
    DARK("dark", "ডার্ক (ফরেস্ট)", true),
    AMOLED("amoled", "অ্যামোলেড (কালো)", true),
    SEPIA("sepia", "সেপিয়া (বই)", false),
    NAVY("navy", "নাইট ব্লু", true),
    MINT("mint", "মিন্ট (সবুজ)", false),
    ROSE("rose", "রোজ (স্যান্ড)", false),
    SLATE("slate", "স্লেট (চারকোল)", true);

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

enum class ArabicFontOption(
    val id: String,
    val displayName: String,
    val styleLabelBn: String,
    val licenseNote: String
) {
    AMIRI_QURAN("amiri_quran", "Amiri Quran", "উসমানী মুসহাফ (ডিফল্ট)", "Khaled Hosny · SIL OFL 1.1"),
    AMIRI("amiri", "Amiri", "ক্লাসিক নাসখ", "Google Fonts · SIL OFL 1.1"),
    SCHEHERAZADE_NEW("scheherazade_new", "Scheherazade New", "ঐতিহ্যবাহী নাসখ", "SIL International · SIL OFL 1.1"),
    LATEEF("lateef", "Lateef", "মার্জিত নাসখ", "SIL International · SIL OFL 1.1"),
    NOTO_NASKH("noto_naskh", "Noto Naskh Arabic", "আধুনিক ডিজিটাল নাসখ", "Google Fonts · SIL OFL 1.1"),
    HARMATTAN("harmattan", "Harmattan", "সহজ ও স্পষ্ট ডিজিটাল", "SIL International · SIL OFL 1.1");

    companion object {
        fun fromId(id: String?): ArabicFontOption =
            entries.firstOrNull { it.id == id } ?: AMIRI_QURAN
    }
}

enum class AudioMode(val id: String, val labelBn: String) {
    ARABIC_ONLY("arabic", "শুধু আরবি"),
    BANGLA_ONLY("bangla", "শুধু বাংলা"),
    ARABIC_AND_BANGLA("both", "আরবি + বাংলা");

    companion object {
        fun fromId(id: String?): AudioMode =
            entries.firstOrNull { it.id == id } ?: ARABIC_ONLY
    }
}

enum class SleepTimerOption(val id: String, val labelBn: String, val minutes: Int) {
    OFF("off", "বন্ধ", 0),
    MIN_15("15m", "১৫ মিনিট", 15),
    MIN_30("30m", "৩০ মিনিট", 30),
    MIN_60("60m", "৬০ মিনিট", 60),
    END_OF_SURAH("surah", "সূরা শেষে", -1);

    companion object {
        fun fromId(id: String?): SleepTimerOption =
            entries.firstOrNull { it.id == id } ?: OFF
    }
}

enum class TafsirDisplayMode(val id: String, val labelBn: String) {
    PRIMARY("primary", "প্রাথমিক"),
    SECONDARY("secondary", "দ্বিতীয়"),
    BOTH("both", "দুইটি একসাথে");

    companion object {
        fun fromId(id: String?): TafsirDisplayMode =
            entries.firstOrNull { it.id == id } ?: PRIMARY
    }
}

@Immutable
data class TafsirEdition(
    val slug: String,
    val nameBn: String,
    val authorOrPublisher: String,
    val languageLabel: String
)

@Immutable
data class BanglaSurahAudioEntry(
    val surahId: Int,
    val fileName: String,
    val url: String,
    val sizeBytes: Long
)

@Immutable
data class ReciterOption(
    val id: String,
    val nameBn: String,
    val styleBn: String,
    val everyAyahFolder: String
)

enum class AudioTrack {
    ARABIC,
    BANGLA
}

@Immutable
data class BookmarkMeta(
    val category: String = "সাধারণ",
    val note: String = ""
)

@Immutable
data class SourceItem(
    val title: String,
    val description: String,
    val url: String
)

@Immutable
data class ShaneNuzulEdition(
    val slug: String,
    val titleBn: String,
    val authorOrSource: String,
    val languageLabel: String,
    val isTafsirIntro: Boolean = false
)

@Immutable
data class HistoryEntry(
    val surah: Int,
    val ayah: Int,
    val timestampMs: Long
)

@Immutable
data class UserPreferences(
    val setupCompleted: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val arabicFont: ArabicFontOption = ArabicFontOption.AMIRI_QURAN,
    val showBangla: Boolean = true,
    val showEnglish: Boolean = false,
    val keepScreenOn: Boolean = false,
    val use24HourTime: Boolean = false,
    val useBanglaDigits: Boolean = true,
    val hijriOffsetDays: Int = 0,
    val autoPlayBanglaAfterArabic: Boolean = false,
    val arabicFontSize: Int = QuranConstants.DEFAULT_ARABIC_SIZE,
    val textFontSize: Int = QuranConstants.DEFAULT_TEXT_SIZE,
    val lastSurah: Int = 0,
    val lastAyah: Int = 1,
    val reciterId: String = QuranConstants.DEFAULT_RECITER_ID,
    val audioMode: AudioMode = AudioMode.ARABIC_ONLY,
    val repeatCount: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val singleAyahMode: Boolean = false,
    val sleepTimer: SleepTimerOption = SleepTimerOption.OFF,
    val primaryTafsirSlug: String = QuranConstants.DEFAULT_PRIMARY_TAFSIR,
    val secondaryTafsirSlug: String = QuranConstants.DEFAULT_SECONDARY_TAFSIR,
    val tafsirDisplayMode: TafsirDisplayMode = TafsirDisplayMode.PRIMARY,
    val bookmarks: Set<String> = emptySet(),
    val bookmarkMeta: Map<String, BookmarkMeta> = emptyMap(),
    val readingHistory: List<HistoryEntry> = emptyList(),
    // Khatam Planner
    val khatamGoalDays: Int = 30,
    val khatamStartEpochDay: Long = 0L,
    val khatamTotalAyahsRead: Int = 0,
    val khatamTodayAyahs: Int = 0,
    val khatamLastReadDay: Long = 0L,
    val khatamStreakDays: Int = 0,
    // Tasbih
    val tasbihDhikrIndex: Int = 0,
    val tasbihCustomDhikr: String = "",
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihLifetimeTotal: Int = 0,
    // Prayer Times & Location
    val prayerCityId: String = "dhaka",
    val prayerLat: Double = 23.8103,
    val prayerLon: Double = 90.4125,
    val prayerCityLabel: String = "ঢাকা",
    val prayerMethodId: String = "karachi",
    val prayerAsrHanafi: Boolean = true,
    // Alerts, Ramadan, Daily Amal & Reader/Search UX
    val enabledPrayerAlerts: Set<String> = emptySet(),
    val dailyAyahNotificationEnabled: Boolean = false,
    val ramadanFastedDays: Set<Int> = emptySet(),
    val dailyAmalDoneIds: Set<String> = emptySet(),
    val dailyAmalDateKey: String = "",
    val continuousSurahPlaylist: Boolean = false,
    val swipeToChangeSurah: Boolean = true,
    val searchHistory: List<String> = emptyList()
)

@Immutable
data class TafsirSearchResult(
    val slug: String,
    val editionNameBn: String,
    val surahId: Int,
    val ayahNum: Int,
    val snippet: String
)

@Immutable
data class PlaybackState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val surah: Int = 0,
    val ayah: Int = 0,
    val isBanglaSurahAudio: Boolean = false,
    val isSingleAyah: Boolean = false,
    val currentRepeat: Int = 1,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val sleepRemainingSeconds: Int = 0
)

@Immutable
data class DownloadState(
    val isDownloading: Boolean = false,
    val track: AudioTrack = AudioTrack.ARABIC,
    val activeSurahId: Int = 0,
    val isAllQuran: Boolean = false,
    val completedFiles: Int = 0,
    val totalFiles: Int = 0,
    val bytesPerSecond: Long = 0L,
    val etaSeconds: Long = -1L
)

@Immutable
data class TafsirDownloadState(
    val isDownloading: Boolean = false,
    val slug: String = "",
    val completedSurahs: Int = 0,
    val totalSurahs: Int = 114
)

object QuranConstants {
    val JUZ: List<Pair<Int, Int>> = listOf(
        1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148,
        5 to 82, 6 to 111, 7 to 88, 8 to 41, 9 to 93, 11 to 6,
        12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1,
        25 to 21, 27 to 56, 29 to 46, 33 to 31, 36 to 28, 39 to 32,
        41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
    )

    const val DEFAULT_RECITER_ID = "Alafasy_128kbps"
    const val EVERYAYAH_BASE_URL = "https://everyayah.com/data/"
    const val TAFSIR_CDN_BASE_URL = "https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/"
    const val ARCHIVE_BANGLA_AUDIO_ITEM = "AlQuranWithBengaliBanglaTranslation-ReciterMisharyRashidAl-Afasy"
    const val ARCHIVE_BANGLA_AUDIO_PAGE = "https://archive.org/details/$ARCHIVE_BANGLA_AUDIO_ITEM"
    const val ARCHIVE_BANGLA_AUDIO_METADATA = "https://archive.org/metadata/$ARCHIVE_BANGLA_AUDIO_ITEM"
    const val ARCHIVE_BANGLA_AUDIO_DOWNLOAD = "https://archive.org/download/$ARCHIVE_BANGLA_AUDIO_ITEM/"
    const val GITHUB_REPO_URL = "https://github.com/gh-builder-android/Quran"

    const val DEFAULT_PRIMARY_TAFSIR = "bn-tafsir-ahsanul-bayaan"
    const val DEFAULT_SECONDARY_TAFSIR = "bn-tafseer-ibn-e-kaseer"
    const val SUPPORT_EMAIL = "muhammedomor.dev@gmail.com"

    /**
     * Verified Shaan-e-Nuzul / Surah Context offline packs (spa5k/tafsir_api via jsDelivr CDN).
     * Downloaded strictly on user request from Settings; never fabricated if a surah has no entry.
     */
    val VERIFIED_NUZUL_EDITIONS: List<ShaneNuzulEdition> = listOf(
        ShaneNuzulEdition(
            slug = "bn-tafseer-ibn-e-kaseer",
            titleBn = "তাফসীর ইবনে কাছীর — সূরার সূচনা ও প্রেক্ষাপট",
            authorOrSource = "Tawheed Publication (বাংলা)",
            languageLabel = "বাংলা",
            isTafsirIntro = true
        ),
        ShaneNuzulEdition(
            slug = "ar-asbab-al-nuzul-al-wahidi",
            titleBn = "أسباب النزول — ইমাম আল-ওয়াহিদী (রহ.)",
            authorOrSource = "Imam Al-Wahidi · আরবি মূল",
            languageLabel = "আরবি",
            isTafsirIntro = false
        ),
        ShaneNuzulEdition(
            slug = "en-asbab-al-nuzul-by-al-wahidi",
            titleBn = "Asbab Al-Nuzul — Imam Al-Wahidi",
            authorOrSource = "Imam Al-Wahidi · ইংরেজি অনুবাদ",
            languageLabel = "ইংরেজি",
            isTafsirIntro = false
        )
    )

    /** Verified live endpoints on spa5k/tafsir_api via jsDelivr CDN */
    val VERIFIED_TAFSIRS: List<TafsirEdition> = listOf(
        TafsirEdition(
            slug = "bn-tafsir-ahsanul-bayaan",
            nameBn = "তাফসীর আহসানুল বায়ান",
            authorOrPublisher = "Bayaan Foundation",
            languageLabel = "বাংলা"
        ),
        TafsirEdition(
            slug = "bn-tafseer-ibn-e-kaseer",
            nameBn = "তাফসীর ইবনে কাছীর",
            authorOrPublisher = "Tawheed Publication",
            languageLabel = "বাংলা"
        ),
        TafsirEdition(
            slug = "bn-tafsir-abu-bakr-zakaria",
            nameBn = "তাফসীর ড. আবু বকর জাকারিয়া",
            authorOrPublisher = "King Fahd Quran Printing Complex",
            languageLabel = "বাংলা"
        ),
        TafsirEdition(
            slug = "bn-tafisr-fathul-majid",
            nameBn = "তাফসীর ফাতহুল মাজীদ",
            authorOrPublisher = "AbdulRahman Bin Hasan Al-Alshaikh",
            languageLabel = "বাংলা"
        ),
        TafsirEdition(
            slug = "bengali-mokhtasar",
            nameBn = "আল-মুখতাসার (সংক্ষিপ্ত তাফসীর)",
            authorOrPublisher = "Bengali Abridged Explanation",
            languageLabel = "বাংলা"
        ),
        TafsirEdition(
            slug = "ar-tafsir-muyassar",
            nameBn = "التفسير الميسر (তাফসীর মুয়াসসার)",
            authorOrPublisher = "King Fahd Complex",
            languageLabel = "আরবি"
        ),
        TafsirEdition(
            slug = "en-tafisr-ibn-kathir",
            nameBn = "Tafsir Ibn Kathir (Abridged)",
            authorOrPublisher = "Hafiz Ibn Kathir",
            languageLabel = "ইংরেজি"
        )
    )

    val VERIFIED_RECITERS: List<ReciterOption> = listOf(
        ReciterOption("Alafasy_128kbps", "মিশারী রশিদ আল-আফাসী", "মুরাত্তাল · 128 kbps", "Alafasy_128kbps"),
        ReciterOption("Husary_128kbps", "মাহমুদ খলিল আল-হুসারী", "মুরাত্তাল · 128 kbps", "Husary_128kbps"),
        ReciterOption("Husary_Muallim_128kbps", "মাহমুদ খলিল আল-হুসারী", "মুয়াল্লিম (শিক্ষণীয়) · 128 kbps", "Husary_Muallim_128kbps"),
        ReciterOption("Minshawy_Murattal_128kbps", "মুহাম্মদ সিদ্দিক আল-মিনশাভী", "মুরাত্তাল · 128 kbps", "Minshawy_Murattal_128kbps"),
        ReciterOption("Abdul_Basit_Murattal_192kbps", "আব্দুল বাসিত আব্দুস সামাদ", "মুরাত্তাল · 192 kbps", "Abdul_Basit_Murattal_192kbps"),
        ReciterOption("Abdurrahmaan_As-Sudais_192kbps", "আব্দুর রহমান আস-সুদাইস", "মুরাত্তাল · 192 kbps", "Abdurrahmaan_As-Sudais_192kbps")
    )

    val VERIFIED_SOURCES: List<SourceItem> = listOf(
        SourceItem(
            title = "আরবি উসমানী টেক্সট (Quran.com API v4 · KFGQPC মানদণ্ড)",
            description = "Quran Foundation / Quran.com API v4 (api.quran.com/api/v4/quran/verses/uthmani) থেকে সরাসরি ১১৪ সূরা ও ৬,২৩৬ আয়াত অফলাইনে সংযুক্ত (আগের quranenc.com আরবি টেক্সট প্রতিস্থাপিত)। মূল অক্ষর ও হরকত অপরিবর্তিত; Amiri Quran ফন্টে ০টি অনুপস্থিত গ্লিফ।",
            url = "https://quran.com"
        ),
        SourceItem(
            title = "ইন-অ্যাপ কালার-কোডেড তাজবিদ (Quran.com API v4 / QUL)",
            description = "api.quran.com/api/v4/quran/verses/uthmani_tajweed থেকে ৬,২৩৬ আয়াতের মূল তাজবিদ ট্যাগসহ সরাসরি অ্যাপে (assets/uthmani_tajweed.tsv) যুক্ত। ফন্ট সামঞ্জস্যের জন্য শুধু রেন্ডারিংয়ে U+0672→U+0670 ম্যাপ করা; ফাইল অপরিবর্তিত। পাশাপাশি qul.tarteel.ai থেকে কাস্টম SQLite/JSON ইমপোর্টও সমর্থিত।",
            url = "https://qul.tarteel.ai"
        ),
        SourceItem(
            title = "বাংলা ও ইংরেজি অনুবাদ (Tanzil.net)",
            description = "বাংলা অনুবাদ: মুহিউদ্দীন খান · ইংরেজি অনুবাদ: Saheeh International। সরাসরি Tanzil.net-এর যাচাইকৃত অনুবাদ সংগ্রহ থেকে অফলাইনে যুক্ত।",
            url = "https://tanzil.net"
        ),
        SourceItem(
            title = "তাফসীর সংগ্রহ (spa5k/tafsir_api · jsDelivr CDN)",
            description = "বাংলা: তাফসীর আহসানুল বায়ান (Bayaan Foundation), তাফসীর ইবনে কাছীর (Tawheed Publication), ড. আবু বকর জাকারিয়া (King Fahd Complex), ফাতহুল মাজীদ, আল-মুখতাসার। আরবি: التفسير الميسر। ইংরেজি: Tafsir Ibn Kathir (Abridged)।",
            url = "https://github.com/spa5k/tafsir_api"
        ),
        SourceItem(
            title = "শানে নুযূল / নাযিলের প্রেক্ষাপট (Asbāb al-Nuzūl)",
            description = "ইমাম আল-ওয়াহিদী (রহ.)-এর প্রামাণ্য 'أسباب النزول' (আরবি ও ইংরেজি, spa5k/tafsir_api) এবং বাংলায় সূরার সূচনা ও প্রেক্ষাপটের জন্য তাফসীর ইবনে কাছীরের (Tawheed Publication) ১ম অংশ। যে সূরার তথ্য উৎসে নেই সেগুলো খালি রাখা হয়—নিজে থেকে কোনো তথ্য বানানো হয়নি।",
            url = "https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/editions.json"
        ),
        SourceItem(
            title = "আরবি তেলাওয়াত অডিও (EveryAyah)",
            description = "আয়াত-ভিত্তিক বিশ্বস্ত তেলাওয়াত: মিশারী রশিদ আল-আফাসী, মাহমুদ খলিল আল-হুসারী (মুরাত্তাল ও মুয়াল্লিম), মুহাম্মদ সিদ্দিক আল-মিনশাভী, আব্দুল বাসিত আব্দুস সামাদ এবং আব্দুর রহমান আস-সুদাইস।",
            url = "https://everyayah.com"
        ),
        SourceItem(
            title = "বাংলা অনুবাদসহ পূর্ণ সূরা অডিও (Internet Archive)",
            description = "ক্বারী মিশারী রশিদ আল-আফাসীর তেলাওয়াত ও ইসলামিক ফাউন্ডেশন বাংলা অনুবাদসহ ১১৪টি সূরার পূর্ণাঙ্গ অডিও (স্ট্রিমিং ও অফলাইন ডাউনলোড)।",
            url = ARCHIVE_BANGLA_AUDIO_PAGE
        ),
        SourceItem(
            title = "আরবি ও বাংলা ফন্টসমূহ (SIL OFL 1.1)",
            description = "Amiri Quran (Khaled Hosny), Amiri, Scheherazade New, Lateef, Noto Naskh Arabic, Harmattan (SIL International / Google Fonts) এবং বাংলা ফন্ট Noto Sans Bengali। সবগুলোই ওপেন-সোর্স SIL Open Font License 1.1-এর আওতায় ব্যবহৃত।",
            url = "https://fonts.google.com"
        ),
        SourceItem(
            title = "প্রজেক্ট ওপেন সোর্স রিপোজিটরি (GitHub)",
            description = "Quran Android অ্যাপের পাবলিক সোর্স কোড ও আপডেট রিপোজিটরি।",
            url = GITHUB_REPO_URL
        )
    )

    val BOOKMARK_CATEGORIES: List<String> = listOf("সাধারণ", "দোয়া", "মুখস্থ", "প্রতিদিনের পড়া")
    val REPEAT_OPTIONS: List<Int> = listOf(1, 2, 3, 5, 0)
    val SPEED_OPTIONS: List<Float> = listOf(0.75f, 1.0f, 1.25f, 1.5f)

    const val MIN_ARABIC_SIZE = 22
    const val MAX_ARABIC_SIZE = 48
    const val DEFAULT_ARABIC_SIZE = 28

    const val MIN_TEXT_SIZE = 13
    const val MAX_TEXT_SIZE = 28
    const val DEFAULT_TEXT_SIZE = 17

    const val MAX_SEARCH_RESULTS = 300
}

object QuranText {
    fun plain(s: String): String {
        val b = StringBuilder(s.length)
        for (ch in s) {
            if (Character.getType(ch) == Character.NON_SPACING_MARK.toInt() ||
                ch == '\u0640' || ch == '\u06E5' || ch == '\u06E6' || ch == '\u2009'
            ) {
                continue
            }
            val normalized = when (ch) {
                '\u0671', '\u0623', '\u0625', '\u0622' -> '\u0627'
                else -> ch
            }
            b.append(normalized)
        }
        return b.toString()
    }

    fun bnNum(n: Int): String {
        val digits = n.toString()
        val out = CharArray(digits.length)
        for (i in digits.indices) {
            val ch = digits[i]
            out[i] = if (ch in '0'..'9') ('\u09E6' + (ch - '0')) else ch
        }
        return String(out)
    }

    fun formatNum(n: Int, useBanglaDigits: Boolean = true): String =
        if (useBanglaDigits) bnNum(n) else n.toString()

    fun formatDigits(s: String, useBanglaDigits: Boolean = true): String =
        if (useBanglaDigits) s.map { if (it in '0'..'9') ('\u09E6' + (it - '0')) else it }.joinToString("")
        else s

    fun formatDuration(ms: Int): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%d:%02d", minutes, seconds)
        }
    }

    fun repeatLabel(repeatCount: Int): String =
        if (repeatCount == 0) "∞" else "${bnNum(repeatCount)}x"

    fun speedLabel(speed: Float): String = when (speed) {
        0.75f -> "0.75x"
        1.25f -> "1.25x"
        1.5f -> "1.5x"
        else -> "1.0x"
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format("%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format("%.1f MB", mb)
        return String.format("%.2f GB", mb / 1024.0)
    }

    fun latinDigits(s: String): String {
        val b = StringBuilder(s.length)
        for (ch in s) {
            if (ch in '\u09E6'..'\u09EF') b.append(('0' + (ch - '\u09E6')))
            else b.append(ch)
        }
        return b.toString()
    }

    fun bookmarkKey(surah: Int, ayah: Int): String = "b$surah:$ayah"

    fun shareText(surah: Surah, ayah: Ayah): String =
        "${ayah.ar}\n\n${ayah.bn}\n\n(সূরা ${surah.bn} ${bnNum(ayah.surah)}:${bnNum(ayah.num)})"
}
