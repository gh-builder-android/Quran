package com.quran.arabic.bangla.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AudioTrack
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.QuranConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Process-wide singleton holder so QuranPlayer stays alive when the app moves to the background
 * and stays synchronized between QuranAudioService and Jetpack Compose UI.
 */
object QuranPlayerHolder {
    @Volatile
    private var instance: QuranPlayer? = null

    fun get(context: Context): QuranPlayer {
        return instance ?: synchronized(this) {
            instance ?: QuranPlayer(context.applicationContext).also { instance = it }
        }
    }
}

/**
 * Plays Quran audio with background playback support via QuranAudioService:
 * - Ayah-by-ayah Arabic recitations from EveryAyah (6 verified reciters)
 * - Full-surah Bangla translation audio from Internet Archive (Al-Afasy + Bangla translation)
 * Supports single-ayah mode, continuous auto-advance, pause/resume, seek, speed, repeat, and wake lock.
 */
class QuranPlayer(context: Context) : AudioManager.OnAudioFocusChangeListener {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var wakeLock: PowerManager.WakeLock? = null
    private var focusRequest: AudioFocusRequest? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false

    private var currentSurah: Int = 0
    private var currentSurahNameBn: String = ""
    private var currentAyah: Int = 0
    private var lastAyah: Int = 0
    private var activeReciterId: String = QuranConstants.DEFAULT_RECITER_ID
    private var activeRepeatTarget: Int = 1
    private var currentRepeatCount: Int = 1
    private var activeSpeed: Float = 1.0f
    private var isBanglaSurahMode: Boolean = false
    private var isSingleAyahMode: Boolean = false
    private var sleepAfterSurah: Boolean = false
    private var currentSleepSeconds: Int = 0

    var toastListener: ((String) -> Unit)? = null
    var onArabicSurahComplete: ((Int) -> Unit)? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    val surahDisplayName: String
        get() = currentSurahNameBn

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val progressUpdater = object : Runnable {
        override fun run() {
            val mp = mediaPlayer
            if (mp != null && isPrepared) {
                try {
                    val pos = mp.currentPosition.coerceAtLeast(0)
                    val dur = mp.duration.coerceAtLeast(0)
                    val cur = _state.value
                    if (cur.isPlaying) {
                        _state.value = cur.copy(positionMs = pos, durationMs = dur)
                    }
                } catch (_: IllegalStateException) {
                }
            }
            if (mediaPlayer != null && !_state.value.isPaused) {
                mainHandler.postDelayed(this, 500L)
            }
        }
    }

    fun isActive(): Boolean = mediaPlayer != null

    fun playArabicAyah(
        surah: Int,
        surahNameBn: String,
        ayah: Int,
        count: Int,
        reciterId: String,
        repeatTarget: Int,
        speed: Float,
        singleAyahOnly: Boolean,
        stopAtEndOfSurah: Boolean
    ) {
        currentSurah = surah
        currentSurahNameBn = surahNameBn
        currentAyah = ayah
        lastAyah = count
        activeReciterId = reciterId
        activeRepeatTarget = repeatTarget
        currentRepeatCount = 1
        activeSpeed = speed
        isSingleAyahMode = singleAyahOnly
        sleepAfterSurah = stopAtEndOfSurah
        isBanglaSurahMode = false
        startArabicPhase()
    }

