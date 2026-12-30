package com.quran.arabic.bangla.notifications

import androidx.compose.runtime.Immutable
import org.json.JSONObject

enum class NotificationType(val id: String, val labelBn: String) {
    CUSTOM("custom", "ঘোষণা"),
    THURSDAY_HUMANITY("thursday_humanity", "মানবতার বার্তা"),
    APP_UPDATE("app_update", "অ্যাপ আপডেট"),
    DAILY_AYAH("daily_ayah", "দৈনিক আয়াত");

    companion object {
        fun fromId(id: String?): NotificationType =
            entries.firstOrNull { it.id == id } ?: CUSTOM
    }
}

@Immutable
data class InboxNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val bodyMarkdown: String,
    val imageUrl: String? = null,
    val useLocalHumanityBanner: Boolean = false,
    val linkUrl: String? = null,
    val openSurah: Int = 0,
    val openAyah: Int = 0,
    val timestampMs: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("type", type.id)
        put("title", title)
        put("bodyMarkdown", bodyMarkdown)
        put("imageUrl", imageUrl ?: "")
        put("useLocalHumanityBanner", useLocalHumanityBanner)
        put("linkUrl", linkUrl ?: "")
        put("openSurah", openSurah)
        put("openAyah", openAyah)
        put("timestampMs", timestampMs)
        put("isRead", isRead)
    }

    companion object {
        fun fromJson(obj: JSONObject): InboxNotification = InboxNotification(
            id = obj.optString("id", System.currentTimeMillis().toString()),
            type = NotificationType.fromId(obj.optString("type")),
            title = obj.optString("title", ""),
            bodyMarkdown = obj.optString("bodyMarkdown", ""),
            imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() },
            useLocalHumanityBanner = obj.optBoolean("useLocalHumanityBanner", false),
            linkUrl = obj.optString("linkUrl").takeIf { it.isNotBlank() },
            openSurah = obj.optInt("openSurah", 0),
            openAyah = obj.optInt("openAyah", 0),
            timestampMs = obj.optLong("timestampMs", System.currentTimeMillis()),
            isRead = obj.optBoolean("isRead", false)
        )
    }
}

object HumanityConstants {
    const val TITLE = "আসুন, মানবতার পাশে দাঁড়াই \uD83E\uDD1D"
    const val SHORT_TITLE = "আসুন, মানবতার পাশে দাঁড়াই"
    const val NOTIFICATION_BODY =
        "আপনার সামর্থ্য অনুযায়ী আপনার এলাকার দরিদ্র ও অসহায় মানুষ, এতিম-মিসকিন এবং স্থানীয় মসজিদ-মাদ্রাসায় সরাসরি সাহায্য পৌঁছে দিন। আপনার একটি ছোট উদ্যোগ বদলে দিতে পারে একটি পরিবারের দিন।"
    const val DONATION_SCREEN_BODY =
        "এই অ্যাপে সরাসরি টাকা পাঠানোর কোনো ব্যবস্থা নেই। আমরা বিশ্বাস করি, দান শুরু হওয়া উচিত আপনার নিজের চারপাশ থেকেই।\n\nতাই আপনার সামর্থ্য অনুযায়ী আপনার এলাকার দরিদ্র ও অসহায় মানুষ, এতিম-মিসকিন এবং স্থানীয় মসজিদ-মাদ্রাসায় সরাসরি সাহায্য পৌঁছে দিন। আপনার একটি ছোট উদ্যোগ বদলে দিতে পারে একটি পরিবারের দিন।"
}
