package com.quran.arabic.bangla.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Automatic weekly Thursday humanity reminder using the bundled
 * `R.drawable.banner_humanity` Islamic banner.
 */
object ThursdayBannerScheduler {
    private const val REQUEST_CODE = 8804

    fun currentWeekKey(cal: Calendar = Calendar.getInstance()): String =
        "${cal.get(Calendar.YEAR)}_W${cal.get(Calendar.WEEK_OF_YEAR)}"

    fun scheduleNext(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance()
        val next = (now.clone() as Calendar).apply {
            set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (next.timeInMillis <= now.timeInMillis) {
            next.add(Calendar.WEEK_OF_YEAR, 1)
        }
        val intent = Intent(context, ThursdayBannerReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
        }
    }

    /** If the user opens the app on a Thursday after 9 AM and missed the alarm, trigger once this week. */
    fun checkCatchUpIfThursday(context: Context) {
        val now = Calendar.getInstance()
        if (now.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY && now.get(Calendar.HOUR_OF_DAY) >= 9) {
            NotificationHelper.showHumanityBannerNow(context, currentWeekKey(now))
        }
    }
}

class ThursdayBannerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val weekKey = ThursdayBannerScheduler.currentWeekKey()
        NotificationHelper.showHumanityBannerNow(context, weekKey)
        ThursdayBannerScheduler.scheduleNext(context)
    }
}
