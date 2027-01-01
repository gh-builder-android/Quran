package com.quran.arabic.bangla.data.tajweed

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.text.AnnotatedString
import com.quran.arabic.bangla.data.Surah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object TajweedRepositoryHolder {
    @Volatile
    private var instance: TajweedRepository? = null

    fun get(context: Context): TajweedRepository {
        instance?.let { return it }
        return synchronized(this) {
            instance ?: TajweedRepository(context.applicationContext).also { instance = it }
        }
    }
}

/**
 * Manages offline QUL / Quran.com v4 Tajweed storage, background LRU caching,
 * zero-permission local SQLite/JSON import, and honest device-level benchmarks.
 */
class TajweedRepository(private val appContext: Context) {
    private val db = TajweedDatabaseHelper(appContext)

    // In-memory LRU caches for buttery-smooth LazyColumn scrolling
    private val parsedSurahCache = LruCache<Int, Map<Int, ParsedTajweedAyah>>(12)
    private val annotatedAyahCache = LruCache<String, AnnotatedString>(1200)

    private val _dbVersion = MutableStateFlow(0)
    val dbVersion: StateFlow<Int> = _dbVersion.asStateFlow()

    private val _downloadState = MutableStateFlow(TajweedDownloadState())
    val downloadState: StateFlow<TajweedDownloadState> = _downloadState.asStateFlow()

    @Volatile
    private var cancelRequested = false

    @Volatile
    private var suppressAutoSeed = false

    private val seedLock = Any()

