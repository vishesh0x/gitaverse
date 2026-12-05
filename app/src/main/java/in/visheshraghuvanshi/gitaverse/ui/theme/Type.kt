package `in`.visheshraghuvanshi.gitaverse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont

/** Typefaces come from [AppFonts]: the bundled files when present, the system fonts otherwise. */
/** The reader's Devanagari font (Me > Appearance), provided by the theme. */
val LocalHindiFont = staticCompositionLocalOf { HindiFont.NotoSans }

/** The family for Hindi, Sanskrit and every Devanagari word, in the reader's chosen Devanagari font. */
val DevanagariFont: FontFamily
    @Composable @ReadOnlyComposable get() = AppFonts.devanagari(LocalHindiFont.current)

/**
 * The Latin typeface of each theme. [file] is its name in `assets/fonts` (null: the phone's own sans, nothing
 * bundled). [grow] sizes it against Paper Mono, which is about 20% wider than a normal face, so each font reads at
 * the same size; [css] is the generic family it falls back to. [variable]: one file with every weight
 * (`<file>_variable.ttf`) instead of one file per weight (`<file>_regular.ttf`, `_bold.ttf`...). [bold]: a static
 * font has a bold file; display faces that come in one weight only have `_regular.ttf`.
 */
enum class ThemeFont(val file: String?, val grow: Float, val css: String, val variable: Boolean = true, val bold: Boolean = true) {
    PaperMono("papermono", 1f, "monospace", variable = false),
    Sans(null, 1.07f, "sans-serif"),
    Fredoka("fredoka", 1.06f, "sans-serif"),
    Barlow("barlow", 1.1f, "sans-serif", variable = false),
    SpaceGrotesk("spacegrotesk", 1.04f, "sans-serif"),
    Garamond("ebgaramond", 1.16f, "serif"),
    Jost("jost", 1.08f, "sans-serif"),

    // Popular web fonts the reader can choose in place of the theme's (AppFont).
    Roboto("roboto", 1.07f, "sans-serif"),
    OpenSans("opensans", 1.04f, "sans-serif"),
    Inter("inter", 1.03f, "sans-serif"),
    Poppins("poppins", 1.02f, "sans-serif", variable = false),
    Montserrat("montserrat", 1.02f, "sans-serif"),
    Lato("lato", 1.08f, "sans-serif", variable = false),
    Nunito("nunito", 1.08f, "sans-serif"),
    Raleway("raleway", 1.06f, "sans-serif"),
    Rubik("rubik", 1.05f, "sans-serif"),
    Oswald("oswald", 1.14f, "sans-serif"),
    PlayfairDisplay("playfairdisplay", 1.07f, "serif"),
    Lora("lora", 1.05f, "serif"),
    RobotoSlab("robotoslab", 1.03f, "serif"),
    JetBrainsMono("jetbrainsmono", 1f, "monospace"),
    BricolageGrotesque("bricolagegrotesque", 1.07f, "sans-serif"),
    Syne("syne", 1.07f, "sans-serif"),
    Unbounded("unbounded", 1f, "sans-serif"),
    Fraunces("fraunces", 1.03f, "serif"),
    InstrumentSerif("instrumentserif", 1.18f, "serif", variable = false, bold = false),
    Gloock("gloock", 1.04f, "serif", variable = false, bold = false),
    Shrikhand("shrikhand", 1f, "sans-serif", variable = false, bold = false),
    BagelFatOne("bagelfatone", 1.04f, "sans-serif", variable = false, bold = false),
    Caveat("caveat", 1.25f, "cursive"),
    PixelifySans("pixelifysans", 1.02f, "monospace"),
    Jersey10("jersey10", 1.2f, "sans-serif", variable = false, bold = false),

    /** The reader's imported font (see AppFonts.useImported); not a bundled file. */
    Imported(null, 1.04f, "sans-serif");

    /** The system face used when the file is missing, and for the phone's own sans. */
    val fallback: FontFamily
        get() = when (css) { "monospace" -> FontFamily.Monospace; "serif" -> FontFamily.Serif; else -> FontFamily.SansSerif }

    val fallbackTypeface: android.graphics.Typeface
        get() = when (css) { "monospace" -> android.graphics.Typeface.MONOSPACE; "serif" -> android.graphics.Typeface.SERIF; else -> android.graphics.Typeface.SANS_SERIF }
}

val ThemeFont.family: FontFamily get() = AppFonts.family(this)

/** The font for this choice (an imported one included), or null to keep the theme's own. */
val AppFont.themeFont: ThemeFont? get() = if (this == AppFont.Theme) null else ThemeFont.valueOf(name)

/** The font a theme is drawn in once the reader's [choice] is applied. */
// An imported font whose file is not there (removed, or settings restored on another phone) shows the theme's font,
// as the font settings then say.
fun AppTheme.fontWith(choice: AppFont): ThemeFont =
    choice.themeFont?.takeIf { it != ThemeFont.Imported || AppFonts.hasImportedLatin } ?: look.font

