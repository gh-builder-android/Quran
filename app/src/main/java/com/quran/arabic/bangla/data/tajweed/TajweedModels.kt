package com.quran.arabic.bangla.data.tajweed

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Tajweed rule categories aligned with QUL / Quran.com API v4 (`uthmani_tajweed`) class names.
 * Note: API v4 uses spellings such as `qalaqah` and `ikhafa` — both spellings are mapped here.
 */
enum class TajweedRule(
    val id: String,
    val titleBn: String,
    val descriptionBn: String,
    val lightColor: Color,
    val darkColor: Color,
    val exampleTag: String,
    val apiClasses: Set<String>
) {
    GHUNNAH(
        id = "ghunnah",
        titleBn = "গুননাহ",
        descriptionBn = "নূন বা মীম তাশদীদে ২ হরকত নাসিকা ধ্বনি",
        lightColor = Color(0xFF158000),
        darkColor = Color(0xFF5CE04A),
        exampleTag = "ghunnah",
        apiClasses = setOf("ghunnah")
    ),
    IDGHAM_GHUNNAH(
        id = "idgham_ghunnah",
        titleBn = "ইদগাম বা-গুন্নাহ",
        descriptionBn = "ইয়ানমু (ي ن م و) হরফে গুন্নাহসহ মিলিয়ে পড়া",
        lightColor = Color(0xFF158000),
        darkColor = Color(0xFF5CE04A),
        exampleTag = "idgham_ghunnah",
        apiClasses = setOf("idgham_ghunnah")
    ),
    IDGHAM_SHAFAWI(
        id = "idgham_shafawi",
        titleBn = "ইদগাম শাফাউয়ি",
        descriptionBn = "মীম সাকিনের পর মীম এলে গুন্নাহসহ মিলিয়ে পড়া",
        lightColor = Color(0xFF158000),
        darkColor = Color(0xFF5CE04A),
        exampleTag = "idgham_shafawi",
        apiClasses = setOf("idgham_shafawi")
    ),
    IDGHAM_NO_GHUNNAH(
        id = "idgham_wo_ghunnah",
        titleBn = "ইদগাম বেলা-গুন্নাহ",
        descriptionBn = "লাম (ل) ও রা (ر) তে গুন্নাহ ছাড়া মিলিয়ে পড়া",
        lightColor = Color(0xFF7D8984),
        darkColor = Color(0xFF8A9992),
        exampleTag = "idgham_wo_ghunnah",
        apiClasses = setOf("idgham_wo_ghunnah", "idgham_mutajanisayn", "idgham_mutaqaribayn")
    ),
    IKHFA(
        id = "ikhfa",
        titleBn = "ইখফা",
        descriptionBn = "নূন সাকিন বা তানউইনে গোপন ও গুন্নাহসহ পড়া",
        lightColor = Color(0xFFB5009B),
        darkColor = Color(0xFFF26BE0),
        exampleTag = "ikhafa",
        apiClasses = setOf("ikhafa", "ikhfa")
    ),
    IKHFA_SHAFAWI(
        id = "ikhfa_shafawi",
        titleBn = "ইখফা শাফাউয়ি",
        descriptionBn = "মীম সাকিনের পর বা (ب) এলে ঠোঁট আলতো রেখে গুন্নাহ",
        lightColor = Color(0xFFB5009B),
        darkColor = Color(0xFFF26BE0),
        exampleTag = "ikhafa_shafawi",
        apiClasses = setOf("ikhafa_shafawi", "ikhfa_shafawi")
    ),
    IQLAB(
        id = "iqlab",
        titleBn = "ইকলাব",
        descriptionBn = "নূন সাকিন বা তানউইনের পর বা (ب) এলে মীম-গুন্নাহ",
        lightColor = Color(0xFF0277BD),
        darkColor = Color(0xFF4FC3F7),
        exampleTag = "iqlab",
        apiClasses = setOf("iqlab")
    ),
    QALQALAH(
        id = "qalqalah",
        titleBn = "কলকলাহ",
        descriptionBn = "কুতুবু জাদ্দিন (ق ط ب ج د) সাকিন হলে প্রতিধ্বনি",
        lightColor = Color(0xFF0057D8),
        darkColor = Color(0xFF64A6FF),
        exampleTag = "qalaqah",
        apiClasses = setOf("qalaqah", "qalqalah")
    ),
    MADD_NORMAL(
        id = "madda_normal",
        titleBn = "মাদ্দে আসলী (স্বাভাবিক)",
        descriptionBn = "২ হরকত টেনে পড়া",
        lightColor = Color(0xFF8A4B08),
        darkColor = Color(0xFFE8A85A),
        exampleTag = "madda_normal",
        apiClasses = setOf("madda_normal")
    ),
    MADD_PERMISSIBLE(
        id = "madda_permissible",
        titleBn = "মাদ্দে জায়েয",
        descriptionBn = "২, ৪ বা ৬ হরকত (আরিদ/মুনফাসিল) টেনে পড়া",
        lightColor = Color(0xFFC85A00),
        darkColor = Color(0xFFFF9E44),
        exampleTag = "madda_permissible",
        apiClasses = setOf("madda_permissible")
    ),
    MADD_OBLIGATORY(
        id = "madda_obligatory",
        titleBn = "মাদ্দে ওয়াজিব",
        descriptionBn = "৪ বা ৫ হরকত টেনে পড়া",
        lightColor = Color(0xFFC62828),
        darkColor = Color(0xFFFF6B6B),
        exampleTag = "madda_obligatory",
        apiClasses = setOf("madda_obligatory", "madda_obligatory_mottasel", "madda_obligatory_monfasel")
    ),
    MADD_NECESSARY(
        id = "madda_necessary",
        titleBn = "মাদ্দে লাযিম",
        descriptionBn = "৬ হরকত অবশ্যই টেনে পড়া",
        lightColor = Color(0xFF8E0000),
        darkColor = Color(0xFFFF4D6D),
        exampleTag = "madda_necessary",
        apiClasses = setOf("madda_necessary")
    ),
    SILENT(
        id = "silent",
        titleBn = "হামযাতুল ওয়াসল / নীরব হরফ",
        descriptionBn = "সংযোগে অনুচ্চারিত হরফ, লাম শামসিয়া ও সাইলেন্ট চিহ্ন",
        lightColor = Color(0xFF8A9490),
        darkColor = Color(0xFF7B8B84),
        exampleTag = "ham_wasl",
        apiClasses = setOf("ham_wasl", "slnt", "laam_shamsiyah", "silent")
    );

    fun colorFor(isDark: Boolean): Color = if (isDark) darkColor else lightColor

    companion object {
        private val lookup: Map<String, TajweedRule> = buildMap {
            TajweedRule.entries.forEach { rule ->
                rule.apiClasses.forEach { key -> put(key.lowercase(), rule) }
            }
        }

        fun fromApiClass(rawClass: String): TajweedRule? {
            val normalized = rawClass.trim().lowercase().replace('-', '_')
            return lookup[normalized]
        }

        /** Compact grouped list for the legend UI (avoids repeating identical colors). */
        val LEGEND_GROUPS: List<TajweedLegendItem> = listOf(
            TajweedLegendItem("গুননাহ ও ইদগাম বা-গুন্নাহ", "নাসিকা ধ্বনি (২ হরকত)", GHUNNAH),
            TajweedLegendItem("ইখফা ও ইখফা শাফাউয়ি", "গোপন ও গুন্নাহসহ পড়া", IKHFA),
            TajweedLegendItem("ইকলাব", "নূন/তানউইনকে মীমে পরিবর্তন", IQLAB),
            TajweedLegendItem("কলকলাহ", "ق ط ب ج د সাকিনে প্রতিধ্বনি", QALQALAH),
            TajweedLegendItem("মাদ্দে আসলী (স্বাভাবিক)", "২ হরকত টান", MADD_NORMAL),
            TajweedLegendItem("মাদ্দে জায়েয", "২ / ৪ / ৬ হরকত টান", MADD_PERMISSIBLE),
            TajweedLegendItem("মাদ্দে ওয়াজিব", "৪ / ৫ হরকত টান", MADD_OBLIGATORY),
            TajweedLegendItem("মাদ্দে লাযিম", "৬ হরকত টান", MADD_NECESSARY),
            TajweedLegendItem("হামযাতুল ওয়াসল, লাম শামসিয়া ও নীরব হরফ", "মিলিয়ে পড়লে অনুচ্চারিত", SILENT)
        )
    }
}

