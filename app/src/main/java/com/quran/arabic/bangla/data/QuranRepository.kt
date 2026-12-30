package com.quran.arabic.bangla.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.Locale
import kotlin.coroutines.coroutineContext

data class SurahSearchCount(
    val surahId: Int,
    val surahNameBn: String,
    val count: Int
)

data class SearchSummary(
    val query: String = "",
    val rows: List<HomeRow> = emptyList(),
    val totalAyahMatches: Int = 0,
    val totalSurahNameMatches: Int = 0,
    val perSurahCounts: List<SurahSearchCount> = emptyList()
)

class QuranRepository(context: Context) {
    private val appContext = context.applicationContext

    @Volatile
    private var cachedSurahs: List<Surah>? = null

    private val numericRegex = Regex("\\d{1,3}(\\s*[:ঃ]\\s*\\d{1,3})?")
    private val colonSplitRegex = Regex("\\s*[:ঃ]\\s*")
    private val whitespaceRegex = Regex("\\s+")

    suspend fun loadSurahs(): List<Surah> {
        cachedSurahs?.let { return it }
        return withContext(Dispatchers.IO) {
            synchronized(this@QuranRepository) {
                cachedSurahs?.let { return@withContext it }
                val ayahBuckets = ArrayList<MutableList<Ayah>>()
                val rawSurahs = readRows("surahs.tsv")
                repeat(rawSurahs.size) { ayahBuckets.add(ArrayList()) }

                for (f in readRows("quran.tsv")) {
                    val surahId = f[0].toInt()
                    val ayahNum = f[1].toInt()
                    ayahBuckets[surahId - 1].add(
                        Ayah(
                            surah = surahId,
                            num = ayahNum,
                            ar = f[2],
                            bn = f[3],
                            en = f[4]
                        )
                    )
                }

                val list = rawSurahs.mapIndexed { idx, f ->
                    val id = f[0].toInt()
                    val count = f[6].toInt()
                    val ayahs = ayahBuckets[idx]
                    if (ayahs.size != count) {
                        throw IOException("Broken data in surah $id")
                    }
                    Surah(
                        id = id,
                        count = count,
                        ar = f[1],
                        bn = f[2],
                        en = f[3],
                        meaning = f[4],
                        meccan = f[5] == "meccan",
                        ayahs = ayahs
                    )
                }

                val total = list.sumOf { it.count }
                if (list.size != 114 || total != 6236) {
                    throw IOException("Quran data is incomplete")
                }

                cachedSurahs = list
                list
            }
        }
    }

