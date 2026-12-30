package com.quran.arabic.bangla.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.quran.arabic.bangla.R

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1)
        val isSnooze = intent.getBooleanExtra(ReminderScheduler.EXTRA_IS_SNOOZE, false)
        val store = ReminderStore(context)
        val reminder = store.getById(reminderId) ?: return

        // Schedule next repeating occurrence
        if (!isSnooze && reminder.enabled) {
            ReminderScheduler.schedule(context, reminder)
        }

        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminder.id)
        }
        val fullScreenPi = PendingIntent.getActivity(
            context,
            reminder.id + 1000,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(nm)

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        val notification = builder
            .setSmallIcon(R.drawable.ic_notification_quran)
            .setContentTitle(reminder.label)
            .setContentText("কুরআন তিলাওয়াতের সময় হয়েছে")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setOngoing(true)
            .setContentIntent(fullScreenPi)
            .setFullScreenIntent(fullScreenPi, true)
            .build()

        nm.notify(NOTIF_BASE_ID + (reminder.id % 100), notification)

        try {
            context.startActivity(fullScreenIntent)
        } catch (_: Exception) {
        }
    }

    private fun ensureChannel(nm: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "কুরআন পড়ার অ্যালার্ম",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "নির্ধারিত সময়ে কুরআন পড়ার রিমাইন্ডার অ্যালার্ম"
                setSound(null, null) // AlarmActivity plays loud USAGE_ALARM sound
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(ch)
        }
    }

    companion object {
        const val CHANNEL_ID = "quran_reading_alarm"
        const val NOTIF_BASE_ID = 2000
    }
}
