package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.porktues.DanceGapPreset
import tv.porkmas.core.porktues.FreezePausePreset
import kotlin.random.Random

class MusicalPorktuesTimingTest {
    @Test
    fun danceGapsStayInPresetBounds() {
        val rng = Random(42)
        repeat(200) {
            DanceGapPreset.entries.forEach { preset ->
                val gap = preset.randomDanceGapSec(rng)
                assertTrue(gap in preset.minSec..preset.maxSec)
            }
        }
    }

    @Test
    fun freezePauseStaysInPresetBounds() {
        val rng = Random(7)
        repeat(100) {
            FreezePausePreset.entries.forEach { preset ->
                val s = preset.randomFreezeSec(rng)
                assertTrue(s in preset.minSec..preset.maxSec)
            }
        }
    }
}