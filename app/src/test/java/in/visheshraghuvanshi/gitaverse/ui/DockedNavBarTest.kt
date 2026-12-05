package `in`.visheshraghuvanshi.gitaverse.ui

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.navigation.DockedNavBar
import `in`.visheshraghuvanshi.gitaverse.ui.navigation.TopLevelDestination
import `in`.visheshraghuvanshi.gitaverse.ui.theme.GitaVerseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The docked bar of the Timetable, Honey, Palm Leaf and Ink themes: every tab shows its name, and Search is the last item. */
@RunWith(RobolectricTestRunner::class)
class DockedNavBarTest {
    @get:Rule val rule = createComposeRule()

    @Test fun everyTabShowsItsNameAndSearchWorks() {
        var picked: TopLevelDestination? = null
        var searched = false
        rule.setContent {
            GitaVerseTheme(theme = AppTheme.PalmLeaf) {
                DockedNavBar(TopLevelDestination.Saved, onSelect = { picked = it }, onSearch = { searched = true })
            }
        }
        listOf("Home", "Read", "Saved", "Me", "Search").forEach { rule.onNodeWithText(it).assertExists() }
        rule.onNodeWithContentDescription("Saved").assertIsSelected()
        rule.onNodeWithContentDescription("Me").performClick()
        assertEquals(TopLevelDestination.Me, picked)
        rule.onNodeWithText("Search").performClick()
        assertTrue(searched)
    }
}
