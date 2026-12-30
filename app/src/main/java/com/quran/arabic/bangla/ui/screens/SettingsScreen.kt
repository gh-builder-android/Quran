package com.quran.arabic.bangla.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AppThemeMode
import com.quran.arabic.bangla.data.ArabicFontOption
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.SleepTimerOption
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.ui.theme.paletteFor
import com.quran.arabic.bangla.ui.theme.rememberArabicFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    totalAudioBytes: Long,
    totalTafsirBytes: Long,
    banglaFont: FontFamily,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onThemeChange: (AppThemeMode) -> Unit,
    onArabicFontChange: (ArabicFontOption) -> Unit,
    onArabicSizeChange: (Int) -> Unit,
    onTextSizeChange: (Int) -> Unit,
    onBanglaToggle: (Boolean) -> Unit,
    onEnglishToggle: (Boolean) -> Unit,
    onKeepScreenOnToggle: (Boolean) -> Unit,
    onReciterChange: (String) -> Unit,
    onRepeatChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSleepTimerChange: (SleepTimerOption) -> Unit,
    onOpenSetupGuide: () -> Unit,
    onOpenAudioManager: () -> Unit,
    onOpenSources: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    val currentArabicFont = rememberArabicFontFamily(preferences.arabicFont)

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
                    .padding(horizontal = if (showBackButton) 4.dp else 16.dp, vertical = if (showBackButton) 4.dp else 14.dp)
            ) {
                if (showBackButton) {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = extraColors.headerFg
                        )
                        Text(stringResource(R.string.back_label), color = extraColors.headerFg, fontSize = 15.sp)
                    }
                }
                Text(
                    text = stringResource(R.string.settings_label),
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsNavCard(
                        icon = Icons.Filled.CloudDownload,
                        title = "অফলাইন সেটআপ গাইড পুনরায় চালু করুন",
                        subtitle = "তাফসীর, আরবি ও বাংলা অডিও ধাপে ধাপে ডাউনলোড করুন",
                        onClick = onOpenSetupGuide,
                        testTag = "reopen_setup_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.MenuBook,
                        title = "অডিও ও স্টোরেজ ম্যানেজার",
                        subtitle = "অডিও: ${QuranText.formatBytes(totalAudioBytes)} · তাফসীর: ${QuranText.formatBytes(totalTafsirBytes)}",
                        onClick = onOpenAudioManager,
                        testTag = "open_audio_manager_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.Info,
                        title = "তথ্যসূত্র, লাইসেন্স ও লিংক",
                        subtitle = "সকল যাচাইকৃত সোর্সের বিবরণ ও সরাসরি লিংক",
                        onClick = onOpenSources,
                        testTag = "open_sources_card"
                    )
                }
            }

            item {
                SectionCard(title = "থিম মোড (${QuranText.bnNum(AppThemeMode.entries.size)}টি)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.chunked(2).forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                pair.forEach { mode ->
                                    ThemeModeCard(
                                        mode = mode,
                                        selected = mode == preferences.themeMode,
                                        onClick = { onThemeChange(mode) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "আরবি ফন্ট (${QuranText.bnNum(ArabicFontOption.entries.size)}টি যাচাইকৃত ফন্ট)") {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                                fontFamily = currentArabicFont,
                                fontSize = preferences.arabicFontSize.sp,
                                lineHeight = (preferences.arabicFontSize * 1.9f).sp,
                                color = extraColors.arabicAccent,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।",
                                fontFamily = banglaFont,
                                fontSize = preferences.textFontSize.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    ArabicFontOption.entries.forEachIndexed { idx, option ->
                        val selected = option == preferences.arabicFont
                        val previewFont: FontFamily = rememberArabicFontFamily(option)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) extraColors.playingCardBg else MaterialTheme.colorScheme.surface)
                                .clickable { onArabicFontChange(option) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            RadioButton(selected = selected, onClick = { onArabicFontChange(option) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.displayName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${option.styleLabelBn} · ${option.licenseNote}",
                                    fontSize = 12.sp,
                                    color = extraColors.subText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "القرآن",
                                fontFamily = previewFont,
                                fontSize = 22.sp,
                                color = extraColors.arabicAccent,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                        if (idx < ArabicFontOption.entries.lastIndex) {
                            HorizontalDivider(color = extraColors.divider, thickness = 0.5.dp)
                        }
                    }
                }
            }

            item {
                SectionCard(title = "ফন্ট সাইজ ও প্রদর্শন") {
                    Text(
                        text = "${stringResource(R.string.arabic_font_label)}: ${QuranText.bnNum(preferences.arabicFontSize)}",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = preferences.arabicFontSize.toFloat(),
                        onValueChange = { onArabicSizeChange(it.roundToInt()) },
                        valueRange = QuranConstants.MIN_ARABIC_SIZE.toFloat()..QuranConstants.MAX_ARABIC_SIZE.toFloat()
                    )
                    Text(
                        text = "${stringResource(R.string.translation_font_label)}: ${QuranText.bnNum(preferences.textFontSize)}",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = preferences.textFontSize.toFloat(),
                        onValueChange = { onTextSizeChange(it.roundToInt()) },
                        valueRange = QuranConstants.MIN_TEXT_SIZE.toFloat()..QuranConstants.MAX_TEXT_SIZE.toFloat()
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.bangla_translation_label),
                        subtitle = "মুহিউদ্দীন খান (tanzil.net)",
                        checked = preferences.showBangla,
                        onCheckedChange = onBanglaToggle
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.english_translation_label),
                        subtitle = "Saheeh International (tanzil.net)",
                        checked = preferences.showEnglish,
                        onCheckedChange = onEnglishToggle
                    )
                    SettingsSwitchRow(
                        title = "পড়ার সময় স্ক্রিন চালু রাখুন",
                        subtitle = "রিডার স্ক্রিনে থাকাকালীন ডিসপ্লে বন্ধ হবে না",
                        checked = preferences.keepScreenOn,
                        onCheckedChange = onKeepScreenOnToggle
                    )
                }
            }

            item {
                SectionCard(title = "তেলাওয়াতকারী ক্বারী ও প্লেব্যাক") {
                    QuranConstants.VERIFIED_RECITERS.forEachIndexed { idx, reciter ->
                        val selected = reciter.id == preferences.reciterId
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onReciterChange(reciter.id) }
                                .padding(horizontal = 4.dp)
                        ) {
                            RadioButton(selected = selected, onClick = { onReciterChange(reciter.id) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reciter.nameBn, fontFamily = banglaFont, fontSize = 14.sp)
                                Text(reciter.styleBn, fontSize = 12.sp, color = extraColors.subText)
                            }
                        }
                        if (idx < QuranConstants.VERIFIED_RECITERS.lastIndex) {
                            HorizontalDivider(color = extraColors.divider, thickness = 0.5.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("আয়াত রিপিট", fontSize = 13.sp, color = extraColors.subText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuranConstants.REPEAT_OPTIONS.forEach { count ->
                            FilterChip(
                                selected = count == preferences.repeatCount,
                                onClick = { onRepeatChange(count) },
                                label = { Text(if (count == 0) "লুপ (∞)" else QuranText.repeatLabel(count)) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("প্লেব্যাক স্পিড", fontSize = 13.sp, color = extraColors.subText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuranConstants.SPEED_OPTIONS.forEach { speed ->
                            FilterChip(
                                selected = speed == preferences.playbackSpeed,
                                onClick = { onSpeedChange(speed) },
                                label = { Text(QuranText.speedLabel(speed)) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("স্লিপ টাইমার", fontSize = 13.sp, color = extraColors.subText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SleepTimerOption.entries.forEach { option ->
                            FilterChip(
                                selected = option == preferences.sleepTimer,
                                onClick = { onSleepTimerChange(option) },
                                label = { Text(option.labelBn) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = LocalQuranColors.current.accent
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SettingsNavCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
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
                .heightIn(min = 62.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .background(extraColors.badgeBg, CircleShape)
            ) {
                Icon(icon, contentDescription = null, tint = extraColors.badgeText)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 12.sp, color = extraColors.subText, maxLines = 2)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = extraColors.subText)
        }
    }
}

@Composable
private fun ThemeModeCard(
    mode: AppThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = paletteFor(mode)
    val extra = palette.extra
    Surface(
        color = extra.swatchBg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else LocalQuranColors.current.divider,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .background(extra.swatchAccent, CircleShape)
            ) {
                if (selected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = extra.swatchBg, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = mode.labelBn,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = palette.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 12.sp, color = LocalQuranColors.current.subText)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
