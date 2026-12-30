package com.quran.arabic.bangla.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Permanently active weekly Thursday banner notification ("আসুন, মানবতার পাশে দাঁড়াই").
 * Not exposed as an in-app toggle per user specification.
 */
object ThursdayBannerScheduler {
    private const val REQUEST_CODE = 8804

    fun weekKey(cal: Calendar = Calendar.getInstance()): String =
        "${cal.get(Calendar.YEAR)}_W${cal.get(Calendar.WEEK_OF_YEAR)}"

    fun nextThursdayNineAmMillis(now: Calendar = Calendar.getInstance()): Long {
        val target = (now.clone() as Calendar).apply {
            set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis + 60_000L) {
            target.add(Calendar.DAY_OF_YEAR, 7)
        }
        return target.timeInMillis
    }

    fun scheduleNext(context: Context) {
        val triggerAt = nextThursdayNineAmMillis()
        val intent = Intent(context, ThursdayBannerReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    /** If today is Thursday past 9:00 AM and this week's banner hasn't fired yet, show it safely once. */
    fun checkCatchUpIfThursday(context: Context) {
        val cal = Calendar.getInstance()
        if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY && cal.get(Calendar.HOUR_OF_DAY) >= 9) {
            val key = weekKey(cal)
            val store = NotificationStoreHolder.get(context)
            if (store.getLastThursdayWeekKey() != key) {
                store.setLastThursdayWeekKey(key)
                NotificationHelper.showHumanityBannerNow(context, key)
            }
        }
    }
}

class ThursdayBannerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = ThursdayBannerScheduler.weekKey()
        val store = NotificationStoreHolder.get(context)
        if (store.getLastThursdayWeekKey() != key) {
            store.setLastThursdayWeekKey(key)
            NotificationHelper.showHumanityBannerNow(context, key)
        }
        ThursdayBannerScheduler.scheduleNext(context)
    }
}
