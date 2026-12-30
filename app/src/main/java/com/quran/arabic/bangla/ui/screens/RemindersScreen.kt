package com.quran.arabic.bangla.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.alarm.AlarmActivity
import com.quran.arabic.bangla.alarm.AlarmSoundType
import com.quran.arabic.bangla.alarm.QuranReminder
import com.quran.arabic.bangla.alarm.ReminderScheduler
import com.quran.arabic.bangla.audio.QuranPlayer
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.ui.components.DeleteTier
import com.quran.arabic.bangla.ui.components.MultiStepDeleteDialog
import com.quran.arabic.bangla.ui.components.PendingDeleteRequest
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    surahs: List<Surah>,
    reminders: List<QuranReminder>,
    reciterId: String,
    use24HourTime: Boolean = false,
    useBanglaDigits: Boolean = true,
    banglaFont: FontFamily,
    onToggle24HourTime: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onSaveReminder: (QuranReminder) -> Unit,
    onDeleteReminder: (Int) -> Unit,
    onDownloadAlarmAyah: (surahId: Int, ayahNum: Int) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    var editingReminder by remember { mutableStateOf<QuranReminder?>(null) }
    var pendingDelete by remember { mutableStateOf<PendingDeleteRequest?>(null) }
    val canExact = remember { ReminderScheduler.canScheduleExact(context) }
    val nextUpcoming = remember(reminders) { ReminderScheduler.getNextUpcomingReminder(reminders) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingReminder = QuranReminder() },
                containerColor = extraColors.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_reminder_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "নতুন রিমাইন্ডার")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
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
                        text = "কুরআন রিমাইন্ডার ও অ্যালার্ম",
                        color = extraColors.headerFg,
                        fontFamily = banglaFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f).padding(start = 6.dp)
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
                    .navigationBarsPadding()
            ) {
                // Respectful Islamic etiquette note
                item {
                    Surface(
                        color = extraColors.playingCardBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "আদব ও সতর্কতা: বাথরুম বা অসতর্ক পরিবেশে কুরআনের আয়াত হঠাৎ বাজা এড়াতে ডিফল্ট সিস্টেম অ্যালার্ম রাখা হয়েছে। আপনি চাইলে নিজের সুবিধামতো আয়াতুল কুরসি বা যেকোনো আয়াত অফলাইনে ডাউনলোড করে অ্যালার্ম সাউন্ড হিসেবে ব্যবহার করতে পারেন।",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Exact alarm permission card for Android 12+
                if (!canExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "সঠিক সময়ে অ্যালার্মের অনুমতি প্রয়োজন",
                                    fontFamily = banglaFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extraColors.accent
                                )
                                Text(
                                    text = "একদম নির্ধারিত মিনিটে অ্যালার্ম বাজাতে নিচের বাটনে ট্যাপ করে অনুমতি দিন।",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = extraColors.subText
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(
                                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                                Uri.parse("package:${context.packageName}")
                                            )
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            onToast("সেটিংস খোলা যায়নি।")
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("অনুমতি দিন", fontFamily = banglaFont)
                                }
                            }
                        }
                    }
                }

                // Next alarm countdown + format toggle + test alarm
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            if (nextUpcoming != null) {
                                val (rem, triggerMs) = nextUpcoming
                                val delta = triggerMs - System.currentTimeMillis()
                                val timeStr = QuranReminder.formatTimeDisplay(
                                    rem.hour, rem.minute, use24HourTime, useBanglaDigits, includePeriodBn = true
                                )
                                Text(
                                    text = "পরবর্তী অ্যালার্ম: ${QuranReminder.formatCountdownBn(delta, useBanglaDigits)}",
                                    fontFamily = banglaFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extraColors.accent
                                )
                                Text(
                                    text = "${rem.label} · $timeStr",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = extraColors.subText
                                )
                            } else {
                                Text(
                                    text = "সক্রিয় কোনো অ্যালার্ম নেই",
                                    fontFamily = banglaFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extraColors.subText
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (use24HourTime) "সময় ফরম্যাট: ২৪ ঘণ্টা" else "সময় ফরম্যাট: ১২ ঘণ্টা (AM/PM)",
                                    fontFamily = banglaFont,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = use24HourTime,
                                    onCheckedChange = onToggle24HourTime
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        val firstId = nextUpcoming?.first?.id ?: reminders.firstOrNull()?.id ?: -1
                                        val testIntent = Intent(context, AlarmActivity::class.java).apply {
                                            putExtra(ReminderScheduler.EXTRA_REMINDER_ID, firstId)
                                            putExtra(AlarmActivity.EXTRA_IS_TEST, true)
                                        }
                                        context.startActivity(testIntent)
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("টেস্ট অ্যালার্ম", fontFamily = banglaFont, fontSize = 13.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            try {
                                                val fallback = Intent(
                                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                    Uri.parse("package:${context.packageName}")
                                                )
                                                context.startActivity(fallback)
                                            } catch (_: Exception) {
                                                onToast("ব্যাটারি সেটিংস খোলা যায়নি।")
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("ব্যাটারি গাইড", fontFamily = banglaFont, fontSize = 13.sp)
                                }
                            }
                            Text(
                                text = "Xiaomi / Realme / Vivo / Oppo ফোনে অ্যালার্ম মিস না হওয়ার জন্য ব্যাটারি সেটিংস থেকে এই অ্যাপটি 'No restrictions' / 'Unrestricted' করে দিন।",
                                fontFamily = banglaFont,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = extraColors.subText
                            )
                        }
                    }
                }

                // Quick reminder templates
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "দ্রুত টেমপ্লেট যুক্ত করুন",
                                fontFamily = banglaFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = extraColors.accent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                QuranReminder.templates().forEach { tpl ->
                                    val tLabel = QuranReminder.formatTimeDisplay(
                                        tpl.hour, tpl.minute, use24HourTime, useBanglaDigits, includePeriodBn = false
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            val fresh = tpl.copy(id = (System.currentTimeMillis() and 0x7FFFFFFF).toInt())
                                            onSaveReminder(fresh)
                                            onToast("${tpl.label} যুক্ত হয়েছে")
                                        },
                                        label = {
                                            Text(
                                                text = "${tpl.label} ($tLabel)",
                                                fontFamily = banglaFont,
                                                fontSize = 11.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (reminders.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(Icons.Filled.Alarm, contentDescription = null, tint = extraColors.subText, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("এখনো কোনো রিমাইন্ডার নেই", fontFamily = banglaFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("উপরের টেমপ্লেট থেকে অথবা নিচের '+' বাটনে ক্লিক করে নতুন অ্যালার্ম যোগ করুন।", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                            }
                        }
                    }
                } else {
                    items(reminders, key = { it.id }) { reminder ->
                        val soundLabel = when (reminder.soundType) {
                            AlarmSoundType.SYSTEM_ALARM -> "সিস্টেম অ্যালার্ম টোন"
                            AlarmSoundType.PRESET_AYAH -> {
                                QuranReminder.PRESET_SOUNDS.firstOrNull {
                                    it.surah == reminder.soundSurah && it.ayah == reminder.soundAyah
                                }?.labelBn ?: "সূরা ${QuranText.bnNum(reminder.soundSurah)}:${QuranText.bnNum(reminder.soundAyah)}"
                            }
                            AlarmSoundType.CUSTOM_AYAH ->
                                "সূরা ${QuranText.bnNum(reminder.soundSurah)}:${QuranText.bnNum(reminder.soundAyah)}"
                        }
                        val targetSurahBn = surahs.getOrNull(reminder.openSurahId - 1)?.bn ?: "আল ফাতিহা"

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { editingReminder = reminder }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = QuranReminder.formatTimeDisplay(
                                                reminder.hour, reminder.minute, use24HourTime, useBanglaDigits, includePeriodBn = true
                                            ),
                                            fontFamily = banglaFont,
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (reminder.enabled) extraColors.accent else extraColors.subText
                                        )
                                        Text(
                                            text = reminder.label,
                                            fontFamily = banglaFont,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Switch(
                                        checked = reminder.enabled,
                                        onCheckedChange = { enabled ->
                                            onSaveReminder(reminder.copy(enabled = enabled))
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                val daysText = if (reminder.daysOfWeek.size == 7) "প্রতিদিন"
                                else QuranReminder.DAY_LABELS.filter { it.first in reminder.daysOfWeek }.joinToString(", ") { it.second }
                                Text(
                                    text = "$daysText · সাউন্ড: $soundLabel · খুলবে: $targetSurahBn",
                                    fontFamily = banglaFont,
                                    fontSize = 12.sp,
                                    color = extraColors.subText
                                )
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    IconButton(onClick = { editingReminder = reminder }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "সম্পাদনা", tint = extraColors.accent)
                                    }
                                    IconButton(
                                        onClick = {
                                            val timeStr = QuranReminder.formatTimeDisplay(
                                                reminder.hour, reminder.minute, use24HourTime, useBanglaDigits, includePeriodBn = true
                                            )
                                            pendingDelete = PendingDeleteRequest(
                                                title = "রিমাইন্ডার অ্যালার্ম মুছবেন?",
                                                itemLabel = "${reminder.label} ($timeStr)",
                                                impactSummary = "এই নির্ধারিত অ্যালার্মটি বন্ধ ও স্থায়ীভাবে মুছে যাবে।",
                                                tier = DeleteTier.MEDIUM,
                                                confirmButtonLabel = "অ্যালার্ম মুছুন",
                                                onConfirm = { onDeleteReminder(reminder.id) }
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "মুছুন", tint = extraColors.subText)
                                    }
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

    editingReminder?.let { initial ->
        ReminderEditorDialog(
            initial = initial,
            surahs = surahs,
            reciterId = reciterId,
            use24HourTime = use24HourTime,
            banglaFont = banglaFont,
            onDownloadAlarmAyah = onDownloadAlarmAyah,
            onSave = { updated ->
                onSaveReminder(updated)
                editingReminder = null
            },
            onDismiss = { editingReminder = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ReminderEditorDialog(
    initial: QuranReminder,
    surahs: List<Surah>,
    reciterId: String,
    use24HourTime: Boolean,
    banglaFont: FontFamily,
    onDownloadAlarmAyah: (surahId: Int, ayahNum: Int) -> Unit,
    onSave: (QuranReminder) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current

    val timeState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = use24HourTime
    )
    var label by remember { mutableStateOf(initial.label) }
    var days by remember { mutableStateOf(initial.daysOfWeek) }
    var soundType by remember { mutableStateOf(initial.soundType) }
    var soundSurah by remember { mutableIntStateOf(initial.soundSurah) }
    var soundAyah by remember { mutableIntStateOf(initial.soundAyah) }
    var customSurahInput by remember { mutableStateOf(initial.soundSurah.toString()) }
    var customAyahInput by remember { mutableStateOf(initial.soundAyah.toString()) }
    var openSurahInput by remember { mutableStateOf(initial.openSurahId.toString()) }

    val targetSurahForSound = if (soundType == AlarmSoundType.CUSTOM_AYAH) {
        customSurahInput.toIntOrNull()?.coerceIn(1, 114) ?: 2
    } else soundSurah
    val targetAyahForSound = if (soundType == AlarmSoundType.CUSTOM_AYAH) {
        val maxA = surahs.getOrNull(targetSurahForSound - 1)?.count ?: 1
        customAyahInput.toIntOrNull()?.coerceIn(1, maxA) ?: 1
    } else soundAyah

    val isAlarmAudioCached = remember(reciterId, targetSurahForSound, targetAyahForSound, soundType) {
        soundType != AlarmSoundType.SYSTEM_ALARM &&
            QuranPlayer.arabicFile(context, reciterId, targetSurahForSound, targetAyahForSound).exists()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("রিমাইন্ডার সেট করুন", fontFamily = banglaFont, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    TimePicker(state = timeState)
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("রিমাইন্ডারের নাম", fontFamily = banglaFont) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("দিন নির্বাচন", fontFamily = banglaFont, fontSize = 13.sp, color = extraColors.subText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuranReminder.DAY_LABELS.forEach { (calDay, lbl) ->
                        val active = calDay in days
                        FilterChip(
                            selected = active,
                            onClick = {
                                days = if (active && days.size > 1) days - calDay else days + calDay
                            },
                            label = { Text(lbl, fontFamily = banglaFont, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = openSurahInput,
                    onValueChange = { openSurahInput = it.filter { c -> c.isDigit() } },
                    label = { Text("অ্যালার্ম থেকে কোন সূরা খুলবে (১-১১৪)", fontFamily = banglaFont) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("অ্যালার্ম সাউন্ড", fontFamily = banglaFont, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = extraColors.accent)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { soundType = AlarmSoundType.SYSTEM_ALARM }
                ) {
                    RadioButton(selected = soundType == AlarmSoundType.SYSTEM_ALARM, onClick = { soundType = AlarmSoundType.SYSTEM_ALARM })
                    Text("সিস্টেম অ্যালার্ম টোন (ডিফল্ট · আদবসম্মত)", fontFamily = banglaFont, fontSize = 13.sp)
                }

                QuranReminder.PRESET_SOUNDS.forEach { preset ->
                    val selected = soundType == AlarmSoundType.PRESET_AYAH &&
                        soundSurah == preset.surah && soundAyah == preset.ayah
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                soundType = AlarmSoundType.PRESET_AYAH
                                soundSurah = preset.surah
                                soundAyah = preset.ayah
                            }
                    ) {
                        RadioButton(selected = selected, onClick = {
                            soundType = AlarmSoundType.PRESET_AYAH
                            soundSurah = preset.surah
                            soundAyah = preset.ayah
                        })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(preset.labelBn, fontFamily = banglaFont, fontSize = 13.sp)
                            Text(preset.subtitleBn, fontFamily = banglaFont, fontSize = 11.sp, color = extraColors.subText)
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { soundType = AlarmSoundType.CUSTOM_AYAH }
                ) {
                    RadioButton(selected = soundType == AlarmSoundType.CUSTOM_AYAH, onClick = { soundType = AlarmSoundType.CUSTOM_AYAH })
                    Text("যেকোনো কাস্টম সূরা ও আয়াত", fontFamily = banglaFont, fontSize = 13.sp)
                }

                if (soundType == AlarmSoundType.CUSTOM_AYAH) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = customSurahInput,
                            onValueChange = { customSurahInput = it.filter { c -> c.isDigit() } },
                            label = { Text("সূরা (১-১১৪)", fontFamily = banglaFont) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customAyahInput,
                            onValueChange = { customAyahInput = it.filter { c -> c.isDigit() } },
                            label = { Text("আয়াত", fontFamily = banglaFont) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (soundType != AlarmSoundType.SYSTEM_ALARM) {
                    OutlinedButton(
                        onClick = { onDownloadAlarmAyah(targetSurahForSound, targetAyahForSound) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isAlarmAudioCached) Icons.Filled.CheckCircle else Icons.Filled.Download,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAlarmAudioCached) "অফলাইনে প্রস্তুত ✓" else "অফলাইনের জন্য আয়াতটি ডাউনলোড করুন",
                            fontFamily = banglaFont,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val safeOpen = openSurahInput.toIntOrNull()?.coerceIn(1, 114) ?: 1
                onSave(
                    initial.copy(
                        label = label.trim().ifBlank { "কুরআন তিলাওয়াতের সময়" },
                        hour = timeState.hour,
                        minute = timeState.minute,
                        daysOfWeek = days.ifEmpty { QuranReminder.ALL_DAYS },
                        enabled = true,
                        soundType = soundType,
                        soundSurah = targetSurahForSound,
                        soundAyah = targetAyahForSound,
                        openSurahId = safeOpen
                    )
                )
            }) {
                Text("সংরক্ষণ", fontFamily = banglaFont)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", fontFamily = banglaFont)
            }
        }
    )
}
