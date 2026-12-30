package com.quran.arabic.bangla.widget

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONObject

enum class PrayerWidgetLayout(val id: String, val labelBn: String) {
    FULL_GRID("full_grid", "সম্পূর্ণ সময়সূচি"),
    COMPACT_NEXT("compact_next", "পরবর্তী ওয়াক্ত"),
    HORIZONTAL_BAR("horizontal_bar", "অনুভূমিক বার");

    companion object {
        fun fromId(id: String?): PrayerWidgetLayout =
            entries.firstOrNull { it.id == id } ?: FULL_GRID
    }
}

@Immutable
data class PrayerWidgetConfig(
    val themeStyle: WidgetThemeStyle = WidgetThemeStyle.EMERALD_GOLD,
    val layout: PrayerWidgetLayout = PrayerWidgetLayout.FULL_GRID,
    val showCity: Boolean = true,
    val showHijriDate: Boolean = true,
    val showSunrise: Boolean = true,
    val showSahriIftar: Boolean = true,
    val showCountdown: Boolean = true,
    val highlightActiveWaqt: Boolean = true,
    val opacityPercent: Int = 92,
    val cornerRadiusDp: Int = 22,
    val fontSizeScale: Float = 1.0f
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("themeStyle", themeStyle.id)
        put("layout", layout.id)
        put("showCity", showCity)
        put("showHijriDate", showHijriDate)
        put("showSunrise", showSunrise)
        put("showSahriIftar", showSahriIftar)
        put("showCountdown", showCountdown)
        put("highlightActiveWaqt", highlightActiveWaqt)
        put("opacityPercent", opacityPercent)
        put("cornerRadiusDp", cornerRadiusDp)
        put("fontSizeScale", fontSizeScale.toDouble())
    }

    companion object {
        fun fromJson(obj: JSONObject): PrayerWidgetConfig = PrayerWidgetConfig(
            themeStyle = WidgetThemeStyle.fromId(obj.optString("themeStyle")),
            layout = PrayerWidgetLayout.fromId(obj.optString("layout")),
            showCity = obj.optBoolean("showCity", true),
            showHijriDate = obj.optBoolean("showHijriDate", true),
            showSunrise = obj.optBoolean("showSunrise", true),
            showSahriIftar = obj.optBoolean("showSahriIftar", true),
            showCountdown = obj.optBoolean("showCountdown", true),
            highlightActiveWaqt = obj.optBoolean("highlightActiveWaqt", true),
            opacityPercent = obj.optInt("opacityPercent", 92).coerceIn(25, 100),
            cornerRadiusDp = obj.optInt("cornerRadiusDp", 22).coerceIn(0, 32),
            fontSizeScale = obj.optDouble("fontSizeScale", 1.0).toFloat().coerceIn(0.85f, 1.25f)
        )
    }
}

class PrayerWidgetConfigStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("prayer_widget", Context.MODE_PRIVATE)

    fun load(): PrayerWidgetConfig {
        val raw = prefs.getString("config", null) ?: return PrayerWidgetConfig()
        return try {
            PrayerWidgetConfig.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            PrayerWidgetConfig()
        }
    }

    fun save(config: PrayerWidgetConfig) {
        prefs.edit().putString("config", config.toJson().toString()).apply()
    }
}
