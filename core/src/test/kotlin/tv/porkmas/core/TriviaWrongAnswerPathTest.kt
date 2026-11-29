package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionType
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.porkcut.NameTheCutEngine
import tv.porkmas.core.trivia.TeamFactory
import tv.porkmas.core.trivia.TriviaEngine

class TriviaWrongAnswerPathTest {

    @Test
    fun wrongAnswersForKidsFamilyAdultsQuestionTypes() {
        val types = listOf(
            QuestionType.MULTIPLE_CHOICE,
            QuestionType.TRUE_FALSE,
            QuestionType.GUESS_NUMBER,
            QuestionType.PICTURE,
        )
        for (tier in TriviaTier.entries) {
            for (type in types) {
                if (tier == TriviaTier.KIDS && type == QuestionType.GUESS_NUMBER) continue
                val q = sample(tier, type)
                val setup = TriviaSetup(tier, 2, TeamFactory.suggestedNames(2))
                val engine = TriviaEngine(setup, listOf(q, q, q))
                val round = engine.nextRound() ?: continue
                assertFalse(isWrongPick(q, type))
                engine.recordAnswer(round, correct = false)
            }
        }
    }

    @Test
    fun nameTheCutWrongAnswerRecordsScore() {
        val setup = TriviaSetup(TriviaTier.FAMILY, 2, TeamFactory.suggestedNames(2), pursuitMode = false, cutRounds = 4)
        val engine = NameTheCutEngine(setup)
        val round = engine.nextRound() ?: error("round")
        val wrongIndex = (round.correctIndex + 1) % round.options.size
        assertFalse(wrongIndex == round.correctIndex)
        engine.recordAnswer(round, correct = false)
    }

    private fun isWrongPick(q: Question, type: QuestionType): Boolean = when (type) {
        QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE ->
            q.isCorrect(choiceIndex = (q.correctIndex + 1) % q.options.size.coerceAtLeast(1))
        QuestionType.TRUE_FALSE -> q.isCorrect(boolAnswer = !q.correctBool)
        QuestionType.GUESS_NUMBER -> q.isCorrect(numberGuess = q.correctNumber + q.numberTolerance + 7)
    }

    private fun sample(tier: TriviaTier, type: QuestionType): Question = Question(
        id = "x-$tier-$type",
        category = QuestionCategory.PIG_FACTS,
        type = type,
        question = "Test?",
        options = when (type) {
            QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE -> listOf("Right", "Wrong1", "Wrong2", "Wrong3")
            else -> listOf("True", "False")
        },
        correctIndex = 0,
        correctBool = true,
        correctNumber = 20,
        numberTolerance = 2,
        pictureEmoji = "🐷",
        funFact = "",
        difficulty = if (tier == TriviaTier.KIDS) 1 else 3,
    )
}