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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import kotlin.math.ceil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KhatamTrackerScreen(
    preferences: UserPreferences,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onSetGoalDays: (Int) -> Unit,
    onLogAyahs: (Int) -> Unit,
    onReset: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    var pendingReset by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<PendingDeleteRequest?>(null) }
    val totalQuranAyahs = 6236
    val remaining = (totalQuranAyahs - preferences.khatamTotalAyahsRead).coerceAtLeast(0)
    val dailyTarget = ceil(totalQuranAyahs.toFloat() / preferences.khatamGoalDays.coerceAtLeast(1)).toInt()
    val overallProgress = (preferences.khatamTotalAyahsRead.toFloat() / totalQuranAyahs).coerceIn(0f, 1f)
    val todayProgress = (preferences.khatamTodayAyahs.toFloat() / dailyTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    val fmt = { n: Int -> QuranText.formatNum(n, preferences.useBanglaDigits) }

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
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = extraColors.headerFg)
                    Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                }
                Text(
                    text = "খতম প্ল্যানার ও ট্র্যাকার",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 19.sp,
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
            item {
                Surface(
                    color = extraColors.playingCardBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "মোট অগ্রগতি: ${fmt((overallProgress * 100).toInt())}%",
                            fontFamily = banglaFont,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        LinearProgressIndicator(progress = { overallProgress }, modifier = Modifier.fillMaxWidth())
                        Text(
                            text = "পড়া হয়েছে: ${fmt(preferences.khatamTotalAyahsRead)} / ${fmt(totalQuranAyahs)} আয়াত · বাকি: ${fmt(remaining)}",
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "টানা পড়ার স্ট্রিক: ${fmt(preferences.khatamStreakDays)} দিন",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = extraColors.arabicAccent
                        )
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "আজকের লক্ষ্য: ${fmt(preferences.khatamTodayAyahs)} / ${fmt(dailyTarget)} আয়াত",
                            fontFamily = banglaFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        LinearProgressIndicator(progress = { todayProgress }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("আজকের পড়া যোগ করুন:", fontFamily = banglaFont, fontSize = 13.sp, color = extraColors.subText)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onLogAyahs(10) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("+${fmt(10)} আয়াত", fontFamily = banglaFont)
                            }
                            Button(onClick = { onLogAyahs(25) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("+${fmt(25)} আয়াত", fontFamily = banglaFont)
                            }
                            Button(onClick = { onLogAyahs(50) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("+${fmt(50)} আয়াত", fontFamily = banglaFont)
                            }
                            OutlinedButton(onClick = { onLogAyahs(208) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("+১ পারা (~${fmt(208)})", fontFamily = banglaFont)
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "কত দিনে খতম করতে চান?",
                            fontFamily = banglaFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        val goalOptions = listOf(15, 30, 60, 90, 120, 180)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            goalOptions.forEach { d ->
                                FilterChip(
                                    selected = preferences.khatamGoalDays == d,
                                    onClick = { onSetGoalDays(d) },
                                    label = { Text("${fmt(d)} দিন", fontFamily = banglaFont) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                pendingReset = PendingDeleteRequest(
                                    title = "খতম অগ্রগতি রিসেট করবেন?",
                                    itemLabel = "খতম হিসাব (${fmt(preferences.khatamTotalAyahsRead)} আয়াত · ${fmt(preferences.khatamStreakDays)} দিন স্ট্রিক)",
                                    impactSummary = "আপনার মোট পড়া আয়াতের সংখ্যা ও দৈনিক স্ট্রিক শূন্য থেকে নতুন করে শুরু হবে।",
                                    tier = DeleteTier.MEDIUM,
                                    confirmButtonLabel = "রিসেট করুন",
                                    onConfirm = onReset
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("খতম হিসাব পুনরায় শুরু করুন", fontFamily = banglaFont)
                        }
                    }
                }
            }
        }
    }

    pendingReset?.let { req ->
        MultiStepDeleteDialog(
            request = req,
            banglaFont = banglaFont,
            onDismiss = { pendingReset = null }
        )
    }
}
