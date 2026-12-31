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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.IslamicFeaturesData
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@Composable
fun TopicQuranScreen(
    surahs: List<Surah>,
    useBanglaDigits: Boolean,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onOpenAyah: (surahId: Int, ayahNum: Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    val fmt = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }
    var selectedTopicId by remember { mutableStateOf(IslamicFeaturesData.QURAN_TOPICS.first().id) }
    var searchQuery by remember { mutableStateOf("") }

    val selectedTopic = remember(selectedTopicId) {
        IslamicFeaturesData.QURAN_TOPICS.firstOrNull { it.id == selectedTopicId }
            ?: IslamicFeaturesData.QURAN_TOPICS.first()
    }

    val resolvedAyahs = remember(selectedTopic, surahs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        val list = if (q.isNotEmpty()) {
            // Search across all topics when user types a query
            IslamicFeaturesData.QURAN_TOPICS.flatMap { topic ->
                topic.refs.mapNotNull { (sId, aNum) ->
                    val s = surahs.getOrNull(sId - 1) ?: return@mapNotNull null
                    val a = s.ayahs.getOrNull(aNum - 1) ?: return@mapNotNull null
                    if (topic.titleBn.lowercase().contains(q) || a.bn.lowercase().contains(q) || s.bn.lowercase().contains(q)) {
                        Triple(topic.titleBn, s, a)
                    } else null
                }
            }.distinctBy { "${it.second.id}:${it.third.num}" }
        } else {
            selectedTopic.refs.mapNotNull { (sId, aNum) ->
                val s = surahs.getOrNull(sId - 1) ?: return@mapNotNull null
                val a = s.ayahs.getOrNull(aNum - 1) ?: return@mapNotNull null
                Triple(selectedTopic.titleBn, s, a)
            }
        }
        list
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
                    text = "বিষয়ভিত্তিক কুরআন",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("বিষয় বা আয়াত খুঁজুন (যেমন: ধৈর্য, রিজিক, ক্ষমা)...", fontFamily = banglaFont, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("topic_quran_search")
            )

            if (searchQuery.isBlank()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(IslamicFeaturesData.QURAN_TOPICS, key = { it.id }) { topic ->
                        FilterChip(
                            selected = selectedTopicId == topic.id,
                            onClick = { selectedTopicId = topic.id },
                            label = {
                                Text("${topic.titleBn} (${fmt(topic.refs.size)})", fontFamily = banglaFont, fontSize = 12.sp)
                            }
                        )
                    }
                }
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
            if (searchQuery.isBlank()) {
                item {
                    Surface(
                        color = extraColors.playingCardBg,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = selectedTopic.titleBn,
                                    fontFamily = banglaFont,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extraColors.accent
                                )
                                Text(
                                    text = selectedTopic.subtitleBn,
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (resolvedAyahs.isEmpty()) {
                item {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "কোনো মিল পাওয়া যায়নি। অন্য শব্দ লিখে চেষ্টা করুন।",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            color = extraColors.subText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(resolvedAyahs, key = { "${it.second.id}:${it.third.num}" }) { (topicLabel, surah, ayah) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenAyah(surah.id, ayah.num) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Surface(color = extraColors.badgeBg, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = topicLabel,
                                        color = extraColors.badgeText,
                                        fontFamily = banglaFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "সূরা ${surah.bn} ${fmt(surah.id)}:${fmt(ayah.num)}",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extraColors.accent
                                )
                            }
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
}
