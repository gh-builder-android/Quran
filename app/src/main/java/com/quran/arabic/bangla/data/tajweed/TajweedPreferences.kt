package com.quran.arabic.bangla.data.tajweed

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Isolated preferences store for Tajweed & QUL settings.
 * Never touches existing `SharedPreferences("quran")` or user bookmarks/settings.
 */
object TajweedPreferences {
    private const val PREFS_NAME = "quran_tajweed"
    private const val KEY_ENABLED = "tajweed_enabled"
    private const val KEY_SHOW_LEGEND_HINT = "show_legend_hint"
    private const val KEY_LAST_SOURCE = "last_source"

    private val _enabledFlow = MutableStateFlow(false)
    val enabledFlow: StateFlow<Boolean> = _enabledFlow.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _enabledFlow.value = prefs.getBoolean(KEY_ENABLED, false)
            initialized = true
        }
    }

    fun isEnabled(context: Context): Boolean {
        init(context)
        return _enabledFlow.value
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        init(context)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        _enabledFlow.value = enabled
    }

    fun getLastSource(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_SOURCE, "") ?: ""
    }

    fun setLastSource(context: Context, source: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_SOURCE, source).apply()
    }

    fun shouldShowLegendHint(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SHOW_LEGEND_HINT, true)
    }

    fun setShowLegendHint(context: Context, show: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SHOW_LEGEND_HINT, show).apply()
    }
}
