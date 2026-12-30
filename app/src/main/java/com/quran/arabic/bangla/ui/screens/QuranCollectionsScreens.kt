package com.quran.arabic.bangla.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.HistoryEntry
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun CollectionHeader(title: String, banglaFont: FontFamily, onBack: () -> Unit) {
    val extraColors = LocalQuranColors.current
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
                text = title,
                color = extraColors.headerFg,
                fontFamily = banglaFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(start = 6.dp)
            )
        }
    }
}

@Composable
fun RabbanaDuasScreen(
    surahs: List<Surah>,
    useBanglaDigits: Boolean,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onOpenAyah: (surahId: Int, ayahNum: Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    var selectedTab by remember { mutableStateOf("rabbana") }
    val fmt = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }

    val rabbanaAyahs = remember(surahs) {
        surahs.flatMap { s ->
            s.ayahs.filter { it.ar.contains("رَبَّنَا") || it.ar.contains("رَبَّنَا") }
                .map { s to it }
        }
    }

    val activeList = remember(selectedTab, surahs, rabbanaAyahs) {
        if (selectedTab == "rabbana") {
            rabbanaAyahs
        } else {
            val cat = IslamicData.SUBJECT_CATEGORIES.firstOrNull { it.id == selectedTab }
            cat?.refs?.mapNotNull { (sId, aNum) ->
                val s = surahs.getOrNull(sId - 1) ?: return@mapNotNull null
                val a = s.ayahs.getOrNull(aNum - 1) ?: return@mapNotNull null
                s to a
            } ?: emptyList()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CollectionHeader("রব্বানা দোয়া ও বিষয়ভিত্তিক আয়াত", banglaFont, onBack)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedTab == "rabbana",
                    onClick = { selectedTab = "rabbana" },
                    label = { Text("সকল রব্বানা (${fmt(rabbanaAyahs.size)})", fontFamily = banglaFont) }
                )
            }
            items(IslamicData.SUBJECT_CATEGORIES, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedTab == cat.id,
                    onClick = { selectedTab = cat.id },
                    label = { Text(cat.titleBn, fontFamily = banglaFont) }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            items(activeList, key = { "${it.first.id}:${it.second.num}" }) { (surah, ayah) ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenAyah(surah.id, ayah.num) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "সূরা ${surah.bn} · ${fmt(ayah.surah)}:${fmt(ayah.num)}",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Text(
                            text = ayah.ar,
                            fontFamily = arabicFont,
                            fontSize = 24.sp,
                            lineHeight = 44.sp,
                            color = extraColors.arabicAccent,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = ayah.bn,
                            fontFamily = banglaFont,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SajdahListScreen(
    surahs: List<Surah>,
    useBanglaDigits: Boolean,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onOpenAyah: (surahId: Int, ayahNum: Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    val fmt = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CollectionHeader("সিজদার আয়াতসমূহ (${fmt(IslamicData.SAJDAH_AYAHS.size)}টি)", banglaFont, onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            items(IslamicData.SAJDAH_AYAHS, key = { "${it.surah}:${it.ayah}" }) { entry ->
                val surah = surahs.getOrNull(entry.surah - 1)
                val ayah = surah?.ayahs?.getOrNull(entry.ayah - 1)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenAyah(entry.surah, entry.ayah) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "সূরা ${surah?.bn ?: entry.surah} · ${fmt(entry.surah)}:${fmt(entry.ayah)}",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Text(text = entry.noteBn, fontFamily = banglaFont, fontSize = 11.sp, color = extraColors.subText)
                        if (ayah != null) {
                            Text(
                                text = ayah.ar,
                                fontFamily = arabicFont,
                                fontSize = 22.sp,
                                lineHeight = 38.sp,
                                color = extraColors.arabicAccent,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = ayah.bn,
                                fontFamily = banglaFont,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReadingHistoryScreen(
    surahs: List<Surah>,
    history: List<HistoryEntry>,
    useBanglaDigits: Boolean,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onOpenAyah: (surahId: Int, ayahNum: Int) -> Unit,
    onClearHistory: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    val fmt = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }
    var pendingDelete by remember { mutableStateOf<PendingDeleteRequest?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CollectionHeader("রিডিং হিস্ট্রি (সাম্প্রতিক পড়া)", banglaFont, onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            if (history.isEmpty()) {
                item {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "এখনো কোনো পড়ার ইতিহাস নেই। যেকোনো সূরা পড়লে এখানে স্বয়ংক্রিয়ভাবে সংরক্ষিত হবে।",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            color = extraColors.subText,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                item {
                    OutlinedButton(
                        onClick = {
                            pendingDelete = PendingDeleteRequest(
                                title = "রিডিং হিস্ট্রি মুছুন",
                                itemLabel = "সকল পড়ার ইতিহাস (${fmt(history.size)}টি)",
                                impactSummary = "আপনি সম্প্রতি যেসব সূরা ও আয়াত পড়েছেন তার সম্পূর্ণ তালিকা স্থায়ীভাবে মুছে যাবে।",
                                tier = DeleteTier.MEDIUM,
                                confirmButtonLabel = "সব মুছে ফেলুন",
                                onConfirm = onClearHistory
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("ইতিহাস মুছে ফেলুন", fontFamily = banglaFont)
                    }
                }
                items(history, key = { "${it.surah}:${it.timestampMs}" }) { item ->
                    val s = surahs.getOrNull(item.surah - 1)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenAyah(item.surah, item.ayah) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "সূরা ${s?.bn ?: item.surah}",
                                    fontFamily = banglaFont,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "আয়াত ${fmt(item.ayah)} · ${dateFmt.format(Date(item.timestampMs))}",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = extraColors.subText
                                )
                            }
                            Text("খুলুন", fontFamily = banglaFont, color = extraColors.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { req ->
        MultiStepDeleteDialog(
            request = req,
            banglaFont = banglaFont,
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
fun HijriCalendarScreen(
    preferences: UserPreferences,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onSetHijriOffset: (Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    val today = remember(preferences.hijriOffsetDays, preferences.useBanglaDigits) {
        IslamicData.getHijriDate(preferences.hijriOffsetDays, preferences.useBanglaDigits)
    }
    val fmt = { n: Int -> QuranText.formatNum(n, preferences.useBanglaDigits) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CollectionHeader("হিজরি ক্যালেন্ডার ও ইসলামি দিবস", banglaFont, onBack)
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Surface(color = extraColors.playingCardBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
                        Text("আজকের হিজরি তারিখ", fontFamily = banglaFont, fontSize = 13.sp, color = extraColors.subText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(today.formattedBn, fontFamily = banglaFont, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = extraColors.accent)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("স্থানীয় চাঁদ দেখা অনুযায়ী তারিখ সমন্বয় করুন:", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(-2, -1, 0, 1, 2).forEach { off ->
                                FilterChip(
                                    selected = preferences.hijriOffsetDays == off,
                                    onClick = { onSetHijriOffset(off) },
                                    label = { Text(if (off > 0) "+${fmt(off)}" else fmt(off), fontFamily = banglaFont) }
                                )
                            }
                        }
                    }
                }
            }

            items(IslamicData.ISLAMIC_EVENTS, key = { "${it.month}_${it.day}" }) { ev ->
                val daysLeft = IslamicData.daysUntilHijriEvent(today, ev.month, ev.day)
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.titleBn, fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(ev.subtitleBn, fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                        }
                        Text(
                            text = if (daysLeft == 0) "আজ" else "~${fmt(daysLeft)} দিন বাকি",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                    }
                }
            }
        }
    }
}
