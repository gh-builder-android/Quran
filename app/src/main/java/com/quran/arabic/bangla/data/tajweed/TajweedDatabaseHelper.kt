package com.quran.arabic.bangla.data.tajweed

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class TajweedVerseRow(
    val surahId: Int,
    val ayahNum: Int,
    val textUthmani: String,
    val textTajweed: String,
    val source: String
)

data class TajweedWordRow(
    val surahId: Int,
    val ayahNum: Int,
    val position: Int,
    val textUthmani: String,
    val textTajweed: String?
)

/**
 * Local indexed SQLite database for QUL (`qul.tarteel.ai`) / Quran.com v4 Tajweed verses and words.
 * Uses Android's built-in SQLiteOpenHelper to avoid adding Room/KSP plugins or risking release crashes.
 * Completely separate from `quran.tsv` / `surahs.tsv` and user data.
 */
class TajweedDatabaseHelper(private val appContext: Context) :
    SQLiteOpenHelper(appContext, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS verses (
                surah_id INTEGER NOT NULL,
                ayah_num INTEGER NOT NULL,
                verse_key TEXT NOT NULL,
                text_uthmani TEXT NOT NULL,
                text_tajweed TEXT NOT NULL,
                source TEXT NOT NULL,
                PRIMARY KEY (surah_id, ayah_num)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS words (
                surah_id INTEGER NOT NULL,
                ayah_num INTEGER NOT NULL,
                position INTEGER NOT NULL,
                text_uthmani TEXT NOT NULL,
                text_tajweed TEXT,
                PRIMARY KEY (surah_id, ayah_num, position)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS meta (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            )
            """.trimIndent()
        )
        createIndexes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        createIndexes(db)
    }

    private fun createIndexes(db: SQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_verses_surah ON verses(surah_id, ayah_num)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_verses_key ON verses(verse_key)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_words_verse ON words(surah_id, ayah_num, position)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_words_surah ON words(surah_id)")
    }

    fun upsertVerses(rows: List<TajweedVerseRow>, replaceWords: List<TajweedWordRow> = emptyList()) {
        if (rows.isEmpty() && replaceWords.isEmpty()) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cv = ContentValues(6)
            for (r in rows) {
                cv.clear()
                cv.put("surah_id", r.surahId)
                cv.put("ayah_num", r.ayahNum)
                cv.put("verse_key", "${r.surahId}:${r.ayahNum}")
                cv.put("text_uthmani", r.textUthmani)
                cv.put("text_tajweed", r.textTajweed)
                cv.put("source", r.source)
                db.insertWithOnConflict("verses", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }
            if (replaceWords.isNotEmpty()) {
                val wcv = ContentValues(5)
                for (w in replaceWords) {
                    wcv.clear()
                    wcv.put("surah_id", w.surahId)
                    wcv.put("ayah_num", w.ayahNum)
                    wcv.put("position", w.position)
                    wcv.put("text_uthmani", w.textUthmani)
                    wcv.put("text_tajweed", w.textTajweed)
                    db.insertWithOnConflict("words", null, wcv, SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getVersesForSurah(surahId: Int): List<TajweedVerseRow> {
        val out = ArrayList<TajweedVerseRow>()
        val db = readableDatabase
        db.rawQuery(
            "SELECT surah_id, ayah_num, text_uthmani, text_tajweed, source FROM verses WHERE surah_id = ? ORDER BY ayah_num ASC",
            arrayOf(surahId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    TajweedVerseRow(
                        surahId = c.getInt(0),
                        ayahNum = c.getInt(1),
                        textUthmani = c.getString(2),
                        textTajweed = c.getString(3),
                        source = c.getString(4)
                    )
                )
            }
        }
        return out
    }

    fun getVerse(surahId: Int, ayahNum: Int): TajweedVerseRow? {
        val db = readableDatabase
        db.rawQuery(
            "SELECT surah_id, ayah_num, text_uthmani, text_tajweed, source FROM verses WHERE surah_id = ? AND ayah_num = ? LIMIT 1",
            arrayOf(surahId.toString(), ayahNum.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                return TajweedVerseRow(
                    surahId = c.getInt(0),
                    ayahNum = c.getInt(1),
                    textUthmani = c.getString(2),
                    textTajweed = c.getString(3),
                    source = c.getString(4)
                )
            }
        }
        return null
    }

    fun getWordsForVerse(surahId: Int, ayahNum: Int): List<TajweedWordRow> {
        val out = ArrayList<TajweedWordRow>()
        val db = readableDatabase
        db.rawQuery(
            "SELECT surah_id, ayah_num, position, text_uthmani, text_tajweed FROM words WHERE surah_id = ? AND ayah_num = ? ORDER BY position ASC",
            arrayOf(surahId.toString(), ayahNum.toString())
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    TajweedWordRow(
                        surahId = c.getInt(0),
                        ayahNum = c.getInt(1),
                        position = c.getInt(2),
                        textUthmani = c.getString(3),
                        textTajweed = if (c.isNull(4)) null else c.getString(4)
                    )
                )
            }
        }
        return out
    }

    fun getDownloadedSurahIds(): Set<Int> {
        val out = HashSet<Int>()
        readableDatabase.rawQuery("SELECT DISTINCT surah_id FROM verses", null).use { c ->
            while (c.moveToNext()) {
                out.add(c.getInt(0))
            }
        }
        return out
    }

    fun getStats(): TajweedDbStats {
        val db = readableDatabase
        val verseCount = scalarLong(db, "SELECT COUNT(*) FROM verses").toInt()
        val wordCount = scalarLong(db, "SELECT COUNT(*) FROM words").toInt()
        val surahCount = scalarLong(db, "SELECT COUNT(DISTINCT surah_id) FROM verses").toInt()
        val taggedCount = scalarLong(
            db,
            "SELECT COUNT(*) FROM verses WHERE text_tajweed LIKE '%<tajweed%' OR text_tajweed LIKE '%<rule%'"
        )
        val sources = ArrayList<String>()
        db.rawQuery("SELECT DISTINCT source FROM verses LIMIT 5", null).use { c ->
            while (c.moveToNext()) {
                val s = c.getString(0)
                if (!s.isNullOrBlank()) sources.add(s)
            }
        }
        val dbFile = appContext.getDatabasePath(DB_NAME)
        val sizeBytes = if (dbFile.exists()) dbFile.length() else 0L
        return TajweedDbStats(
            verseCount = verseCount,
            wordCount = wordCount,
            surahCount = surahCount,
            hasTaggedVerses = taggedCount > 0L,
            sourceSummary = sources.joinToString(", "),
            dbSizeBytes = sizeBytes
        )
    }

    fun clearAll() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("words", null, null)
            db.delete("verses", null, null)
            db.delete("meta", null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        db.execSQL("VACUUM")
    }

    private fun scalarLong(db: SQLiteDatabase, sql: String): Long {
        db.rawQuery(sql, null).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else 0L
        }
    }

    companion object {
        const val DB_NAME = "qul_tajweed.db"
        private const val DB_VERSION = 1
    }
}
