package tv.porkmas.core.trivia

import tv.porkmas.core.model.Team

object TeamFactory {
    val sillyNames = listOf(
        "The Crackling Crew",
        "Hamalot",
        "Snout Force",
        "Trotters United",
        "The Bacon Battalion",
        "Curly Tail Collective",
        "The Hogwarts Hamsters",
        "Pork Rangers",
        "Merry Squealers",
        "The Rasher Rascals",
        "Truffle Troupe",
        "Oink Squad",
    )

    val teamColours = listOf(
        0xFFE91E63, // pink
        0xFF4CAF50, // green
        0xFF2196F3, // blue
        0xFFFF9800, // orange
        0xFF9C27B0, // purple
        0xFFFFEB3B, // yellow
    )

    fun createTeams(count: Int, names: List<String>): List<Team> {
        val n = count.coerceIn(2, 6)
        return (0 until n).map { i ->
            Team(
                id = i,
                name = names.getOrElse(i) { defaultName(i) },
                colourArgb = teamColours[i % teamColours.size],
            )
        }
    }

    fun defaultName(index: Int): String = sillyNames[index % sillyNames.size]

    fun suggestedNames(count: Int): List<String> =
        (0 until count).map { sillyNames[it % sillyNames.size] }
}