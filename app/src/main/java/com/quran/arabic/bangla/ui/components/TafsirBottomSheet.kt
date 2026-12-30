package com.quran.arabic.bangla.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.Ayah
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.TafsirDisplayMode
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TafsirBottomSheet(
    surah: Surah,
    ayah: Ayah,
    preferences: UserPreferences,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    fetchTafsir: suspend (slug: String, surahId: Int, ayahNum: Int) -> String?,
    onDisplayModeChange: (TafsirDisplayMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extraColors = LocalQuranColors.current

    val primaryEdition = remember(preferences.primaryTafsirSlug) {
        QuranConstants.VERIFIED_TAFSIRS.firstOrNull { it.slug == preferences.primaryTafsirSlug }
            ?: QuranConstants.VERIFIED_TAFSIRS[0]
    }
    val secondaryEdition = remember(preferences.secondaryTafsirSlug) {
        QuranConstants.VERIFIED_TAFSIRS.firstOrNull { it.slug == preferences.secondaryTafsirSlug }
            ?: QuranConstants.VERIFIED_TAFSIRS[1]
    }

    var primaryText by remember(primaryEdition.slug, ayah.surah, ayah.num) { mutableStateOf<String?>(null) }
    var secondaryText by remember(secondaryEdition.slug, ayah.surah, ayah.num) { mutableStateOf<String?>(null) }
    var loadingPrimary by remember(primaryEdition.slug, ayah.surah, ayah.num) { mutableStateOf(false) }
    var loadingSecondary by remember(secondaryEdition.slug, ayah.surah, ayah.num) { mutableStateOf(false) }

    val showPrimary = preferences.tafsirDisplayMode != TafsirDisplayMode.SECONDARY
    val showSecondary = preferences.tafsirDisplayMode != TafsirDisplayMode.PRIMARY

    LaunchedEffect(showPrimary, primaryEdition.slug, ayah.surah, ayah.num) {
        if (showPrimary && primaryText == null) {
            loadingPrimary = true
            primaryText = fetchTafsir(primaryEdition.slug, ayah.surah, ayah.num)
            loadingPrimary = false
        }
    }

    LaunchedEffect(showSecondary, secondaryEdition.slug, ayah.surah, ayah.num) {
        if (showSecondary && secondaryText == null) {
            loadingSecondary = true
            secondaryText = fetchTafsir(secondaryEdition.slug, ayah.surah, ayah.num)
            loadingSecondary = false
        }
    }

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
                text = "তাফসীর · সূরা ${surah.bn} ${QuranText.bnNum(ayah.surah)}:${QuranText.bnNum(ayah.num)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = banglaFont,
                color = extraColors.accent
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Display Mode Switcher: Primary / Secondary / Both together
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TafsirDisplayMode.entries.forEach { mode ->
                    FilterChip(
                        selected = preferences.tafsirDisplayMode == mode,
                        onClick = { onDisplayModeChange(mode) },
                        label = { Text(mode.labelBn, fontFamily = banglaFont, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = ayah.ar,
                        fontFamily = arabicFont,
                        fontSize = 22.sp,
                        lineHeight = 40.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ayah.bn,
                        fontFamily = banglaFont,
                        fontSize = 13.sp,
                        color = extraColors.subText
                    )
                }
            }

            if (showPrimary) {
                Spacer(modifier = Modifier.height(14.dp))
                TafsirBlock(
                    title = primaryEdition.nameBn,
                    subtitle = primaryEdition.authorOrPublisher,
                    isLoading = loadingPrimary,
                    text = primaryText,
                    banglaFont = banglaFont
                )
            }

            if (showPrimary && showSecondary) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = extraColors.divider)
            }

            if (showSecondary) {
                Spacer(modifier = Modifier.height(12.dp))
                TafsirBlock(
                    title = secondaryEdition.nameBn,
                    subtitle = secondaryEdition.authorOrPublisher,
                    isLoading = loadingSecondary,
                    text = secondaryText,
                    banglaFont = banglaFont
                )
            }
        }
    }
}

@Composable
private fun TafsirBlock(
    title: String,
    subtitle: String,
    isLoading: Boolean,
    text: String?,
    banglaFont: FontFamily
) {
    val extraColors = LocalQuranColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontFamily = banglaFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            fontSize = 11.sp,
            color = extraColors.subText
        )
        Spacer(modifier = Modifier.height(8.dp))
        when {
            isLoading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                    Text("তাফসীর লোড হচ্ছে…", fontFamily = banglaFont, fontSize = 13.sp)
                }
            }
            text.isNullOrBlank() -> {
                Text(
                    text = "তাফসীর লোড করা যায়নি। ইন্টারনেট সংযোগ চালু করে চেষ্টা করুন অথবা তাফসীর ট্যাব থেকে অফলাইনে ডাউনলোড করে নিন।",
                    fontFamily = banglaFont,
                    fontSize = 13.sp,
                    color = extraColors.subText
                )
            }
            else -> {
                Text(
                    text = text,
                    fontFamily = banglaFont,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
