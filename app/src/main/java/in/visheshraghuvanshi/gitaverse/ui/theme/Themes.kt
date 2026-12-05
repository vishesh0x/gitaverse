package `in`.visheshraghuvanshi.gitaverse.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme

/** Phones: a floating pill over the page, or a full-width bar docked to the bottom edge with every label shown. */
enum class NavBarStyle { Floating, Docked }

/**
 * How cards and other containers are drawn.
 * Soft: tinted fills with a hairline on neutral cards (GitaVerse). Outlined: a ruled line round every neutral card.
 * Flat: fills only, no lines, on a grey page (like a phone's own settings). Sticker: a bold ink outline and a hard
 * offset shadow round every card, coloured or not.
 */
enum class CardStyle { Soft, Outlined, Flat, Sticker }

/**
 * Everything a theme decides, designed together. Each colour role keeps ONE job in every theme (see Color.kt), so
 * screens never need to know which theme is on.
 *
 * [corners] scales every rounded corner (1 = the GitaVerse design; circles stay circles). [heroBlob] is the soft
 * circle in the corner of the verse card and profile card. [headingWeight] is the weight of titles and headlines.
 */
class ThemeLook(
    val light: ColorScheme,
    val dark: ColorScheme,
    val font: ThemeFont,
    val corners: Float,
    val navBar: NavBarStyle,
    val cards: CardStyle,
    val heroBlob: Boolean = true,
    val headingWeight: FontWeight = FontWeight.SemiBold,
)

val LocalNavBarStyle = staticCompositionLocalOf { NavBarStyle.Floating }
val LocalCardStyle = staticCompositionLocalOf { CardStyle.Soft }
val LocalHeroBlob = staticCompositionLocalOf { true }

/** The chosen theme, for things drawn outside Compose's theme (the shared verse picture, printing, widgets). */
val LocalAppTheme = staticCompositionLocalOf { AppTheme.GitaVerse }

val AppTheme.look: ThemeLook
    get() = when (this) {
        AppTheme.GitaVerse -> GitaVerseLook
        AppTheme.MaterialYou -> MaterialYouLook
        AppTheme.Festival -> FestivalLook
        AppTheme.Timetable -> TimetableLook
        AppTheme.Honey -> HoneyLook
        AppTheme.Sticker -> StickerLook
        AppTheme.PalmLeaf -> PalmLeafLook
        AppTheme.Ink -> InkLook
    }

/** The theme's own (not wallpaper) colours. Material You's are GitaVerse's, used where the wallpaper is not. */
fun staticScheme(theme: AppTheme, dark: Boolean): ColorScheme = theme.look.let { if (dark) it.dark else it.light }

// ───────────────────────── GitaVerse: the original ─────────────────────────
// Saffron and indigo on warm paper, Paper Mono, soft rounded cards and the floating pill.

private val GitaVerseLook = ThemeLook(
    light = LightColors, dark = DarkColors,
    font = ThemeFont.PaperMono, corners = 1f, navBar = NavBarStyle.Floating, cards = CardStyle.Soft,
)

// ───────────────────────── Material You ─────────────────────────
// The wallpaper's colours (Android 12+; GitaVerse's below that) in the phone's own type and Material's shapes.

private val MaterialYouLook = ThemeLook(
    light = LightColors, dark = DarkColors,
    font = ThemeFont.Sans, corners = 0.9f, navBar = NavBarStyle.Floating, cards = CardStyle.Soft,
)

// ───────────────────────── Festival ─────────────────────────
// A festival night: deep violet sky, marigold and rose, round friendly Fredoka and very round, borderless shapes.

