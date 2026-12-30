package com.quran.arabic.bangla.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.quran.arabic.bangla.MainActivity
import com.quran.arabic.bangla.R
import java.net.HttpURLConnection
import java.net.URL

object NotificationHelper {
    const val CHANNEL_ANNOUNCEMENTS = "quran_announcements"
    const val CHANNEL_HUMANITY = "quran_humanity"
    const val CHANNEL_UPDATES = "quran_updates"
    const val CHANNEL_PRAYER = "quran_prayer"
    const val CHANNEL_DAILY_AYAH = "quran_daily_ayah"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(CHANNEL_ANNOUNCEMENTS, "ঘোষণা ও আপডেট বার্তা", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "কাস্টম ঘোষণা ও গুরুত্বপূর্ণ বার্তা"
            },
            NotificationChannel(CHANNEL_HUMANITY, "বৃহস্পতিবারের মানবতার বার্তা", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "প্রতি বৃহস্পতিবার মানবিক সহায়তার স্বয়ংক্রিয় ব্যানার বার্তা"
            },
            NotificationChannel(CHANNEL_UPDATES, "অ্যাপ আপডেট", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "নতুন ভার্সন প্রকাশিত হলে জানানো হয়"
            },
            NotificationChannel(CHANNEL_PRAYER, "নামাজের ওয়াক্ত অ্যালার্ট", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "৫ ওয়াক্ত নামাজ, সাহরি ও ইফতারের সময় রিমাইন্ডার"
            },
            NotificationChannel(CHANNEL_DAILY_AYAH, "দৈনিক আয়াত", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "প্রতিদিনের নীরব কুরআনের আয়াত"
            }
        )
        channels.forEach { mgr.createNotificationChannel(it) }
    }

    fun hasPostPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun stripMarkdownForTray(md: String): String {
        return md
            .replace(Regex("\\[([^\\]]+)]\\(([^)]+)\\)"), "$1")
            .replace(Regex("^#{1,6}\\s+", RegexOption.MULTILINE), "")
            .replace("**", "")
            .replace("__", "")
            .replace("*", "")
            .replace("`", "")
            .replace(Regex("^>\\s?", RegexOption.MULTILINE), "")
            .trim()
    }

    fun downloadBitmap(urlString: String?): Bitmap? {
        if (urlString.isNullOrBlank()) return null
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 12_000
                instanceFollowRedirects = true
            }
            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                conn.inputStream.use { BitmapFactory.decodeStream(it) }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    fun showInboxNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        bodyMarkdown: String,
        bannerBitmap: Bitmap? = null,
        openRoute: String = "notifications",
        openSurah: Int = 0,
        openAyah: Int = 0
    ) {
        ensureChannels(context)
        if (!hasPostPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (openSurah in 1..114) {
                putExtra("open_surah_id", openSurah)
                putExtra("open_ayah_num", openAyah.coerceAtLeast(1))
            } else {
                putExtra("open_route", openRoute)
            }
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val plainBody = stripMarkdownForTray(bodyMarkdown)
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(plainBody)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (bannerBitmap != null) {
            builder.setLargeIcon(bannerBitmap)
            builder.setStyle(
                NotificationCompat.BigPictureStyle()
                    .bigPicture(bannerBitmap)
                    .setSummaryText(plainBody)
                    .setBigContentTitle(title)
            )
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(plainBody))
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
        }
    }

    fun showHumanityBannerNow(context: Context, weekKey: String) {
        val store = NotificationStoreHolder.get(context)
        val notifId = "thursday_$weekKey"
        store.add(
            InboxNotification(
                id = notifId,
                type = NotificationType.THURSDAY_HUMANITY,
                title = HumanityConstants.TITLE,
                bodyMarkdown = HumanityConstants.NOTIFICATION_BODY,
                useLocalHumanityBanner = true,
                timestampMs = System.currentTimeMillis()
            )
        )
        val banner = BitmapFactory.decodeResource(context.resources, R.drawable.banner_humanity)
        showInboxNotification(
            context = context,
            channelId = CHANNEL_HUMANITY,
            notificationId = 9000 + (weekKey.hashCode() and 0x3FF),
            title = HumanityConstants.TITLE,
            bodyMarkdown = HumanityConstants.NOTIFICATION_BODY,
            bannerBitmap = banner,
            openRoute = "notifications"
        )
    }
}
