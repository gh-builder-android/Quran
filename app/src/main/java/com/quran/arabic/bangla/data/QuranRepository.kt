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

class QuranRepository(context: Context) {
    private val appContext = context.applicationContext

    @Volatile
    private var cachedSurahs: List<Surah>? = null

    private val numericRegex = Regex("\\d{1,3}(\\s*[:ঃ]\\s*\\d{1,3})?")
    private val colonSplitRegex = Regex("\\s*[:ঃ]\\s*")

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

    suspend fun search(surahs: List<Surah>, query: String): List<HomeRow> = withContext(Dispatchers.Default) {
        val rows = ArrayList<HomeRow>()
        val normalized = QuranText.latinDigits(query).lowercase(Locale.US)

        if (numericRegex.matches(normalized)) {
            val parts = normalized.split(colonSplitRegex)
            val s = parts[0].toInt()
            if (s in 1..114) {
                val surah = surahs[s - 1]
                if (parts.size == 1) {
                    rows.add(surah.toHomeRow())
                } else {
                    val a = parts[1].toInt()
                    if (a in 1..surah.count) {
                        val ayah = surah.ayahs[a - 1]
                        rows.add(ayah.toHomeRow(surah.bn))
                    }
                }
            }
        } else {
            for (surah in surahs) {
                coroutineContext.ensureActive()
                if (surah.bn.contains(query) ||
                    surah.en.lowercase(Locale.US).contains(normalized) ||
                    surah.ar.contains(query)
                ) {
                    rows.add(surah.toHomeRow())
                }
            }
            if (query.length >= 2) {
                val first = query[0]
                val isArabic = first in '\u0600'..'\u06FF'
                val plainQuery = QuranText.plain(query)
                outer@ for (surah in surahs) {
                    for (ayah in surah.ayahs) {
                        coroutineContext.ensureActive()
                        if (rows.size >= QuranConstants.MAX_SEARCH_RESULTS) break@outer
                        val hit = if (isArabic) {
                            val p = ayah.plain ?: QuranText.plain(ayah.ar).also { ayah.plain = it }
                            plainQuery.isNotEmpty() && p.contains(plainQuery)
                        } else {
                            ayah.bn.contains(query) || ayah.en.lowercase(Locale.US).contains(normalized)
                        }
                        if (hit) {
                            rows.add(ayah.toHomeRow(surah.bn))
                        }
                    }
                }
            }
        }
        rows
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
