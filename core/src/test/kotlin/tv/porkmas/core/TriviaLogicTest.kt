package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionType
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.trivia.QuestionBank
import tv.porkmas.core.trivia.QuestionSession
import tv.porkmas.core.trivia.QuestionValidator
import tv.porkmas.core.trivia.TeamFactory
import tv.porkmas.core.trivia.TriviaEngine
import tv.porkmas.core.trivia.TriviaScoreboard
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.random.Random

class TriviaLogicTest {

  @Test
    fun teamCountBounds() {
        assertEquals(2, TeamFactory.createTeams(1, emptyList()).size)
        assertEquals(6, TeamFactory.createTeams(9, emptyList()).size)
    }

    @Test
    fun scoringAndTurns() {
        val qs = sampleQuestions(20)
        val engine = TriviaEngine(
            TriviaSetup(TriviaTier.KIDS, 2, listOf("A", "B")),
            qs,
            Random(1),
        )
        val round = engine.nextRound()!!
        engine.recordAnswer(round, true)
        assertEquals(1, engine.teams[0].score)
        assertEquals(0, engine.teams[1].score)
        val displayed = TriviaScoreboard.lines(engine)
        assertEquals(1, displayed[0].score)
        assertEquals(0, displayed[1].score)
        assertEquals(1, displayed[0].tailsCollected)
    }

    @Test
    fun scoreboardShowsZeroBeforeFirstAnswer() {
        val qs = sampleQuestions(5)
        val engine = TriviaEngine(
            TriviaSetup(TriviaTier.KIDS, 2, listOf("Hamalot", "Crackling")),
            qs,
            Random(3),
        )
        engine.nextRound()
        val before = TriviaScoreboard.lines(engine)
        assertEquals(0, before[0].score)
        assertEquals(0, before[0].tailsCollected)
    }

    @Test
    fun noRepeatsWithinSession() {
        val qs = sampleQuestions(15)
        val session = QuestionSession(qs, Random(2))
        val seen = mutableSetOf<String>()
        repeat(15) {
            val q = session.nextForCategory(null)!!
            assertTrue(seen.add(q.id))
        }
        assertEquals(null, session.nextForCategory(null))
    }

    @Test
    fun questionBankFromRepoAssets() {
        val root = Paths.get(System.getProperty("user.dir")).parent ?: Paths.get(".")
        val kids = Files.readString(root.resolve("content/questions/kids.json"))
        val family = Files.readString(root.resolve("content/questions/family.json"))
        val adults = Files.readString(root.resolve("content/questions/adults.json"))
        val bank = QuestionBank.fromJsonStrings(kids, family, adults)
        assertTrue(bank.counts[TriviaTier.KIDS]!! >= QuestionValidator.MIN_PER_TIER)
        assertTrue(bank.counts[TriviaTier.FAMILY]!! >= QuestionValidator.MIN_PER_TIER)
        assertTrue(bank.counts[TriviaTier.ADULTS]!! >= QuestionValidator.MIN_PER_TIER)
        val issues = QuestionValidator.validateAll(kids, family, adults)
        assertTrue(issues.isEmpty(), issues.joinToString { it.message })
    }

    @Test
    fun guessNumberTolerance() {
        val q = Question(
            id = "n1",
            category = QuestionCategory.PIG_FACTS,
            type = QuestionType.GUESS_NUMBER,
            question = "How many toes?",
            options = emptyList(),
            correctIndex = 0,
            correctBool = true,
            correctNumber = 20,
            numberTolerance = 2,
            pictureEmoji = "🐷",
            funFact = "",
            difficulty = 1,
        )
        assertTrue(q.isCorrect(numberGuess = 19))
        assertFalse(q.isCorrect(numberGuess = 16))
    }

    private fun sampleQuestions(n: Int): List<Question> =
        (1..n).map { i ->
            Question(
                id = "q$i",
                category = QuestionCategory.entries[i % QuestionCategory.entries.size],
                type = QuestionType.MULTIPLE_CHOICE,
                question = "Question $i?",
                options = listOf("A", "B", "C"),
                correctIndex = 1,
                correctBool = true,
                correctNumber = 0,
                numberTolerance = 0,
                pictureEmoji = "🐷",
                funFact = "",
                difficulty = 1,
            )
        }
}