    /**
     * Automatically populates the local indexed SQLite database from the pre-bundled
     * `assets/uthmani_tajweed.tsv` (6,236 official Quran.com API v4 verses) on first use.
     * Runs safely off the main thread and never overwrites user-imported QUL data.
     */
    suspend fun ensureBundledSeeded(force: Boolean = false): Int = withContext(Dispatchers.IO) {
        if (!force && suppressAutoSeed) return@withContext 0
        synchronized(seedLock) {
            if (!force) {
                val stats = db.getStats()
                if (stats.verseCount >= 6236 || (stats.verseCount > 0 && !stats.sourceSummary.contains(SOURCE_BUNDLED_LABEL))) {
                    return@withContext 0
                }
            }
            val rows = ArrayList<TajweedVerseRow>(6236)
            BufferedReader(InputStreamReader(appContext.assets.open(BUNDLED_ASSET_NAME), Charsets.UTF_8)).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    if (line.isNotBlank()) {
                        val firstTab = line.indexOf('\t')
                        val secondTab = if (firstTab >= 0) line.indexOf('\t', firstTab + 1) else -1
                        if (firstTab > 0 && secondTab > firstTab) {
                            val s = line.substring(0, firstTab).toIntOrNull()
                            val a = line.substring(firstTab + 1, secondTab).toIntOrNull()
                            val rawTagged = line.substring(secondTab + 1)
                            if (s != null && a != null && s in 1..114 && a >= 1 && rawTagged.isNotBlank()) {
                                rows.add(
                                    TajweedVerseRow(
                                        surahId = s,
                                        ayahNum = a,
                                        textUthmani = TajweedParser.stripMarkupOnly(rawTagged),
                                        textTajweed = rawTagged,
                                        source = SOURCE_BUNDLED_LABEL
                                    )
                                )
                            }
                        }
                    }
                    line = reader.readLine()
                }
            }
            if (rows.isNotEmpty()) {
                db.upsertVerses(rows)
                suppressAutoSeed = false
                synchronized(parsedSurahCache) { parsedSurahCache.evictAll() }
                synchronized(annotatedAyahCache) { annotatedAyahCache.evictAll() }
                TajweedPreferences.setLastSource(appContext, SOURCE_BUNDLED_LABEL)
                _dbVersion.value += 1
            }
            rows.size
        }
    }

    suspend fun getStats(): TajweedDbStats = withContext(Dispatchers.IO) {
        ensureBundledSeeded()
        db.getStats()
    }

    suspend fun getDownloadedSurahIds(): Set<Int> = withContext(Dispatchers.IO) {
        ensureBundledSeeded()
        db.getDownloadedSurahIds()
    }

    suspend fun loadSurahAnnotated(
        surahId: Int,
        isDark: Boolean
    ): Map<Int, AnnotatedString> = withContext(Dispatchers.IO) {
        ensureBundledSeeded()
        val parsedMap = getOrLoadParsedSurah(surahId)
        if (parsedMap.isEmpty()) return@withContext emptyMap()
        val result = HashMap<Int, AnnotatedString>(parsedMap.size)
        for ((ayahNum, parsed) in parsedMap) {
            val cacheKey = "${surahId}_${ayahNum}_$isDark"
            val cached = synchronized(annotatedAyahCache) { annotatedAyahCache.get(cacheKey) }
            if (cached != null) {
                result[ayahNum] = cached
            } else {
                val annotated = TajweedParser.toAnnotatedString(parsed, isDark)
                synchronized(annotatedAyahCache) { annotatedAyahCache.put(cacheKey, annotated) }
                result[ayahNum] = annotated
            }
        }
        result
    }

    suspend fun getSampleAyahAnnotated(
        surahId: Int,
        ayahNum: Int,
        isDark: Boolean
    ): AnnotatedString? = withContext(Dispatchers.IO) {
        val cacheKey = "${surahId}_${ayahNum}_$isDark"
        synchronized(annotatedAyahCache) { annotatedAyahCache.get(cacheKey) }?.let { return@withContext it }
        val row = db.getVerse(surahId, ayahNum) ?: return@withContext null
        val parsed = TajweedParser.parse(row.surahId, row.ayahNum, row.textTajweed, row.source)
        val annotated = TajweedParser.toAnnotatedString(parsed, isDark)
        synchronized(annotatedAyahCache) { annotatedAyahCache.put(cacheKey, annotated) }
        annotated
    }

    private fun getOrLoadParsedSurah(surahId: Int): Map<Int, ParsedTajweedAyah> {
        synchronized(parsedSurahCache) { parsedSurahCache.get(surahId) }?.let { return it }
        val rows = db.getVersesForSurah(surahId)
        if (rows.isEmpty()) return emptyMap()
        val map = HashMap<Int, ParsedTajweedAyah>(rows.size)
        for (row in rows) {
            val parsed = TajweedParser.parse(row.surahId, row.ayahNum, row.textTajweed, row.source)
            map[row.ayahNum] = parsed
        }
        synchronized(parsedSurahCache) { parsedSurahCache.put(surahId, map) }
        return map
    }

    fun cancelDownload() {
        cancelRequested = true
    }

    /**
     * Downloads official Quran.com API v4 (`uthmani_tajweed`) verses into local indexed SQLite.
     * Can fetch a single surah (fast check) or all 114 surahs for full offline reading.
     */
    suspend fun downloadFromQuranComApi(surahIds: List<Int>): Result<Int> = withContext(Dispatchers.IO) {
        if (_downloadState.value.isRunning) {
            return@withContext Result.failure(IllegalStateException("ডাউনলোড ইতিমধ্যে চলছে"))
        }
        cancelRequested = false
        val total = surahIds.size
        var savedVerses = 0
        _downloadState.value = TajweedDownloadState(
            isRunning = true,
            completedSurahs = 0,
            totalSurahs = total,
            statusText = "অফিশিয়াল তাজবিদ ডেটা ডাউনলোড শুরু হচ্ছে..."
        )
        try {
            for ((index, surahId) in surahIds.withIndex()) {
                currentCoroutineContext().ensureActive()
                if (cancelRequested) {
                    _downloadState.value = TajweedDownloadState(
                        isRunning = false,
                        completedSurahs = index,
                        totalSurahs = total,
                        statusText = "ডাউনলোড বাতিল করা হয়েছে"
                    )
                    return@withContext Result.failure(CancellationException("Cancelled"))
                }
                val rows = fetchChapterFromApi(surahId)
                if (rows.isNotEmpty()) {
                    db.upsertVerses(rows)
                    savedVerses += rows.size
                    synchronized(parsedSurahCache) { parsedSurahCache.remove(surahId) }
                    synchronized(annotatedAyahCache) { annotatedAyahCache.evictAll() }
                }
                _downloadState.value = TajweedDownloadState(
                    isRunning = true,
                    completedSurahs = index + 1,
                    totalSurahs = total,
                    statusText = "সূরা $surahId সম্পন্ন (${index + 1}/$total)"
                )
            }
            TajweedPreferences.setLastSource(appContext, "Quran.com API v4 (uthmani_tajweed)")
            _dbVersion.value += 1
            _downloadState.value = TajweedDownloadState(
                isRunning = false,
                completedSurahs = total,
                totalSurahs = total,
                statusText = "সম্পন্ন: $savedVerses টি আয়াত লোকাল SQLite-এ সংরক্ষিত হয়েছে"
            )
            Result.success(savedVerses)
        } catch (ce: CancellationException) {
            _downloadState.value = TajweedDownloadState(
                isRunning = false,
                statusText = "ডাউনলোড বাতিল করা হয়েছে"
            )
            Result.failure(ce)
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "নেটওয়ার্ক ত্রুটি"
            _downloadState.value = TajweedDownloadState(
                isRunning = false,
                statusText = "ডাউনলোড ব্যর্থ",
                errorText = msg
            )
            Result.failure(e)
        }
    }

    private fun fetchChapterFromApi(surahId: Int): List<TajweedVerseRow> {
        val url = URL("$API_BASE?chapter_number=$surahId")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "BanglaQuranAndroid/1.0")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code (সূরা $surahId)")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseQuranComVersesJson(body, SOURCE_QURAN_COM_V4)
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Imports a user-selected QUL (`qul.tarteel.ai`) SQLite (`.db`/`.sqlite`) or JSON (`.json`) file
     * using Android's zero-permission document URI. Keeps every Arabic character verbatim.
     */
    suspend fun importFromUri(uri: Uri): Result<Pair<Int, Int>> = withContext(Dispatchers.IO) {
        val tempFile = File(appContext.cacheDir, "qul_import_temp_${System.currentTimeMillis()}")
        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalArgumentException("ফাইলটি খোলা যায়নি"))
            input.use { src ->
                FileOutputStream(tempFile).use { dst -> src.copyTo(dst) }
            }
            if (tempFile.length() == 0L) {
                return@withContext Result.failure(IllegalArgumentException("ফাইলটি খালি"))
            }

            val isSqlite = isSqliteFile(tempFile)
            val (verseCount, wordCount) = if (isSqlite) {
                importFromSqliteFile(tempFile)
            } else {
                val text = tempFile.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val rows = parseFlexibleJson(text, SOURCE_QUL_IMPORT)
                if (rows.isEmpty()) {
                    return@withContext Result.failure(IllegalArgumentException("সমর্থিত JSON বা SQLite ফরম্যাট পাওয়া যায়নি"))
                }
                db.upsertVerses(rows)
                rows.size to 0
            }

            synchronized(parsedSurahCache) { parsedSurahCache.evictAll() }
            synchronized(annotatedAyahCache) { annotatedAyahCache.evictAll() }
            TajweedPreferences.setLastSource(
                appContext,
                if (isSqlite) "QUL SQLite ইমপোর্ট" else "QUL JSON ইমপোর্ট"
            )
            _dbVersion.value += 1
            Result.success(verseCount to wordCount)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    private fun isSqliteFile(file: File): Boolean {
        val header = ByteArray(16)
        file.inputStream().use { s ->
            val read = s.read(header)
            if (read < 15) return false
        }
        return String(header, 0, 15, Charsets.US_ASCII) == "SQLite format 3"
    }

    private fun importFromSqliteFile(file: File): Pair<Int, Int> {
        val extDb = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        val importedVerses = ArrayList<TajweedVerseRow>()
        val importedWords = ArrayList<TajweedWordRow>()
        try {
            val tables = HashSet<String>()
            extDb.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null).use { c ->
                while (c.moveToNext()) tables.add(c.getString(0).lowercase())
            }

            val verseTable = listOf("verses", "ayahs", "quran_verses", "quran").firstOrNull { it in tables }
            if (verseTable != null) {
                val cols = readTableColumns(extDb, verseTable)
                val keyCol = firstPresent(cols, "verse_key", "key")
                val surahCol = firstPresent(cols, "surah_number", "surah_id", "chapter_id", "surah", "sura")
                val ayahCol = firstPresent(cols, "ayah_number", "verse_number", "ayah_num", "ayah", "aya")
                val tajweedCol = firstPresent(cols, "text_uthmani_tajweed", "text_tajweed", "tajweed_text", "tajweed")
                val textCol = firstPresent(cols, "text_qpc_hafs", "text_uthmani", "text", "uthmani", "ayah_text")

                val selectCols = listOfNotNull(keyCol, surahCol, ayahCol, tajweedCol, textCol).distinct()
                if (selectCols.isNotEmpty() && (tajweedCol != null || textCol != null)) {
                    extDb.rawQuery("SELECT ${selectCols.joinToString(",")} FROM $verseTable", null).use { c ->
                        while (c.moveToNext()) {
                            val pair = extractSurahAyah(c, selectCols, keyCol, surahCol, ayahCol) ?: continue
                            val rawTajweed = tajweedCol?.let { colVal(c, selectCols, it) }
                            val rawPlain = textCol?.let { colVal(c, selectCols, it) }
                            val bestTagged = when {
                                !rawTajweed.isNullOrBlank() -> rawTajweed
                                !rawPlain.isNullOrBlank() -> rawPlain
                                else -> continue
                            }
                            val plain = if (!rawPlain.isNullOrBlank() && !rawPlain.contains('<')) {
                                rawPlain
                            } else {
                                TajweedParser.stripMarkupOnly(bestTagged)
                            }
                            importedVerses.add(
                                TajweedVerseRow(
                                    surahId = pair.first,
                                    ayahNum = pair.second,
                                    textUthmani = plain,
                                    textTajweed = bestTagged,
                                    source = SOURCE_QUL_IMPORT
                                )
                            )
                        }
                    }
                }
            }

            if ("words" in tables) {
                val cols = readTableColumns(extDb, "words")
                val keyCol = firstPresent(cols, "verse_key")
                val surahCol = firstPresent(cols, "surah_number", "surah_id", "surah")
                val ayahCol = firstPresent(cols, "ayah_number", "ayah_num", "ayah")
                val posCol = firstPresent(cols, "word_index", "position", "word", "id")
                val tajweedCol = firstPresent(cols, "text_uthmani_tajweed", "text_tajweed")
                val textCol = firstPresent(cols, "text", "text_uthmani", "text_qpc_hafs")
                val selectCols = listOfNotNull(keyCol, surahCol, ayahCol, posCol, tajweedCol, textCol).distinct()
                if (posCol != null && (textCol != null || tajweedCol != null)) {
                    extDb.rawQuery("SELECT ${selectCols.joinToString(",")} FROM words", null).use { c ->
                        while (c.moveToNext()) {
                            val pair = extractSurahAyah(c, selectCols, keyCol, surahCol, ayahCol) ?: continue
                            val pos = colVal(c, selectCols, posCol)?.toIntOrNull() ?: continue
                            val wTaj = tajweedCol?.let { colVal(c, selectCols, it) }
                            val wText = textCol?.let { colVal(c, selectCols, it) } ?: wTaj?.let { TajweedParser.stripMarkupOnly(it) } ?: continue
                            importedWords.add(TajweedWordRow(pair.first, pair.second, pos, wText, wTaj))
                        }
                    }
                }
            }

            // If QUL SQLite only supplied `words` without a `verses` table, leave verses untouched
            if (importedVerses.isEmpty() && importedWords.isEmpty()) {
                throw IllegalArgumentException("SQLite ফাইলে verses বা words টেবিল পাওয়া যায়নি")
            }
            db.upsertVerses(importedVerses, importedWords)
            return importedVerses.size to importedWords.size
        } finally {
            extDb.close()
        }
    }

    private fun readTableColumns(db: SQLiteDatabase, table: String): Set<String> {
        val cols = HashSet<String>()
        db.rawQuery("PRAGMA table_info($table)", null).use { c ->
            while (c.moveToNext()) cols.add(c.getString(1).lowercase())
        }
        return cols
    }

    private fun firstPresent(cols: Set<String>, vararg candidates: String): String? =
        candidates.firstOrNull { it in cols }

    private fun colVal(c: android.database.Cursor, cols: List<String>, name: String): String? {
        val idx = cols.indexOf(name)
        return if (idx >= 0 && !c.isNull(idx)) c.getString(idx) else null
    }

    private fun extractSurahAyah(
        c: android.database.Cursor,
        cols: List<String>,
        keyCol: String?,
        surahCol: String?,
        ayahCol: String?
    ): Pair<Int, Int>? {
        if (keyCol != null) {
            val k = colVal(c, cols, keyCol)
            val parsed = parseVerseKey(k)
            if (parsed != null) return parsed
        }
        if (surahCol != null && ayahCol != null) {
            val s = colVal(c, cols, surahCol)?.toIntOrNull()
            val a = colVal(c, cols, ayahCol)?.toIntOrNull()
            if (s != null && a != null && s in 1..114 && a >= 1) return s to a
        }
        return null
    }

    private fun parseFlexibleJson(body: String, source: String): List<TajweedVerseRow> {
        val trimmed = body.trim()
        if (trimmed.startsWith('[')) {
            return parseJsonVerseArray(JSONArray(trimmed), source)
        }
        val obj = JSONObject(trimmed)
        if (obj.has("verses")) {
            return parseQuranComVersesJson(trimmed, source)
        }
        // Key-value map format like {"1:1": {"text": "..."}} or {"1:1": "..."}
        val out = ArrayList<TajweedVerseRow>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val pair = parseVerseKey(key) ?: continue
            val value = obj.get(key)
            val rawText = when (value) {
                is String -> value
                is JSONObject -> value.optString("text_uthmani_tajweed").ifBlank {
                    value.optString("text_tajweed").ifBlank {
                        value.optString("text_qpc_hafs").ifBlank {
                            value.optString("text_uthmani").ifBlank { value.optString("text") }
                        }
                    }
                }
                else -> ""
            }
            if (rawText.isBlank()) continue
            out.add(
                TajweedVerseRow(
                    surahId = pair.first,
                    ayahNum = pair.second,
                    textUthmani = TajweedParser.stripMarkupOnly(rawText),
                    textTajweed = rawText,
                    source = source
                )
            )
        }
        return out
    }

    private fun parseQuranComVersesJson(body: String, source: String): List<TajweedVerseRow> {
        val root = JSONObject(body)
        val arr = root.optJSONArray("verses") ?: return emptyList()
        return parseJsonVerseArray(arr, source)
    }

    private fun parseJsonVerseArray(arr: JSONArray, source: String): List<TajweedVerseRow> {
        val out = ArrayList<TajweedVerseRow>(arr.length())
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val pair = parseVerseKey(item.optString("verse_key"))
                ?: run {
                    val s = item.optInt("surah", item.optInt("chapter_id", 0))
                    val a = item.optInt("ayah", item.optInt("verse_number", 0))
                    if (s in 1..114 && a >= 1) s to a else null
                }
                ?: continue
            val rawTajweed = item.optString("text_uthmani_tajweed").ifBlank {
                item.optString("text_tajweed").ifBlank {
                    item.optString("text_qpc_hafs").ifBlank {
                        item.optString("text_uthmani").ifBlank { item.optString("text") }
                    }
                }
            }
            if (rawTajweed.isBlank()) continue
            val plain = item.optString("text_uthmani").takeIf { it.isNotBlank() && !it.contains('<') }
                ?: TajweedParser.stripMarkupOnly(rawTajweed)
            out.add(
                TajweedVerseRow(
                    surahId = pair.first,
                    ayahNum = pair.second,
                    textUthmani = plain,
                    textTajweed = rawTajweed,
                    source = source
                )
            )
        }
        return out
    }

    private fun parseVerseKey(key: String?): Pair<Int, Int>? {
        if (key.isNullOrBlank()) return null
        val parts = key.trim().split(':')
        if (parts.size != 2) return null
        val s = parts[0].toIntOrNull() ?: return null
        val a = parts[1].toIntOrNull() ?: return null
        return if (s in 1..114 && a >= 1) s to a else null
    }

    suspend fun runIntegrityAudit(surahs: List<Surah>): TextIntegrityReport = withContext(Dispatchers.IO) {
        TajweedParser.auditAgainstBundledQuran(surahs, db)
    }

    /**
     * Honest device-level benchmark comparing:
     * 1) Cold indexed SQLite query (`idx_verses_surah`)
     * 2) Warm LRU cache hit
     * 3) Streaming scan of bundled `assets/quran.tsv` for the same surah
     */
    suspend fun runBenchmark(surahId: Int): TajweedBenchmarkResult? = withContext(Dispatchers.IO) {
        synchronized(parsedSurahCache) { parsedSurahCache.remove(surahId) }
        val t0 = System.nanoTime()
        val sqliteRows = db.getVersesForSurah(surahId)
        val sqliteNs = System.nanoTime() - t0
        if (sqliteRows.isEmpty()) return@withContext null

        // Prime LRU cache once, then measure warm read
        val parsed = getOrLoadParsedSurah(surahId)
        val t1 = System.nanoTime()
        val cached = synchronized(parsedSurahCache) { parsedSurahCache.get(surahId) }
        val cacheNs = System.nanoTime() - t1
        if (cached == null || parsed.isEmpty()) return@withContext null

        val prefix = "$surahId\t"
        val t2 = System.nanoTime()
        BufferedReader(InputStreamReader(appContext.assets.open("quran.tsv"), Charsets.UTF_8)).use { reader ->
            var line = reader.readLine()
            while (line != null) {
                if (line.startsWith(prefix)) {
                    line.split('\t')
                }
                line = reader.readLine()
            }
        }
        val tsvNs = System.nanoTime() - t2

        TajweedBenchmarkResult(
            surahId = surahId,
            verseCount = sqliteRows.size,
            sqliteIndexedMs = sqliteNs / 1_000_000.0,
            lruCacheHitMs = cacheNs / 1_000_000.0,
            tsvScanMs = tsvNs / 1_000_000.0
        )
    }

    suspend fun clearDatabase() = withContext(Dispatchers.IO) {
        suppressAutoSeed = true
        db.clearAll()
        synchronized(parsedSurahCache) { parsedSurahCache.evictAll() }
        synchronized(annotatedAyahCache) { annotatedAyahCache.evictAll() }
        TajweedPreferences.setLastSource(appContext, "")
        _dbVersion.value += 1
        _downloadState.value = TajweedDownloadState(statusText = "তাজবিদ ডেটাবেজ খালি করা হয়েছে")
    }

    companion object {
        private const val BUNDLED_ASSET_NAME = "uthmani_tajweed.tsv"
        private const val SOURCE_BUNDLED_LABEL = "Quran.com API v4 (ইন-অ্যাপ)"
        private const val API_BASE = "https://api.quran.com/api/v4/quran/verses/uthmani_tajweed"
        private const val SOURCE_QURAN_COM_V4 = "Quran.com API v4"
        private const val SOURCE_QUL_IMPORT = "QUL Import"
    }
}
