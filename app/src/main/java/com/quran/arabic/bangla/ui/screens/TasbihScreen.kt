package com.quran.arabic.bangla.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbihScreen(
    preferences: UserPreferences,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectDhikr: (index: Int, custom: String) -> Unit,
    onSetTarget: (Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    val haptic = LocalHapticFeedback.current
    val preset = IslamicData.TASBIH_PRESETS.getOrElse(preferences.tasbihDhikrIndex) { IslamicData.TASBIH_PRESETS.first() }
    var customInput by remember { mutableStateOf(preferences.tasbihCustomDhikr) }
    var pendingReset by remember { mutableStateOf<PendingDeleteRequest?>(null) }
    val fmt = { n: Int -> QuranText.formatNum(n, preferences.useBanglaDigits) }
    val target = preferences.tasbihTarget
    val progress = if (target > 0) (preferences.tasbihCount.toFloat() / target).coerceIn(0f, 1f) else 0f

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
                    text = "ডিজিটাল তাসবীহ",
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
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (preferences.tasbihCustomDhikr.isNotBlank()) preferences.tasbihCustomDhikr else preset.first,
                            fontFamily = arabicFont,
                            fontSize = 30.sp,
                            color = extraColors.arabicAccent,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (preferences.tasbihCustomDhikr.isNotBlank()) "কাস্টম যিকির" else preset.second,
                            fontFamily = banglaFont,
                            fontSize = 15.sp,
                            color = extraColors.subText
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Big Tactile Tap Circle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(210.dp)
                                .clip(CircleShape)
                                .background(extraColors.playingCardBg)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onIncrement()
                                }
                                .testTag("tasbih_tap_circle")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = fmt(preferences.tasbihCount),
                                    fontFamily = banglaFont,
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extraColors.accent
                                )
                                Text(
                                    text = if (target > 0) "লক্ষ্য: ${fmt(target)}" else "ট্যাপ করুন",
                                    fontFamily = banglaFont,
                                    fontSize = 13.sp,
                                    color = extraColors.subText
                                )
                            }
                        }

                        if (target > 0) {
                            Spacer(modifier = Modifier.height(14.dp))
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "সর্বমোট যিকির: ${fmt(preferences.tasbihLifetimeTotal)}",
                                fontFamily = banglaFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extraColors.subText
                            )
                            OutlinedButton(
                                onClick = {
                                    if (preferences.tasbihCount > 0) {
                                        pendingReset = PendingDeleteRequest(
                                            title = "তাসবীহ গণনা রিসেট করবেন?",
                                            itemLabel = "বর্তমান গণনা (${fmt(preferences.tasbihCount)})",
                                            impactSummary = "বর্তমান রাউন্ডের গণনা শূন্য (০) হয়ে যাবে। তবে সর্বমোট যিকির (${fmt(preferences.tasbihLifetimeTotal)}) নিরাপদ থাকবে।",
                                            tier = DeleteTier.MEDIUM,
                                            confirmButtonLabel = "রিসেট করুন",
                                            onConfirm = onReset
                                        )
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(" রিসেট", fontFamily = banglaFont)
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text("যিকির নির্বাচন করুন", fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = extraColors.accent)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IslamicData.TASBIH_PRESETS.forEachIndexed { idx, p ->
                                FilterChip(
                                    selected = preferences.tasbihCustomDhikr.isBlank() && preferences.tasbihDhikrIndex == idx,
                                    onClick = {
                                        customInput = ""
                                        onSelectDhikr(idx, "")
                                    },
                                    label = { Text(p.second, fontFamily = banglaFont, fontSize = 12.sp) }
                                )
                            }
                        }

                        Text("লক্ষ্য নির্ধারণ:", fontFamily = banglaFont, fontSize = 13.sp, color = extraColors.subText)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(33, 34, 99, 100, 0).forEach { t ->
                                FilterChip(
                                    selected = preferences.tasbihTarget == t,
                                    onClick = { onSetTarget(t) },
                                    label = { Text(if (t == 0) "অসীম" else fmt(t), fontFamily = banglaFont) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = customInput,
                            onValueChange = {
                                customInput = it
                                onSelectDhikr(preferences.tasbihDhikrIndex, it)
                            },
                            label = { Text("নিজের কাস্টম যিকির লিখুন (ঐচ্ছিক)", fontFamily = banglaFont) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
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
