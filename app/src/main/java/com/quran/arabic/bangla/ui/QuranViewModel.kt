package com.quran.arabic.bangla.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.alarm.QuranReminder
import com.quran.arabic.bangla.alarm.ReminderScheduler
import com.quran.arabic.bangla.alarm.ReminderStore
import com.quran.arabic.bangla.audio.QuranPlayer
import com.quran.arabic.bangla.audio.QuranPlayerHolder
import com.quran.arabic.bangla.data.AppThemeMode
import com.quran.arabic.bangla.data.ArabicFontOption
import com.quran.arabic.bangla.data.AudioMode
import com.quran.arabic.bangla.data.AudioTrack
import com.quran.arabic.bangla.data.BackupManager
import com.quran.arabic.bangla.data.BanglaAudioCatalog
import com.quran.arabic.bangla.data.BanglaSurahAudioEntry
import com.quran.arabic.bangla.data.DataSafetyManager
import com.quran.arabic.bangla.data.DownloadEngine
import com.quran.arabic.bangla.data.DownloadState
import com.quran.arabic.bangla.data.HomeRow
import com.quran.arabic.bangla.data.HomeTab
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.PreferencesStore
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranRepository
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.SearchSummary
import com.quran.arabic.bangla.data.ShaneNuzulEdition
import com.quran.arabic.bangla.data.SleepTimerOption
import com.quran.arabic.bangla.data.StorageStatsCache
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.TafsirDisplayMode
import com.quran.arabic.bangla.data.TafsirDownloadState
import com.quran.arabic.bangla.data.TafsirRepository
import com.quran.arabic.bangla.data.TafsirSearchResult
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.data.toHomeRow
import com.quran.arabic.bangla.notifications.BackgroundWorkScheduler
import com.quran.arabic.bangla.notifications.InboxNotification
import com.quran.arabic.bangla.notifications.NotificationStoreHolder
import com.quran.arabic.bangla.notifications.PrayerAlertScheduler
import com.quran.arabic.bangla.update.AppUpdateState
import com.quran.arabic.bangla.update.ReleaseInfo
import com.quran.arabic.bangla.update.UpdateChecker
import com.quran.arabic.bangla.widget.DailyAyahWidgetProvider
import com.quran.arabic.bangla.widget.PrayerWidgetProvider
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

sealed interface DataLoadState {
    data object Loading : DataLoadState
    data class Ready(val surahs: List<Surah>) : DataLoadState
    data class Error(val message: String) : DataLoadState
}

