package com.quran.arabic.bangla.ui.components

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.ui.NuzulSectionResult
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

/**
 * Full-screen dialog displaying verified offline Shaan-e-Nuzul / Surah revelation context.
 * Never auto-downloads and never fabricates missing entries.
 */
@Composable
fun ShaneNuzulSheet(
    surah: Surah,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    loadLocalShaneNuzul: suspend () -> List<NuzulSectionResult>,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val extraColors = LocalQuranColors.current

    var loading by remember { mutableStateOf(true) }
    var sections by remember { mutableStateOf<List<NuzulSectionResult>>(emptyList()) }
    var selectedIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(surah.id) {
        loading = true
        val data = loadLocalShaneNuzul()
        sections = data
        val bestIdx = data.indexOfFirst { it.isDownloaded && it.entries.isNotEmpty() }
            .takeIf { it >= 0 }
            ?: data.indexOfFirst { it.isDownloaded }.takeIf { it >= 0 }
            ?: 0
        selectedIdx = bestIdx
        loading = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Full-screen top header bar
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
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = extraColors.headerFg
                        )
                        Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).padding(end = 16.dp)
                    ) {
                        Text(
                            text = "শানে নুযূল ও প্রেক্ষাপট",
                            color = extraColors.headerFg,
                            fontFamily = banglaFont,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "সূরা ${QuranText.bnNum(surah.id)}: ${surah.bn} · ${if (surah.meccan) "মক্কী" else "মাদানী"}",
                            color = extraColors.headerAccent,
                            fontFamily = banglaFont,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (loading) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("অফলাইন তথ্য লোড হচ্ছে…", fontFamily = banglaFont, fontSize = 14.sp)
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        sections.forEachIndexed { idx, section ->
                            FilterChip(
                                selected = selectedIdx == idx,
                                onClick = { selectedIdx = idx },
                                label = {
                                    Text(
                                        text = section.edition.languageLabel,
                                        fontFamily = banglaFont,
                                        fontSize = 13.sp
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val current = sections.getOrNull(selectedIdx)
                    val scrollState = rememberScrollState()

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .padding(bottom = 24.dp)
                    ) {
                        // Compact surah summary header card
                        Surface(
                            color = extraColors.playingCardBg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HistoryEdu,
                                    contentDescription = null,
                                    tint = extraColors.accent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${surah.bn} (${surah.meaning})",
                                        fontFamily = banglaFont,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${if (surah.meccan) "মক্কী সূরা" else "মাদানী সূরা"} · মোট ${QuranText.bnNum(surah.count)} আয়াত",
                                        fontFamily = banglaFont,
                                        fontSize = 12.sp,
                                        color = extraColors.subText
                                    )
                                }
                                Text(
                                    text = surah.ar,
                                    fontFamily = arabicFont,
                                    fontSize = 24.sp,
                                    color = extraColors.arabicAccent
                                )
                            }
                        }

                        if (current == null || !current.isDownloaded) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDownload,
                                        contentDescription = null,
                                        tint = extraColors.accent,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "শানে নুযূল এখনো ডাউনলোড করা হয়নি",
                                        fontFamily = banglaFont,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "অফলাইনে পড়ার জন্য সেটিংস থেকে বিশ্বস্ত শানে নুযূল প্যাকটি ডাউনলোড করুন। অ্যাপ ইনস্টলের সাথে সরাসরি এটি আসে না।",
                                        fontFamily = banglaFont,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp,
                                        color = extraColors.subText,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            onDismiss()
                                            onOpenSettings()
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("সেটিংসে গিয়ে ডাউনলোড করুন", fontFamily = banglaFont)
                                    }
                                }
                            }
                        } else if (current.entries.isEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = current.edition.titleBn,
                                        fontFamily = banglaFont,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = extraColors.accent
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "এই সূরার পৃথক শানে নুযূল এই বিশ্বস্ত উৎসে পাওয়া যায়নি। কোনো বানানো তথ্য দেখানো হয় না।",
                                        fontFamily = banglaFont,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp,
                                        color = extraColors.subText
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = current.edition.titleBn,
                                        fontFamily = banglaFont,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = extraColors.accent
                                    )
                                    Text(
                                        text = "সূত্র: ${current.edition.authorOrSource}",
                                        fontFamily = banglaFont,
                                        fontSize = 12.sp,
                                        color = extraColors.subText
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    val isArabic = current.edition.languageLabel == "আরবি"
                                    current.entries.forEachIndexed { idx, (ayahNum, rawText) ->
                                        val cleanText = remember(rawText) { stripHtmlPreservingText(rawText) }
                                        if (!current.edition.isTafsirIntro) {
                                            Text(
                                                text = "আয়াত ${QuranText.bnNum(ayahNum)}",
                                                fontFamily = banglaFont,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = extraColors.accent
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                        if (isArabic) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = cleanText,
                                                    fontFamily = arabicFont,
                                                    fontSize = 20.sp,
                                                    lineHeight = 36.sp,
                                                    textAlign = TextAlign.Right,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = cleanText,
                                                fontFamily = banglaFont,
                                                fontSize = 16.sp,
                                                lineHeight = 27.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (idx < current.entries.lastIndex) {
                                            HorizontalDivider(
                                                color = extraColors.divider,
                                                thickness = 0.6.dp,
                                                modifier = Modifier.padding(vertical = 12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun stripHtmlPreservingText(raw: String): String {
    if (!raw.contains('<')) return raw.trim()
    return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().trim()
}
