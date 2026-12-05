package `in`.visheshraghuvanshi.gitaverse

import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.ColorPalette
import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import `in`.visheshraghuvanshi.gitaverse.core.share.VerseCardImage
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The verse picture for sharing. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VerseCardImageTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val verse = Verse(
        id = VerseId(2, 47),
        sanskrit = listOf("कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।", "मा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥"),
        transliteration = emptyList(),
        hindi = "तेरा कर्म करने में ही अधिकार है, उसके फलों में कभी नहीं। ".repeat(3),
        english = "You have a right to perform your prescribed duty, but you are not entitled to the fruits of action. ".repeat(6),
    )

    @Test fun theCardIsFourByFiveAndHasContent() {
        val bitmap = VerseCardImage.render(context, verse, VerseLanguage.entries.toSet())
        assertEquals(VerseCardImage.WIDTH, bitmap.width)
        assertEquals(VerseCardImage.HEIGHT, bitmap.height)
        // Not a blank page: many different colours (text, card, blob).
        val colours = (0 until bitmap.height step 9).flatMap { y -> (0 until bitmap.width step 9).map { x -> bitmap.getPixel(x, y) } }.toSet()
        assertTrue("only ${colours.size} colours", colours.size > 20)
        System.getProperty("gitaverse.cardOut")?.let { out ->
            File(out).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun theCardFollowsThePalette() {
        val gita = VerseCardImage.render(context, verse, setOf(VerseLanguage.English)).getPixel(4, 4)
        val ocean = VerseCardImage.render(context, verse, setOf(VerseLanguage.English), ColorPalette.Ocean, AppFont.Sans).getPixel(4, 4)
        assertEquals(0xFFFFF8F3.toInt(), gita) // the GitaVerse page colour, as before
        assertTrue(gita != ocean)
    }

    @Test fun theSavedPictureIsAContentUriInTheCache() {
        val uri = VerseCardImage.save(context, VerseCardImage.render(context, verse, setOf(VerseLanguage.English)), "verse_2_47.png")
        assertEquals("content", uri.scheme)
        assertEquals("${context.packageName}.share", uri.authority)
        assertTrue(File(context.cacheDir, "shared/verse_2_47.png").length() > 1_000)
    }
}
