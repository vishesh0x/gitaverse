package `in`.visheshraghuvanshi.gitaverse

import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.ColorPalette
import `in`.visheshraghuvanshi.gitaverse.core.print.ChapterPrint
import `in`.visheshraghuvanshi.gitaverse.domain.model.Chapter
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The page printed (or saved as PDF) for a chapter. */
class ChapterPrintTest {
    private val chapter = Chapter(2, "साङ्ख्ययोग", "Path of Knowledge", 2, "summary")
    private val verses = listOf(
        Verse(VerseId(2, 1), listOf("सञ्जय उवाच ।", "तं तथा कृपयाविष्टम् ॥"), emptyList(), "संजय बोले", "Sanjaya said <to him> & more"),
        Verse(VerseId(2, 2), listOf("श्री भगवानुवाच ।"), emptyList(), "श्रीभगवान् बोले", "The Lord said"),
    )

    @Test fun everyVerseIsThereInTheChosenLanguages() {
        val html = ChapterPrint.html(chapter, verses, setOf(VerseLanguage.Sanskrit, VerseLanguage.English))
        assertTrue("साङ्ख्ययोग" in html)
        assertTrue("2.1" in html && "2.2" in html)
        assertTrue("सञ्जय उवाच ।<br>तं तथा कृपयाविष्टम् ॥" in html)
        assertTrue("The Lord said" in html)
        assertFalse("संजय बोले" in html) // Hindi was not chosen
    }

    @Test fun textCannotBreakThePage() {
        val html = ChapterPrint.html(chapter, verses, setOf(VerseLanguage.English))
        assertTrue("Sanjaya said &lt;to him&gt; &amp; more" in html)
        assertFalse("<to him>" in html)
    }

    @Test fun itLoadsNothingFromTheNetwork() {
        val html = ChapterPrint.html(chapter, verses, VerseLanguage.entries.toSet())
        assertFalse("http" in html)
    }

    @Test fun itUsesTheReadersFontAndColours() {
        val html = ChapterPrint.html(chapter, verses, VerseLanguage.entries.toSet(), ColorPalette.Ocean, AppFont.Serif)
        assertTrue("font-family: serif, Deva" in html)
        assertTrue("#0069A7" in html) // Ocean's light primary, for the verse numbers
    }
}
