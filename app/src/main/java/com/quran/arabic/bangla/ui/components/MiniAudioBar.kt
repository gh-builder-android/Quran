package com.quran.arabic.bangla.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.SleepTimerOption
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

/**
 * Shared audio bar shown in ReaderScreen (full controls with seek/mode/repeat/speed/timer)
 * and optionally as a compact persistent bar above the bottom NavigationBar.
 */
@Composable
fun MiniAudioBar(
    surahName: String,
    playbackState: PlaybackState,
    repeatCount: Int,
    playbackSpeed: Float,
    singleAyahMode: Boolean,
    sleepTimer: SleepTimerOption,
    banglaFont: FontFamily,
    compact: Boolean = false,
    onBannerClick: (() -> Unit)? = null,
    onTogglePause: () -> Unit,
    onSeek: (Int) -> Unit,
    onPrev: () -> Unit,
    onStop: () -> Unit,
    onNext: () -> Unit,
    onToggleSingleAyah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleSleep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalQuranColors.current
    val isBangla = playbackState.isBanglaSurahAudio

    Surface(
        color = extraColors.headerBg,
        shape = if (compact) RoundedCornerShape(0.dp) else RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        tonalElevation = 8.dp,
        modifier = modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onBannerClick != null) Modifier.clickable(onClick = onBannerClick) else Modifier
                    )
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBangla) {
                            "সূরা $surahName"
                        } else {
                            "সূরা $surahName · আয়াত ${QuranText.bnNum(playbackState.ayah)}"
                        },
                        color = extraColors.headerFg,
                        fontFamily = banglaFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isBangla && playbackState.isPaused -> "বাংলা অনুবাদ অডিও · বিরতি"
                            isBangla -> "বাংলা অনুবাদ অডিও"
                            playbackState.isPaused -> "আরবি তেলাওয়াত · বিরতি"
                            singleAyahMode -> "আরবি তেলাওয়াত · একক আয়াত"
                            else -> "আরবি তেলাওয়াত · ধারাবাহিক"
                        },
                        color = extraColors.headerAccent,
                        fontFamily = banglaFont,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                if (!isBangla) {
                    IconButton(onClick = onPrev) {
                        Icon(Icons.Filled.SkipPrevious, contentDescription = "আগের আয়াত", tint = extraColors.headerFg)
                    }
                }
                IconButton(onClick = onTogglePause) {
                    Icon(
                        imageVector = if (playbackState.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (playbackState.isPaused) "চালু করুন" else "বিরতি",
                        tint = extraColors.headerAccent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                if (!isBangla) {
                    IconButton(onClick = onNext) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "পরের আয়াত", tint = extraColors.headerFg)
                    }
                }
                IconButton(onClick = onStop) {
                    Icon(Icons.Filled.Stop, contentDescription = "বন্ধ করুন", tint = extraColors.headerFg)
                }
            }

            if (isBangla && playbackState.durationMs > 0 && !compact) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = QuranText.formatDuration(playbackState.positionMs),
                        color = extraColors.headerFg,
                        fontSize = 11.sp
                    )
                    Slider(
                        value = playbackState.positionMs.toFloat().coerceIn(0f, playbackState.durationMs.toFloat()),
                        onValueChange = { onSeek(it.toInt()) },
                        valueRange = 0f..playbackState.durationMs.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = extraColors.headerAccent,
                            activeTrackColor = extraColors.headerAccent,
                            inactiveTrackColor = Color(0x44FFFFFF)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    )
                    Text(
                        text = QuranText.formatDuration(playbackState.durationMs),
                        color = extraColors.headerFg,
                        fontSize = 11.sp
                    )
                }
            }

            if (!compact) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (!isBangla) {
                        MiniControlPill(
                            label = if (singleAyahMode) "একক আয়াত" else "ধারাবাহিক",
                            highlighted = !singleAyahMode,
                            onClick = onToggleSingleAyah
                        )
                        MiniControlPill(label = "রিপিট: ${QuranText.repeatLabel(repeatCount)}", onClick = onCycleRepeat)
                    }
                    MiniControlPill(label = QuranText.speedLabel(playbackSpeed), onClick = onCycleSpeed)
                    val sleepLabel = when {
                        playbackState.sleepRemainingSeconds > 0 ->
                            "${QuranText.bnNum((playbackState.sleepRemainingSeconds + 59) / 60)} মি."
                        sleepTimer == SleepTimerOption.END_OF_SURAH -> "সূরা শেষে"
                        else -> "টাইমার"
                    }
                    MiniControlPill(label = sleepLabel, showTimerIcon = true, onClick = onCycleSleep)
                }
            }
        }
    }
}

@Composable
private fun MiniControlPill(
    label: String,
    highlighted: Boolean = false,
    showTimerIcon: Boolean = false,
    onClick: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = if (highlighted) extraColors.headerAccent.copy(alpha = 0.25f) else Color(0x2BFFFFFF),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (showTimerIcon) {
                Icon(Icons.Filled.Timer, contentDescription = null, tint = extraColors.headerFg, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                color = if (highlighted) extraColors.headerAccent else extraColors.headerFg,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}
