package com.quran.arabic.bangla.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AppThemeMode
import com.quran.arabic.bangla.data.ArabicFontOption
import com.quran.arabic.bangla.data.AudioTrack
import com.quran.arabic.bangla.data.DownloadState
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.TafsirDownloadState
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.ui.theme.paletteFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupWizardScreen(
    preferences: UserPreferences,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    downloadState: DownloadState,
    tafsirDownloadState: TafsirDownloadState,
    tafsirDownloadedCounts: Map<String, Int>,
    arabicDownloadedCounts: Map<Int, Int>,
    banglaDownloadedSurahs: Set<Int>,
    onThemeChange: (AppThemeMode) -> Unit,
    onArabicFontChange: (ArabicFontOption) -> Unit,
    onPrimaryTafsirChange: (String) -> Unit,
    onReciterChange: (String) -> Unit,
    onDownloadTafsir: (String) -> Unit,
    onCancelTafsirDownload: () -> Unit,
    onDownloadStarterArabic: () -> Unit,
    onDownloadAllArabic: () -> Unit,
    onDownloadBanglaFatiha: () -> Unit,
    onCancelAudioDownload: () -> Unit,
    onFinishSetup: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        // Top Step Indicator Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_quran_logo),
                    contentDescription = "Quran",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "সেটআপ গাইড · ধাপ ${QuranText.bnNum(step + 1)}/${QuranText.bnNum(totalSteps)}",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontFamily = banglaFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (step < totalSteps - 1) {
                TextButton(
                    onClick = onFinishSetup,
                    modifier = Modifier.testTag("setup_skip_button")
                ) {
                    Text("এড়িয়ে যান", fontFamily = banglaFont)
                }
            }
        }

        LinearProgressIndicator(
            progress = { (step + 1).toFloat() / totalSteps.toFloat() },
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp)
        )

        // Scrollable Step Content
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            when (step) {
                0 -> {
                    Text(
                        text = "আস-সালামু আলাইকুম",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = extraColors.accent,
                        fontFamily = banglaFont
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "প্রথমবার ব্যবহারের আগে আপনার পছন্দের থিম, আরবি ফন্ট ও অফলাইন কন্টেন্ট সাজিয়ে নিন। সম্পূর্ণ আরবি কুরআন ও বাংলা-ইংরেজি অনুবাদ ইতিমধ্যেই অফলাইনে প্রস্তুত আছে।",
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        fontFamily = banglaFont,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                                fontFamily = arabicFont,
                                fontSize = 28.sp,
                                lineHeight = 52.sp,
                                color = extraColors.arabicAccent,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।",
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text("থিম মোড বেছে নিন", fontWeight = FontWeight.SemiBold, fontFamily = banglaFont)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppThemeMode.entries) { mode ->
                            val p = paletteFor(mode).extra
                            val selected = mode == preferences.themeMode
                            Surface(
                                color = p.swatchBg,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .width(92.dp)
                                    .heightIn(min = 58.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else extraColors.divider,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onThemeChange(mode) }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(6.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(p.swatchAccent, CircleShape)
                                    ) {
                                        if (selected) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = p.swatchBg,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mode.labelBn.substringBefore(" "),
                                        fontSize = 11.sp,
                                        color = paletteFor(mode).colorScheme.onBackground,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("আরবি ফন্ট বেছে নিন", fontWeight = FontWeight.SemiBold, fontFamily = banglaFont)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ArabicFontOption.entries.forEach { font ->
                            FilterChip(
                                selected = font == preferences.arabicFont,
                                onClick = { onArabicFontChange(font) },
                                label = { Text(font.displayName, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                1 -> {
                    Text(
                        text = "তাফসীর ডাউনলোড করুন",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = extraColors.accent,
                        fontFamily = banglaFont
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "অফলাইনে পড়ার জন্য আপনার পছন্দের বাংলা তাফসীর ডাউনলোড করুন (সবই যাচাইকৃত উৎস থেকে)। চাইলে পরেও তাফসীর ট্যাব থেকে ডাউনলোড করতে পারবেন।",
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        fontFamily = banglaFont,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    QuranConstants.VERIFIED_TAFSIRS.take(5).forEach { edition ->
                        val count = tafsirDownloadedCounts[edition.slug] ?: 0
                        val done = count >= 114
                        val active = tafsirDownloadState.isDownloading && tafsirDownloadState.slug == edition.slug
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = edition.nameBn,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = banglaFont,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${edition.authorOrPublisher} · ${QuranText.bnNum(count)}/১১৪ সূরা",
                                            fontSize = 12.sp,
                                            color = if (done) extraColors.accent else extraColors.subText
                                        )
                                    }
                                    if (done) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "সম্পন্ন", tint = extraColors.accent)
                                    } else if (active) {
                                        TextButton(onClick = onCancelTafsirDownload) { Text("বাতিল") }
                                    } else {
                                        Button(
                                            onClick = {
                                                onPrimaryTafsirChange(edition.slug)
                                                onDownloadTafsir(edition.slug)
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("ডাউনলোড")
                                        }
                                    }
                                }
                                if (active) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { tafsirDownloadState.completedSurahs.toFloat() / 114f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Text(
                        text = "অডিও ডাউনলোড করুন",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = extraColors.accent,
                        fontFamily = banglaFont
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "পছন্দের ক্বারী বেছে নিয়ে ছোট সূরাগুলো (ফাতিহা ও আমপারা) অথবা সম্পূর্ণ কুরআনের অডিও ডাউনলোড করুন। ইন্টারনেট না থাকলেও তেলাওয়াত শুনতে পারবেন।",
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        fontFamily = banglaFont,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(QuranConstants.VERIFIED_RECITERS) { reciter ->
                            FilterChip(
                                selected = reciter.id == preferences.reciterId,
                                onClick = { onReciterChange(reciter.id) },
                                label = { Text(reciter.nameBn, fontSize = 12.sp) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "আরবি তেলাওয়াত (EveryAyah)",
                                fontWeight = FontWeight.Bold,
                                fontFamily = banglaFont,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "ডাউনলোড হয়েছে: ${QuranText.bnNum(arabicDownloadedCounts.size)}/১১৪ সূরা",
                                fontSize = 12.sp,
                                color = extraColors.subText
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            if (downloadState.isDownloading && downloadState.track == AudioTrack.ARABIC) {
                                val pct = if (downloadState.totalFiles > 0) {
                                    downloadState.completedFiles.toFloat() / downloadState.totalFiles.toFloat()
                                } else 0f
                                LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "সূরা ${QuranText.bnNum(downloadState.activeSurahId)}: ${QuranText.bnNum(downloadState.completedFiles)}/${QuranText.bnNum(downloadState.totalFiles)}",
                                    fontSize = 12.sp,
                                    color = extraColors.accent
                                )
                                TextButton(onClick = onCancelAudioDownload) { Text("বাতিল করুন") }
                            } else {
                                Button(
                                    onClick = onDownloadStarterArabic,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("দ্রুত শুরু: ফাতিহা ও ৩০তম পারা")
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onDownloadAllArabic,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("সম্পূর্ণ কুরআন আরবি ডাউনলোড")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "বাংলা অনুবাদসহ অডিও (Internet Archive)",
                                fontWeight = FontWeight.Bold,
                                fontFamily = banglaFont,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "ডাউনলোড হয়েছে: ${QuranText.bnNum(banglaDownloadedSurahs.size)}/১১৪ সূরা · সম্পূর্ণ বাংলা অডিওর সাইজ প্রায় ২.৬ GB, তাই অডিও ট্যাব থেকে প্রয়োজনমতো সূরা ডাউনলোড করাই ভালো।",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = extraColors.subText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            if (downloadState.isDownloading && downloadState.track == AudioTrack.BANGLA) {
                                LinearProgressIndicator(
                                    progress = { downloadState.completedFiles / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                TextButton(onClick = onCancelAudioDownload) { Text("বাতিল করুন") }
                            } else if (1 in banglaDownloadedSurahs) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extraColors.accent)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("সূরা আল-ফাতিহা বাংলা অডিও প্রস্তুত", fontSize = 13.sp, color = extraColors.accent)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onDownloadBanglaFatiha,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("পরীক্ষামূলক: সূরা আল-ফাতিহা বাংলা অডিও")
                                }
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_quran_logo),
                            contentDescription = null,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "মাশাআল্লাহ, সবকিছু প্রস্তুত!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent,
                            fontFamily = banglaFont,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                SummaryLine("আরবি কুরআন ও অনুবাদ", "১১৪ সূরা (অফলাইনে প্রস্তুত)")
                                SummaryLine("থিম মোড", preferences.themeMode.labelBn)
                                SummaryLine("আরবি ফন্ট", preferences.arabicFont.displayName)
                                SummaryLine(
                                    "তাফসীর ডাউনলোড",
                                    "${QuranText.bnNum(tafsirDownloadedCounts.count { it.value >= 114 })}টি সম্পূর্ণ"
                                )
                                SummaryLine(
                                    "আরবি অডিও",
                                    "${QuranText.bnNum(arabicDownloadedCounts.size)}/১১৪ সূরা"
                                )
                                SummaryLine(
                                    "বাংলা অডিও",
                                    "${QuranText.bnNum(banglaDownloadedSurahs.size)}/১১৪ সূরা"
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "যেকোনো সময় নিচের অডিও, তাফসীর বা সেটিংস ট্যাব থেকে বাকি সবকিছু ডাউনলোড ও পরিবর্তন করতে পারবেন।",
                            fontSize = 13.sp,
                            fontFamily = banglaFont,
                            color = extraColors.subText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Bottom Navigation Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("setup_prev_button")
                ) {
                    Text("পেছনে", fontFamily = banglaFont)
                }
            }
            Button(
                onClick = {
                    if (step < totalSteps - 1) step++ else onFinishSetup()
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("setup_next_button")
            ) {
                Text(
                    text = if (step < totalSteps - 1) "পরবর্তী ধাপ" else "কুরআন পড়া শুরু করুন",
                    fontFamily = banglaFont,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, fontSize = 14.sp, color = LocalQuranColors.current.subText)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
