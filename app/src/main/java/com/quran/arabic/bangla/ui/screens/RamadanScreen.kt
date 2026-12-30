package com.quran.arabic.bangla.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.util.Calendar

private val RAMADAN_QURAN_REFS = listOf(
    2 to 183,
    2 to 184,
    2 to 185,
    2 to 186,
    2 to 187,
    97 to 1
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanScreen(
    surahs: List<Surah>,
    preferences: UserPreferences,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onToggleFastedDay: (Int) -> Unit,
    onResetChecklist: () -> Unit,
    onOpenAyah: (surahId: Int, ayahNum: Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    val fmt = { n: Int -> QuranText.formatNum(n, preferences.useBanglaDigits) }
    val cal = remember { Calendar.getInstance() }
    val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val schedule = remember(
        preferences.prayerLat,
        preferences.prayerLon,
        preferences.prayerMethodId,
        preferences.prayerAsrHanafi
    ) {
        PrayerTimesCalculator.calculate(
            preferences.prayerLat,
            preferences.prayerLon,
            preferences.prayerMethodId,
            preferences.prayerAsrHanafi,
            cal
        )
    }
    val fmtTime = { m: Int ->
        PrayerTimesCalculator.formatMinuteOfDay(m, preferences.use24HourTime, preferences.useBanglaDigits)
    }
    val completedDays = preferences.ramadanFastedDays.size
    var pendingDelete by remember { mutableStateOf<PendingDeleteRequest?>(null) }

    val verifiedAyahs = remember(surahs) {
        RAMADAN_QURAN_REFS.mapNotNull { (sId, aNum) ->
            val s = surahs.getOrNull(sId - 1) ?: return@mapNotNull null
            val a = s.ayahs.getOrNull(aNum - 1) ?: return@mapNotNull null
            s to a
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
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
                    text = "রমজান ও রোজা মোড",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 6.dp)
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
            // Live Sahri & Iftar summary card
            item {
                val (label, targetMin) = when {
                    nowMin < schedule.sahriEndMin -> "সাহরি শেষ হতে বাকি" to (schedule.sahriEndMin - nowMin)
                    nowMin < schedule.iftarMin -> "ইফতারের সময় হতে বাকি" to (schedule.iftarMin - nowMin)
                    else -> "আগামীকালের সাহরি পর্যন্ত" to (24 * 60 - nowMin + schedule.sahriEndMin)
                }
                val h = targetMin / 60
                val m = targetMin % 60
                Surface(color = extraColors.playingCardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${preferences.prayerCityLabel} · আজকের সাহরি ও ইফতার",
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            color = extraColors.subText
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("সাহরি শেষ", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                                Text(fmtTime(schedule.sahriEndMin), fontFamily = banglaFont, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = extraColors.accent)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("ইফতার", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                                Text(fmtTime(schedule.iftarMin), fontFamily = banglaFont, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = extraColors.accent)
                            }
                        }
                        Text(
                            text = "$label: ${fmt(h)} ঘ. ${fmt(m)} মি.",
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 30-day fasting checklist
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("৩০ দিনের রোজার চেকলিস্ট", fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "সম্পন্ন: ${fmt(completedDays)} / ${fmt(30)} দিন",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = extraColors.subText
                                )
                            }
                            if (completedDays > 0) {
                                OutlinedButton(
                                    onClick = {
                                        pendingDelete = PendingDeleteRequest(
                                            title = "রোজার চেকলিস্ট রিসেট",
                                            itemLabel = "৩০ দিনের রোজার হিসাব (${fmt(completedDays)} দিন)",
                                            impactSummary = "সংরক্ষিত সব রোজার টিকচিহ্ন মুছে আবার ০ থেকে শুরু হবে।",
                                            tier = DeleteTier.MEDIUM,
                                            confirmButtonLabel = "রিসেট নিশ্চিত করুন",
                                            onConfirm = onResetChecklist
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("রিসেট", fontFamily = banglaFont, fontSize = 12.sp)
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (completedDays / 30f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = extraColors.accent
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (day in 1..30) {
                                val done = day in preferences.ramadanFastedDays
                                Surface(
                                    color = if (done) extraColors.accent else extraColors.badgeBg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onToggleFastedDay(day) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (done) {
                                            Icon(Icons.Filled.Check, contentDescription = "রোজা সম্পন্ন", tint = MaterialTheme.colorScheme.onPrimary)
                                        } else {
                                            Text(fmt(day), fontFamily = banglaFont, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = extraColors.badgeText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Verified Quranic ayahs on Fasting & Ramadan (directly from quran.tsv)
            item {
                Text(
                    text = "কুরআনে রোজা ও রমজান (সূরা ও আয়াত রেফারেন্সসহ)",
                    fontFamily = banglaFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            verifiedAyahs.forEach { (surah, ayah) ->
                item(key = "ramadan_${surah.id}_${ayah.num}") {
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
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = extraColors.accent
                            )
                            Text(
                                text = ayah.ar,
                                fontFamily = arabicFont,
                                fontSize = 23.sp,
                                lineHeight = 42.sp,
                                color = extraColors.arabicAccent,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = ayah.bn,
                                fontFamily = banglaFont,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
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
