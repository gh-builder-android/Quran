package com.quran.arabic.bangla.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.quran.arabic.bangla.R
import java.io.File
import java.io.FileOutputStream

enum class ShareCardTheme(
    val id: String,
    val labelBn: String,
    val bgTop: Int,
    val bgBottom: Int,
    val accent: Int,
    val arabicColor: Int,
    val bodyColor: Int,
    val borderColor: Int
) {
    EMERALD_GOLD(
        "emerald_gold", "পান্না ও সোনালি",
        Color.parseColor("#0D3B2E"), Color.parseColor("#062019"),
        Color.parseColor("#E3C27A"), Color.parseColor("#FFFFFF"),
        Color.parseColor("#E6F2EC"), Color.parseColor("#44E3C27A")
    ),
    MIDNIGHT(
        "midnight", "মিডনাইট গোল্ড",
        Color.parseColor("#0F172A"), Color.parseColor("#020617"),
        Color.parseColor("#F5D08A"), Color.parseColor("#FFFFFF"),
        Color.parseColor("#CBD5E1"), Color.parseColor("#44F5D08A")
    ),
    IVORY_CREAM(
        "ivory_cream", "আইভরি ক্রিম",
        Color.parseColor("#FAF3E0"), Color.parseColor("#EFE1C2"),
        Color.parseColor("#8B5E2A"), Color.parseColor("#2B1E12"),
        Color.parseColor("#4A3520"), Color.parseColor("#448B5E2A")
    ),
    SUNSET_ROSE(
        "sunset_rose", "রোজ স্যান্ড",
        Color.parseColor("#4A1E2B"), Color.parseColor("#240D15"),
        Color.parseColor("#F2C4AE"), Color.parseColor("#FFF7F5"),
        Color.parseColor("#F5DCE0"), Color.parseColor("#44F2C4AE")
    )
}

object ShareCardGenerator {

    fun renderCard(
        context: Context,
        surah: Surah,
        ayah: Ayah,
        theme: ShareCardTheme,
        showArabic: Boolean,
        showBangla: Boolean,
        showEnglish: Boolean,
        useBanglaDigits: Boolean
    ): Bitmap {
        val width = 1080
        val padX = 96f
        val contentWidth = (width - padX * 2).toInt()

        val arabicTypeface = try {
            Typeface.createFromAsset(context.assets, "amiri_quran.ttf")
        } catch (_: Exception) {
            Typeface.SERIF
        }
        val banglaTypeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accent
            textSize = 36f
            typeface = Typeface.create(banglaTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.arabicColor
            textSize = 60f
            typeface = arabicTypeface
        }
        val banglaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.bodyColor
            textSize = 38f
            typeface = banglaTypeface
        }
        val englishPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, Color.red(theme.bodyColor), Color.green(theme.bodyColor), Color.blue(theme.bodyColor))
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accent
            textSize = 28f
            typeface = banglaTypeface
            textAlign = Paint.Align.CENTER
        }

        val arLayout = if (showArabic) {
            StaticLayout.Builder.obtain(ayah.ar, 0, ayah.ar.length, arabicPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(18f, 1.35f)
                .build()
        } else null

        val bnLayout = if (showBangla) {
            StaticLayout.Builder.obtain(ayah.bn, 0, ayah.bn.length, banglaPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(12f, 1.25f)
                .build()
        } else null

        val enLayout = if (showEnglish && ayah.en.isNotBlank()) {
            StaticLayout.Builder.obtain(ayah.en, 0, ayah.en.length, englishPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(8f, 1.2f)
                .build()
        } else null

        var neededHeight = 140 + 80
        if (arLayout != null) neededHeight += arLayout.height + 54
        if (bnLayout != null) neededHeight += bnLayout.height + 44
        if (enLayout != null) neededHeight += enLayout.height + 36
        neededHeight += 150
        val height = neededHeight.coerceIn(1080, 2160)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                theme.bgTop, theme.bgBottom, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Ornate inner frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = theme.borderColor
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 40f, 40f, borderPaint)
        borderPaint.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(56f, 56f, width - 56f, height - 56f), 32f, 32f, borderPaint)

        // Compute vertical centering block
        var blockH = 70f
        if (arLayout != null) blockH += arLayout.height + 50f
        if (bnLayout != null) blockH += bnLayout.height + 40f
        if (enLayout != null) blockH += enLayout.height + 32f
        blockH += 70f

        var curY = ((height - blockH) / 2f).coerceAtLeast(110f)

        val refText = "সূরা ${surah.bn} · ${QuranText.formatNum(ayah.surah, useBanglaDigits)}:${QuranText.formatNum(ayah.num, useBanglaDigits)}"
        canvas.drawText(refText, width / 2f, curY + 34f, headerPaint)
        curY += 68f

        // Accent divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accent
            strokeWidth = 3f
        }
        canvas.drawLine(width / 2f - 110f, curY, width / 2f + 110f, curY, divPaint)
        curY += 44f

        if (arLayout != null) {
            canvas.save()
            canvas.translate(padX, curY)
            arLayout.draw(canvas)
            canvas.restore()
            curY += arLayout.height + 48f
        }

        if (bnLayout != null) {
            canvas.save()
            canvas.translate(padX, curY)
            bnLayout.draw(canvas)
            canvas.restore()
            curY += bnLayout.height + 36f
        }

        if (enLayout != null) {
            canvas.save()
            canvas.translate(padX, curY)
            enLayout.draw(canvas)
            canvas.restore()
            curY += enLayout.height + 30f
        }

        canvas.drawLine(width / 2f - 70f, height - 118f, width / 2f + 70f, height - 118f, divPaint)
        canvas.drawText("Quran · আরবি-বাংলা কুরআন", width / 2f, height - 76f, footerPaint)

        return bitmap
    }

    fun shareBitmap(context: Context, bitmap: Bitmap, fileName: String = "ayah_card.png") {
        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "আয়াত কার্ড শেয়ার করুন"))
    }

    fun saveToGallery(context: Context, bitmap: Bitmap, fileName: String): Result<String> = runCatching {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/QuranCards")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("গ্যালারিতে সংরক্ষণ করা যায়নি")
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        } ?: error("ইমেজ ফাইল লেখা যায়নি")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        "গ্যালারিতে (Pictures/QuranCards) সংরক্ষিত হয়েছে"
    }
}
