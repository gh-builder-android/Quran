package com.quran.arabic.bangla

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.drawable.ColorDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quran.arabic.bangla.data.AudioTrack
import com.quran.arabic.bangla.data.SleepTimerOption
import com.quran.arabic.bangla.ui.DataLoadState
import com.quran.arabic.bangla.ui.QuranViewModel
import com.quran.arabic.bangla.ui.components.MiniAudioBar
import com.quran.arabic.bangla.notifications.BackgroundWorkScheduler
import com.quran.arabic.bangla.notifications.InboxNotification
import com.quran.arabic.bangla.notifications.NotificationHelper
import com.quran.arabic.bangla.notifications.NotificationStoreHolder
import com.quran.arabic.bangla.notifications.NotificationType
import com.quran.arabic.bangla.notifications.PrayerAlertScheduler
import com.quran.arabic.bangla.analytics.ActiveUserTracker
import com.quran.arabic.bangla.notifications.QuranMessagingService
import com.quran.arabic.bangla.notifications.ThursdayBannerScheduler
import com.quran.arabic.bangla.data.QuranFeaturesStore
import com.quran.arabic.bangla.ui.screens.AudioManagerScreen
import com.quran.arabic.bangla.ui.screens.BookmarksScreen
import com.quran.arabic.bangla.ui.screens.DailyAmalScreen
import com.quran.arabic.bangla.ui.screens.DonationScreen
import com.quran.arabic.bangla.ui.screens.HifzMemorizationScreen
import com.quran.arabic.bangla.ui.screens.HijriCalendarScreen
import com.quran.arabic.bangla.ui.screens.HomeScreen
import com.quran.arabic.bangla.ui.screens.JummaChecklistScreen
import com.quran.arabic.bangla.ui.screens.KhatamTrackerScreen
import com.quran.arabic.bangla.ui.screens.MasnoonDuasScreen
import com.quran.arabic.bangla.ui.screens.MonthlyPrayerCalendarScreen
import com.quran.arabic.bangla.ui.screens.NotificationsScreen
import com.quran.arabic.bangla.ui.screens.PrayerQiblaScreen
import com.quran.arabic.bangla.ui.screens.PrayerWidgetConfigScreen
import com.quran.arabic.bangla.ui.screens.RabbanaDuasScreen
import com.quran.arabic.bangla.ui.screens.RamadanScreen
import com.quran.arabic.bangla.ui.screens.ReaderScreen
import com.quran.arabic.bangla.ui.screens.ReadingHistoryScreen
import com.quran.arabic.bangla.ui.screens.ReadingInsightsScreen
import com.quran.arabic.bangla.ui.screens.RemindersScreen
import com.quran.arabic.bangla.ui.screens.SajdahListScreen
import com.quran.arabic.bangla.ui.screens.SettingsScreen
import com.quran.arabic.bangla.ui.screens.SetupWizardScreen
import com.quran.arabic.bangla.ui.screens.SourcesScreen
import com.quran.arabic.bangla.ui.screens.TafsirLibraryScreen
import com.quran.arabic.bangla.ui.screens.TajweedSettingsScreen
import com.quran.arabic.bangla.ui.screens.TasbihScreen
import com.quran.arabic.bangla.ui.screens.ToolsHubScreen
import com.quran.arabic.bangla.ui.screens.TopicQuranScreen
import com.quran.arabic.bangla.ui.screens.VideoPlayerScreen
import com.quran.arabic.bangla.ui.screens.WidgetConfigScreen
import com.quran.arabic.bangla.ui.screens.ZakatCalculatorScreen
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.ui.theme.QuranTheme
import com.quran.arabic.bangla.ui.theme.paletteFor
import com.quran.arabic.bangla.ui.theme.rememberArabicFontFamily
import com.quran.arabic.bangla.ui.theme.rememberBanglaFontFamily
import com.quran.arabic.bangla.widget.PrayerWidgetConfigStore
import com.quran.arabic.bangla.widget.WidgetConfigStore

