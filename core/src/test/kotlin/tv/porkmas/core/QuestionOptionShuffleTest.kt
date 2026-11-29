package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionType
import tv.porkmas.core.trivia.QuestionBank
import tv.porkmas.core.trivia.QuestionPlayShuffle
import tv.porkmas.core.trivia.QuestionSession
import tv.porkmas.core.model.TriviaTier
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.random.Random

class QuestionOptionShuffleTest {

    @Test
    fun shuffleMovesCorrectAnswerAcrossPositions() {
        val q = Question(
            id = "test-1",
            category = QuestionCategory.PIG_FACTS,
            type = QuestionType.MULTIPLE_CHOICE,
            question = "Test?",
            options = listOf("Right", "Wrong A", "Wrong B", "Wrong C"),
            correctIndex = 0,
            correctBool = true,
            correctNumber = 0,
            numberTolerance = 0,
            pictureEmoji = "🐷",
            funFact = "",
            difficulty = 2,
        )
        val buckets = IntArray(4)
        repeat(4_000) { i ->
            val shuffled = QuestionPlayShuffle.shuffleOptionsForPlay(q, Random(i))
            assertTrue(shuffled.isCorrect(choiceIndex = shuffled.correctIndex))
            assertEquals("Right", shuffled.options[shuffled.correctIndex])
            buckets[shuffled.correctIndex]++
        }
        buckets.forEach { count ->
            assertTrue(count > 700, "Expected spread across slots; counts=${buckets.joinToString()}")
        }
    }

    @Test
    fun sessionDoesNotAlwaysServeCorrectAtIndexZero() {
        val root = Paths.get(System.getProperty("user.dir")).parent ?: Paths.get(".")
        val family = Files.readString(root.resolve("content/questions/family.json"))
        val bank = QuestionBank.fromJsonStrings(
            kids = "[]",
            family = family,
            adults = "[]",
        )
        val pool = bank.questionsFor(TriviaTier.FAMILY)
        val session = QuestionSession(pool, Random(99))
        val seen = mutableSetOf<Int>()
        repeat(minOf(40, pool.size)) {
            val q = session.nextForCategory(null) ?: return@repeat
            if (q.type == QuestionType.MULTIPLE_CHOICE || q.type == QuestionType.PICTURE) {
                seen += q.correctIndex
            }
        }
        assertTrue(seen.size >= 2, "Expected more than one correctIndex after shuffle; saw $seen")
    }
}