    suspend fun loadLicensesText(): String = withContext(Dispatchers.IO) {
        try {
            appContext.assets.open("licenses.txt").bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Full-word multi-language search across all 114 surahs and 6,236 ayahs.
     * Computes exact total matches and per-surah match breakdown without truncating counts.
     */
    suspend fun searchDetailed(surahs: List<Surah>, rawQuery: String): SearchSummary = withContext(Dispatchers.Default) {
        val query = rawQuery.trim()
        if (query.isEmpty()) return@withContext SearchSummary()

        val rows = ArrayList<HomeRow>()
        val perSurah = ArrayList<SurahSearchCount>()
        var surahNameHits = 0
        var totalAyahHits = 0

        val normalized = QuranText.latinDigits(query).lowercase(Locale.US)

        if (numericRegex.matches(normalized)) {
            val parts = normalized.split(colonSplitRegex)
            val s = parts[0].toInt()
            if (s in 1..114) {
                val surah = surahs[s - 1]
                if (parts.size == 1) {
                    rows.add(surah.toHomeRow())
                    surahNameHits = 1
                } else {
                    val a = parts[1].toInt()
                    if (a in 1..surah.count) {
                        val ayah = surah.ayahs[a - 1]
                        rows.add(ayah.toHomeRow(surah.bn))
                        totalAyahHits = 1
                        perSurah.add(SurahSearchCount(surah.id, surah.bn, 1))
                    }
                }
            }
            return@withContext SearchSummary(
                query = query,
                rows = rows,
                totalAyahMatches = totalAyahHits,
                totalSurahNameMatches = surahNameHits,
                perSurahCounts = perSurah
            )
        }

        // Common alias shortcut for Ayatul Kursi
        val lowered = query.lowercase(Locale.US)
        if (query.contains("আয়াতুল কুরসি") || query.contains("আয়াতুল কুরসী") || lowered.contains("ayatul kursi")) {
            val baqarah = surahs[1]
            rows.add(baqarah.ayahs[254].toHomeRow(baqarah.bn))
            return@withContext SearchSummary(
                query = query,
                rows = rows,
                totalAyahMatches = 1,
                perSurahCounts = listOf(SurahSearchCount(baqarah.id, baqarah.bn, 1))
            )
        }

        // 1. Surah name / meaning matches
        for (surah in surahs) {
            coroutineContext.ensureActive()
            if (surah.bn.contains(query) ||
                surah.meaning.contains(query) ||
                surah.en.lowercase(Locale.US).contains(normalized) ||
                surah.ar.contains(query)
            ) {
                rows.add(surah.toHomeRow())
                surahNameHits++
            }
        }

        // 2. Full-text ayah search across all 6,236 ayahs (supports multi-word Bangla/English AND queries)
        val isArabic = query.any { it in '\u0600'..'\u06FF' }
        val plainQuery = if (isArabic) QuranText.plain(query) else ""
        val terms = if (!isArabic) {
            query.split(whitespaceRegex).filter { it.isNotBlank() }
        } else {
            emptyList()
        }
        val lowerTerms = terms.map { it.lowercase(Locale.US) }

        val allowAyahSearch = isArabic || query.length >= 2
        if (allowAyahSearch) {
            for (surah in surahs) {
                var surahCount = 0
                for (ayah in surah.ayahs) {
                    coroutineContext.ensureActive()
                    val hit = if (isArabic) {
                        val p = ayah.plain ?: QuranText.plain(ayah.ar).also { ayah.plain = it }
                        plainQuery.isNotEmpty() && p.contains(plainQuery)
                    } else {
                        val matchesBangla = terms.all { term -> ayah.bn.contains(term) }
                        val matchesEnglish = if (!matchesBangla) {
                            val enLow = ayah.en.lowercase(Locale.US)
                            lowerTerms.all { term -> enLow.contains(term) }
                        } else false
                        matchesBangla || matchesEnglish
                    }
                    if (hit) {
                        surahCount++
                        totalAyahHits++
                        if (rows.size < QuranConstants.MAX_SEARCH_RESULTS) {
                            rows.add(ayah.toHomeRow(surah.bn))
                        }
                    }
                }
                if (surahCount > 0) {
                    perSurah.add(SurahSearchCount(surah.id, surah.bn, surahCount))
                }
            }
        }

        SearchSummary(
            query = query,
            rows = rows,
            totalAyahMatches = totalAyahHits,
            totalSurahNameMatches = surahNameHits,
            perSurahCounts = perSurah.sortedByDescending { it.count }
        )
    }

    private fun readRows(assetName: String): List<List<String>> {
        val out = ArrayList<List<String>>()
        BufferedReader(InputStreamReader(appContext.assets.open(assetName), Charsets.UTF_8)).use { reader ->
            var line: String? = reader.readLine()
            while (line != null) {
                out.add(line.split('\t'))
                line = reader.readLine()
            }
        }
        return out
    }
}

fun Surah.toHomeRow(): HomeRow = HomeRow(
    key = "surah_$id",
    badge = QuranText.bnNum(id),
    title = bn,
    subtitle = "${if (meccan) "মাক্কী" else "মাদানী"} · ${QuranText.bnNum(count)} আয়াত · $meaning",
    arabic = ar,
    surah = id,
    ayah = 1
)

fun Ayah.toHomeRow(surahBn: String): HomeRow = HomeRow(
    key = "ayah_${surah}_$num",
    badge = QuranText.bnNum(num),
    title = "$surahBn ${QuranText.bnNum(surah)}:${QuranText.bnNum(num)}",
    subtitle = bn,
    arabic = null,
    surah = surah,
    ayah = num
)
