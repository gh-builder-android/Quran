package com.quran.arabic.bangla.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.QuranFeaturesStore
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import kotlinx.coroutines.delay

@Composable
fun HifzMemorizationScreen(
    surahs: List<Surah>,
    playbackState: PlaybackState,
    useBanglaDigits: Boolean,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onPlayAyah: (surahId: Int, ayahNum: Int, singleOnly: Boolean) -> Unit,
    onStopPlayback: () -> Unit,
    onOpenReader: (surahId: Int, ayahNum: Int) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val store = remember { QuranFeaturesStore(context) }
    val fmt = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }

    var selectedSurahId by remember { mutableIntStateOf(surahs.firstOrNull()?.id ?: 1) }
    val surah = surahs.firstOrNull { it.id == selectedSurahId } ?: surahs.first()
    var startAyah by remember(selectedSurahId) { mutableIntStateOf(1) }
    var endAyah by remember(selectedSurahId) { mutableIntStateOf(minOf(5, surah.count)) }
    var surahMenuExpanded by remember { mutableStateOf(false) }

    var hideArabic by remember { mutableStateOf(false) }
    var hideBangla by remember { mutableStateOf(false) }
    var revealedKeys by remember { mutableStateOf(setOf<String>()) }
    var memorizedKeys by remember { mutableStateOf(store.getMemorizedKeys()) }

    var repeatTarget by remember { mutableIntStateOf(3) } // per ayah repeats
    var rangeLoopActive by remember { mutableStateOf(false) }
    var currentLoopAyah by remember { mutableIntStateOf(1) }
    var currentRepeatDone by remember { mutableIntStateOf(0) }
    var sawPlaybackActive by remember { mutableStateOf(false) }

    val rangeAyahs = remember(surah, startAyah, endAyah) {
        val lo = startAyah.coerceIn(1, surah.count)
        val hi = endAyah.coerceIn(lo, surah.count)
        surah.ayahs.subList(lo - 1, hi)
    }

    val memorizedInRange = remember(memorizedKeys, selectedSurahId, startAyah, endAyah) {
        rangeAyahs.count { "${it.surah}:${it.num}" in memorizedKeys }
    }
    val progress = if (rangeAyahs.isEmpty()) 0f else memorizedInRange.toFloat() / rangeAyahs.size.toFloat()

    // Track playback transitions for smooth ayah-range auto-looping
    LaunchedEffect(playbackState.isPlaying, playbackState.isPaused, rangeLoopActive) {
        if (!rangeLoopActive) {
            sawPlaybackActive = false
            return@LaunchedEffect
        }
        if (playbackState.isPlaying && !playbackState.isPaused) {
            sawPlaybackActive = true
        } else if (sawPlaybackActive && !playbackState.isPlaying && !playbackState.isPaused) {
            sawPlaybackActive = false
            delay(350L)
            if (!rangeLoopActive) return@LaunchedEffect
            val nextRepeat = currentRepeatDone + 1
            if (nextRepeat < repeatTarget) {
                currentRepeatDone = nextRepeat
                onPlayAyah(selectedSurahId, currentLoopAyah, true)
            } else {
                currentRepeatDone = 0
                val nextAyah = if (currentLoopAyah >= endAyah) startAyah else currentLoopAyah + 1
                currentLoopAyah = nextAyah
                onPlayAyah(selectedSurahId, nextAyah, true)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (rangeLoopActive) {
                rangeLoopActive = false
                onStopPlayback()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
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
                    text = "হিফজ ও মুখস্থ মোড",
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
            // Controls Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(14.dp)) {
                        // Surah Picker
                        Box {
                            OutlinedButton(
                                onClick = { surahMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "${fmt(surah.id)}. সূরা ${surah.bn} (${fmt(surah.count)} আয়াত)",
                                    fontFamily = banglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            DropdownMenu(
                                expanded = surahMenuExpanded,
                                onDismissRequest = { surahMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 360.dp)
                            ) {
                                surahs.forEach { s ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${fmt(s.id)}. ${s.bn} (${fmt(s.count)})", fontFamily = banglaFont)
                                        },
                                        onClick = {
                                            rangeLoopActive = false
                                            onStopPlayback()
                                            selectedSurahId = s.id
                                            revealedKeys = emptySet()
                                            surahMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Range Steppers
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RangeStepper(
                                label = "শুরু আয়াত",
                                valueText = fmt(startAyah),
                                onMinus = {
                                    if (startAyah > 1) {
                                        startAyah -= 1
                                        rangeLoopActive = false
                                    }
                                },
                                onPlus = {
                                    if (startAyah < endAyah) {
                                        startAyah += 1
                                        rangeLoopActive = false
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            RangeStepper(
                                label = "শেষ আয়াত",
                                valueText = fmt(endAyah),
                                onMinus = {
                                    if (endAyah > startAyah) {
                                        endAyah -= 1
                                        rangeLoopActive = false
                                    }
                                },
                                onPlus = {
                                    if (endAyah < surah.count) {
                                        endAyah += 1
                                        rangeLoopActive = false
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Repeat count chips
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Repeat, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(18.dp))
                            Text("প্রতি আয়াত:", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                            listOf(1, 2, 3, 5, 10).forEach { r ->
                                FilterChip(
                                    selected = repeatTarget == r,
                                    onClick = { repeatTarget = r },
                                    label = { Text("${fmt(r)}x", fontFamily = banglaFont, fontSize = 12.sp) }
                                )
                            }
                        }

                        // Hide/Reveal test toggles
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            FilterChip(
                                selected = hideArabic,
                                onClick = {
                                    hideArabic = !hideArabic
                                    revealedKeys = emptySet()
                                },
                                leadingIcon = {
                                    Icon(
                                        if (hideArabic) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("আরবি ঢাকুন", fontFamily = banglaFont, fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = hideBangla,
                                onClick = {
                                    hideBangla = !hideBangla
                                    revealedKeys = emptySet()
                                },
                                leadingIcon = {
                                    Icon(
                                        if (hideBangla) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("বাংলা ঢাকুন", fontFamily = banglaFont, fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Loop Play Button
                        Button(
                            onClick = {
                                if (rangeLoopActive) {
                                    rangeLoopActive = false
                                    onStopPlayback()
                                } else {
                                    currentLoopAyah = startAyah
                                    currentRepeatDone = 0
                                    sawPlaybackActive = false
                                    rangeLoopActive = true
                                    onPlayAyah(selectedSurahId, startAyah, true)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("hifz_loop_play_button")
                        ) {
                            Icon(
                                imageVector = if (rangeLoopActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (rangeLoopActive) {
                                    "লুপ বন্ধ করুন (আয়াত ${fmt(currentLoopAyah)} · ${fmt(currentRepeatDone + 1)}/${fmt(repeatTarget)})"
                                } else {
                                    "আয়াত ${fmt(startAyah)}–${fmt(endAyah)} লুপ করে শুনুন"
                                },
                                fontFamily = banglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Progress Summary Card
            item {
                Surface(
                    color = extraColors.playingCardBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "মুখস্থের অগ্রগতি: ${fmt(memorizedInRange)} / ${fmt(rangeAyahs.size)} আয়াত",
                                    fontFamily = banglaFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extraColors.accent
                                )
                                Text(
                                    text = "মোট মুখস্থ করা আয়াত: ${fmt(memorizedKeys.size)}টি",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = extraColors.subText
                                )
                            }
                            TextButton(
                                onClick = {
                                    val allDone = memorizedInRange == rangeAyahs.size
                                    memorizedKeys = store.setRangeMemorized(selectedSurahId, startAyah, endAyah, !allDone)
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = if (memorizedInRange == rangeAyahs.size) "রিসেট" else "সব মুখস্থ",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = extraColors.accent,
                            trackColor = extraColors.accent.copy(alpha = 0.18f),
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            // Ayah Practice Cards
            items(rangeAyahs, key = { "${it.surah}:${it.num}" }) { ayah ->
                val key = "${ayah.surah}:${ayah.num}"
                val isMemorized = key in memorizedKeys
                val isRevealed = key in revealedKeys
                val isActiveLoop = rangeLoopActive && currentLoopAyah == ayah.num

                Surface(
                    color = if (isActiveLoop) extraColors.playingCardBg else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            revealedKeys = if (isRevealed) revealedKeys - key else revealedKeys + key
                        }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Surface(color = extraColors.badgeBg, shape = CircleShape) {
                                Text(
                                    text = fmt(ayah.num),
                                    color = extraColors.badgeText,
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = {
                                    rangeLoopActive = false
                                    onPlayAyah(ayah.surah, ayah.num, true)
                                }
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "আয়াত শুনুন", tint = extraColors.accent)
                            }
                            IconButton(
                                onClick = {
                                    memorizedKeys = store.toggleMemorized(ayah.surah, ayah.num)
                                }
                            ) {
                                Icon(
                                    imageVector = if (isMemorized) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = if (isMemorized) "মুখস্থ সম্পন্ন" else "মুখস্থ চিহ্নিত করুন",
                                    tint = if (isMemorized) extraColors.accent else extraColors.subText
                                )
                            }
                        }

                        if (!hideArabic || isRevealed) {
                            Text(
                                text = ayah.ar,
                                fontFamily = arabicFont,
                                fontSize = 25.sp,
                                lineHeight = 46.sp,
                                color = extraColors.arabicAccent,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Surface(
                                color = extraColors.subText.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "আরবি ঢেকে রাখা হয়েছে — দেখতে ট্যাপ করুন",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = extraColors.subText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = !hideBangla || isRevealed) {
                            Text(
                                text = ayah.bn,
                                fontFamily = banglaFont,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (hideBangla && !isRevealed) {
                            Text(
                                text = "বাংলা অর্থ দেখতে কার্ডে ট্যাপ করুন",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = extraColors.subText
                            )
                        }

                        TextButton(
                            onClick = { onOpenReader(ayah.surah, ayah.num) },
                            modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                        ) {
                            Text("সম্পূর্ণ সূরায় খুলুন", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeStepper(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)) {
            Text(label, fontSize = 11.sp, color = extraColors.subText)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                IconButton(onClick = onMinus) {
                    Icon(Icons.Filled.Remove, contentDescription = "কমান", modifier = Modifier.size(18.dp))
                }
                Text(valueText, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = extraColors.accent)
                IconButton(onClick = onPlus) {
                    Icon(Icons.Filled.Add, contentDescription = "বাড়ান", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
