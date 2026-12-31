package com.quran.arabic.bangla.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun ZakatCalculatorScreen(
    useBanglaDigits: Boolean,
    banglaFont: FontFamily,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current

    var useSilverNisab by remember { mutableStateOf(true) }
    var useGramUnit by remember { mutableStateOf(false) } // false = ভরি, true = গ্রাম

    var cashInput by remember { mutableStateOf("") }
    var businessInput by remember { mutableStateOf("") }
    var receivableInput by remember { mutableStateOf("") }
    var goldWeightInput by remember { mutableStateOf("") }
    var goldRateInput by remember { mutableStateOf("140000") } // default placeholder rate editable by user
    var silverWeightInput by remember { mutableStateOf("") }
    var silverRateInput by remember { mutableStateOf("2200") }
    var debtInput by remember { mutableStateOf("") }

    fun num(raw: String): Double =
        QuranText.latinDigits(raw).replace(",", "").trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val voriToGram = 11.664
    val goldWeightVori = if (useGramUnit) num(goldWeightInput) / voriToGram else num(goldWeightInput)
    val silverWeightVori = if (useGramUnit) num(silverWeightInput) / voriToGram else num(silverWeightInput)

    val goldValue = goldWeightVori * num(goldRateInput)
    val silverValue = silverWeightVori * num(silverRateInput)
    val totalAssets = num(cashInput) + num(businessInput) + num(receivableInput) + goldValue + silverValue
    val liabilities = num(debtInput)
    val netAssets = (totalAssets - liabilities).coerceAtLeast(0.0)

    val nisabAmount = if (useSilverNisab) 52.5 * num(silverRateInput) else 7.5 * num(goldRateInput)
    val isZakatDue = netAssets > 0.0 && nisabAmount > 0.0 && netAssets >= nisabAmount
    val zakatDue = if (isZakatDue) netAssets * 0.025 else 0.0

    fun formatMoney(amount: Double): String {
        val rounded = amount.roundToLong()
        val formatted = String.format(Locale.US, "%,d", rounded)
        return "৳ ${QuranText.formatDigits(formatted, useBanglaDigits)}"
    }

    fun shareSummary() {
        val summary = buildString {
            appendLine("যাকাত হিসাবের সারসংক্ষেপ")
            appendLine("──────────────")
            appendLine("মোট সম্পদ: ${formatMoney(totalAssets)}")
            appendLine("বাদযোগ্য ঋণ/দায়: ${formatMoney(liabilities)}")
            appendLine("নিট সম্পদ: ${formatMoney(netAssets)}")
            appendLine("নেসাব (${if (useSilverNisab) "৫২.৫ ভরি রূপা" else "৭.৫ ভরি স্বর্ণ"}): ${formatMoney(nisabAmount)}")
            if (isZakatDue) {
                appendLine("প্রদেয় যাকাত (২.৫%): ${formatMoney(zakatDue)}")
            } else {
                appendLine("ফলাফল: বর্তমান হিসাবে যাকাত ফরজ হয়নি।")
            }
            appendLine("\n(হিসাবের আগে বাজারদর ও বিজ্ঞ আলেমের সাথে যাচাই করুন।)")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "যাকাত হিসাব শেয়ার করুন"))
        } catch (_: Exception) {
            Toast.makeText(context, "শেয়ার করা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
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
                    text = "যাকাত ক্যালকুলেটর",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
                .navigationBarsPadding()
        ) {
            // Instant Result Card
            item {
                Surface(
                    color = extraColors.playingCardBg,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Calculate, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isZakatDue) "আপনার প্রদেয় যাকাত (২.৫%)" else "নেসাব অনুযায়ী ফলাফল",
                                fontFamily = banglaFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extraColors.subText
                            )
                        }
                        Text(
                            text = if (isZakatDue) formatMoney(zakatDue) else "যাকাত ফরজ হয়নি",
                            fontFamily = banglaFont,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent,
                            modifier = Modifier.testTag("zakat_result_text")
                        )
                        HorizontalDivider(color = extraColors.accent.copy(alpha = 0.2f))
                        ResultMetricRow("মোট সম্পদ", formatMoney(totalAssets), banglaFont)
                        ResultMetricRow("বাদযোগ্য ঋণ", formatMoney(liabilities), banglaFont)
                        ResultMetricRow("নিট সম্পদ", formatMoney(netAssets), banglaFont)
                        ResultMetricRow(
                            if (useSilverNisab) "রূপার নেসাব (৫২.৫ ভরি)" else "স্বর্ণের নেসাব (৭.৫ ভরি)",
                            formatMoney(nisabAmount),
                            banglaFont
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Button(
                                onClick = { shareSummary() },
                                colors = ButtonDefaults.buttonColors(containerColor = extraColors.accent),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("হিসাব শেয়ার", fontFamily = banglaFont, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    cashInput = ""
                                    businessInput = ""
                                    receivableInput = ""
                                    goldWeightInput = ""
                                    silverWeightInput = ""
                                    debtInput = ""
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("রিসেট", fontFamily = banglaFont, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Nisab & Unit Settings
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text("নেসাব মানদণ্ড নির্বাচন করুন", fontFamily = banglaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = useSilverNisab,
                                onClick = { useSilverNisab = true },
                                label = { Text("রূপা (৫২.৫ ভরি)", fontFamily = banglaFont, fontSize = 12.sp) }
                            )
                            FilterChip(
                                selected = !useSilverNisab,
                                onClick = { useSilverNisab = false },
                                label = { Text("স্বর্ণ (৭.৫ ভরি)", fontFamily = banglaFont, fontSize = 12.sp) }
                            )
                        }
                        Text("স্বর্ণ/রূপার ওজনের একক", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !useGramUnit,
                                onClick = { useGramUnit = false },
                                label = { Text("ভরি", fontFamily = banglaFont, fontSize = 12.sp) }
                            )
                            FilterChip(
                                selected = useGramUnit,
                                onClick = { useGramUnit = true },
                                label = { Text("গ্রাম", fontFamily = banglaFont, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            // Assets Inputs
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                        Text("সম্পদের বিবরণ (টাকায়)", fontFamily = banglaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = extraColors.accent)
                        ZakatInputField("নগদ টাকা ও ব্যাংক ব্যালেন্স", cashInput, { cashInput = it }, banglaFont)
                        ZakatInputField("ব্যবসায়িক পণ্য / বিনিয়োগ", businessInput, { businessInput = it }, banglaFont)
                        ZakatInputField("নিশ্চিত পাওনা টাকা", receivableInput, { receivableInput = it }, banglaFont)

                        Spacer(modifier = Modifier.height(2.dp))
                        val unitLabel = if (useGramUnit) "গ্রাম" else "ভরি"
                        Text("স্বর্ণ ও রূপা (বাজারদর নিজে আপডেট করুন)", fontFamily = banglaFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ZakatInputField("স্বর্ণের ওজন ($unitLabel)", goldWeightInput, { goldWeightInput = it }, banglaFont, Modifier.weight(1f))
                            ZakatInputField("প্রতি ভরি স্বর্ণ (৳)", goldRateInput, { goldRateInput = it }, banglaFont, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ZakatInputField("রূপার ওজন ($unitLabel)", silverWeightInput, { silverWeightInput = it }, banglaFont, Modifier.weight(1f))
                            ZakatInputField("প্রতি ভরি রূপা (৳)", silverRateInput, { silverRateInput = it }, banglaFont, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Text("বাদযোগ্য ঋণ ও দায়", fontFamily = banglaFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        ZakatInputField("বর্তমান ঋণ / বকেয়া বিল", debtInput, { debtInput = it }, banglaFont)

                        Text(
                            text = "বিঃদ্রঃ: ১ ভরি = ১১.৬৬৪ গ্রাম। যাকাত ফরজ হতে নেসাব পরিমাণ সম্পদ পূর্ণ ১ চন্দ্রবর্ষ (হিজরি বছর) মালিকানায় থাকতে হয়। অনুগ্রহ করে বর্তমান স্থানীয় বাজারদর বসিয়ে হিসাব করুন।",
                            fontFamily = banglaFont,
                            fontSize = 11.sp,
                            lineHeight = 17.sp,
                            color = extraColors.subText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZakatInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    banglaFont: FontFamily,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = banglaFont, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultMetricRow(label: String, value: String, banglaFont: FontFamily) {
    val extraColors = LocalQuranColors.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, fontFamily = banglaFont, fontSize = 13.sp, color = extraColors.subText, modifier = Modifier.weight(1f))
        Text(value, fontFamily = banglaFont, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}
