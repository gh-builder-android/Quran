package com.quran.arabic.bangla.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.QuranConstants
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.Surah

@Composable
fun QuickGoToDialog(
    surahs: List<Surah>,
    banglaFont: FontFamily,
    onJump: (surahId: Int, ayahNum: Int) -> Unit,
    onInvalid: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf("surah") } // surah | juz
    var surahInput by remember { mutableStateOf("1") }
    var ayahInput by remember { mutableStateOf("1") }
    var juzInput by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("দ্রুত যান (Go To)", fontFamily = banglaFont, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == "surah", onClick = { mode = "surah" }, label = { Text("সূরা ও আয়াত", fontFamily = banglaFont) })
                    FilterChip(selected = mode == "juz", onClick = { mode = "juz" }, label = { Text("পারা (১–৩০)", fontFamily = banglaFont) })
                }

                if (mode == "surah") {
                    OutlinedTextField(
                        value = surahInput,
                        onValueChange = { surahInput = it.filter { ch -> ch.isDigit() || ch in '\u09E6'..'\u09EF' } },
                        label = { Text("সূরা নম্বর (১–১১৪)", fontFamily = banglaFont) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ayahInput,
                        onValueChange = { ayahInput = it.filter { ch -> ch.isDigit() || ch in '\u09E6'..'\u09EF' } },
                        label = { Text("আয়াত নম্বর", fontFamily = banglaFont) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = juzInput,
                        onValueChange = { juzInput = it.filter { ch -> ch.isDigit() || ch in '\u09E6'..'\u09EF' } },
                        label = { Text("পারা নম্বর (১–৩০)", fontFamily = banglaFont) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "নির্বাচিত পারার শুরুতে সরাসরি নিয়ে যাবে।",
                        fontFamily = banglaFont,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (mode == "surah") {
                    val s = QuranText.latinDigits(surahInput).toIntOrNull()
                    val a = QuranText.latinDigits(ayahInput).toIntOrNull() ?: 1
                    val surah = s?.let { surahs.getOrNull(it - 1) }
                    if (surah != null && a in 1..surah.count) {
                        onJump(surah.id, a)
                        onDismiss()
                    } else {
                        onInvalid("সঠিক সূরা (১–১১৪) ও আয়াত নম্বর দিন")
                    }
                } else {
                    val j = QuranText.latinDigits(juzInput).toIntOrNull()
                    if (j != null && j in 1..QuranConstants.JUZ.size) {
                        val (s, a) = QuranConstants.JUZ[j - 1]
                        onJump(s, a)
                        onDismiss()
                    } else {
                        onInvalid("১ থেকে ৩০-এর মধ্যে পারা নম্বর দিন")
                    }
                }
            }) {
                Text("যান", fontFamily = banglaFont)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", fontFamily = banglaFont) }
        }
    )
}
