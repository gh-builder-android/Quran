package com.quran.arabic.bangla.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AudioTrack
import com.quran.arabic.bangla.data.BanglaSurahAudioEntry
import com.quran.arabic.bangla.data.DownloadState
import com.quran.arabic.bangla.data.PlaybackState
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@Composable
fun AudioManagerScreen(
    surahs: List<Surah>,
    preferences: UserPreferences,
    playbackState: PlaybackState,
    downloadState: DownloadState,
    arabicDownloadedCounts: Map<Int, Int>,
    banglaDownloadedSurahs: Set<Int>,
    banglaCatalog: Map<Int, BanglaSurahAudioEntry>,
    banglaCatalogLoading: Boolean,
    totalAudioBytes: Long,
    banglaFont: FontFamily,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onLoadBanglaCatalog: (forceRefresh: Boolean) -> Unit,
    onReciterChange: (String) -> Unit,
    onPlayBanglaSurah: (Int) -> Unit,
    onStopPlayback: () -> Unit,
    onDownloadSurah: (AudioTrack, Int) -> Unit,
    onDownloadAll: (AudioTrack) -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteSurah: (AudioTrack, Int) -> Unit,
    onDeleteAll: (AudioTrack) -> Unit,
    reciterSizes: Map<String, Long> = emptyMap(),
    onDeleteReciterAudio: (String) -> Unit = {},
    onToggleContinuousPlaylist: (Boolean) -> Unit = {}
) {
    val extraColors = LocalQuranColors.current
    var activeTrack by remember { mutableStateOf(AudioTrack.ARABIC) }
    var pendingDelete by remember { mutableStateOf<PendingDeleteRequest?>(null) }

    LaunchedEffect(activeTrack) {
        if (activeTrack == AudioTrack.BANGLA) {
            onLoadBanglaCatalog(false)
        }
    }

    val completedSurahsTotal = if (activeTrack == AudioTrack.ARABIC) {
        surahs.count { (arabicDownloadedCounts[it.id] ?: 0) >= it.count }
    } else {
        banglaDownloadedSurahs.size
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                    .padding(horizontal = if (showBackButton) 4.dp else 16.dp, vertical = if (showBackButton) 4.dp else 14.dp)
            ) {
                if (showBackButton) {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("audio_manager_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = extraColors.headerFg
                        )
                        Text(
                            text = stringResource(R.string.back_label),
                            color = extraColors.headerFg,
                            fontSize = 15.sp
                        )
                    }
                }
                Text(
                    text = "অডিও ও ডাউনলোড",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = QuranText.formatBytes(totalAudioBytes),
                    color = extraColors.headerAccent,
                    fontSize = 13.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                listOf(
                    AudioTrack.ARABIC to "আরবি তেলাওয়াত",
                    AudioTrack.BANGLA to "বাংলা অনুবাদ অডিও"
                ).forEach { (track, label) ->
                    val selected = activeTrack == track
                    Surface(
                        color = if (selected) extraColors.headerBg else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { activeTrack = track }
                            .testTag("audio_tab_${track.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                color = if (selected) extraColors.headerFg else MaterialTheme.colorScheme.onSurface,
                                fontFamily = banglaFont,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (activeTrack == AudioTrack.ARABIC) {
                                            "EveryAyah · আয়াত-ভিত্তিক আরবি তেলাওয়াত"
                                        } else {
                                            "ইসলামিক ফাউন্ডেশন বাংলা অনুবাদসহ অডিও"
                                        },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = banglaFont,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (activeTrack == AudioTrack.ARABIC) {
                                            "সম্পন্ন: ${QuranText.bnNum(completedSurahsTotal)}/১১৪ সূরা"
                                        } else {
                                            "ক্বারী মিশারী রশিদ আল-আফাসী · সম্পন্ন: ${QuranText.bnNum(completedSurahsTotal)}/১১৪ সূরা (Internet Archive)"
                                        },
                                        fontSize = 12.sp,
                                        color = extraColors.subText
                                    )
                                }
                                if (activeTrack == AudioTrack.BANGLA) {
                                    IconButton(onClick = { onLoadBanglaCatalog(true) }) {
                                        Icon(Icons.Filled.Refresh, contentDescription = "রিফ্রেশ", tint = extraColors.accent)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (activeTrack == AudioTrack.ARABIC) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(QuranConstants.VERIFIED_RECITERS) { reciter ->
                                        val sz = reciterSizes[reciter.id] ?: 0L
                                        val labelText = if (sz > 0L) {
                                            "${reciter.nameBn} (${QuranText.formatBytes(sz)})"
                                        } else {
                                            reciter.nameBn
                                        }
                                        FilterChip(
                                            selected = reciter.id == preferences.reciterId,
                                            onClick = { onReciterChange(reciter.id) },
                                            label = { Text(labelText, fontFamily = banglaFont, fontSize = 12.sp) }
                                        )
                                    }
                                }
                                val currentReciterBytes = reciterSizes[preferences.reciterId] ?: 0L
                                if (currentReciterBytes > 0L) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                    ) {
                                        Text(
                                            text = "এই ক্বারীর অফলাইন অডিও: ${QuranText.formatBytes(currentReciterBytes)}",
                                            fontFamily = banglaFont,
                                            fontSize = 12.sp,
                                            color = extraColors.subText,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = {
                                                val reciterName = QuranConstants.VERIFIED_RECITERS
                                                    .firstOrNull { it.id == preferences.reciterId }?.nameBn ?: "এই ক্বারী"
                                                pendingDelete = PendingDeleteRequest(
                                                    title = "ক্বারীর সব অডিও মুছবেন?",
                                                    itemLabel = "$reciterName-এর সব অফলাইন অডিও",
                                                    impactSummary = "মোট ${QuranText.formatBytes(currentReciterBytes)} জায়গা খালি হবে। পুনরায় অফলাইনে শুনতে আবার ইন্টারনেট থেকে ডাউনলোড করতে হবে।",
                                                    tier = DeleteTier.HIGH,
                                                    confirmButtonLabel = "সব মুছে ফেলুন",
                                                    onConfirm = { onDeleteReciterAudio(preferences.reciterId) }
                                                )
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("মুছুন", fontFamily = banglaFont, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            } else if (banglaCatalogLoading && banglaCatalog.isEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                    Text("বাংলা অডিও তালিকা লোড হচ্ছে…", fontFamily = banglaFont, fontSize = 13.sp)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = "একটানা সূরা প্লেলিস্ট (পরের সূরা অটো-প্লে)",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = preferences.continuousSurahPlaylist,
                                    onCheckedChange = onToggleContinuousPlaylist
                                )
                            }

                            if (downloadState.isDownloading && downloadState.track == activeTrack) {
                                val progress = if (downloadState.totalFiles > 0) {
                                    downloadState.completedFiles.toFloat() / downloadState.totalFiles.toFloat()
                                } else 0f
                                val speedText = if (downloadState.bytesPerSecond > 0L) {
                                    " · ${QuranText.formatBytes(downloadState.bytesPerSecond)}/s"
                                } else ""
                                val etaText = if (downloadState.etaSeconds >= 0L) {
                                    val m = downloadState.etaSeconds / 60L
                                    val s = downloadState.etaSeconds % 60L
                                    if (m > 0L) " · বাকি ~${m}মি ${s}সে" else " · বাকি ~${s}সে"
                                } else ""
                                Text(
                                    text = if (activeTrack == AudioTrack.BANGLA && !downloadState.isAllQuran) {
                                        "সূরা ${QuranText.bnNum(downloadState.activeSurahId)}: ${QuranText.bnNum(downloadState.completedFiles)}%$speedText$etaText"
                                    } else {
                                        "সূরা ${QuranText.bnNum(downloadState.activeSurahId)}: ${QuranText.bnNum(downloadState.completedFiles)}/${QuranText.bnNum(downloadState.totalFiles)}$speedText$etaText"
                                    },
                                    fontSize = 13.sp,
                                    color = extraColors.accent
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onCancelDownload,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ডাউনলোড বাতিল করুন")
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onDownloadAll(activeTrack) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.Download, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("সম্পূর্ণ কুরআন", fontFamily = banglaFont, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val trackLabel = if (activeTrack == AudioTrack.ARABIC) {
                                                "সকল আরবি তেলাওয়াত অডিও"
                                            } else {
                                                "সকল বাংলা অনুবাদ অডিও"
                                            }
                                            pendingDelete = PendingDeleteRequest(
                                                title = "সব ডাউনলোড করা অডিও মুছবেন?",
                                                itemLabel = trackLabel,
                                                impactSummary = "সম্পন্ন থাকা ${QuranText.bnNum(completedSurahsTotal)}টি সূরাসহ এই বিভাগের সকল অফলাইন অডিও স্থায়ীভাবে মুছে যাবে।",
                                                tier = DeleteTier.HIGH,
                                                confirmButtonLabel = "সব অডিও মুছুন",
                                                onConfirm = { onDeleteAll(activeTrack) }
                                            )
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "সব মুছুন")
                                    }
                                }
                            }
                        }
                    }
                }

                items(items = surahs, key = { it.id }) { surah ->
                    val isComplete = if (activeTrack == AudioTrack.ARABIC) {
                        (arabicDownloadedCounts[surah.id] ?: 0) >= surah.count
                    } else {
                        surah.id in banglaDownloadedSurahs
                    }
                    val doneCount = arabicDownloadedCounts[surah.id] ?: 0
                    val sizeBytes = banglaCatalog[surah.id]?.sizeBytes ?: 0L
                    val isPlayingThisBangla = activeTrack == AudioTrack.BANGLA &&
                        playbackState.isPlaying &&
                        playbackState.isBanglaSurahAudio &&
                        playbackState.surah == surah.id
                    val isDownloadingThis = downloadState.isDownloading &&
                        downloadState.track == activeTrack &&
                        downloadState.activeSurahId == surah.id

                    Surface(
                        color = if (isPlayingThisBangla) extraColors.playingCardBg else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(extraColors.badgeBg, CircleShape)
                            ) {
                                Text(
                                    text = QuranText.bnNum(surah.id),
                                    color = extraColors.badgeText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = surah.bn,
                                    fontSize = 16.sp,
                                    fontFamily = banglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = when {
                                    activeTrack == AudioTrack.ARABIC && isComplete ->
                                        "অফলাইনে প্রস্তুত (${QuranText.bnNum(surah.count)} আয়াত)"
                                    activeTrack == AudioTrack.ARABIC ->
                                        "${QuranText.bnNum(doneCount)}/${QuranText.bnNum(surah.count)} আয়াত"
                                    isComplete && sizeBytes > 0 ->
                                        "অফলাইনে প্রস্তুত · ${QuranText.formatBytes(sizeBytes)}"
                                    isComplete -> "অফলাইনে প্রস্তুত"
                                    sizeBytes > 0 -> QuranText.formatBytes(sizeBytes)
                                    else -> "স্ট্রিমিং / ডাউনলোডের জন্য প্রস্তুত"
                                }
                                Text(
                                    text = subtitle,
                                    fontSize = 12.sp,
                                    color = if (isComplete) extraColors.accent else extraColors.subText
                                )
                            }

                            if (activeTrack == AudioTrack.BANGLA) {
                                IconButton(
                                    onClick = {
                                        if (isPlayingThisBangla) onStopPlayback()
                                        else onPlayBanglaSurah(surah.id)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThisBangla) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlayingThisBangla) "থামান" else "শুনুন",
                                        tint = extraColors.accent
                                    )
                                }
                            }

                            if (isDownloadingThis) {
                                IconButton(onClick = onCancelDownload) {
                                    Icon(Icons.Filled.Close, contentDescription = "বাতিল", tint = extraColors.accent)
                                }
                            } else if (isComplete) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "সম্পন্ন",
                                    tint = extraColors.accent,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                IconButton(
                                    onClick = {
                                        val trackLabel = if (activeTrack == AudioTrack.ARABIC) "আরবি অডিও" else "বাংলা অডিও"
                                        pendingDelete = PendingDeleteRequest(
                                            title = "সূরার অডিও মুছবেন?",
                                            itemLabel = "সূরা ${surah.bn} ($trackLabel)",
                                            impactSummary = "এই সূরার অফলাইন অডিও ফাইল মুছে ফেলা হবে। পরে আবার ইন্টারনেট থেকে ডাউনলোড করতে পারবেন।",
                                            tier = DeleteTier.MEDIUM,
                                            confirmButtonLabel = "হ্যাঁ, মুছুন",
                                            onConfirm = { onDeleteSurah(activeTrack, surah.id) }
                                        )
                                    }
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "মুছে ফেলুন", tint = extraColors.subText)
                                }
                            } else {
                                IconButton(
                                    onClick = { onDownloadSurah(activeTrack, surah.id) },
                                    modifier = Modifier.testTag("download_surah_${surah.id}")
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = "ডাউনলোড", tint = extraColors.accent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { req ->
        MultiStepDeleteDialog(
            request = req,
            banglaFont = banglaFont,
            onDismiss = { pendingDelete = null }
        )
    }
}
