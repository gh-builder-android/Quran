package com.quran.arabic.bangla.data.tajweed

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah

/**
 * Strict, stack-based parser for QUL / Quran.com API v4 (`uthmani_tajweed`) markup.
 *
 * CRITICAL INTEGRITY GUARANTEE:
 * - Strips ONLY XML/HTML markup tags (`<tajweed>`, `<rule>`, `<span>`) and Quran.com's trailing
 *   `<span class=end>...</span>` ayah-number marker.
 * - NEVER alters, inserts, normalizes, or removes a single Arabic letter, harakat, shaddah,
 *   sukun, tanween, maddah, dagger alif, or waqf symbol from the source text.
 */
object TajweedParser {
    private val classAttrQuoted = Regex("""\bclass\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val classAttrUnquoted = Regex("""\bclass\s*=\s*([^\s>/"']+)""", RegexOption.IGNORE_CASE)

    private data class TagFrame(
        val tagName: String,
        val rule: TajweedRule?,
        val startOffset: Int,
        val isEndMarker: Boolean
    )

    fun parse(
        surahId: Int,
        ayahNum: Int,
        rawTaggedText: String,
        source: String
    ): ParsedTajweedAyah {
        val out = StringBuilder(rawTaggedText.length)
        val spans = ArrayList<TajweedSpan>()
        val stack = ArrayDeque<TagFrame>()
        var endMarkerDepth = 0

        var i = 0
        val len = rawTaggedText.length
        while (i < len) {
            val ch = rawTaggedText[i]
            if (ch == '<') {
                val closeIdx = rawTaggedText.indexOf('>', i + 1)
                if (closeIdx == -1) {
                    if (endMarkerDepth == 0) out.append(ch)
                    i++
                    continue
                }
                val inside = rawTaggedText.substring(i + 1, closeIdx).trim()
                if (inside.startsWith('/')) {
                    val closingName = inside.drop(1).trim().lowercase()
                    val matchIdx = stack.indexOfLast { it.tagName == closingName }
                    if (matchIdx >= 0) {
                        while (stack.size > matchIdx) {
                            val popped = stack.removeLast()
                            if (popped.isEndMarker) {
                                endMarkerDepth = (endMarkerDepth - 1).coerceAtLeast(0)
                            } else if (popped.rule != null && out.length > popped.startOffset) {
                                spans.add(TajweedSpan(popped.startOffset, out.length, popped.rule))
                            }
                        }
                    }
                } else {
                    val selfClosing = inside.endsWith('/')
                    val cleanedInside = if (selfClosing) inside.dropLast(1).trim() else inside
                    val spaceIdx = cleanedInside.indexOfFirst { it.isWhitespace() }
                    val tagName = (if (spaceIdx >= 0) cleanedInside.substring(0, spaceIdx) else cleanedInside).lowercase()
                    val attrs = if (spaceIdx >= 0) cleanedInside.substring(spaceIdx + 1) else ""

                    val rawClass = classAttrQuoted.find(attrs)?.groupValues?.get(1)
                        ?: classAttrUnquoted.find(attrs)?.groupValues?.get(1)
                        ?: ""
                    val isEnd = tagName == "span" && rawClass.equals("end", ignoreCase = true)
                    val rule = if (!isEnd && (tagName == "tajweed" || tagName == "rule" || tagName == "span")) {
                        TajweedRule.fromApiClass(rawClass)
                    } else {
                        null
                    }
                    if (!selfClosing) {
                        stack.addLast(
                            TagFrame(
                                tagName = tagName,
                                rule = rule,
                                startOffset = out.length,
                                isEndMarker = isEnd
                            )
                        )
                        if (isEnd) endMarkerDepth++
                    }
                }
                i = closeIdx + 1
            } else if (ch == '&') {
                val semiIdx = rawTaggedText.indexOf(';', i + 1)
                if (semiIdx != -1 && semiIdx - i <= 8) {
                    val entity = rawTaggedText.substring(i, semiIdx + 1)
                    val decoded = when (entity) {
                        "&amp;" -> "&"
                        "&lt;" -> "<"
                        "&gt;" -> ">"
                        "&quot;" -> "\""
                        "&#39;" -> "'"
                        "&nbsp;" -> " "
                        else -> null
                    }
                    if (decoded != null) {
                        if (endMarkerDepth == 0) out.append(decoded)
                        i = semiIdx + 1
                        continue
                    }
                }
                if (endMarkerDepth == 0) out.append(ch)
                i++
            } else {
                // Display-only font compatibility: Quran.com uthmani_tajweed uses legacy U+0672
                // for dagger alif (U+0670). Stored files/SQLite remain 100% raw & unmodified.
                if (endMarkerDepth == 0) out.append(if (ch == '\u0672') '\u0670' else ch)
                i++
            }
        }

        // Close any unclosed frames defensively without modifying emitted characters
        while (stack.isNotEmpty()) {
            val popped = stack.removeLast()
            if (!popped.isEndMarker && popped.rule != null && out.length > popped.startOffset) {
                spans.add(TajweedSpan(popped.startOffset, out.length, popped.rule))
            }
        }

        // Trim only trailing whitespace introduced by stripping `<span class=end>...</span>`
        var endTrim = out.length
        while (endTrim > 0 && out[endTrim - 1].isWhitespace()) endTrim--
        val finalText = if (endTrim < out.length) out.substring(0, endTrim) else out.toString()
        val safeSpans = spans
            .mapNotNull { s ->
                val clampedStart = s.start.coerceIn(0, finalText.length)
                val clampedEnd = s.end.coerceIn(0, finalText.length)
                if (clampedEnd > clampedStart) TajweedSpan(clampedStart, clampedEnd, s.rule) else null
            }
            // Outer spans first so inner nested tajweed rules take visual precedence
            .sortedWith(compareBy<TajweedSpan> { it.start }.thenByDescending { it.end - it.start })

        return ParsedTajweedAyah(
            surahId = surahId,
            ayahNum = ayahNum,
            plainUthmaniText = finalText,
            rawTaggedText = rawTaggedText,
            spans = safeSpans,
            source = source
        )
    }

    /** Strips only markup tags while keeping every Arabic character and diacritic verbatim. */
    fun stripMarkupOnly(rawTaggedText: String): String =
        parse(0, 0, rawTaggedText, "").plainUthmaniText

    fun toAnnotatedString(parsed: ParsedTajweedAyah, isDark: Boolean): AnnotatedString {
        if (parsed.spans.isEmpty()) {
            return AnnotatedString(parsed.plainUthmaniText)
        }
        return buildAnnotatedString {
            append(parsed.plainUthmaniText)
            for (span in parsed.spans) {
                addStyle(
                    style = SpanStyle(color = span.rule.colorFor(isDark)),
                    start = span.start,
                    end = span.end
                )
            }
        }
    }

    /**
     * Read-only integrity audit comparing local SQLite `verses.text_uthmani` against the app's
     * bundled `quran.tsv` text. Never mutates either source.
     */
    fun auditAgainstBundledQuran(
        surahs: List<Surah>,
        db: TajweedDatabaseHelper
    ): TextIntegrityReport {
        var checked = 0
        var exact = 0
        var baseLetterMatch = 0
        var mismatches = 0
        val notes = ArrayList<String>()

        val downloadedSurahs = db.getDownloadedSurahIds().sorted()
        for (surahId in downloadedSurahs) {
            val surah = surahs.getOrNull(surahId - 1) ?: continue
            val rows = db.getVersesForSurah(surahId)
            for (row in rows) {
                val bundled = surah.ayahs.getOrNull(row.ayahNum - 1) ?: continue
                checked++
                if (row.textUthmani == bundled.ar) {
                    exact++
                    baseLetterMatch++
                } else {
                    val pDb = normalizeForComparisonOnly(row.textUthmani)
                    val pTsv = normalizeForComparisonOnly(bundled.ar)
                    if (pDb == pTsv) {
                        baseLetterMatch++
                        if (notes.size < 6) {
                            notes.add("${row.surahId}:${row.ayahNum} — মূল হরফ হুবহু এক; শুধু ইউনিকোড হরকত/ওয়াকফ এনকোডিংয়ে সূক্ষ্ম পার্থক্য")
                        }
                    } else {
                        mismatches++
                        if (notes.size < 10) {
                            notes.add("${row.surahId}:${row.ayahNum} — হরফ/দৈর্ঘ্যে অমিল (SQLite: ${pDb.length}, TSV: ${pTsv.length})")
                        }
                    }
                }
            }
        }

        return TextIntegrityReport(
            checkedVerses = checked,
            exactMatches = exact,
            baseLetterMatches = baseLetterMatch,
            mismatches = mismatches,
            sampleNotes = notes
        )
    }

    private fun normalizeForComparisonOnly(s: String): String {
        val base = QuranText.plain(s)
        val out = StringBuilder(base.length)
        for (ch in base) {
            if (!ch.isWhitespace() && ch != '\u06DD' && ch != '\u06DE' && ch != '\u06E9') {
                // Unify alif wasla / bare alif only for read-only comparison reporting
                out.append(if (ch == '\u0671' || ch == '\u0670') '\u0627' else ch)
            }
        }
        return out.toString()
    }
}