/** The theme's Latin font, for text styles that are not part of the type scale (verse translations). */
val LocalUiFont = staticCompositionLocalOf { ThemeFont.PaperMono }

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

private data class TypeKey(val font: ThemeFont, val heading: FontWeight, val hindi: Boolean, val devanagari: HindiFont, val imported: String)

private val typographies = java.util.concurrent.ConcurrentHashMap<TypeKey, Typography>()

/** The type scale in [font] with headings in [heading]; with [hindi] the Hindi-interface version. Built once each. */
fun gitaTypography(
    font: ThemeFont,
    hindi: Boolean,
    heading: FontWeight = FontWeight.SemiBold,
    devanagari: HindiFont = HindiFont.NotoSans,
): Typography =
    typographies.getOrPut(TypeKey(font, heading, hindi, devanagari, AppFonts.importedKey)) {
        if (hindi) hindiTypography(gitaTypography(font, false, heading), devanagari) else latinTypography(font, heading)
    }

/**
 * Built on first use, after [AppFonts.init] has run in the Application.
 * Weights: Regular for reading text, Medium for labels and small titles, SemiBold for titles and headings, Bold
 * is kept out of headings (a bold monospace is very heavy).
 */
private fun latinTypography(font: ThemeFont, h: FontWeight): Typography {
    val f = font.family
    val g = font.grow
    fun TextStyle.sized(weight: FontWeight, size: Int, line: Int) = styled(f, g, weight, size, line)
    return Typography(
        displayLarge = base.displayLarge.sized(h, 44, 52),
        displayMedium = base.displayMedium.sized(h, 36, 44),
        displaySmall = base.displaySmall.sized(h, 30, 38),
        headlineLarge = base.headlineLarge.sized(h, 26, 34),
        headlineMedium = base.headlineMedium.sized(h, 22, 30),
        headlineSmall = base.headlineSmall.sized(h, 20, 28),
        titleLarge = base.titleLarge.sized(h, 19, 26),
        titleMedium = base.titleMedium.sized(h, 15, 22),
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
 * The same type scale for a Hindi interface: the Devanagari font instead of Paper Mono (which has no Devanagari),
 * a touch larger, and with more line height so the matras above and below the line are not clipped.
 */
private fun TextStyle.hindiInterface(d: HindiFont) = copy(
    fontFamily = AppFonts.devanagari(d),
    fontSize = fontSize * 1.05f * d.face.scale,
    lineHeight = lineHeight * 1.35f,
    letterSpacing = 0.sp,
)

private fun hindiTypography(t: Typography, d: HindiFont): Typography =
    Typography(
        displayLarge = t.displayLarge.hindiInterface(d), displayMedium = t.displayMedium.hindiInterface(d), displaySmall = t.displaySmall.hindiInterface(d),
        headlineLarge = t.headlineLarge.hindiInterface(d), headlineMedium = t.headlineMedium.hindiInterface(d), headlineSmall = t.headlineSmall.hindiInterface(d),
        titleLarge = t.titleLarge.hindiInterface(d), titleMedium = t.titleMedium.hindiInterface(d), titleSmall = t.titleSmall.hindiInterface(d),
        bodyLarge = t.bodyLarge.hindiInterface(d), bodyMedium = t.bodyMedium.hindiInterface(d), bodySmall = t.bodySmall.hindiInterface(d),
        labelLarge = t.labelLarge.hindiInterface(d), labelMedium = t.labelMedium.hindiInterface(d), labelSmall = t.labelSmall.hindiInterface(d),
    )

/**
 * Reading styles from the design system. The reader scales these by 0.9 to 1.4 later.
 * Sanskrit is the main text: Noto Sans Devanagari SemiBold, large, with generous line height for the matras.
 * Hindi is Medium (a little heavier than regular holds up better on small screens). English and transliteration
 * are Paper Mono Regular.
 */
object VerseText {
    val sanskrit: TextStyle
        @Composable get() = LocalHindiFont.current.let { TextStyle(fontFamily = AppFonts.devanagari(it), fontWeight = FontWeight.SemiBold, fontSize = (26 * it.face.scale).sp, lineHeight = 44.sp) }
    val hindi: TextStyle
        @Composable get() = LocalHindiFont.current.let { TextStyle(fontFamily = AppFonts.devanagari(it), fontWeight = FontWeight.Medium, fontSize = (16 * it.face.scale).sp, lineHeight = 30.sp) }
    val english: TextStyle
        @Composable get() = LocalUiFont.current.let { TextStyle(fontFamily = it.family, fontWeight = FontWeight.Normal, fontSize = (15 * it.grow).sp, lineHeight = (25 * it.grow).sp) }
    val transliteration: TextStyle
        @Composable get() = LocalUiFont.current.let { TextStyle(fontFamily = it.family, fontWeight = FontWeight.Normal, fontSize = (14 * it.grow).sp, lineHeight = (23 * it.grow).sp) }
}

/** Same style, in the Devanagari font. */
@Composable
@ReadOnlyComposable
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
