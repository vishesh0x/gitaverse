package `in`.visheshraghuvanshi.gitaverse.ui

import android.os.Looper
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import `in`.visheshraghuvanshi.gitaverse.GitaVerseApp
import `in`.visheshraghuvanshi.gitaverse.GitaActivity
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import java.time.Duration
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The language settings on the Me tab, in the real activity, after the things that happen when an app sits unused:
 * it is stopped (and its screens stop listening for changes), restarted, or switched to another tab and back.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h5000dp") // tall, so every setting is on screen (the "हिन्दी" indexes below rely on it)
class LanguageSettingsTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<GitaVerseApp>()

    private fun languages() = runBlocking { app.container.userRepository.settings.first().languages }

    private fun idle(millis: Long) = repeat((millis / 100).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        Thread.sleep(5)
    }

    private fun launchOnMe(): ActivityScenario<GitaActivity> {
        runBlocking {
            app.container.userRepository.completeOnboarding("", setOf(VerseLanguage.Sanskrit, VerseLanguage.English), false, 3)
        }
        val scenario = ActivityScenario.launch(GitaActivity::class.java)
        idle(2_000)
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription("Me").fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodesWithContentDescription("Me")[0].performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithText("हिन्दी").fetchSemanticsNodes().size >= 2 }
        return scenario
    }

    /** On Me the order is: app language, reading languages, word-meaning language. */
    private fun tapReadingHindi() {
        rule.onAllNodesWithText("हिन्दी")[1].performScrollTo().performClick()
        rule.waitForIdle()
    }

    private fun waitForLanguages(expected: Set<VerseLanguage>) =
        rule.waitUntil(5_000) { languages() == expected }

    @Test fun readingLanguagesStillChangeAfterTheAppWasInTheBackground() {
        val scenario = launchOnMe()
        tapReadingHindi()
        waitForLanguages(setOf(VerseLanguage.Sanskrit, VerseLanguage.English, VerseLanguage.Hindi))

        // Unused for a while: stopped long enough for every screen to stop listening (5 s), then back.
        scenario.moveToState(Lifecycle.State.CREATED)
        idle(8_000)
        scenario.moveToState(Lifecycle.State.RESUMED)
        tapReadingHindi()
        waitForLanguages(setOf(VerseLanguage.Sanskrit, VerseLanguage.English))

        // Restarted by the system.
        scenario.recreate()
        rule.waitUntil(10_000) { rule.onAllNodesWithText("हिन्दी").fetchSemanticsNodes().size >= 2 }
        tapReadingHindi()
        waitForLanguages(setOf(VerseLanguage.Sanskrit, VerseLanguage.English, VerseLanguage.Hindi))

        // Another tab for a while, then back.
        rule.onAllNodesWithContentDescription("Home")[0].performClick()
        idle(8_000)
        rule.onAllNodesWithContentDescription("Me")[0].performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithText("हिन्दी").fetchSemanticsNodes().size >= 2 }
        tapReadingHindi()
        waitForLanguages(setOf(VerseLanguage.Sanskrit, VerseLanguage.English))
        scenario.close()
    }

    /**
     * The "stuck" app language: Android has the new language saved but the screen missed its restart (Robolectric never
     * does that restart, so this is exactly that state). Tapping the language again must still switch the screen.
     */
    @Test fun theAppLanguageSwitchesEvenIfTheScreenMissedItsRestart() {
        val scenario = launchOnMe()
        rule.onAllNodesWithText("हिन्दी")[0].performScrollTo().performClick() // saved, but no restart
        rule.waitForIdle()
        rule.onAllNodesWithText("हिन्दी")[0].performScrollTo().performClick() // used to do nothing
        idle(2_000)
        var language = ""
        scenario.onActivity { language = it.resources.configuration.locales[0].language }
        assertEquals("hi", language)
        scenario.close()
    }
}
