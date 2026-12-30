package com.quran.arabic.bangla.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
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
 * Plays Quran audio:
 * - Ayah-by-ayah Arabic recitations from EveryAyah (6 verified reciters)
 * - Full-surah Bangla translation audio from Internet Archive (Al-Afasy + Bangla translation)
 */
class QuranPlayer(
    context: Context,
    private val onToast: (String) -> Unit
) : AudioManager.OnAudioFocusChangeListener {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var mediaPlayer: MediaPlayer? = null

    private var currentSurah: Int = 0
    private var currentAyah: Int = 0
    private var lastAyah: Int = 0
    private var activeReciterId: String = QuranConstants.DEFAULT_RECITER_ID
    private var activeRepeatTarget: Int = 1
    private var currentRepeatCount: Int = 1
    private var activeSpeed: Float = 1.0f
    private var isBanglaSurahMode: Boolean = false
    private var sleepAfterSurah: Boolean = false
    private var currentSleepSeconds: Int = 0

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    fun isActive(): Boolean = mediaPlayer != null

    fun playArabicAyah(
        surah: Int,
        ayah: Int,
        count: Int,
        reciterId: String,
        repeatTarget: Int,
        speed: Float,
        stopAtEndOfSurah: Boolean
    ) {
        currentSurah = surah
        currentAyah = ayah
        lastAyah = count
        activeReciterId = reciterId
        activeRepeatTarget = repeatTarget
        currentRepeatCount = 1
        activeSpeed = speed
        sleepAfterSurah = stopAtEndOfSurah
        isBanglaSurahMode = false
        startArabicPhase()
    }

    fun playBanglaSurah(
        surah: Int,
        remoteUrl: String,
        speed: Float
    ) {
        currentSurah = surah
        currentAyah = 0
        lastAyah = 0
        activeSpeed = speed
        isBanglaSurahMode = true
        releasePlayer()
        requestAudioFocus()

        val local = banglaSurahFile(appContext, surah)
        val source = if (local.exists() && local.length() > 1000) local.absolutePath else remoteUrl

        val player = MediaPlayer().apply {
            setAudioAttributes(audioAttributes)
            setOnPreparedListener { mp ->
                applySpeed(mp, activeSpeed)
                mp.start()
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
                surah = surah,
                ayah = 0,
                isBanglaSurahAudio = true,
                sleepRemainingSeconds = currentSleepSeconds
            )
        } catch (_: IOException) {
            stop("বাংলা অডিও চালানো যায়নি।")
        }
    }

    fun updateRuntimeSettings(
        repeatTarget: Int,
        speed: Float,
        stopAtEndOfSurah: Boolean
    ) {
        activeRepeatTarget = repeatTarget
        activeSpeed = speed
        sleepAfterSurah = stopAtEndOfSurah
        mediaPlayer?.let { applySpeed(it, speed) }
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
                applySpeed(mp, activeSpeed)
                mp.start()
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
                surah = currentSurah,
                ayah = currentAyah,
                isBanglaSurahAudio = false,
                currentRepeat = currentRepeatCount,
                sleepRemainingSeconds = currentSleepSeconds
            )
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
        if (currentAyah < lastAyah) {
            currentAyah++
            startArabicPhase()
        } else {
            stop()
            if (sleepAfterSurah) {
                onToast("সূরা শেষে অডিও বন্ধ করা হয়েছে।")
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
        releasePlayer()
        abandonAudioFocus()
        currentSleepSeconds = 0
        _state.value = PlaybackState()
        if (errorMessage != null) onToast(errorMessage)
    }

    private fun releasePlayer() {
        mediaPlayer?.let {
            try {
                it.reset()
            } catch (_: Exception) {
            }
            it.release()
        }
        mediaPlayer = null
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

    override fun onAudioFocusChange(focusChange: Int) {
        if (focusChange < 0 && mediaPlayer != null) stop()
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
