package com.quran.arabic.bangla.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import com.quran.arabic.bangla.MainActivity
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.PreferencesStore
import com.quran.arabic.bangla.data.QuranText
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Calendar
import java.util.Random

class DailyAyahWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId, forceRandom = false)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            val store = WidgetConfigStore(context)
            store.saveManualRefreshNonce(System.currentTimeMillis())
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, DailyAyahWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, manager, id, forceRandom = true)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.quran.arabic.bangla.ACTION_REFRESH_WIDGET"

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, DailyAyahWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, manager, id, forceRandom = false)
            }
        }

        fun pickAyahFromAssets(
            context: Context,
            config: WidgetConfig,
            bookmarks: Set<String>,
            forceRandom: Boolean
        ): PickedAyah {
            // Read surah names map
            val surahNames = HashMap<Int, String>(114)
            try {
                BufferedReader(InputStreamReader(context.assets.open("surahs.tsv"), Charsets.UTF_8)).useLines { lines ->
                    lines.forEach { line ->
                        if (line.isBlank()) return@forEach
                        val p = line.split('\t')
                        if (p.size >= 3) {
                            p[0].toIntOrNull()?.let { id -> surahNames[id] = p[2] }
                        }
                    }
                }
            } catch (_: Exception) {
            }

            // Collect candidate lines strictly from offline quran.tsv
            val candidates = ArrayList<PickedAyah>()
            val seed = if (forceRandom) {
                System.currentTimeMillis()
            } else {
                val cal = Calendar.getInstance()
                (cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR)) + WidgetConfigStore(context).getManualRefreshNonce()
            }
            val rng = Random(seed)

            try {
                val bmKeys = bookmarks.map { it.removePrefix("b") }.toSet()
                BufferedReader(InputStreamReader(context.assets.open("quran.tsv"), Charsets.UTF_8)).useLines { lines ->
                    lines.forEach { line ->
                        if (line.isBlank()) return@forEach
                        val f = line.split('\t')
                        if (f.size < 5) return@forEach
                        val s = f[0].toIntOrNull() ?: return@forEach
                        val a = f[1].toIntOrNull() ?: return@forEach
                        val ar = f[2]
                        val bn = f[3]
                        val en = f[4]

                        val include = when (config.sourceMode) {
                            WidgetSourceMode.DAILY_AUTO -> bn.length in 35..170
                            WidgetSourceMode.RANDOM -> bn.length in 25..190
                            WidgetSourceMode.SPECIFIC_SURAH -> s == config.sourceSurahId
                            WidgetSourceMode.BOOKMARKS -> "$s:$a" in bmKeys
                            WidgetSourceMode.RABBANA_DUAS -> ar.contains("رَبَّنَا") || ar.contains("رَبَّنَا")
                        }
                        if (include) {
                            candidates.add(PickedAyah(s, a, surahNames[s] ?: "সূরা $s", ar, bn, en))
                        }
                    }
                }
            } catch (_: Exception) {
            }

            val chosen = if (candidates.isNotEmpty()) {
                val idx = kotlin.math.abs(rng.nextInt()) % candidates.size
                candidates[idx]
            } else {
                // Fallback directly to Ayatul Kursi 2:255 from quran.tsv
                readExactAyah(context, surahNames, 2, 255) ?: PickedAyah(
                    surah = 1,
                    ayah = 1,
                    surahNameBn = surahNames[1] ?: "আল ফাতিহা",
                    ar = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                    bn = "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।",
                    en = "In the name of Allah, the Entirely Merciful, the Especially Merciful."
                )
            }
            return chosen
        }

        private fun readExactAyah(
            context: Context,
            surahNames: Map<Int, String>,
            targetSurah: Int,
            targetAyah: Int
        ): PickedAyah? {
            return try {
                BufferedReader(InputStreamReader(context.assets.open("quran.tsv"), Charsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val f = line.split('\t')
                        if (f.size >= 5 && f[0].toIntOrNull() == targetSurah && f[1].toIntOrNull() == targetAyah) {
                            return PickedAyah(
                                surah = targetSurah,
                                ayah = targetAyah,
                                surahNameBn = surahNames[targetSurah] ?: "সূরা $targetSurah",
                                ar = f[2],
                                bn = f[3],
                                en = f[4]
                            )
                        }
                        line = reader.readLine()
                    }
                    null
                }
            } catch (_: Exception) {
                null
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            forceRandom: Boolean
        ) {
            val configStore = WidgetConfigStore(context)
            val config = configStore.load()
            val prefs = PreferencesStore(context).state.value
            val picked = pickAyahFromAssets(context, config, prefs.bookmarks, forceRandom)

            // Save current displayed ayah so tapping opens exact ayah
            configStore.save(config.copy(currentSurah = picked.surah, currentAyah = picked.ayah))

            val theme = config.themeStyle
            val views = RemoteViews(context.packageName, R.layout.widget_daily_ayah)

            // Render crisp rounded gradient background with optional transparency & border
            val bgBitmap = createBackgroundBitmap(context, theme, config.opacityPercent, config.cornerRadiusDp)
            views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)

            // Top bar: Hijri date & next prayer countdown
            val hijri = IslamicData.getHijriDate(prefs.hijriOffsetDays, prefs.useBanglaDigits).formattedBn
            val prayerInfo = if (config.showNextPrayer) {
                val cal = Calendar.getInstance()
                val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                val schedule = PrayerTimesCalculator.calculate(
                    lat = prefs.prayerLat,
                    lon = prefs.prayerLon,
                    methodId = prefs.prayerMethodId,
                    asrHanafi = prefs.prayerAsrHanafi,
                    calendar = cal
                )
                val (nextSlot, _) = schedule.nextPrayer(nowMin)
                val timeStr = PrayerTimesCalculator.formatMinuteOfDay(
                    nextSlot.minuteOfDay, prefs.use24HourTime, prefs.useBanglaDigits
                )
                "${nextSlot.nameBn}: $timeStr"
            } else ""

            val topMeta = buildString {
                if (config.showHijriDate) append(hijri)
                if (config.showHijriDate && prayerInfo.isNotEmpty()) append("  ·  ")
                if (prayerInfo.isNotEmpty()) append(prayerInfo)
            }
            views.setViewVisibility(R.id.widget_top_meta, if (topMeta.isNotEmpty()) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_top_meta, topMeta)
            views.setTextColor(R.id.widget_top_meta, theme.accent)

            val gravity = if (config.centerAlign) Gravity.CENTER_HORIZONTAL else Gravity.START

            // Arabic text
            views.setViewVisibility(R.id.widget_arabic, if (config.showArabic) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_arabic, picked.ar)
            views.setTextColor(R.id.widget_arabic, theme.arabicColor)
            views.setTextViewTextSize(R.id.widget_arabic, TypedValue.COMPLEX_UNIT_SP, config.arabicFontSizeSp.toFloat())
            views.setInt(R.id.widget_arabic, "setGravity", gravity)

            // Bangla translation
            views.setViewVisibility(R.id.widget_bangla, if (config.showBangla) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_bangla, picked.bn)
            views.setTextColor(R.id.widget_bangla, theme.bodyColor)
            views.setTextViewTextSize(R.id.widget_bangla, TypedValue.COMPLEX_UNIT_SP, config.bodyFontSizeSp.toFloat())
            views.setInt(R.id.widget_bangla, "setGravity", gravity)

            // English translation
            val showEn = config.showEnglish && picked.en.isNotBlank()
            views.setViewVisibility(R.id.widget_english, if (showEn) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_english, picked.en)
            views.setTextColor(R.id.widget_english, Color.argb(210, Color.red(theme.bodyColor), Color.green(theme.bodyColor), Color.blue(theme.bodyColor)))
            views.setTextViewTextSize(R.id.widget_english, TypedValue.COMPLEX_UNIT_SP, (config.bodyFontSizeSp - 1).coerceAtLeast(10).toFloat())
            views.setInt(R.id.widget_english, "setGravity", gravity)

            // Reference footer
            val ref = "সূরা ${picked.surahNameBn} · ${QuranText.formatNum(picked.surah, prefs.useBanglaDigits)}:${QuranText.formatNum(picked.ayah, prefs.useBanglaDigits)}"
            views.setViewVisibility(R.id.widget_reference, if (config.showReference) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_reference, ref)
            views.setTextColor(R.id.widget_reference, theme.accent)

            // Tint action icons to match theme accent
            views.setInt(R.id.widget_btn_refresh, "setColorFilter", theme.accent)
            views.setInt(R.id.widget_btn_settings, "setColorFilter", theme.accent)

            // Click on body -> open exact Surah:Ayah in MainActivity
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("open_surah_id", picked.surah)
                putExtra("open_ayah_num", picked.ayah)
            }
            val openPi = PendingIntent.getActivity(
                context,
                appWidgetId + 3000,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_content_root, openPi)

            // Click on refresh icon -> load new ayah immediately
            val refreshIntent = Intent(context, DailyAyahWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            val refreshPi = PendingIntent.getBroadcast(
                context,
                appWidgetId + 4000,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPi)

            // Click on settings gear -> open WidgetConfigActivity directly
            val configIntent = Intent(context, WidgetConfigActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val configPi = PendingIntent.getActivity(
                context,
                appWidgetId + 5000,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_settings, configPi)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun createBackgroundBitmap(
            context: Context,
            theme: WidgetThemeStyle,
            opacityPercent: Int,
            cornerRadiusDp: Int
        ): Bitmap {
            val w = 720
            val h = 360
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val alpha = ((opacityPercent.coerceIn(25, 100) / 100f) * 255).toInt()
            val topCol = Color.argb(alpha, Color.red(theme.bgTop), Color.green(theme.bgTop), Color.blue(theme.bgTop))
            val botCol = Color.argb(alpha, Color.red(theme.bgBottom), Color.green(theme.bgBottom), Color.blue(theme.bgBottom))
            val density = context.resources.displayMetrics.density
            val radiusPx = (cornerRadiusDp * density).coerceIn(0f, 96f)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), topCol, botCol, Shader.TileMode.CLAMP)
            }
            val rect = RectF(2f, 2f, w - 2f, h - 2f)
            canvas.drawRoundRect(rect, radiusPx, radiusPx, bgPaint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = Color.argb((alpha * 0.55f).toInt(), Color.red(theme.borderColor), Color.green(theme.borderColor), Color.blue(theme.borderColor))
            }
            canvas.drawRoundRect(RectF(4f, 4f, w - 4f, h - 4f), radiusPx, radiusPx, borderPaint)
            return bmp
        }
    }
}

data class PickedAyah(
    val surah: Int,
    val ayah: Int,
    val surahNameBn: String,
    val ar: String,
    val bn: String,
    val en: String
)
