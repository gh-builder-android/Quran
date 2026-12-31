package com.quran.arabic.bangla.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.DailyReadingPoint
import com.quran.arabic.bangla.data.QuranFeaturesStore
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@Composable
fun ReadingInsightsScreen(
    preferences: UserPreferences,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onOpenKhatam: () -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val store = remember { QuranFeaturesStore(context) }
    val fmt = { n: Int -> QuranText.formatNum(n, preferences.useBanglaDigits) }

    val weeklyStats = remember(preferences.khatamTodayAyahs, preferences.khatamTotalAyahsRead) {
        store.syncTodayAyahCount(preferences.khatamTodayAyahs, preferences.khatamStreakDays)
        store.getLast7DaysStats(preferences.khatamTodayAyahs)
    }
    val weeklyTotal = remember(weeklyStats) { weeklyStats.sumOf { it.ayahs } }
    val longestStreak = remember(preferences.khatamStreakDays) { store.getLongestStreak(preferences.khatamStreakDays) }
    val memorizedCount = remember { store.getMemorizedKeys().size }
    val khatamPercent = ((preferences.khatamTotalAyahsRead.toFloat() / 6236f) * 100f).coerceIn(0f, 100f)

    fun shareReport() {
        val text = buildString {
            appendLine("আমার সাপ্তাহিক কুরআন পড়ার রিপোর্ট")
            appendLine("──────────────")
            appendLine("টানা স্ট্রিক: ${fmt(preferences.khatamStreakDays)} দিন")
            appendLine("সর্বোচ্চ স্ট্রিক: ${fmt(longestStreak)} দিন")
            appendLine("গত ৭ দিনে পড়া আয়াত: ${fmt(weeklyTotal)}টি")
            appendLine("মোট পড়া আয়াত: ${fmt(preferences.khatamTotalAyahsRead)} / ৬২৩৬")
            appendLine("মুখস্থ করা আয়াত (হিফজ): ${fmt(memorizedCount)}টি")
            appendLine("সর্বমোট তাসবীহ: ${fmt(preferences.tasbihLifetimeTotal)}")
            appendLine("\nবাংলা কুরআন অ্যাপ · https://banglaquran.made-in.app")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "রিপোর্ট শেয়ার করুন"))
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
                    text = "পড়ার স্ট্রিক ও রিপোর্ট",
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
            // Hero Streak Card
            item {
                Surface(
                    color = extraColors.playingCardBg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = extraColors.accent,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "${fmt(preferences.khatamStreakDays)} দিনের স্ট্রিক",
                            fontFamily = banglaFont,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Text(
                            text = "সর্বোচ্চ রেকর্ড: ${fmt(longestStreak)} দিন · আজ পড়া: ${fmt(preferences.khatamTodayAyahs)} আয়াত",
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { shareReport() },
                            colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("insights_share_report")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("রিপোর্ট শেয়ার করুন", fontFamily = banglaFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 7-Day Bar Chart
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "গত ৭ দিনের তিলাওয়াত",
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(color = extraColors.badgeBg, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "মোট ${fmt(weeklyTotal)} আয়াত",
                                    color = extraColors.badgeText,
                                    fontFamily = banglaFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        WeeklyBarChart(points = weeklyStats, banglaFont = banglaFont, fmt = fmt)
                    }
                }
            }

            // Stat Grid (2x2)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    InsightMiniCard(
                        icon = Icons.Filled.MenuBook,
                        label = "মোট পড়া আয়াত",
                        value = fmt(preferences.khatamTotalAyahsRead),
                        banglaFont = banglaFont,
                        modifier = Modifier.weight(1f)
                    )
                    InsightMiniCard(
                        icon = Icons.Filled.Psychology,
                        label = "মুখস্থ (হিফজ)",
                        value = "${fmt(memorizedCount)}টি",
                        banglaFont = banglaFont,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    InsightMiniCard(
                        icon = Icons.Filled.RadioButtonChecked,
                        label = "সর্বমোট তাসবীহ",
                        value = fmt(preferences.tasbihLifetimeTotal),
                        banglaFont = banglaFont,
                        modifier = Modifier.weight(1f)
                    )
                    InsightMiniCard(
                        icon = Icons.Filled.TrackChanges,
                        label = "খতম অগ্রগতি",
                        value = "${fmt(khatamPercent.toInt())}%",
                        banglaFont = banglaFont,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Khatam Shortcut Progress Bar
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "কুরআন খতম অগ্রগতি (${fmt(preferences.khatamTotalAyahsRead)} / ৬২৩৬)",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { (preferences.khatamTotalAyahsRead.toFloat() / 6236f).coerceIn(0f, 1f) },
                            color = extraColors.accent,
                            trackColor = extraColors.accent.copy(alpha = 0.18f),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                        TextButton(
                            onClick = onOpenKhatam,
                            modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                        ) {
                            Text("খতম প্ল্যানার খুলুন ও আয়াত যোগ করুন", fontFamily = banglaFont, fontWeight = FontWeight.Bold, color = extraColors.accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(
    points: List<DailyReadingPoint>,
    banglaFont: FontFamily,
    fmt: (Int) -> String
) {
    val extraColors = LocalQuranColors.current
    val maxVal = (points.maxOfOrNull { it.ayahs } ?: 1).coerceAtLeast(1)
    val accent = extraColors.accent
    val muted = extraColors.subText.copy(alpha = 0.25f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            points.forEach { pt ->
                Text(
                    text = if (pt.ayahs > 0) fmt(pt.ayahs) else "–",
                    fontFamily = banglaFont,
                    fontSize = 11.sp,
                    color = if (pt.isToday) accent else extraColors.subText,
                    fontWeight = if (pt.isToday) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val slotW = size.width / points.size.toFloat()
            val barW = (slotW * 0.52f).coerceAtMost(36.dp.toPx())
            points.forEachIndexed { idx, pt ->
                val frac = (pt.ayahs.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barH = if (pt.ayahs == 0) 6.dp.toPx() else (size.height * frac).coerceAtLeast(10.dp.toPx())
                val left = idx * slotW + (slotW - barW) / 2f
                val top = size.height - barH
                drawRoundRect(
                    color = when {
                        pt.ayahs == 0 -> muted
                        pt.isToday -> accent
                        else -> accent.copy(alpha = 0.65f)
                    },
                    topLeft = Offset(left, top),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.dayLabelBn,
                    fontFamily = banglaFont,
                    fontSize = 12.sp,
                    fontWeight = if (pt.isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (pt.isToday) accent else extraColors.subText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InsightMiniCard(
    icon: ImageVector,
    label: String,
    value: String,
    banglaFont: FontFamily,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(22.dp))
            Text(value, fontFamily = banglaFont, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(label, fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
        }
    }
}
