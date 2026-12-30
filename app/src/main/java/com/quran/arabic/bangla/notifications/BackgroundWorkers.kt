package com.quran.arabic.bangla.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.quran.arabic.bangla.data.PreferencesStore
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.update.UpdateChecker
import com.quran.arabic.bangla.widget.DailyAyahWidgetProvider
import com.quran.arabic.bangla.widget.WidgetConfig
import com.quran.arabic.bangla.widget.WidgetSourceMode
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Periodic background worker checking GitHub Releases for a newer app version
 * and sending an automatic Update notification (plus adding to the inbox).
 */
class AppUpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val current = UpdateChecker.getCurrentVersionName(applicationContext)
            val release = UpdateChecker.fetchLatestRelease()
            if (UpdateChecker.isNewerVersion(release.versionName, current)) {
                val store = NotificationStoreHolder.get(applicationContext)
                if (store.getLastNotifiedUpdateVersion() != release.versionName) {
                    store.setLastNotifiedUpdateVersion(release.versionName)
                    val title = "নতুন অ্যাপ আপডেট এসেছে (v${release.versionName})"
                    val notes = release.releaseNotes.takeIf { it.isNotBlank() }?.take(400)
                        ?: "নতুন উন্নতি ও ফিচারসহ ভার্সন ${release.versionName} প্রকাশিত হয়েছে।"
                    val bodyMd = "$notes\n\nসেটিংস → **ভার্সন ও আপডেট** থেকে এখনই ডাউনলোড করুন।"

                    store.add(
                        InboxNotification(
                            id = "update_${release.versionName}",
                            type = NotificationType.APP_UPDATE,
                            title = title,
                            bodyMarkdown = bodyMd,
                            linkUrl = release.htmlUrl,
                            timestampMs = System.currentTimeMillis()
                        )
                    )
                    NotificationHelper.showInboxNotification(
                        context = applicationContext,
                        channelId = NotificationHelper.CHANNEL_UPDATES,
                        notificationId = 9500,
                        title = title,
                        bodyMarkdown = bodyMd,
                        openRoute = "settings"
                    )
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

/**
 * Quiet once-a-day ayah notification (strictly sourced from offline quran.tsv).
 * Controlled by user toggle in Settings.
 */
class DailyAyahWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = PreferencesStore(applicationContext).state.value
        if (!prefs.dailyAyahNotificationEnabled) return Result.success()

        val cal = Calendar.getInstance()
        val dayKey = "${cal.get(Calendar.YEAR)}_${cal.get(Calendar.DAY_OF_YEAR)}"
        val picked = DailyAyahWidgetProvider.pickAyahFromAssets(
            context = applicationContext,
            config = WidgetConfig(sourceMode = WidgetSourceMode.DAILY_AUTO),
            bookmarks = prefs.bookmarks,
            forceRandom = false
        )
        val ref = "${picked.surahNameBn} ${QuranText.formatNum(picked.surah, prefs.useBanglaDigits)}:${QuranText.formatNum(picked.ayah, prefs.useBanglaDigits)}"
        val title = "আজকের আয়াত · $ref"
        val bodyMd = "**${picked.ar}**\n\n${picked.bn}\n\n— সূরা $ref"

        NotificationStoreHolder.get(applicationContext).add(
            InboxNotification(
                id = "daily_$dayKey",
                type = NotificationType.DAILY_AYAH,
                title = title,
                bodyMarkdown = bodyMd,
                openSurah = picked.surah,
                openAyah = picked.ayah,
                timestampMs = System.currentTimeMillis()
            )
        )
        NotificationHelper.showInboxNotification(
            context = applicationContext,
            channelId = NotificationHelper.CHANNEL_DAILY_AYAH,
            notificationId = 9600,
            title = title,
            bodyMarkdown = "${picked.bn} — সূরা $ref",
            openSurah = picked.surah,
            openAyah = picked.ayah
        )
        return Result.success()
    }
}

object BackgroundWorkScheduler {
    private const val WORK_UPDATE_CHECK = "periodic_app_update_check"
    private const val WORK_DAILY_AYAH = "periodic_daily_ayah"

    fun scheduleAppUpdateCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val req = PeriodicWorkRequestBuilder<AppUpdateCheckWorker>(12, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_UPDATE_CHECK,
            ExistingPeriodicWorkPolicy.KEEP,
            req
        )
    }

    fun syncDailyAyahWorker(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WORK_DAILY_AYAH)
            return
        }
        val cal = Calendar.getInstance()
        val target = (cal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= cal.timeInMillis) target.add(Calendar.DAY_OF_YEAR, 1)
        val initialDelayMs = target.timeInMillis - cal.timeInMillis

        val req = PeriodicWorkRequestBuilder<DailyAyahWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniquePeriodicWork(
            WORK_DAILY_AYAH,
            ExistingPeriodicWorkPolicy.UPDATE,
            req
        )
    }
}
