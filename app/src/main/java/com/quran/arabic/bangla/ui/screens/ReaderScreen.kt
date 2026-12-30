package com.quran.arabic.bangla.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AppThemeMode
import com.quran.arabic.bangla.data.ArabicFontOption
import com.quran.arabic.bangla.data.Ayah
import com.quran.arabic.bangla.data.BookmarkMeta
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.SleepTimerOption
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.TafsirDisplayMode
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.BookmarkNoteDialog
import com.quran.arabic.bangla.ui.components.JumpAyahDialog
import com.quran.arabic.bangla.ui.components.QuickAppearanceSheet
import com.quran.arabic.bangla.ui.components.TafsirBottomSheet
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
    surah: Surah,
    bismillah: String,
    initialAyah: Int,
    preferences: UserPreferences,
    playbackState: PlaybackState,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    fetchTafsir: suspend (slug: String, surahId: Int, ayahNum: Int) -> String?,
    onBack: () -> Unit,
    onOpenSurah: (surahId: Int, ayah: Int) -> Unit,
    onPlayAyah: (surahId: Int, ayahNum: Int) -> Unit,
    onStopPlayback: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSleepTimerChange: (SleepTimerOption) -> Unit,
    onTafsirDisplayModeChange: (TafsirDisplayMode) -> Unit,
    onToggleBookmark: (surahId: Int, ayahNum: Int) -> Unit,
    onSaveBookmarkMeta: (surahId: Int, ayahNum: Int, category: String, note: String) -> Unit,
    onSaveLastRead: (surahId: Int, ayahNum: Int) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onArabicFontChange: (ArabicFontOption) -> Unit,
    onArabicSizeChange: (Int) -> Unit,
    onTextSizeChange: (Int) -> Unit,
    onBanglaToggle: (Boolean) -> Unit,
    onEnglishToggle: (Boolean) -> Unit,
    onOpenAudioManager: () -> Unit,
    onOpenSettings: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val scope = rememberCoroutineScope()
    val safeInitial = if (initialAyah <= 1) 0 else initialAyah.coerceAtMost(surah.count)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeInitial)

    var showMenu by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var editingBookmarkAyah by remember { mutableStateOf<Ayah?>(null) }
    var tafsirAyah by remember { mutableStateOf<Ayah?>(null) }

    val isPlayingThisSurah =
        playbackState.isPlaying && !playbackState.isBanglaSurahAudio && playbackState.surah == surah.id

    val currentAyah by remember(surah.id, surah.count) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            val adjusted = if (firstIdx == 0 && offset > 120) 1 else firstIdx
            adjusted.coerceIn(1, surah.count)
        }
    }

    DisposableEffect(isPlayingThisSurah, preferences.keepScreenOn) {
        val window = context.findActivity()?.window
        if (isPlayingThisSurah || preferences.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    LaunchedEffect(surah.id, initialAyah) {
        onSaveLastRead(surah.id, initialAyah.coerceIn(1, surah.count))
    }

    LaunchedEffect(listState.isScrollInProgress, currentAyah) {
        if (!listState.isScrollInProgress) onSaveLastRead(surah.id, currentAyah)
    }

    LaunchedEffect(playbackState.isPlaying, playbackState.surah, playbackState.ayah, playbackState.isBanglaSurahAudio) {
        if (isPlayingThisSurah && playbackState.ayah in 1..surah.count) {
            listState.scrollToItem(playbackState.ayah)
            onSaveLastRead(surah.id, playbackState.ayah)
        }
    }

    DisposableEffect(surah.id) {
        onDispose { onSaveLastRead(surah.id, currentAyah) }
    }

    val copiedMsg = stringResource(R.string.copied_toast)
    val shareChooserTitle = stringResource(R.string.share_label)
    val jumpInvalidMsg = stringResource(R.string.jump_invalid_toast)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = extraColors.headerFg
                        )
                        Text(
                            text = stringResource(R.string.back_label),
                            color = extraColors.headerFg,
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = surah.bn,
                        color = extraColors.headerFg,
                        fontFamily = banglaFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { showAppearanceSheet = true },
                        modifier = Modifier.testTag("reader_appearance_button")
                    ) {
                        Icon(Icons.Filled.TextFields, contentDescription = "ফন্ট ও থিম", tint = extraColors.headerFg)
                    }

                    IconButton(
                        onClick = {
                            if (isPlayingThisSurah) onStopPlayback()
                            else onPlayAyah(surah.id, currentAyah)
                        },
                        modifier = Modifier.testTag("reader_play_button")
                    ) {
                        Icon(
                            imageVector = if (isPlayingThisSurah) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(if (isPlayingThisSurah) R.string.stop_label else R.string.play_label),
                            tint = extraColors.headerAccent
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.testTag("reader_menu_button")
                        ) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options), tint = extraColors.headerFg)
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_jump_ayah)) },
                                onClick = {
                                    showMenu = false
                                    showJumpDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("অডিও ডাউনলোড ম্যানেজার") },
                                onClick = {
                                    showMenu = false
                                    onOpenAudioManager()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.settings_label)) },
                                onClick = {
                                    showMenu = false
                                    onOpenSettings()
                                }
                            )
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 10.dp,
                    end = 10.dp,
                    top = 6.dp,
                    bottom = if (isPlayingThisSurah) 112.dp else 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
                    .navigationBarsPadding()
                    .testTag("reader_list")
            ) {
                item(key = "header_${surah.id}") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = surah.ar,
                            color = extraColors.arabicAccent,
                            fontSize = 36.sp,
                            fontFamily = arabicFont,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${surah.bn} · ${surah.meaning} · ${QuranText.bnNum(surah.count)} ${stringResource(R.string.ayah_unit)}",
                            color = extraColors.subText,
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        if (surah.id != 1 && surah.id != 9) {
                            Spacer(modifier = Modifier.height(10.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = bismillah,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = preferences.arabicFontSize.sp,
                                    lineHeight = (preferences.arabicFontSize * 1.9f).sp,
                                    fontFamily = arabicFont,
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                        }
                    }
                }

                items(items = surah.ayahs, key = { it.num }) { ayah ->
                    val key = QuranText.bookmarkKey(ayah.surah, ayah.num)
                    val isPlayingThisAyah = isPlayingThisSurah && playbackState.ayah == ayah.num
                    val isBookmarked = key in preferences.bookmarks
                    val meta = preferences.bookmarkMeta[key]

                    AyahCard(
                        ayah = ayah,
                        preferences = preferences,
                        isPlaying = isPlayingThisAyah,
                        isBookmarked = isBookmarked,
                        bookmarkMeta = meta,
                        arabicFont = arabicFont,
                        banglaFont = banglaFont,
                        onPlay = {
                            if (isPlayingThisAyah) onStopPlayback()
                            else onPlayAyah(surah.id, ayah.num)
                        },
                        onTafsir = { tafsirAyah = ayah },
                        onBookmarkClick = {
                            if (!isBookmarked) onToggleBookmark(ayah.surah, ayah.num)
                            else editingBookmarkAyah = ayah
                        },
                        onBookmarkNote = { editingBookmarkAyah = ayah },
                        onCopy = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("ayah", QuranText.shareText(surah, ayah)))
                            onToast(copiedMsg)
                        },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND)
                                .setType("text/plain")
                                .putExtra(Intent.EXTRA_TEXT, QuranText.shareText(surah, ayah))
                            context.startActivity(Intent.createChooser(intent, shareChooserTitle))
                        }
                    )
                }

                item(key = "footer_${surah.id}") {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp)
                    ) {
                        if (surah.id > 1) {
                            TextButton(
                                onClick = { onOpenSurah(surah.id - 1, 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
                                Text(stringResource(R.string.prev_surah), color = MaterialTheme.colorScheme.onBackground, fontFamily = banglaFont, fontSize = 15.sp)
                            }
                        } else Spacer(modifier = Modifier.weight(1f))

                        if (surah.id < 114) {
                            TextButton(
                                onClick = { onOpenSurah(surah.id + 1, 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.next_surah), color = MaterialTheme.colorScheme.onBackground, fontFamily = banglaFont, fontSize = 15.sp)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
                            }
                        } else Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isPlayingThisSurah,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            MiniAudioBar(
                surahName = surah.bn,
                ayahNum = playbackState.ayah,
                repeatCount = preferences.repeatCount,
                playbackSpeed = preferences.playbackSpeed,
                sleepTimer = preferences.sleepTimer,
                sleepRemainingSeconds = playbackState.sleepRemainingSeconds,
                onPrev = { if (playbackState.ayah > 1) onPlayAyah(surah.id, playbackState.ayah - 1) },
                onStop = onStopPlayback,
                onNext = { if (playbackState.ayah < surah.count) onPlayAyah(surah.id, playbackState.ayah + 1) },
                onCycleRepeat = onCycleRepeat,
                onCycleSpeed = onCycleSpeed,
                onCycleSleep = {
                    val entries = SleepTimerOption.entries
                    val next = entries[(entries.indexOf(preferences.sleepTimer) + 1) % entries.size]
                    onSleepTimerChange(next)
                    onToast("স্লিপ টাইমার: ${next.labelBn}")
                }
            )
        }
    }

    tafsirAyah?.let { ayah ->
        TafsirBottomSheet(
            surah = surah,
            ayah = ayah,
            preferences = preferences,
            arabicFont = arabicFont,
            banglaFont = banglaFont,
            fetchTafsir = fetchTafsir,
            onDisplayModeChange = onTafsirDisplayModeChange,
            onDismiss = { tafsirAyah = null }
        )
    }

    if (showJumpDialog) {
        JumpAyahDialog(
            maxAyah = surah.count,
            onJump = { target ->
                showJumpDialog = false
                scope.launch {
                    listState.scrollToItem(target)
                    onSaveLastRead(surah.id, target)
                }
            },
            onInvalid = { onToast(jumpInvalidMsg) },
            onDismiss = { showJumpDialog = false }
        )
    }

    if (showAppearanceSheet) {
        QuickAppearanceSheet(
            preferences = preferences,
            arabicFont = arabicFont,
            onThemeChange = onThemeChange,
            onArabicFontChange = onArabicFontChange,
            onArabicSizeChange = onArabicSizeChange,
            onTextSizeChange = onTextSizeChange,
            onBanglaToggle = onBanglaToggle,
            onEnglishToggle = onEnglishToggle,
            onDismiss = { showAppearanceSheet = false }
        )
    }

    editingBookmarkAyah?.let { ayah ->
        val key = QuranText.bookmarkKey(ayah.surah, ayah.num)
        val existingMeta = preferences.bookmarkMeta[key] ?: BookmarkMeta()
        val isCurrentlyBookmarked = key in preferences.bookmarks
        BookmarkNoteDialog(
            title = "${surah.bn} ${QuranText.bnNum(ayah.surah)}:${QuranText.bnNum(ayah.num)}",
            initialMeta = existingMeta,
            isBookmarked = isCurrentlyBookmarked,
            onSave = { category, note ->
                onSaveBookmarkMeta(ayah.surah, ayah.num, category, note)
                editingBookmarkAyah = null
            },
            onRemove = {
                if (isCurrentlyBookmarked) onToggleBookmark(ayah.surah, ayah.num)
                editingBookmarkAyah = null
            },
            onDismiss = { editingBookmarkAyah = null }
        )
    }
}

