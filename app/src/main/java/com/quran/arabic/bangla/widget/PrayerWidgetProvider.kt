package com.quran.arabic.bangla.widget

import android.app.AlarmManager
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
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.quran.arabic.bangla.MainActivity
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.PreferencesStore
import com.quran.arabic.bangla.data.QuranText
import java.util.Calendar

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextPrayerRefresh(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_PRAYER_WIDGET, ACTION_PRAYER_TRANSITION -> {
                refreshAll(context)
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelScheduledRefresh(context)
    }

    companion object {
        const val ACTION_REFRESH_PRAYER_WIDGET = "com.quran.arabic.bangla.ACTION_REFRESH_PRAYER_WIDGET"
        const val ACTION_PRAYER_TRANSITION = "com.quran.arabic.bangla.ACTION_PRAYER_TRANSITION"
        private const val REQUEST_CODE_TRANSITION = 7912

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PrayerWidgetProvider::class.java))
            if (ids.isEmpty()) return
            for (id in ids) {
                updateWidget(context, manager, id)
            }
            scheduleNextPrayerRefresh(context)
        }

        /**
         * Battery-friendly refresh: schedules a single wakeup right when the next prayer begins
         * instead of polling every minute. Falls back gracefully if exact alarm permission is absent.
         */
        private fun scheduleNextPrayerRefresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PrayerWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val prefs = PreferencesStore(context).state.value
            val cal = Calendar.getInstance()
            val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val schedule = PrayerTimesCalculator.calculate(
                lat = prefs.prayerLat,
                lon = prefs.prayerLon,
                methodId = prefs.prayerMethodId,
                asrHanafi = prefs.prayerAsrHanafi,
                calendar = cal
            )
            val (_, minutesUntil) = schedule.nextPrayer(nowMin)
            val triggerAtMillis = System.currentTimeMillis() + (minutesUntil.coerceAtLeast(1) * 60_000L) + 10_000L

            val intent = Intent(context, PrayerWidgetProvider::class.java).apply {
                action = ACTION_PRAYER_TRANSITION
            }
            val pi = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_TRANSITION,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAtMillis, pi)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC, triggerAtMillis, pi)
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAtMillis, pi)
            }
        }

        private fun cancelScheduledRefresh(context: Context) {
            val intent = Intent(context, PrayerWidgetProvider::class.java).apply {
                action = ACTION_PRAYER_TRANSITION
            }
            val pi = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_TRANSITION,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pi)
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val cfg = PrayerWidgetConfigStore(context).load()
            val prefs = PreferencesStore(context).state.value
            val theme = cfg.themeStyle
            val scale = cfg.fontSizeScale

            val cal = Calendar.getInstance()
            val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val schedule = PrayerTimesCalculator.calculate(
                lat = prefs.prayerLat,
                lon = prefs.prayerLon,
                methodId = prefs.prayerMethodId,
                asrHanafi = prefs.prayerAsrHanafi,
                calendar = cal
            )
            val (nextSlot, minsUntil) = schedule.nextPrayer(nowMin)
            val fmtTime = { m: Int ->
                // Compact strip omits AM/PM suffix so all 5 waqts fit cleanly
                PrayerTimesCalculator.formatMinuteOfDay(m, prefs.use24HourTime, prefs.useBanglaDigits)
                    .replace(" AM", "")
                    .replace(" PM", "")
            }
            val fmtFull = { m: Int ->
                PrayerTimesCalculator.formatMinuteOfDay(m, prefs.use24HourTime, prefs.useBanglaDigits)
            }

            val views = RemoteViews(context.packageName, R.layout.widget_prayer_times)

            // Crisp rounded gradient background with opacity & border
            val bgHeight = if (cfg.layout == PrayerWidgetLayout.HORIZONTAL_BAR) 180 else 360
            views.setImageViewBitmap(
                R.id.pw_bg_image,
                createBackgroundBitmap(context, theme, cfg.opacityPercent, cfg.cornerRadiusDp, bgHeight)
            )

            // Header meta: City + Hijri
            val hijri = IslamicData.getHijriDate(prefs.hijriOffsetDays, prefs.useBanglaDigits).formattedBn
            val headerMeta = buildString {
                if (cfg.showCity) append(prefs.prayerCityLabel)
                if (cfg.showCity && cfg.showHijriDate) append("  ·  ")
                if (cfg.showHijriDate) append(hijri)
            }
            views.setViewVisibility(R.id.pw_header_meta, if (headerMeta.isNotEmpty()) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.pw_header_meta, headerMeta)
            views.setTextColor(R.id.pw_header_meta, theme.accent)
            views.setTextViewTextSize(R.id.pw_header_meta, TypedValue.COMPLEX_UNIT_SP, 11f * scale)

            // Layout visibility switches
            val showHero = cfg.layout == PrayerWidgetLayout.FULL_GRID || cfg.layout == PrayerWidgetLayout.COMPACT_NEXT
            val showWaqtRow = cfg.layout == PrayerWidgetLayout.FULL_GRID || cfg.layout == PrayerWidgetLayout.HORIZONTAL_BAR
            views.setViewVisibility(R.id.pw_hero_row, if (showHero) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.pw_waqt_row, if (showWaqtRow) View.VISIBLE else View.GONE)

            // Hero section
            views.setTextViewText(R.id.pw_next_label, "পরবর্তী ওয়াক্ত: ${nextSlot.nameBn}")
            views.setTextColor(R.id.pw_next_label, theme.bodyColor)
            views.setTextViewTextSize(R.id.pw_next_label, TypedValue.COMPLEX_UNIT_SP, 11f * scale)

            views.setTextViewText(R.id.pw_next_time, fmtFull(nextSlot.minuteOfDay))
            views.setTextColor(R.id.pw_next_time, theme.arabicColor)
            views.setTextViewTextSize(R.id.pw_next_time, TypedValue.COMPLEX_UNIT_SP, 20f * scale)

            val countdownText = if (cfg.showCountdown) {
                val h = minsUntil / 60
                val m = minsUntil % 60
                val hStr = QuranText.formatNum(h, prefs.useBanglaDigits)
                val mStr = QuranText.formatNum(m, prefs.useBanglaDigits)
                if (h > 0) "বাকি $hStr ঘ. $mStr মি." else "বাকি $mStr মি."
            } else ""
            views.setViewVisibility(R.id.pw_countdown, if (countdownText.isNotEmpty()) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.pw_countdown, countdownText)
            views.setTextColor(R.id.pw_countdown, theme.accent)
            views.setTextViewTextSize(R.id.pw_countdown, TypedValue.COMPLEX_UNIT_SP, 12f * scale)

            // 5 waqts row with active/next highlight
            val waqtViews = listOf(
                Triple("fajr", R.id.pw_lbl_fajr to R.id.pw_time_fajr, schedule.fajrMin),
                Triple("dhuhr", R.id.pw_lbl_dhuhr to R.id.pw_time_dhuhr, schedule.dhuhrMin),
                Triple("asr", R.id.pw_lbl_asr to R.id.pw_time_asr, schedule.asrMin),
                Triple("maghrib", R.id.pw_lbl_maghrib to R.id.pw_time_maghrib, schedule.maghribMin),
                Triple("isha", R.id.pw_lbl_isha to R.id.pw_time_isha, schedule.ishaMin)
            )
            val mutedBody = Color.argb(190, Color.red(theme.bodyColor), Color.green(theme.bodyColor), Color.blue(theme.bodyColor))
            for ((id, viewPair, minVal) in waqtViews) {
                val isActive = cfg.highlightActiveWaqt && nextSlot.id == id
                val lblColor = if (isActive) theme.accent else mutedBody
                val timeColor = if (isActive) theme.accent else theme.arabicColor
                views.setTextColor(viewPair.first, lblColor)
                views.setTextColor(viewPair.second, timeColor)
                views.setTextViewText(viewPair.second, fmtTime(minVal))
                views.setTextViewTextSize(viewPair.first, TypedValue.COMPLEX_UNIT_SP, (if (isActive) 11f else 10f) * scale)
                views.setTextViewTextSize(viewPair.second, TypedValue.COMPLEX_UNIT_SP, (if (isActive) 12.5f else 11f) * scale)
            }

            // Footer: Sunrise / Sahri / Iftar
            val footerParts = ArrayList<String>()
            if (cfg.showSunrise) footerParts.add("সূর্যোদয়: ${fmtFull(schedule.sunriseMin)}")
            if (cfg.showSahriIftar) {
                footerParts.add("সাহরি: ${fmtFull(schedule.sahriEndMin)}")
                footerParts.add("ইফতার: ${fmtFull(schedule.iftarMin)}")
            }
            val footerText = footerParts.joinToString("  ·  ")
            views.setViewVisibility(R.id.pw_footer_meta, if (footerText.isNotEmpty()) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.pw_footer_meta, footerText)
            views.setTextColor(R.id.pw_footer_meta, mutedBody)
            views.setTextViewTextSize(R.id.pw_footer_meta, TypedValue.COMPLEX_UNIT_SP, 10f * scale)

            // Tint action icons
            views.setInt(R.id.pw_btn_refresh, "setColorFilter", theme.accent)
            views.setInt(R.id.pw_btn_settings, "setColorFilter", theme.accent)

            // Click body -> open Prayer & Qibla screen inside MainActivity
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("open_route", "prayer_qibla")
            }
            val openPi = PendingIntent.getActivity(
                context,
                appWidgetId + 8000,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.pw_content, openPi)

            // Click refresh -> recalculate immediately
            val refreshIntent = Intent(context, PrayerWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_PRAYER_WIDGET
            }
            val refreshPi = PendingIntent.getBroadcast(
                context,
                appWidgetId + 8500,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.pw_btn_refresh, refreshPi)

            // Click settings gear -> open PrayerWidgetConfigActivity
            val configIntent = Intent(context, PrayerWidgetConfigActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val configPi = PendingIntent.getActivity(
                context,
                appWidgetId + 9000,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.pw_btn_settings, configPi)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun createBackgroundBitmap(
            context: Context,
            theme: WidgetThemeStyle,
            opacityPercent: Int,
            cornerRadiusDp: Int,
            heightPx: Int
        ): Bitmap {
            val w = 720
            val h = heightPx
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val alpha = ((opacityPercent.coerceIn(25, 100) / 100f) * 255).toInt()
            val topCol = Color.argb(alpha, Color.red(theme.bgTop), Color.green(theme.bgTop), Color.blue(theme.bgTop))
            val botCol = Color.argb(alpha, Color.red(theme.bgBottom), Color.green(theme.bgBottom), Color.blue(theme.bgBottom))
            val density = context.resources.displayMetrics.density
            val radiusPx = (cornerRadiusDp * density).coerceIn(0f, (h / 2f))

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), topCol, botCol, Shader.TileMode.CLAMP)
            }
            canvas.drawRoundRect(RectF(2f, 2f, w - 2f, h - 2f), radiusPx, radiusPx, bgPaint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = Color.argb(
                    (alpha * 0.55f).toInt(),
                    Color.red(theme.borderColor),
                    Color.green(theme.borderColor),
                    Color.blue(theme.borderColor)
                )
            }
            canvas.drawRoundRect(RectF(4f, 4f, w - 4f, h - 4f), radiusPx, radiusPx, borderPaint)
            return bmp
        }
    }
}
