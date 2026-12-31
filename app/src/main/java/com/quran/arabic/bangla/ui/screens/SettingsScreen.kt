package com.quran.arabic.bangla.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AppThemeMode
import com.quran.arabic.bangla.data.ArabicFontOption
import com.quran.arabic.bangla.data.DataSafetyManager
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.SleepTimerOption
import com.quran.arabic.bangla.data.TafsirDownloadState
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.ui.theme.paletteFor
import com.quran.arabic.bangla.ui.theme.rememberArabicFontFamily
import com.quran.arabic.bangla.update.AppUpdateState
import com.quran.arabic.bangla.update.ReleaseInfo
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    totalAudioBytes: Long,
    totalTafsirBytes: Long,
    tafsirDownloadState: TafsirDownloadState,
    tafsirDownloadedCounts: Map<String, Int>,
    banglaFont: FontFamily,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onThemeChange: (AppThemeMode) -> Unit,
    onArabicFontChange: (ArabicFontOption) -> Unit,
    onArabicSizeChange: (Int) -> Unit,
    onTextSizeChange: (Int) -> Unit,
    onBanglaToggle: (Boolean) -> Unit,
    onEnglishToggle: (Boolean) -> Unit,
    onKeepScreenOnToggle: (Boolean) -> Unit,
    onReciterChange: (String) -> Unit,
    onRepeatChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSleepTimerChange: (SleepTimerOption) -> Unit,
    onDownloadNuzulEdition: (String) -> Unit,
    onCancelNuzulDownload: () -> Unit,
    onDeleteNuzulEdition: (String) -> Unit,
    onOpenSetupGuide: () -> Unit,
    onOpenAudioManager: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenWidgetConfig: () -> Unit = {},
    onOpenTools: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenDonation: () -> Unit = {},
    onOpenSources: () -> Unit,
    onUse24HourChange: (Boolean) -> Unit = {},
    onUseBanglaDigitsChange: (Boolean) -> Unit = {},
    onHijriOffsetChange: (Int) -> Unit = {},
    onAutoPlayBanglaChange: (Boolean) -> Unit = {},
    onDailyAyahNotificationChange: (Boolean) -> Unit = {},
    onContinuousSurahPlaylistChange: (Boolean) -> Unit = {},
    onSwipeToChangeSurahChange: (Boolean) -> Unit = {},
    onExportBackup: (Uri) -> Unit = {},
    onImportBackup: (Uri) -> Unit = {},
    onSelectAutoBackupFolder: (Uri) -> Unit = {},
    onSyncAutoBackupNow: () -> Unit = {},
    onRestoreFromAutoBackupFolder: (Uri) -> Unit = {},
    currentVersionName: String,
    updateState: AppUpdateState,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onDownloadLatest: () -> Unit = {},
    onInstallUpdate: (File) -> Unit,
    onDismissUpdateDialog: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    val currentArabicFont = rememberArabicFontFamily(preferences.arabicFont)
    var pendingDelete by remember { mutableStateOf<PendingDeleteRequest?>(null) }
    var backupFolderLabel by remember {
        mutableStateOf(DataSafetyManager.getFolderDisplayName(DataSafetyManager.getBackupFolderUri(context)))
    }
    var lastSyncLabel by remember {
        mutableStateOf(DataSafetyManager.getLastBackupLabel(context))
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportBackup(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportBackup(uri) }

    val selectBackupFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            onSelectAutoBackupFolder(uri)
            backupFolderLabel = DataSafetyManager.getFolderDisplayName(uri)
            lastSyncLabel = DataSafetyManager.getLastBackupLabel(context)
        }
    }

    val restoreFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) onRestoreFromAutoBackupFolder(uri)
    }

    fun sendFeedbackEmail() {
        val versionName = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
        val subject = Uri.encode("Quran App — বাগ রিপোর্ট / ফিডব্যাক")
        val body = Uri.encode(
            "আসসালামু আলাইকুম,\n\nআপনার মতামত বা সমস্যার বিবরণ লিখুন:\n\n\n" +
                "---\nঅ্যাপ ভার্সন: $versionName\nডিভাইস: ${Build.MANUFACTURER} ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE}"
        )
        val uri = Uri.parse("mailto:${QuranConstants.SUPPORT_EMAIL}?subject=$subject&body=$body")
        try {
            val intent = Intent(Intent.ACTION_SENDTO, uri)
            context.startActivity(intent)
        } catch (_: Exception) {
            onToast("ইমেইল অ্যাপ পাওয়া যায়নি: ${QuranConstants.SUPPORT_EMAIL}")
        }
    }

    fun shareApp() {
        val shareText = "আসসালামু আলাইকুম!\n\n" +
            "পবিত্র কুরআন পড়ুন, শুনুন ও বুঝুন সম্পূর্ণ বিজ্ঞাপনমুক্ত ও অফলাইন বাংলা কুরআন অ্যাপে।\n\n" +
            "• স্পষ্ট উসমানি আরবি, বাংলা ও ইংরেজি অনুবাদ\n" +
            "• অফলাইন তাফসীর ও শানে নুযূল\n" +
            "• আরবি ও বাংলা অডিও তিলাওয়াত (অফলাইন ডাউনলোডসহ)\n" +
            "• নামাজের সময়, কিবলা কম্পাস, রমজান ও দৈনিক আমল চেকলিস্ট\n\n" +
            "এখনই ডাউনলোড করুন ও অন্যদের সাথে শেয়ার করে সাদাকায়ে জারিয়ায় অংশ নিন:\n" +
            "https://banglaquran.made-in.app"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "কুরআন বাংলা — অফলাইন ও বিজ্ঞাপনমুক্ত অ্যাপ")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "শেয়ার অ্যাপ"))
        } catch (_: Exception) {
            onToast("শেয়ার করার মতো কোনো অ্যাপ পাওয়া যায়নি")
        }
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
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = extraColors.headerFg
                        )
                        Text(stringResource(R.string.back_label), color = extraColors.headerFg, fontSize = 15.sp)
                    }
                }
                Text(
                    text = stringResource(R.string.settings_label),
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsNavCard(
                        icon = Icons.Filled.VolunteerActivism,
                        title = "ডোনেশন ও মানবতার পাশে দাঁড়াই",
                        subtitle = "অসহায় মানুষের পাশে দাঁড়ানোর আমাদের মানবিক বার্তা দেখুন",
                        onClick = onOpenDonation,
                        testTag = "open_donation_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.Notifications,
                        title = "নোটিফিকেশন প্যানেল (ইনবক্স)",
                        subtitle = "ঘোষণা, বৃহস্পতিবারের বার্তা ও আপডেট নোটিশ পড়ুন বা ডিলিট করুন",
                        onClick = onOpenNotifications,
                        testTag = "open_notifications_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.CloudDownload,
                        title = "অফলাইন সেটআপ গাইড পুনরায় চালু করুন",
                        subtitle = "তাফসীর, আরবি ও বাংলা অডিও ধাপে ধাপে ডাউনলোড করুন",
                        onClick = onOpenSetupGuide,
                        testTag = "reopen_setup_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.MenuBook,
                        title = "অডিও ও স্টোরেজ ম্যানেজার",
                        subtitle = "অডিও: ${QuranText.formatBytes(totalAudioBytes)} · তাফসীর/নুযূল: ${QuranText.formatBytes(totalTafsirBytes)}",
                        onClick = onOpenAudioManager,
                        testTag = "open_audio_manager_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.Widgets,
                        title = "হোম-স্ক্রিন উইজেট কাস্টমাইজার",
                        subtitle = "৬টি থিম, স্বচ্ছতা, ফন্ট সাইজ, হিজরি ও নামাজের সময়সহ উইজেট সাজান",
                        onClick = onOpenWidgetConfig,
                        testTag = "open_widget_config_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.Explore,
                        title = "ইসলামিক টুলস (নামাজ, কিবলা, খতম, তাসবীহ)",
                        subtitle = "সাহরি-ইফতার, লাইভ কিবলা কম্পাস, রব্বানা দোয়া ও সিজদার আয়াত",
                        onClick = onOpenTools,
                        testTag = "open_tools_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.NotificationsActive,
                        title = "কুরআন পড়ার রিমাইন্ডার ও অ্যালার্ম (AM/PM)",
                        subtitle = "কাস্টম সময়, দিন, আয়াতুল কুরসি বা যেকোনো আয়াতের অ্যালার্ম সেট করুন",
                        onClick = onOpenReminders,
                        testTag = "open_reminders_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.Save,
                        title = "ব্যাকআপ সংরক্ষণ করুন (Export JSON)",
                        subtitle = "বুকমার্ক, খতম অগ্রগতি, তাসবীহ, রিমাইন্ডার ও উইজেট সেটিংস ফাইলে রাখুন",
                        onClick = { exportLauncher.launch("quran_backup.json") },
                        testTag = "export_backup_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.UploadFile,
                        title = "ব্যাকআপ ফিরিয়ে আনুন (Import JSON)",
                        subtitle = "পূর্বের সংরক্ষিত ব্যাকআপ ফাইল থেকে সব ডাটা রিস্টোর করুন",
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        testTag = "import_backup_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.SystemUpdate,
                        title = "ভার্সন ও আপডেট",
                        subtitle = "বর্তমান ভার্সন: v$currentVersionName · সরাসরি লেটেস্ট APK ডাউনলোড করুন",
                        onClick = onCheckUpdate,
                        testTag = "check_update_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.Info,
                        title = "তথ্যসূত্র, লাইসেন্স ও লিংক",
                        subtitle = "কুরআন, অনুবাদ, তাফসীর, শানে নুযূল, অডিও ও ফন্টের সকল যাচাইকৃত সোর্স",
                        onClick = onOpenSources,
                        testTag = "open_sources_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.Share,
                        title = "শেয়ার অ্যাপ",
                        subtitle = "পরিবার ও বন্ধুদের সাথে ডাউনলোড লিংক শেয়ার করুন",
                        onClick = { shareApp() },
                        testTag = "share_app_card"
                    )
                    SettingsNavCard(
                        icon = Icons.Filled.BugReport,
                        title = "বাগ রিপোর্ট ও ফিডব্যাক",
                        subtitle = "সরাসরি ইমেইল করুন: ${QuranConstants.SUPPORT_EMAIL}",
                        onClick = { sendFeedbackEmail() },
                        testTag = "feedback_email_card"
                    )
                }
            }

            item {
                SectionCard(title = "ডাটা সুরক্ষা ও সংরক্ষণ (Keep Data)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = extraColors.accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "১. ক্যাশ ক্লিয়ারে সুরক্ষিত: ডাউনলোড করা অডিও (${QuranText.formatBytes(totalAudioBytes)}), তাফসীর ও শানে নুযূল (${QuranText.formatBytes(totalTafsirBytes)}), বুকমার্ক ও খতম অগ্রগতি অ্যাপের স্থায়ী স্টোরেজে সংরক্ষিত থাকে—ক্যাশ ক্লিয়ার করলে এগুলো মুছবে না।\n" +
                                    "২. আনইনস্টলে ডাটা সংরক্ষণ: অ্যাপ আনইনস্টল করার সময় \"Keep app data\" নির্বাচন করলে আপনার ডাউনলোড করা সূরা ও সকল তথ্য পুনরায় ইনস্টলের পর স্বয়ংক্রিয়ভাবে ফিরে আসবে।\n" +
                                    "৩. স্বয়ংক্রিয় ফোল্ডার ব্যাকআপ: নিচে ফোনের একটি স্থায়ী ফোল্ডার নির্বাচন করে রাখলে বুকমার্ক, নোট, রিমাইন্ডার ও সেটিংস নিয়মিত সংরক্ষিত থাকবে এবং প্রয়োজনে যেকোনো সময় ফিরিয়ে আনা যাবে।",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = extraColors.playingCardBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "ব্যাকআপ ফোল্ডার: $backupFolderLabel",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extraColors.accent
                                )
                                Text(
                                    text = "সর্বশেষ সিঙ্ক: $lastSyncLabel",
                                    fontFamily = banglaFont,
                                    fontSize = 11.sp,
                                    color = extraColors.subText
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { selectBackupFolderLauncher.launch(null) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("ফোল্ডার নির্বাচন", fontFamily = banglaFont, fontSize = 12.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    onSyncAutoBackupNow()
                                    lastSyncLabel = DataSafetyManager.getLastBackupLabel(context)
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("এখনই সিঙ্ক", fontFamily = banglaFont, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = { restoreFolderLauncher.launch(null) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("ফোল্ডার থেকে সব ডাটা ফিরিয়ে আনুন", fontFamily = banglaFont, fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                SectionCard(title = "শানে নুযূল ও নাযিলের প্রেক্ষাপট (অফলাইন)") {
                    Text(
                        text = "অ্যাপ ইনস্টলের সাথে সরাসরি আসে না। নিচের বিশ্বস্ত সোর্স থেকে ডাউনলোড করলে প্রতিটি সূরার ব্যানারে ক্লিক করে অফলাইনে পড়া যাবে। যে সূরার তথ্য উৎসে নেই সেগুলো খালি থাকে।",
                        fontFamily = banglaFont,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = extraColors.subText
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    QuranConstants.VERIFIED_NUZUL_EDITIONS.forEachIndexed { idx, edition ->
                        val count = tafsirDownloadedCounts[edition.slug] ?: 0
                        val isComplete = count >= 114
                        val isDownloadingThis = tafsirDownloadState.isDownloading && tafsirDownloadState.slug == edition.slug
                        val progress = if (tafsirDownloadState.totalSurahs > 0) {
                            tafsirDownloadState.completedSurahs.toFloat() / tafsirDownloadState.totalSurahs.toFloat()
                        } else 0f

                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = edition.titleBn,
                                        fontFamily = banglaFont,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isComplete) {
                                            "${edition.authorOrSource} · অফলাইনে প্রস্তুত"
                                        } else if (count > 0) {
                                            "${edition.authorOrSource} · ${QuranText.bnNum(count)}/১১৪"
                                        } else {
                                            edition.authorOrSource
                                        },
                                        fontFamily = banglaFont,
                                        fontSize = 11.sp,
                                        color = if (isComplete) extraColors.accent else extraColors.subText
                                    )
                                }
                                if (isDownloadingThis) {
                                    IconButton(onClick = onCancelNuzulDownload) {
                                        Icon(Icons.Filled.Close, contentDescription = "বাতিল", tint = extraColors.accent)
                                    }
                                } else if (isComplete) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "সম্পন্ন",
                                        tint = extraColors.accent,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            pendingDelete = PendingDeleteRequest(
                                                title = "শানে নুযূল মুছে ফেলবেন?",
                                                itemLabel = edition.titleBn,
                                                impactSummary = "ডাউনলোড করা ${QuranText.bnNum(count)}টি সূরার শানে নুযূল অফলাইন ফাইল মুছে যাবে। পরে আবার ডাউনলোড করতে হবে।",
                                                tier = DeleteTier.MEDIUM,
                                                confirmButtonLabel = "মুছে ফেলুন",
                                                onConfirm = { onDeleteNuzulEdition(edition.slug) }
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "মুছুন", tint = extraColors.subText)
                                    }
                                } else {
                                    IconButton(
                                        onClick = { onDownloadNuzulEdition(edition.slug) },
                                        modifier = Modifier.testTag("download_nuzul_${edition.slug}")
                                    ) {
                                        Icon(Icons.Filled.Download, contentDescription = "ডাউনলোড", tint = extraColors.accent)
                                    }
                                }
                            }
                            if (isDownloadingThis) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "ডাউনলোড হচ্ছে: ${QuranText.bnNum(tafsirDownloadState.completedSurahs)}/১১৪ সূরা",
                                    fontFamily = banglaFont,
                                    fontSize = 11.sp,
                                    color = extraColors.accent
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                )
                            }
                        }
                        if (idx < QuranConstants.VERIFIED_NUZUL_EDITIONS.lastIndex) {
                            HorizontalDivider(color = extraColors.divider, thickness = 0.5.dp)
                        }
                    }
                }
            }

            item {
                SectionCard(title = "থিম মোড (${QuranText.bnNum(AppThemeMode.entries.size)}টি)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.chunked(2).forEach { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                pair.forEach { mode ->
                                    ThemeModeCard(
                                        mode = mode,
                                        selected = mode == preferences.themeMode,
                                        onClick = { onThemeChange(mode) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "আরবি ফন্ট (${QuranText.bnNum(ArabicFontOption.entries.size)}টি যাচাইকৃত ফন্ট)") {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                                fontFamily = currentArabicFont,
                                fontSize = preferences.arabicFontSize.sp,
                                lineHeight = (preferences.arabicFontSize * 1.9f).sp,
                                color = extraColors.arabicAccent,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।",
                                fontFamily = banglaFont,
                                fontSize = preferences.textFontSize.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    ArabicFontOption.entries.forEachIndexed { idx, option ->
                        val selected = option == preferences.arabicFont
                        val previewFont: FontFamily = rememberArabicFontFamily(option)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) extraColors.playingCardBg else MaterialTheme.colorScheme.surface)
                                .clickable { onArabicFontChange(option) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            RadioButton(selected = selected, onClick = { onArabicFontChange(option) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.displayName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${option.styleLabelBn} · ${option.licenseNote}",
                                    fontSize = 12.sp,
                                    color = extraColors.subText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "القرآن",
                                fontFamily = previewFont,
                                fontSize = 22.sp,
                                color = extraColors.arabicAccent,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                        if (idx < ArabicFontOption.entries.lastIndex) {
                            HorizontalDivider(color = extraColors.divider, thickness = 0.5.dp)
                        }
                    }
                }
            }

            item {
                SectionCard(title = "ফন্ট সাইজ ও প্রদর্শন") {
                    Text(
                        text = "${stringResource(R.string.arabic_font_label)}: ${QuranText.bnNum(preferences.arabicFontSize)}",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = preferences.arabicFontSize.toFloat(),
                        onValueChange = { onArabicSizeChange(it.roundToInt()) },
                        valueRange = QuranConstants.MIN_ARABIC_SIZE.toFloat()..QuranConstants.MAX_ARABIC_SIZE.toFloat()
                    )
                    Text(
                        text = "${stringResource(R.string.translation_font_label)}: ${QuranText.bnNum(preferences.textFontSize)}",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = preferences.textFontSize.toFloat(),
                        onValueChange = { onTextSizeChange(it.roundToInt()) },
                        valueRange = QuranConstants.MIN_TEXT_SIZE.toFloat()..QuranConstants.MAX_TEXT_SIZE.toFloat()
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.bangla_translation_label),
                        subtitle = "মুহিউদ্দীন খান (tanzil.net)",
                        checked = preferences.showBangla,
                        onCheckedChange = onBanglaToggle
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.english_translation_label),
                        subtitle = "Saheeh International (tanzil.net)",
                        checked = preferences.showEnglish,
                        onCheckedChange = onEnglishToggle
                    )
                    SettingsSwitchRow(
                        title = "পড়ার সময় স্ক্রিন চালু রাখুন",
                        subtitle = "রিডার স্ক্রিনে থাকাকালীন ডিসপ্লে বন্ধ হবে না",
                        checked = preferences.keepScreenOn,
                        onCheckedChange = onKeepScreenOnToggle
                    )
                    SettingsSwitchRow(
                        title = "২৪ ঘণ্টা সময় ফরম্যাট",
                        subtitle = if (preferences.use24HourTime) "এখন ২৪ ঘণ্টা (যেমন: 22:00)" else "এখন ১২ ঘণ্টা AM/PM (যেমন: ১০:০০ PM)",
                        checked = preferences.use24HourTime,
                        onCheckedChange = onUse24HourChange
                    )
                    SettingsSwitchRow(
                        title = "বাংলা সংখ্যা ব্যবহার করুন (১, ২, ৩)",
                        subtitle = "বন্ধ করলে ইংরেজি সংখ্যা (1, 2, 3) দেখাবে",
                        checked = preferences.useBanglaDigits,
                        onCheckedChange = onUseBanglaDigitsChange
                    )
                    SettingsSwitchRow(
                        title = "আরবি শেষে বাংলা অডিও অটো-প্লে",
                        subtitle = "আরবি সূরা তেলাওয়াত শেষ হলে বাংলা অনুবাদ অডিও চালু হবে",
                        checked = preferences.autoPlayBanglaAfterArabic,
                        onCheckedChange = onAutoPlayBanglaChange
                    )
                    SettingsSwitchRow(
                        title = "একটানা সূরা প্লেলিস্ট (Auto-Next Surah)",
                        subtitle = "একটি সূরার অডিও শেষ হলে স্বয়ংক্রিয়ভাবে পরবর্তী সূরা শুরু হবে",
                        checked = preferences.continuousSurahPlaylist,
                        onCheckedChange = onContinuousSurahPlaylistChange
                    )
                    SettingsSwitchRow(
                        title = "সোয়াইপ করে সূরা পরিবর্তন",
                        subtitle = "রিডারে ডানে/বামে সোয়াইপ করে আগের বা পরের সূরায় যান",
                        checked = preferences.swipeToChangeSurah,
                        onCheckedChange = onSwipeToChangeSurahChange
                    )
                    SettingsSwitchRow(
                        title = "দৈনিক নীরব আয়াত নোটিফিকেশন",
                        subtitle = "প্রতিদিন সকালে কুরআন থেকে একটি আয়াতের নীরব বিজ্ঞপ্তি",
                        checked = preferences.dailyAyahNotificationEnabled,
                        onCheckedChange = onDailyAyahNotificationChange
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("হিজরি তারিখ সমন্বয় (চাঁদ দেখা অনুযায়ী):", fontSize = 13.sp, color = extraColors.subText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(-2, -1, 0, 1, 2).forEach { off ->
                            FilterChip(
                                selected = preferences.hijriOffsetDays == off,
                                onClick = { onHijriOffsetChange(off) },
                                label = { Text(if (off > 0) "+$off দিন" else "$off দিন") }
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "তেলাওয়াতকারী ক্বারী ও প্লেব্যাক") {
                    QuranConstants.VERIFIED_RECITERS.forEachIndexed { idx, reciter ->
                        val selected = reciter.id == preferences.reciterId
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onReciterChange(reciter.id) }
                                .padding(horizontal = 4.dp)
                        ) {
                            RadioButton(selected = selected, onClick = { onReciterChange(reciter.id) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reciter.nameBn, fontFamily = banglaFont, fontSize = 14.sp)
                                Text(reciter.styleBn, fontSize = 12.sp, color = extraColors.subText)
                            }
                        }
                        if (idx < QuranConstants.VERIFIED_RECITERS.lastIndex) {
                            HorizontalDivider(color = extraColors.divider, thickness = 0.5.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("আয়াত রিপিট", fontSize = 13.sp, color = extraColors.subText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuranConstants.REPEAT_OPTIONS.forEach { count ->
                            FilterChip(
                                selected = count == preferences.repeatCount,
                                onClick = { onRepeatChange(count) },
                                label = { Text(if (count == 0) "লুপ (∞)" else QuranText.repeatLabel(count)) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("প্লেব্যাক স্পিড", fontSize = 13.sp, color = extraColors.subText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuranConstants.SPEED_OPTIONS.forEach { speed ->
                            FilterChip(
                                selected = speed == preferences.playbackSpeed,
                                onClick = { onSpeedChange(speed) },
                                label = { Text(QuranText.speedLabel(speed)) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("স্লিপ টাইমার", fontSize = 13.sp, color = extraColors.subText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SleepTimerOption.entries.forEach { option ->
                            FilterChip(
                                selected = option == preferences.sleepTimer,
                                onClick = { onSleepTimerChange(option) },
                                label = { Text(option.labelBn) }
                            )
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

    if (updateState !is AppUpdateState.Idle) {
        UpdateStatusDialog(
            state = updateState,
            banglaFont = banglaFont,
            onDownload = onDownloadUpdate,
            onDownloadLatest = onDownloadLatest,
            onInstall = onInstallUpdate,
            onRetry = onCheckUpdate,
            onDismiss = onDismissUpdateDialog
        )
    }
}

@Composable
private fun UpdateStatusDialog(
    state: AppUpdateState,
    banglaFont: FontFamily,
    onDownload: (ReleaseInfo) -> Unit,
    onDownloadLatest: () -> Unit,
    onInstall: (File) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    val canDismiss = state !is AppUpdateState.Checking

    AlertDialog(
        onDismissRequest = { if (canDismiss) onDismiss() },
        title = {
            Text(
                text = when (state) {
                    is AppUpdateState.Checking -> "আপডেট চেক করা হচ্ছে..."
                    is AppUpdateState.UpToDate -> "আপনি সর্বশেষ ভার্সনে আছেন"
                    is AppUpdateState.UpdateAvailable -> if (state.release.versionName.equals("latest", ignoreCase = true)) {
                        "সর্বশেষ ভার্সন ডাউনলোড"
                    } else {
                        "নতুন ভার্সন পাওয়া গেছে (v${state.release.versionName})"
                    }
                    is AppUpdateState.Downloading -> "আপডেট ডাউনলোড হচ্ছে..."
                    is AppUpdateState.ReadyToInstall -> "আপডেট ইনস্টলের জন্য প্রস্তুত"
                    is AppUpdateState.Error -> "আপডেট ত্রুটি"
                    AppUpdateState.Idle -> ""
                },
                fontFamily = banglaFont,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                when (state) {
                    is AppUpdateState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Text(
                                text = "GitHub Release যাচাই করা হচ্ছে...",
                                fontFamily = banglaFont,
                                fontSize = 14.sp
                            )
                        }
                    }

                    is AppUpdateState.UpToDate -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = extraColors.accent
                            )
                            Text(
                                text = "বর্তমান ভার্সন: v${state.currentVersion}\nকোনো নতুন আপডেট নেই।",
                                fontFamily = banglaFont,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    is AppUpdateState.UpdateAvailable -> {
                        Text(
                            text = if (state.release.versionName.equals("latest", ignoreCase = true)) {
                                "বর্তমান ভার্সন: v${state.currentVersion} → সরাসরি সর্বশেষ APK"
                            } else {
                                "বর্তমান ভার্সন: v${state.currentVersion} → নতুন: v${state.release.versionName}"
                            },
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = extraColors.accent
                        )
                        if (state.release.apkSizeBytes > 0L) {
                            Text(
                                text = "ফাইল সাইজ: ${QuranText.formatBytes(state.release.apkSizeBytes)}",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = extraColors.subText
                            )
                        }
                        if (state.release.releaseNotes.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = state.release.releaseNotes,
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        if (state.release.apkUrl.isNullOrBlank()) {
                            Text(
                                text = "এই রিলিজে কোনো APK সংযুক্ত নেই।",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    is AppUpdateState.Downloading -> {
                        val progress = (state.percent / 100f).coerceIn(0f, 1f)
                        Text(
                            text = "ভার্সন v${state.release.versionName} (${QuranText.bnNum(state.percent)}%)",
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        val totalText = if (state.totalBytes > 0L) {
                            " / ${QuranText.formatBytes(state.totalBytes)}"
                        } else ""
                        Text(
                            text = "${QuranText.formatBytes(state.receivedBytes)}$totalText",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            color = extraColors.subText
                        )
                    }

                    is AppUpdateState.ReadyToInstall -> {
                        Text(
                            text = "ভার্সন v${state.release.versionName} ডাউনলোড সম্পন্ন হয়েছে। নিচের বাটনে চাপ দিলে Android ইনস্টলার চালু হবে।",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }

                    is AppUpdateState.Error -> {
                        Text(
                            text = state.message,
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    AppUpdateState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            when (state) {
                is AppUpdateState.UpdateAvailable -> {
                    if (!state.release.apkUrl.isNullOrBlank()) {
                        Button(
                            onClick = { onDownload(state.release) },
                            modifier = Modifier.testTag("update_download_button")
                        ) {
                            Text("ডাউনলোড ও আপডেট করুন", fontFamily = banglaFont)
                        }
                    } else {
                        TextButton(onClick = onDismiss) {
                            Text("ঠিক আছে", fontFamily = banglaFont)
                        }
                    }
                }

                is AppUpdateState.ReadyToInstall -> {
                    Button(
                        onClick = { onInstall(state.apkFile) },
                        modifier = Modifier.testTag("update_install_button")
                    ) {
                        Text("ইনস্টল করুন", fontFamily = banglaFont)
                    }
                }

                is AppUpdateState.Error -> {
                    Button(onClick = onRetry) {
                        Text("পুনরায় চেষ্টা", fontFamily = banglaFont)
                    }
                }

                else -> Unit
            }
        },
        dismissButton = {
            when (state) {
                is AppUpdateState.Checking -> Unit
                is AppUpdateState.Downloading -> {
                    TextButton(onClick = onDismiss) {
                        Text("বাতিল", fontFamily = banglaFont)
                    }
                }

                else -> {
                    TextButton(onClick = onDismiss) {
                        Text("বন্ধ করুন", fontFamily = banglaFont)
                    }
                }
            }
        }
    )
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = LocalQuranColors.current.accent
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SettingsNavCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 62.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .background(extraColors.badgeBg, CircleShape)
            ) {
                Icon(icon, contentDescription = null, tint = extraColors.badgeText)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 12.sp, color = extraColors.subText, maxLines = 2)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = extraColors.subText)
        }
    }
}

@Composable
private fun ThemeModeCard(
    mode: AppThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = paletteFor(mode)
    val extra = palette.extra
    Surface(
        color = extra.swatchBg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else LocalQuranColors.current.divider,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .background(extra.swatchAccent, CircleShape)
            ) {
                if (selected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = extra.swatchBg, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = mode.labelBn,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = palette.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 12.sp, color = LocalQuranColors.current.subText)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
