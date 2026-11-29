package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.porkcut.CutScoreboard
import tv.porkmas.core.porkcut.NameTheCutEngine
import kotlin.random.Random

class NameTheCutEngineTest {

    @Test
    fun correctAnswerUpdatesScoreAndDisplayedCuts() {
        val engine = NameTheCutEngine(
            TriviaSetup(TriviaTier.FAMILY, 2, listOf("A", "B"), cutRounds = 5),
            random = Random(4),
        )
        val round = engine.nextRound()!!
        engine.recordAnswer(round, true)
        assertEquals(1, engine.teams[0].score)
        assertEquals(1, engine.teams[0].cutsCollected.size)
        val lines = CutScoreboard.lines(engine)
        assertEquals(1, lines[0].score)
        assertEquals(1, lines[0].tailsCollected)
    }

    @Test
    fun optionsContainCorrectLabel() {
        val engine = NameTheCutEngine(
            TriviaSetup(TriviaTier.FAMILY, 2, listOf("A", "B")),
            random = Random(9),
        )
        val round = engine.nextRound()!!
        assertEquals(4, round.options.size)
        assertTrue(round.options.contains(round.cut.label))
    }
}