package com.quran.arabic.bangla.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.HomeRow
import com.quran.arabic.bangla.data.HomeTab
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.SearchSummary
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.components.QuickGoToDialog
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

private val SEARCH_SUGGESTIONS = listOf(
    "নামাজ",
    "রহমত",
    "সাবর",
    "জান্নাত",
    "ক্ষমা",
    "আয়াতুল কুরসি",
    "২:২৫৫"
)

@Composable
fun HomeScreen(
    surahs: List<Surah>,
    preferences: UserPreferences,
    selectedTab: HomeTab,
    searchQuery: String,
    searchSummary: SearchSummary,
    rows: List<HomeRow>,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onTabSelected: (HomeTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (surahId: Int, ayah: Int) -> Unit,
    onOpenTools: () -> Unit = {},
    onOpenWidgetConfig: () -> Unit = {},
    unreadNotificationsCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    onCommitSearchHistory: (String) -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val trimmedQuery = searchQuery.trim()
    val isSearching = trimmedQuery.isNotEmpty()
    var filterSurahId by remember(trimmedQuery) { mutableIntStateOf(0) }
    var showGoToDialog by remember { androidx.compose.runtime.mutableStateOf(false) }
    var pendingDelete by remember { androidx.compose.runtime.mutableStateOf<PendingDeleteRequest?>(null) }

    val hijriInfo = remember(preferences.hijriOffsetDays, preferences.useBanglaDigits) {
        IslamicData.getHijriDate(preferences.hijriOffsetDays, preferences.useBanglaDigits)
    }
    val specialShortcuts = remember { IslamicData.currentSpecialShortcuts() }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim()
            if (!spoken.isNullOrEmpty()) {
                onSearchQueryChange(spoken)
            }
        }
    }

    val displayedRows = remember(rows, isSearching, filterSurahId) {
        if (isSearching && filterSurahId > 0) {
            rows.filter { it.surah == filterSurahId }
        } else {
            rows
        }
    }

    // All header items (brand bar, resume card, digital search bar, suggestions, stats, tabs)
    // live inside LazyColumn so scrolling down cleanly moves them all off the top for full view.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_list")
        ) {
            item(key = "home_brand_header") {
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
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_quran_logo),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                color = extraColors.headerFg,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = hijriInfo.formattedBn,
                                color = extraColors.headerAccent,
                                fontFamily = banglaFont,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(containerColor = Color(0xFFD32F2F)) {
                                            Text(
                                                text = if (unreadNotificationsCount > 9) "9+" else unreadNotificationsCount.toString(),
                                                color = Color.White,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "নোটিফিকেশন",
                                    tint = extraColors.headerFg
                                )
                            }
                        }
                        IconButton(onClick = onOpenWidgetConfig) {
                            Icon(
                                imageVector = Icons.Filled.Widgets,
                                contentDescription = "উইজেট কাস্টমাইজার",
                                tint = extraColors.headerAccent
                            )
                        }
                        IconButton(onClick = onOpenTools) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = "ইসলামিক টুলস",
                                tint = extraColors.headerFg
                            )
                        }
                    }
                }
            }

            if (preferences.lastSurah in 1..surahs.size) {
                item(key = "resume_card") {
                    val lastSurah = surahs[preferences.lastSurah - 1]
                    val lastAyah = preferences.lastAyah.coerceIn(1, lastSurah.count)
                    CenteredWidthBox {
                        Surface(
                            color = extraColors.resumeCardBg,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenSurah(lastSurah.id, lastAyah) }
                                .testTag("resume_reading_card")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "শেষ পড়া: সূরা ${lastSurah.bn}, আয়াত ${QuranText.bnNum(lastAyah)}",
                                    color = extraColors.resumeCardFg,
                                    fontFamily = banglaFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = extraColors.resumeCardFg
                                )
                            }
                        }
                    }
                }
            }

            // Modern Digital Pill Search Bar
            item(key = "search_bar") {
                CenteredWidthBox {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = "বাংলা শব্দ, সূরা, আরবি বা ২:২৫৫ লিখুন…",
                                    color = extraColors.subText,
                                    fontFamily = banglaFont,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(extraColors.badgeBg, CircleShape)
                                ) {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = extraColors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onSearchQueryChange("") },
                                            modifier = Modifier.testTag("clear_search_button")
                                        ) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = stringResource(R.string.clear_search),
                                                tint = extraColors.subText
                                            )
                                        }
                                    } else {
                                        IconButton(
                                            onClick = {
                                                try {
                                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
                                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "বাংলা শব্দ বা সূরার নাম বলুন")
                                                    }
                                                    voiceLauncher.launch(intent)
                                                } catch (_: Exception) {
                                                    onToast("এই ডিভাইসে ভয়েস সার্চ পাওয়া যায়নি")
                                                }
                                            },
                                            modifier = Modifier.testTag("voice_search_button")
                                        ) {
                                            Icon(
                                                Icons.Filled.Mic,
                                                contentDescription = "ভয়েস সার্চ",
                                                tint = extraColors.accent
                                            )
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(28.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = extraColors.accent,
                                unfocusedBorderColor = extraColors.divider
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        if (!isSearching) {
                            if (preferences.searchHistory.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    item {
                                        Icon(
                                            imageVector = Icons.Filled.History,
                                            contentDescription = "সাম্প্রতিক সার্চ",
                                            tint = extraColors.subText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    items(preferences.searchHistory) { past ->
                                        Surface(
                                            color = extraColors.badgeBg,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .heightIn(min = 32.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onSearchQueryChange(past) }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = past,
                                                    fontFamily = banglaFont,
                                                    fontSize = 11.sp,
                                                    color = extraColors.badgeText
                                                )
                                            }
                                        }
                                    }
                                    item {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .heightIn(min = 32.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable {
                                                    pendingDelete = PendingDeleteRequest(
                                                        title = "সার্চ ইতিহাস মুছুন",
                                                        itemLabel = "সকল সাম্প্রতিক সার্চ (${QuranText.bnNum(preferences.searchHistory.size)}টি)",
                                                        impactSummary = "সার্চ বক্সের নিচে থাকা সাম্প্রতিক সার্চের তালিকা মুছে যাবে।",
                                                        tier = DeleteTier.LOW,
                                                        confirmButtonLabel = "মুছে ফেলুন",
                                                        onConfirm = onClearSearchHistory
                                                    )
                                                }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text("মুছুন", fontFamily = banglaFont, fontSize = 11.sp, color = extraColors.subText)
                                            }
                                        }
                                    }
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    Surface(
                                        color = extraColors.playingCardBg,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .heightIn(min = 34.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { showGoToDialog = true }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("দ্রুত যান (Go To)", fontFamily = banglaFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extraColors.accent)
                                        }
                                    }
                                }
                                item {
                                    Surface(
                                        color = extraColors.playingCardBg,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .heightIn(min = 34.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable(onClick = onOpenTools)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("ইসলামিক টুলস", fontFamily = banglaFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extraColors.accent)
                                        }
                                    }
                                }
                                items(SEARCH_SUGGESTIONS) { chip ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .heightIn(min = 34.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .border(0.8.dp, extraColors.divider, RoundedCornerShape(18.dp))
                                            .clickable { onSearchQueryChange(chip) }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = chip,
                                                fontFamily = banglaFont,
                                                fontSize = 12.sp,
                                                color = extraColors.subText
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(specialShortcuts) { sc ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(0.8.dp, extraColors.divider, RoundedCornerShape(12.dp))
                                            .clickable { onOpenSurah(sc.surahId, sc.ayahNum) }
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                            Text(
                                                text = sc.titleBn,
                                                fontFamily = banglaFont,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = extraColors.accent
                                            )
                                            Text(
                                                text = sc.subtitleBn,
                                                fontFamily = banglaFont,
                                                fontSize = 10.sp,
                                                color = extraColors.subText
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Rich search summary card showing exact match count & surah breakdown
                            Surface(
                                color = extraColors.playingCardBg,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    val totalText = buildString {
                                        append("“$trimmedQuery” — ")
                                        if (searchSummary.totalAyahMatches > 0) {
                                            append("${QuranText.bnNum(searchSummary.totalAyahMatches)}টি আয়াত")
                                            append(" · ${QuranText.bnNum(searchSummary.perSurahCounts.size)}টি সূরায়")
                                        }
                                        if (searchSummary.totalSurahNameMatches > 0) {
                                            if (searchSummary.totalAyahMatches > 0) append(" ও ")
                                            append("${QuranText.bnNum(searchSummary.totalSurahNameMatches)}টি সূরার নাম")
                                        }
                                        if (searchSummary.totalAyahMatches == 0 && searchSummary.totalSurahNameMatches == 0) {
                                            append("কোনো ফলাফল পাওয়া যায়নি")
                                        }
                                    }
                                    Text(
                                        text = totalText,
                                        fontFamily = banglaFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = extraColors.accent
                                    )

                                    if (searchSummary.perSurahCounts.size > 1) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            item {
                                                FilterChip(
                                                    selected = filterSurahId == 0,
                                                    onClick = { filterSurahId = 0 },
                                                    label = {
                                                        Text("সব (${QuranText.bnNum(searchSummary.totalAyahMatches)})", fontFamily = banglaFont, fontSize = 11.sp)
                                                    }
                                                )
                                            }
                                            items(searchSummary.perSurahCounts) { sc ->
                                                FilterChip(
                                                    selected = filterSurahId == sc.surahId,
                                                    onClick = { filterSurahId = sc.surahId },
                                                    label = {
                                                        Text(
                                                            "${sc.surahNameBn} (${QuranText.bnNum(sc.count)})",
                                                            fontFamily = banglaFont,
                                                            fontSize = 11.sp
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isSearching) {
                item(key = "surah_juz_tabs") {
                    CenteredWidthBox {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            listOf(
                                HomeTab.SURAH to stringResource(R.string.tab_surah),
                                HomeTab.JUZ to stringResource(R.string.tab_juz)
                            ).forEach { (tab, label) ->
                                val active = tab == selectedTab
                                Surface(
                                    color = if (active) extraColors.headerBg else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable { onTabSelected(tab) }
                                        .testTag("tab_${tab.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            color = if (active) extraColors.headerFg else MaterialTheme.colorScheme.onSurface,
                                            fontFamily = banglaFont,
                                            fontSize = 15.sp,
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (displayedRows.isEmpty()) {
                item(key = "empty_state") {
                    CenteredWidthBox {
                        Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                            HomeRowCard(
                                row = HomeRow(
                                    key = "empty",
                                    badge = "",
                                    title = stringResource(R.string.search_empty_title),
                                    subtitle = "অন্য কোনো বাংলা শব্দ, আরবি শব্দ বা সূরা:আয়াত (যেমন ২:২৫৫) দিয়ে খুঁজুন।"
                                ),
                                searchQuery = "",
                                arabicFont = arabicFont,
                                banglaFont = banglaFont,
                                onClick = null
                            )
                        }
                    }
                }
            } else {
                items(items = displayedRows, key = { it.key }) { row ->
                    CenteredWidthBox {
                        Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                            HomeRowCard(
                                row = row,
                                searchQuery = trimmedQuery,
                                arabicFont = arabicFont,
                                banglaFont = banglaFont,
                                onClick = if (row.surah > 0) {
                                    {
                                        if (isSearching) onCommitSearchHistory(trimmedQuery)
                                        onOpenSurah(row.surah, row.ayah)
                                    }
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGoToDialog) {
        QuickGoToDialog(
            surahs = surahs,
            banglaFont = banglaFont,
            onJump = onOpenSurah,
            onInvalid = onToast,
            onDismiss = { showGoToDialog = false }
        )
    }

    pendingDelete?.let { req ->
        MultiStepDeleteDialog(
            request = req,
            banglaFont = banglaFont,
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun CenteredWidthBox(content: @Composable () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
private fun HomeRowCard(
    row: HomeRow,
    searchQuery: String,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onClick: (() -> Unit)?
) {
    val extraColors = LocalQuranColors.current
    val highlightedSubtitle = remember(row.subtitle, searchQuery, extraColors.highlightBg) {
        buildHighlightedText(row.subtitle, searchQuery, extraColors.highlightBg)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .let { mod -> if (onClick != null) mod.clickable(onClick = onClick) else mod }
            .testTag("row_${row.key}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            if (row.badge.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(extraColors.badgeBg, CircleShape)
                ) {
                    Text(
                        text = row.badge,
                        color = extraColors.badgeText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = banglaFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (row.subtitle.isNotEmpty()) {
                    Text(
                        text = highlightedSubtitle,
                        color = extraColors.subText,
                        fontFamily = banglaFont,
                        fontSize = 13.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (row.arabic != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = row.arabic,
                    color = extraColors.arabicAccent,
                    fontSize = 22.sp,
                    fontFamily = arabicFont,
                    maxLines = 1
                )
            }
        }
    }
}

private fun buildHighlightedText(
    source: String,
    query: String,
    highlightColor: Color
): AnnotatedString {
    val terms = query.trim().split(Regex("\\s+")).filter { it.length >= 2 }
    if (terms.isEmpty()) return AnnotatedString(source)
    return buildAnnotatedString {
        append(source)
        val lowerSource = source.lowercase()
        for (term in terms) {
            val lowerTerm = term.lowercase()
            var startIndex = 0
            while (startIndex < lowerSource.length) {
                val found = lowerSource.indexOf(lowerTerm, startIndex)
                if (found < 0) break
                addStyle(
                    style = SpanStyle(background = highlightColor, fontWeight = FontWeight.Bold),
                    start = found,
                    end = found + lowerTerm.length
                )
                startIndex = found + lowerTerm.length
            }
        }
    }
}
