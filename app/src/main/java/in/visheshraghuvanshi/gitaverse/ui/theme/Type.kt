package `in`.visheshraghuvanshi.gitaverse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.ColorPalette
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

/** Typefaces come from [AppFonts]: the bundled files when present, the system fonts otherwise. */
val DevanagariFont: FontFamily get() = AppFonts.devanagari

/** The family for the reader's font choice. Sans and Serif are the phone's own (no download, nothing bundled). */
val AppFont.family: FontFamily
    get() = when (this) {
        AppFont.PaperMono -> AppFonts.ui
        AppFont.Sans -> FontFamily.SansSerif
        AppFont.Serif -> FontFamily.Serif
    }

/** The chosen Latin font, for text styles that are not part of the type scale (verse translations). */
val LocalUiFont = staticCompositionLocalOf { AppFont.PaperMono }

/** The chosen palette, for things drawn outside the theme (the shared verse picture, printing). */
val LocalColorPalette = staticCompositionLocalOf { ColorPalette.GitaVerse }

private val base = Typography()

/**
 * No extra tracking (a monospace is already airy). Paper Mono is about 20% wider than a normal sans, so the sizes
 * below are a step smaller than the proportional design had; the proportional fonts get that step back ([grow]).
 */
private fun TextStyle.styled(font: FontFamily, grow: Float, weight: FontWeight, size: Int, line: Int) = copy(
    fontFamily = font,
    fontWeight = weight,
    fontSize = (size * grow).sp,
    lineHeight = (line * grow).sp,
    letterSpacing = 0.sp,
)

private val typographies = java.util.concurrent.ConcurrentHashMap<Pair<AppFont, Boolean>, Typography>()

/** The type scale in [font]; with [hindi] the Hindi-interface version of it. Built once per choice. */
fun gitaTypography(font: AppFont, hindi: Boolean): Typography = typographies.getOrPut(font to hindi) {
    if (hindi) hindiTypography(gitaTypography(font, false)) else latinTypography(font)
}

/**
 * Built on first use, after [AppFonts.init] has run in the Application.
 * Weights: Regular for reading text, Medium for labels and small titles, SemiBold for titles and headings, Bold
 * is kept out of headings (a bold monospace is very heavy).
 */
private fun latinTypography(font: AppFont): Typography {
    val f = font.family
    val g = if (font == AppFont.PaperMono) 1f else 1.07f
    fun TextStyle.sized(weight: FontWeight, size: Int, line: Int) = styled(f, g, weight, size, line)
    return Typography(
        displayLarge = base.displayLarge.sized(FontWeight.SemiBold, 44, 52),
        displayMedium = base.displayMedium.sized(FontWeight.SemiBold, 36, 44),
        displaySmall = base.displaySmall.sized(FontWeight.SemiBold, 30, 38),
        headlineLarge = base.headlineLarge.sized(FontWeight.SemiBold, 26, 34),
        headlineMedium = base.headlineMedium.sized(FontWeight.SemiBold, 22, 30),
        headlineSmall = base.headlineSmall.sized(FontWeight.SemiBold, 20, 28),
        titleLarge = base.titleLarge.sized(FontWeight.SemiBold, 19, 26),
        titleMedium = base.titleMedium.sized(FontWeight.SemiBold, 15, 22),
        titleSmall = base.titleSmall.sized(FontWeight.Medium, 13, 20),
        bodyLarge = base.bodyLarge.sized(FontWeight.Normal, 15, 24),
        bodyMedium = base.bodyMedium.sized(FontWeight.Normal, 13, 20),
        bodySmall = base.bodySmall.sized(FontWeight.Normal, 12, 17),
        labelLarge = base.labelLarge.sized(FontWeight.Medium, 13, 18),
        labelMedium = base.labelMedium.sized(FontWeight.Medium, 11, 16),
        labelSmall = base.labelSmall.sized(FontWeight.Medium, 10, 14),
    )
}

/**
 * The same type scale for a Hindi interface: Noto Sans Devanagari instead of Paper Mono (which has no Devanagari),
 * a touch larger, and with more line height so the matras above and below the line are not clipped.
 */
private fun TextStyle.hindiInterface() = copy(
    fontFamily = DevanagariFont,
    fontSize = fontSize * 1.05f,
    lineHeight = lineHeight * 1.35f,
    letterSpacing = 0.sp,
)

private fun hindiTypography(t: Typography): Typography =
    Typography(
        displayLarge = t.displayLarge.hindiInterface(), displayMedium = t.displayMedium.hindiInterface(), displaySmall = t.displaySmall.hindiInterface(),
        headlineLarge = t.headlineLarge.hindiInterface(), headlineMedium = t.headlineMedium.hindiInterface(), headlineSmall = t.headlineSmall.hindiInterface(),
        titleLarge = t.titleLarge.hindiInterface(), titleMedium = t.titleMedium.hindiInterface(), titleSmall = t.titleSmall.hindiInterface(),
        bodyLarge = t.bodyLarge.hindiInterface(), bodyMedium = t.bodyMedium.hindiInterface(), bodySmall = t.bodySmall.hindiInterface(),
        labelLarge = t.labelLarge.hindiInterface(), labelMedium = t.labelMedium.hindiInterface(), labelSmall = t.labelSmall.hindiInterface(),
    )

/**
 * Reading styles from the design system. The reader scales these by 0.9 to 1.4 later.
 * Sanskrit is the main text: Noto Sans Devanagari SemiBold, large, with generous line height for the matras.
 * Hindi is Medium (a little heavier than regular holds up better on small screens). English and transliteration
 * are Paper Mono Regular.
 */
object VerseText {
    val sanskrit = TextStyle(fontFamily = DevanagariFont, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 44.sp)
    val hindi = TextStyle(fontFamily = DevanagariFont, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 30.sp)
    val english: TextStyle
        @Composable get() = TextStyle(fontFamily = LocalUiFont.current.family, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 25.sp)
    val transliteration: TextStyle
        @Composable get() = TextStyle(fontFamily = LocalUiFont.current.family, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 23.sp)
}

/** Same style, in the Devanagari font. */
fun TextStyle.devanagari(): TextStyle = copy(fontFamily = DevanagariFont)

/**
 * Scales size and line height together (reader text size setting).
 * A style may leave either unset (a chip label has no line height); those are left alone,
 * because arithmetic on an unspecified TextUnit throws.
 */
fun TextStyle.scaled(scale: Float): TextStyle = copy(
    fontSize = if (fontSize.isSpecified) fontSize * scale else fontSize,
    lineHeight = if (lineHeight.isSpecified) lineHeight * scale else lineHeight,
)
