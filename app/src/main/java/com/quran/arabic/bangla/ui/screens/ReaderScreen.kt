package com.quran.arabic.bangla.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.outlined.Palette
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.SleepTimerOption
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.TafsirDisplayMode
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.NuzulSectionResult
import com.quran.arabic.bangla.ui.components.BookmarkNoteDialog
import com.quran.arabic.bangla.ui.components.JumpAyahDialog
import com.quran.arabic.bangla.ui.components.MiniAudioBar
import com.quran.arabic.bangla.ui.components.QuickAppearanceSheet
import com.quran.arabic.bangla.ui.components.ShaneNuzulSheet
import com.quran.arabic.bangla.ui.components.ShareCardDialog
import com.quran.arabic.bangla.ui.components.SurahBannerCard
import com.quran.arabic.bangla.ui.components.TafsirBottomSheet
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.text.AnnotatedString
import com.quran.arabic.bangla.data.tajweed.TajweedPreferences
import com.quran.arabic.bangla.data.tajweed.TajweedRepositoryHolder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
    surah: Surah,
    bismillah: String,
    initialAyah: Int,
    preferences: UserPreferences,
    playbackState: PlaybackState,
    isBanglaAudioDownloaded: Boolean,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    fetchTafsir: suspend (slug: String, surahId: Int, ayahNum: Int) -> String?,
    loadLocalShaneNuzul: suspend () -> List<NuzulSectionResult>,
    onBack: () -> Unit,
    onOpenSurah: (surahId: Int, ayah: Int) -> Unit,
    onPlayAyah: (surahId: Int, ayahNum: Int, singleOnlyOverride: Boolean?) -> Unit,
    onPlayBanglaSurah: (surahId: Int) -> Unit,
    onTogglePause: () -> Unit,
    onSeek: (Int) -> Unit,
    onStopPlayback: () -> Unit,
    onToggleSingleAyah: () -> Unit,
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
    onOpenTajweed: () -> Unit = {},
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
    var showShaneNuzulSheet by remember { mutableStateOf(false) }
    var editingBookmarkAyah by remember { mutableStateOf<Ayah?>(null) }
    var tafsirAyah by remember { mutableStateOf<Ayah?>(null) }
    var shareCardAyah by remember { mutableStateOf<Ayah?>(null) }
    var focusMode by remember { mutableStateOf(false) }
    var fullScreenMode by remember { mutableStateOf(false) }
    var autoScrollActive by remember { mutableStateOf(false) }
    var autoScrollSpeed by remember { mutableFloatStateOf(1.2f) }

    // Opt-in Tajweed overlay (defaults to OFF; never modifies bundled quran.tsv)
    val tajweedRepo = remember(context) { TajweedRepositoryHolder.get(context) }
    LaunchedEffect(context) { TajweedPreferences.init(context) }
    val tajweedEnabled by TajweedPreferences.enabledFlow.collectAsStateWithLifecycle()
    val tajweedDbVersion by tajweedRepo.dbVersion.collectAsStateWithLifecycle()
    var tajweedSurahMap by remember(surah.id) { mutableStateOf<Map<Int, AnnotatedString>>(emptyMap()) }
    LaunchedEffect(surah.id, tajweedEnabled, tajweedDbVersion, preferences.themeMode.isDark) {
        tajweedSurahMap = if (tajweedEnabled) {
            tajweedRepo.loadSurahAnnotated(surah.id, preferences.themeMode.isDark)
        } else {
            emptyMap()
        }
    }

    LaunchedEffect(autoScrollActive, autoScrollSpeed) {
        while (autoScrollActive) {
            listState.scrollBy(autoScrollSpeed)
            delay(24L)
        }
    }

    val isPlayingArabicThisSurah =
        playbackState.isPlaying && !playbackState.isBanglaSurahAudio && playbackState.surah == surah.id
    val isPlayingBanglaThisSurah =
        playbackState.isPlaying && playbackState.isBanglaSurahAudio && playbackState.surah == surah.id
    val showMiniBar = isPlayingArabicThisSurah || isPlayingBanglaThisSurah

    val currentAyah by remember(surah.id, surah.count) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            val adjusted = if (firstIdx == 0 && offset > 120) 1 else firstIdx
            adjusted.coerceIn(1, surah.count)
        }
    }

    DisposableEffect(showMiniBar, preferences.keepScreenOn) {
        val window = context.findActivity()?.window
        if (showMiniBar || preferences.keepScreenOn) {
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

    // Smooth animated auto-scroll when playback advances from one ayah to the next
    LaunchedEffect(playbackState.isPlaying, playbackState.surah, playbackState.ayah, playbackState.isBanglaSurahAudio) {
        if (isPlayingArabicThisSurah && playbackState.ayah in 1..surah.count) {
            listState.animateScrollToItem(index = playbackState.ayah)
            onSaveLastRead(surah.id, playbackState.ayah)
        }
    }

    DisposableEffect(surah.id) {
        onDispose { onSaveLastRead(surah.id, currentAyah) }
    }

    val copiedMsg = stringResource(R.string.copied_toast)
    val shareChooserTitle = stringResource(R.string.share_label)
    val jumpInvalidMsg = stringResource(R.string.jump_invalid_toast)

    val swipeModifier = if (preferences.swipeToChangeSurah) {
        Modifier.pointerInput(surah.id) {
            var totalDrag = 0f
            detectHorizontalDragGestures(
                onDragStart = { totalDrag = 0f },
                onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
                onDragEnd = {
                    when {
                        totalDrag <= -180f && surah.id < 114 -> onOpenSurah(surah.id + 1, 1)
                        totalDrag >= 180f && surah.id > 1 -> onOpenSurah(surah.id - 1, 1)
                    }
                    totalDrag = 0f
                }
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .then(swipeModifier)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(visible = !fullScreenMode) {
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
                        onClick = {
                            val next = !tajweedEnabled
                            TajweedPreferences.setEnabled(context, next)
                            onToast(if (next) "তাজবিদ রং চালু হয়েছে" else "তাজবিদ রং বন্ধ হয়েছে")
                        },
                        modifier = Modifier.testTag("reader_tajweed_toggle")
                    ) {
                        Icon(
                            imageVector = if (tajweedEnabled) Icons.Filled.Palette else Icons.Outlined.Palette,
                            contentDescription = if (tajweedEnabled) "তাজবিদ রং বন্ধ করুন" else "তাজবিদ রং চালু করুন",
                            tint = if (tajweedEnabled) extraColors.headerAccent else extraColors.headerFg
                        )
                    }

                    IconButton(
                        onClick = { showAppearanceSheet = true },
                        modifier = Modifier.testTag("reader_appearance_button")
                    ) {
                        Icon(Icons.Filled.TextFields, contentDescription = "ফন্ট ও থিম", tint = extraColors.headerFg)
                    }

                    IconButton(
                        onClick = {
                            if (showMiniBar) onStopPlayback()
                            else onPlayAyah(surah.id, currentAyah, false)
                        },
                        modifier = Modifier.testTag("reader_play_button")
                    ) {
                        Icon(
                            imageVector = if (showMiniBar) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(if (showMiniBar) R.string.stop_label else R.string.play_label),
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
                                text = { Text("শানে নুযূল ও প্রেক্ষাপট") },
                                onClick = {
                                    showMenu = false
                                    showShaneNuzulSheet = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isPlayingBanglaThisSurah) "বাংলা অডিও বন্ধ করুন" else "বাংলা অনুবাদ অডিও শুনুন") },
                                onClick = {
                                    showMenu = false
                                    if (isPlayingBanglaThisSurah) onStopPlayback()
                                    else onPlayBanglaSurah(surah.id)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (focusMode) "সাধারণ রিডিং মোড" else "ফোকাস/মুসহাফ মোড (শুধু আরবি)") },
                                onClick = {
                                    showMenu = false
                                    focusMode = !focusMode
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (autoScrollActive) "অটো-স্ক্রল বন্ধ করুন" else "অটো-স্ক্রল চালু করুন") },
                                onClick = {
                                    showMenu = false
                                    autoScrollActive = !autoScrollActive
                                }
                            )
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
                                text = { Text("তাজবিদ রং ও QUL সেটিংস") },
                                onClick = {
                                    showMenu = false
                                    onOpenTajweed()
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
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 10.dp,
                    end = 10.dp,
                    top = 10.dp,
                    bottom = if (showMiniBar) 144.dp else 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
                    .navigationBarsPadding()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                fullScreenMode = !fullScreenMode
                                onToast(if (fullScreenMode) "ফুল-স্ক্রিন চালু (আবার ডাবল-ট্যাপে ফিরুন)" else "সাধারণ ভিউ")
                            }
                        )
                    }
                    .testTag("reader_list")
            ) {
                item(key = "header_${surah.id}") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SurahBannerCard(
                            surah = surah,
                            arabicFont = arabicFont,
                            banglaFont = banglaFont,
                            isPlayingArabic = isPlayingArabicThisSurah,
                            isPlayingBangla = isPlayingBanglaThisSurah,
                            isBanglaDownloaded = isBanglaAudioDownloaded,
                            onBannerClick = { showShaneNuzulSheet = true },
                            onPlayArabic = {
                                if (isPlayingArabicThisSurah) onStopPlayback()
                                else onPlayAyah(surah.id, currentAyah, false)
                            },
                            onPlayBangla = {
                                if (isPlayingBanglaThisSurah) onStopPlayback()
                                else onPlayBanglaSurah(surah.id)
                            }
                        )

                        if (surah.id != 1 && surah.id != 9) {
                            Spacer(modifier = Modifier.height(12.dp))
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
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }

                items(items = surah.ayahs, key = { it.num }) { ayah ->
                    val key = QuranText.bookmarkKey(ayah.surah, ayah.num)
                    val isPlayingThisAyah = isPlayingArabicThisSurah && playbackState.ayah == ayah.num
                    val isBookmarked = key in preferences.bookmarks
                    val meta = preferences.bookmarkMeta[key]

                    AyahCard(
                        ayah = ayah,
                        tajweedText = if (tajweedEnabled) tajweedSurahMap[ayah.num] else null,
                        preferences = preferences,
                        focusMode = focusMode,
                        isPlaying = isPlayingThisAyah,
                        isPaused = isPlayingThisAyah && playbackState.isPaused,
                        isBookmarked = isBookmarked,
                        bookmarkMeta = meta,
                        arabicFont = arabicFont,
                        banglaFont = banglaFont,
                        onPlay = {
                            if (isPlayingThisAyah) onStopPlayback()
                            else onPlayAyah(surah.id, ayah.num, null)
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
                        onShare = { shareCardAyah = ayah }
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
            visible = showMiniBar,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(280)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(220)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            MiniAudioBar(
                surahName = surah.bn,
                playbackState = playbackState,
                repeatCount = preferences.repeatCount,
                playbackSpeed = preferences.playbackSpeed,
                singleAyahMode = preferences.singleAyahMode,
                sleepTimer = preferences.sleepTimer,
                banglaFont = banglaFont,
                onTogglePause = onTogglePause,
                onSeek = onSeek,
                onPrev = {
                    if (playbackState.ayah > 1) onPlayAyah(surah.id, playbackState.ayah - 1, null)
                },
                onStop = onStopPlayback,
                onNext = {
                    if (playbackState.ayah < surah.count) onPlayAyah(surah.id, playbackState.ayah + 1, null)
                },
                onToggleSingleAyah = onToggleSingleAyah,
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

        // Floating Auto-Scroll Control Pill
        AnimatedVisibility(
            visible = autoScrollActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showMiniBar) 132.dp else 18.dp, start = 16.dp, end = 16.dp)
                .navigationBarsPadding()
        ) {
            Surface(
                color = extraColors.headerBg,
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 6.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("অটো-স্ক্রল", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 12.sp)
                    androidx.compose.material3.TextButton(
                        onClick = { autoScrollSpeed = (autoScrollSpeed - 0.5f).coerceAtLeast(0.5f) }
                    ) { Text("−", color = extraColors.headerAccent, fontSize = 18.sp) }
                    Text(
                        text = "${String.format(java.util.Locale.US, "%.1f", autoScrollSpeed)}x",
                        color = extraColors.headerAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    androidx.compose.material3.TextButton(
                        onClick = { autoScrollSpeed = (autoScrollSpeed + 0.5f).coerceAtMost(4.0f) }
                    ) { Text("+", color = extraColors.headerAccent, fontSize = 18.sp) }
                    androidx.compose.material3.TextButton(
                        onClick = { autoScrollActive = false }
                    ) { Text("বন্ধ", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 12.sp) }
                }
            }
        }
    }

    shareCardAyah?.let { ayah ->
        ShareCardDialog(
            surah = surah,
            ayah = ayah,
            useBanglaDigits = preferences.useBanglaDigits,
            banglaFont = banglaFont,
            onShareTextOnly = {
                val intent = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, QuranText.shareText(surah, ayah))
                context.startActivity(Intent.createChooser(intent, shareChooserTitle))
            },
            onToast = onToast,
            onDismiss = { shareCardAyah = null }
        )
    }

    if (showShaneNuzulSheet) {
        ShaneNuzulSheet(
            surah = surah,
            arabicFont = arabicFont,
            banglaFont = banglaFont,
            loadLocalShaneNuzul = loadLocalShaneNuzul,
            onOpenSettings = onOpenSettings,
            onDismiss = { showShaneNuzulSheet = false }
        )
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
                    listState.animateScrollToItem(target)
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
private fun AyahCard(
    ayah: Ayah,
    tajweedText: AnnotatedString? = null,
    preferences: UserPreferences,
    isPlaying: Boolean,
    isPaused: Boolean,
    isBookmarked: Boolean,
    bookmarkMeta: BookmarkMeta?,
    focusMode: Boolean = false,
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
    val accent = extraColors.accent
    val isSajdah = IslamicData.isSajdahAyah(ayah.surah, ayah.num)

    // Smooth animated highlight transition when playback advances from one ayah to the next
    val animatedCardColor by animateColorAsState(
        targetValue = if (isPlaying) extraColors.playingCardBg else MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "ayahCardColor"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isPlaying) accent.copy(alpha = 0.7f) else Color.Transparent,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "ayahBorderColor"
    )

    Surface(
        color = animatedCardColor,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = if (isPlaying) 3.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isPlaying) 1.5.dp else 0.dp,
                color = animatedBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("ayah_card_${ayah.surah}_${ayah.num}")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = if (focusMode) 12.dp else 2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${QuranText.formatNum(ayah.surah, preferences.useBanglaDigits)}:${QuranText.formatNum(ayah.num, preferences.useBanglaDigits)}",
                    color = if (isPlaying) accent else extraColors.subText,
                    fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                if (isSajdah) {
                    Surface(
                        color = extraColors.arabicAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            text = "۩ সিজদা",
                            color = extraColors.arabicAccent,
                            fontFamily = banglaFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                AnimatedVisibility(
                    visible = isPlaying,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(250))
                ) {
                    Surface(color = accent, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = if (isPaused) "বিরতি" else "তেলাওয়াত চলছে",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontFamily = banglaFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (!isPlaying && isBookmarked && bookmarkMeta != null && bookmarkMeta.category != "সাধারণ") {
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
                if (tajweedText != null) {
                    Text(
                        text = tajweedText,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = preferences.arabicFontSize.sp,
                        lineHeight = (preferences.arabicFontSize * 1.9f).sp,
                        fontFamily = arabicFont,
                        textAlign = TextAlign.Right,
                        style = TextStyle(textDirection = TextDirection.Rtl),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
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
            }

            if (!focusMode && preferences.showBangla) {
                Text(
                    text = ayah.bn,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = banglaFont,
                    fontSize = preferences.textFontSize.sp,
                    lineHeight = (preferences.textFontSize * 1.55f).sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                )
            }

            if (!focusMode && preferences.showEnglish) {
                val enSize = (preferences.textFontSize - 2).coerceAtLeast(11)
                Text(
                    text = ayah.en,
                    color = extraColors.subText,
                    fontSize = enSize.sp,
                    lineHeight = (enSize * 1.45f).sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }

            if (!focusMode && !bookmarkMeta?.note.isNullOrEmpty()) {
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

            if (!focusMode) {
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
                        label = "কার্ড",
                        color = accent,
                        onClick = onShare,
                        testTag = "share_ayah_${ayah.num}",
                        modifier = Modifier.weight(0.85f)
                    )
                }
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
