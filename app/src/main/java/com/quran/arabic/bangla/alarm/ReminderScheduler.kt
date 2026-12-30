package com.quran.arabic.bangla.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object ReminderScheduler {

    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_IS_SNOOZE = "extra_is_snooze"

    fun canScheduleExact(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun schedule(context: Context, reminder: QuranReminder) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!reminder.enabled || reminder.daysOfWeek.isEmpty()) {
            cancel(context, reminder.id)
            return
        }
        val triggerAt = computeNextTriggerMillis(reminder.hour, reminder.minute, reminder.daysOfWeek)
        val pi = alarmPendingIntent(context, reminder.id, isSnooze = false)
        scheduleExactOrFallback(context, am, triggerAt, pi)
    }

    fun scheduleSnooze(context: Context, reminderId: Int, minutes: Int = 5) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        val pi = alarmPendingIntent(context, reminderId + 50_000, isSnooze = true, targetId = reminderId)
        scheduleExactOrFallback(context, am, triggerAt, pi)
    }

    fun cancel(context: Context, reminderId: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(alarmPendingIntent(context, reminderId, isSnooze = false))
    }

    fun rescheduleAll(context: Context) {
        val store = ReminderStore(context)
        for (r in store.getAll()) {
            if (r.enabled) schedule(context, r) else cancel(context, r.id)
        }
    }

    private fun scheduleExactOrFallback(
        context: Context,
        am: AlarmManager,
        triggerAt: Long,
        pi: PendingIntent
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                val showIntent = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, com.quran.arabic.bangla.MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showIntent), pi)
            }
        } catch (_: Exception) {
            try {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } catch (_: Exception) {
            }
        }
    }

    private fun alarmPendingIntent(
        context: Context,
        requestCode: Int,
        isSnooze: Boolean,
        targetId: Int = requestCode
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, targetId)
            putExtra(EXTRA_IS_SNOOZE, isSnooze)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun getNextUpcomingReminder(reminders: List<QuranReminder>): Pair<QuranReminder, Long>? {
        val now = System.currentTimeMillis()
        return reminders
            .filter { it.enabled && it.daysOfWeek.isNotEmpty() }
            .map { it to computeNextTriggerMillis(it.hour, it.minute, it.daysOfWeek) }
            .filter { it.second > now }
            .minByOrNull { it.second }
    }

    fun computeNextTriggerMillis(hour: Int, minute: Int, days: Set<Int>): Long {
        val now = Calendar.getInstance()
        for (offset in 0..7) {
            val candidate = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dow = candidate.get(Calendar.DAY_OF_WEEK)
            if (dow in days && candidate.timeInMillis > now.timeInMillis + 1_000L) {
                return candidate.timeInMillis
            }
        }
        return now.timeInMillis + 24 * 60 * 60 * 1000L
    }
}