    fun playBanglaSurah(
        surah: Int,
        surahNameBn: String,
        remoteUrl: String,
        speed: Float
    ) {
        currentSurah = surah
        currentSurahNameBn = surahNameBn
        currentAyah = 0
        lastAyah = 0
        activeSpeed = speed
        isBanglaSurahMode = true
        isSingleAyahMode = false
        releasePlayer()
        requestAudioFocus()
        acquireWakeLock()

        val local = banglaSurahFile(appContext, surah)
        val source = if (local.exists() && local.length() > 1000) local.absolutePath else remoteUrl

        val player = MediaPlayer().apply {
            setAudioAttributes(audioAttributes)
            setOnPreparedListener { mp ->
                isPrepared = true
                applySpeed(mp, activeSpeed)
                mp.start()
                val dur = try { mp.duration.coerceAtLeast(0) } catch (_: Exception) { 0 }
                _state.value = _state.value.copy(
                    isPlaying = true,
                    isPaused = false,
                    durationMs = dur,
                    positionMs = 0
                )
                startProgressPolling()
                QuranAudioService.sync(appContext)
            }
            setOnCompletionListener {
                stop()
            }
            setOnErrorListener { _, _, _ ->
                stop("বাংলা অডিও চালানো যায়নি। ইন্টারনেট সংযোগ দেখুন।")
                true
            }
        }
        mediaPlayer = player

        try {
            player.setDataSource(source)
            player.prepareAsync()
            _state.value = PlaybackState(
                isPlaying = true,
                isPaused = false,
                surah = surah,
                ayah = 0,
                isBanglaSurahAudio = true,
                isSingleAyah = false,
                sleepRemainingSeconds = currentSleepSeconds
            )
            QuranAudioService.sync(appContext)
        } catch (_: IOException) {
            stop("বাংলা অডিও চালানো যায়নি।")
        }
    }

