package `in`.visheshraghuvanshi.gitaverse

import android.content.Intent
import `in`.visheshraghuvanshi.gitaverse.core.window.AppWindows
import `in`.visheshraghuvanshi.gitaverse.core.window.DeepLink
import `in`.visheshraghuvanshi.gitaverse.core.window.LaunchRequest
import `in`.visheshraghuvanshi.gitaverse.domain.model.ReadingProgress
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.testing.FakeContentRepository
import `in`.visheshraghuvanshi.gitaverse.testing.FakeUserRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What a launcher shortcut or a new window asks for, and where it opens. */
@RunWith(RobolectricTestRunner::class)
class LaunchRequestTest {
    @Test fun shortcutActionsAreRecognised() {
        assertEquals(LaunchRequest.ContinueReading, AppWindows.requestFrom(Intent(AppWindows.ACTION_CONTINUE_READING)))
        assertEquals(LaunchRequest.VerseOfTheDay, AppWindows.requestFrom(Intent(AppWindows.ACTION_VERSE_OF_THE_DAY)))
        assertEquals(LaunchRequest.Open(DeepLink.Search), AppWindows.requestFrom(Intent(AppWindows.ACTION_SEARCH)))
        assertNull(AppWindows.requestFrom(Intent(Intent.ACTION_MAIN)))
    }

    @Test fun continueReadingOpensTheLastVerseRead() = runBlocking {
        val user = FakeUserRepository()
        user.progressState.value = ReadingProgress(lastRead = VerseId(3, 2))
        assertEquals(DeepLink.Chapter(3, 2), LaunchRequest.ContinueReading.resolve(FakeContentRepository(), user))
    }

    @Test fun continueReadingStartsAtTheBeginningForANewReader() = runBlocking {
        val user = FakeUserRepository()
        user.progressState.value = ReadingProgress(lastRead = null)
        assertEquals(DeepLink.Chapter(1, 1), LaunchRequest.ContinueReading.resolve(FakeContentRepository(), user))
    }

    @Test fun aVersePastTheEndOfItsChapterOpensTheChapter() = runBlocking {
        val user = FakeUserRepository()
        // Chapter 2 of the test content has four verses.
        assertEquals(DeepLink.Chapter(2, null), LaunchRequest.Open(DeepLink.Chapter(2, 99)).resolve(FakeContentRepository(), user))
        assertEquals(DeepLink.Chapter(2, 3), LaunchRequest.Open(DeepLink.Chapter(2, 3)).resolve(FakeContentRepository(), user))
    }
}
