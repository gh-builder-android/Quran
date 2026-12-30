package com.quran.arabic.bangla.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("quran", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readAll())
    val state: StateFlow<UserPreferences> = _state.asStateFlow()

    private fun readAll(): UserPreferences {
        val allEntries = prefs.all
        val bookmarks = allEntries.entries
            .filter { (key, value) -> key.startsWith("b") && key.contains(':') && !key.startsWith("bm_") && value == true }
            .map { it.key }
            .toSet()

        val metaMap = HashMap<String, BookmarkMeta>()
        for (key in bookmarks) {
            val suffix = key.removePrefix("b")
            val category = prefs.getString("bm_cat_$suffix", "সাধারণ") ?: "সাধারণ"
            val note = prefs.getString("bm_note_$suffix", "") ?: ""
            if (category != "সাধারণ" || note.isNotEmpty()) {
                metaMap[key] = BookmarkMeta(category = category, note = note)
            }
        }

        val savedThemeId = prefs.getString("themeMode", null)
        val themeMode = if (savedThemeId != null) {
            AppThemeMode.fromId(savedThemeId)
        } else if (prefs.getBoolean("dark", false)) {
            AppThemeMode.DARK
        } else {
            AppThemeMode.LIGHT
        }

        val reciterId = prefs.getString("reciterId", QuranConstants.DEFAULT_RECITER_ID)
            ?.takeIf { id -> QuranConstants.VERIFIED_RECITERS.any { it.id == id } }
            ?: QuranConstants.DEFAULT_RECITER_ID

        val primaryTafsir = prefs.getString("primaryTafsir", QuranConstants.DEFAULT_PRIMARY_TAFSIR)
            ?.takeIf { slug -> QuranConstants.VERIFIED_TAFSIRS.any { it.slug == slug } }
            ?: QuranConstants.DEFAULT_PRIMARY_TAFSIR

        val secondaryTafsir = prefs.getString("secondaryTafsir", QuranConstants.DEFAULT_SECONDARY_TAFSIR)
            ?.takeIf { slug -> QuranConstants.VERIFIED_TAFSIRS.any { it.slug == slug } }
            ?: QuranConstants.DEFAULT_SECONDARY_TAFSIR

        return UserPreferences(
            setupCompleted = prefs.getBoolean("setupCompleted", false),
            themeMode = themeMode,
            arabicFont = ArabicFontOption.fromId(prefs.getString("arabicFont", null)),
            showBangla = prefs.getBoolean("bn", true),
            showEnglish = prefs.getBoolean("en", false),
            keepScreenOn = prefs.getBoolean("keepScreenOn", false),
            arabicFontSize = prefs.getInt("arSize", QuranConstants.DEFAULT_ARABIC_SIZE)
                .coerceIn(QuranConstants.MIN_ARABIC_SIZE, QuranConstants.MAX_ARABIC_SIZE),
            textFontSize = prefs.getInt("textSize", QuranConstants.DEFAULT_TEXT_SIZE)
                .coerceIn(QuranConstants.MIN_TEXT_SIZE, QuranConstants.MAX_TEXT_SIZE),
            lastSurah = prefs.getInt("lastSurah", 0),
            lastAyah = prefs.getInt("lastAyah", 1),
            reciterId = reciterId,
            audioMode = AudioMode.fromId(prefs.getString("audioMode", null)),
            repeatCount = prefs.getInt("repeatCount", 1).takeIf { it in QuranConstants.REPEAT_OPTIONS } ?: 1,
            playbackSpeed = prefs.getFloat("playbackSpeed", 1.0f).takeIf { it in QuranConstants.SPEED_OPTIONS } ?: 1.0f,
            singleAyahMode = prefs.getBoolean("singleAyahMode", false),
            sleepTimer = SleepTimerOption.fromId(prefs.getString("sleepTimer", null)),
            primaryTafsirSlug = primaryTafsir,
            secondaryTafsirSlug = secondaryTafsir,
            tafsirDisplayMode = TafsirDisplayMode.fromId(prefs.getString("tafsirDisplayMode", null)),
            bookmarks = bookmarks,
            bookmarkMeta = metaMap
        )
    }

    fun setSetupCompleted(done: Boolean) {
        prefs.edit().putBoolean("setupCompleted", done).apply()
        _state.value = _state.value.copy(setupCompleted = done)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString("themeMode", mode.id).putBoolean("dark", mode.isDark).apply()
        _state.value = _state.value.copy(themeMode = mode)
    }

    fun setArabicFont(font: ArabicFontOption) {
        prefs.edit().putString("arabicFont", font.id).apply()
        _state.value = _state.value.copy(arabicFont = font)
    }

    fun setShowBangla(enabled: Boolean) {
        prefs.edit().putBoolean("bn", enabled).apply()
        _state.value = _state.value.copy(showBangla = enabled)
    }

    fun setShowEnglish(enabled: Boolean) {
        prefs.edit().putBoolean("en", enabled).apply()
        _state.value = _state.value.copy(showEnglish = enabled)
    }

    fun setKeepScreenOn(enabled: Boolean) {
        prefs.edit().putBoolean("keepScreenOn", enabled).apply()
        _state.value = _state.value.copy(keepScreenOn = enabled)
    }

    fun setArabicFontSize(size: Int) {
        val clamped = size.coerceIn(QuranConstants.MIN_ARABIC_SIZE, QuranConstants.MAX_ARABIC_SIZE)
        prefs.edit().putInt("arSize", clamped).apply()
        _state.value = _state.value.copy(arabicFontSize = clamped)
    }

    fun setTextFontSize(size: Int) {
        val clamped = size.coerceIn(QuranConstants.MIN_TEXT_SIZE, QuranConstants.MAX_TEXT_SIZE)
        prefs.edit().putInt("textSize", clamped).apply()
        _state.value = _state.value.copy(textFontSize = clamped)
    }

    fun setReciterId(reciterId: String) {
        prefs.edit().putString("reciterId", reciterId).apply()
        _state.value = _state.value.copy(reciterId = reciterId)
    }

    fun setAudioMode(mode: AudioMode) {
        prefs.edit().putString("audioMode", mode.id).apply()
        _state.value = _state.value.copy(audioMode = mode)
    }

    fun setRepeatCount(count: Int) {
        prefs.edit().putInt("repeatCount", count).apply()
        _state.value = _state.value.copy(repeatCount = count)
    }

    fun setPlaybackSpeed(speed: Float) {
        prefs.edit().putFloat("playbackSpeed", speed).apply()
        _state.value = _state.value.copy(playbackSpeed = speed)
    }

    fun setSingleAyahMode(singleOnly: Boolean) {
        prefs.edit().putBoolean("singleAyahMode", singleOnly).apply()
        _state.value = _state.value.copy(singleAyahMode = singleOnly)
    }

    fun setSleepTimer(option: SleepTimerOption) {
        prefs.edit().putString("sleepTimer", option.id).apply()
        _state.value = _state.value.copy(sleepTimer = option)
    }

    fun setPrimaryTafsir(slug: String) {
        prefs.edit().putString("primaryTafsir", slug).apply()
        _state.value = _state.value.copy(primaryTafsirSlug = slug)
    }

    fun setSecondaryTafsir(slug: String) {
        prefs.edit().putString("secondaryTafsir", slug).apply()
        _state.value = _state.value.copy(secondaryTafsirSlug = slug)
    }

    fun setTafsirDisplayMode(mode: TafsirDisplayMode) {
        prefs.edit().putString("tafsirDisplayMode", mode.id).apply()
        _state.value = _state.value.copy(tafsirDisplayMode = mode)
    }

    fun saveLastRead(surah: Int, ayah: Int) {
        val safeAyah = ayah.coerceAtLeast(1)
        if (_state.value.lastSurah == surah && _state.value.lastAyah == safeAyah) return
        prefs.edit().putInt("lastSurah", surah).putInt("lastAyah", safeAyah).apply()
        _state.value = _state.value.copy(lastSurah = surah, lastAyah = safeAyah)
    }

    fun toggleBookmark(surah: Int, ayah: Int) {
        val key = QuranText.bookmarkKey(surah, ayah)
        val currentlyBookmarked = key in _state.value.bookmarks
        val next = !currentlyBookmarked
        val editor = prefs.edit().putBoolean(key, next)
        val updatedMeta = if (next) {
            _state.value.bookmarkMeta
        } else {
            val suffix = key.removePrefix("b")
            editor.remove("bm_cat_$suffix").remove("bm_note_$suffix")
            _state.value.bookmarkMeta - key
        }
        editor.apply()
        val updated = if (next) _state.value.bookmarks + key else _state.value.bookmarks - key
        _state.value = _state.value.copy(bookmarks = updated, bookmarkMeta = updatedMeta)
    }

    fun saveBookmarkMeta(surah: Int, ayah: Int, category: String, note: String) {
        val key = QuranText.bookmarkKey(surah, ayah)
        val suffix = key.removePrefix("b")
        val cleanNote = note.trim()
        prefs.edit()
            .putBoolean(key, true)
            .putString("bm_cat_$suffix", category)
            .putString("bm_note_$suffix", cleanNote)
            .apply()
        val updatedBookmarks = _state.value.bookmarks + key
        val updatedMeta = _state.value.bookmarkMeta + (key to BookmarkMeta(category, cleanNote))
        _state.value = _state.value.copy(bookmarks = updatedBookmarks, bookmarkMeta = updatedMeta)
    }
}