@Immutable
data class TajweedLegendItem(
    val titleBn: String,
    val descriptionBn: String,
    val rule: TajweedRule
)

@Immutable
data class TajweedSpan(
    val start: Int,
    val end: Int,
    val rule: TajweedRule
)

@Immutable
data class ParsedTajweedAyah(
    val surahId: Int,
    val ayahNum: Int,
    val plainUthmaniText: String,
    val rawTaggedText: String,
    val spans: List<TajweedSpan>,
    val source: String
)

@Immutable
data class TajweedDbStats(
    val verseCount: Int = 0,
    val wordCount: Int = 0,
    val surahCount: Int = 0,
    val hasTaggedVerses: Boolean = false,
    val sourceSummary: String = "",
    val dbSizeBytes: Long = 0L
)

@Immutable
data class TajweedDownloadState(
    val isRunning: Boolean = false,
    val completedSurahs: Int = 0,
    val totalSurahs: Int = 114,
    val statusText: String = "",
    val errorText: String? = null
)

@Immutable
data class TextIntegrityReport(
    val checkedVerses: Int = 0,
    val exactMatches: Int = 0,
    val baseLetterMatches: Int = 0,
    val mismatches: Int = 0,
    val sampleNotes: List<String> = emptyList()
)

@Immutable
data class TajweedBenchmarkResult(
    val surahId: Int,
    val verseCount: Int,
    val sqliteIndexedMs: Double,
    val lruCacheHitMs: Double,
    val tsvScanMs: Double
)
