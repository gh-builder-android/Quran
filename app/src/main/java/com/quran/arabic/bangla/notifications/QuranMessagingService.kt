package com.quran.arabic.bangla.notifications

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class QuranMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        subscribeDefaultTopic()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        if (data["type"] == "thursday_humanity") return

        val title = data["title"]?.takeIf { it.isNotBlank() }
            ?: message.notification?.title?.takeIf { it.isNotBlank() }
            ?: "কুরআন অ্যাপ বিজ্ঞপ্তি"
        val bodyMarkdown = data["body"]?.takeIf { it.isNotBlank() }
            ?: message.notification?.body?.takeIf { it.isNotBlank() }
            ?: ""
        val imageUrl = data["image_url"]?.takeIf { it.isNotBlank() }
            ?: message.notification?.imageUrl?.toString()?.takeIf { it.isNotBlank() }
        val linkUrl = data["link_url"]?.takeIf { it.isNotBlank() }
        val timestampMs = data["sent_at"]?.toLongOrNull() ?: System.currentTimeMillis()
        val notifId = data["id"]?.takeIf { it.isNotBlank() }
            ?: message.messageId
            ?: "fcm_$timestampMs"
        val openSurah = data["open_surah"]?.toIntOrNull() ?: 0
        val openAyah = data["open_ayah"]?.toIntOrNull() ?: 0
        val type = NotificationType.fromId(data["type"])

        val store = NotificationStoreHolder.get(applicationContext)
        store.add(
            InboxNotification(
                id = notifId,
                type = type,
                title = title,
                bodyMarkdown = bodyMarkdown,
                imageUrl = imageUrl,
                linkUrl = linkUrl,
                openSurah = openSurah,
                openAyah = openAyah,
                timestampMs = timestampMs
            )
        )

        val banner = NotificationHelper.downloadBitmap(imageUrl)
        NotificationHelper.showInboxNotification(
            context = applicationContext,
            channelId = if (type == NotificationType.APP_UPDATE) {
                NotificationHelper.CHANNEL_UPDATES
            } else {
                NotificationHelper.CHANNEL_ANNOUNCEMENTS
            },
            notificationId = 12000 + (notifId.hashCode() and 0x7FFF),
            title = title,
            bodyMarkdown = bodyMarkdown,
            bannerBitmap = banner,
            openRoute = if (type == NotificationType.APP_UPDATE) "settings" else "notifications",
            openSurah = openSurah,
            openAyah = openAyah
        )
    }

    companion object {
        const val TOPIC_ALL_USERS = "all_users"

        fun subscribeDefaultTopic() {
            try {
                FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_ALL_USERS)
            } catch (_: Exception) {
            }
        }
    }
}