private val FestivalLook = ThemeLook(
    light = lightColorScheme(
        background = Color(0xFFFFF8EE), onBackground = Color(0xFF1E1638),
        surface = Color(0xFFFFF8EE), onSurface = Color(0xFF1E1638),
        surfaceVariant = Color(0xFFF4ECF8), onSurfaceVariant = Color(0xFF4E4566),
        surfaceContainerLowest = Color(0xFFFFFCF7), surfaceContainerLow = Color(0xFFF8F0F6),
        surfaceContainer = Color(0xFFF4ECF8), surfaceContainerHigh = Color(0xFFEBE1F3), surfaceContainerHighest = Color(0xFFE2D7EE),
        outline = Color(0xFF7D7396), outlineVariant = Color(0xFFDCD0E8),
        primary = Color(0xFFC2185B), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFC61A), onPrimaryContainer = Color(0xFF2B1700),
        secondary = Color(0xFF5B3FB0), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE6DEFF), onSecondaryContainer = Color(0xFF1E1638),
        tertiary = Color(0xFF2E7D32), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFD3F2CF), onTertiaryContainer = Color(0xFF0B2A0E),
        errorContainer = Color(0xFFFFD9E0), onErrorContainer = Color(0xFF3F0018),
        inverseSurface = Color(0xFF1E1638), inverseOnSurface = Color(0xFFFFF8EE), inversePrimary = Color(0xFFFFB1C8),
    ),
    dark = darkColorScheme(
        background = Color(0xFF140C26), onBackground = Color(0xFFF4EEFF),
        surface = Color(0xFF140C26), onSurface = Color(0xFFF4EEFF),
        surfaceVariant = Color(0xFF221838), onSurfaceVariant = Color(0xFFCBBFE4),
        surfaceContainerLowest = Color(0xFF0E081C), surfaceContainerLow = Color(0xFF1B1230),
        surfaceContainer = Color(0xFF221838), surfaceContainerHigh = Color(0xFF2D2147), surfaceContainerHighest = Color(0xFF382A56),
        outline = Color(0xFF9488B0), outlineVariant = Color(0xFF3E3260),
        primary = Color(0xFFFFC61A), onPrimary = Color(0xFF2B1700),
        primaryContainer = Color(0xFFFF7A93), onPrimaryContainer = Color(0xFF2A0612),
        secondary = Color(0xFFC9B8FF), onSecondary = Color(0xFF2A1660),
        secondaryContainer = Color(0xFF3B2A78), onSecondaryContainer = Color(0xFFE6DEFF),
        tertiary = Color(0xFF8FD694), onTertiary = Color(0xFF0B3010),
        tertiaryContainer = Color(0xFF1F4D24), onTertiaryContainer = Color(0xFFD3F2CF),
        errorContainer = Color(0xFF6B2840), onErrorContainer = Color(0xFFFFD9E0),
        inverseSurface = Color(0xFFF4EEFF), inverseOnSurface = Color(0xFF1E1638), inversePrimary = Color(0xFFC2185B),
    ),
    font = ThemeFont.Fredoka, corners = 1.3f, navBar = NavBarStyle.Floating, cards = CardStyle.Flat,
)

// ───────────────────────── Timetable ─────────────────────────
// A station board: the verse on a navy departure board, line-blue actions, signal-yellow notes, Barlow signage type, crisp corners, docked bar.

private val TimetableLook = ThemeLook(
    light = lightColorScheme(
        background = Color(0xFFEFF0F7), onBackground = Color(0xFF171A2C),
        surface = Color(0xFFEFF0F7), onSurface = Color(0xFF171A2C),
        surfaceVariant = Color(0xFFFFFFFF), onSurfaceVariant = Color(0xFF4B4F66),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF), surfaceContainerHigh = Color(0xFFE4E6F0), surfaceContainerHighest = Color(0xFFD9DBE8),
        outline = Color(0xFF6E7290), outlineVariant = Color(0xFFCDD0DF),
        primary = Color(0xFF0058A2), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF1C2140), onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFF4B4F66), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFD100), onSecondaryContainer = Color(0xFF171A2C),
        tertiary = Color(0xFF15803D), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFDCEDD2), onTertiaryContainer = Color(0xFF0F2E14),
        errorContainer = Color(0xFFFEE2E2), onErrorContainer = Color(0xFF7F1D1D),
        inverseSurface = Color(0xFF171A2C), inverseOnSurface = Color(0xFFEFF0F7), inversePrimary = Color(0xFF8CC8F6),
    ),
    dark = darkColorScheme(
        background = Color(0xFF101120), onBackground = Color(0xFFEFF0F7),
        surface = Color(0xFF101120), onSurface = Color(0xFFEFF0F7),
        surfaceVariant = Color(0xFF1B1D30), onSurfaceVariant = Color(0xFFB8BAD0),
        surfaceContainerLowest = Color(0xFF0B0C18), surfaceContainerLow = Color(0xFF171928),
        surfaceContainer = Color(0xFF1B1D30), surfaceContainerHigh = Color(0xFF23253A), surfaceContainerHighest = Color(0xFF2C2E44),
        outline = Color(0xFF8E91A3), outlineVariant = Color(0xFF3A3D57),
        primary = Color(0xFFFFD100), onPrimary = Color(0xFF171A2C),
        primaryContainer = Color(0xFF262C55), onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFF8CC8F6), onSecondary = Color(0xFF0A2540),
        secondaryContainer = Color(0xFFFFD100), onSecondaryContainer = Color(0xFF171A2C),
        tertiary = Color(0xFF6BC180), onTertiary = Color(0xFF0F2E14),
        tertiaryContainer = Color(0xFF1E4A2A), onTertiaryContainer = Color(0xFFDCEDD2),
        errorContainer = Color(0xFF6B1F1F), onErrorContainer = Color(0xFFFEE2E2),
        inverseSurface = Color(0xFFEFF0F7), inverseOnSurface = Color(0xFF171A2C), inversePrimary = Color(0xFF0058A2),
    ),
    font = ThemeFont.Barlow, corners = 0.3f, navBar = NavBarStyle.Docked, cards = CardStyle.Outlined, heroBlob = false,
)

