package com.quran.arabic.bangla.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.ui.theme.LocalQuranColors

/**
 * Importance-based multi-layer confirmation tiers to prevent accidental deletion:
 * - LOW:    1 confirmation step (minor items like a single notification)
 * - MEDIUM: 2 confirmation steps (reminders, single surah audio, resets, tafsir edition, clear inbox)
 * - HIGH:   3 confirmation steps + mandatory checkbox (full reciter / all Arabic / all Bangla audio)
 */
enum class DeleteTier(val totalSteps: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3)
}

data class PendingDeleteRequest(
    val title: String,
    val itemLabel: String,
    val impactSummary: String,
    val tier: DeleteTier,
    val confirmButtonLabel: String = "স্থায়ীভাবে মুছুন",
    val onConfirm: () -> Unit
)

@Composable
fun MultiStepDeleteDialog(
    request: PendingDeleteRequest,
    banglaFont: FontFamily,
    onDismiss: () -> Unit
) {
    val extraColors = LocalQuranColors.current
    var step by remember(request) { mutableIntStateOf(1) }
    var acknowledged by remember(request) { mutableStateOf(false) }

    val totalSteps = request.tier.totalSteps
    val isFinalStep = step >= totalSteps
    val errorColor = MaterialTheme.colorScheme.error

    val stepTitle = when {
        step == 1 -> request.title
        step == 2 && totalSteps == 2 -> "সর্বশেষ নিশ্চিতকরণ"
        step == 2 && totalSteps == 3 -> "দ্বিতীয় সতর্কতা — ফিরিয়ে আনা যাবে না!"
        else -> "চূড়ান্ত নিশ্চিতকরণ (${QuranText.bnNum(step)}/${QuranText.bnNum(totalSteps)})"
    }

    val canConfirm = !isFinalStep || request.tier != DeleteTier.HIGH || acknowledged

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .background(errorColor.copy(alpha = 0.14f), CircleShape)
            ) {
                Icon(
                    imageVector = if (isFinalStep) Icons.Filled.DeleteForever else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = errorColor,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (totalSteps > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        for (i in 1..totalSteps) {
                            Box(
                                modifier = Modifier
                                    .width(if (i == step) 22.dp else 8.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (i <= step) errorColor else extraColors.divider
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ধাপ ${QuranText.bnNum(step)}/${QuranText.bnNum(totalSteps)}",
                            fontFamily = banglaFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = errorColor
                        )
                    }
                }
                Text(
                    text = stepTitle,
                    fontFamily = banglaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                when (step) {
                    1 -> {
                        Text(
                            text = "আপনি কি সত্যিই \"${request.itemLabel}\" মুছে ফেলতে চান?",
                            fontFamily = banglaFont,
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = errorColor.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = request.impactSummary,
                                fontFamily = banglaFont,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    2 -> {
                        Surface(
                            color = errorColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "এটি আর ফিরিয়ে আনা যাবে না!",
                                    fontFamily = banglaFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = errorColor
                                )
                                Text(
                                    text = "একবার \"${request.itemLabel}\" মুছে ফেললে এটি ফোন থেকে স্থায়ীভাবে চলে যাবে এবং পূর্বের অবস্থায় ফিরিয়ে আনার কোনো উপায় থাকবে না।",
                                    fontFamily = banglaFont,
                                    fontSize = 12.5.sp,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "শেষবারের মতো নিশ্চিত করুন: \"${request.itemLabel}\" স্থায়ীভাবে মুছে ফেলা হবে।",
                            fontFamily = banglaFont,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = errorColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { acknowledged = !acknowledged }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Checkbox(
                                    checked = acknowledged,
                                    onCheckedChange = { acknowledged = it },
                                    colors = CheckboxDefaults.colors(checkedColor = errorColor),
                                    modifier = Modifier.testTag("delete_ack_checkbox")
                                )
                                Text(
                                    text = "হ্যাঁ, আমি সম্পূর্ণ বুঝেছি — এটি আর ফিরিয়ে আনা যাবে না।",
                                    fontFamily = banglaFont,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isFinalStep) {
                        request.onConfirm()
                        onDismiss()
                    } else {
                        step += 1
                    }
                },
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFinalStep) errorColor else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("delete_dialog_confirm_step_$step")
            ) {
                Text(
                    text = when {
                        !isFinalStep && step == 1 -> "পরবর্তী ধাপ"
                        !isFinalStep -> "আমি বুঝেছি, এগিয়ে যান"
                        else -> request.confirmButtonLabel
                    },
                    fontFamily = banglaFont,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (step > 1) step -= 1 else onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = if (step > 1) "ফিরে যান" else "বাতিল",
                    fontFamily = banglaFont
                )
            }
        }
    )
}
