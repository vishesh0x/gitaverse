package `in`.visheshraghuvanshi.gitaverse.shots

import android.graphics.Bitmap
import android.os.Looper
import androidx.activity.compose.setContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import `in`.visheshraghuvanshi.gitaverse.GitaVerseApp
import `in`.visheshraghuvanshi.gitaverse.MainActivity
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

private const val LOADING = "Loading"

/** Temporary UI-audit harness: run with -Pshots=1 style filter; writes PNGs to $SHOTS_DIR. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class ShotsBase(private val tag: String) {
    @get:Rule val rule = createEmptyComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<GitaVerseApp>()
    private val dir = File(System.getenv("SHOTS_DIR") ?: "/tmp/shots").apply { mkdirs() }

    private fun idle(ms: Long) = repeat((ms / 100).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); Thread.sleep(40)
    }
    private fun shot(name: String) {
        idle(500)
        runCatching { rule.waitUntil(20_000) { rule.onAllNodesWithContentDescription(LOADING, substring = true).fetchSemanticsNodes().isEmpty() } }
        idle(1500); rule.waitForIdle()
        val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
        File(dir, "$tag-$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun waitText(t: String) = rule.waitUntil(15_000) { rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun clickText(t: String, i: Int = 0) { waitText(t); val n = rule.onAllNodesWithText(t, substring = true)[i]; runCatching { n.performScrollTo() }; idle(600); n.performClick() }
    private fun clickDesc(d: String) {
        rule.waitUntil(15_000) { rule.onAllNodesWithContentDescription(d).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodesWithContentDescription(d)[0].performClick()
    }

    @Test fun onboarding() {
        assumeTrue(System.getenv("SHOTS") != null)
        ActivityScenario.launch(androidx.activity.ComponentActivity::class.java).onActivity {
            it.setContent { `in`.visheshraghuvanshi.gitaverse.ui.theme.GitaVerseTheme { `in`.visheshraghuvanshi.gitaverse.feature.onboarding.OnboardingScreen() } }
        }
        idle(2000); shot("00-onboarding")
    }

    @Test fun tour() {
        assumeTrue(System.getenv("SHOTS") != null)
        runBlocking {
            app.container.userRepository.completeOnboarding("Arjun", setOf(VerseLanguage.Sanskrit, VerseLanguage.English, VerseLanguage.Hindi), false, 3)
        }
        val sc = ActivityScenario.launch(MainActivity::class.java); idle(2000)
        fun back() { sc.onActivity { it.onBackPressedDispatcher.onBackPressed() }; idle(1000) }
        shot("01-home")
        clickDesc("Read"); shot("02-chapters")
        clickText("Path of Knowledge"); shot("03-chapters-expanded")
        clickText("Start reading"); shot("04-chapter")
        shot("04b-chapter-more")
        runCatching { clickText("Sanjaya said: To him", 0); shot("05-reader"); back() }
        back()
        clickDesc("Saved"); shot("06-saved")
        clickDesc("Me"); shot("07-me")
        clickDesc("Search verses"); shot("08-search")
    }
}

/**
 * Store-listing pictures for Chromebooks and desktops (Play: 16:9, 1920x1080). A reader part-way through the Gita,
 * with a few saved verses and a note, so no screen is empty.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h720dp-land-hdpi")
class ListingShots {
    @get:Rule val rule = createEmptyComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<GitaVerseApp>()
    private val dir = File(System.getenv("SHOTS_DIR") ?: "/tmp/shots").apply { mkdirs() }
    private fun idle(ms: Long) = repeat((ms / 100).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); Thread.sleep(40)
    }
    private fun shot(name: String) {
        idle(500)
        runCatching { rule.waitUntil(20_000) { rule.onAllNodesWithContentDescription(LOADING, substring = true).fetchSemanticsNodes().isEmpty() } }
        idle(1500); rule.waitForIdle()
        val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
        File(dir, "listing-$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun click(desc: String? = null, text: String? = null) {
        rule.waitUntil(15_000) {
            (if (desc != null) rule.onAllNodesWithContentDescription(desc) else rule.onAllNodesWithText(text!!, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        val n = (if (desc != null) rule.onAllNodesWithContentDescription(desc) else rule.onAllNodesWithText(text!!, substring = true))[0]
        runCatching { n.performScrollTo() }; idle(600); n.performClick()
    }

    @Test fun listing() {
        assumeTrue(System.getenv("SHOTS") != null)
        val user = app.container.userRepository
        runBlocking {
            user.completeOnboarding("Arjun", setOf(VerseLanguage.Sanskrit, VerseLanguage.Hindi, VerseLanguage.English), false, 5)
            (1..47).forEach { user.markVerseRead(`in`.visheshraghuvanshi.gitaverse.domain.model.VerseId(1, it)) }
            (1..20).forEach { user.markVerseRead(`in`.visheshraghuvanshi.gitaverse.domain.model.VerseId(2, it)) }
            listOf(2 to 47, 2 to 14, 6 to 5, 18 to 66, 4 to 7).forEach { (c, v) -> user.toggleSaved(`in`.visheshraghuvanshi.gitaverse.domain.model.VerseId(c, v)) }
            user.setNote(`in`.visheshraghuvanshi.gitaverse.domain.model.VerseId(2, 47), "Do the work well and let the result go.")
        }
        val sc = ActivityScenario.launch(MainActivity::class.java); idle(2000)
        shot("1-home")
        click(desc = "Read"); shot("2-chapters")
        click(text = "Path of Knowledge"); click(text = "Continue"); shot("3-chapter")
        click(text = "Sanjaya said"); shot("4-reader")
        sc.onActivity { it.onBackPressedDispatcher.onBackPressed() }; idle(800)
        sc.onActivity { it.onBackPressedDispatcher.onBackPressed() }; idle(800)
        click(desc = "Saved"); shot("5-saved")
        click(desc = "Me"); shot("6-me")
    }
}

@Config(qualifiers = "w411dp-h891dp-xxhdpi") class ShotsPhoneLight : ShotsBase("phone-light")
@Config(qualifiers = "w411dp-h891dp-night-xxhdpi") class ShotsPhoneDark : ShotsBase("phone-dark")
@Config(qualifiers = "w1280dp-h800dp-land-mdpi") class ShotsDesktop : ShotsBase("desktop")
@Config(qualifiers = "w800dp-h1280dp-hdpi") class ShotsTablet : ShotsBase("tablet")