    fun togglePauseResume() {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        try {
            if (mp.isPlaying) {
                mp.pause()
                stopProgressPolling()
                releaseWakeLock()
                _state.value = _state.value.copy(isPaused = true)
            } else {
                requestAudioFocus()
                acquireWakeLock()
                mp.start()
                _state.value = _state.value.copy(isPaused = false)
                startProgressPolling()
            }
            QuranAudioService.sync(appContext)
        } catch (_: IllegalStateException) {
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        try {
            val safe = positionMs.coerceIn(0, mp.duration.coerceAtLeast(0))
            mp.seekTo(safe)
            _state.value = _state.value.copy(positionMs = safe)
        } catch (_: IllegalStateException) {
        }
    }

    fun playPrevAyah() {
        if (isBanglaSurahMode || mediaPlayer == null) return
        if (currentAyah > 1) {
            currentAyah--
            currentRepeatCount = 1
            startArabicPhase()
        }
    }

    fun playNextAyah() {
        if (isBanglaSurahMode || mediaPlayer == null) return
        if (currentAyah < lastAyah) {
            currentAyah++
            currentRepeatCount = 1
            startArabicPhase()
        }
    }

    fun updateRuntimeSettings(
        repeatTarget: Int,
        speed: Float,
        singleAyahOnly: Boolean,
        stopAtEndOfSurah: Boolean
    ) {
        activeRepeatTarget = repeatTarget
        activeSpeed = speed
        isSingleAyahMode = singleAyahOnly
        sleepAfterSurah = stopAtEndOfSurah
        if (_state.value.isPlaying && !isBanglaSurahMode) {
            _state.value = _state.value.copy(isSingleAyah = singleAyahOnly)
        }
        val mp = mediaPlayer
        if (mp != null && isPrepared) applySpeed(mp, speed)
    }

    fun updateSleepRemaining(seconds: Int) {
        currentSleepSeconds = seconds
        val current = _state.value
        if (current.isPlaying) {
            _state.value = current.copy(sleepRemainingSeconds = seconds)
        }
    }

    private fun startArabicPhase() {
        releasePlayer()
        requestAudioFocus()
        acquireWakeLock()

        val local = arabicFile(appContext, activeReciterId, currentSurah, currentAyah)
        val source = when {
            local.exists() -> local.absolutePath
            activeReciterId == QuranConstants.DEFAULT_RECITER_ID &&
                legacyArabicFile(appContext, currentSurah, currentAyah).exists() ->
                legacyArabicFile(appContext, currentSurah, currentAyah).absolutePath
            else -> "${QuranConstants.EVERYAYAH_BASE_URL}$activeReciterId/${fileName(currentSurah, currentAyah)}"
        }

        val player = MediaPlayer().apply {
            setAudioAttributes(audioAttributes)
            setOnPreparedListener { mp ->
                isPrepared = true
                applySpeed(mp, activeSpeed)
                mp.start()
                val dur = try { mp.duration.coerceAtLeast(0) } catch (_: Exception) { 0 }
                _state.value = _state.value.copy(
                    isPlaying = true,
                    isPaused = false,
                    durationMs = dur,
                    positionMs = 0
                )
                startProgressPolling()
                QuranAudioService.sync(appContext)
            }
            setOnCompletionListener { advanceAfterAyah() }
            setOnErrorListener { _, _, _ ->
                stop(appContext.getString(R.string.audio_error_network))
                true
            }
        }
        mediaPlayer = player

        try {
            player.setDataSource(source)
            player.prepareAsync()
            _state.value = PlaybackState(
                isPlaying = true,
                isPaused = false,
                surah = currentSurah,
                ayah = currentAyah,
                isBanglaSurahAudio = false,
                isSingleAyah = isSingleAyahMode,
                currentRepeat = currentRepeatCount,
                sleepRemainingSeconds = currentSleepSeconds
            )
            QuranAudioService.sync(appContext)
        } catch (_: IOException) {
            stop(appContext.getString(R.string.audio_error_generic))
        }
    }

    private fun advanceAfterAyah() {
        if (isBanglaSurahMode) {
            stop()
            return
        }
        if (activeRepeatTarget == 0 || currentRepeatCount < activeRepeatTarget) {
            currentRepeatCount++
            startArabicPhase()
            return
        }
        currentRepeatCount = 1
        if (isSingleAyahMode) {
            stop()
            return
        }
        if (currentAyah < lastAyah) {
            currentAyah++
            startArabicPhase()
        } else {
            val finishedSurah = currentSurah
            val shouldStopAtEnd = sleepAfterSurah
            stop()
            if (shouldStopAtEnd) {
                notifyToast("সূরা শেষে অডিও বন্ধ করা হয়েছে।")
            } else if (finishedSurah in 1..114) {
                val callback = onArabicSurahComplete
                if (callback != null) {
                    mainHandler.post { callback(finishedSurah) }
                }
            }
        }
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mp.playbackParams = PlaybackParams().setSpeed(speed)
            }
        } catch (_: Exception) {
        }
    }

    fun stop(errorMessage: String? = null) {
        stopProgressPolling()
        releasePlayer()
        abandonAudioFocus()
        releaseWakeLock()
        currentSleepSeconds = 0
        _state.value = PlaybackState()
        QuranAudioService.stopService(appContext)
        if (errorMessage != null) notifyToast(errorMessage)
    }

    private fun startProgressPolling() {
        mainHandler.removeCallbacks(progressUpdater)
        mainHandler.post(progressUpdater)
    }

    private fun stopProgressPolling() {
        mainHandler.removeCallbacks(progressUpdater)
    }

    private fun releasePlayer() {
        isPrepared = false
        mediaPlayer?.let {
            try {
                it.reset()
            } catch (_: Exception) {
            }
            it.release()
        }
        mediaPlayer = null
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val wl = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Quran::AudioWakeLock")
        wl.setReferenceCounted(false)
        wl.acquire(4 * 60 * 60 * 1000L) // safety cap: 4 hours max
        wakeLock = wl
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            try {
                if (it.isHeld) it.release()
            } catch (_: Exception) {
            }
        }
        wakeLock = null
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(audioAttributes)
                .setOnAudioFocusChangeListener(this)
                .build()
            focusRequest = req
            audioManager.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(this)
        }
    }

    private fun notifyToast(message: String) {
        mainHandler.post { toastListener?.invoke(message) }
    }

    override fun onAudioFocusChange(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> if (mediaPlayer != null) stop()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (mediaPlayer != null && isPrepared && !_state.value.isPaused) {
                    togglePauseResume()
                }
            }
        }
    }

    companion object {
        fun fileName(surah: Int, ayah: Int): String =
            String.format(Locale.US, "%03d%03d.mp3", surah, ayah)

        fun surahFileName(surah: Int): String =
            String.format(Locale.US, "%03d.mp3", surah)

        fun legacyArabicFile(context: Context, surah: Int, ayah: Int): File =
            File(File(context.filesDir, "audio"), fileName(surah, ayah))

        fun arabicDir(context: Context, reciterId: String): File =
            File(File(context.filesDir, "audio"), reciterId)

        fun banglaDir(context: Context): File =
            File(File(context.filesDir, "audio"), "bangla_surah")

        fun arabicFile(context: Context, reciterId: String, surah: Int, ayah: Int): File =
            File(arabicDir(context, reciterId), fileName(surah, ayah))

        fun banglaSurahFile(context: Context, surah: Int): File =
            File(banglaDir(context), surahFileName(surah))

        fun countDownloadedArabicAyahs(
            context: Context,
            reciterId: String,
            surahId: Int,
            totalAyahs: Int
        ): Int {
            var count = 0
            for (a in 1..totalAyahs) {
                if (arabicFile(context, reciterId, surahId, a).exists() ||
                    (reciterId == QuranConstants.DEFAULT_RECITER_ID &&
                        legacyArabicFile(context, surahId, a).exists())
                ) {
                    count++
                }
            }
            return count
        }

        fun isBanglaSurahDownloaded(context: Context, surahId: Int): Boolean {
            val f = banglaSurahFile(context, surahId)
            return f.exists() && f.length() > 1000
        }

        fun calculateTotalAudioBytes(context: Context): Long {
            val root = File(context.filesDir, "audio")
            if (!root.exists()) return 0L
            return root.walkTopDown().filter { it.isFile && !it.name.endsWith(".part") && it.name.endsWith(".mp3") }
                .sumOf { it.length() }
        }

        fun deleteSurahAudio(context: Context, track: AudioTrack, reciterId: String, surahId: Int, totalAyahs: Int) {
            when (track) {
                AudioTrack.ARABIC -> {
                    for (a in 1..totalAyahs) {
                        arabicFile(context, reciterId, surahId, a).delete()
                        if (reciterId == QuranConstants.DEFAULT_RECITER_ID) {
                            legacyArabicFile(context, surahId, a).delete()
                        }
                    }
                }
                AudioTrack.BANGLA -> banglaSurahFile(context, surahId).delete()
            }
        }

        fun deleteAllAudio(context: Context, track: AudioTrack, reciterId: String) {
            when (track) {
                AudioTrack.ARABIC -> {
                    arabicDir(context, reciterId).deleteRecursively()
                    if (reciterId == QuranConstants.DEFAULT_RECITER_ID) {
                        val root = File(context.filesDir, "audio")
                        root.listFiles()?.filter { it.isFile && it.name.endsWith(".mp3") }?.forEach { it.delete() }
                    }
                }
                AudioTrack.BANGLA -> banglaDir(context).deleteRecursively()
            }
        }

        @Throws(IOException::class)
        fun downloadArabicAyah(context: Context, reciterId: String, surah: Int, ayah: Int) {
            val target = arabicFile(context, reciterId, surah, ayah)
            if (target.exists() && target.length() > 0) return
            if (reciterId == QuranConstants.DEFAULT_RECITER_ID &&
                legacyArabicFile(context, surah, ayah).exists()
            ) {
                return
            }
            downloadUrlToFile(
                "${QuranConstants.EVERYAYAH_BASE_URL}$reciterId/${fileName(surah, ayah)}",
                target
            )
        }

        @Throws(IOException::class)
        fun downloadBanglaSurah(
            context: Context,
            surah: Int,
            remoteUrl: String,
            onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
        ) {
            val target = banglaSurahFile(context, surah)
            if (target.exists() && target.length() > 1000) return
            downloadUrlToFile(remoteUrl, target, onProgress)
        }

        @Throws(IOException::class)
        private fun downloadUrlToFile(
            remoteUrl: String,
            target: File,
            onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
        ) {
            target.parentFile?.mkdirs()
            val part = File("${target.path}.part")
            val connection = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 45_000
                instanceFollowRedirects = true
            }
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("HTTP ${connection.responseCode}")
                }
                val expected = connection.contentLengthLong
                var received = 0L
                var lastReport = 0L
                connection.inputStream.use { input ->
                    FileOutputStream(part).use { output ->
                        val buffer = ByteArray(16_384)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            received += read
                            if (received - lastReport >= 65_536L || received == expected) {
                                onProgress(received, expected)
                                lastReport = received
                            }
                        }
                    }
                }
                if (expected >= 0 && received != expected) {
                    throw IOException("Incomplete download")
                }
                if (!part.renameTo(target)) {
                    throw IOException("Cannot save file")
                }
            } finally {
                part.delete()
                connection.disconnect()
            }
        }
    }
}
