package com.quran.arabic.bangla.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.quran.arabic.bangla.R
import com.quran.arabic.bangla.data.AppThemeMode
import com.quran.arabic.bangla.data.ArabicFontOption

val EmeraldPrimary = Color(0xFF0E5A46)
val GoldAccent = Color(0xFFD4A84B)

@Immutable
data class QuranExtraColors(
    val headerBg: Color,
    val headerFg: Color,
    val headerAccent: Color,
    val resumeCardBg: Color,
    val resumeCardFg: Color,
    val accent: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val arabicAccent: Color,
    val playingCardBg: Color,
    val highlightBg: Color,
    val subText: Color,
    val divider: Color,
    val swatchBg: Color,
    val swatchCard: Color,
    val swatchAccent: Color
)

@Immutable
data class ThemePalette(
    val colorScheme: ColorScheme,
    val extra: QuranExtraColors
)

fun paletteFor(mode: AppThemeMode): ThemePalette = when (mode) {
    AppThemeMode.LIGHT -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF0E5A46),
            onPrimary = Color.White,
            secondary = Color(0xFFD4A84B),
            onSecondary = Color(0xFF17211E),
            background = Color(0xFFF7F4EC),
            onBackground = Color(0xFF17211E),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF17211E),
            surfaceVariant = Color(0xFFEDE8DC),
            onSurfaceVariant = Color(0xFF5E6B66),
            outline = Color(0x2817211E)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF0E5A46),
            headerFg = Color.White,
            headerAccent = Color(0xFFD4A84B),
            resumeCardBg = Color(0xFF17735B),
            resumeCardFg = Color.White,
            accent = Color(0xFF0E5A46),
            badgeBg = Color(0x33D4A84B),
            badgeText = Color(0xFF0E5A46),
            arabicAccent = Color(0xFF0E5A46),
            playingCardBg = Color(0xFFE4F1E6),
            highlightBg = Color(0x55D4A84B),
            subText = Color(0xFF5E6B66),
            divider = Color(0x1A17211E),
            swatchBg = Color(0xFFF7F4EC),
            swatchCard = Color(0xFFFFFFFF),
            swatchAccent = Color(0xFF0E5A46)
        )
    )

    AppThemeMode.DARK -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFFD4A84B),
            onPrimary = Color(0xFF0F1614),
            secondary = Color(0xFF0E5A46),
            onSecondary = Color.White,
            background = Color(0xFF0F1614),
            onBackground = Color(0xFFF1EFE8),
            surface = Color(0xFF1A2421),
            onSurface = Color(0xFFF1EFE8),
            surfaceVariant = Color(0xFF22302B),
            onSurfaceVariant = Color(0xFFA7B4AF),
            outline = Color(0x33F1EFE8)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF0E5A46),
            headerFg = Color.White,
            headerAccent = Color(0xFFD4A84B),
            resumeCardBg = Color(0xFF17735B),
            resumeCardFg = Color.White,
            accent = Color(0xFFD4A84B),
            badgeBg = Color(0x33D4A84B),
            badgeText = Color(0xFFD4A84B),
            arabicAccent = Color(0xFFD4A84B),
            playingCardBg = Color(0xFF2E4A3F),
            highlightBg = Color(0x66D4A84B),
            subText = Color(0xFFA7B4AF),
            divider = Color(0x26F1EFE8),
            swatchBg = Color(0xFF0F1614),
            swatchCard = Color(0xFF1A2421),
            swatchAccent = Color(0xFFD4A84B)
        )
    )

    AppThemeMode.AMOLED -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFFE0B85E),
            onPrimary = Color.Black,
            secondary = Color(0xFF136B53),
            onSecondary = Color.White,
            background = Color(0xFF000000),
            onBackground = Color(0xFFEDEDEA),
            surface = Color(0xFF0E1311),
            onSurface = Color(0xFFEDEDEA),
            surfaceVariant = Color(0xFF161E1B),
            onSurfaceVariant = Color(0xFF9AA7A1),
            outline = Color(0x33FFFFFF)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF072B20),
            headerFg = Color.White,
            headerAccent = Color(0xFFE0B85E),
            resumeCardBg = Color(0xFF0F4031),
            resumeCardFg = Color.White,
            accent = Color(0xFFE0B85E),
            badgeBg = Color(0x2BE0B85E),
            badgeText = Color(0xFFE0B85E),
            arabicAccent = Color(0xFFE0B85E),
            playingCardBg = Color(0xFF17332A),
            highlightBg = Color(0x55E0B85E),
            subText = Color(0xFF9AA7A1),
            divider = Color(0x22FFFFFF),
            swatchBg = Color(0xFF000000),
            swatchCard = Color(0xFF0E1311),
            swatchAccent = Color(0xFFE0B85E)
        )
    )

    AppThemeMode.SEPIA -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF6E4E2E),
            onPrimary = Color(0xFFFCF7EB),
            secondary = Color(0xFFA67C52),
            onSecondary = Color.White,
            background = Color(0xFFF3EBD6),
            onBackground = Color(0xFF332618),
            surface = Color(0xFFFCF7EB),
            onSurface = Color(0xFF332618),
            surfaceVariant = Color(0xFFE9DEC2),
            onSurfaceVariant = Color(0xFF6E5A44),
            outline = Color(0x33332618)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF5D4026),
            headerFg = Color(0xFFFCF7EB),
            headerAccent = Color(0xFFE7C582),
            resumeCardBg = Color(0xFF735132),
            resumeCardFg = Color(0xFFFCF7EB),
            accent = Color(0xFF6E4E2E),
            badgeBg = Color(0x33A67C52),
            badgeText = Color(0xFF5D4026),
            arabicAccent = Color(0xFF5D4026),
            playingCardBg = Color(0xFFEAE0C7),
            highlightBg = Color(0x55C89D54),
            subText = Color(0xFF6E5A44),
            divider = Color(0x22332618),
            swatchBg = Color(0xFFF3EBD6),
            swatchCard = Color(0xFFFCF7EB),
            swatchAccent = Color(0xFF6E4E2E)
        )
    )

    AppThemeMode.NAVY -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFF7AB8F5),
            onPrimary = Color(0xFF0A1424),
            secondary = Color(0xFF1F426E),
            onSecondary = Color.White,
            background = Color(0xFF0B1320),
            onBackground = Color(0xFFEAF0F7),
            surface = Color(0xFF142034),
            onSurface = Color(0xFFEAF0F7),
            surfaceVariant = Color(0xFF1C2C46),
            onSurfaceVariant = Color(0xFF9FB2C9),
            outline = Color(0x33EAF0F7)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF10243E),
            headerFg = Color(0xFFEAF0F7),
            headerAccent = Color(0xFF7AB8F5),
            resumeCardBg = Color(0xFF1A3A60),
            resumeCardFg = Color.White,
            accent = Color(0xFF7AB8F5),
            badgeBg = Color(0x337AB8F5),
            badgeText = Color(0xFF9CD0FF),
            arabicAccent = Color(0xFF9CD0FF),
            playingCardBg = Color(0xFF1F3656),
            highlightBg = Color(0x557AB8F5),
            subText = Color(0xFF9FB2C9),
            divider = Color(0x24EAF0F7),
            swatchBg = Color(0xFF0B1320),
            swatchCard = Color(0xFF142034),
            swatchAccent = Color(0xFF7AB8F5)
        )
    )

    AppThemeMode.MINT -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF14664F),
            onPrimary = Color.White,
            secondary = Color(0xFF2B8A6E),
            onSecondary = Color.White,
            background = Color(0xFFECF4EF),
            onBackground = Color(0xFF13261F),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF13261F),
            surfaceVariant = Color(0xFFDCEBE2),
            onSurfaceVariant = Color(0xFF4B665B),
            outline = Color(0x2813261F)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF14664F),
            headerFg = Color.White,
            headerAccent = Color(0xFFE6F4CC),
            resumeCardBg = Color(0xFF1F7D63),
            resumeCardFg = Color.White,
            accent = Color(0xFF14664F),
            badgeBg = Color(0x2614664F),
            badgeText = Color(0xFF14664F),
            arabicAccent = Color(0xFF0F5340),
            playingCardBg = Color(0xFFD9EDE2),
            highlightBg = Color(0x4414664F),
            subText = Color(0xFF4B665B),
            divider = Color(0x1A13261F),
            swatchBg = Color(0xFFECF4EF),
            swatchCard = Color(0xFFFFFFFF),
            swatchAccent = Color(0xFF14664F)
        )
    )

    AppThemeMode.ROSE -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF7B3F4A),
            onPrimary = Color.White,
            secondary = Color(0xFFB36D79),
            onSecondary = Color.White,
            background = Color(0xFFFAF1EE),
            onBackground = Color(0xFF2D1B1F),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF2D1B1F),
            surfaceVariant = Color(0xFFF0E1DC),
            onSurfaceVariant = Color(0xFF705358),
            outline = Color(0x282D1B1F)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF6B3440),
            headerFg = Color.White,
            headerAccent = Color(0xFFF4D0A4),
            resumeCardBg = Color(0xFF834653),
            resumeCardFg = Color.White,
            accent = Color(0xFF7B3F4A),
            badgeBg = Color(0x267B3F4A),
            badgeText = Color(0xFF6B3440),
            arabicAccent = Color(0xFF6B3440),
            playingCardBg = Color(0xFFF3E2E4),
            highlightBg = Color(0x44B36D79),
            subText = Color(0xFF705358),
            divider = Color(0x1A2D1B1F),
            swatchBg = Color(0xFFFAF1EE),
            swatchCard = Color(0xFFFFFFFF),
            swatchAccent = Color(0xFF7B3F4A)
        )
    )

    AppThemeMode.SLATE -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFF78C2AD),
            onPrimary = Color(0xFF111B18),
            secondary = Color(0xFF3E6A60),
            onSecondary = Color.White,
            background = Color(0xFF181C20),
            onBackground = Color(0xFFE6EAEE),
            surface = Color(0xFF22272E),
            onSurface = Color(0xFFE6EAEE),
            surfaceVariant = Color(0xFF2C333C),
            onSurfaceVariant = Color(0xFF9AA5B1),
            outline = Color(0x33E6EAEE)
        ),
        extra = QuranExtraColors(
            headerBg = Color(0xFF1F2A2D),
            headerFg = Color(0xFFE6EAEE),
            headerAccent = Color(0xFF78C2AD),
            resumeCardBg = Color(0xFF2A4540),
            resumeCardFg = Color.White,
            accent = Color(0xFF78C2AD),
            badgeBg = Color(0x2B78C2AD),
            badgeText = Color(0xFF8ED3BF),
            arabicAccent = Color(0xFF8ED3BF),
            playingCardBg = Color(0xFF293B38),
            highlightBg = Color(0x5578C2AD),
            subText = Color(0xFF9AA5B1),
            divider = Color(0x24E6EAEE),
            swatchBg = Color(0xFF181C20),
            swatchCard = Color(0xFF22272E),
            swatchAccent = Color(0xFF78C2AD)
        )
    )
}

