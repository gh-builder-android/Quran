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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

data class VerifiedAmalItem(
    val id: String,
    val titleBn: String,
    val whenBn: String,
    val referenceBn: String,
    val surahId: Int,
    val ayahNum: Int
)

/**
 * Strictly referenced daily Quranic amal checklist.
 * Every single item cites its verified Quran Surah:Ayah and authentic Hadith source.
 */
private val VERIFIED_DAILY_AMALS = listOf(
    VerifiedAmalItem(
        id = "fatiha",
        titleBn = "সূরা আল-ফাতিহা পাঠ",
        whenBn = "প্রতিটি সালাতের রাকাতে পাঠ",
        referenceBn = "সূরা আল-ফাতিহা (১:১–৭) · সহীহ বুখারী ৭৫৬",
        surahId = 1,
        ayahNum = 1
    ),
    VerifiedAmalItem(
        id = "ayatul_kursi",
        titleBn = "আয়াতুল কুরসী পাঠ",
        whenBn = "ফরজ সালাতের পর ও ঘুমানোর আগে",
        referenceBn = "সূরা আল-বাকারা (২:২৫৫) · সহীহ বুখারী ২৩১১, সুনানে নাসাঈ কুবরা ৯৯২৮",
        surahId = 2,
        ayahNum = 255
    ),
    VerifiedAmalItem(
        id = "baqarah_last2",
        titleBn = "সূরা আল-বাকারার শেষ দুই আয়াত",
        whenBn = "রাতে ঘুমানোর আগে পাঠ",
        referenceBn = "সূরা আল-বাকারা (২:২৮৫–২৮৬) · সহীহ বুখারী ৫০০৯",
        surahId = 2,
        ayahNum = 285
    ),
    VerifiedAmalItem(
        id = "three_quls",
        titleBn = "সূরা ইখলাস, ফালাক ও নাস (৩ বার করে)",
        whenBn = "সকাল-সন্ধ্যা ও ঘুমানোর আগে",
        referenceBn = "সূরা ১১২, ১১৩ ও ১১৪ · সুনানে আবু দাউদ ৫০৮২, সহীহ বুখারী ৫০১৭",
        surahId = 112,
        ayahNum = 1
    ),
    VerifiedAmalItem(
        id = "mulk",
        titleBn = "সূরা আল-মুলক পাঠ",
        whenBn = "প্রতি রাতে পাঠ",
        referenceBn = "সূরা আল-মুলক (৬৭:১–৩০) · সুনানে তিরমিযী ২৮৯১",
        surahId = 67,
        ayahNum = 1
    ),
    VerifiedAmalItem(
        id = "kahf",
        titleBn = "সূরা আল-কাহফ পাঠ",
        whenBn = "জুমার দিনে (শুক্রবার)",
        referenceBn = "সূরা আল-কাহফ (১৮:১–১১০) · মুসতাদরাক হাকিম ৩৩৯২, সুনানে বাইহাকী ৫৯৯৬",
        surahId = 18,
        ayahNum = 1
    )
)

@Composable
fun DailyAmalScreen(
    preferences: UserPreferences,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onToggleAmal: (String) -> Unit,
    onResetToday: () -> Unit,
    onOpenSurah: (surahId: Int, ayahNum: Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    val fmt = { n: Int -> QuranText.formatNum(n, preferences.useBanglaDigits) }
    val doneCount = preferences.dailyAmalDoneIds.count { id -> VERIFIED_DAILY_AMALS.any { it.id == id } }
    var pendingDelete by remember { mutableStateOf<PendingDeleteRequest?>(null) }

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
                    text = "দৈনিক আমল (রেফারেন্সসহ)",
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Surface(color = extraColors.playingCardBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "আজকের অগ্রগতি: ${fmt(doneCount)} / ${fmt(VERIFIED_DAILY_AMALS.size)}",
                                fontFamily = banglaFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = extraColors.accent
                            )
                            Text(
                                text = "প্রতিটি আমল কুরআন ও সহীহ হাদিসের রেফারেন্সসহ সংকলিত।",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = extraColors.subText
                            )
                        }
                        if (doneCount > 0) {
                            OutlinedButton(
                                onClick = {
                                    pendingDelete = PendingDeleteRequest(
                                        title = "দৈনিক আমল রিসেট",
                                        itemLabel = "আজকের সম্পন্ন আমল (${fmt(doneCount)}টি)",
                                        impactSummary = "আজকের সব আমলের টিকচিহ্ন মুছে আবার ০ থেকে শুরু হবে।",
                                        tier = DeleteTier.MEDIUM,
                                        confirmButtonLabel = "রিসেট নিশ্চিত করুন",
                                        onConfirm = onResetToday
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("রিসেট", fontFamily = banglaFont, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            items(VERIFIED_DAILY_AMALS, key = { it.id }) { item ->
                val checked = item.id in preferences.dailyAmalDoneIds
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleAmal(item.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { onToggleAmal(item.id) })
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.titleBn,
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "সময়: ${item.whenBn}",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "সূত্র: ${item.referenceBn}",
                                fontFamily = banglaFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = extraColors.accent
                            )
                        }
                        TextButton(
                            onClick = { onOpenSurah(item.surahId, item.ayahNum) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = "পড়ুন", tint = extraColors.accent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("পড়ুন", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.accent)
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
