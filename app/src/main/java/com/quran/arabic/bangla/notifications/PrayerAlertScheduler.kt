package com.quran.arabic.bangla.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.PreferencesStore
import java.util.Calendar

/**
 * Battery-friendly per-waqt prayer alert scheduler.
 * Schedules only the single next enabled waqt alert, then chains the following one.
 */
object PrayerAlertScheduler {
    private const val REQUEST_CODE = 8855
    const val EXTRA_WAQT_NAME = "waqt_name"

    val ALERT_IDS = listOf(
        "fajr" to "ফজর",
        "dhuhr" to "যোহর",
        "asr" to "আসর",
        "maghrib" to "মাগরিব",
        "isha" to "ইশা",
        "sahri" to "সাহরি শেষ",
        "iftar" to "ইফতার"
    )

    fun scheduleNext(context: Context) {
        val prefs = PreferencesStore(context).state.value
        val enabled = prefs.enabledPrayerAlerts
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (enabled.isEmpty()) {
            val cancelIntent = Intent(context, PrayerAlertReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
            return
        }

        val now = Calendar.getInstance()
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val candidates = ArrayList<Triple<String, String, Long>>()
        for (dayOffset in 0..1) {
            val cal = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
            val sched = PrayerTimesCalculator.calculate(
                lat = prefs.prayerLat,
                lon = prefs.prayerLon,
                methodId = prefs.prayerMethodId,
                asrHanafi = prefs.prayerAsrHanafi,
                calendar = cal
            )
            val daySlots = listOf(
                Triple("fajr", "ফজর", sched.fajrMin),
                Triple("dhuhr", "যোহর", sched.dhuhrMin),
                Triple("asr", "আসর", sched.asrMin),
                Triple("maghrib", "মাগরিব", sched.maghribMin),
                Triple("isha", "ইশা", sched.ishaMin),
                Triple("sahri", "সাহরি শেষ", sched.sahriEndMin),
                Triple("iftar", "ইফতার", sched.iftarMin)
            )
            for ((id, label, minOfDay) in daySlots) {
                if (id !in enabled) continue
                if (dayOffset == 0 && minOfDay <= nowMin) continue
                val trigger = (cal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, minOfDay / 60)
                    set(Calendar.MINUTE, minOfDay % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                candidates.add(Triple(id, label, trigger))
            }
        }

        val next = candidates.minByOrNull { it.third } ?: return
        val intent = Intent(context, PrayerAlertReceiver::class.java).apply {
            putExtra(EXTRA_WAQT_NAME, next.second)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.third, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.third, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.third, pi)
        }
    }
}

class PrayerAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val waqtName = intent.getStringExtra(PrayerAlertScheduler.EXTRA_WAQT_NAME) ?: "নামাজ"
        val prefs = PreferencesStore(context).state.value
        NotificationHelper.showInboxNotification(
            context = context,
            channelId = NotificationHelper.CHANNEL_PRAYER,
            notificationId = 9700 + (waqtName.hashCode() and 0xFF),
            title = "$waqtName-এর সময় হয়েছে",
            bodyMarkdown = "${prefs.prayerCityLabel} — নামাজ ও কিবলা সময়সূচি দেখতে ট্যাপ করুন।",
            openRoute = "prayer_qibla"
        )
        PrayerAlertScheduler.scheduleNext(context)
    }
}
