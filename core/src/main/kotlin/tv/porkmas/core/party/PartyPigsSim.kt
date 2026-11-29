package tv.porkmas.core.party

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class PigBehavior {
    DANCE,
    LEAPFROG,
    CONGA,
    EAT_SAUSAGE,
    EAT_PIG_IN_BLANKET,
    WIGGLE,
}

class PartyPig(
    var normX: Float,
    var normY: Float,
    var bodyColor: Long,
    var jumperColor: Long,
    var behavior: PigBehavior = PigBehavior.DANCE,
    var phase: Float = 0f,
    var scale: Float = 1f,
    var rotation: Float = 0f,
    var mooning: Boolean = false,
    var congaSlot: Int = 0,
)

class PartyPigsSim(
    val pigCount: Int = 20,
    private val random: Random = Random.Default,
) {
    val pigs: Array<PartyPig> = Array(pigCount) { i ->
        PartyPig(
            normX = random.nextFloat(),
            normY = random.nextFloat(),
            bodyColor = BODY_COLOURS[i % BODY_COLOURS.size],
            jumperColor = JUMPER_COLOURS[i % JUMPER_COLOURS.size],
            behavior = PigBehavior.entries[random.nextInt(PigBehavior.entries.size)],
            phase = random.nextFloat() * 6.28f,
            congaSlot = i % 8,
        )
    }

    private val snowX = FloatArray(SNOW_COUNT) { random.nextFloat() }
    private val snowSpeed = FloatArray(SNOW_COUNT) { 0.02f + random.nextFloat() * 0.04f }
    private val snowDrift = FloatArray(SNOW_COUNT) { random.nextFloat() * 6.28f }

    private val confettiX = FloatArray(CONFETTI_COUNT) { random.nextFloat() }
    private val confettiPhase = FloatArray(CONFETTI_COUNT) { random.nextFloat() * 6.28f }

    var width: Float = 1920f
        private set
    var height: Float = 1080f
        private set
    var timeSec: Float = 0f
        private set
    var beatPulse: Float = 1f
        private set
    var discoSpin: Float = 0f
        private set
    private var behaviorReseedAt: Float = 8f

    fun resize(w: Float, h: Float) {
        width = w.coerceAtLeast(1f)
        height = h.coerceAtLeast(1f)
    }

    fun tick(dt: Float, paused: Boolean = false) {
        if (paused) return
        val step = dt.coerceIn(0f, 0.05f)
        timeSec += step
        val beat = timeSec * 2.1f
        beatPulse = 0.88f + 0.12f * ((sin(beat * PI.toFloat() * 2f) + 1f) * 0.5f)
        discoSpin = timeSec * 42f

        for (i in pigs.indices) {
            val pig = pigs[i]
            pig.phase += step
            when (pig.behavior) {
                PigBehavior.DANCE -> {
                    pig.normX = (pig.normX + sin(pig.phase * 3.2f) * step * 0.08f).coerceIn(0.05f, 0.95f)
                    pig.normY = (pig.normY + cos(pig.phase * 2.7f) * step * 0.06f).coerceIn(0.1f, 0.9f)
                    pig.rotation = sin(pig.phase * 4f) * 14f
                    pig.scale = 0.9f + sin(pig.phase * 5f) * 0.1f * beatPulse
                    pig.mooning = false
                }
                PigBehavior.LEAPFROG -> {
                    val hop = sin(pig.phase * 6f)
                    var nx = pig.normX + step * 0.22f
                    while (nx > 1f) nx -= 1f
                    pig.normX = nx
                    pig.normY = 0.55f - kotlin.math.abs(hop) * 0.25f
                    pig.rotation = hop * 18f
                    pig.scale = 1f + kotlin.math.abs(hop) * 0.15f
                    pig.mooning = false
                }
                PigBehavior.CONGA -> {
                    val angle = timeSec * 0.55f + pig.congaSlot * 0.45f
                    val r = 0.28f + (pig.congaSlot % 3) * 0.03f
                    pig.normX = 0.5f + cos(angle) * r
                    pig.normY = 0.5f + sin(angle) * r * (height / width).coerceIn(0.5f, 0.9f)
                    pig.rotation = angle * 57.3f + 90f
                    pig.scale = 0.95f * beatPulse
                    pig.mooning = false
                }
                PigBehavior.EAT_SAUSAGE, PigBehavior.EAT_PIG_IN_BLANKET -> {
                    pig.normX = pig.normX.coerceIn(0.15f, 0.85f)
                    pig.normY = 0.72f + sin(pig.phase * 2.2f) * 0.02f
                    pig.rotation = sin(pig.phase) * 6f
                    pig.scale = 1f + sin(pig.phase * 3f) * 0.05f
                    pig.mooning = false
                }
                PigBehavior.WIGGLE -> {
                    pig.normX += sin(pig.phase * 2.5f) * step * 0.04f
                    pig.rotation = sin(pig.phase * 8f) * 22f
                    pig.scale = 1f
                    pig.mooning = sin(pig.phase * 3f) > 0.65f
                }
            }
        }

        for (i in snowX.indices) {
            snowDrift[i] += step * 0.3f
            // norm Y stored implicitly via time offset in draw
        }

        if (timeSec >= behaviorReseedAt) {
            behaviorReseedAt = timeSec + 6f + random.nextFloat() * 8f
            reseedSomeBehaviors()
        }
    }

    private fun reseedSomeBehaviors() {
        val changes = 6 + random.nextInt(8)
        repeat(changes) {
            val pig = pigs[random.nextInt(pigs.size)]
            pig.behavior = PigBehavior.entries[random.nextInt(PigBehavior.entries.size)]
            pig.phase = random.nextFloat() * 6.28f
            if (pig.behavior == PigBehavior.LEAPFROG) pig.normX = random.nextFloat() * 0.5f
            if (pig.behavior == PigBehavior.EAT_SAUSAGE || pig.behavior == PigBehavior.EAT_PIG_IN_BLANKET) {
                pig.normX = 0.2f + random.nextFloat() * 0.6f
            }
        }
    }

    fun snowOffsetY(index: Int): Float {
        val drift = sin(snowDrift[index] + timeSec * snowSpeed[index] * 40f) * 0.02f
        return ((timeSec * snowSpeed[index] + snowX[index]) % 1.1f + drift).coerceIn(0f, 1.1f)
    }

    fun snowXNorm(index: Int): Float = snowX[index] + sin(timeSec + index) * 0.01f

    fun confettiY(index: Int): Float =
        ((timeSec * 0.12f + confettiPhase[index]) % 1.15f)

    fun confettiXNorm(index: Int): Float = confettiX[index] + sin(timeSec * 2f + confettiPhase[index]) * 0.04f

    companion object {
        const val SNOW_COUNT = 28
        const val CONFETTI_COUNT = 22
        val BODY_COLOURS = longArrayOf(
            0xFFFFB6C8,
            0xFFFF9EC4,
            0xFFFFC8E0,
            0xFFF8A8C8,
        )
        val JUMPER_COLOURS = longArrayOf(
            0xFF1B5E20,
            0xFF0D47A1,
            0xFFB71C1C,
            0xFF4A148C,
            0xFFE65100,
        )
    }
}