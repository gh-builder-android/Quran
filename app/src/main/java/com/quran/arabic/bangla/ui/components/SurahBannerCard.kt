package com.quran.arabic.bangla.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

/**
 * Decorative Islamic Surah banner shown at the top of each surah in ReaderScreen.
 * Displays surah number, Arabic name, Bangla name & meaning, revelation place, ayah count.
 * Clicking anywhere on the banner opens the Shaan-e-Nuzul / revelation context sheet.
 * Also provides direct Arabic & Bangla audio playback controls below the banner.
 */
@Composable
fun SurahBannerCard(
    surah: Surah,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    isPlayingArabic: Boolean,
    isPlayingBangla: Boolean,
    isBanglaDownloaded: Boolean,
    onBannerClick: () -> Unit,
    onPlayArabic: () -> Unit,
    onPlayBangla: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalQuranColors.current
    val accent = extraColors.arabicAccent
    val borderColor = accent.copy(alpha = 0.42f)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            extraColors.headerBg,
                            extraColors.headerBg.copy(alpha = 0.92f)
                        )
                    )
                )
                .border(1.5.dp, extraColors.headerAccent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                .clickable(onClick = onBannerClick)
                .testTag("surah_banner_${surah.id}")
        ) {
            // Subtle geometric Islamic corner ornaments
            Canvas(modifier = Modifier.matchParentSize()) {
                val inset = 8.dp.toPx()
                val w = size.width
                val h = size.height
                val lineColor = extraColors.headerAccent.copy(alpha = 0.28f)

                // Inner thin decorative frame
                drawRect(
                    color = lineColor,
                    topLeft = Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(w - inset * 2, h - inset * 2),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Small diamond ornaments at the 4 inner corners
                val r = 5.dp.toPx()
                val corners = listOf(
                    Offset(inset, inset),
                    Offset(w - inset, inset),
                    Offset(inset, h - inset),
                    Offset(w - inset, h - inset)
                )
                corners.forEach { c ->
                    val diamond = Path().apply {
                        moveTo(c.x, c.y - r)
                        lineTo(c.x + r, c.y)
                        lineTo(c.x, c.y + r)
                        lineTo(c.x - r, c.y)
                        close()
                    }
                    drawPath(diamond, color = extraColors.headerAccent.copy(alpha = 0.5f))
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BannerPill(
                        text = "সূরা ${QuranText.bnNum(surah.id)}",
                        bg = extraColors.headerAccent.copy(alpha = 0.22f),
                        fg = extraColors.headerAccent,
                        banglaFont = banglaFont
                    )
                    BannerPill(
                        text = if (surah.meccan) "মক্কী" else "মাদানী",
                        bg = Color(0x26FFFFFF),
                        fg = extraColors.headerFg,
                        banglaFont = banglaFont
                    )
                    BannerPill(
                        text = "${QuranText.bnNum(surah.count)} আয়াত",
                        bg = Color(0x26FFFFFF),
                        fg = extraColors.headerFg,
                        banglaFont = banglaFont
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = surah.ar,
                    color = extraColors.headerAccent,
                    fontSize = 38.sp,
                    fontFamily = arabicFont,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = surah.bn,
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                if (surah.meaning.isNotBlank()) {
                    Text(
                        text = "অর্থ: ${surah.meaning}",
                        color = extraColors.headerFg.copy(alpha = 0.85f),
                        fontFamily = banglaFont,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(
                    color = extraColors.headerAccent.copy(alpha = 0.30f),
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.HistoryEdu,
                        contentDescription = null,
                        tint = extraColors.headerAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "শানে নুযূল ও নাযিলের প্রেক্ষাপট দেখতে ট্যাপ করুন",
                        color = extraColors.headerAccent,
                        fontFamily = banglaFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Direct Arabic & Bangla audio quick-start buttons right inside Reader
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            BannerAudioButton(
                label = if (isPlayingArabic) "আরবি বন্ধ করুন" else "আরবি তেলাওয়াত",
                icon = if (isPlayingArabic) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                active = isPlayingArabic,
                showOfflineCheck = false,
                banglaFont = banglaFont,
                onClick = onPlayArabic,
                testTag = "banner_play_arabic",
                modifier = Modifier.weight(1f)
            )
            BannerAudioButton(
                label = if (isPlayingBangla) "বাংলা বন্ধ করুন" else "বাংলা অনুবাদ অডিও",
                icon = if (isPlayingBangla) Icons.Filled.Stop else Icons.Filled.Headphones,
                active = isPlayingBangla,
                showOfflineCheck = isBanglaDownloaded && !isPlayingBangla,
                banglaFont = banglaFont,
                onClick = onPlayBangla,
                testTag = "banner_play_bangla",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BannerPill(
    text: String,
    bg: Color,
    fg: Color,
    banglaFont: FontFamily
) {
    Surface(color = bg, shape = RoundedCornerShape(20.dp)) {
        Text(
            text = text,
            color = fg,
            fontFamily = banglaFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun BannerAudioButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    showOfflineCheck: Boolean,
    banglaFont: FontFamily,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val extraColors = LocalQuranColors.current
    Surface(
        color = if (active) extraColors.accent else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (active) extraColors.accent else extraColors.divider,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onPrimary else extraColors.accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                fontFamily = banglaFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            if (showOfflineCheck) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "অফলাইনে প্রস্তুত",
                    tint = extraColors.accent,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
