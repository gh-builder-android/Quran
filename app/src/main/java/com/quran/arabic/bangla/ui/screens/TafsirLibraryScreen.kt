package com.quran.arabic.bangla.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.TafsirDisplayMode
import com.quran.arabic.bangla.data.TafsirDownloadState
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TafsirLibraryScreen(
    preferences: UserPreferences,
    tafsirDownloadState: TafsirDownloadState,
    tafsirDownloadedCounts: Map<String, Int>,
    totalTafsirBytes: Long,
    banglaFont: FontFamily,
    onPrimaryChange: (String) -> Unit,
    onSecondaryChange: (String) -> Unit,
    onDisplayModeChange: (TafsirDisplayMode) -> Unit,
    onDownloadEdition: (String) -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteEdition: (String) -> Unit
) {
    val extraColors = LocalQuranColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "তাফসীর লাইব্রেরি",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = QuranText.formatBytes(totalTafsirBytes),
                    color = extraColors.headerAccent,
                    fontSize = 13.sp
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "পড়ার সময় প্রদর্শন মোড",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = banglaFont,
                            color = extraColors.accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "রিডার স্ক্রিনে যেকোনো আয়াতের নিচে 'তাফসীর' চাপলে একটি বা দুইটি তাফসীর একসাথে দেখাবে।",
                            fontSize = 12.sp,
                            fontFamily = banglaFont,
                            color = extraColors.subText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TafsirDisplayMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = preferences.tafsirDisplayMode == mode,
                                    onClick = { onDisplayModeChange(mode) },
                                    label = { Text(mode.labelBn, fontFamily = banglaFont) }
                                )
                            }
                        }
                    }
                }
            }

            items(items = QuranConstants.VERIFIED_TAFSIRS, key = { it.slug }) { edition ->
                val isPrimary = edition.slug == preferences.primaryTafsirSlug
                val isSecondary = edition.slug == preferences.secondaryTafsirSlug
                val count = tafsirDownloadedCounts[edition.slug] ?: 0
                val complete = count >= 114
                val activeDownload = tafsirDownloadState.isDownloading && tafsirDownloadState.slug == edition.slug

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = edition.nameBn,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = banglaFont,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = extraColors.badgeBg,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = edition.languageLabel,
                                            color = extraColors.badgeText,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = edition.authorOrPublisher,
                                    fontSize = 12.sp,
                                    color = extraColors.subText
                                )
                                Text(
                                    text = if (complete) "অফলাইনে প্রস্তুত (১১৪/১১৪ সূরা)"
                                    else "${QuranText.bnNum(count)}/১১৪ সূরা ডাউনলোড হয়েছে",
                                    fontSize = 12.sp,
                                    color = if (complete) extraColors.accent else extraColors.subText
                                )
                            }

                            if (activeDownload) {
                                IconButton(onClick = onCancelDownload) {
                                    Icon(Icons.Filled.Close, contentDescription = "বাতিল", tint = extraColors.accent)
                                }
                            } else if (complete) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "সম্পন্ন",
                                    tint = extraColors.accent
                                )
                                IconButton(onClick = { onDeleteEdition(edition.slug) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "মুছে ফেলুন", tint = extraColors.subText)
                                }
                            } else {
                                IconButton(
                                    onClick = { onDownloadEdition(edition.slug) },
                                    modifier = Modifier.testTag("download_tafsir_${edition.slug}")
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = "ডাউনলোড", tint = extraColors.accent)
                                }
                                if (count > 0) {
                                    IconButton(onClick = { onDeleteEdition(edition.slug) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "মুছে ফেলুন", tint = extraColors.subText)
                                    }
                                }
                            }
                        }

                        if (activeDownload) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { tafsirDownloadState.completedSurahs.toFloat() / 114f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "ডাউনলোড চলছে: ${QuranText.bnNum(tafsirDownloadState.completedSurahs)}/১১৪ সূরা",
                                fontSize = 12.sp,
                                color = extraColors.accent,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isPrimary,
                                onClick = { onPrimaryChange(edition.slug) },
                                label = { Text(if (isPrimary) "✓ প্রাথমিক" else "প্রাথমিক করুন", fontSize = 12.sp) }
                            )
                            FilterChip(
                                selected = isSecondary,
                                onClick = { onSecondaryChange(edition.slug) },
                                label = { Text(if (isSecondary) "✓ দ্বিতীয়" else "দ্বিতীয় করুন", fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        }
    }
}
