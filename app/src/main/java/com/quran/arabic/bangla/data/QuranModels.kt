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
data class UserPreferences(
    val setupCompleted: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val arabicFont: ArabicFontOption = ArabicFontOption.AMIRI_QURAN,
    val showBangla: Boolean = true,
    val showEnglish: Boolean = false,
    val keepScreenOn: Boolean = false,
    val arabicFontSize: Int = QuranConstants.DEFAULT_ARABIC_SIZE,
    val textFontSize: Int = QuranConstants.DEFAULT_TEXT_SIZE,
    val lastSurah: Int = 0,
    val lastAyah: Int = 1,
    val reciterId: String = QuranConstants.DEFAULT_RECITER_ID,
    val audioMode: AudioMode = AudioMode.ARABIC_ONLY,
    val repeatCount: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val sleepTimer: SleepTimerOption = SleepTimerOption.OFF,
    val primaryTafsirSlug: String = QuranConstants.DEFAULT_PRIMARY_TAFSIR,
    val secondaryTafsirSlug: String = QuranConstants.DEFAULT_SECONDARY_TAFSIR,
    val tafsirDisplayMode: TafsirDisplayMode = TafsirDisplayMode.PRIMARY,
    val bookmarks: Set<String> = emptySet(),
    val bookmarkMeta: Map<String, BookmarkMeta> = emptyMap()
)

@Immutable
data class PlaybackState(
    val isPlaying: Boolean = false,
    val surah: Int = 0,
    val ayah: Int = 0,
    val isBanglaSurahAudio: Boolean = false,
    val currentRepeat: Int = 1,
    val sleepRemainingSeconds: Int = 0
)

@Immutable
data class DownloadState(
    val isDownloading: Boolean = false,
    val track: AudioTrack = AudioTrack.ARABIC,
    val activeSurahId: Int = 0,
    val isAllQuran: Boolean = false,
    val completedFiles: Int = 0,
    val totalFiles: Int = 0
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
            title = "আরবি উসমানী টেক্সট (Uthmani Script)",
            description = "The Noble Qur'an Encyclopedia (quranenc.com), via quran-json 3.1.2 (CC BY-SA 4.0)। উন্মুক্ত তানউইন Unicode U+08F0–U+08F2-এ ম্যাপ করা।",
            url = "https://quranenc.com"
        ),
        SourceItem(
            title = "বাংলা ও ইংরেজি অনুবাদ",
            description = "বাংলা: মুহিউদ্দীন খান (via tanzil.net) · ইংরেজি: Saheeh International (via tanzil.net)",
            url = "https://tanzil.net"
        ),
        SourceItem(
            title = "তাফসীর সংগ্রহ (বাংলা, আরবি, ইংরেজি)",
            description = "তাফসীর আহসানুল বায়ান, ইবনে কাছীর, ড. আবু বকর জাকারিয়া, ফাতহুল মাজীদ, আল-মুখতাসার, মুয়াসসার (spa5k/tafsir_api · jsDelivr CDN)।",
            url = "https://github.com/spa5k/tafsir_api"
        ),
        SourceItem(
            title = "আরবি তেলাওয়াত অডিও",
            description = "EveryAyah — আয়াত-ভিত্তিক বিশ্বস্ত তেলাওয়াত সংগ্রহ (Alafasy, Husary, Minshawy, Abdul Basit, As-Sudais)।",
            url = "https://everyayah.com"
        ),
        SourceItem(
            title = "বাংলা অনুবাদসহ পূর্ণ সূরা অডিও",
            description = "Internet Archive — মিশারী রশিদ আল-আফাসী ও ইসলামিক ফাউন্ডেশন বাংলা অনুবাদ অডিও (১১৪টি সূরা)।",
            url = ARCHIVE_BANGLA_AUDIO_PAGE
        ),
        SourceItem(
            title = "Amiri Quran ও অতিরিক্ত ফন্ট",
            description = "Amiri Quran (Khaled Hosny), Amiri, Scheherazade New, Lateef, Noto Naskh Arabic, Harmattan ও Noto Sans Bengali (SIL OFL 1.1)।",
            url = "https://fonts.google.com"
        ),
        SourceItem(
            title = "প্রজেক্ট ওপেন সোর্স রিপোজিটরি",
            description = "Quran Android App (GitHub)।",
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
