package `in`.visheshraghuvanshi.gitaverse.domain.model

enum class ThemeMode { System, Light, Dark }

/** Which meanings to show for each word of a verse and for glossary terms. */
enum class WordLanguage { English, Hindi, Both }

/**
 * Where the app's colours come from. MaterialYou follows the wallpaper and needs Android 12 or newer; the others are
 * fixed palettes (stored by name, so keep the names).
 */
enum class ColorPalette { GitaVerse, MaterialYou, Ocean, Forest, Lotus, Graphite }

/** Typeface for English, transliteration and the interface. Devanagari is always Noto Sans Devanagari. */
enum class AppFont { PaperMono, Sans, Serif }

/**
 * A whole look: the shapes and the navigation bar (see ui/theme/Styles.kt), plus the colours and font it starts
 * with. Choosing a style applies its [palette] and [font]; both can still be changed on their own afterwards.
 * Stored by name, so keep the names.
 */
enum class AppStyle(val palette: ColorPalette, val font: AppFont) {
    GitaVerse(ColorPalette.GitaVerse, AppFont.PaperMono),
    Manuscript(ColorPalette.GitaVerse, AppFont.Serif),
    Minimal(ColorPalette.Graphite, AppFont.Sans),
    Soft(ColorPalette.Lotus, AppFont.Sans),
}

/** Preferences shared by every screen. */
data class UserSettings(
    val name: String = "",
    val languages: Set<VerseLanguage> = VerseLanguage.entries.toSet(),
    val themeMode: ThemeMode = ThemeMode.System,
    val palette: ColorPalette = ColorPalette.GitaVerse,
    val font: AppFont = AppFont.PaperMono,
    val style: AppStyle = AppStyle.GitaVerse,
    /** Pure black backgrounds in the dark theme (saves power on OLED screens). Has no effect in the light theme. */
    val amoled: Boolean = false,
    /** Language of word-by-word and glossary meanings. */
    val wordLanguage: WordLanguage = WordLanguage.Both,
    /** Verse of the day comes only from verses marked "featured" in the content (all verses if none are). */
    val verseOfTheDayFeaturedOnly: Boolean = false,
    /** Reader text scale, 0.9 to 1.4. */
    val textScale: Float = 1f,
    val dailyGoal: Int = 3,
    /** Home-screen widgets use the wallpaper colours (Android 12+). Off = the app's palette (Material You there gives the GitaVerse colours). */
    val widgetsDynamicColor: Boolean = true,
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
