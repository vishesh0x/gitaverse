package `in`.visheshraghuvanshi.gitaverse.shots

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import `in`.visheshraghuvanshi.gitaverse.GitaVerseApp
import `in`.visheshraghuvanshi.gitaverse.MainActivity
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import kotlinx.coroutines.flow.first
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

/**
 * Raw captures for goldie (goldie/goldie.config.ts) when no Android emulator is at hand: the same five screens its
 * argent flows reach, at the Pixel 10 Pro's 1280 x 2856 screen, written to goldie/out/raw/pixel-10-pro/ where
 * `goldie frame` reads them. Each scene starts from a reader part-way through the Gita (a few chapters read, some
 * verses saved, a note), so no screen is empty. Skipped unless SHOTS is set.
 */
private const val STATUS_BAR_DP = 44

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// The Pixel 10 Pro screen is 427 x 952dp. Robolectric draws no status bar, so the app is laid out 44dp shorter and
// [capture] adds the status-bar band on top, where the real phone's camera hole and clock sit.
@Config(qualifiers = "w427dp-h908dp-xxhdpi")
class GoldieCaptures {
    @get:Rule val rule = createEmptyComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<GitaVerseApp>()
    private val dir = File(System.getenv("GOLDIE_RAW") ?: "../goldie/out/raw/pixel-10-pro").apply { mkdirs() }

    private fun idle(ms: Long) = repeat((ms / 100).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); Thread.sleep(40)
    }

    private fun seed() = runBlocking {
        val user = app.container.userRepository
        user.completeOnboarding("Arjun", setOf(VerseLanguage.Sanskrit, VerseLanguage.Hindi, VerseLanguage.English), false, 5)
        (1..47).forEach { user.markVerseRead(VerseId(1, it)) }
        (1..20).forEach { user.markVerseRead(VerseId(2, it)) }
        // The stored data outlives one test, so save only what is not saved yet (a second toggle would unsave it).
        val already = user.saved.first().map { it.id }.toSet()
        listOf(VerseId(2, 47), VerseId(2, 14), VerseId(6, 5), VerseId(18, 66), VerseId(4, 7)).filter { it !in already }.forEach { user.toggleSaved(it) }
        user.setNote(VerseId(2, 47), "Do the work well, and let the result go.")
        user.setCollection(VerseId(2, 14), "Daily calm")
        user.setCollection(VerseId(6, 5), "Daily calm")
        user.setCollection(VerseId(2, 47), "On duty")
        user.setCollection(VerseId(18, 66), "Reflection")
    }

    private fun launch(intent: Intent? = null): ActivityScenario<MainActivity> {
        assumeTrue(System.getenv("SHOTS") != null)
        seed()
        val scenario = if (intent == null) ActivityScenario.launch(MainActivity::class.java) else ActivityScenario.launch(intent)
        idle(2000)
        return scenario
    }

    private fun waitFor(text: String) =
        rule.waitUntil(20_000) { rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }

    private fun tap(description: String) {
        rule.waitUntil(15_000) { rule.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodesWithContentDescription(description)[0].performClick()
    }

    private fun capture(scene: String) {
        idle(1500)
        rule.waitUntil(20_000) { rule.onAllNodesWithContentDescription("Loading", substring = true).fetchSemanticsNodes().isEmpty() }
        idle(2000)
        rule.waitForIdle()
        val screen = rule.onRoot().captureToImage().asAndroidBitmap()
        val band = STATUS_BAR_DP * 3
        val full = Bitmap.createBitmap(screen.width, screen.height + band, Bitmap.Config.ARGB_8888)
        Canvas(full).apply {
            drawColor(screen.getPixel(screen.width / 2, 2)) // the screen's own background colour
            drawBitmap(screen, 0f, band.toFloat(), null)
        }
        File(dir, "$scene.png").outputStream().use { full.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun home() {
        launch()
        waitFor("Verse of the Day")
        capture("home")
    }

    @Test fun reader() {
        // What the flow reaches through search ("2.47", then "Go to verse 2.47").
        val intent = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
            .putExtra("in.visheshraghuvanshi.gitaverse.extra.CHAPTER", 2)
            .putExtra("in.visheshraghuvanshi.gitaverse.extra.VERSE", 47)
        launch(intent)
        waitFor("Verse 2.47")
        capture("reader")
    }

    @Test fun chapters() {
        launch()
        tap("Read")
        waitFor("Path of Knowledge")
        capture("chapters")
    }

    @Test fun search() {
        launch()
        tap("Search verses")
        waitFor("Search the Gita")
        rule.onAllNodes(hasSetTextAction())[0].performTextInput("mind")
        idle(1500)
        capture("search")
    }

    @Test fun saved() {
        launch()
        tap("Saved")
        runCatching { waitFor("Your verses") }
        capture("saved")
    }
}
