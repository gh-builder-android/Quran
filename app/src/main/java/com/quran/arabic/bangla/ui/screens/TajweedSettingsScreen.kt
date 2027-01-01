package com.quran.arabic.bangla.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.tajweed.TajweedBenchmarkResult
import com.quran.arabic.bangla.data.tajweed.TajweedDbStats
import com.quran.arabic.bangla.data.tajweed.TajweedPreferences
import com.quran.arabic.bangla.data.tajweed.TajweedRepositoryHolder
import com.quran.arabic.bangla.data.tajweed.TajweedRule
import com.quran.arabic.bangla.data.tajweed.TextIntegrityReport
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun TajweedSettingsScreen(
    surahs: List<Surah>,
    isDarkTheme: Boolean,
    useBanglaDigits: Boolean,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { TajweedRepositoryHolder.get(context) }

    LaunchedEffect(context) { TajweedPreferences.init(context) }

    val tajweedEnabled by TajweedPreferences.enabledFlow.collectAsStateWithLifecycle()
    val downloadState by repo.downloadState.collectAsStateWithLifecycle()
    val dbVersion by repo.dbVersion.collectAsStateWithLifecycle()

    var stats by remember { mutableStateOf(TajweedDbStats()) }
    var previewAyah by remember { mutableStateOf<AnnotatedString?>(null) }
    var integrityReport by remember { mutableStateOf<TextIntegrityReport?>(null) }
    var benchmarkResult by remember { mutableStateOf<TajweedBenchmarkResult?>(null) }
    var isWorking by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(dbVersion, isDarkTheme) {
        stats = repo.getStats()
        previewAyah = repo.getSampleAyahAnnotated(1, 7, isDarkTheme)
            ?: repo.getSampleAyahAnnotated(1, 1, isDarkTheme)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            isWorking = true
            scope.launch {
                val res = repo.importFromUri(uri)
                isWorking = false
                res.onSuccess { (v, w) ->
                    onToast("ইমপোর্ট সফল: $v আয়াত, $w শব্দ")
                }.onFailure { err ->
                    onToast("ইমপোর্ট ব্যর্থ: ${err.localizedMessage ?: "অজানা ত্রুটি"}")
                }
            }
        }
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
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tajweed_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "ফিরুন",
                        tint = extraColors.headerFg
                    )
                    Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                }
                Text(
                    text = "তাজবিদ ও QUL সেটিংস",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 6.dp)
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
            // 1. Main opt-in toggle
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "কালার-কোডেড তাজবিদ",
                                fontFamily = banglaFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (stats.hasTaggedVerses) {
                                    "চালু করলে রিডারে আরবি অক্ষরের উপর তাজবিদ রং দেখাবে। মূল টেক্সট/হরকত পরিবর্তন হয় না।"
                                } else {
                                    "প্রথমে নিচ থেকে তাজবিদ ডেটা ডাউনলোড বা QUL ফাইল ইমপোর্ট করুন।"
                                },
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = extraColors.subText
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = tajweedEnabled,
                            onCheckedChange = { checked ->
                                if (checked && stats.verseCount == 0) {
                                    onToast("আগে তাজবিদ ডেটা ডাউনলোড বা ইমপোর্ট করুন")
                                } else {
                                    TajweedPreferences.setEnabled(context, checked)
                                    onToast(if (checked) "তাজবিদ রং চালু হয়েছে" else "তাজবিদ রং বন্ধ হয়েছে")
                                }
                            },
                            modifier = Modifier.testTag("tajweed_toggle_switch")
                        )
                    }
                }
            }

            // 2. Local indexed SQLite database status
            item {
                Surface(
                    color = extraColors.playingCardBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "লোকাল SQLite ডেটাবেজ অবস্থা",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val f = { n: Int -> QuranText.formatNum(n, useBanglaDigits) }
                        Text(
                            text = "সূরা: ${f(stats.surahCount)}/১১৪  ·  আয়াত: ${f(stats.verseCount)}  ·  শব্দ: ${f(stats.wordCount)}",
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "সাইজ: ${QuranText.formatBytes(stats.dbSizeBytes)}  ·  তাজবিদ ট্যাগ: ${if (stats.hasTaggedVerses) "আছে ✓" else "নেই"}",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            color = extraColors.subText
                        )
                        if (stats.sourceSummary.isNotBlank()) {
                            Text(
                                text = "উৎস: ${stats.sourceSummary}",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = extraColors.subText
                            )
                        }
                    }
                }
            }

            // 3. Real preview from local SQLite (never fabricated)
            if (previewAyah != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "তাজবিদ প্রিভিউ (${if (isDarkTheme) "ডার্ক মোড" else "লাইট মোড"})",
                                fontFamily = banglaFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = extraColors.accent
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = previewAyah!!,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontFamily = arabicFont,
                                    fontSize = 28.sp,
                                    lineHeight = (28 * 1.9f).sp,
                                    textAlign = TextAlign.Right,
                                    style = TextStyle(textDirection = TextDirection.Rtl),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 4. Download & QUL import controls
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "তাজবিদ ডেটা ডাউনলোড ও ইমপোর্ট",
                            fontFamily = banglaFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (downloadState.isRunning) {
                            LinearProgressIndicator(
                                progress = {
                                    if (downloadState.totalSurahs > 0) {
                                        downloadState.completedSurahs.toFloat() / downloadState.totalSurahs
                                    } else 0f
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = downloadState.statusText,
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = extraColors.subText
                            )
                            OutlinedButton(
                                onClick = { repo.cancelDownload() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("tajweed_cancel_download")
                            ) {
                                Text("ডাউনলোড বাতিল করুন", fontFamily = banglaFont)
                            }
                        } else {
                            if (downloadState.statusText.isNotBlank()) {
                                Text(
                                    text = downloadState.errorText?.let { "${downloadState.statusText}: $it" }
                                        ?: downloadState.statusText,
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = if (downloadState.errorText != null) MaterialTheme.colorScheme.error else extraColors.accent
                                )
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        val res = repo.downloadFromQuranComApi(listOf(1))
                                        res.onSuccess { count ->
                                            TajweedPreferences.setEnabled(context, true)
                                            onToast("সূরা ফাতিহা প্রস্তুত ($count আয়াত)")
                                        }.onFailure { err ->
                                            onToast("ব্যর্থ: ${err.localizedMessage ?: "ইন্টারনেট চেক করুন"}")
                                        }
                                    }
                                },
                                enabled = !isWorking,
                                colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("tajweed_download_fatihah")
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("সূরা ফাতিহা (১) ডাউনলোড ও পরীক্ষা", fontFamily = banglaFont)
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val res = repo.downloadFromQuranComApi((1..114).toList())
                                        res.onSuccess { count ->
                                            TajweedPreferences.setEnabled(context, true)
                                            onToast("সম্পূর্ণ কুরআন তাজবিদ সম্পন্ন ($count আয়াত)")
                                        }.onFailure { err ->
                                            if (err !is kotlinx.coroutines.CancellationException) {
                                                onToast("ব্যর্থ: ${err.localizedMessage ?: "ইন্টারনেট চেক করুন"}")
                                            }
                                        }
                                    }
                                },
                                enabled = !isWorking,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("tajweed_download_all")
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("সম্পূর্ণ ১১৪ সূরা অফলাইন ডাউনলোড", fontFamily = banglaFont)
                            }

                            OutlinedButton(
                                onClick = {
                                    filePicker.launch(arrayOf("*/*"))
                                },
                                enabled = !isWorking,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("tajweed_import_qul")
                            ) {
                                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("QUL SQLite / JSON ফাইল ইমপোর্ট", fontFamily = banglaFont)
                            }

                            if (stats.verseCount > 0) {
                                TextButton(
                                    onClick = { showClearDialog = true },
                                    enabled = !isWorking,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .heightIn(min = 48.dp)
                                        .testTag("tajweed_clear_db")
                                ) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("তাজবিদ ডেটাবেজ মুছুন", color = MaterialTheme.colorScheme.error, fontFamily = banglaFont)
                                }
                            }
                        }

                        if (isWorking) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("প্রসেস হচ্ছে...", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                            }
                        }
                    }
                }
            }

            // 5. Integrity Audit & Device Speed Benchmark
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "নির্ভুলতা যাচাই ও গতি পরীক্ষা",
                            fontFamily = banglaFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedButton(
                            onClick = {
                                if (stats.verseCount == 0) {
                                    onToast("আগে অন্তত ১টি সূরা ডাউনলোড বা ইমপোর্ট করুন")
                                    return@OutlinedButton
                                }
                                isWorking = true
                                scope.launch {
                                    integrityReport = repo.runIntegrityAudit(surahs)
                                    isWorking = false
                                }
                            },
                            enabled = !isWorking && !downloadState.isRunning,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("tajweed_verify_integrity")
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("মূল কুরআন টেক্সটের সাথে মিলিয়ে দেখুন", fontFamily = banglaFont)
                        }

                        integrityReport?.let { rep ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(extraColors.playingCardBg, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "পরীক্ষিত: ${rep.checkedVerses} · হুবহু এক: ${rep.exactMatches} · মূল হরফ এক: ${rep.baseLetterMatches} · অমিল: ${rep.mismatches}",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                rep.sampleNotes.forEach { note ->
                                    Text(
                                        text = "• $note",
                                        fontFamily = banglaFont,
                                        fontSize = 11.sp,
                                        color = extraColors.subText
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                isWorking = true
                                scope.launch {
                                    val ids = repo.getDownloadedSurahIds()
                                    val target = if (2 in ids) 2 else ids.minOrNull()
                                    if (target == null) {
                                        onToast("আগে অন্তত ১টি সূরা ডাউনলোড বা ইমপোর্ট করুন")
                                    } else {
                                        benchmarkResult = repo.runBenchmark(target)
                                    }
                                    isWorking = false
                                }
                            },
                            enabled = !isWorking && !downloadState.isRunning,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("tajweed_run_benchmark")
                        ) {
                            Icon(Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("তুলনামূলক গতি পরীক্ষা (SQLite বনাম TSV)", fontFamily = banglaFont)
                        }

                        benchmarkResult?.let { b ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(extraColors.playingCardBg, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "সূরা ${b.surahId} (${b.verseCount} আয়াত) — এই ডিভাইসের আসল সময়:",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extraColors.accent
                                )
                                Text(
                                    text = "• ইনডেক্সড SQLite: ${String.format(Locale.US, "%.2f", b.sqliteIndexedMs)} ms\n" +
                                        "• LRU ক্যাশ হিট: ${String.format(Locale.US, "%.4f", b.lruCacheHitMs)} ms\n" +
                                        "• assets/quran.tsv স্ক্যান: ${String.format(Locale.US, "%.2f", b.tsvScanMs)} ms",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 6. Color Legend
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "তাজবিদ রং পরিচিতি",
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TajweedRule.LEGEND_GROUPS.forEachIndexed { idx, item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(item.rule.colorFor(isDarkTheme), CircleShape)
                                        .border(0.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.titleBn,
                                        fontFamily = banglaFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.descriptionBn,
                                        fontFamily = banglaFont,
                                        fontSize = 11.sp,
                                        color = extraColors.subText
                                    )
                                }
                            }
                            if (idx < TajweedRule.LEGEND_GROUPS.lastIndex) {
                                HorizontalDivider(color = extraColors.divider)
                            }
                        }
                    }
                }
            }

            // 7. License & QUL transparency
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "ডেটা, ফন্ট ও লাইসেন্স তথ্য",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Text(
                            text = "• মূল অফলাইন আরবি টেক্সট: quranenc.com / quran-json 3.1.2 (CC BY-SA 4.0) — অপরিবর্তিত রাখা হয়েছে।\n" +
                                "• তাজবিদ ট্যাগ: Quran.com API v4 (uthmani_tajweed) অথবা আপনার ইমপোর্ট করা Tarteel QUL (qul.tarteel.ai) SQLite/JSON। কোনো হরকত বা তাসবীহ নিজে থেকে পরিবর্তন করা হয় না।\n" +
                                "• ফন্ট: বর্তমান Amiri Quran (SIL OFL 1.1) হরকত না ভেঙে ও RTL ঠিক রেখে কালার-কোডেড তাজবিদ প্রদর্শন করে। কপিরাইটযুক্ত KFGQPC/QUL ফন্ট নিজে থেকে বান্ডেল করা হয়নি।",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = extraColors.subText
                        )
                        TextButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://qul.tarteel.ai")))
                                } catch (_: Exception) {
                                    onToast("লিংক খোলা যায়নি")
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tajweed_open_qul")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("qul.tarteel.ai দেখুন", fontFamily = banglaFont)
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("তাজবিদ ডেটাবেজ মুছবেন?", fontFamily = banglaFont) },
            text = {
                Text(
                    "এতে শুধু আলাদা তাজবিদ SQLite ডেটাবেজ খালি হবে। আপনার মূল কুরআন, বুকমার্ক ও কোনো সেটিংস মুছবে না।",
                    fontFamily = banglaFont
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        scope.launch {
                            repo.clearDatabase()
                            TajweedPreferences.setEnabled(context, false)
                            integrityReport = null
                            benchmarkResult = null
                            onToast("তাজবিদ ডেটাবেজ খালি করা হয়েছে")
                        }
                    }
                ) { Text("মুছুন", color = MaterialTheme.colorScheme.error, fontFamily = banglaFont) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("বাতিল", fontFamily = banglaFont)
                }
            }
        )
    }
}
