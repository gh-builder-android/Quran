package com.quran.arabic.bangla.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.MasnoonDuaCategory
import com.quran.arabic.bangla.data.IslamicFeaturesData
import com.quran.arabic.bangla.data.MasnoonDua
import com.quran.arabic.bangla.data.QuranFeaturesStore
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@Composable
fun MasnoonDuasScreen(
    useBanglaDigits: Boolean,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val store = remember { QuranFeaturesStore(context) }
    val fmt = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }

    var selectedCategory by remember { mutableStateOf(MasnoonDuaCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var favoriteIds by remember { mutableStateOf(store.getFavoriteDuaIds()) }
    val counts = remember { mutableStateMapOf<String, Int>() }

    val filteredDuas = remember(selectedCategory, searchQuery, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        IslamicFeaturesData.MASNOON_DUAS.filter { dua ->
            val catOk = when (selectedCategory) {
                MasnoonDuaCategory.ALL -> true
                MasnoonDuaCategory.FAVORITE -> dua.id in favoriteIds
                else -> dua.category == selectedCategory
            }
            val queryOk = q.isEmpty() ||
                dua.titleBn.lowercase().contains(q) ||
                dua.meaningBn.lowercase().contains(q) ||
                dua.pronunciationBn.lowercase().contains(q) ||
                dua.referenceBn.lowercase().contains(q)
            catOk && queryOk
        }
    }

    fun copyDua(dua: MasnoonDua) {
        val text = "${dua.titleBn}\n\n${dua.arabic}\n\nউচ্চারণ: ${dua.pronunciationBn}\n\nঅর্থ: ${dua.meaningBn}\n(${dua.referenceBn})"
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(dua.titleBn, text))
        Toast.makeText(context, "দোয়া কপি হয়েছে", Toast.LENGTH_SHORT).show()
    }

    fun shareDua(dua: MasnoonDua) {
        val text = "${dua.titleBn}\n\n${dua.arabic}\n\nউচ্চারণ: ${dua.pronunciationBn}\n\nঅর্থ: ${dua.meaningBn}\n\nসূত্র: ${dua.referenceBn}\n\n— বাংলা কুরআন অ্যাপ"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "দোয়া শেয়ার করুন"))
        } catch (_: Exception) {
            Toast.makeText(context, "শেয়ার করা যায়নি", Toast.LENGTH_SHORT).show()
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
                    text = "মাসনুন দোয়া ও আজকার",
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
                placeholder = { Text("দোয়া খুঁজুন (যেমন: ঘুম, সফর, ক্ষমা)...", fontFamily = banglaFont, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("masnoon_dua_search")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(MasnoonDuaCategory.entries, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = {
                            val label = if (cat == MasnoonDuaCategory.FAVORITE) {
                                "${cat.labelBn} (${fmt(favoriteIds.size)})"
                            } else cat.labelBn
                            Text(label, fontFamily = banglaFont, fontSize = 12.sp)
                        }
                    )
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
            if (filteredDuas.isEmpty()) {
                item {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (selectedCategory == MasnoonDuaCategory.FAVORITE) {
                                "এখনো কোনো প্রিয় দোয়া সংরক্ষণ করা হয়নি। যেকোনো দোয়ায় হার্ট আইকনে ট্যাপ করে প্রিয় তালিকায় যোগ করুন।"
                            } else {
                                "খুঁজে পাওয়া যায়নি। অন্য শব্দ দিয়ে চেষ্টা করুন।"
                            },
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            color = extraColors.subText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(filteredDuas, key = { it.id }) { dua ->
                    val isFav = dua.id in favoriteIds
                    val doneCount = counts[dua.id] ?: 0
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dua.titleBn,
                                        fontFamily = banglaFont,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = extraColors.accent
                                    )
                                    Text(
                                        text = dua.category.labelBn,
                                        fontFamily = banglaFont,
                                        fontSize = 11.sp,
                                        color = extraColors.subText
                                    )
                                }
                                IconButton(onClick = { favoriteIds = store.toggleFavoriteDua(dua.id) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "প্রিয় তালিকা",
                                        tint = if (isFav) extraColors.accent else extraColors.subText
                                    )
                                }
                            }

                            Text(
                                text = dua.arabic,
                                fontFamily = arabicFont,
                                fontSize = 24.sp,
                                lineHeight = 44.sp,
                                color = extraColors.arabicAccent,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Surface(
                                color = extraColors.playingCardBg,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "উচ্চারণ: ${dua.pronunciationBn}",
                                        fontFamily = banglaFont,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "অর্থ: ${dua.meaningBn}",
                                        fontFamily = banglaFont,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Text(
                                text = "সূত্র: ${dua.referenceBn}",
                                fontFamily = banglaFont,
                                fontSize = 11.sp,
                                color = extraColors.subText
                            )

                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                if (dua.recommendedCount > 1) {
                                    FilledTonalButton(
                                        onClick = {
                                            counts[dua.id] = (doneCount + 1).coerceAtMost(dua.recommendedCount)
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = if (doneCount >= dua.recommendedCount) extraColors.accent else extraColors.badgeBg,
                                            contentColor = if (doneCount >= dua.recommendedCount) MaterialTheme.colorScheme.onPrimary else extraColors.badgeText
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = if (doneCount >= dua.recommendedCount) {
                                                "সম্পন্ন (${fmt(dua.recommendedCount)}/${fmt(dua.recommendedCount)})"
                                            } else {
                                                "পড়েছি: ${fmt(doneCount)}/${fmt(dua.recommendedCount)}"
                                            },
                                            fontFamily = banglaFont,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (doneCount > 0) {
                                        IconButton(onClick = { counts[dua.id] = 0 }) {
                                            Icon(Icons.Filled.Refresh, contentDescription = "রিসেট", tint = extraColors.subText, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = { copyDua(dua) }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "কপি করুন", tint = extraColors.subText, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { shareDua(dua) }) {
                                    Icon(Icons.Filled.Share, contentDescription = "শেয়ার করুন", tint = extraColors.accent, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
