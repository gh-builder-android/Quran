package com.quran.arabic.bangla.alarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.MainActivity
import com.quran.arabic.bangla.audio.QuranPlayer
import com.quran.arabic.bangla.data.PreferencesStore
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.ui.theme.QuranTheme
import java.util.Locale

class AlarmActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var activeReminderId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Quran::AlarmWakeLock").apply {
            setReferenceCounted(false)
            acquire(5 * 60 * 1000L)
        }

        activeReminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1)
        val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, false)
        val reminder = ReminderStore(this).getById(activeReminderId)
        val prefs = PreferencesStore(this).state.value

        startAlarmSound(reminder, prefs.reciterId)
        startVibration()

        val label = if (isTest) {
            "টেস্ট অ্যালার্ম (${reminder?.label ?: "সিস্টেম সাউন্ড"})"
        } else {
            reminder?.label ?: "কুরআন তিলাওয়াতের সময়"
        }
        val timeText = if (reminder != null) {
            QuranReminder.formatTimeDisplay(
                hour24 = reminder.hour,
                minute = reminder.minute,
                use24Hour = prefs.use24HourTime,
                useBanglaDigits = prefs.useBanglaDigits,
                includePeriodBn = true
            )
        } else ""
        val openSurahId = reminder?.openSurahId ?: 1

        setContent {
            QuranTheme(themeMode = prefs.themeMode) {
                AlarmScreenContent(
                    label = label,
                    timeText = timeText,
                    onReadQuran = {
                        stopAlarmAndDismissNotification()
                        val open = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra("open_surah_id", openSurahId)
                        }
                        startActivity(open)
                        finish()
                    },
                    onSnooze = {
                        if (activeReminderId > 0) {
                            ReminderScheduler.scheduleSnooze(this, activeReminderId, minutes = 5)
                        }
                        stopAlarmAndDismissNotification()
                        finish()
                    },
                    onDismiss = {
                        stopAlarmAndDismissNotification()
                        finish()
                    }
                )
            }
        }
    }

    private fun startAlarmSound(reminder: QuranReminder?, reciterId: String) {
        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val localQuranFile = if (reminder != null && reminder.soundType != AlarmSoundType.SYSTEM_ALARM) {
            val f = QuranPlayer.arabicFile(this, reciterId, reminder.soundSurah, reminder.soundAyah)
            if (f.exists() && f.length() > 500) f else null
        } else null

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(alarmAttrs)
                isLooping = true
                if (localQuranFile != null) {
                    setDataSource(localQuranFile.absolutePath)
                } else {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    setDataSource(this@AlarmActivity, uri)
                }
                prepare()
                start()
            }
        } catch (_: Exception) {
            // Fallback silently if device has no ringtone
        }
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val pattern = longArrayOf(0, 600, 400, 600)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0)
        }
    }

    private fun stopAlarmAndDismissNotification() {
        mediaPlayer?.let {
            try { it.stop() } catch (_: Exception) {}
            try { it.release() } catch (_: Exception) {}
        }
        mediaPlayer = null
        try { vibrator?.cancel() } catch (_: Exception) {}
        wakeLock?.let { try { if (it.isHeld) it.release() } catch (_: Exception) {} }
        wakeLock = null

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(AlarmReceiver.NOTIF_BASE_ID + (activeReminderId % 100))
    }

    override fun onDestroy() {
        stopAlarmAndDismissNotification()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_IS_TEST = "extra_is_test"
    }
}

@Composable
private fun AlarmScreenContent(
    label: String,
    timeText: String,
    onReadQuran: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(extraColors.headerBg)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = extraColors.headerAccent.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.size(104.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Alarm,
                        contentDescription = null,
                        tint = extraColors.headerAccent,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            if (timeText.isNotEmpty()) {
                Text(
                    text = timeText,
                    color = extraColors.headerAccent,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Text(
                text = label,
                color = extraColors.headerFg,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "পবিত্র কুরআন তিলাওয়াতের সময় হয়েছে",
                color = extraColors.headerFg.copy(alpha = 0.85f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onReadQuran,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extraColors.headerAccent,
                    contentColor = extraColors.headerBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Icon(Icons.Filled.MenuBook, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("কুরআন পড়ুন", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onSnooze,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Filled.Snooze, contentDescription = null, tint = extraColors.headerFg)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("৫ মি. স্নুজ", color = extraColors.headerFg)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = extraColors.headerFg)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("বন্ধ করুন", color = extraColors.headerFg)
                }
            }
        }
    }
}