val LocalQuranColors = staticCompositionLocalOf { paletteFor(AppThemeMode.LIGHT).extra }

@Composable
fun rememberArabicFontFamily(option: ArabicFontOption): FontFamily {
    val context = LocalContext.current
    return remember(context, option) {
        when (option) {
            ArabicFontOption.AMIRI_QURAN -> FontFamily(
                Font(
                    path = "amiri_quran.ttf",
                    assetManager = context.assets,
                    weight = FontWeight.Normal
                )
            )
            ArabicFontOption.AMIRI -> FontFamily(Font(R.font.amiri, FontWeight.Normal))
            ArabicFontOption.SCHEHERAZADE_NEW -> FontFamily(Font(R.font.scheherazade_new, FontWeight.Normal))
            ArabicFontOption.LATEEF -> FontFamily(Font(R.font.lateef, FontWeight.Normal))
            ArabicFontOption.NOTO_NASKH -> FontFamily(Font(R.font.noto_naskh_arabic, FontWeight.Normal))
            ArabicFontOption.HARMATTAN -> FontFamily(Font(R.font.harmattan, FontWeight.Normal))
        }
    }
}

@Composable
fun rememberBanglaFontFamily(): FontFamily {
    return remember {
        FontFamily(Font(R.font.noto_sans_bengali, FontWeight.Normal))
    }
}

@Composable
fun QuranTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val palette = remember(themeMode) { paletteFor(themeMode) }
    CompositionLocalProvider(LocalQuranColors provides palette.extra) {
        MaterialTheme(
            colorScheme = palette.colorScheme,
            content = content
        )
    }
}