private const val ROUTE_HOME = "home"
private const val ROUTE_TAFSIR = "tafsir"
private const val ROUTE_AUDIO = "audio"
private const val ROUTE_BOOKMARKS = "bookmarks"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_READER = "reader/{surahId}/{ayah}"
private const val ROUTE_AUDIO_PUSH = "audio_push"
private const val ROUTE_REMINDERS = "reminders"
private const val ROUTE_SOURCES = "sources"
private const val ROUTE_TOOLS = "tools"
private const val ROUTE_PRAYER_QIBLA = "prayer_qibla"
private const val ROUTE_KHATAM = "khatam"
private const val ROUTE_TASBIH = "tasbih"
private const val ROUTE_DUAS = "duas"
private const val ROUTE_SAJDAH = "sajdah"
private const val ROUTE_HIJRI = "hijri"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_WIDGET_CONFIG = "widget_config"
private const val ROUTE_PRAYER_WIDGET_CONFIG = "prayer_widget_config"
private const val ROUTE_NOTIFICATIONS = "notifications"
private const val ROUTE_DONATION = "donation"
private const val ROUTE_RAMADAN = "ramadan"
private const val ROUTE_DAILY_AMAL = "daily_amal"
private const val ROUTE_MONTHLY_CALENDAR = "monthly_calendar"
private const val ROUTE_VIDEO_PLAYER = "video/{notifId}"
private const val ROUTE_HIFZ = "hifz"
private const val ROUTE_MASNOON_DUAS = "masnoon_duas"
private const val ROUTE_TOPICS = "topics"
private const val ROUTE_ZAKAT = "zakat"
private const val ROUTE_INSIGHTS = "insights"
private const val ROUTE_JUMMA = "jumma"
private const val ROUTE_TAJWEED = "tajweed"

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavTabs = listOf(
    BottomNavTab(ROUTE_HOME, "কুরআন", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    BottomNavTab(ROUTE_TAFSIR, "তাফসীর", Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks),
    BottomNavTab(ROUTE_AUDIO, "অডিও", Icons.Filled.Headphones, Icons.Outlined.Headphones),
    BottomNavTab(ROUTE_BOOKMARKS, "বুকমার্ক", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    BottomNavTab(ROUTE_SETTINGS, "সেটিংস", Icons.Filled.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    private val pendingOpenSurahId = mutableIntStateOf(0)
    private val pendingOpenAyahNum = mutableIntStateOf(1)
    private val pendingOpenRoute = mutableStateOf<String?>(null)
    private val pendingOpenVideoId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannels(this)
        QuranMessagingService.subscribeDefaultTopic()
        ActiveUserTracker.pingIfNeeded(this)
        ThursdayBannerScheduler.scheduleNext(this)
        ThursdayBannerScheduler.checkCatchUpIfThursday(this)
        BackgroundWorkScheduler.scheduleAppUpdateCheck(this)
        PrayerAlertScheduler.scheduleNext(this)
        enableEdgeToEdge()
        consumeOpenSurahExtra(intent)
        setContent {
            val openSurahId by pendingOpenSurahId
            val openAyahNum by pendingOpenAyahNum
            val openRoute by pendingOpenRoute
            val openVideoId by pendingOpenVideoId
            QuranApp(
                pendingOpenSurahId = openSurahId,
                pendingOpenAyahNum = openAyahNum,
                pendingOpenRoute = openRoute,
                pendingOpenVideoId = openVideoId,
                onOpenSurahConsumed = {
                    pendingOpenSurahId.intValue = 0
                    pendingOpenAyahNum.intValue = 1
                },
                onOpenRouteConsumed = {
                    pendingOpenRoute.value = null
                },
                onOpenVideoConsumed = {
                    pendingOpenVideoId.value = null
                },
                onStatusBarColorChanged = { headerColorArgb, bgColorArgb ->
                    window.setBackgroundDrawable(ColorDrawable(bgColorArgb))
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(headerColorArgb),
                        navigationBarStyle = SystemBarStyle.auto(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeOpenSurahExtra(intent)
    }

    private fun consumeOpenSurahExtra(intent: Intent?) {
        if (intent == null) return

        // Defensive fallback: if an FCM message with a `notification` block was tapped
        // from the system tray (e.g., sent directly from Firebase Console), save its data
        // extras into the in-app Notification Panel before clearing them.
        val fcmTitle = intent.getStringExtra("title")?.trim()
        val fcmBody = intent.getStringExtra("body")?.trim()
        val fcmTypeRaw = intent.getStringExtra("type")
        val fcmMsgId = intent.getStringExtra("id")?.takeIf { it.isNotBlank() }
            ?: intent.getStringExtra("google.message_id")?.takeIf { it.isNotBlank() }
        val fcmVideoUrl = intent.getStringExtra("video_url")?.takeIf { it.isNotBlank() }
        val fcmVideoPortrait = intent.getStringExtra("video_is_portrait")?.equals("true", ignoreCase = true) == true
        val hasFcmPayload = !fcmTitle.isNullOrBlank() &&
            (!fcmBody.isNullOrBlank() || !fcmVideoUrl.isNullOrBlank() || intent.hasExtra("google.message_id"))
        if (hasFcmPayload) {
            val type = if (!fcmVideoUrl.isNullOrBlank()) NotificationType.VIDEO else NotificationType.fromId(fcmTypeRaw)
            val openSurah = intent.getStringExtra("open_surah")?.toIntOrNull()
                ?: intent.getIntExtra("open_surah", 0)
            val openAyah = intent.getStringExtra("open_ayah")?.toIntOrNull()
                ?: intent.getIntExtra("open_ayah", 0)
            val sentAt = intent.getStringExtra("sent_at")?.toLongOrNull()
                ?: System.currentTimeMillis()
            val notifId = fcmMsgId ?: "fcm_tap_$sentAt"
            NotificationStoreHolder.get(applicationContext).add(
                InboxNotification(
                    id = notifId,
                    type = type,
                    title = fcmTitle!!,
                    bodyMarkdown = fcmBody.orEmpty(),
                    imageUrl = intent.getStringExtra("image_url")?.takeIf { it.isNotBlank() },
                    linkUrl = if (fcmVideoUrl != null) null else intent.getStringExtra("link_url")?.takeIf { it.isNotBlank() },
                    videoUrl = fcmVideoUrl,
                    videoIsPortrait = fcmVideoPortrait,
                    openSurah = openSurah,
                    openAyah = openAyah,
                    timestampMs = sentAt
                )
            )
            if (!fcmVideoUrl.isNullOrBlank()) {
                pendingOpenVideoId.value = notifId
            } else if (openSurah in 1..114) {
                pendingOpenSurahId.intValue = openSurah
                pendingOpenAyahNum.intValue = openAyah.coerceAtLeast(1)
            } else if (intent.getStringExtra("open_route").isNullOrBlank()) {
                pendingOpenRoute.value = if (type == NotificationType.APP_UPDATE) ROUTE_SETTINGS else ROUTE_NOTIFICATIONS
            }
            listOf(
                "title", "body", "type", "id", "image_url", "link_url", "video_url", "video_is_portrait",
                "open_surah", "open_ayah", "sent_at", "google.message_id"
            ).forEach { intent.removeExtra(it) }
        }

        val videoId = intent.getStringExtra("open_video_id")?.takeIf { it.isNotBlank() }
        if (videoId != null) {
            pendingOpenVideoId.value = videoId
            intent.removeExtra("open_video_id")
        }

        val surahId = intent.getIntExtra("open_surah_id", 0)
        if (surahId in 1..114) {
            pendingOpenSurahId.intValue = surahId
            pendingOpenAyahNum.intValue = intent.getIntExtra("open_ayah_num", 1).coerceAtLeast(1)
            intent.removeExtra("open_surah_id")
            intent.removeExtra("open_ayah_num")
        }
        val route = intent.getStringExtra("open_route")
        if (!route.isNullOrBlank()) {
            pendingOpenRoute.value = route
            intent.removeExtra("open_route")
        }
    }
}

@Composable
private fun QuranApp(
    pendingOpenSurahId: Int,
    pendingOpenAyahNum: Int,
    pendingOpenRoute: String?,
    pendingOpenVideoId: String?,
    onOpenSurahConsumed: () -> Unit,
    onOpenRouteConsumed: () -> Unit,
    onOpenVideoConsumed: () -> Unit,
    onStatusBarColorChanged: (headerColorArgb: Int, bgColorArgb: Int) -> Unit,
    viewModel: QuranViewModel = viewModel()
) {
    val context = LocalContext.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val bookmarkFilter by viewModel.bookmarkFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchSummary by viewModel.searchSummary.collectAsStateWithLifecycle()
    val tafsirSearchQuery by viewModel.tafsirSearchQuery.collectAsStateWithLifecycle()
    val tafsirSearchResults by viewModel.tafsirSearchResults.collectAsStateWithLifecycle()
    val tafsirSearching by viewModel.tafsirSearching.collectAsStateWithLifecycle()
    val reciterSizes by viewModel.reciterSizes.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
    val tafsirDownloadState by viewModel.tafsirDownloadState.collectAsStateWithLifecycle()
    val arabicDownloadedCounts by viewModel.arabicDownloadedCounts.collectAsStateWithLifecycle()
    val banglaDownloadedSurahs by viewModel.banglaDownloadedSurahs.collectAsStateWithLifecycle()
    val banglaCatalog by viewModel.banglaCatalog.collectAsStateWithLifecycle()
    val banglaCatalogLoading by viewModel.banglaCatalogLoading.collectAsStateWithLifecycle()
    val tafsirDownloadedCounts by viewModel.tafsirDownloadedCounts.collectAsStateWithLifecycle()
    val totalAudioBytes by viewModel.totalAudioBytes.collectAsStateWithLifecycle()
    val totalTafsirBytes by viewModel.totalTafsirBytes.collectAsStateWithLifecycle()
    val licensesText by viewModel.licensesText.collectAsStateWithLifecycle()

    val arabicFont = rememberArabicFontFamily(preferences.arabicFont)
    val banglaFont = rememberBanglaFontFamily()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> /* Playback works even if notification permission is denied */ }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(Unit) {
        ensureNotificationPermission()
    }

    LaunchedEffect(preferences.themeMode) {
        val pal = paletteFor(preferences.themeMode)
        onStatusBarColorChanged(
            pal.extra.headerBg.toArgb(),
            pal.colorScheme.background.toArgb()
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    // Keep weekly reading insights synced whenever Khatam stats change
    val featuresStore = remember(context) { QuranFeaturesStore(context) }
    LaunchedEffect(preferences.khatamTodayAyahs, preferences.khatamStreakDays) {
        featuresStore.syncTodayAyahCount(preferences.khatamTodayAyahs, preferences.khatamStreakDays)
    }

    QuranTheme(themeMode = preferences.themeMode) {
        when (val state = loadState) {
            is DataLoadState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.loading_message),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 22.sp,
                        lineHeight = 38.sp,
                        fontFamily = arabicFont,
                        textAlign = TextAlign.Center
                    )
                }
            }

            is DataLoadState.Error -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp)
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            is DataLoadState.Ready -> {
                if (!preferences.setupCompleted) {
                    SetupWizardScreen(
                        preferences = preferences,
                        arabicFont = arabicFont,
                        banglaFont = banglaFont,
                        downloadState = downloadState,
                        tafsirDownloadState = tafsirDownloadState,
                        tafsirDownloadedCounts = tafsirDownloadedCounts,
                        arabicDownloadedCounts = arabicDownloadedCounts,
                        banglaDownloadedSurahs = banglaDownloadedSurahs,
                        onThemeChange = viewModel::setThemeMode,
                        onArabicFontChange = viewModel::setArabicFont,
                        onPrimaryTafsirChange = viewModel::setPrimaryTafsir,
                        onReciterChange = viewModel::setReciterId,
                        onDownloadTafsir = viewModel::downloadTafsirEdition,
                        onCancelTafsirDownload = viewModel::cancelTafsirDownload,
                        onDownloadStarterArabic = viewModel::downloadStarterArabicPack,
                        onDownloadAllArabic = { viewModel.downloadAllQuranAudio(AudioTrack.ARABIC) },
                        onDownloadBanglaFatiha = { viewModel.downloadSurahAudio(AudioTrack.BANGLA, 1) },
                        onCancelAudioDownload = viewModel::cancelDownload,
                        onFinishSetup = viewModel::completeSetup
                    )
                } else {
                    val navController = rememberNavController()
                    val backStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = backStackEntry?.destination?.route
                    val showBottomBar = currentRoute in bottomNavTabs.map { it.route }
                    val bismillah = remember(state.surahs) { state.surahs[0].ayahs[0].ar }
                    val extraColors = LocalQuranColors.current

                    LaunchedEffect(pendingOpenSurahId, pendingOpenAyahNum) {
                        if (pendingOpenSurahId in 1..state.surahs.size) {
                            val maxAyah = state.surahs[pendingOpenSurahId - 1].count
                            val targetAyah = pendingOpenAyahNum.coerceIn(1, maxAyah)
                            navController.navigate("reader/$pendingOpenSurahId/$targetAyah") {
                                launchSingleTop = true
                            }
                            onOpenSurahConsumed()
                        }
                    }

                    LaunchedEffect(pendingOpenRoute) {
                        val target = pendingOpenRoute
                        val allowed = setOf(
                            ROUTE_PRAYER_QIBLA,
                            ROUTE_PRAYER_WIDGET_CONFIG,
                            ROUTE_NOTIFICATIONS,
                            ROUTE_DONATION,
                            ROUTE_SETTINGS,
                            ROUTE_RAMADAN,
                            ROUTE_DAILY_AMAL,
                            ROUTE_MONTHLY_CALENDAR
                        )
                        if (target != null && target in allowed) {
                            navController.navigate(target) { launchSingleTop = true }
                            if (target == ROUTE_SETTINGS) {
                                viewModel.checkForUpdates()
                            }
                            onOpenRouteConsumed()
                        }
                    }

                    LaunchedEffect(pendingOpenVideoId) {
                        val vidId = pendingOpenVideoId
                        if (!vidId.isNullOrBlank()) {
                            val encoded = android.net.Uri.encode(vidId)
                            navController.navigate("video/$encoded") { launchSingleTop = true }
                            onOpenVideoConsumed()
                        }
                    }

                    val bgColor = MaterialTheme.colorScheme.background
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(bgColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(bgColor)
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME,
                                modifier = Modifier.background(bgColor),
                                enterTransition = {
                                    fadeIn(animationSpec = tween(200)) +
                                        slideInHorizontally(animationSpec = tween(220)) { (it * 0.06f).toInt() }
                                },
                                exitTransition = {
                                    fadeOut(animationSpec = tween(160))
                                },
                                popEnterTransition = {
                                    fadeIn(animationSpec = tween(180)) +
                                        slideInHorizontally(animationSpec = tween(200)) { -(it * 0.05f).toInt() }
                                },
                                popExitTransition = {
                                    fadeOut(animationSpec = tween(160)) +
                                        slideOutHorizontally(animationSpec = tween(200)) { (it * 0.06f).toInt() }
                                }
                            ) {
                                composable(ROUTE_HOME) {
                                    val displayedRows = remember(state.surahs, selectedTab, searchQuery, searchSummary) {
                                        if (searchQuery.trim().isNotEmpty()) searchSummary.rows
                                        else viewModel.buildHomeRows(state.surahs, selectedTab)
                                    }
                                    HomeScreen(
                                        surahs = state.surahs,
                                        preferences = preferences,
                                        selectedTab = selectedTab,
                                        searchQuery = searchQuery,
                                        searchSummary = searchSummary,
                                        rows = displayedRows,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onTabSelected = viewModel::selectTab,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onOpenSurah = { surahId, ayah ->
                                            navController.navigate("reader/$surahId/$ayah") { launchSingleTop = true }
                                        },
                                        onOpenTools = {
                                            navController.navigate(ROUTE_TOOLS) { launchSingleTop = true }
                                        },
                                        onOpenWidgetConfig = {
                                            navController.navigate(ROUTE_WIDGET_CONFIG) { launchSingleTop = true }
                                        },
                                        unreadNotificationsCount = unreadNotificationsCount,
                                        onOpenNotifications = {
                                            navController.navigate(ROUTE_NOTIFICATIONS) { launchSingleTop = true }
                                        },
                                        onCommitSearchHistory = viewModel::addSearchHistory,
                                        onClearSearchHistory = viewModel::clearSearchHistory,
                                        onToast = viewModel::emitToast
                                    )
                                }

                                composable(ROUTE_TAFSIR) {
                                    TafsirLibraryScreen(
                                        preferences = preferences,
                                        tafsirDownloadState = tafsirDownloadState,
                                        tafsirDownloadedCounts = tafsirDownloadedCounts,
                                        totalTafsirBytes = totalTafsirBytes,
                                        banglaFont = banglaFont,
                                        onPrimaryChange = viewModel::setPrimaryTafsir,
                                        onSecondaryChange = viewModel::setSecondaryTafsir,
                                        onDisplayModeChange = viewModel::setTafsirDisplayMode,
                                        onDownloadEdition = viewModel::downloadTafsirEdition,
                                        onCancelDownload = viewModel::cancelTafsirDownload,
                                        onDeleteEdition = viewModel::deleteTafsirEdition,
                                        searchQuery = tafsirSearchQuery,
                                        searchResults = tafsirSearchResults,
                                        isSearching = tafsirSearching,
                                        onSearchQueryChange = viewModel::updateTafsirSearchQuery,
                                        onOpenAyah = { sId, aNum ->
                                            navController.navigate("reader/$sId/$aNum") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_AUDIO) {
                                    AudioManagerScreen(
                                        surahs = state.surahs,
                                        preferences = preferences,
                                        playbackState = playbackState,
                                        downloadState = downloadState,
                                        arabicDownloadedCounts = arabicDownloadedCounts,
                                        banglaDownloadedSurahs = banglaDownloadedSurahs,
                                        banglaCatalog = banglaCatalog,
                                        banglaCatalogLoading = banglaCatalogLoading,
                                        totalAudioBytes = totalAudioBytes,
                                        banglaFont = banglaFont,
                                        showBackButton = false,
                                        onLoadBanglaCatalog = viewModel::loadBanglaCatalogIfNeeded,
                                        onReciterChange = viewModel::setReciterId,
                                        onPlayBanglaSurah = { surahId ->
                                            ensureNotificationPermission()
                                            viewModel.playBanglaSurahAudio(surahId)
                                        },
                                        onStopPlayback = viewModel::stopPlayback,
                                        onDownloadSurah = viewModel::downloadSurahAudio,
                                        onDownloadAll = viewModel::downloadAllQuranAudio,
                                        onCancelDownload = viewModel::cancelDownload,
                                        onDeleteSurah = viewModel::deleteSurahAudio,
                                        onDeleteAll = viewModel::deleteAllAudio,
                                        reciterSizes = reciterSizes,
                                        onDeleteReciterAudio = viewModel::deleteReciterAudio,
                                        onToggleContinuousPlaylist = viewModel::setContinuousSurahPlaylist
                                    )
                                }

                                composable(ROUTE_BOOKMARKS) {
                                    val bmRows = remember(
                                        state.surahs,
                                        preferences.bookmarks,
                                        preferences.bookmarkMeta,
                                        bookmarkFilter
                                    ) {
                                        viewModel.buildBookmarkRows(state.surahs, preferences, bookmarkFilter)
                                    }
                                    BookmarksScreen(
                                        rows = bmRows,
                                        selectedFilter = bookmarkFilter,
                                        banglaFont = banglaFont,
                                        onFilterSelected = viewModel::selectBookmarkFilter,
                                        onOpenSurah = { surahId, ayah ->
                                            navController.navigate("reader/$surahId/$ayah") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_SETTINGS) {
                                    SettingsScreen(
                                        preferences = preferences,
                                        totalAudioBytes = totalAudioBytes,
                                        totalTafsirBytes = totalTafsirBytes,
                                        tafsirDownloadState = tafsirDownloadState,
                                        tafsirDownloadedCounts = tafsirDownloadedCounts,
                                        banglaFont = banglaFont,
                                        showBackButton = false,
                                        onThemeChange = viewModel::setThemeMode,
                                        onArabicFontChange = viewModel::setArabicFont,
                                        onArabicSizeChange = viewModel::setArabicFontSize,
                                        onTextSizeChange = viewModel::setTextFontSize,
                                        onBanglaToggle = viewModel::setShowBangla,
                                        onEnglishToggle = viewModel::setShowEnglish,
                                        onKeepScreenOnToggle = viewModel::setKeepScreenOn,
                                        onReciterChange = viewModel::setReciterId,
                                        onRepeatChange = viewModel::setRepeatCount,
                                        onSpeedChange = viewModel::setPlaybackSpeed,
                                        onSleepTimerChange = viewModel::setSleepTimer,
                                        onDownloadNuzulEdition = viewModel::downloadNuzulEdition,
                                        onCancelNuzulDownload = viewModel::cancelTafsirDownload,
                                        onDeleteNuzulEdition = viewModel::deleteTafsirEdition,
                                        onOpenSetupGuide = viewModel::reopenSetup,
                                        onOpenAudioManager = {
                                            viewModel.refreshStorageStats()
                                            navController.navigate(ROUTE_AUDIO_PUSH)
                                        },
                                        onOpenReminders = {
                                            ensureNotificationPermission()
                                            navController.navigate(ROUTE_REMINDERS)
                                        },
                                        onOpenWidgetConfig = {
                                            navController.navigate(ROUTE_WIDGET_CONFIG) { launchSingleTop = true }
                                        },
                                        onOpenTools = {
                                            navController.navigate(ROUTE_TOOLS) { launchSingleTop = true }
                                        },
                                        onOpenNotifications = {
                                            navController.navigate(ROUTE_NOTIFICATIONS) { launchSingleTop = true }
                                        },
                                        onOpenDonation = {
                                            navController.navigate(ROUTE_DONATION) { launchSingleTop = true }
                                        },
                                        onOpenSources = {
                                            viewModel.loadLicenses()
                                            navController.navigate(ROUTE_SOURCES)
                                        },
                                        onUse24HourChange = viewModel::setUse24HourTime,
                                        onUseBanglaDigitsChange = viewModel::setUseBanglaDigits,
                                        onHijriOffsetChange = viewModel::setHijriOffsetDays,
                                        onAutoPlayBanglaChange = viewModel::setAutoPlayBanglaAfterArabic,
                                        onDailyAyahNotificationChange = { enabled ->
                                            if (enabled) ensureNotificationPermission()
                                            viewModel.setDailyAyahNotificationEnabled(enabled)
                                        },
                                        onContinuousSurahPlaylistChange = viewModel::setContinuousSurahPlaylist,
                                        onSwipeToChangeSurahChange = viewModel::setSwipeToChangeSurah,
                                        onExportBackup = viewModel::exportBackup,
                                        onImportBackup = viewModel::importBackup,
                                        onSelectAutoBackupFolder = viewModel::selectAutoBackupFolder,
                                        onSyncAutoBackupNow = viewModel::syncAutoBackupNow,
                                        onRestoreFromAutoBackupFolder = viewModel::restoreFromAutoBackupFolder,
                                        currentVersionName = viewModel.currentVersionName,
                                        updateState = updateState,
                                        onCheckUpdate = viewModel::checkForUpdates,
                                        onDownloadUpdate = viewModel::downloadUpdate,
                                        onDownloadLatest = viewModel::downloadLatestDirectly,
                                        onInstallUpdate = viewModel::installDownloadedUpdate,
                                        onDismissUpdateDialog = viewModel::dismissUpdateDialog,
                                        onToast = viewModel::emitToast
                                    )
                                }

                                composable(ROUTE_REMINDERS) {
                                    RemindersScreen(
                                        surahs = state.surahs,
                                        reminders = reminders,
                                        reciterId = preferences.reciterId,
                                        use24HourTime = preferences.use24HourTime,
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        banglaFont = banglaFont,
                                        onToggle24HourTime = viewModel::setUse24HourTime,
                                        onBack = { navController.popBackStack() },
                                        onSaveReminder = { reminder ->
                                            ensureNotificationPermission()
                                            viewModel.saveReminder(reminder)
                                        },
                                        onDeleteReminder = viewModel::deleteReminder,
                                        onDownloadAlarmAyah = viewModel::downloadAlarmAyah,
                                        onToast = viewModel::emitToast
                                    )
                                }

                                composable(ROUTE_AUDIO_PUSH) {
                                    AudioManagerScreen(
                                        surahs = state.surahs,
                                        preferences = preferences,
                                        playbackState = playbackState,
                                        downloadState = downloadState,
                                        arabicDownloadedCounts = arabicDownloadedCounts,
                                        banglaDownloadedSurahs = banglaDownloadedSurahs,
                                        banglaCatalog = banglaCatalog,
                                        banglaCatalogLoading = banglaCatalogLoading,
                                        totalAudioBytes = totalAudioBytes,
                                        banglaFont = banglaFont,
                                        showBackButton = true,
                                        onBack = { navController.popBackStack() },
                                        onLoadBanglaCatalog = viewModel::loadBanglaCatalogIfNeeded,
                                        onReciterChange = viewModel::setReciterId,
                                        onPlayBanglaSurah = { surahId ->
                                            ensureNotificationPermission()
                                            viewModel.playBanglaSurahAudio(surahId)
                                        },
                                        onStopPlayback = viewModel::stopPlayback,
                                        onDownloadSurah = viewModel::downloadSurahAudio,
                                        onDownloadAll = viewModel::downloadAllQuranAudio,
                                        onCancelDownload = viewModel::cancelDownload,
                                        onDeleteSurah = viewModel::deleteSurahAudio,
                                        onDeleteAll = viewModel::deleteAllAudio,
                                        reciterSizes = reciterSizes,
                                        onDeleteReciterAudio = viewModel::deleteReciterAudio,
                                        onToggleContinuousPlaylist = viewModel::setContinuousSurahPlaylist
                                    )
                                }

                                composable(
                                    route = ROUTE_READER,
                                    arguments = listOf(
                                        navArgument("surahId") { type = NavType.IntType },
                                        navArgument("ayah") { type = NavType.IntType }
                                    )
                                ) { entry ->
                                    val surahId = (entry.arguments?.getInt("surahId") ?: 1)
                                        .coerceIn(1, state.surahs.size)
                                    val initialAyah = entry.arguments?.getInt("ayah") ?: 1
                                    val surah = state.surahs[surahId - 1]

                                    ReaderScreen(
                                        surah = surah,
                                        bismillah = bismillah,
                                        initialAyah = initialAyah,
                                        preferences = preferences,
                                        playbackState = playbackState,
                                        isBanglaAudioDownloaded = surah.id in banglaDownloadedSurahs,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        fetchTafsir = viewModel::fetchAyahTafsir,
                                        loadLocalShaneNuzul = { viewModel.loadLocalShaneNuzul(surah.id) },
                                        onBack = {
                                            // Keep background playback running when navigating back
                                            navController.popBackStack()
                                        },
                                        onOpenSurah = { nextId, nextAyah ->
                                            navController.navigate("reader/$nextId/$nextAyah") {
                                                popUpTo(ROUTE_HOME) { inclusive = false }
                                            }
                                        },
                                        onPlayAyah = { sId, aNum, singleOnly ->
                                            ensureNotificationPermission()
                                            viewModel.playAyah(sId, aNum, singleOnly)
                                        },
                                        onPlayBanglaSurah = { sId ->
                                            ensureNotificationPermission()
                                            viewModel.playBanglaSurahAudio(sId)
                                        },
                                        onTogglePause = viewModel::togglePauseResume,
                                        onSeek = viewModel::seekTo,
                                        onStopPlayback = viewModel::stopPlayback,
                                        onToggleSingleAyah = viewModel::toggleSingleAyahMode,
                                        onCycleRepeat = viewModel::cycleRepeatCount,
                                        onCycleSpeed = viewModel::cyclePlaybackSpeed,
                                        onSleepTimerChange = viewModel::setSleepTimer,
                                        onTafsirDisplayModeChange = viewModel::setTafsirDisplayMode,
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onSaveBookmarkMeta = viewModel::saveBookmarkMeta,
                                        onSaveLastRead = viewModel::saveLastRead,
                                        onThemeChange = viewModel::setThemeMode,
                                        onArabicFontChange = viewModel::setArabicFont,
                                        onArabicSizeChange = viewModel::setArabicFontSize,
                                        onTextSizeChange = viewModel::setTextFontSize,
                                        onBanglaToggle = viewModel::setShowBangla,
                                        onEnglishToggle = viewModel::setShowEnglish,
                                        onOpenAudioManager = {
                                            viewModel.refreshStorageStats()
                                            navController.navigate(ROUTE_AUDIO_PUSH)
                                        },
                                        onOpenSettings = {
                                            viewModel.refreshStorageStats()
                                            navController.navigate(ROUTE_SETTINGS)
                                        },
                                        onOpenTajweed = {
                                            navController.navigate(ROUTE_TAJWEED) { launchSingleTop = true }
                                        },
                                        onToast = viewModel::emitToast
                                    )
                                }

                                composable(ROUTE_SOURCES) {
                                    SourcesScreen(
                                        licensesText = licensesText ?: "",
                                        onBack = { navController.popBackStack() },
                                        onError = viewModel::emitToast
                                    )
                                }

                                composable(ROUTE_TOOLS) {
                                    ToolsHubScreen(
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onOpenPrayerQibla = { navController.navigate(ROUTE_PRAYER_QIBLA) { launchSingleTop = true } },
                                        onOpenKhatam = { navController.navigate(ROUTE_KHATAM) { launchSingleTop = true } },
                                        onOpenTasbih = { navController.navigate(ROUTE_TASBIH) { launchSingleTop = true } },
                                        onOpenDuas = { navController.navigate(ROUTE_DUAS) { launchSingleTop = true } },
                                        onOpenSajdah = { navController.navigate(ROUTE_SAJDAH) { launchSingleTop = true } },
                                        onOpenHijri = { navController.navigate(ROUTE_HIJRI) { launchSingleTop = true } },
                                        onOpenHistory = { navController.navigate(ROUTE_HISTORY) { launchSingleTop = true } },
                                        onOpenWidgetConfig = { navController.navigate(ROUTE_WIDGET_CONFIG) { launchSingleTop = true } },
                                        onOpenPrayerWidgetConfig = { navController.navigate(ROUTE_PRAYER_WIDGET_CONFIG) { launchSingleTop = true } },
                                        onOpenReminders = {
                                            ensureNotificationPermission()
                                            navController.navigate(ROUTE_REMINDERS) { launchSingleTop = true }
                                        },
                                        onOpenNotifications = { navController.navigate(ROUTE_NOTIFICATIONS) { launchSingleTop = true } },
                                        onOpenRamadan = { navController.navigate(ROUTE_RAMADAN) { launchSingleTop = true } },
                                        onOpenDailyAmal = { navController.navigate(ROUTE_DAILY_AMAL) { launchSingleTop = true } },
                                        onOpenMonthlyCalendar = { navController.navigate(ROUTE_MONTHLY_CALENDAR) { launchSingleTop = true } },
                                        onOpenHifz = { navController.navigate(ROUTE_HIFZ) { launchSingleTop = true } },
                                        onOpenMasnoonDuas = { navController.navigate(ROUTE_MASNOON_DUAS) { launchSingleTop = true } },
                                        onOpenTopics = { navController.navigate(ROUTE_TOPICS) { launchSingleTop = true } },
                                        onOpenZakat = { navController.navigate(ROUTE_ZAKAT) { launchSingleTop = true } },
                                        onOpenInsights = { navController.navigate(ROUTE_INSIGHTS) { launchSingleTop = true } },
                                        onOpenJumma = { navController.navigate(ROUTE_JUMMA) { launchSingleTop = true } },
                                        onOpenTajweed = { navController.navigate(ROUTE_TAJWEED) { launchSingleTop = true } }
                                    )
                                }

                                composable(ROUTE_PRAYER_QIBLA) {
                                    PrayerQiblaScreen(
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onSelectLocation = viewModel::setPrayerLocation,
                                        onSelectMethod = viewModel::setPrayerMethod,
                                        onToggleHanafi = viewModel::setPrayerAsrHanafi,
                                        onTogglePrayerAlert = { id ->
                                            ensureNotificationPermission()
                                            viewModel.togglePrayerAlert(id)
                                        },
                                        onOpenMonthlyCalendar = {
                                            navController.navigate(ROUTE_MONTHLY_CALENDAR) { launchSingleTop = true }
                                        },
                                        onOpenPrayerWidgetConfig = {
                                            navController.navigate(ROUTE_PRAYER_WIDGET_CONFIG) { launchSingleTop = true }
                                        },
                                        onToast = viewModel::emitToast
                                    )
                                }

                                composable(ROUTE_KHATAM) {
                                    KhatamTrackerScreen(
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onSetGoalDays = viewModel::setKhatamGoalDays,
                                        onLogAyahs = viewModel::logKhatamAyahs,
                                        onReset = viewModel::resetKhatam
                                    )
                                }

                                composable(ROUTE_TASBIH) {
                                    TasbihScreen(
                                        preferences = preferences,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onIncrement = viewModel::incrementTasbih,
                                        onReset = viewModel::resetTasbihCount,
                                        onSelectDhikr = viewModel::setTasbihDhikr,
                                        onSetTarget = viewModel::setTasbihTarget
                                    )
                                }

                                composable(ROUTE_DUAS) {
                                    RabbanaDuasScreen(
                                        surahs = state.surahs,
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onOpenAyah = { surahId, ayahNum ->
                                            navController.navigate("reader/$surahId/$ayahNum") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_SAJDAH) {
                                    SajdahListScreen(
                                        surahs = state.surahs,
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onOpenAyah = { surahId, ayahNum ->
                                            navController.navigate("reader/$surahId/$ayahNum") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_HIJRI) {
                                    HijriCalendarScreen(
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onSetHijriOffset = viewModel::setHijriOffsetDays
                                    )
                                }

                                composable(ROUTE_HISTORY) {
                                    ReadingHistoryScreen(
                                        surahs = state.surahs,
                                        history = preferences.readingHistory,
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onOpenAyah = { surahId, ayahNum ->
                                            navController.navigate("reader/$surahId/$ayahNum") { launchSingleTop = true }
                                        },
                                        onClearHistory = viewModel::clearReadingHistory
                                    )
                                }

                                composable(ROUTE_WIDGET_CONFIG) {
                                    val initialCfg = remember { WidgetConfigStore(context).load() }
                                    WidgetConfigScreen(
                                        initialConfig = initialCfg,
                                        surahs = state.surahs,
                                        preferences = preferences,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        isLaunchedFromLauncher = false,
                                        onBack = { navController.popBackStack() },
                                        onSaveAndApply = { cfg ->
                                            viewModel.saveWidgetConfig(cfg)
                                            navController.popBackStack()
                                        }
                                    )
                                }

                                composable(ROUTE_PRAYER_WIDGET_CONFIG) {
                                    val initialCfg = remember { PrayerWidgetConfigStore(context).load() }
                                    PrayerWidgetConfigScreen(
                                        initialConfig = initialCfg,
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        isLaunchedFromLauncher = false,
                                        onBack = { navController.popBackStack() },
                                        onSaveAndApply = { cfg ->
                                            viewModel.savePrayerWidgetConfig(cfg)
                                            navController.popBackStack()
                                        }
                                    )
                                }

                                composable(ROUTE_NOTIFICATIONS) {
                                    NotificationsScreen(
                                        notifications = notifications,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onMarkAllRead = viewModel::markAllNotificationsRead,
                                        onDeleteOne = viewModel::deleteNotification,
                                        onClearAll = viewModel::clearAllNotifications,
                                        onOpenAyah = { sId, aNum ->
                                            navController.navigate("reader/$sId/$aNum") { launchSingleTop = true }
                                        },
                                        onOpenUpdates = {
                                            viewModel.checkForUpdates()
                                            navController.navigate(ROUTE_SETTINGS) { launchSingleTop = true }
                                        },
                                        onOpenVideo = { item ->
                                            val encoded = android.net.Uri.encode(item.id)
                                            navController.navigate("video/$encoded") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(
                                    route = ROUTE_VIDEO_PLAYER,
                                    arguments = listOf(navArgument("notifId") { type = NavType.StringType })
                                ) { backStack ->
                                    val notifId = backStack.arguments?.getString("notifId")?.let {
                                        android.net.Uri.decode(it)
                                    }.orEmpty()
                                    val item = notifications.firstOrNull { it.id == notifId }
                                    if (item != null) {
                                        VideoPlayerScreen(
                                            notification = item,
                                            banglaFont = banglaFont,
                                            onBack = { navController.popBackStack() },
                                            onPauseQuranAudio = viewModel::stopPlayback
                                        )
                                    } else {
                                        LaunchedEffect(notifId) { navController.popBackStack() }
                                    }
                                }

                                composable(ROUTE_DONATION) {
                                    DonationScreen(
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(ROUTE_RAMADAN) {
                                    RamadanScreen(
                                        surahs = state.surahs,
                                        preferences = preferences,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onToggleFastedDay = viewModel::toggleRamadanDay,
                                        onResetChecklist = viewModel::resetRamadanDays,
                                        onOpenAyah = { sId, aNum ->
                                            navController.navigate("reader/$sId/$aNum") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_DAILY_AMAL) {
                                    DailyAmalScreen(
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onToggleAmal = viewModel::toggleDailyAmal,
                                        onResetToday = viewModel::resetDailyAmal,
                                        onOpenSurah = { sId, aNum ->
                                            navController.navigate("reader/$sId/$aNum") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_MONTHLY_CALENDAR) {
                                    MonthlyPrayerCalendarScreen(
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(ROUTE_HIFZ) {
                                    HifzMemorizationScreen(
                                        surahs = state.surahs,
                                        playbackState = playbackState,
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onPlayAyah = { sId, aNum, singleOnly ->
                                            ensureNotificationPermission()
                                            viewModel.playAyah(sId, aNum, singleOnly)
                                        },
                                        onStopPlayback = viewModel::stopPlayback,
                                        onOpenReader = { sId, aNum ->
                                            navController.navigate("reader/$sId/$aNum") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_MASNOON_DUAS) {
                                    MasnoonDuasScreen(
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(ROUTE_TOPICS) {
                                    TopicQuranScreen(
                                        surahs = state.surahs,
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onOpenAyah = { sId, aNum ->
                                            navController.navigate("reader/$sId/$aNum") { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_ZAKAT) {
                                    ZakatCalculatorScreen(
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(ROUTE_INSIGHTS) {
                                    ReadingInsightsScreen(
                                        preferences = preferences,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onOpenKhatam = { navController.navigate(ROUTE_KHATAM) { launchSingleTop = true } }
                                    )
                                }

                                composable(ROUTE_JUMMA) {
                                    JummaChecklistScreen(
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onOpenSurah = { sId, aNum ->
                                            navController.navigate("reader/$sId/$aNum") { launchSingleTop = true }
                                        },
                                        onOpenReminders = {
                                            ensureNotificationPermission()
                                            navController.navigate(ROUTE_REMINDERS) { launchSingleTop = true }
                                        }
                                    )
                                }

                                composable(ROUTE_TAJWEED) {
                                    TajweedSettingsScreen(
                                        surahs = state.surahs,
                                        isDarkTheme = preferences.themeMode.isDark,
                                        useBanglaDigits = preferences.useBanglaDigits,
                                        arabicFont = arabicFont,
                                        banglaFont = banglaFont,
                                        onBack = { navController.popBackStack() },
                                        onToast = viewModel::emitToast
                                    )
                                }
                            }
                        }

                        // Persistent compact mini-player above bottom nav when audio runs in background
                        AnimatedVisibility(
                            visible = showBottomBar && playbackState.isPlaying,
                            enter = slideInVertically(initialOffsetY = { it }),
                            exit = slideOutVertically(targetOffsetY = { it })
                        ) {
                            val activeSurah = state.surahs.getOrNull(playbackState.surah - 1)
                            MiniAudioBar(
                                surahName = activeSurah?.bn ?: "",
                                playbackState = playbackState,
                                repeatCount = preferences.repeatCount,
                                playbackSpeed = preferences.playbackSpeed,
                                singleAyahMode = preferences.singleAyahMode,
                                sleepTimer = preferences.sleepTimer,
                                banglaFont = banglaFont,
                                compact = true,
                                onBannerClick = {
                                    if (playbackState.surah in 1..114) {
                                        val targetAyah = playbackState.ayah.coerceAtLeast(1)
                                        navController.navigate("reader/${playbackState.surah}/$targetAyah") {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onTogglePause = viewModel::togglePauseResume,
                                onSeek = viewModel::seekTo,
                                onPrev = { viewModel.player.playPrevAyah() },
                                onStop = viewModel::stopPlayback,
                                onNext = { viewModel.player.playNextAyah() },
                                onToggleSingleAyah = viewModel::toggleSingleAyahMode,
                                onCycleRepeat = viewModel::cycleRepeatCount,
                                onCycleSpeed = viewModel::cyclePlaybackSpeed,
                                onCycleSleep = {
                                    val entries = SleepTimerOption.entries
                                    val next = entries[(entries.indexOf(preferences.sleepTimer) + 1) % entries.size]
                                    viewModel.setSleepTimer(next)
                                }
                            )
                        }

                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                bottomNavTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (!selected) {
                                                navController.navigate(tab.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                fontFamily = banglaFont,
                                                fontSize = 11.sp,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = extraColors.accent,
                                            selectedTextColor = extraColors.accent,
                                            indicatorColor = extraColors.playingCardBg,
                                            unselectedIconColor = extraColors.subText,
                                            unselectedTextColor = extraColors.subText
                                        )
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
