package tv.porkmas.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tv.porkmas.app.data.TriviaAnswerSfx
import tv.porkmas.app.ui.components.TriviaAnswerFxOverlay
import tv.porkmas.app.ui.components.TriviaAnswerMoment
import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionType
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.trivia.TeamFactory
import tv.porkmas.core.trivia.TriviaEngine

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class TriviaAnswerFxRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun wrongAnswerOverlayRendersWithoutCrash() {
        composeRule.setContent {
            Box(Modifier.fillMaxSize()) {
                TriviaAnswerFxOverlay(
                    TriviaAnswerMoment(correct = false, teamName = "The Crackling Crew", poseVariant = 1),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(2_500)
        composeRule.waitForIdle()
    }

    @Test
    fun correctAnswerOverlayRendersWithoutCrash() {
        composeRule.setContent {
            Box(Modifier.fillMaxSize()) {
                TriviaAnswerFxOverlay(
                    TriviaAnswerMoment(correct = true, teamName = "Pink Rangers", poseVariant = 2),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(3_000)
        composeRule.waitForIdle()
    }

    @Test
    fun sfxCorrectAndIncorrectDoNotCrash() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sfx = TriviaAnswerSfx(ctx)
        sfx.playIncorrect()
        sfx.playCorrect()
        sfx.playIncorrect()
        composeRule.mainClock.advanceTimeBy(500)
        sfx.release()
    }

    @Test
    fun recordWrongAnswersAcrossQuestionTypes() {
        for (type in listOf(QuestionType.MULTIPLE_CHOICE, QuestionType.TRUE_FALSE, QuestionType.GUESS_NUMBER)) {
            val q = sampleQuestion(type)
            val setup = TriviaSetup(TriviaTier.FAMILY, 2, TeamFactory.suggestedNames(2), null, false, null)
            val engine = TriviaEngine(setup, listOf(q))
            val round = engine.nextRound() ?: error("missing round")
            when (type) {
                QuestionType.MULTIPLE_CHOICE ->
                    assert(!q.isCorrect(choiceIndex = (q.correctIndex + 1) % q.options.size))
                QuestionType.TRUE_FALSE ->
                    assert(!q.isCorrect(boolAnswer = !q.correctBool))
                QuestionType.GUESS_NUMBER ->
                    assert(!q.isCorrect(numberGuess = q.correctNumber + q.numberTolerance + 5))
                else -> Unit
            }
            engine.recordAnswer(round, correct = false)
        }
    }

    private fun sampleQuestion(type: QuestionType): Question = Question(
        id = "t-$type",
        category = QuestionCategory.PIG_FACTS,
        type = type,
        question = "Sample?",
        options = if (type == QuestionType.MULTIPLE_CHOICE) {
            listOf("A", "B", "C", "D")
        } else {
            emptyList()
        },
        correctIndex = 0,
        correctBool = true,
        correctNumber = 12,
        numberTolerance = 2,
        pictureEmoji = "🐷",
        funFact = "",
        difficulty = 2,
    )
}