package com.quran.arabic.bangla.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AppThemeMode
import com.quran.arabic.bangla.data.ArabicFontOption
import com.quran.arabic.bangla.data.BookmarkMeta
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import com.quran.arabic.bangla.ui.theme.paletteFor
import kotlin.math.roundToInt

@Composable
fun JumpAyahDialog(
    maxAyah: Int,
    onJump: (Int) -> Unit,
    onInvalid: () -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }

    fun submit() {
        val normalized = QuranText.latinDigits(input.trim())
        val parsed = normalized.toIntOrNull()
        if (parsed != null && normalized.matches(Regex("\\d{1,3}")) && parsed in 1..maxAyah) {
            onJump(parsed)
        } else {
            onInvalid()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text(text = stringResource(R.string.jump_dialog_title)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                placeholder = { Text(text = "১ থেকে ${QuranText.bnNum(maxAyah)}") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(onGo = { submit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jump_ayah_input")
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("jump_cancel_button")
            ) {
                Text(text = stringResource(R.string.cancel_label))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { submit() },
                modifier = Modifier.testTag("jump_confirm_button")
            ) {
                Text(text = stringResource(R.string.jump_action))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookmarkNoteDialog(
    title: String,
    initialMeta: BookmarkMeta,
    isBookmarked: Boolean,
    onSave: (category: String, note: String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    var category by remember(initialMeta) { mutableStateOf(initialMeta.category) }
    var note by remember(initialMeta) { mutableStateOf(initialMeta.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text(text = "বুকমার্ক · $title", fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "বিভাগ নির্বাচন করুন",
                    fontSize = 14.sp,
                    color = LocalQuranColors.current.subText
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    QuranConstants.BOOKMARK_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 13.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ব্যক্তিগত নোট (ঐচ্ছিক)") },
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bookmark_note_input")
                )
            }
        },
        dismissButton = {
            if (isBookmarked) {
                TextButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("bookmark_remove_button")
                ) {
                    Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel_label))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(category, note) },
                modifier = Modifier.testTag("bookmark_save_button")
            ) {
                Text("সংরক্ষণ")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickAppearanceSheet(
    preferences: UserPreferences,
    arabicFont: FontFamily,
    onThemeChange: (AppThemeMode) -> Unit,
    onArabicFontChange: (ArabicFontOption) -> Unit,
    onArabicSizeChange: (Int) -> Unit,
    onTextSizeChange: (Int) -> Unit,
    onBanglaToggle: (Boolean) -> Unit,
    onEnglishToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "দ্রুত ফন্ট ও থিম পরিবর্তন",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Theme swatches
            Text(
                text = "থিম মোড",
                fontSize = 14.sp,
                color = LocalQuranColors.current.subText
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AppThemeMode.entries) { mode ->
                    val p = paletteFor(mode).extra
                    val selected = mode == preferences.themeMode
                    Surface(
                        color = p.swatchBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .width(86.dp)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else LocalQuranColors.current.divider,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onThemeChange(mode) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(p.swatchAccent, CircleShape)
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = p.swatchBg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mode.labelBn.substringBefore(" "),
                                fontSize = 11.sp,
                                color = paletteFor(mode).colorScheme.onBackground,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "আরবি ফন্ট",
                fontSize = 14.sp,
                color = LocalQuranColors.current.subText
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ArabicFontOption.entries.forEach { option ->
                    FilterChip(
                        selected = option == preferences.arabicFont,
                        onClick = { onArabicFontChange(option) },
                        label = { Text(option.displayName, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                fontFamily = arabicFont,
                fontSize = preferences.arabicFontSize.sp,
                lineHeight = (preferences.arabicFontSize * 1.9f).sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${stringResource(R.string.arabic_font_label)}: ${QuranText.bnNum(preferences.arabicFontSize)}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Slider(
                value = preferences.arabicFontSize.toFloat(),
                onValueChange = { onArabicSizeChange(it.roundToInt()) },
                valueRange = QuranConstants.MIN_ARABIC_SIZE.toFloat()..QuranConstants.MAX_ARABIC_SIZE.toFloat()
            )

            Text(
                text = "${stringResource(R.string.translation_font_label)}: ${QuranText.bnNum(preferences.textFontSize)}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Slider(
                value = preferences.textFontSize.toFloat(),
                onValueChange = { onTextSizeChange(it.roundToInt()) },
                valueRange = QuranConstants.MIN_TEXT_SIZE.toFloat()..QuranConstants.MAX_TEXT_SIZE.toFloat()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = preferences.showBangla,
                    onClick = { onBanglaToggle(!preferences.showBangla) },
                    label = { Text("বাংলা অনুবাদ") }
                )
                FilterChip(
                    selected = preferences.showEnglish,
                    onClick = { onEnglishToggle(!preferences.showEnglish) },
                    label = { Text("English") }
                )
            }
        }
    }
}
