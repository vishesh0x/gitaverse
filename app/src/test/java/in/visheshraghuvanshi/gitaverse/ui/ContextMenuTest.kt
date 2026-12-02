package `in`.visheshraghuvanshi.gitaverse.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.unit.dp
import `in`.visheshraghuvanshi.gitaverse.ui.components.ContextMenuAction
import `in`.visheshraghuvanshi.gitaverse.ui.components.ContextMenuArea
import `in`.visheshraghuvanshi.gitaverse.ui.theme.GitaVerseTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Right-click menus for mouse and trackpad users (desktop windows). */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ContextMenuTest {
    @get:Rule val rule = createComposeRule()
    private var clicks = 0
    private var shared = 0

    private fun show() {
        rule.setContent {
            GitaVerseTheme {
                ContextMenuArea({ listOf(ContextMenuAction("Share") { shared++ }) }) {
                    Text("Card", Modifier.size(200.dp).clickable { clicks++ })
                }
            }
        }
    }

    @Test fun rightClickOpensTheMenuAndDoesNotOpenTheCard() {
        show()
        rule.onNodeWithText("Card").performMouseInput { rightClick(center) }
        rule.onNodeWithText("Share").performClick()
        assertEquals(1, shared)
        assertEquals(0, clicks)
        rule.onNodeWithText("Share").assertDoesNotExist()
    }

    @Test fun aNormalClickStillOpensTheCard() {
        show()
        rule.onNodeWithText("Card").performClick()
        assertEquals(1, clicks)
        rule.onNodeWithText("Share").assertDoesNotExist()
    }

    @Test fun screenReadersGetTheSameActions() {
        show()
        rule.onNodeWithText("Card", useUnmergedTree = true).assertExists()
        val actions = rule.onNode(hasAnyChild(hasText("Card"))).fetchSemanticsNode().config[SemanticsActions.CustomActions]
        rule.runOnIdle { actions.first { it.label == "Share" }.action() }
        assertEquals(1, shared)
    }
}