// ───────────────────────── Honey ─────────────────────────
// Honey yellow and glossy ink black on soft greys (the verse card turns glossy black at night), white grouped cards with no lines, the phone's own type.

private val HoneyLook = ThemeLook(
    light = lightColorScheme(
        background = Color(0xFFF2F2F7), onBackground = Color(0xFF111113),
        surface = Color(0xFFF2F2F7), onSurface = Color(0xFF111113),
        surfaceVariant = Color(0xFFFFFFFF), onSurfaceVariant = Color(0xFF5C5C62),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF), surfaceContainerHigh = Color(0xFFE8E8ED), surfaceContainerHighest = Color(0xFFDCDCE1),
        outline = Color(0xFF8E8E93), outlineVariant = Color(0xFFDCDCE1),
        primary = Color(0xFF1C1C1E), onPrimary = Color(0xFFFFC21A),
        primaryContainer = Color(0xFFFFC21A), onPrimaryContainer = Color(0xFF1C1C1E),
        secondary = Color(0xFF8A5A00), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFEDB8), onSecondaryContainer = Color(0xFF3D2800),
        tertiary = Color(0xFF1E7A3A), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFDDF3E4), onTertiaryContainer = Color(0xFF0A2E15),
        errorContainer = Color(0xFFFFE5E7), onErrorContainer = Color(0xFFA61F18),
        inverseSurface = Color(0xFF1C1C1E), inverseOnSurface = Color(0xFFF2F2F7), inversePrimary = Color(0xFFFFC21A),
    ),
    dark = darkColorScheme(
        background = Color(0xFF000000), onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF000000), onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF1C1C1E), onSurfaceVariant = Color(0xFFAEAEB2),
        surfaceContainerLowest = Color(0xFF000000), surfaceContainerLow = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF1C1C1E), surfaceContainerHigh = Color(0xFF2C2C2E), surfaceContainerHighest = Color(0xFF3A3A3C),
        outline = Color(0xFF8E8E93), outlineVariant = Color(0xFF38383A),
        primary = Color(0xFFFFC21A), onPrimary = Color(0xFF1C1C1E),
        primaryContainer = Color(0xFF26231A), onPrimaryContainer = Color(0xFFFFD45C),
        secondary = Color(0xFFFFB340), onSecondary = Color(0xFF3D2800),
        secondaryContainer = Color(0xFF4A3500), onSecondaryContainer = Color(0xFFFFEDB8),
        tertiary = Color(0xFF7EE29A), onTertiary = Color(0xFF0A2E15),
        tertiaryContainer = Color(0xFF1C4A2A), onTertiaryContainer = Color(0xFFDDF3E4),
        errorContainer = Color(0xFF5C1512), onErrorContainer = Color(0xFFFFE5E7),
        inverseSurface = Color(0xFFF2F2F7), inverseOnSurface = Color(0xFF1C1C1E), inversePrimary = Color(0xFF1C1C1E),
    ),
    font = ThemeFont.Sans, corners = 0.55f, navBar = NavBarStyle.Docked, cards = CardStyle.Flat, heroBlob = false,
)

// ───────────────────────── Sticker ─────────────────────────
// Coral, cream and pastel stickers with bold ink outlines and hard shadows; chunky Space Grotesk.

