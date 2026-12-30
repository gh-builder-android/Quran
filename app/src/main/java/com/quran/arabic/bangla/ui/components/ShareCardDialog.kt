package com.quran.arabic.bangla.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.Ayah
import com.quran.arabic.bangla.data.ShareCardGenerator
import com.quran.arabic.bangla.data.ShareCardTheme
import com.quran.arabic.bangla.data.Surah
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

@Composable
fun ShareCardDialog(
    surah: Surah,
    ayah: Ayah,
    useBanglaDigits: Boolean,
    banglaFont: FontFamily,
    onShareTextOnly: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current
    var theme by remember { mutableStateOf(ShareCardTheme.EMERALD_GOLD) }
    var showArabic by remember { mutableStateOf(true) }
    var showBangla by remember { mutableStateOf(true) }
    var showEnglish by remember { mutableStateOf(false) }

    val previewBitmap: Bitmap = remember(surah.id, ayah.num, theme, showArabic, showBangla, showEnglish, useBanglaDigits) {
        ShareCardGenerator.renderCard(
            context = context,
            surah = surah,
            ayah = ayah,
            theme = theme,
            showArabic = showArabic,
            showBangla = showBangla,
            showEnglish = showEnglish,
            useBanglaDigits = useBanglaDigits
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("আয়াত শেয়ার কার্ড", fontFamily = banglaFont, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Image(
                    bitmap = previewBitmap.asImageBitmap(),
                    contentDescription = "আয়াত কার্ড প্রিভিউ",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShareCardTheme.entries.forEach { t ->
                        val selected = t == theme
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(t.bgTop))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) extraColors.accent else extraColors.divider,
                                    shape = CircleShape
                                )
                                .clickable { theme = t }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = showArabic, onClick = { showArabic = !showArabic }, label = { Text("আরবি", fontFamily = banglaFont) })
                    FilterChip(selected = showBangla, onClick = { showBangla = !showBangla }, label = { Text("বাংলা", fontFamily = banglaFont) })
                    FilterChip(selected = showEnglish, onClick = { showEnglish = !showEnglish }, label = { Text("ইংরেজি", fontFamily = banglaFont) })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            try {
                                ShareCardGenerator.shareBitmap(context, previewBitmap, "quran_${surah.id}_${ayah.num}.png")
                            } catch (_: Exception) {
                                onToast("শেয়ার করা যায়নি।")
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ছবি শেয়ার", fontFamily = banglaFont, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            ShareCardGenerator.saveToGallery(context, previewBitmap, "Quran_${surah.id}_${ayah.num}.png")
                                .onSuccess { onToast(it) }
                                .onFailure { onToast("সংরক্ষণ ব্যর্থ হয়েছে") }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সেভ", fontFamily = banglaFont, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onShareTextOnly()
                onDismiss()
            }) {
                Text("শুধু টেক্সট শেয়ার", fontFamily = banglaFont)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বন্ধ", fontFamily = banglaFont) }
        }
    )
}