@Composable
private fun MiniAudioBar(
    surahName: String,
    ayahNum: Int,
    repeatCount: Int,
    playbackSpeed: Float,
    sleepTimer: SleepTimerOption,
    sleepRemainingSeconds: Int,
    onPrev: () -> Unit,
    onStop: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleSleep: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = extraColors.headerBg,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        tonalElevation = 6.dp,
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "সূরা $surahName · আয়াত ${QuranText.bnNum(ayahNum)}",
                        color = extraColors.headerFg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("আরবি তেলাওয়াত", color = extraColors.headerAccent, fontSize = 11.sp)
                }
                IconButton(onClick = onPrev) { Icon(Icons.Filled.SkipPrevious, contentDescription = "আগের আয়াত", tint = extraColors.headerFg) }
                IconButton(onClick = onStop) { Icon(Icons.Filled.Stop, contentDescription = "থামান", tint = extraColors.headerAccent, modifier = Modifier.size(30.dp)) }
                IconButton(onClick = onNext) { Icon(Icons.Filled.SkipNext, contentDescription = "পরের আয়াত", tint = extraColors.headerFg) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                MiniControlPill(label = "রিপিট: ${QuranText.repeatLabel(repeatCount)}", onClick = onCycleRepeat)
                MiniControlPill(label = QuranText.speedLabel(playbackSpeed), onClick = onCycleSpeed)
                val sleepLabel = when {
                    sleepRemainingSeconds > 0 -> "${QuranText.bnNum((sleepRemainingSeconds + 59) / 60)} মি."
                    sleepTimer == SleepTimerOption.END_OF_SURAH -> "সূরা শেষে"
                    else -> "টাইমার"
                }
                MiniControlPill(label = sleepLabel, showTimerIcon = true, onClick = onCycleSleep)
            }
        }
    }
}

