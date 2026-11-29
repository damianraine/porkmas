package tv.porkmas.app

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.requestFocus
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TvNavigationTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainMenuKidsTriviaNavigatesWithDpadCenter() {
        rule.waitForIdle()
        rule.onNodeWithText("Kids Trivia").assertIsDisplayed().requestFocus().performKeyInput {
            keyUp(Key.DirectionCenter)
        }
        rule.waitForIdle()
        rule.onNodeWithText("Set up your hog heroes", substring = true).assertIsDisplayed()
    }

    @Test
    fun familyTriviaOpensFromKeyUpEnter() {
        rule.waitForIdle()
        rule.onNodeWithText("Family Trivia").assertIsDisplayed().requestFocus().performKeyInput {
            keyUp(Key.Enter)
        }
        rule.waitForIdle()
        rule.onNodeWithText("Teams:", substring = true).assertIsDisplayed()
    }
}