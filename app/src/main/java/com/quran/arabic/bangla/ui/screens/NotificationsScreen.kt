package com.quran.arabic.bangla.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.notifications.InboxNotification
import com.quran.arabic.bangla.notifications.NotificationHelper
import com.quran.arabic.bangla.notifications.NotificationType
import com.quran.arabic.bangla.ui.components.CollapsibleMarkdownText
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    notifications: List<InboxNotification>,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onDeleteOne: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenAyah: (surah: Int, ayah: Int) -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenVideo: (InboxNotification) -> Unit = {}
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    var pendingDelete by remember { mutableStateOf<PendingDeleteRequest?>(null) }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }

    LaunchedEffect(Unit) {
        onMarkAllRead()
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
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = extraColors.headerFg)
                    Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                }
                Text(
                    text = "নোটিফিকেশন প্যানেল",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
                if (notifications.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            pendingDelete = PendingDeleteRequest(
                                title = "সব নোটিফিকেশন মুছবেন?",
                                itemLabel = "ইনবক্সের সকল বার্তা (${QuranText.bnNum(notifications.size)}টি)",
                                impactSummary = "ইনবক্সে জমা থাকা সবগুলো ঘোষণা, মানবতার বার্তা ও আপডেট নোটিশ স্থায়ীভাবে মুছে যাবে।",
                                tier = DeleteTier.MEDIUM,
                                confirmButtonLabel = "সব মুছুন",
                                onConfirm = onClearAll
                            )
                        },
                        modifier = Modifier.testTag("notifications_clear_all")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "সব মুছুন", tint = extraColors.headerAccent)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(28.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        tint = extraColors.subText,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "এখনো কোনো নোটিফিকেশন নেই",
                        fontFamily = banglaFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "ঘোষণা, বৃহস্পতিবারের মানবতার বার্তা ও নতুন অ্যাপ আপডেট এখানে জমা থাকবে।",
                        fontFamily = banglaFont,
                        fontSize = 13.sp,
                        color = extraColors.subText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
            ) {
                items(notifications, key = { it.id }) { item ->
                    NotificationInboxCard(
                        item = item,
                        banglaFont = banglaFont,
                        dateLabel = dateFmt.format(Date(item.timestampMs)),
                        onDelete = {
                            pendingDelete = PendingDeleteRequest(
                                title = "নোটিফিকেশনটি মুছবেন?",
                                itemLabel = item.title,
                                impactSummary = "শুধুমাত্র এই একটি বার্তা ইনবক্স থেকে মুছে যাবে।",
                                tier = DeleteTier.LOW,
                                confirmButtonLabel = "মুছুন",
                                onConfirm = { onDeleteOne(item.id) }
                            )
                        },
                        onOpenLink = { url ->
                            val fixed = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fixed)))
                            } catch (_: Exception) {
                                Toast.makeText(context, "লিংক খোলা যায়নি", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onOpenAyah = onOpenAyah,
                        onOpenUpdates = onOpenUpdates,
                        onOpenVideo = onOpenVideo
                    )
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

@Composable
private fun NotificationInboxCard(
    item: InboxNotification,
    banglaFont: FontFamily,
    dateLabel: String,
    onDelete: () -> Unit,
    onOpenLink: (String) -> Unit,
    onOpenAyah: (Int, Int) -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenVideo: (InboxNotification) -> Unit
) {
    val extraColors = LocalQuranColors.current
    var remoteBitmap by remember(item.imageUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.imageUrl) {
        val url = item.imageUrl
        if (!url.isNullOrBlank() && !item.useLocalHumanityBanner) {
            remoteBitmap = withContext(Dispatchers.IO) { NotificationHelper.downloadBitmap(url) }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Optional banner image (local humanity banner OR remote image_url)
            if (item.useLocalHumanityBanner) {
                Image(
                    painter = painterResource(id = R.drawable.banner_humanity),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                )
            } else if (remoteBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                        .let { mod ->
                            if (!item.videoUrl.isNullOrBlank()) mod.clickable { onOpenVideo(item) } else mod
                        }
                ) {
                    Image(
                        bitmap = remoteBitmap!!.asImageBitmap(),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!item.videoUrl.isNullOrBlank()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(60.dp)
                                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "ভিডিও চালান",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Surface(color = extraColors.badgeBg, shape = RoundedCornerShape(50)) {
                        Text(
                            text = item.type.labelBn,
                            color = extraColors.badgeText,
                            fontFamily = banglaFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!item.isRead) {
                        Box(modifier = Modifier.size(8.dp).background(extraColors.accent, CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = dateLabel,
                        fontFamily = banglaFont,
                        fontSize = 11.sp,
                        color = extraColors.subText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "মুছুন", tint = extraColors.subText)
                    }
                }

                Text(
                    text = item.title,
                    fontFamily = banglaFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                CollapsibleMarkdownText(
                    markdown = item.bodyMarkdown,
                    fontFamily = banglaFont,
                    fadeColor = MaterialTheme.colorScheme.surface,
                    textColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    linkColor = extraColors.accent,
                    accentColor = extraColors.accent,
                    collapseCharThreshold = 150,
                    collapseNewlineThreshold = 3,
                    maxCollapsedHeight = 96.dp,
                    toggleTestTag = "notification_read_more_${item.id}"
                )

                // Contextual action buttons
                val hasVideo = !item.videoUrl.isNullOrBlank()
                if (hasVideo || !item.linkUrl.isNullOrBlank() || item.openSurah in 1..114 || item.type == NotificationType.APP_UPDATE) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (hasVideo) {
                            Button(
                                onClick = { onOpenVideo(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("notification_watch_video_${item.id}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ভিডিও দেখুন", fontFamily = banglaFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (item.openSurah in 1..114) {
                            OutlinedButton(
                                onClick = { onOpenAyah(item.openSurah, item.openAyah.coerceAtLeast(1)) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("আয়াতটি খুলুন", fontFamily = banglaFont, fontSize = 13.sp)
                            }
                        }
                        if (item.type == NotificationType.APP_UPDATE) {
                            Button(
                                onClick = onOpenUpdates,
                                colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("আপডেট দেখুন", fontFamily = banglaFont, fontSize = 13.sp)
                            }
                        } else if (!hasVideo && !item.linkUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { onOpenLink(item.linkUrl) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("লিংক খুলুন", fontFamily = banglaFont, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