@Composable
private fun MiniControlPill(label: String, showTimerIcon: Boolean = false, onClick: () -> Unit) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = Color(0x2BFFFFFF),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
            if (showTimerIcon) {
                Icon(Icons.Filled.Timer, contentDescription = null, tint = extraColors.headerFg, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text = label, color = extraColors.headerFg, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun AyahCard(
    ayah: Ayah,
    preferences: UserPreferences,
    isPlaying: Boolean,
    isBookmarked: Boolean,
    bookmarkMeta: BookmarkMeta?,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onPlay: () -> Unit,
    onTafsir: () -> Unit,
    onBookmarkClick: () -> Unit,
    onBookmarkNote: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    val cardColor = if (isPlaying) extraColors.playingCardBg else MaterialTheme.colorScheme.surface
    val accent = extraColors.accent

    Surface(
        color = cardColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.surah}_${ayah.num}")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${QuranText.bnNum(ayah.surah)}:${QuranText.bnNum(ayah.num)}",
                    color = extraColors.subText,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                if (isPlaying) {
                    Surface(color = extraColors.badgeBg, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "তেলাওয়াত চলছে",
                            color = extraColors.badgeText,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (isBookmarked && bookmarkMeta != null && bookmarkMeta.category != "সাধারণ") {
                    Surface(color = extraColors.badgeBg, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = bookmarkMeta.category,
                            color = extraColors.badgeText,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ayah.ar,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = preferences.arabicFontSize.sp,
                    lineHeight = (preferences.arabicFontSize * 1.9f).sp,
                    fontFamily = arabicFont,
                    textAlign = TextAlign.Right,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (preferences.showBangla) {
                Text(
                    text = ayah.bn,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = banglaFont,
                    fontSize = preferences.textFontSize.sp,
                    lineHeight = (preferences.textFontSize * 1.55f).sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                )
            }

            if (preferences.showEnglish) {
                val enSize = (preferences.textFontSize - 2).coerceAtLeast(11)
                Text(
                    text = ayah.en,
                    color = extraColors.subText,
                    fontSize = enSize.sp,
                    lineHeight = (enSize * 1.45f).sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }

            if (!bookmarkMeta?.note.isNullOrEmpty()) {
                Surface(
                    color = extraColors.badgeBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clickable(onClick = onBookmarkNote)
                ) {
                    Text(
                        text = "নোট: ${bookmarkMeta?.note}",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = banglaFont,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                AyahIconAction(
                    icon = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    label = if (isPlaying) "থামান" else "শুনুন",
                    color = accent,
                    onClick = onPlay,
                    testTag = "play_ayah_${ayah.num}",
                    modifier = Modifier.weight(1f)
                )
                AyahIconAction(
                    icon = Icons.Filled.MenuBook,
                    label = "তাফসীর",
                    color = accent,
                    onClick = onTafsir,
                    testTag = "tafsir_ayah_${ayah.num}",
                    modifier = Modifier.weight(1f)
                )
                AyahIconAction(
                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    label = "বুক",
                    color = accent,
                    onClick = onBookmarkClick,
                    testTag = "bookmark_ayah_${ayah.num}",
                    modifier = Modifier.weight(0.85f)
                )
                AyahIconAction(
                    icon = Icons.Filled.ContentCopy,
                    label = "কপি",
                    color = accent,
                    onClick = onCopy,
                    testTag = "copy_ayah_${ayah.num}",
                    modifier = Modifier.weight(0.75f)
                )
                AyahIconAction(
                    icon = Icons.Filled.Share,
                    label = "শেয়ার",
                    color = accent,
                    onClick = onShare,
                    testTag = "share_ayah_${ayah.num}",
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun AyahIconAction(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
        Text(text = label, color = color, fontSize = 10.sp, maxLines = 1)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
