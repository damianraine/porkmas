package tv.porkmas.core.porktues

import kotlin.random.Random

enum class DanceGapPreset(val label: String, val minSec: Int, val maxSec: Int) {
    SHORT("Short", 12, 25),
    MEDIUM("Medium (default)", 20, 60),
    LONG("Long (few minutes)", 90, 180),
    ;

    fun randomDanceGapSec(random: Random = Random.Default): Int =
        random.nextInt(minSec, maxSec + 1)
}

enum class FreezePausePreset(val label: String, val minSec: Int, val maxSec: Int) {
    QUICK("Quick", 4, 6),
    STANDARD("Standard", 5, 10),
    LONG("Long", 8, 14),
    ;

    fun randomFreezeSec(random: Random = Random.Default): Int =
        random.nextInt(minSec, maxSec + 1)
}

enum class FreezePose(val label: String, val rotation: Float, val jumpY: Float, val showMoon: Boolean) {
    TROTTER_SALUTE("Trotter salute!", rotation = -28f, jumpY = 10f, showMoon = false),
    MUD_SPLASH("Mud splash freeze!", rotation = 22f, jumpY = -14f, showMoon = false),
    DISCO_DIP("Disco dip!", rotation = -12f, jumpY = 22f, showMoon = false),
    CURLY_STATUE("Curly statue!", rotation = 8f, jumpY = 0f, showMoon = true),
    SAUSAGE_BALANCE("Sausage balance!", rotation = 35f, jumpY = 6f, showMoon = false),
    MOON_POSE("Moon pose!", rotation = -18f, jumpY = 18f, showMoon = true),
    ;

    companion object {
        fun random(random: Random = Random.Default): FreezePose =
            entries[random.nextInt(entries.size)]
    }
}