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
import androidx.compose.material3.ButtonDefaults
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
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.widget.PrayerWidgetConfig
import com.quran.arabic.bangla.widget.PrayerWidgetLayout
import com.quran.arabic.bangla.widget.PrayerWidgetProvider
import com.quran.arabic.bangla.widget.WidgetThemeStyle
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerWidgetConfigScreen(
    initialConfig: PrayerWidgetConfig,
    preferences: UserPreferences,
    banglaFont: FontFamily,
    isLaunchedFromLauncher: Boolean = false,
    onBack: () -> Unit,
    onSaveAndApply: (PrayerWidgetConfig) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    var cfg by remember { mutableStateOf(initialConfig) }

    val nowCal = remember { Calendar.getInstance() }
    val nowMin = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
    val schedule = remember(
        preferences.prayerLat,
        preferences.prayerLon,
        preferences.prayerMethodId,
        preferences.prayerAsrHanafi
    ) {
        PrayerTimesCalculator.calculate(
            lat = preferences.prayerLat,
            lon = preferences.prayerLon,
            methodId = preferences.prayerMethodId,
            asrHanafi = preferences.prayerAsrHanafi,
            calendar = nowCal
        )
    }
    val (nextSlot, minsUntil) = remember(schedule, nowMin) { schedule.nextPrayer(nowMin) }
    val hijri = remember(preferences.hijriOffsetDays, preferences.useBanglaDigits) {
        IslamicData.getHijriDate(preferences.hijriOffsetDays, preferences.useBanglaDigits).formattedBn
    }

    val fmtFull = { m: Int ->
        PrayerTimesCalculator.formatMinuteOfDay(m, preferences.use24HourTime, preferences.useBanglaDigits)
    }
    val fmtCompact = { m: Int ->
        fmtFull(m).replace(" AM", "").replace(" PM", "")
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
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = extraColors.headerFg)
                    Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                }
                Text(
                    text = "নামাজের উইজেট কাস্টমাইজার",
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
        ) {
            // Live Preview Card over soft wallpaper-like backdrop
            item {
                val theme = cfg.themeStyle
                val alpha = cfg.opacityPercent / 100f
                val bgTop = Color(theme.bgTop).copy(alpha = alpha)
                val bgBot = Color(theme.bgBottom).copy(alpha = alpha)
                val accent = Color(theme.accent)
                val body = Color(theme.bodyColor)
                val primaryText = Color(theme.arabicColor)
                val borderCol = Color(theme.borderColor).copy(alpha = alpha * 0.6f)
                val scale = cfg.fontSizeScale

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "লাইভ প্রিভিউ (হোম-স্ক্রিনে যেমন দেখাবে)",
                        fontFamily = banglaFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = extraColors.subText
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF1E3A5F),
                                        Color(0xFF2D5E4C),
                                        Color(0xFF3E355A)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(cfg.cornerRadiusDp.dp))
                                .background(Brush.linearGradient(listOf(bgTop, bgBot)))
                                .border(1.5.dp, borderCol, RoundedCornerShape(cfg.cornerRadiusDp.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Header meta
                                val headerMeta = buildString {
                                    if (cfg.showCity) append(preferences.prayerCityLabel)
                                    if (cfg.showCity && cfg.showHijriDate) append("  ·  ")
                                    if (cfg.showHijriDate) append(hijri)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = headerMeta,
                                        color = accent,
                                        fontFamily = banglaFont,
                                        fontSize = (11f * scale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Filled.Settings, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                }

                                // Hero next prayer
                                if (cfg.layout == PrayerWidgetLayout.FULL_GRID || cfg.layout == PrayerWidgetLayout.COMPACT_NEXT) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "পরবর্তী ওয়াক্ত: ${nextSlot.nameBn}",
                                                color = body,
                                                fontFamily = banglaFont,
                                                fontSize = (11f * scale).sp
                                            )
                                            Text(
                                                text = fmtFull(nextSlot.minuteOfDay),
                                                color = primaryText,
                                                fontFamily = banglaFont,
                                                fontSize = (21f * scale).sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (cfg.showCountdown) {
                                            val h = minsUntil / 60
                                            val m = minsUntil % 60
                                            val cd = if (h > 0) {
                                                "বাকি ${QuranText.formatNum(h, preferences.useBanglaDigits)} ঘ. ${QuranText.formatNum(m, preferences.useBanglaDigits)} মি."
                                            } else {
                                                "বাকি ${QuranText.formatNum(m, preferences.useBanglaDigits)} মি."
                                            }
                                            Text(
                                                text = cd,
                                                color = accent,
                                                fontFamily = banglaFont,
                                                fontSize = (12f * scale).sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // 5-waqt horizontal strip
                                if (cfg.layout == PrayerWidgetLayout.FULL_GRID || cfg.layout == PrayerWidgetLayout.HORIZONTAL_BAR) {
                                    val items = listOf(
                                        Triple("fajr", "ফজর", schedule.fajrMin),
                                        Triple("dhuhr", "যোহর", schedule.dhuhrMin),
                                        Triple("asr", "আসর", schedule.asrMin),
                                        Triple("maghrib", "মাগরিব", schedule.maghribMin),
                                        Triple("isha", "ইশা", schedule.ishaMin)
                                    )
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        items.forEach { (id, lbl, minVal) ->
                                            val active = cfg.highlightActiveWaqt && nextSlot.id == id
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (active) accent.copy(alpha = 0.16f) else Color.Transparent)
                                                    .padding(vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = lbl,
                                                    color = if (active) accent else body.copy(alpha = 0.8f),
                                                    fontFamily = banglaFont,
                                                    fontSize = (10f * scale).sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = fmtCompact(minVal),
                                                    color = if (active) accent else primaryText,
                                                    fontFamily = banglaFont,
                                                    fontSize = (11f * scale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                // Footer meta
                                val footer = buildList {
                                    if (cfg.showSunrise) add("সূর্যোদয়: ${fmtFull(schedule.sunriseMin)}")
                                    if (cfg.showSahriIftar) {
                                        add("সাহরি: ${fmtFull(schedule.sahriEndMin)}")
                                        add("ইফতার: ${fmtFull(schedule.iftarMin)}")
                                    }
                                }.joinToString("  ·  ")
                                if (footer.isNotEmpty()) {
                                    Text(
                                        text = footer,
                                        color = body.copy(alpha = 0.82f),
                                        fontFamily = banglaFont,
                                        fontSize = (10f * scale).sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Layout selector
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text("উইজেট লেআউট", fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PrayerWidgetLayout.entries.forEach { layout ->
                                FilterChip(
                                    selected = cfg.layout == layout,
                                    onClick = { cfg = cfg.copy(layout = layout) },
                                    label = { Text(layout.labelBn, fontFamily = banglaFont, fontSize = 13.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // Theme swatches
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                        Text("রঙ ও থিম", fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            WidgetThemeStyle.entries.forEach { style ->
                                val selected = cfg.themeStyle == style
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { cfg = cfg.copy(themeStyle = style) }
                                        .padding(6.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(Color(style.bgTop), Color(style.bgBottom))))
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) Color(style.accent) else Color.Gray.copy(alpha = 0.4f),
                                                shape = CircleShape
                                            )
                                    ) {
                                        if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color(style.accent))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(style.labelBn, fontFamily = banglaFont, fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Visibility switches
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(14.dp)) {
                        Text("কী কী দেখাবে", fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        PrayerWidgetToggle("শহরের নাম দেখান (${preferences.prayerCityLabel})", cfg.showCity, banglaFont) { cfg = cfg.copy(showCity = it) }
                        PrayerWidgetToggle("হিজরি তারিখ দেখান", cfg.showHijriDate, banglaFont) { cfg = cfg.copy(showHijriDate = it) }
                        PrayerWidgetToggle("পরবর্তী ওয়াক্তের কাউন্টডাউন", cfg.showCountdown, banglaFont) { cfg = cfg.copy(showCountdown = it) }
                        PrayerWidgetToggle("চলমান/পরবর্তী ওয়াক্ত হাইলাইট", cfg.highlightActiveWaqt, banglaFont) { cfg = cfg.copy(highlightActiveWaqt = it) }
                        PrayerWidgetToggle("সূর্যোদয়ের সময় দেখান", cfg.showSunrise, banglaFont) { cfg = cfg.copy(showSunrise = it) }
                        PrayerWidgetToggle("সাহরি ও ইফতারের সময় দেখান", cfg.showSahriIftar, banglaFont) { cfg = cfg.copy(showSahriIftar = it) }
                    }
                }
            }

            // Sliders: opacity, corner radius, font scale
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                        Text("আকার, স্বচ্ছতা ও কোণা", fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                        Column {
                            Text(
                                "ব্যাকগ্রাউন্ড স্বচ্ছতা: ${QuranText.formatNum(cfg.opacityPercent, preferences.useBanglaDigits)}%",
                                fontFamily = banglaFont,
                                fontSize = 13.sp
                            )
                            Slider(
                                value = cfg.opacityPercent.toFloat(),
                                onValueChange = { cfg = cfg.copy(opacityPercent = it.roundToInt()) },
                                valueRange = 25f..100f
                            )
                        }

                        Column {
                            Text(
                                "কোণা গোল (Corner Radius): ${QuranText.formatNum(cfg.cornerRadiusDp, preferences.useBanglaDigits)} dp",
                                fontFamily = banglaFont,
                                fontSize = 13.sp
                            )
                            Slider(
                                value = cfg.cornerRadiusDp.toFloat(),
                                onValueChange = { cfg = cfg.copy(cornerRadiusDp = it.roundToInt()) },
                                valueRange = 0f..32f
                            )
                        }

                        Column {
                            val pct = (cfg.fontSizeScale * 100).roundToInt()
                            Text(
                                "ফন্ট স্কেল: ${QuranText.formatNum(pct, preferences.useBanglaDigits)}%",
                                fontFamily = banglaFont,
                                fontSize = 13.sp
                            )
                            Slider(
                                value = cfg.fontSizeScale,
                                onValueChange = { cfg = cfg.copy(fontSizeScale = ((it * 20).roundToInt() / 20f).coerceIn(0.85f, 1.25f)) },
                                valueRange = 0.85f..1.25f
                            )
                        }
                    }
                }
            }

            // Battery & Location tip
            item {
                Surface(color = extraColors.playingCardBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "টিপস: শহর, গণনা পদ্ধতি ও মাযহাব (হানাফি/শাফেয়ি) 'নামাজ ও কিবলা' স্ক্রিন থেকে পরিবর্তন করলে উইজেট স্বয়ংক্রিয়ভাবে আপডেট হয়। ব্যাটারি বাঁচাতে প্রতি ওয়াক্ত পরিবর্তনের সময়েই কেবল উইজেট রিফ্রেশ হয়।",
                        fontFamily = banglaFont,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Bottom actions
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (!isLaunchedFromLauncher && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    OutlinedButton(
                        onClick = {
                            onSaveAndApply(cfg)
                            val mgr = AppWidgetManager.getInstance(context)
                            val provider = ComponentName(context, PrayerWidgetProvider::class.java)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                mgr.requestPinAppWidget(provider, null, null)
                            } else {
                                Toast.makeText(
                                    context,
                                    "হোম-স্ক্রিনে চাপ দিয়ে ধরে Widgets থেকে 'নামাজের সময়সূচি' যোগ করুন।",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pin_prayer_widget_button")
                    ) {
                        Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("হোম-স্ক্রিনে দিন", fontFamily = banglaFont, fontSize = 13.sp, maxLines = 1)
                    }
                }
                Button(
                    onClick = { onSaveAndApply(cfg) },
                    colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent, contentColor = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("save_prayer_widget_button")
                ) {
                    Text("সংরক্ষণ ও প্রয়োগ", fontFamily = banglaFont, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PrayerWidgetToggle(
    label: String,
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
            text = label,
            fontFamily = banglaFont,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
