package tv.porkmas.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tv.porkmas.app.ui.screens.MainMenuScreen
import tv.porkmas.app.ui.screens.TriviaSetupScreen
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import org.junit.Assert.assertNotNull

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class TvLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val menuLabels = listOf(
        "Name the Cut",
        "Kids Trivia",
        "Family Trivia",
        "Adults Trivia",
        "Playground",
        "Party Pigs",
        "Musical Porktues",
        "Open Spotify",
        "Settings",
        "How to Play",
    )

    @Test
    @Config(qualifiers = "sw540dp-w1920dp-h1080dp-ldpi")
    fun mainMenu1080p_allOptionsVisible() {
        composeRule.setContent {
            PorkmasTheme { MainMenuScreen {} }
        }
        menuLabels.forEach { composeRule.onNodeWithText(it, substring = true).assertIsDisplayed() }
    }

    @Test
    @Config(qualifiers = "sw360dp-w1280dp-h720dp-ldpi")
    fun mainMenu720p_allOptionsVisible() {
        composeRule.setContent {
            PorkmasTheme { MainMenuScreen {} }
        }
        menuLabels.forEach { composeRule.onNodeWithText(it, substring = true).assertIsDisplayed() }
    }

    @Test
    @Config(qualifiers = "sw540dp-w1920dp-h1080dp-ldpi")
    fun triviaSetup_startGameVisibleAndActionable() {
        var started: TriviaSetup? = null
        composeRule.setContent {
            PorkmasTheme {
                TriviaSetupScreen(
                    TriviaTier.KIDS,
                    onStart = { started = it },
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithText("Start Game!").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertNotNull(started)
    }
}