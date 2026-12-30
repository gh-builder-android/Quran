package com.quran.arabic.bangla.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState as PlatformPlaybackState
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.quran.arabic.bangla.MainActivity
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.QuranText

/**
 * Foreground media playback service so Arabic recitations and Bangla surah audio
 * keep playing smoothly when the user leaves the app or locks the screen.
 */
class QuranAudioService : Service() {

    private lateinit var player: QuranPlayer
    private lateinit var mediaSession: MediaSession
    private lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        player = QuranPlayerHolder.get(this)
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel()

        mediaSession = MediaSession(this, "QuranAudioSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    if (player.state.value.isPaused) player.togglePauseResume()
                }

                override fun onPause() {
                    if (player.state.value.isPlaying && !player.state.value.isPaused) {
                        player.togglePauseResume()
                    }
                }

                override fun onSkipToNext() {
                    player.playNextAyah()
                }

                override fun onSkipToPrevious() {
                    player.playPrevAyah()
                }

                override fun onStop() {
                    player.stop()
                }

                override fun onSeekTo(pos: Long) {
                    player.seekTo(pos.toInt())
                }
            })
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> player.togglePauseResume()
            ACTION_PREV -> player.playPrevAyah()
            ACTION_NEXT -> player.playNextAyah()
            ACTION_STOP -> {
                player.stop()
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val state = player.state.value
                if (!state.isPlaying) {
                    stopForegroundCompat()
                    stopSelf()
                    return START_NOT_STICKY
                }
                val notification = buildNotification(state)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            }
        }

        val current = player.state.value
        if (current.isPlaying) {
            val notification = buildNotification(current)
            notificationManager.notify(NOTIFICATION_ID, notification)
            updateMediaSession(current)
        }
        return START_NOT_STICKY
    }

    private fun updateMediaSession(state: PlaybackState) {
        val actions = PlatformPlaybackState.ACTION_PLAY_PAUSE or
            PlatformPlaybackState.ACTION_STOP or
            if (!state.isBanglaSurahAudio) {
                PlatformPlaybackState.ACTION_SKIP_TO_NEXT or PlatformPlaybackState.ACTION_SKIP_TO_PREVIOUS
            } else {
                PlatformPlaybackState.ACTION_SEEK_TO
            }

        val ps = PlatformPlaybackState.Builder()
            .setActions(actions)
            .setState(
                if (state.isPaused) PlatformPlaybackState.STATE_PAUSED else PlatformPlaybackState.STATE_PLAYING,
                state.positionMs.toLong(),
                1.0f
            )
            .build()
        mediaSession.setPlaybackState(ps)

        val title = buildTitle(state)
        val subtitle = buildSubtitle(state)
        val meta = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, subtitle)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, state.durationMs.toLong())
            .build()
        mediaSession.setMetadata(meta)
    }

    private fun buildTitle(state: PlaybackState): String {
        val name = player.surahDisplayName.ifBlank { QuranText.bnNum(state.surah) }
        return if (state.isBanglaSurahAudio) {
            "সূরা $name"
        } else {
            "সূরা $name · আয়াত ${QuranText.bnNum(state.ayah)}"
        }
    }

    private fun buildSubtitle(state: PlaybackState): String = when {
        state.isBanglaSurahAudio -> "বাংলা অনুবাদ অডিও"
        state.isSingleAyah -> "আরবি তেলাওয়াত (একক আয়াত)"
        else -> "আরবি তেলাওয়াত (ধারাবাহিক)"
    }

    private fun buildNotification(state: PlaybackState): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val togglePi = servicePendingIntent(1, ACTION_PLAY_PAUSE)
        val stopPi = servicePendingIntent(2, ACTION_STOP)
        val prevPi = servicePendingIntent(3, ACTION_PREV)
        val nextPi = servicePendingIntent(4, ACTION_NEXT)

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val pauseIcon = if (state.isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause
        val pauseLabel = if (state.isPaused) "চালু করুন" else "বিরতি"

        builder
            .setSmallIcon(R.drawable.ic_notification_quran)
            .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.ic_quran_logo))
            .setContentTitle(buildTitle(state))
            .setContentText(buildSubtitle(state))
            .setContentIntent(contentPi)
            .setOngoing(!state.isPaused)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)

        if (!state.isBanglaSurahAudio) {
            builder.addAction(
                Notification.Action.Builder(android.R.drawable.ic_media_previous, "আগের", prevPi).build()
            )
            builder.addAction(
                Notification.Action.Builder(pauseIcon, pauseLabel, togglePi).build()
            )
            builder.addAction(
                Notification.Action.Builder(android.R.drawable.ic_media_next, "পরের", nextPi).build()
            )
            builder.addAction(
                Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "বন্ধ", stopPi).build()
            )
            builder.setStyle(
                Notification.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
        } else {
            builder.addAction(
                Notification.Action.Builder(pauseIcon, pauseLabel, togglePi).build()
            )
            builder.addAction(
                Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "বন্ধ", stopPi).build()
            )
            builder.setStyle(
                Notification.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1)
            )
        }

        return builder.build()
    }

    private fun servicePendingIntent(reqCode: Int, action: String): PendingIntent {
        val intent = Intent(this, QuranAudioService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "কুরআন অডিও প্লেয়ার",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "ব্যাকগ্রাউন্ডে আরবি তেলাওয়াত ও বাংলা অনুবাদ অডিও চালানোর কন্ট্রোল"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    override fun onDestroy() {
        mediaSession.isActive = false
        mediaSession.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "quran_audio_playback"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_SYNC = "com.quran.arabic.bangla.action.SYNC"
        const val ACTION_PLAY_PAUSE = "com.quran.arabic.bangla.action.PLAY_PAUSE"
        const val ACTION_PREV = "com.quran.arabic.bangla.action.PREV"
        const val ACTION_NEXT = "com.quran.arabic.bangla.action.NEXT"
        const val ACTION_STOP = "com.quran.arabic.bangla.action.STOP"

        fun sync(context: Context) {
            val intent = Intent(context, QuranAudioService::class.java).apply {
                action = ACTION_SYNC
            }
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (_: Exception) {
                // Gracefully avoid crashing if background start is temporarily restricted
            }
        }

        fun stopService(context: Context) {
            try {
                context.stopService(Intent(context, QuranAudioService::class.java))
            } catch (_: Exception) {
            }
        }
    }
}
