package com.quran.arabic.bangla.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.HomeRow
import com.quran.arabic.bangla.data.HomeTab
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@Composable
fun HomeScreen(
    surahs: List<Surah>,
    preferences: UserPreferences,
    selectedTab: HomeTab,
    searchQuery: String,
    rows: List<HomeRow>,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onTabSelected: (HomeTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (surahId: Int, ayah: Int) -> Unit
) {
    val extraColors = LocalQuranColors.current
    val trimmedQuery = searchQuery.trim()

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
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_quran_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = extraColors.headerFg,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "১১৪ সূরা · ৬,২৩৬ আয়াত · অফলাইন",
                        color = extraColors.headerAccent,
                        fontFamily = banglaFont,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            if (preferences.lastSurah in 1..surahs.size) {
                val lastSurah = surahs[preferences.lastSurah - 1]
                val lastAyah = preferences.lastAyah.coerceIn(1, lastSurah.count)
                Surface(
                    color = extraColors.resumeCardBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenSurah(lastSurah.id, lastAyah) }
                        .testTag("resume_reading_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "শেষ পড়া: সূরা ${lastSurah.bn}, আয়াত ${QuranText.bnNum(lastAyah)}",
                            color = extraColors.resumeCardFg,
                            fontFamily = banglaFont,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = extraColors.resumeCardFg
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = extraColors.subText,
                        fontFamily = banglaFont,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = extraColors.subText)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_search), tint = extraColors.subText)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = extraColors.accent,
                    unfocusedBorderColor = extraColors.divider
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("search_input")
            )

            // 2 pill tabs: সূরা | পারা
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                listOf(
                    HomeTab.SURAH to stringResource(R.string.tab_surah),
                    HomeTab.JUZ to stringResource(R.string.tab_juz)
                ).forEach { (tab, label) ->
                    val active = tab == selectedTab
                    Surface(
                        color = if (active) extraColors.headerBg else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onTabSelected(tab) }
                            .testTag("tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                color = if (active) extraColors.headerFg else MaterialTheme.colorScheme.onSurface,
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_list")
            ) {
                if (rows.isEmpty()) {
                    item(key = "empty_state") {
                        HomeRowCard(
                            row = HomeRow(
                                key = "empty",
                                badge = "",
                                title = stringResource(R.string.search_empty_title),
                                subtitle = ""
                            ),
                            searchQuery = "",
                            arabicFont = arabicFont,
                            banglaFont = banglaFont,
                            onClick = null
                        )
                    }
                } else {
                    items(items = rows, key = { it.key }) { row ->
                        HomeRowCard(
                            row = row,
                            searchQuery = trimmedQuery,
                            arabicFont = arabicFont,
                            banglaFont = banglaFont,
                            onClick = if (row.surah > 0) {
                                { onOpenSurah(row.surah, row.ayah) }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeRowCard(
    row: HomeRow,
    searchQuery: String,
    arabicFont: FontFamily,
    banglaFont: FontFamily,
    onClick: (() -> Unit)?
) {
    val extraColors = LocalQuranColors.current
    val highlightedSubtitle = remember(row.subtitle, searchQuery, extraColors.highlightBg) {
        buildHighlightedText(row.subtitle, searchQuery, extraColors.highlightBg)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .let { mod -> if (onClick != null) mod.clickable(onClick = onClick) else mod }
            .testTag("row_${row.key}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            if (row.badge.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(extraColors.badgeBg, CircleShape)
                ) {
                    Text(
                        text = row.badge,
                        color = extraColors.badgeText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = banglaFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (row.subtitle.isNotEmpty()) {
                    Text(
                        text = highlightedSubtitle,
                        color = extraColors.subText,
                        fontFamily = banglaFont,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (row.arabic != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = row.arabic,
                    color = extraColors.arabicAccent,
                    fontSize = 22.sp,
                    fontFamily = arabicFont,
                    maxLines = 1
                )
            }
        }
    }
}

private fun buildHighlightedText(
    source: String,
    query: String,
    highlightColor: Color
): AnnotatedString {
    if (query.length < 2) return AnnotatedString(source)
    return buildAnnotatedString {
        append(source)
        val lowerSource = source.lowercase()
        val lowerQuery = query.lowercase()
        var startIndex = 0
        while (startIndex < lowerSource.length) {
            val found = lowerSource.indexOf(lowerQuery, startIndex)
            if (found < 0) break
            addStyle(
                style = SpanStyle(background = highlightColor, fontWeight = FontWeight.Bold),
                start = found,
                end = found + lowerQuery.length
            )
            startIndex = found + lowerQuery.length
        }
    }
}
