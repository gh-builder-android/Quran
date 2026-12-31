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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.IslamicFeaturesData
import com.quran.arabic.bangla.data.QuranFeaturesStore
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.util.Calendar

@Composable
fun JummaChecklistScreen(
    useBanglaDigits: Boolean,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onOpenSurah: (surahId: Int, ayahNum: Int) -> Unit,
    onOpenReminders: () -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val store = remember { QuranFeaturesStore(context) }
    val fmt = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }

    var doneIds by remember { mutableStateOf(store.getJummaDoneIds()) }
    val items = IslamicFeaturesData.JUMMA_CHECKLIST
    val doneCount = doneIds.count { id -> items.any { it.id == id } }
    val progress = if (items.isEmpty()) 0f else doneCount.toFloat() / items.size.toFloat()

    val (isFriday, daysToFriday) = remember {
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val diff = (Calendar.FRIDAY - dow + 7) % 7
        (dow == Calendar.FRIDAY) to diff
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
                    text = "জুমার বিশেষ চেকলিস্ট",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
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
            item {
                Surface(
                    color = extraColors.playingCardBg,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFriday) "জুম্মা মুবারক — আজ পবিত্র শুক্রবার!" else "পরবর্তী শুক্রবার: আর ${fmt(daysToFriday)} দিন বাকি",
                                fontFamily = banglaFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = extraColors.accent
                            )
                        }
                        Text(
                            text = "সম্পন্ন: ${fmt(doneCount)} / ${fmt(items.size)}টি আমল (প্রতি শুক্রবার তালিকা স্বয়ংক্রিয়ভাবে নতুন হয়)",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            color = extraColors.accent,
                            trackColor = extraColors.accent.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Button(
                                onClick = { onOpenSurah(18, 1) },
                                colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("jumma_open_kahf")
                            ) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সূরা কাহফ খুলুন", fontFamily = banglaFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onOpenReminders,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("রিমাইন্ডার", fontFamily = banglaFont, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            items(items, key = { it.id }) { item ->
                val done = item.id in doneIds
                Surface(
                    color = if (done) extraColors.playingCardBg.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { doneIds = store.toggleJummaItem(item.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = if (done) "সম্পন্ন" else "বাকি",
                            tint = if (done) extraColors.accent else extraColors.subText,
                            modifier = Modifier.padding(top = 2.dp).size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.titleBn,
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (done) extraColors.accent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.detailBn,
                                fontFamily = banglaFont,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                            )
                            Text(
                                text = "সূত্র: ${item.referenceBn}",
                                fontFamily = banglaFont,
                                fontSize = 11.sp,
                                color = extraColors.subText
                            )
                            if (item.openSurah in 1..114) {
                                TextButton(
                                    onClick = { onOpenSurah(item.openSurah, item.openAyah) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("সরাসরি সূরা খুলুন →", fontFamily = banglaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extraColors.accent)
                                }
                            }
                        }
                    }
                }
            }

            if (doneCount > 0) {
                item {
                    OutlinedButton(
                        onClick = { doneIds = store.resetJummaChecklist() },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("চেকলিস্ট রিসেট করুন", fontFamily = banglaFont, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
