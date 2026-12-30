package com.quran.arabic.bangla.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.widget.DailyAyahWidgetProvider
import com.quran.arabic.bangla.widget.WidgetConfig
import com.quran.arabic.bangla.widget.WidgetSourceMode
import com.quran.arabic.bangla.widget.WidgetThemeStyle
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetConfigScreen(
    initialConfig: WidgetConfig,
    surahs: List<Surah>,
    preferences: UserPreferences,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    isLaunchedFromLauncher: Boolean = false,
    onBack: () -> Unit,
    onSaveAndApply: (WidgetConfig) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    var cfg by remember { mutableStateOf(initialConfig) }

    val previewAyah = remember(surahs, cfg.sourceMode, cfg.sourceSurahId) {
        val targetSurah = when (cfg.sourceMode) {
            WidgetSourceMode.SPECIFIC_SURAH -> surahs.getOrNull(cfg.sourceSurahId - 1)
            WidgetSourceMode.RABBANA_DUAS -> surahs.getOrNull(1)
            else -> surahs.getOrNull(1)
        }
        val ayah = when (cfg.sourceMode) {
            WidgetSourceMode.SPECIFIC_SURAH -> targetSurah?.ayahs?.firstOrNull()
            WidgetSourceMode.RABBANA_DUAS -> targetSurah?.ayahs?.getOrNull(200) // 2:201 Rabbana atina
            else -> targetSurah?.ayahs?.getOrNull(254) // 2:255 Ayatul Kursi
        }
        Triple(
            targetSurah?.bn ?: "আল বাকারা",
            ayah?.ar ?: "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
            ayah?.bn ?: "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।"
        ) to (ayah?.en ?: "In the name of Allah, the Entirely Merciful, the Especially Merciful.")
    }

    val hijriPreview = remember(preferences.hijriOffsetDays, preferences.useBanglaDigits) {
        IslamicData.getHijriDate(preferences.hijriOffsetDays, preferences.useBanglaDigits).formattedBn
    }
    val nextPrayerPreview = remember(preferences) {
        val cal = Calendar.getInstance()
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val sched = PrayerTimesCalculator.calculate(
            preferences.prayerLat, preferences.prayerLon,
            preferences.prayerMethodId, preferences.prayerAsrHanafi, cal
        )
        val (slot, _) = sched.nextPrayer(nowMin)
        "${slot.nameBn}: ${PrayerTimesCalculator.formatMinuteOfDay(slot.minuteOfDay, preferences.use24HourTime, preferences.useBanglaDigits)}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(extraColors.headerBg)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = extraColors.headerFg)
                    Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                }
                Text(
                    text = "হোম-স্ক্রিন উইজেট কাস্টমাইজার",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
                .navigationBarsPadding()
        ) {
            // LIVE PREVIEW
            item {
                val style = cfg.themeStyle
                val alpha = (cfg.opacityPercent / 100f).coerceIn(0.25f, 1f)
                val topColor = Color(style.bgTop).copy(alpha = alpha)
                val bottomColor = Color(style.bgBottom).copy(alpha = alpha)
                val accentColor = Color(style.accent)
                val arabicColor = Color(style.arabicColor)
                val bodyColor = Color(style.bodyColor)
                val align = if (cfg.centerAlign) TextAlign.Center else TextAlign.Start

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "লাইভ প্রিভিউ (হোম স্ক্রিনে যেমন দেখাবে)",
                        fontFamily = banglaFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = extraColors.subText
                    )
                    // Subtle wallpaper simulation backdrop so opacity slider is visibly clear
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF1F4E5F),
                                        Color(0xFF2D6A4F),
                                        Color(0xFF3E4C59)
                                    )
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(cfg.cornerRadiusDp.dp))
                                .background(Brush.linearGradient(listOf(topColor, bottomColor)))
                                .border(
                                    width = 1.5.dp,
                                    color = accentColor.copy(alpha = 0.55f * alpha),
                                    shape = RoundedCornerShape(cfg.cornerRadiusDp.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Column(
                                horizontalAlignment = if (cfg.centerAlign) Alignment.CenterHorizontally else Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val metaText = buildString {
                                        if (cfg.showHijriDate) append(hijriPreview)
                                        if (cfg.showHijriDate && cfg.showNextPrayer) append("  ·  ")
                                        if (cfg.showNextPrayer) append(nextPrayerPreview)
                                    }
                                    Text(
                                        text = metaText,
                                        fontFamily = banglaFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                if (cfg.showArabic) {
                                    Text(
                                        text = previewAyah.first.second,
                                        fontFamily = arabicFont,
                                        fontSize = cfg.arabicFontSizeSp.sp,
                                        lineHeight = (cfg.arabicFontSizeSp * 1.65f).sp,
                                        color = arabicColor,
                                        textAlign = align,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (cfg.showBangla) {
                                    Text(
                                        text = previewAyah.first.third,
                                        fontFamily = banglaFont,
                                        fontSize = cfg.bodyFontSizeSp.sp,
                                        lineHeight = (cfg.bodyFontSizeSp * 1.4f).sp,
                                        color = bodyColor,
                                        textAlign = align,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (cfg.showEnglish) {
                                    Text(
                                        text = previewAyah.second,
                                        fontSize = (cfg.bodyFontSizeSp - 1).coerceAtLeast(10).sp,
                                        color = bodyColor.copy(alpha = 0.85f),
                                        textAlign = align,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (cfg.showReference) {
                                    val refSurahNum = when (cfg.sourceMode) {
                                        WidgetSourceMode.SPECIFIC_SURAH -> cfg.sourceSurahId
                                        else -> 2
                                    }
                                    val refAyahNum = when (cfg.sourceMode) {
                                        WidgetSourceMode.SPECIFIC_SURAH -> 1
                                        WidgetSourceMode.RABBANA_DUAS -> 201
                                        else -> 255
                                    }
                                    Text(
                                        text = "সূরা ${previewAyah.first.first} · ${QuranText.formatNum(refSurahNum, preferences.useBanglaDigits)}:${QuranText.formatNum(refAyahNum, preferences.useBanglaDigits)}",
                                        fontFamily = banglaFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        textAlign = align,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onSaveAndApply(cfg) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("widget_save_apply_btn")
                    ) {
                        Text(
                            text = if (isLaunchedFromLauncher) "উইজেট যুক্ত করুন" else "সেভ ও আপডেট করুন",
                            fontFamily = banglaFont,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!isLaunchedFromLauncher && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        OutlinedButton(
                            onClick = {
                                onSaveAndApply(cfg)
                                val mgr = AppWidgetManager.getInstance(context)
                                val provider = ComponentName(context, DailyAyahWidgetProvider::class.java)
                                if (mgr.isRequestPinAppWidgetSupported) {
                                    mgr.requestPinAppWidget(provider, null, null)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "হোম স্ক্রিনে চেপে ধরে Widgets থেকে 'Quran' যোগ করুন",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier.heightIn(min = 50.dp)
                        ) {
                            Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("পিন করুন", fontFamily = banglaFont)
                        }
                    }
                }
            }

            // 6 Theme Templates
            item {
                WidgetSectionCard(title = "উইজেট থিম ও টেমপ্লেট (৬টি)", banglaFont = banglaFont) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetThemeStyle.entries.forEach { style ->
                            val selected = style == cfg.themeStyle
                            Surface(
                                color = Color(style.bgTop),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) extraColors.accent else extraColors.divider,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { cfg = cfg.copy(themeStyle = style) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(style.accent), CircleShape)
                                    ) {
                                        if (selected) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color(style.bgTop),
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = style.labelBn,
                                        fontFamily = banglaFont,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = Color(style.arabicColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Source Mode
            item {
                WidgetSectionCard(title = "কোন আয়াত দেখাবে?", banglaFont = banglaFont) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetSourceMode.entries.forEach { mode ->
                            FilterChip(
                                selected = mode == cfg.sourceMode,
                                onClick = { cfg = cfg.copy(sourceMode = mode) },
                                label = { Text(mode.labelBn, fontFamily = banglaFont, fontSize = 12.sp) }
                            )
                        }
                    }
                    if (cfg.sourceMode == WidgetSourceMode.SPECIFIC_SURAH) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val quickSurahs = listOf(1, 18, 36, 55, 56, 67, 112)
                        Text("দ্রুত সূরা নির্বাচন করুন:", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            quickSurahs.forEach { sId ->
                                val sName = surahs.getOrNull(sId - 1)?.bn ?: "সূরা $sId"
                                FilterChip(
                                    selected = cfg.sourceSurahId == sId,
                                    onClick = { cfg = cfg.copy(sourceSurahId = sId) },
                                    label = { Text(sName, fontFamily = banglaFont, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // Content Toggles
            item {
                WidgetSectionCard(title = "উইজেটে যা দেখাবে", banglaFont = banglaFont) {
                    WidgetToggleRow("আরবি আয়াত", cfg.showArabic, banglaFont) { cfg = cfg.copy(showArabic = it) }
                    WidgetToggleRow("বাংলা অনুবাদ", cfg.showBangla, banglaFont) { cfg = cfg.copy(showBangla = it) }
                    WidgetToggleRow("ইংরেজি অনুবাদ", cfg.showEnglish, banglaFont) { cfg = cfg.copy(showEnglish = it) }
                    WidgetToggleRow("সূরার নাম ও আয়াত নম্বর", cfg.showReference, banglaFont) { cfg = cfg.copy(showReference = it) }
                    WidgetToggleRow("হিজরি তারিখ", cfg.showHijriDate, banglaFont) { cfg = cfg.copy(showHijriDate = it) }
                    WidgetToggleRow("পরবর্তী নামাজের সময়", cfg.showNextPrayer, banglaFont) { cfg = cfg.copy(showNextPrayer = it) }
                    WidgetToggleRow("মাঝ বরাবর সাজান (Center Align)", cfg.centerAlign, banglaFont) { cfg = cfg.copy(centerAlign = it) }
                }
            }

            // Typography & Transparency Sliders
            item {
                WidgetSectionCard(title = "ফন্ট সাইজ, স্বচ্ছতা ও কোণা", banglaFont = banglaFont) {
                    Text(
                        text = "আরবি ফন্ট সাইজ: ${QuranText.formatNum(cfg.arabicFontSizeSp, preferences.useBanglaDigits)} sp",
                        fontFamily = banglaFont, fontSize = 13.sp
                    )
                    Slider(
                        value = cfg.arabicFontSizeSp.toFloat(),
                        onValueChange = { cfg = cfg.copy(arabicFontSizeSp = it.toInt()) },
                        valueRange = 14f..30f
                    )

                    Text(
                        text = "অনুবাদের ফন্ট সাইজ: ${QuranText.formatNum(cfg.bodyFontSizeSp, preferences.useBanglaDigits)} sp",
                        fontFamily = banglaFont, fontSize = 13.sp
                    )
                    Slider(
                        value = cfg.bodyFontSizeSp.toFloat(),
                        onValueChange = { cfg = cfg.copy(bodyFontSizeSp = it.toInt()) },
                        valueRange = 10f..20f
                    )

                    Text(
                        text = "ব্যাকগ্রাউন্ড স্বচ্ছতা (Opacity): ${QuranText.formatNum(cfg.opacityPercent, preferences.useBanglaDigits)}%",
                        fontFamily = banglaFont, fontSize = 13.sp
                    )
                    Slider(
                        value = cfg.opacityPercent.toFloat(),
                        onValueChange = { cfg = cfg.copy(opacityPercent = it.toInt()) },
                        valueRange = 25f..100f
                    )

                    Text(
                        text = "কোণার গোলাকৃতি (Corner Radius): ${QuranText.formatNum(cfg.cornerRadiusDp, preferences.useBanglaDigits)} dp",
                        fontFamily = banglaFont, fontSize = 13.sp
                    )
                    Slider(
                        value = cfg.cornerRadiusDp.toFloat(),
                        onValueChange = { cfg = cfg.copy(cornerRadiusDp = it.toInt()) },
                        valueRange = 0f..32f
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetSectionCard(
    title: String,
    banglaFont: FontFamily,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontFamily = banglaFont,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = LocalQuranColors.current.accent
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun WidgetToggleRow(
    title: String,
    checked: Boolean,
    banglaFont: FontFamily,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
    ) {
        Text(
            text = title,
            fontFamily = banglaFont,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
