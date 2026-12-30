package com.quran.arabic.bangla.widget

import android.content.Context
import android.graphics.Color
import androidx.compose.runtime.Immutable
import org.json.JSONObject

enum class WidgetThemeStyle(
    val id: String,
    val labelBn: String,
    val bgTop: Int,
    val bgBottom: Int,
    val accent: Int,
    val arabicColor: Int,
    val bodyColor: Int,
    val borderColor: Int
) {
    EMERALD_GOLD(
        "emerald_gold", "পান্না গোল্ড",
        Color.parseColor("#0D3B2E"), Color.parseColor("#062019"),
        Color.parseColor("#E3C27A"), Color.parseColor("#FFFFFF"),
        Color.parseColor("#E6F2EC"), Color.parseColor("#88E3C27A")
    ),
    AMOLED_GOLD(
        "amoled_gold", "অ্যামোলেড ব্ল্যাক",
        Color.parseColor("#0B0B0D"), Color.parseColor("#000000"),
        Color.parseColor("#F0C975"), Color.parseColor("#FFFFFF"),
        Color.parseColor("#D4D4D8"), Color.parseColor("#77F0C975")
    ),
    IVORY_PARCHMENT(
        "ivory", "আইভরি বই",
        Color.parseColor("#FAF3E0"), Color.parseColor("#EFE1C2"),
        Color.parseColor("#7A4E1D"), Color.parseColor("#2A1D11"),
        Color.parseColor("#473422"), Color.parseColor("#667A4E1D")
    ),
    ROYAL_NAVY(
        "navy", "রয়্যাল নেভি",
        Color.parseColor("#112240"), Color.parseColor("#071124"),
        Color.parseColor("#90CAF9"), Color.parseColor("#F8FAFC"),
        Color.parseColor("#CBD5E1"), Color.parseColor("#6690CAF9")
    ),
    ROSE_SAND(
        "rose", "রোজ স্যান্ড",
        Color.parseColor("#4A1E2B"), Color.parseColor("#240D15"),
        Color.parseColor("#F2C4AE"), Color.parseColor("#FFF8F6"),
        Color.parseColor("#F3DCE0"), Color.parseColor("#66F2C4AE")
    ),
    OCEAN_TEAL(
        "ocean", "ওশান টিল",
        Color.parseColor("#0B3A42"), Color.parseColor("#051F24"),
        Color.parseColor("#80DEEA"), Color.parseColor("#FFFFFF"),
        Color.parseColor("#D9F2F5"), Color.parseColor("#6680DEEA")
    );

    companion object {
        fun fromId(id: String?): WidgetThemeStyle =
            entries.firstOrNull { it.id == id } ?: EMERALD_GOLD
    }
}

enum class WidgetSourceMode(val id: String, val labelBn: String) {
    DAILY_AUTO("daily", "দৈনিক অটো আয়াত"),
    RANDOM("random", "র‍্যান্ডম আয়াত"),
    SPECIFIC_SURAH("surah", "নির্বাচিত সূরা"),
    BOOKMARKS("bookmarks", "বুকমার্ক থেকে"),
    RABBANA_DUAS("duas", "রব্বানা দোয়া");

    companion object {
        fun fromId(id: String?): WidgetSourceMode =
            entries.firstOrNull { it.id == id } ?: DAILY_AUTO
    }
}

@Immutable
data class WidgetConfig(
    val themeStyle: WidgetThemeStyle = WidgetThemeStyle.EMERALD_GOLD,
    val sourceMode: WidgetSourceMode = WidgetSourceMode.DAILY_AUTO,
    val sourceSurahId: Int = 67,
    val showArabic: Boolean = true,
    val showBangla: Boolean = true,
    val showEnglish: Boolean = false,
    val showReference: Boolean = true,
    val showHijriDate: Boolean = true,
    val showNextPrayer: Boolean = true,
    val arabicFontSizeSp: Int = 20,
    val bodyFontSizeSp: Int = 13,
    val opacityPercent: Int = 92,
    val cornerRadiusDp: Int = 22,
    val centerAlign: Boolean = true,
    val currentSurah: Int = 2,
    val currentAyah: Int = 255
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("themeStyle", themeStyle.id)
        put("sourceMode", sourceMode.id)
        put("sourceSurahId", sourceSurahId)
        put("showArabic", showArabic)
        put("showBangla", showBangla)
        put("showEnglish", showEnglish)
        put("showReference", showReference)
        put("showHijriDate", showHijriDate)
        put("showNextPrayer", showNextPrayer)
        put("arabicFontSizeSp", arabicFontSizeSp)
        put("bodyFontSizeSp", bodyFontSizeSp)
        put("opacityPercent", opacityPercent)
        put("cornerRadiusDp", cornerRadiusDp)
        put("centerAlign", centerAlign)
        put("currentSurah", currentSurah)
        put("currentAyah", currentAyah)
    }

    companion object {
        fun fromJson(obj: JSONObject): WidgetConfig = WidgetConfig(
            themeStyle = WidgetThemeStyle.fromId(obj.optString("themeStyle")),
            sourceMode = WidgetSourceMode.fromId(obj.optString("sourceMode")),
            sourceSurahId = obj.optInt("sourceSurahId", 67).coerceIn(1, 114),
            showArabic = obj.optBoolean("showArabic", true),
            showBangla = obj.optBoolean("showBangla", true),
            showEnglish = obj.optBoolean("showEnglish", false),
            showReference = obj.optBoolean("showReference", true),
            showHijriDate = obj.optBoolean("showHijriDate", true),
            showNextPrayer = obj.optBoolean("showNextPrayer", true),
            arabicFontSizeSp = obj.optInt("arabicFontSizeSp", 20).coerceIn(14, 30),
            bodyFontSizeSp = obj.optInt("bodyFontSizeSp", 13).coerceIn(10, 20),
            opacityPercent = obj.optInt("opacityPercent", 92).coerceIn(25, 100),
            cornerRadiusDp = obj.optInt("cornerRadiusDp", 22).coerceIn(0, 32),
            centerAlign = obj.optBoolean("centerAlign", true),
            currentSurah = obj.optInt("currentSurah", 2).coerceIn(1, 114),
            currentAyah = obj.optInt("currentAyah", 255).coerceAtLeast(1)
        )
    }
}

class WidgetConfigStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("quran_widget", Context.MODE_PRIVATE)

    fun load(): WidgetConfig {
        val raw = prefs.getString("config", null) ?: return WidgetConfig()
        return try {
            WidgetConfig.fromJson(JSONObject(raw))
        } catch (_: Exception) {
            WidgetConfig()
        }
    }

    fun save(config: WidgetConfig) {
        prefs.edit().putString("config", config.toJson().toString()).apply()
    }

    fun saveFromJson(obj: JSONObject) {
        save(WidgetConfig.fromJson(obj))
    }

    fun saveManualRefreshNonce(nonce: Long) {
        prefs.edit().putLong("refresh_nonce", nonce).apply()
    }

    fun getManualRefreshNonce(): Long = prefs.getLong("refresh_nonce", 0L)
}
