package com.quran.arabic.bangla.notifications

import androidx.compose.runtime.Immutable
import org.json.JSONObject

enum class NotificationType(val id: String, val labelBn: String) {
    CUSTOM("custom", "ঘোষণা"),
    THURSDAY_HUMANITY("thursday_humanity", "মানবতার বার্তা"),
    APP_UPDATE("app_update", "অ্যাপ আপডেট"),
    VIDEO("video", "ভিডিও"),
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
    val videoUrl: String? = null,
    val videoIsPortrait: Boolean = false,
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
        put("videoUrl", videoUrl ?: "")
        put("videoIsPortrait", videoIsPortrait)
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
            videoUrl = obj.optString("videoUrl").takeIf { it.isNotBlank() },
            videoIsPortrait = obj.optBoolean("videoIsPortrait", false),
            openSurah = obj.optInt("openSurah", 0),
            openAyah = obj.optInt("openAyah", 0),
            timestampMs = obj.optLong("timestampMs", System.currentTimeMillis()),
            isRead = obj.optBoolean("isRead", false)
        )
    }
}

data class YouTubeVideoInfo(
    val videoId: String,
    val isPortrait: Boolean
)

object VideoLinkParser {
    private val ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
    private val SHORT_URL_REGEX = Regex("youtu\\.be/([A-Za-z0-9_-]{11})")
    private val WATCH_PARAM_REGEX = Regex("[?&]v=([A-Za-z0-9_-]{11})")
    private val PATH_URL_REGEX = Regex("youtube(?:-nocookie)?\\.com/(?:embed|shorts|live|v)/([A-Za-z0-9_-]{11})")

    fun parseYouTube(rawUrl: String?): YouTubeVideoInfo? {
        if (rawUrl.isNullOrBlank()) return null
        val url = rawUrl.trim()
        val isShorts = url.contains("/shorts/", ignoreCase = true)

        if (ID_REGEX.matches(url)) {
            return YouTubeVideoInfo(videoId = url, isPortrait = false)
        }
        SHORT_URL_REGEX.find(url)?.groupValues?.getOrNull(1)?.let {
            return YouTubeVideoInfo(videoId = it, isPortrait = isShorts)
        }
        WATCH_PARAM_REGEX.find(url)?.groupValues?.getOrNull(1)?.let {
            return YouTubeVideoInfo(videoId = it, isPortrait = isShorts)
        }
        PATH_URL_REGEX.find(url)?.groupValues?.getOrNull(1)?.let {
            return YouTubeVideoInfo(videoId = it, isPortrait = isShorts)
        }
        return null
    }

    fun youtubeThumbnailUrl(videoId: String, highRes: Boolean = true): String =
        if (highRes) "https://img.youtube.com/vi/$videoId/maxresdefault.jpg"
        else "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
}

object HumanityConstants {
    const val TITLE = "আসুন, মানবতার পাশে দাঁড়াই \uD83E\uDD1D"
    const val SHORT_TITLE = "আসুন, মানবতার পাশে দাঁড়াই"
    const val NOTIFICATION_BODY =
        "আপনার সামর্থ্য অনুযায়ী আপনার এলাকার দরিদ্র ও অসহায় মানুষ, এতিম-মিসকিন এবং স্থানীয় মসজিদ-মাদ্রাসায় সরাসরি সাহায্য পৌঁছে দিন। আপনার একটি ছোট উদ্যোগ বদলে দিতে পারে একটি পরিবারের দিন।"
    const val DONATION_SCREEN_BODY =
        "এই অ্যাপে সরাসরি টাকা পাঠানোর কোনো ব্যবস্থা নেই। আমরা বিশ্বাস করি, দান শুরু হওয়া উচিত আপনার নিজের চারপাশ থেকেই।\n\nতাই আপনার সামর্থ্য অনুযায়ী আপনার এলাকার দরিদ্র ও অসহায় মানুষ, এতিম-মিসকিন এবং স্থানীয় মসজিদ-মাদ্রাসায় সরাসরি সাহায্য পৌঁছে দিন। আপনার একটি ছোট উদ্যোগ বদলে দিতে পারে একটি পরিবারের দিন।"
}