private val StickerLook = ThemeLook(
    light = lightColorScheme(
        background = Color(0xFFFFF3E6), onBackground = Color(0xFF1A1A1A),
        surface = Color(0xFFFFF3E6), onSurface = Color(0xFF1A1A1A),
        surfaceVariant = Color(0xFFFFFBF5), onSurfaceVariant = Color(0xFF4A3F38),
        surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFBF5),
        surfaceContainer = Color(0xFFFFFBF5), surfaceContainerHigh = Color(0xFFFFE9D6), surfaceContainerHighest = Color(0xFFFFDDC2),
        outline = Color(0xFF1A1A1A), outlineVariant = Color(0xFFEBD3BE),
        primary = Color(0xFFB23A1C), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFF7A59), onPrimaryContainer = Color(0xFF1A1A1A),
        secondary = Color(0xFF3B5BDB), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFC9D8FF), onSecondaryContainer = Color(0xFF0B1A4A),
        tertiary = Color(0xFF2F7A3E), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFBDEBC4), onTertiaryContainer = Color(0xFF0B2E12),
        errorContainer = Color(0xFFFFC9D2), onErrorContainer = Color(0xFF3F0018),
        inverseSurface = Color(0xFF1A1A1A), inverseOnSurface = Color(0xFFFFF3E6), inversePrimary = Color(0xFFFF8A6E),
    ),
    dark = darkColorScheme(
        background = Color(0xFF1A1512), onBackground = Color(0xFFFFF3E6),
        surface = Color(0xFF1A1512), onSurface = Color(0xFFFFF3E6),
        surfaceVariant = Color(0xFF26201C), onSurfaceVariant = Color(0xFFD8C7B8),
        surfaceContainerLowest = Color(0xFF14100D), surfaceContainerLow = Color(0xFF221C18),
        surfaceContainer = Color(0xFF26201C), surfaceContainerHigh = Color(0xFF312A25), surfaceContainerHighest = Color(0xFF3C342E),
        outline = Color(0xFFFFF3E6), outlineVariant = Color(0xFF4A3F38),
        primary = Color(0xFFFFE08A), onPrimary = Color(0xFF1A1A1A),
        primaryContainer = Color(0xFFFF7A59), onPrimaryContainer = Color(0xFF1A1A1A),
        secondary = Color(0xFFAFC3FF), onSecondary = Color(0xFF0B1A4A),
        secondaryContainer = Color(0xFFC9D8FF), onSecondaryContainer = Color(0xFF0B1A4A),
        tertiary = Color(0xFF9EDCA8), onTertiary = Color(0xFF0B2E12),
        tertiaryContainer = Color(0xFFBDEBC4), onTertiaryContainer = Color(0xFF0B2E12),
        errorContainer = Color(0xFFFFC9D2), onErrorContainer = Color(0xFF3F0018),
        inverseSurface = Color(0xFFFFF3E6), inverseOnSurface = Color(0xFF1A1A1A), inversePrimary = Color(0xFFB23A1C),
    ),
    font = ThemeFont.SpaceGrotesk, corners = 0.7f, navBar = NavBarStyle.Floating, cards = CardStyle.Sticker,
    heroBlob = false, headingWeight = FontWeight.Bold,
)

// ───────────────────────── Palm Leaf ─────────────────────────
// An old manuscript: iron-gall ink on palm-leaf parchment, kumkum red and turmeric gold, EB Garamond, square corners.

private val PalmLeafLook = ThemeLook(
    light = lightColorScheme(
        background = Color(0xFFF4E9D0), onBackground = Color(0xFF2B1D0E),
        surface = Color(0xFFF4E9D0), onSurface = Color(0xFF2B1D0E),
        surfaceVariant = Color(0xFFEFE2C5), onSurfaceVariant = Color(0xFF5A4630),
        surfaceContainerLowest = Color(0xFFF8F0DD), surfaceContainerLow = Color(0xFFF1E5C9),
        surfaceContainer = Color(0xFFEFE2C5), surfaceContainerHigh = Color(0xFFE7D7B4), surfaceContainerHighest = Color(0xFFDECCA3),
        outline = Color(0xFF8A7354), outlineVariant = Color(0xFFC9B48C),
        primary = Color(0xFF8E1B1B), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE6C778), onPrimaryContainer = Color(0xFF2B1D0E),
        secondary = Color(0xFF2F5D50), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD5E0CC), onSecondaryContainer = Color(0xFF0F2A22),
        tertiary = Color(0xFF4F6B1F), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFDDE6B8), onTertiaryContainer = Color(0xFF1C2606),
        errorContainer = Color(0xFFF6D3CC), onErrorContainer = Color(0xFF410E0B),
        inverseSurface = Color(0xFF2B1D0E), inverseOnSurface = Color(0xFFF4E9D0), inversePrimary = Color(0xFFF2A08A),
    ),
    dark = darkColorScheme(
        background = Color(0xFF17110A), onBackground = Color(0xFFEADBC0),
        surface = Color(0xFF17110A), onSurface = Color(0xFFEADBC0),
        surfaceVariant = Color(0xFF221A10), onSurfaceVariant = Color(0xFFC9B691),
        surfaceContainerLowest = Color(0xFF120D07), surfaceContainerLow = Color(0xFF1D160D),
        surfaceContainer = Color(0xFF221A10), surfaceContainerHigh = Color(0xFF2D2317), surfaceContainerHighest = Color(0xFF382C1D),
        outline = Color(0xFF9A865F), outlineVariant = Color(0xFF4A3B26),
        primary = Color(0xFFF2A08A), onPrimary = Color(0xFF4A0E0E),
        primaryContainer = Color(0xFF5C3F0C), onPrimaryContainer = Color(0xFFF3D98A),
        secondary = Color(0xFFA9C9BD), onSecondary = Color(0xFF0F2A22),
        secondaryContainer = Color(0xFF1F4038), onSecondaryContainer = Color(0xFFD5E0CC),
        tertiary = Color(0xFFC2D38F), onTertiary = Color(0xFF1C2606),
        tertiaryContainer = Color(0xFF36461A), onTertiaryContainer = Color(0xFFDDE6B8),
        errorContainer = Color(0xFF6B2420), onErrorContainer = Color(0xFFF6D3CC),
        inverseSurface = Color(0xFFEADBC0), inverseOnSurface = Color(0xFF2B1D0E), inversePrimary = Color(0xFF8E1B1B),
    ),
    font = ThemeFont.Garamond, corners = 0.15f, navBar = NavBarStyle.Docked, cards = CardStyle.Outlined, heroBlob = false,
)

