package com.quran.arabic.bangla.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

import com.quran.arabic.bangla.notifications.PrayerAlertScheduler
import com.quran.arabic.bangla.notifications.ThursdayBannerScheduler
import com.quran.arabic.bangla.widget.PrayerWidgetProvider

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            ReminderScheduler.rescheduleAll(context)
            ThursdayBannerScheduler.scheduleNext(context)
            PrayerAlertScheduler.scheduleNext(context)
            PrayerWidgetProvider.refreshAll(context)
        }
    }
}
