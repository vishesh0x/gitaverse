package `in`.visheshraghuvanshi.gitaverse.ui

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import `in`.visheshraghuvanshi.gitaverse.feature.me.BackupPasswordDialog
import `in`.visheshraghuvanshi.gitaverse.ui.theme.GitaVerseTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Choosing a password before a backup. */
@RunWith(RobolectricTestRunner::class)
class BackupPasswordDialogTest {
    @get:Rule val rule = createComposeRule()
    private var chosen: CharArray? = charArrayOf('x')
    private var continued = false

    private fun show() = rule.setContent {
        GitaVerseTheme { BackupPasswordDialog(onContinue = { chosen = it; continued = true }, onDismiss = {}) }
    }

    @Test fun noPasswordMeansAnOrdinaryBackup() {
        show()
        rule.onNodeWithText("Back up without password").performClick()
        assertEquals(true, continued)
        assertEquals(null, chosen)
    }

    @Test fun thePasswordMustBeTypedTwiceTheSame() {
        show()
        rule.onNodeWithText("Password").performTextInput("lotus")
        rule.onNodeWithText("Back up with password").assertIsNotEnabled()
        rule.onNodeWithText("Password again").performTextInput("lotsu")
        rule.onNodeWithText("The two passwords are not the same").assertExists()
        rule.onNodeWithText("Back up with password").assertIsNotEnabled()
    }

    @Test fun matchingPasswordsContinueWithThePassword() {
        show()
        rule.onNodeWithText("Password").performTextInput("lotus")
        rule.onNodeWithText("Password again").performTextInput("lotus")
        rule.onNodeWithText("Back up with password").assertIsEnabled().performClick()
        assertEquals("lotus", chosen?.concatToString())
    }
}