// ───────────────────────── Ink ─────────────────────────
// Black ink on rice paper, with a vermilion seal for every action: quiet, square, geometric Jost.

private val InkLook = ThemeLook(
    light = lightColorScheme(
        background = Color(0xFFF7F5F0), onBackground = Color(0xFF141414),
        surface = Color(0xFFF7F5F0), onSurface = Color(0xFF141414),
        surfaceVariant = Color(0xFFF7F5F0), onSurfaceVariant = Color(0xFF55524C),
        surfaceContainerLowest = Color(0xFFFBFAF7), surfaceContainerLow = Color(0xFFF7F5F0),
        surfaceContainer = Color(0xFFF7F5F0), surfaceContainerHigh = Color(0xFFEAE6DD), surfaceContainerHighest = Color(0xFFDFDAD0),
        outline = Color(0xFF77736B), outlineVariant = Color(0xFFD5D0C5),
        primary = Color(0xFFB8301C), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF1E1E1E), onPrimaryContainer = Color(0xFFF7F5F0),
        secondary = Color(0xFF3A3A3A), onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE9E5DC), onSecondaryContainer = Color(0xFF141414),
        tertiary = Color(0xFF3F5B4A), onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFDCE5DE), onTertiaryContainer = Color(0xFF102018),
        errorContainer = Color(0xFFF6D6D0), onErrorContainer = Color(0xFF4A0F05),
        inverseSurface = Color(0xFF141414), inverseOnSurface = Color(0xFFF7F5F0), inversePrimary = Color(0xFFFF8A73),
    ),
    dark = darkColorScheme(
        background = Color(0xFF111111), onBackground = Color(0xFFEDEAE3),
        surface = Color(0xFF111111), onSurface = Color(0xFFEDEAE3),
        surfaceVariant = Color(0xFF111111), onSurfaceVariant = Color(0xFFB4AFA6),
        surfaceContainerLowest = Color(0xFF0C0C0C), surfaceContainerLow = Color(0xFF111111),
        surfaceContainer = Color(0xFF111111), surfaceContainerHigh = Color(0xFF1F1F1F), surfaceContainerHighest = Color(0xFF2A2A2A),
        outline = Color(0xFF8A857C), outlineVariant = Color(0xFF363430),
        primary = Color(0xFFFF8A73), onPrimary = Color(0xFF3A0A02),
        primaryContainer = Color(0xFF262626), onPrimaryContainer = Color(0xFFEDEAE3),
        secondary = Color(0xFFD9D5CC), onSecondary = Color(0xFF111111),
        secondaryContainer = Color(0xFF2E2E2E), onSecondaryContainer = Color(0xFFEDEAE3),
        tertiary = Color(0xFFA9C7B4), onTertiary = Color(0xFF102018),
        tertiaryContainer = Color(0xFF26392E), onTertiaryContainer = Color(0xFFDCE5DE),
        errorContainer = Color(0xFF5A1A0E), onErrorContainer = Color(0xFFF6D6D0),
        inverseSurface = Color(0xFFEDEAE3), inverseOnSurface = Color(0xFF111111), inversePrimary = Color(0xFFB8301C),
    ),
    font = ThemeFont.Jost, corners = 0f, navBar = NavBarStyle.Docked, cards = CardStyle.Outlined,
    heroBlob = false, headingWeight = FontWeight.Medium,
)