data class NuzulSectionResult(
    val edition: ShaneNuzulEdition,
    val isDownloaded: Boolean,
    val entries: List<Pair<Int, String>>
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuranRepository(application)
    private val tafsirRepo = TafsirRepository(application)
    private val banglaCatalogRepo = BanglaAudioCatalog(application)
    private val prefsStore = PreferencesStore(application)
    private val reminderStore = ReminderStore(application)
    private val statsCache = StorageStatsCache(application)

    private val _toastEvents = Channel<String>(Channel.BUFFERED)
    val toastEvents = _toastEvents.receiveAsFlow()

    private val notificationStore = NotificationStoreHolder.get(application)

    // Singleton player so audio continues cleanly in the background via QuranAudioService
    val player: QuranPlayer = QuranPlayerHolder.get(application).also {
        it.toastListener = { message -> _toastEvents.trySend(message) }
        it.onArabicSurahComplete = { surahId ->
            if (preferences.value.autoPlayBanglaAfterArabic) {
                _toastEvents.trySend("আরবি শেষে বাংলা অনুবাদ অডিও চালু হচ্ছে...")
                playBanglaSurahAudio(surahId)
            } else if (preferences.value.continuousSurahPlaylist && surahId in 1..113) {
                val nextSurah = getSurah(surahId + 1)
                if (nextSurah != null) {
                    _toastEvents.trySend("পরবর্তী সূরা শুরু হচ্ছে: ${nextSurah.bn}")
                    playAyah(nextSurah.id, 1, false)
                }
            }
        }
        it.onBanglaSurahComplete = { surahId ->
            if (preferences.value.continuousSurahPlaylist && surahId in 1..113) {
                val nextSurah = getSurah(surahId + 1)
                if (nextSurah != null) {
                    _toastEvents.trySend("পরবর্তী বাংলা সূরা: ${nextSurah.bn}")
                    playBanglaSurahAudio(nextSurah.id)
                }
            }
        }
    }

    val preferences: StateFlow<UserPreferences> = prefsStore.state
    val reminders: StateFlow<List<QuranReminder>> = reminderStore.reminders
    val notifications: StateFlow<List<InboxNotification>> = notificationStore.items
    val unreadNotificationsCount: StateFlow<Int> = notificationStore.unreadCount
    val playbackState: StateFlow<PlaybackState> = player.state
    val currentVersionName: String = UpdateChecker.getCurrentVersionName(application)

    private val _loadState = MutableStateFlow<DataLoadState>(DataLoadState.Loading)
    val loadState: StateFlow<DataLoadState> = _loadState.asStateFlow()

    private val _selectedTab = MutableStateFlow(HomeTab.SURAH)
    val selectedTab: StateFlow<HomeTab> = _selectedTab.asStateFlow()

    private val _bookmarkFilter = MutableStateFlow("সব")
    val bookmarkFilter: StateFlow<String> = _bookmarkFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchSummary = MutableStateFlow(SearchSummary())
    val searchSummary: StateFlow<SearchSummary> = _searchSummary.asStateFlow()

    private val _searchResults = MutableStateFlow<List<HomeRow>>(emptyList())
    val searchResults: StateFlow<List<HomeRow>> = _searchResults.asStateFlow()

    private val _updateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val updateState: StateFlow<AppUpdateState> = _updateState.asStateFlow()

    private val _licensesText = MutableStateFlow<String?>(null)
    val licensesText: StateFlow<String?> = _licensesText.asStateFlow()

    private val _downloadState = MutableStateFlow(DownloadState())
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    private val _tafsirDownloadState = MutableStateFlow(TafsirDownloadState())
    val tafsirDownloadState: StateFlow<TafsirDownloadState> = _tafsirDownloadState.asStateFlow()

    private val _arabicDownloadedCounts = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val arabicDownloadedCounts: StateFlow<Map<Int, Int>> = _arabicDownloadedCounts.asStateFlow()

    private val _banglaDownloadedSurahs = MutableStateFlow<Set<Int>>(emptySet())
    val banglaDownloadedSurahs: StateFlow<Set<Int>> = _banglaDownloadedSurahs.asStateFlow()

    private val _banglaCatalog = MutableStateFlow<Map<Int, BanglaSurahAudioEntry>>(emptyMap())
    val banglaCatalog: StateFlow<Map<Int, BanglaSurahAudioEntry>> = _banglaCatalog.asStateFlow()

    private val _banglaCatalogLoading = MutableStateFlow(false)
    val banglaCatalogLoading: StateFlow<Boolean> = _banglaCatalogLoading.asStateFlow()

    private val _tafsirDownloadedCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val tafsirDownloadedCounts: StateFlow<Map<String, Int>> = _tafsirDownloadedCounts.asStateFlow()

    private val _totalAudioBytes = MutableStateFlow(0L)
    val totalAudioBytes: StateFlow<Long> = _totalAudioBytes.asStateFlow()

    private val _totalTafsirBytes = MutableStateFlow(0L)
    val totalTafsirBytes: StateFlow<Long> = _totalTafsirBytes.asStateFlow()

    private val _reciterSizes = MutableStateFlow<Map<String, Long>>(emptyMap())
    val reciterSizes: StateFlow<Map<String, Long>> = _reciterSizes.asStateFlow()

    private val _tafsirSearchQuery = MutableStateFlow("")
    val tafsirSearchQuery: StateFlow<String> = _tafsirSearchQuery.asStateFlow()

    private val _tafsirSearchResults = MutableStateFlow<List<TafsirSearchResult>>(emptyList())
    val tafsirSearchResults: StateFlow<List<TafsirSearchResult>> = _tafsirSearchResults.asStateFlow()

    private val _tafsirSearching = MutableStateFlow(false)
    val tafsirSearching: StateFlow<Boolean> = _tafsirSearching.asStateFlow()

    private var searchJob: Job? = null
    private var tafsirSearchJob: Job? = null
    private var downloadJob: Job? = null
    private var tafsirDownloadJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var updateJob: Job? = null

    init {
        loadData()
        cleanupStaleUpdateApks()
    }

    private fun cleanupStaleUpdateApks() {
        val dir = File(getApplication<Application>().cacheDir, "updates")
        if (!dir.exists()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                dir.listFiles()?.forEach { file ->
                    if (file.isFile && (file.name.endsWith(".apk") || file.name.endsWith(".part"))) {
                        file.delete()
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                val surahs = repository.loadSurahs()
                _loadState.value = DataLoadState.Ready(surahs)
                refreshStorageStats()
            } catch (e: Exception) {
                val msg = "ডাটা লোড হয়নি: ${e.message ?: ""}"
                _loadState.value = DataLoadState.Error(msg)
                _toastEvents.trySend(msg)
            }
        }
    }

    fun selectTab(tab: HomeTab) { _selectedTab.value = tab }
    fun selectBookmarkFilter(category: String) { _bookmarkFilter.value = category }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        val trimmed = query.trim()
        val surahs = (_loadState.value as? DataLoadState.Ready)?.surahs ?: return
        if (trimmed.isEmpty()) {
            _searchSummary.value = SearchSummary()
            _searchResults.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            val summary = repository.searchDetailed(surahs, trimmed)
            _searchSummary.value = summary
            _searchResults.value = summary.rows
        }
    }

    fun buildHomeRows(surahs: List<Surah>, tab: HomeTab): List<HomeRow> = when (tab) {
        HomeTab.SURAH -> surahs.map { it.toHomeRow() }
        HomeTab.JUZ -> QuranConstants.JUZ.mapIndexed { index, (surahId, ayahNum) ->
            val surah = surahs[surahId - 1]
            HomeRow(
                key = "juz_${index + 1}",
                badge = QuranText.bnNum(index + 1),
                title = "পারা ${QuranText.bnNum(index + 1)}",
                subtitle = "শুরু: সূরা ${surah.bn}, আয়াত ${QuranText.bnNum(ayahNum)}",
                surah = surahId,
                ayah = ayahNum
            )
        }
    }

    fun buildBookmarkRows(surahs: List<Surah>, prefs: UserPreferences, filter: String): List<HomeRow> {
        val rows = ArrayList<HomeRow>()
        for (surah in surahs) {
            for (ayah in surah.ayahs) {
                val key = QuranText.bookmarkKey(ayah.surah, ayah.num)
                if (key in prefs.bookmarks) {
                    val meta = prefs.bookmarkMeta[key]
                    val cat = meta?.category ?: "সাধারণ"
                    if (filter == "সব" || filter == cat) {
                        rows.add(
                            ayah.toHomeRow(surah.bn).copy(
                                categoryTag = cat,
                                note = meta?.note?.takeIf { it.isNotEmpty() }
                            )
                        )
                    }
                }
            }
        }
        return rows
    }

    fun getSurah(id: Int): Surah? = (_loadState.value as? DataLoadState.Ready)?.surahs?.getOrNull(id - 1)

    // ---- Preferences ----
    fun completeSetup() = prefsStore.setSetupCompleted(true)
    fun reopenSetup() = prefsStore.setSetupCompleted(false)
    fun saveLastRead(surah: Int, ayah: Int) = prefsStore.saveLastRead(surah, ayah)
    fun toggleBookmark(surah: Int, ayah: Int) {
        prefsStore.toggleBookmark(surah, ayah)
        triggerAutoBackupSync()
    }
    fun saveBookmarkMeta(surah: Int, ayah: Int, category: String, note: String) {
        prefsStore.saveBookmarkMeta(surah, ayah, category, note)
        triggerAutoBackupSync()
    }

    fun setThemeMode(mode: AppThemeMode) = prefsStore.setThemeMode(mode)
    fun setArabicFont(font: ArabicFontOption) = prefsStore.setArabicFont(font)
    fun setShowBangla(enabled: Boolean) = prefsStore.setShowBangla(enabled)
    fun setShowEnglish(enabled: Boolean) = prefsStore.setShowEnglish(enabled)
    fun setKeepScreenOn(enabled: Boolean) = prefsStore.setKeepScreenOn(enabled)
    fun setUse24HourTime(enabled: Boolean) {
        prefsStore.setUse24HourTime(enabled)
        DailyAyahWidgetProvider.refreshAll(getApplication())
        PrayerWidgetProvider.refreshAll(getApplication())
    }
    fun setUseBanglaDigits(enabled: Boolean) {
        prefsStore.setUseBanglaDigits(enabled)
        DailyAyahWidgetProvider.refreshAll(getApplication())
        PrayerWidgetProvider.refreshAll(getApplication())
    }
    fun setHijriOffsetDays(offset: Int) {
        prefsStore.setHijriOffsetDays(offset)
        DailyAyahWidgetProvider.refreshAll(getApplication())
        PrayerWidgetProvider.refreshAll(getApplication())
    }
    fun setAutoPlayBanglaAfterArabic(enabled: Boolean) = prefsStore.setAutoPlayBanglaAfterArabic(enabled)
    fun clearReadingHistory() {
        prefsStore.clearReadingHistory()
        triggerAutoBackupSync()
    }
    fun setKhatamGoalDays(days: Int) {
        prefsStore.setKhatamGoalDays(days)
        triggerAutoBackupSync()
    }
    fun logKhatamAyahs(delta: Int) {
        prefsStore.logKhatamAyahs(delta)
        triggerAutoBackupSync()
    }
    fun resetKhatam() {
        prefsStore.resetKhatam()
        triggerAutoBackupSync()
    }
    fun incrementTasbih() = prefsStore.incrementTasbih()
    fun resetTasbihCount() {
        prefsStore.resetTasbihCount()
        triggerAutoBackupSync()
    }
    fun setTasbihDhikr(index: Int, custom: String) {
        prefsStore.setTasbihDhikr(index, custom)
        triggerAutoBackupSync()
    }
    fun setTasbihTarget(target: Int) {
        prefsStore.setTasbihTarget(target)
        triggerAutoBackupSync()
    }
    fun setPrayerLocation(cityId: String, label: String, lat: Double, lon: Double) {
        prefsStore.setPrayerLocation(cityId, label, lat, lon)
        DailyAyahWidgetProvider.refreshAll(getApplication())
        PrayerWidgetProvider.refreshAll(getApplication())
        PrayerAlertScheduler.scheduleNext(getApplication())
    }
    fun setPrayerMethod(methodId: String) {
        prefsStore.setPrayerMethod(methodId)
        DailyAyahWidgetProvider.refreshAll(getApplication())
        PrayerWidgetProvider.refreshAll(getApplication())
        PrayerAlertScheduler.scheduleNext(getApplication())
    }
    fun setPrayerAsrHanafi(hanafi: Boolean) {
        prefsStore.setPrayerAsrHanafi(hanafi)
        DailyAyahWidgetProvider.refreshAll(getApplication())
        PrayerWidgetProvider.refreshAll(getApplication())
        PrayerAlertScheduler.scheduleNext(getApplication())
    }
    // ---- Notifications, Alerts, Ramadan, Daily Amal & UX Toggles ----
    fun markAllNotificationsRead() = notificationStore.markAllRead()
    fun deleteNotification(id: String) {
        notificationStore.deleteById(id)
        triggerAutoBackupSync()
    }
    fun clearAllNotifications() {
        notificationStore.clearAll()
        triggerAutoBackupSync()
    }

    fun togglePrayerAlert(alertId: String) {
        prefsStore.togglePrayerAlert(alertId)
        PrayerAlertScheduler.scheduleNext(getApplication())
        triggerAutoBackupSync()
    }

    fun setDailyAyahNotificationEnabled(enabled: Boolean) {
        prefsStore.setDailyAyahNotificationEnabled(enabled)
        BackgroundWorkScheduler.syncDailyAyahWorker(getApplication(), enabled)
        triggerAutoBackupSync()
    }

    fun toggleRamadanDay(day: Int) {
        prefsStore.toggleRamadanDay(day)
        triggerAutoBackupSync()
    }
    fun resetRamadanDays() {
        prefsStore.resetRamadanDays()
        triggerAutoBackupSync()
    }

    fun toggleDailyAmal(id: String) {
        prefsStore.toggleDailyAmal(id)
        triggerAutoBackupSync()
    }
    fun resetDailyAmal() {
        prefsStore.resetDailyAmal()
        triggerAutoBackupSync()
    }

    fun setContinuousSurahPlaylist(enabled: Boolean) = prefsStore.setContinuousSurahPlaylist(enabled)
    fun setSwipeToChangeSurah(enabled: Boolean) = prefsStore.setSwipeToChangeSurah(enabled)

    fun addSearchHistory(query: String) = prefsStore.addSearchHistory(query)
    fun clearSearchHistory() = prefsStore.clearSearchHistory()

    fun updateTafsirSearchQuery(query: String) {
        _tafsirSearchQuery.value = query
        tafsirSearchJob?.cancel()
        val clean = query.trim()
        if (clean.length < 2) {
            _tafsirSearching.value = false
            _tafsirSearchResults.value = emptyList()
            return
        }
        tafsirSearchJob = viewModelScope.launch {
            delay(220L)
            _tafsirSearching.value = true
            try {
                _tafsirSearchResults.value = tafsirRepo.searchOffline(clean)
            } finally {
                _tafsirSearching.value = false
            }
        }
    }
    fun saveWidgetConfig(config: com.quran.arabic.bangla.widget.WidgetConfig) {
        val app = getApplication<Application>()
        com.quran.arabic.bangla.widget.WidgetConfigStore(app).save(config)
        DailyAyahWidgetProvider.refreshAll(app)
        _toastEvents.trySend("উইজেট সেটিংস সংরক্ষণ ও আপডেট হয়েছে")
    }
    fun savePrayerWidgetConfig(config: com.quran.arabic.bangla.widget.PrayerWidgetConfig) {
        val app = getApplication<Application>()
        com.quran.arabic.bangla.widget.PrayerWidgetConfigStore(app).save(config)
        PrayerWidgetProvider.refreshAll(app)
        _toastEvents.trySend("নামাজের উইজেট সেটিংস সংরক্ষণ ও আপডেট হয়েছে")
    }
    fun exportBackup(uri: android.net.Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            BackupManager.exportToUri(app, uri, prefsStore)
                .onSuccess { _toastEvents.trySend(it) }
                .onFailure { _toastEvents.trySend("ব্যাকআপ ব্যর্থ: ${it.message ?: ""}") }
        }
    }
    fun importBackup(uri: android.net.Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            BackupManager.importFromUri(app, uri, prefsStore)
                .onSuccess {
                    DailyAyahWidgetProvider.refreshAll(app)
                    PrayerWidgetProvider.refreshAll(app)
                    DataSafetyManager.syncSilentlyIfConfigured(app, prefsStore)
                    _toastEvents.trySend(it)
                }
                .onFailure { _toastEvents.trySend("রিস্টোর ব্যর্থ: ${it.message ?: ""}") }
        }
    }

    fun selectAutoBackupFolder(treeUri: android.net.Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            DataSafetyManager.saveBackupFolder(app, treeUri)
                .onSuccess { folderName ->
                    DataSafetyManager.syncBackupToFolder(app, prefsStore)
                        .onSuccess {
                            _toastEvents.trySend("অটো-ব্যাকআপ চালু হয়েছে: $folderName")
                        }
                        .onFailure {
                            _toastEvents.trySend("ফোল্ডার সেভ হয়েছে, কিন্তু সিঙ্ক হয়নি: ${it.message ?: ""}")
                        }
                }
                .onFailure { _toastEvents.trySend("ফোল্ডার নির্বাচন ব্যর্থ: ${it.message ?: ""}") }
        }
    }

    fun syncAutoBackupNow() {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            DataSafetyManager.syncBackupToFolder(app, prefsStore)
                .onSuccess { _toastEvents.trySend("ব্যাকআপ ফোল্ডারে সফলভাবে সিঙ্ক হয়েছে") }
                .onFailure { _toastEvents.trySend(it.message ?: "সিঙ্ক ব্যর্থ হয়েছে") }
        }
    }

    fun restoreFromAutoBackupFolder(treeUri: android.net.Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            DataSafetyManager.restoreFromFolder(app, treeUri, prefsStore)
                .onSuccess {
                    DailyAyahWidgetProvider.refreshAll(app)
                    PrayerWidgetProvider.refreshAll(app)
                    _toastEvents.trySend("ফোল্ডার থেকে সব ডাটা রিস্টোর হয়েছে!")
                }
                .onFailure { _toastEvents.trySend(it.message ?: "ফোল্ডার থেকে রিস্টোর ব্যর্থ") }
        }
    }

    private fun triggerAutoBackupSync() {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            DataSafetyManager.syncSilentlyIfConfigured(app, prefsStore)
        }
    }
    fun setArabicFontSize(size: Int) = prefsStore.setArabicFontSize(size)
    fun setTextFontSize(size: Int) = prefsStore.setTextFontSize(size)
    fun setAudioMode(mode: AudioMode) = prefsStore.setAudioMode(mode)
    fun setPrimaryTafsir(slug: String) = prefsStore.setPrimaryTafsir(slug)
    fun setSecondaryTafsir(slug: String) = prefsStore.setSecondaryTafsir(slug)
    fun setTafsirDisplayMode(mode: TafsirDisplayMode) = prefsStore.setTafsirDisplayMode(mode)

    fun setReciterId(reciterId: String) {
        prefsStore.setReciterId(reciterId)
        refreshStorageStats()
    }

    fun setSingleAyahMode(singleOnly: Boolean) {
        prefsStore.setSingleAyahMode(singleOnly)
        player.updateRuntimeSettings(
            repeatTarget = preferences.value.repeatCount,
            speed = preferences.value.playbackSpeed,
            singleAyahOnly = singleOnly,
            stopAtEndOfSurah = preferences.value.sleepTimer == SleepTimerOption.END_OF_SURAH
        )
    }

    fun toggleSingleAyahMode() {
        val next = !preferences.value.singleAyahMode
        setSingleAyahMode(next)
        _toastEvents.trySend(if (next) "একক আয়াত প্লে চালু" else "ধারাবাহিক প্লে চালু")
    }

    fun setRepeatCount(count: Int) {
        prefsStore.setRepeatCount(count)
        player.updateRuntimeSettings(
            repeatTarget = count,
            speed = preferences.value.playbackSpeed,
            singleAyahOnly = preferences.value.singleAyahMode,
            stopAtEndOfSurah = preferences.value.sleepTimer == SleepTimerOption.END_OF_SURAH
        )
    }

    fun cycleRepeatCount() {
        val opts = QuranConstants.REPEAT_OPTIONS
        setRepeatCount(opts[(opts.indexOf(preferences.value.repeatCount) + 1) % opts.size])
    }

    fun setPlaybackSpeed(speed: Float) {
        prefsStore.setPlaybackSpeed(speed)
        player.updateRuntimeSettings(
            repeatTarget = preferences.value.repeatCount,
            speed = speed,
            singleAyahOnly = preferences.value.singleAyahMode,
            stopAtEndOfSurah = preferences.value.sleepTimer == SleepTimerOption.END_OF_SURAH
        )
    }

    fun cyclePlaybackSpeed() {
        val opts = QuranConstants.SPEED_OPTIONS
        setPlaybackSpeed(opts[(opts.indexOf(preferences.value.playbackSpeed) + 1) % opts.size])
    }

    fun setSleepTimer(option: SleepTimerOption) {
        prefsStore.setSleepTimer(option)
        player.updateRuntimeSettings(
            repeatTarget = preferences.value.repeatCount,
            speed = preferences.value.playbackSpeed,
            singleAyahOnly = preferences.value.singleAyahMode,
            stopAtEndOfSurah = option == SleepTimerOption.END_OF_SURAH
        )
        restartSleepTimer(option)
    }

    private fun restartSleepTimer(option: SleepTimerOption) {
        sleepTimerJob?.cancel()
        if (!player.isActive() || option.minutes <= 0) {
            player.updateSleepRemaining(0)
            return
        }
        sleepTimerJob = viewModelScope.launch {
            var remaining = option.minutes * 60
            while (remaining > 0 && player.isActive()) {
                player.updateSleepRemaining(remaining)
                delay(1_000L)
                remaining--
            }
            if (remaining <= 0 && player.isActive()) {
                player.stop("স্লিপ টাইমার শেষে অডিও বন্ধ করা হয়েছে।")
            }
        }
    }

    // ---- Audio Playback ----
    fun playAyah(surahId: Int, ayahNum: Int, singleOnlyOverride: Boolean? = null) {
        val surah = getSurah(surahId) ?: return
        val prefs = preferences.value
        val singleMode = singleOnlyOverride ?: prefs.singleAyahMode
        if (singleOnlyOverride != null && singleOnlyOverride != prefs.singleAyahMode) {
            prefsStore.setSingleAyahMode(singleOnlyOverride)
        }
        player.playArabicAyah(
            surah = surahId,
            surahNameBn = surah.bn,
            ayah = ayahNum.coerceIn(1, surah.count),
            count = surah.count,
            reciterId = prefs.reciterId,
            repeatTarget = prefs.repeatCount,
            speed = prefs.playbackSpeed,
            singleAyahOnly = singleMode,
            stopAtEndOfSurah = prefs.sleepTimer == SleepTimerOption.END_OF_SURAH
        )
        restartSleepTimer(prefs.sleepTimer)
    }

    fun playBanglaSurahAudio(surahId: Int) {
        val surah = getSurah(surahId) ?: return
        val app = getApplication<Application>()
        viewModelScope.launch {
            // If downloaded locally, play immediately offline without waiting for catalog API
            val localExists = QuranPlayer.isBanglaSurahDownloaded(app, surahId)
            val remoteUrl = if (localExists) {
                ""
            } else {
                val catalog = ensureBanglaCatalogLoaded() ?: run {
                    _toastEvents.trySend("বাংলা অডিও তালিকা লোড করা যায়নি। ইন্টারনেট সংযোগ দেখুন।")
                    return@launch
                }
                catalog[surahId]?.url ?: run {
                    _toastEvents.trySend("এই সূরার বাংলা অডিও পাওয়া যায়নি।")
                    return@launch
                }
            }
            player.playBanglaSurah(
                surah = surahId,
                surahNameBn = surah.bn,
                remoteUrl = remoteUrl,
                speed = preferences.value.playbackSpeed
            )
            restartSleepTimer(preferences.value.sleepTimer)
        }
    }

    fun togglePauseResume() = player.togglePauseResume()
    fun seekTo(positionMs: Int) = player.seekTo(positionMs)

    fun stopPlayback() {
        sleepTimerJob?.cancel()
        if (player.isActive()) player.stop()
    }

    // ---- Tafsir & Shaan-e-Nuzul ----
    suspend fun fetchAyahTafsir(slug: String, surahId: Int, ayahNum: Int): String? {
        return try {
            val text = tafsirRepo.getAyahTafsir(slug, surahId, ayahNum)
            refreshStorageStats()
            text
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Reads Shaan-e-Nuzul / Surah revelation context strictly from offline storage.
     * Never downloads automatically and never fabricates missing entries.
     */
    suspend fun loadLocalShaneNuzul(surahId: Int): List<NuzulSectionResult> {
        return withContext(Dispatchers.IO) {
            QuranConstants.VERIFIED_NUZUL_EDITIONS.map { edition ->
                val downloaded = tafsirRepo.hasDownloadedSurah(edition.slug, surahId)
                val entries = if (!downloaded) {
                    emptyList()
                } else if (edition.isTafsirIntro) {
                    val intro = tafsirRepo.getLocalAyahText(edition.slug, surahId, 1)
                    if (intro != null) listOf(1 to intro) else emptyList()
                } else {
                    tafsirRepo.getLocalSurahEntries(edition.slug, surahId)
                }
                NuzulSectionResult(
                    edition = edition,
                    isDownloaded = downloaded,
                    entries = entries
                )
            }
        }
    }

    fun downloadTafsirEdition(slug: String) {
        downloadJsonCollection(slug, allowNotFound = false)
    }

    fun downloadNuzulEdition(slug: String) {
        val isTafsirIntro = QuranConstants.VERIFIED_NUZUL_EDITIONS.firstOrNull { it.slug == slug }?.isTafsirIntro == true
        downloadJsonCollection(slug, allowNotFound = !isTafsirIntro)
    }

    private fun downloadJsonCollection(slug: String, allowNotFound: Boolean) {
        if (_tafsirDownloadState.value.isDownloading) {
            _toastEvents.trySend("একটি ডাউনলোড ইতিমধ্যে চলছে")
            return
        }
        val app = getApplication<Application>()
        if (!DownloadEngine.hasEnoughStorage(File(app.filesDir, "tafsir"), 25L * 1024L * 1024L)) {
            val avail = DownloadEngine.availableSpaceMb(app.filesDir)
            _toastEvents.trySend("পর্যাপ্ত স্টোরেজ নেই (খালি: ${avail}MB)। কিছু জায়গা খালি করে চেষ্টা করুন।")
            return
        }
        val title = QuranConstants.VERIFIED_TAFSIRS.firstOrNull { it.slug == slug }?.nameBn
            ?: QuranConstants.VERIFIED_NUZUL_EDITIONS.firstOrNull { it.slug == slug }?.titleBn
            ?: slug
        _toastEvents.trySend("$title দ্রুত ডাউনলোড শুরু হলো")
        _tafsirDownloadState.value = TafsirDownloadState(
            isDownloading = true,
            slug = slug,
            completedSurahs = 0,
            totalSurahs = 114
        )
        tafsirDownloadJob = viewModelScope.launch {
            val message = withContext(Dispatchers.IO) {
                try {
                    val semaphore = Semaphore(6)
                    val doneCount = AtomicInteger(0)
                    val addedBytes = AtomicLong(0L)
                    val lastUpdateMs = AtomicLong(0L)

                    coroutineScope {
                        (1..114).map { surahId ->
                            async {
                                semaphore.withPermit {
                                    coroutineContext.ensureActive()
                                    val (_, bytes) = tafsirRepo.downloadSurahTafsirWithBytes(
                                        slug = slug,
                                        surahId = surahId,
                                        allowNotFound = allowNotFound
                                    )
                                    addedBytes.addAndGet(bytes)
                                    val done = doneCount.incrementAndGet()
                                    val now = System.currentTimeMillis()
                                    val prev = lastUpdateMs.get()
                                    if (done == 114 || now - prev >= 120L) {
                                        lastUpdateMs.set(now)
                                        _tafsirDownloadState.value = _tafsirDownloadState.value.copy(
                                            completedSurahs = done
                                        )
                                    }
                                }
                            }
                        }.awaitAll()
                    }
                    statsCache.recordTafsirEdition(slug, 114, addedBytes.get())
                    _tafsirDownloadedCounts.value = _tafsirDownloadedCounts.value + (slug to 114)
                    _totalTafsirBytes.value = statsCache.getTotalTafsirBytes()
                    "$title অফলাইনে প্রস্তুত!"
                } catch (_: CancellationException) {
                    statsCache.invalidateTafsir()
                    "ডাউনলোড বাতিল করা হয়েছে।"
                } catch (_: Exception) {
                    statsCache.invalidateTafsir()
                    "ডাউনলোড সম্পূর্ণ হয়নি। ইন্টারনেট সংযোগ দেখুন।"
                }
            }
            _tafsirDownloadState.value = TafsirDownloadState()
            refreshStorageStats(forceScan = false)
            _toastEvents.trySend(message)
        }
    }

    fun cancelTafsirDownload() {
        tafsirDownloadJob?.cancel()
    }

    fun deleteTafsirEdition(slug: String) {
        viewModelScope.launch(Dispatchers.IO) {
            tafsirRepo.deleteEdition(slug)
            statsCache.invalidateTafsir()
            refreshStorageStats(forceScan = true)
            _toastEvents.trySend("অফলাইন ক্যাশ মুছে ফেলা হয়েছে")
        }
    }

    // ---- Bangla Audio Catalog ----
    fun loadBanglaCatalogIfNeeded(forceRefresh: Boolean = false) {
        if (_banglaCatalogLoading.value) return
        if (!forceRefresh && _banglaCatalog.value.size >= 114) return
        viewModelScope.launch {
            _banglaCatalogLoading.value = true
            try {
                _banglaCatalog.value = banglaCatalogRepo.getCatalog(forceRefresh)
            } catch (_: Exception) {
                _toastEvents.trySend("বাংলা অডিও তালিকা লোড করা যায়নি। ইন্টারনেট সংযোগ দেখুন।")
            } finally {
                _banglaCatalogLoading.value = false
            }
        }
    }

    private suspend fun ensureBanglaCatalogLoaded(): Map<Int, BanglaSurahAudioEntry>? {
        if (_banglaCatalog.value.size >= 114) return _banglaCatalog.value
        return try {
            val loaded = banglaCatalogRepo.getCatalog(false)
            _banglaCatalog.value = loaded
            loaded
        } catch (_: Exception) {
            null
        }
    }

    // ---- Storage & Downloads ----
    fun refreshStorageStats(forceScan: Boolean = false) {
        val surahs = (_loadState.value as? DataLoadState.Ready)?.surahs ?: return
        val app = getApplication<Application>()
        val reciterId = preferences.value.reciterId
        viewModelScope.launch(Dispatchers.IO) {
            val audioReady = !forceScan && statsCache.isInitializedFor(reciterId)
            val tafsirReady = !forceScan && statsCache.isTafsirInitialized()

            if (audioReady) {
                _arabicDownloadedCounts.value = statsCache.getArabicCounts(reciterId)
                _banglaDownloadedSurahs.value = statsCache.getBanglaSurahs()
                _totalAudioBytes.value = statsCache.getTotalAudioBytes()
            } else {
                val arMap = HashMap<Int, Int>(surahs.size)
                val bnSet = HashSet<Int>()
                for (s in surahs) {
                    val arCount = QuranPlayer.countDownloadedArabicAyahs(app, reciterId, s.id, s.count)
                    if (arCount > 0) arMap[s.id] = arCount
                    if (QuranPlayer.isBanglaSurahDownloaded(app, s.id)) bnSet.add(s.id)
                }
                val audioBytes = QuranPlayer.calculateTotalAudioBytes(app)
                statsCache.saveFullAudioSnapshot(reciterId, arMap, bnSet, audioBytes)
                _arabicDownloadedCounts.value = arMap
                _banglaDownloadedSurahs.value = bnSet
                _totalAudioBytes.value = audioBytes
            }

            if (tafsirReady) {
                _tafsirDownloadedCounts.value = statsCache.getTafsirCounts()
                _totalTafsirBytes.value = statsCache.getTotalTafsirBytes()
            } else {
                val tafsirMap = HashMap<String, Int>()
                val allSlugs = (QuranConstants.VERIFIED_TAFSIRS.map { it.slug } +
                    QuranConstants.VERIFIED_NUZUL_EDITIONS.map { it.slug }).distinct()
                for (slug in allSlugs) {
                    val count = tafsirRepo.countDownloadedSurahs(slug)
                    if (count > 0) tafsirMap[slug] = count
                }
                val tafsirBytes = tafsirRepo.calculateTotalTafsirBytes()
                statsCache.saveFullTafsirSnapshot(tafsirMap, tafsirBytes)
                _tafsirDownloadedCounts.value = tafsirMap
                _totalTafsirBytes.value = tafsirBytes
            }

            refreshReciterSizes()
        }
    }

    fun refreshReciterSizes() {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val map = HashMap<String, Long>(QuranConstants.VERIFIED_RECITERS.size)
            for (r in QuranConstants.VERIFIED_RECITERS) {
                val sz = QuranPlayer.calculateReciterBytes(app, r.id)
                if (sz > 0L) map[r.id] = sz
            }
            _reciterSizes.value = map
        }
    }

    fun deleteReciterAudio(reciterId: String) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            QuranPlayer.deleteAllAudio(app, AudioTrack.ARABIC, reciterId)
            statsCache.invalidateAudio()
            refreshStorageStats(forceScan = true)
            val name = QuranConstants.VERIFIED_RECITERS.firstOrNull { it.id == reciterId }?.nameBn ?: reciterId
            _toastEvents.trySend("$name-এর সকল ডাউনলোড করা অডিও মুছে ফেলা হয়েছে")
        }
    }

    fun downloadSurahAudio(track: AudioTrack, surahId: Int) {
        val app = getApplication<Application>()
        if (_downloadState.value.isDownloading) {
            _toastEvents.trySend(app.getString(R.string.download_in_progress))
            return
        }
        val surah = getSurah(surahId) ?: return
        val reciterId = preferences.value.reciterId

        if (track == AudioTrack.BANGLA) {
            if (!DownloadEngine.hasEnoughStorage(File(app.filesDir, "audio"), 25L * 1024L * 1024L)) {
                val avail = DownloadEngine.availableSpaceMb(app.filesDir)
                _toastEvents.trySend("পর্যাপ্ত স্টোরেজ নেই (খালি: ${avail}MB)।")
                return
            }
            downloadJob = viewModelScope.launch {
                val catalog = ensureBanglaCatalogLoaded() ?: run {
                    _toastEvents.trySend("বাংলা অডিও তালিকা লোড করা যায়নি।")
                    return@launch
                }
                val entry = catalog[surahId] ?: return@launch
                _toastEvents.trySend("সূরা ${surah.bn} (বাংলা অডিও) ডাউনলোড শুরু হলো")
                _downloadState.value = DownloadState(
                    isDownloading = true,
                    track = AudioTrack.BANGLA,
                    activeSurahId = surahId,
                    isAllQuran = false,
                    completedFiles = 0,
                    totalFiles = 100
                )
                val lastUpdateMs = AtomicLong(0L)
                val startMs = System.currentTimeMillis()
                val msg = withContext(Dispatchers.IO) {
                    try {
                        val addedBytes = QuranPlayer.downloadBanglaSurah(app, surahId, entry.url) { got, total ->
                            val now = System.currentTimeMillis()
                            if (got == total || now - lastUpdateMs.get() >= 200L) {
                                lastUpdateMs.set(now)
                                val pct = if (total > 0) ((got * 100) / total).toInt().coerceIn(0, 100) else 0
                                val elapsedSec = ((now - startMs).coerceAtLeast(250L)) / 1000.0
                                val bps = (got / elapsedSec).toLong()
                                val eta = if (total > 0 && bps > 0) ((total - got) / bps).coerceAtLeast(0L) else -1L
                                _downloadState.value = _downloadState.value.copy(
                                    completedFiles = pct,
                                    bytesPerSecond = bps,
                                    etaSeconds = eta
                                )
                            }
                        }
                        statsCache.recordBanglaSurah(surahId, addedBytes)
                        _banglaDownloadedSurahs.value = _banglaDownloadedSurahs.value + surahId
                        _totalAudioBytes.value = statsCache.getTotalAudioBytes()
                        "সূরা ${surah.bn} (বাংলা অডিও) অফলাইনে প্রস্তুত"
                    } catch (_: CancellationException) {
                        "ডাউনলোড বিরতি/বাতিল হয়েছে — পরে আবার শুরু করলে আগের জায়গা থেকেই চলবে।"
                    } catch (_: Exception) {
                        app.getString(R.string.download_failed)
                    }
                }
                _downloadState.value = DownloadState()
                refreshStorageStats(forceScan = false)
                _toastEvents.trySend(msg)
            }
            return
        }

        downloadArabicSurahList(listOf(surah), "সূরা ${surah.bn} (আরবি)", isAllQuran = false)
    }

    fun downloadStarterArabicPack() {
        val app = getApplication<Application>()
        if (_downloadState.value.isDownloading) {
            _toastEvents.trySend(app.getString(R.string.download_in_progress))
            return
        }
        val surahs = (_loadState.value as? DataLoadState.Ready)?.surahs ?: return
        val targets = listOf(surahs[0]) + surahs.filter { it.id >= 78 }
        downloadArabicSurahList(targets, "সূরা ফাতিহা ও ৩০তম পারা (আমপারা)", isAllQuran = true)
    }

    fun downloadAllQuranAudio(track: AudioTrack) {
        val app = getApplication<Application>()
        if (_downloadState.value.isDownloading) {
            _toastEvents.trySend(app.getString(R.string.download_in_progress))
            return
        }
        val surahs = (_loadState.value as? DataLoadState.Ready)?.surahs ?: return

        if (track == AudioTrack.BANGLA) {
            if (!DownloadEngine.hasEnoughStorage(File(app.filesDir, "audio"), 200L * 1024L * 1024L)) {
                val avail = DownloadEngine.availableSpaceMb(app.filesDir)
                _toastEvents.trySend("পর্যাপ্ত স্টোরেজ নেই (খালি: ${avail}MB)। অন্তত 200MB খালি রাখুন।")
                return
            }
            downloadJob = viewModelScope.launch {
                val catalog = ensureBanglaCatalogLoaded() ?: run {
                    _toastEvents.trySend("বাংলা অডিও তালিকা লোড করা যায়নি।")
                    return@launch
                }
                _toastEvents.trySend("সম্পূর্ণ কুরআন (বাংলা অডিও) দ্রুত ডাউনলোড শুরু হলো")
                _downloadState.value = DownloadState(
                    isDownloading = true,
                    track = AudioTrack.BANGLA,
                    activeSurahId = 1,
                    isAllQuran = true,
                    completedFiles = 0,
                    totalFiles = surahs.size
                )
                val msg = withContext(Dispatchers.IO) {
                    try {
                        // Gentle 2x parallel download with automatic Range resume per surah
                        val semaphore = Semaphore(2)
                        val doneCount = AtomicInteger(0)
                        coroutineScope {
                            surahs.mapNotNull { surah ->
                                val entry = catalog[surah.id] ?: return@mapNotNull null
                                async {
                                    semaphore.withPermit {
                                        coroutineContext.ensureActive()
                                        _downloadState.value = _downloadState.value.copy(activeSurahId = surah.id)
                                        val addedBytes = QuranPlayer.downloadBanglaSurah(app, surah.id, entry.url)
                                        statsCache.recordBanglaSurah(surah.id, addedBytes)
                                        _banglaDownloadedSurahs.value = _banglaDownloadedSurahs.value + surah.id
                                        _totalAudioBytes.value = statsCache.getTotalAudioBytes()
                                        val done = doneCount.incrementAndGet()
                                        _downloadState.value = _downloadState.value.copy(completedFiles = done)
                                    }
                                }
                            }.awaitAll()
                        }
                        "সম্পূর্ণ কুরআন (বাংলা অডিও) অফলাইনে প্রস্তুত"
                    } catch (_: CancellationException) {
                        "ডাউনলোড বিরতি হয়েছে — আবার শুরু করলে বাকিগুলো থেকে চলবে।"
                    } catch (_: Exception) {
                        statsCache.invalidateAudio()
                        app.getString(R.string.download_failed)
                    }
                }
                _downloadState.value = DownloadState()
                refreshStorageStats(forceScan = false)
                _toastEvents.trySend(msg)
            }
            return
        }

        downloadArabicSurahList(surahs, "সম্পূর্ণ কুরআন (আরবি)", isAllQuran = true)
    }

    private fun downloadArabicSurahList(
        targets: List<Surah>,
        label: String,
        isAllQuran: Boolean = true
    ) {
        val app = getApplication<Application>()
        val reciterId = preferences.value.reciterId
        val totalAyahs = targets.sumOf { it.count }
        val estMinBytes = if (totalAyahs > 1000) 200L * 1024L * 1024L else 15L * 1024L * 1024L
        if (!DownloadEngine.hasEnoughStorage(File(app.filesDir, "audio"), estMinBytes)) {
            val avail = DownloadEngine.availableSpaceMb(app.filesDir)
            _toastEvents.trySend("পর্যাপ্ত স্টোরেজ নেই (খালি: ${avail}MB)। কিছু জায়গা খালি করুন।")
            return
        }
        _toastEvents.trySend("$label দ্রুত ডাউনলোড শুরু হলো")
        _downloadState.value = DownloadState(
            isDownloading = true,
            track = AudioTrack.ARABIC,
            activeSurahId = targets.firstOrNull()?.id ?: 1,
            isAllQuran = isAllQuran,
            completedFiles = 0,
            totalFiles = totalAyahs
        )
        downloadJob = viewModelScope.launch {
            val resultMsg = withContext(Dispatchers.IO) {
                try {
                    // 6x parallel coroutine downloads with automatic retry & 64KB buffer
                    val semaphore = Semaphore(6)
                    val doneAyahs = AtomicInteger(0)
                    val totalAddedBytes = AtomicLong(0L)
                    val lastUpdateMs = AtomicLong(0L)
                    val startMs = System.currentTimeMillis()
                    for (surah in targets) {
                        coroutineContext.ensureActive()
                        _downloadState.value = _downloadState.value.copy(activeSurahId = surah.id)
                        val surahAddedBytes = AtomicLong(0L)
                        coroutineScope {
                            (1..surah.count).map { ayahNum ->
                                async {
                                    semaphore.withPermit {
                                        coroutineContext.ensureActive()
                                        val bytes = QuranPlayer.downloadArabicAyah(app, reciterId, surah.id, ayahNum)
                                        surahAddedBytes.addAndGet(bytes)
                                        totalAddedBytes.addAndGet(bytes)
                                        val done = doneAyahs.incrementAndGet()
                                        val now = System.currentTimeMillis()
                                        if (done == totalAyahs || now - lastUpdateMs.get() >= 200L) {
                                            lastUpdateMs.set(now)
                                            val elapsedSec = ((now - startMs).coerceAtLeast(300L)) / 1000.0
                                            val bps = (totalAddedBytes.get() / elapsedSec).toLong()
                                            val ratePerSec = done / elapsedSec
                                            val eta = if (ratePerSec > 0.05) ((totalAyahs - done) / ratePerSec).toLong().coerceAtLeast(0L) else -1L
                                            _downloadState.value = _downloadState.value.copy(
                                                completedFiles = done,
                                                bytesPerSecond = bps,
                                                etaSeconds = eta
                                            )
                                        }
                                    }
                                }
                            }.awaitAll()
                        }
                        statsCache.recordArabicSurah(reciterId, surah.id, surah.count, surahAddedBytes.get())
                        _arabicDownloadedCounts.value =
                            _arabicDownloadedCounts.value + (surah.id to surah.count)
                        _totalAudioBytes.value = statsCache.getTotalAudioBytes()
                    }
                    "$label অফলাইনে প্রস্তুত!"
                } catch (_: CancellationException) {
                    statsCache.invalidateAudio()
                    "ডাউনলোড বাতিল করা হয়েছে।"
                } catch (_: Exception) {
                    statsCache.invalidateAudio()
                    app.getString(R.string.download_failed)
                }
            }
            _downloadState.value = DownloadState()
            refreshStorageStats(forceScan = false)
            _toastEvents.trySend(resultMsg)
        }
    }

    fun cancelDownload() { downloadJob?.cancel() }

    fun deleteSurahAudio(track: AudioTrack, surahId: Int) {
        val surah = getSurah(surahId) ?: return
        val app = getApplication<Application>()
        val reciterId = preferences.value.reciterId
        viewModelScope.launch(Dispatchers.IO) {
            QuranPlayer.deleteSurahAudio(app, track, reciterId, surahId, surah.count)
            statsCache.invalidateAudio()
            refreshStorageStats(forceScan = true)
            _toastEvents.trySend("সূরা ${surah.bn}-এর অডিও মুছে ফেলা হয়েছে")
        }
    }

    fun deleteAllAudio(track: AudioTrack) {
        val app = getApplication<Application>()
        val reciterId = preferences.value.reciterId
        viewModelScope.launch(Dispatchers.IO) {
            QuranPlayer.deleteAllAudio(app, track, reciterId)
            statsCache.invalidateAudio()
            refreshStorageStats(forceScan = true)
            val label = if (track == AudioTrack.ARABIC) "আরবি" else "বাংলা"
            _toastEvents.trySend("সকল $label অডিও মুছে ফেলা হয়েছে")
        }
    }

    // ---- Reminders & Loud Alarm ----
    fun saveReminder(reminder: QuranReminder) {
        val app = getApplication<Application>()
        reminderStore.save(reminder)
        ReminderScheduler.schedule(app, reminder)
        triggerAutoBackupSync()
    }

    fun deleteReminder(id: Int) {
        val app = getApplication<Application>()
        ReminderScheduler.cancel(app, id)
        reminderStore.delete(id)
        triggerAutoBackupSync()
    }

    fun downloadAlarmAyah(surahId: Int, ayahNum: Int) {
        val app = getApplication<Application>()
        val reciterId = preferences.value.reciterId
        viewModelScope.launch(Dispatchers.IO) {
            try {
                QuranPlayer.downloadArabicAyah(app, reciterId, surahId, ayahNum)
                refreshStorageStats()
                _toastEvents.trySend("অ্যালার্ম আয়াত (${QuranText.bnNum(surahId)}:${QuranText.bnNum(ayahNum)}) অফলাইনে ডাউনলোড হয়েছে")
            } catch (_: Exception) {
                _toastEvents.trySend("অ্যালার্ম আয়াত ডাউনলোড হয়নি। ইন্টারনেট সংযোগ দেখুন।")
            }
        }
    }

    // ---- In-App Version Control & GitHub Releases Update ----
    fun checkForUpdates() {
        if (_updateState.value is AppUpdateState.Checking || _updateState.value is AppUpdateState.Downloading) return
        _updateState.value = AppUpdateState.Checking
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            try {
                val release = UpdateChecker.fetchLatestRelease()
                if (release.versionName.equals("latest", ignoreCase = true) ||
                    UpdateChecker.isNewerVersion(release.versionName, currentVersionName)
                ) {
                    _updateState.value = AppUpdateState.UpdateAvailable(currentVersionName, release)
                } else {
                    _updateState.value = AppUpdateState.UpToDate(currentVersionName, release)
                }
            } catch (e: Exception) {
                _updateState.value = AppUpdateState.Error(
                    e.message ?: "আপডেট চেক করা যায়নি। সরাসরি ডাউনলোড বোতামে চাপ দিন।"
                )
            }
        }
    }

    fun downloadLatestDirectly() {
        if (_updateState.value is AppUpdateState.Downloading) return
        _updateState.value = AppUpdateState.Checking
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            try {
                val release = UpdateChecker.fetchLatestRelease()
                downloadUpdate(release)
            } catch (_: Exception) {
                downloadUpdate(
                    ReleaseInfo(
                        versionName = "latest",
                        tagName = "latest",
                        releaseNotes = "",
                        apkUrl = UpdateChecker.DIRECT_LATEST_APK_URL,
                        apkSizeBytes = 0L,
                        htmlUrl = "https://github.com/gh-builder-android/Quran/releases/latest"
                    )
                )
            }
        }
    }

    fun downloadUpdate(release: ReleaseInfo) {
        val url = release.apkUrl
        if (url.isNullOrBlank()) {
            _updateState.value = AppUpdateState.Error("এই রিলিজে কোনো APK ফাইল পাওয়া যায়নি।")
            return
        }
        val app = getApplication<Application>()
        _updateState.value = AppUpdateState.Downloading(release, 0, 0L, release.apkSizeBytes)
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            try {
                val file = UpdateChecker.downloadApk(app, url) { pct, received, total ->
                    _updateState.value = AppUpdateState.Downloading(
                        release = release,
                        percent = pct,
                        receivedBytes = received,
                        totalBytes = if (total > 0) total else release.apkSizeBytes
                    )
                }
                _updateState.value = AppUpdateState.ReadyToInstall(release, file)
            } catch (_: CancellationException) {
                _updateState.value = AppUpdateState.Idle
            } catch (e: Exception) {
                _updateState.value = AppUpdateState.Error(e.message ?: "APK ডাউনলোড ব্যর্থ হয়েছে।")
            }
        }
    }

    fun installDownloadedUpdate(file: File) {
        val app = getApplication<Application>()
        if (!UpdateChecker.canInstallPackages(app)) {
            _toastEvents.trySend("আপডেট ইনস্টল করতে অজানা অ্যাপ ইনস্টল করার অনুমতি দিন")
            try {
                UpdateChecker.openInstallPermissionSettings(app)
            } catch (_: Exception) {
                _toastEvents.trySend("সেটিংস ওপেন করা যায়নি")
            }
            return
        }
        try {
            UpdateChecker.launchApkInstaller(app, file)
            _updateState.value = AppUpdateState.Idle
        } catch (e: Exception) {
            _updateState.value = AppUpdateState.Error(e.message ?: "ইনস্টলার চালু করা যায়নি।")
        }
    }

    fun dismissUpdateDialog() {
        if (_updateState.value is AppUpdateState.Downloading) {
            updateJob?.cancel()
        }
        _updateState.value = AppUpdateState.Idle
    }

    fun loadLicenses() {
        if (_licensesText.value != null) return
        viewModelScope.launch {
            _licensesText.value = repository.loadLicensesText()
        }
    }

    fun emitToast(message: String) { _toastEvents.trySend(message) }

    override fun onCleared() {
        sleepTimerJob?.cancel()
        downloadJob?.cancel()
        tafsirDownloadJob?.cancel()
        updateJob?.cancel()
        // Do NOT stop player here — background playback stays alive via QuranAudioService!
        if (player.toastListener != null) {
            player.toastListener = null
        }
        player.onArabicSurahComplete = null
        player.onBanglaSurahComplete = null
        super.onCleared()
    }
}
