package com.quran.arabic.bangla.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.PrayerSchedule
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class MonthDayRow(
    val day: Int,
    val isToday: Boolean,
    val schedule: PrayerSchedule
)

@Composable
fun MonthlyPrayerCalendarScreen(
    preferences: UserPreferences,
    banglaFont: FontFamily,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val todayCal = remember { Calendar.getInstance() }
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
    val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.US).format(todayCal.time) }
    val maxDays = remember { todayCal.getActualMaximum(Calendar.DAY_OF_MONTH) }

    val rows = remember(
        preferences.prayerLat,
        preferences.prayerLon,
        preferences.prayerMethodId,
        preferences.prayerAsrHanafi
    ) {
        (1..maxDays).map { day ->
            val cal = (todayCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
            MonthDayRow(
                day = day,
                isToday = day == todayDay,
                schedule = PrayerTimesCalculator.calculate(
                    lat = preferences.prayerLat,
                    lon = preferences.prayerLon,
                    methodId = preferences.prayerMethodId,
                    asrHanafi = preferences.prayerAsrHanafi,
                    calendar = cal
                )
            )
        }
    }

    val fmtShort = { m: Int ->
        PrayerTimesCalculator.formatMinuteOfDay(m, preferences.use24HourTime, preferences.useBanglaDigits)
            .replace(" AM", "")
            .replace(" PM", "")
    }
    val fmtNum = { n: Int -> QuranText.formatNum(n, preferences.useBanglaDigits) }

    fun shareMonthTable() {
        val text = buildString {
            append("${preferences.prayerCityLabel} — নামাজের সময়সূচি ($monthTitle)\n")
            append("দিন | ফজর | সূর্যোদয় | যোহর | আসর | মাগরিব | ইশা\n")
            rows.forEach { r ->
                val s = r.schedule
                append("${fmtNum(r.day)} | ${fmtShort(s.fajrMin)} | ${fmtShort(s.sunriseMin)} | ${fmtShort(s.dhuhrMin)} | ${fmtShort(s.asrMin)} | ${fmtShort(s.maghribMin)} | ${fmtShort(s.ishaMin)}\n")
            }
        }
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        context.startActivity(Intent.createChooser(intent, "মাসব্যাপী সময়সূচি শেয়ার"))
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
                    text = "মাসব্যাপী নামাজের ক্যালেন্ডার",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
                IconButton(onClick = ::shareMonthTable) {
                    Icon(Icons.Filled.Share, contentDescription = "শেয়ার", tint = extraColors.headerAccent)
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
                .padding(12.dp)
        ) {
            Surface(color = extraColors.playingCardBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${preferences.prayerCityLabel} · $monthTitle (${if (preferences.prayerAsrHanafi) "হানাফি" else "শাফেয়ি"})",
                    fontFamily = banglaFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = extraColors.accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }

            val hScroll = rememberScrollState()
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 10.dp)
            ) {
                Column(modifier = Modifier.horizontalScroll(hScroll)) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .background(extraColors.badgeBg)
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                    ) {
                        TableCell("দিন", 44.dp, true, banglaFont, extraColors.badgeText)
                        TableCell("সাহরি", 64.dp, true, banglaFont, extraColors.badgeText)
                        TableCell("ফজর", 64.dp, true, banglaFont, extraColors.badgeText)
                        TableCell("সূর্যোদয়", 66.dp, true, banglaFont, extraColors.badgeText)
                        TableCell("যোহর", 64.dp, true, banglaFont, extraColors.badgeText)
                        TableCell("আসর", 64.dp, true, banglaFont, extraColors.badgeText)
                        TableCell("মাগরিব", 66.dp, true, banglaFont, extraColors.badgeText)
                        TableCell("ইশা", 64.dp, true, banglaFont, extraColors.badgeText)
                    }

                    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
                        items(rows, key = { it.day }) { row ->
                            val s = row.schedule
                            val bg = if (row.isToday) extraColors.playingCardBg else MaterialTheme.colorScheme.surface
                            val fg = if (row.isToday) extraColors.accent else MaterialTheme.colorScheme.onSurface
                            Row(
                                modifier = Modifier
                                    .background(bg)
                                    .padding(vertical = 8.dp, horizontal = 8.dp)
                            ) {
                                TableCell(fmtNum(row.day), 44.dp, row.isToday, banglaFont, fg)
                                TableCell(fmtShort(s.sahriEndMin), 64.dp, row.isToday, banglaFont, fg)
                                TableCell(fmtShort(s.fajrMin), 64.dp, row.isToday, banglaFont, fg)
                                TableCell(fmtShort(s.sunriseMin), 66.dp, row.isToday, banglaFont, fg)
                                TableCell(fmtShort(s.dhuhrMin), 64.dp, row.isToday, banglaFont, fg)
                                TableCell(fmtShort(s.asrMin), 64.dp, row.isToday, banglaFont, fg)
                                TableCell(fmtShort(s.maghribMin), 66.dp, row.isToday, banglaFont, fg)
                                TableCell(fmtShort(s.ishaMin), 64.dp, row.isToday, banglaFont, fg)
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = extraColors.subText.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    bold: Boolean,
    fontFamily: FontFamily,
    color: androidx.compose.ui.graphics.Color
) {
    Text(
        text = text,
        fontFamily = fontFamily,
        fontSize = 12.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(width)
    )
}
