package com.quran.arabic.bangla.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.quran.arabic.bangla.data.PreferencesStore
import com.quran.arabic.bangla.ui.screens.PrayerWidgetConfigScreen
import com.quran.arabic.bangla.ui.theme.QuranTheme
import com.quran.arabic.bangla.ui.theme.rememberBanglaFontFamily

/**
 * Launched by Android Home Screen when placing the Prayer Times Widget
 * (APPWIDGET_CONFIGURE) or when tapping the gear icon on the widget.
 */
class PrayerWidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(Activity.RESULT_CANCELED)

        val prefsStore = PreferencesStore(this)
        val configStore = PrayerWidgetConfigStore(this)

        setContent {
            val prefs = remember { prefsStore.state.value }
            val initialConfig = remember { configStore.load() }
            val banglaFont = rememberBanglaFontFamily()

            QuranTheme(themeMode = prefs.themeMode) {
                PrayerWidgetConfigScreen(
                    initialConfig = initialConfig,
                    preferences = prefs,
                    banglaFont = banglaFont,
                    isLaunchedFromLauncher = appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID,
                    onBack = { finish() },
                    onSaveAndApply = { cfg ->
                        configStore.save(cfg)
                        val manager = AppWidgetManager.getInstance(this)
                        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                            PrayerWidgetProvider.updateWidget(this, manager, appWidgetId)
                            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                            setResult(Activity.RESULT_OK, resultValue)
                        }
                        PrayerWidgetProvider.refreshAll(this)
                        finish()
                    }
                )
            }
        }
    }
}
