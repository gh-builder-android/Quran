package com.quran.arabic.bangla.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.quran.arabic.bangla.data.PreferencesStore
import com.quran.arabic.bangla.data.QuranRepository
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.ui.screens.WidgetConfigScreen
import com.quran.arabic.bangla.ui.theme.QuranTheme
import com.quran.arabic.bangla.ui.theme.rememberArabicFontFamily
import com.quran.arabic.bangla.ui.theme.rememberBanglaFontFamily

class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(Activity.RESULT_CANCELED)

        val prefsStore = PreferencesStore(this)
        val configStore = WidgetConfigStore(this)

        setContent {
            val prefs = prefsStore.state.value
            val arabicFont = rememberArabicFontFamily(prefs.arabicFont)
            val banglaFont = rememberBanglaFontFamily()
            var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
            val repo = remember { QuranRepository(this) }

            LaunchedEffect(Unit) {
                try {
                    surahs = repo.loadSurahs()
                } catch (_: Exception) {
                }
            }

            QuranTheme(themeMode = prefs.themeMode) {
                WidgetConfigScreen(
                    initialConfig = configStore.load(),
                    surahs = surahs,
                    preferences = prefs,
                    arabicFont = arabicFont,
                    banglaFont = banglaFont,
                    isLaunchedFromLauncher = widgetId != AppWidgetManager.INVALID_APPWIDGET_ID,
                    onBack = { finish() },
                    onSaveAndApply = { cfg ->
                        configStore.save(cfg)
                        if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                            DailyAyahWidgetProvider.updateWidget(
                                this,
                                AppWidgetManager.getInstance(this),
                                widgetId,
                                forceRandom = false
                            )
                            val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                            setResult(Activity.RESULT_OK, result)
                        } else {
                            DailyAyahWidgetProvider.refreshAll(this)
                        }
                        Toast.makeText(this, "উইজেট সেটিংস সংরক্ষণ ও আপডেট হয়েছে", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                )
            }
        }
    }
}
