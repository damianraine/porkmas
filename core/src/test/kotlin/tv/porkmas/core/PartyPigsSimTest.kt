package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.party.PartyPigsSim
import kotlin.random.Random

class PartyPigsSimTest {

    @Test
    fun longRun_keepsStablePigCountAndBoundedPositions() {
        val sim = PartyPigsSim(pigCount = 20, random = Random(7))
        sim.resize(1920f, 1080f)
        repeat(3600 * 2) {
            sim.tick(1f / 60f)
            for (pig in sim.pigs) {
                assertTrue(pig.normX in -0.1f..1.1f)
                assertTrue(pig.normY in -0.1f..1.1f)
            }
        }
        assertEquals(20, sim.pigs.size)
        assertTrue(sim.timeSec > 100f)
    }
}