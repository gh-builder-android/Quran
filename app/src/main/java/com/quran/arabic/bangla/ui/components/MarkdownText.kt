package com.quran.arabic.bangla.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clean zero-dependency Compose Markdown renderer supporting:
 * headings (#/##/###), **bold**, *italic*, `code`, bullet/numbered lists,
 * blockquotes (>), [label](url) links, and auto-detected http(s) URLs.
 */
@Composable
fun MarkdownText(
    markdown: String,
    fontFamily: FontFamily,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    linkColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lines = remember(markdown) { markdown.replace("\r\n", "\n").split("\n") }

    fun openUrl(raw: String) {
        val normalized = if (raw.startsWith("http://") || raw.startsWith("https://")) raw else "https://$raw"
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
        } catch (_: Exception) {
            Toast.makeText(context, "লিংক খোলা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = modifier.fillMaxWidth()) {
        lines.forEach { rawLine ->
            val line = rawLine.trimEnd()
            if (line.isBlank()) {
                Box(modifier = Modifier.padding(top = 2.dp))
                return@forEach
            }
            when {
                line.startsWith("### ") -> {
                    Text(
                        text = parseInlineMarkdown(line.removePrefix("### "), linkColor, textColor),
                        color = textColor,
                        fontFamily = fontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp
                    )
                }
                line.startsWith("## ") -> {
                    Text(
                        text = parseInlineMarkdown(line.removePrefix("## "), linkColor, textColor),
                        color = textColor,
                        fontFamily = fontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp
                    )
                }
                line.startsWith("# ") -> {
                    Text(
                        text = parseInlineMarkdown(line.removePrefix("# "), linkColor, textColor),
                        color = textColor,
                        fontFamily = fontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 27.sp
                    )
                }
                line.startsWith("> ") -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .background(accentColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .padding(vertical = 6.dp, horizontal = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(accentColor, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val annotated = parseInlineMarkdown(line.removePrefix("> "), linkColor, textColor)
                        ClickableMarkdownParagraph(
                            annotated = annotated,
                            fontFamily = fontFamily,
                            color = textColor.copy(alpha = 0.9f),
                            fontSize = 14.sp,
                            onOpenUrl = ::openUrl,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    Row(modifier = Modifier.fillMaxWidth().padding(start = 6.dp)) {
                        Text("•  ", color = accentColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        val annotated = parseInlineMarkdown(line.drop(2), linkColor, textColor)
                        ClickableMarkdownParagraph(annotated, fontFamily, textColor, 14.sp, ::openUrl, Modifier.weight(1f))
                    }
                }
                else -> {
                    val numberedMatch = numberedListRegex.matchEntire(line)
                    if (numberedMatch != null) {
                        Row(modifier = Modifier.fillMaxWidth().padding(start = 6.dp)) {
                            Text(
                                text = "${numberedMatch.groupValues[1]}  ",
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            val annotated = parseInlineMarkdown(numberedMatch.groupValues[2], linkColor, textColor)
                            ClickableMarkdownParagraph(annotated, fontFamily, textColor, 14.sp, ::openUrl, Modifier.weight(1f))
                        }
                    } else {
                        val annotated = parseInlineMarkdown(line, linkColor, textColor)
                        ClickableMarkdownParagraph(annotated, fontFamily, textColor, 14.sp, ::openUrl)
                    }
                }
            }
        }
    }
}

/**
 * Collapsible wrapper around [MarkdownText] so long notification bodies and video
 * descriptions show a compact preview with a smooth gradient fade and an
 * "আরও পড়ুন" / "সংক্ষিপ্ত করুন" toggle button.
 */
@Composable
fun CollapsibleMarkdownText(
    markdown: String,
    fontFamily: FontFamily,
    fadeColor: Color,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    linkColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    collapseCharThreshold: Int = 160,
    collapseNewlineThreshold: Int = 3,
    maxCollapsedHeight: Dp = 96.dp,
    toggleTestTag: String = "read_more_toggle",
    modifier: Modifier = Modifier
) {
    val isLongText = remember(markdown, collapseCharThreshold, collapseNewlineThreshold) {
        markdown.length > collapseCharThreshold ||
            markdown.count { it == '\n' } >= collapseNewlineThreshold
    }
    var expanded by remember(markdown) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .let { mod ->
                    if (isLongText && !expanded) {
                        mod.heightIn(max = maxCollapsedHeight).clipToBounds()
                    } else mod
                }
        ) {
            MarkdownText(
                markdown = markdown,
                fontFamily = fontFamily,
                textColor = textColor,
                linkColor = linkColor,
                accentColor = accentColor
            )
            if (isLongText && !expanded) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, fadeColor)
                            )
                        )
                )
            }
        }
        if (isLongText) {
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp)
                    .testTag(toggleTestTag)
            ) {
                Text(
                    text = if (expanded) "সংক্ষিপ্ত করুন" else "আরও পড়ুন",
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private val numberedListRegex = Regex("""^(\d+\.)\s+(.*)$""")

@Suppress("DEPRECATION")
@Composable
private fun ClickableMarkdownParagraph(
    annotated: AnnotatedString,
    fontFamily: FontFamily,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ClickableText(
        text = annotated,
        style = TextStyle(
            color = color,
            fontFamily = fontFamily,
            fontSize = fontSize,
            lineHeight = 22.sp
        ),
        modifier = modifier,
        onClick = { offset ->
            annotated.getStringAnnotations(tag = "URL", start = offset, end = offset)
                .firstOrNull()?.let { onOpenUrl(it.item) }
        }
    )
}

private val inlineTokenRegex = Regex(
    """\[([^\]]+)]\((https?://[^)\s]+)\)|\*\*([^*]+)\*\*|\*([^*]+)\*|`([^`]+)`|(https?://\S+)"""
)

private fun parseInlineMarkdown(
    input: String,
    linkColor: Color,
    textColor: Color
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    for (m in inlineTokenRegex.findAll(input)) {
        if (m.range.first > cursor) {
            append(input.substring(cursor, m.range.first))
        }
        when {
            m.groupValues[1].isNotEmpty() && m.groupValues[2].isNotEmpty() -> {
                val label = m.groupValues[1]
                val url = m.groupValues[2]
                val start = length
                append(label)
                addStyle(
                    SpanStyle(color = linkColor, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline),
                    start,
                    length
                )
                addStringAnnotation("URL", url, start, length)
            }
            m.groupValues[3].isNotEmpty() -> {
                val start = length
                append(m.groupValues[3])
                addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, length)
            }
            m.groupValues[4].isNotEmpty() -> {
                val start = length
                append(m.groupValues[4])
                addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, length)
            }
            m.groupValues[5].isNotEmpty() -> {
                val start = length
                append(m.groupValues[5])
                addStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = textColor.copy(alpha = 0.1f)
                    ),
                    start,
                    length
                )
            }
            m.groupValues[6].isNotEmpty() -> {
                val rawUrl = m.groupValues[6].trimEnd('.', ',', ';', ')', '।')
                val trailing = m.groupValues[6].removePrefix(rawUrl)
                val start = length
                append(rawUrl)
                addStyle(
                    SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                    start,
                    length
                )
                addStringAnnotation("URL", rawUrl, start, length)
                if (trailing.isNotEmpty()) append(trailing)
            }
        }
        cursor = m.range.last + 1
    }
    if (cursor < input.length) {
        append(input.substring(cursor))
    }
}
