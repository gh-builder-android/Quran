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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.util.Calendar

@Composable
fun ToolsHubScreen(
    preferences: UserPreferences,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onOpenPrayerQibla: () -> Unit,
    onOpenKhatam: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenSajdah: () -> Unit,
    onOpenHijri: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenWidgetConfig: () -> Unit,
    onOpenPrayerWidgetConfig: () -> Unit = {},
    onOpenReminders: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenRamadan: () -> Unit = {},
    onOpenDailyAmal: () -> Unit = {},
    onOpenMonthlyCalendar: () -> Unit = {},
    onOpenHifz: () -> Unit = {},
    onOpenMasnoonDuas: () -> Unit = {},
    onOpenTopics: () -> Unit = {},
    onOpenZakat: () -> Unit = {},
    onOpenInsights: () -> Unit = {},
    onOpenJumma: () -> Unit = {},
    onOpenTajweed: () -> Unit = {}
) {
    val extraColors = LocalQuranColors.current
    val hijri = remember(preferences.hijriOffsetDays, preferences.useBanglaDigits) {
        IslamicData.getHijriDate(preferences.hijriOffsetDays, preferences.useBanglaDigits)
    }
    val nextPrayerSummary = remember(preferences.prayerLat, preferences.prayerLon, preferences.prayerMethodId, preferences.prayerAsrHanafi, preferences.use24HourTime, preferences.useBanglaDigits) {
        val cal = Calendar.getInstance()
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val sched = PrayerTimesCalculator.calculate(
            preferences.prayerLat, preferences.prayerLon,
            preferences.prayerMethodId, preferences.prayerAsrHanafi, cal
        )
        val (slot, _) = sched.nextPrayer(nowMin)
        "${preferences.prayerCityLabel} · পরবর্তী: ${slot.nameBn} ${PrayerTimesCalculator.formatMinuteOfDay(slot.minuteOfDay, preferences.use24HourTime, preferences.useBanglaDigits)}"
    }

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
                    text = "ইসলামিক টুলস",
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenHijri)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = hijri.formattedBn,
                            fontFamily = banglaFont,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = nextPrayerSummary,
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Text(
                    text = "নতুন ও বিশেষ ফিচার",
                    fontFamily = banglaFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = extraColors.accent,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.Palette,
                    title = "কালার-কোডেড তাজবিদ ও QUL",
                    subtitle = "গুন্নাহ, ইদগাম, ইখফা, ইকলাব, কলকলাহ ও মাদ্দ (SQLite + ডার্ক মোড)",
                    banglaFont = banglaFont,
                    testTag = "tool_tajweed",
                    onClick = onOpenTajweed
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.Psychology,
                    title = "হিফজ ও মুখস্থ মোড",
                    subtitle = "আয়াত রেঞ্জ লুপ অডিও, আরবি/বাংলা ঢেকে পরীক্ষা ও মুখস্থ ট্র্যাকিং",
                    banglaFont = banglaFont,
                    testTag = "tool_hifz",
                    onClick = onOpenHifz
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.AutoAwesome,
                    title = "মাসনুন দোয়া ও সকাল-সন্ধ্যার আজকার",
                    subtitle = "উচ্চারণ, অর্থ, রেফারেন্স, প্রিয় তালিকা ও কাউন্টারসহ দৈনিক দোয়া",
                    banglaFont = banglaFont,
                    testTag = "tool_masnoon_duas",
                    onClick = onOpenMasnoonDuas
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.MenuBook,
                    title = "বিষয়ভিত্তিক কুরআন (১০টি বিষয়)",
                    subtitle = "ধৈর্য, তাওবা, রিজিক, পিতামাতা, জান্নাত ও সান্ত্বনার আয়াতসমূহ",
                    banglaFont = banglaFont,
                    testTag = "tool_topics",
                    onClick = onOpenTopics
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.Calculate,
                    title = "যাকাত ক্যালকুলেটর",
                    subtitle = "নগদ, স্বর্ণ-রূপা (ভরি/গ্রাম), ব্যবসা, ঋণ ও নেসাবের হিসাব",
                    banglaFont = banglaFont,
                    testTag = "tool_zakat",
                    onClick = onOpenZakat
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.Insights,
                    title = "পড়ার স্ট্রিক ও সাপ্তাহিক রিপোর্ট",
                    subtitle = "গত ৭ দিনের চার্ট, সর্বোচ্চ স্ট্রিক, হিফজ ও খতম অগ্রগতি শেয়ার",
                    banglaFont = banglaFont,
                    testTag = "tool_insights",
                    onClick = onOpenInsights
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.Star,
                    title = "জুমার বিশেষ চেকলিস্ট",
                    subtitle = "সূরা কাহফ, দরূদ ও শুক্রবারের সুন্নাহ আমলের সাপ্তাহিক তালিকা",
                    banglaFont = banglaFont,
                    testTag = "tool_jumma",
                    onClick = onOpenJumma
                )
            }
            item {
                Text(
                    text = "সকল টুলস ও সেটিংস",
                    fontFamily = banglaFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = extraColors.subText,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }

            item {
                ToolRowCard(
                    icon = Icons.Filled.Widgets,
                    title = "হোম-স্ক্রিন উইজেট কাস্টমাইজার",
                    subtitle = "৬টি থিম, স্বচ্ছতা, ফন্ট সাইজ, হিজরি ও নামাজের সময়সহ উইজেট সাজান",
                    banglaFont = banglaFont,
                    testTag = "tool_widget_config",
                    onClick = onOpenWidgetConfig
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.AccessTime,
                    title = "নামাজের সময়সূচি উইজেট কাস্টমাইজার",
                    subtitle = "৩টি লেআউট, সাহরি-ইফতার, কাউন্টডাউন ও ওয়াক্ত হাইলাইটসহ সাজান",
                    banglaFont = banglaFont,
                    testTag = "tool_prayer_widget_config",
                    onClick = onOpenPrayerWidgetConfig
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.Explore,
                    title = "নামাজের সময়সূচি ও কিবলা কম্পাস",
                    subtitle = "সাহরি-ইফতার, ৫ ওয়াক্ত ও লাইভ কিবলা দিকনির্দেশনা",
                    banglaFont = banglaFont,
                    testTag = "tool_prayer_qibla",
                    onClick = onOpenPrayerQibla
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.TrackChanges,
                    title = "কুরআন খতম প্ল্যানার ও স্ট্রিক",
                    subtitle = "মোট পড়া: ${QuranText.formatNum(preferences.khatamTotalAyahsRead, preferences.useBanglaDigits)}/৬২৩৬ আয়াত · স্ট্রিক: ${QuranText.formatNum(preferences.khatamStreakDays, preferences.useBanglaDigits)} দিন",
                    banglaFont = banglaFont,
                    testTag = "tool_khatam",
                    onClick = onOpenKhatam
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.NotificationsActive,
                    title = "কুরআন রিমাইন্ডার ও অ্যালার্ম (AM/PM)",
                    subtitle = "সকাল/রাত নির্ধারণ, আয়াত সাউন্ড, টেস্ট অ্যালার্ম ও ব্যাটারি গাইড",
                    banglaFont = banglaFont,
                    testTag = "tool_reminders",
                    onClick = onOpenReminders
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.RadioButtonChecked,
                    title = "ডিজিটাল তাসবীহ কাউন্টার",
                    subtitle = "ভাইব্রেশনসহ যিকির গণনা · সর্বমোট: ${QuranText.formatNum(preferences.tasbihLifetimeTotal, preferences.useBanglaDigits)}",
                    banglaFont = banglaFont,
                    testTag = "tool_tasbih",
                    onClick = onOpenTasbih
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.VolunteerActivism,
                    title = "রব্বানা দোয়া ও বিষয়ভিত্তিক আয়াত",
                    subtitle = "সরাসরি কুরআন থেকে সংকলিত দোয়া ও গুরুত্বপূর্ণ বিষয়সমূহ",
                    banglaFont = banglaFont,
                    testTag = "tool_duas",
                    onClick = onOpenDuas
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.SelfImprovement,
                    title = "সিজদার আয়াতসমূহ (সিজদায়ে তিলাওয়াত)",
                    subtitle = "১৫টি যাচাইকৃত সিজদার আয়াতের তালিকা ও সরাসরি পঠন",
                    banglaFont = banglaFont,
                    testTag = "tool_sajdah",
                    onClick = onOpenSajdah
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = "হিজরি ক্যালেন্ডার ও ইসলামি দিবসসমূহ",
                    subtitle = "চাঁদ দেখা সমন্বয় (±২ দিন) ও রমজান/ঈদ কাউন্টডাউন",
                    banglaFont = banglaFont,
                    testTag = "tool_hijri",
                    onClick = onOpenHijri
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.Notifications,
                    title = "নোটিফিকেশন প্যানেল (ইনবক্স)",
                    subtitle = "সকল ঘোষণা, বৃহস্পতিবারের বার্তা ও অ্যাপ আপডেট নোটিশ (Markdown)",
                    banglaFont = banglaFont,
                    testTag = "tool_notifications",
                    onClick = onOpenNotifications
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.NightlightRound,
                    title = "রমজান ও রোজা মোড",
                    subtitle = "সাহরি-ইফতার কাউন্টডাউন, ৩০ দিনের চেকলিস্ট ও রোজার আয়াতসমূহ",
                    banglaFont = banglaFont,
                    testTag = "tool_ramadan",
                    onClick = onOpenRamadan
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.TaskAlt,
                    title = "দৈনিক আমল চেকলিস্ট (রেফারেন্সসহ)",
                    subtitle = "সহীহ হাদিস ও কুরআনের যাচাইকৃত রেফারেন্সসহ প্রতিদিনের আমল",
                    banglaFont = banglaFont,
                    testTag = "tool_daily_amal",
                    onClick = onOpenDailyAmal
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = "মাসব্যাপী নামাজের ক্যালেন্ডার",
                    subtitle = "পুরো মাসের ফজর–ইশা, সাহরি ও ইফতারের সময়সূচি ও শেয়ার",
                    banglaFont = banglaFont,
                    testTag = "tool_monthly_calendar",
                    onClick = onOpenMonthlyCalendar
                )
            }
            item {
                ToolRowCard(
                    icon = Icons.Filled.History,
                    title = "রিডিং হিস্ট্রি (সাম্প্রতিক পড়া স্থান)",
                    subtitle = "সর্বশেষ ১২টি সূরার পড়ার অবস্থান সংরক্ষিত",
                    banglaFont = banglaFont,
                    testTag = "tool_history",
                    onClick = onOpenHistory
                )
            }
        }
    }
}

@Composable
private fun ToolRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    banglaFont: FontFamily,
    testTag: String,
    onClick: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 66.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(extraColors.badgeBg, CircleShape)
            ) {
                Icon(icon, contentDescription = null, tint = extraColors.badgeText)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = extraColors.subText)
        }
    }
}
