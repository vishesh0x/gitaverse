package `in`.visheshraghuvanshi.gitaverse.domain.model

enum class ThemeMode { System, Light, Dark }

/** Which meanings to show for each word of a verse and for glossary terms. */
enum class WordLanguage { English, Hindi, Both }

/**
 * A complete look: colours (light and dark), typeface, corner shapes, card style and navigation bar, designed
 * together (see ui/theme/Themes.kt). MaterialYou takes its colours from the wallpaper and needs Android 12 or newer.
 * Stored by name, so keep the names.
 */
enum class AppTheme { GitaVerse, MaterialYou, Festival, Timetable, Honey, Sticker, PalmLeaf, Ink }

/**
 * The font for the app's English and roman text, if the reader wants one other than their theme's. [Theme] keeps
 * the theme's own; the rest are popular open-licence web fonts bundled with the app (see assets/fonts/README.txt),
 * the [creative] ones display faces with more personality. Stored by name, so keep the names. [display] is the
 * font's own name, the same in every language.
 */
enum class AppFont(val display: String, val creative: Boolean = false) {
    Theme(""),
    Roboto("Roboto"),
    OpenSans("Open Sans"),
    Inter("Inter"),
    Poppins("Poppins"),
    Montserrat("Montserrat"),
    Lato("Lato"),
    Nunito("Nunito"),
    Raleway("Raleway"),
    Rubik("Rubik"),
    Oswald("Oswald"),
    PlayfairDisplay("Playfair Display"),
    Lora("Lora"),
    RobotoSlab("Roboto Slab"),
    JetBrainsMono("JetBrains Mono"),
    BricolageGrotesque("Bricolage Grotesque", creative = true),
    Syne("Syne", creative = true),
    Unbounded("Unbounded", creative = true),
    Fraunces("Fraunces", creative = true),
    InstrumentSerif("Instrument Serif", creative = true),
    Gloock("Gloock", creative = true),
    Shrikhand("Shrikhand", creative = true),
    BagelFatOne("Bagel Fat One", creative = true),
    Caveat("Caveat", creative = true),
    PixelifySans("Pixelify Sans", creative = true),
    Jersey10("Jersey 10", creative = true),

    /** A font file the reader imported; which one is [UserSettings.importedFont]. Not shown with the bundled ones. */
    Imported(""),
}

/**
 * The font for Hindi, Sanskrit and every Devanagari word. Noto Sans Devanagari is the default; the rest are popular
 * open-licence Devanagari fonts bundled with the app, the [creative] ones with more personality. Stored by name, so
 * keep the names. [display] is the font's own name.
 */
enum class HindiFont(val display: String, val creative: Boolean = false) {
    NotoSans("Noto Sans"),
    NotoSerif("Noto Serif"),
    Hind("Hind"),
    Mukta("Mukta"),
    TiroSanskrit("Tiro Sanskrit"),
    Martel("Martel"),
    Baloo("Baloo 2"),
    Kalam("Kalam", creative = true),
    Amita("Amita", creative = true),
    Yatra("Yatra One", creative = true),
    Rozha("Rozha One", creative = true),
    Eczar("Eczar", creative = true),
    Teko("Teko", creative = true),
    Jaini("Jaini", creative = true),
    Modak("Modak", creative = true),

    /** A font file the reader imported; which one is [UserSettings.importedHindiFont]. Not shown with the bundled ones. */
    Imported(""),
}

/** Preferences shared by every screen. */
data class UserSettings(
    val name: String = "",
    val languages: Set<VerseLanguage> = VerseLanguage.entries.toSet(),
    val themeMode: ThemeMode = ThemeMode.System,
    val theme: AppTheme = AppTheme.GitaVerse,
    /** Overrides the theme's font when not [AppFont.Theme]. */
    val font: AppFont = AppFont.Theme,
    /** The font for Devanagari (Hindi and Sanskrit) text, in every theme. */
    val hindiFont: HindiFont = HindiFont.NotoSans,
    /** File name (in the app's imported fonts) of the font used when [font] is [AppFont.Imported]. */
    val importedFont: String = "",
    /** File name of the font used when [hindiFont] is [HindiFont.Imported]. */
    val importedHindiFont: String = "",
    /** Pure black backgrounds in the dark theme (saves power on OLED screens). Has no effect in the light theme. */
    val amoled: Boolean = false,
    /** Language of word-by-word and glossary meanings. */
    val wordLanguage: WordLanguage = WordLanguage.Both,
    /** Verse of the day comes only from verses marked "featured" in the content (all verses if none are). */
    val verseOfTheDayFeaturedOnly: Boolean = false,
    /** Reader text scale, 0.9 to 1.4. */
    val textScale: Float = 1f,
    val dailyGoal: Int = 3,
    /** Whether the verse reader opens with the transliteration showing. */
    val showTransliteration: Boolean = false,
    /** Off until the reader turns it on (and allows notifications). */
    val reminderEnabled: Boolean = false,
    /** Minutes after midnight, e.g. 360 = 6:00 AM. */
    val reminderMinutes: Int = 6 * 60,
    /** False until the welcome tour has been finished (or skipped to the end). */
    val onboardingDone: Boolean = false,
)

/** How far the reader has got. */
data class ReadingProgress(
    /** Verses read per chapter number. */
    val versesRead: Map<Int, Int> = emptyMap(),
    /** The verse the reader is currently on (where "Continue" resumes). */
    val lastRead: VerseId? = null,
    val streakDays: Int = 0,
    val versesToday: Int = 0,
)

data class SavedVerse(
    val id: VerseId,
    /** Epoch millis. */
    val savedAt: Long,
    /** Optional collection name, e.g. "Daily calm". */
    val collection: String? = null,
)

/** What the Home "Continue reading" card shows. */
data class ContinueReading(
    val chapter: Chapter,
    val verse: Int,
    val versesRead: Int,
    val minutesLeft: Int,
) {
    val progress: Float get() = if (chapter.verseCount == 0) 0f else versesRead.toFloat() / chapter.verseCount
}

/**
 * What is actually stored about reading. [ReadingProgress] is derived from it for a given day,
 * so an old streak expires by itself without anything having to run at midnight.
 */
data class ReadingLog(
    /** How many verses of each chapter have been read (the size of that chapter's [readVerses]). */
    val versesRead: Map<Int, Int> = emptyMap(),
    /**
     * Which verse numbers of each chapter have been read. Missing for a chapter recorded before 2.2.2, which kept
     * only a count: that count is then taken to mean verses 1 to n.
     */
    val readVerses: Map<Int, Set<Int>> = emptyMap(),
    val lastRead: VerseId? = null,
    val streakDays: Int = 0,
    /** Epoch day of the last verse read. */
    val lastActiveDay: Long? = null,
    val todayDay: Long? = null,
    val todayVerses: Set<VerseId> = emptySet(),
)

/** The verse the reader picked for one day with "Show another", so it stays the same until midnight. */
data class DayVerse(val day: Long, val id: VerseId)
