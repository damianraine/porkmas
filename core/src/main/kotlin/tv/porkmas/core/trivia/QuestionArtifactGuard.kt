package tv.porkmas.core.trivia

/** Blocks known combinatorial / surreal-generator junk in question copy. */
object QuestionArtifactGuard {
    val bannedPhrases = listOf(
        "underpants",
        "bacon votes",
        "bacon vote",
        "leap ham",
        "parallel barn",
        "surreal swine fact",
        "surreal pork footnote",
        "stranger than fiction, yet true",
        "cosmic pig",
        "pigs insist math",
        "only on leap",
        "nine seconds flat",
        "pig detectives",
    )

    val fillerWatchlist = listOf(
        "weird but true:",
        "in a parallel",
        "squeal bulletin",
    )

    const val fillerRepeatThreshold = 3

    fun scanTierBodies(bodies: List<String>, tierLabel: String): List<String> {
        val issues = mutableListOf<String>()
        val fillerHits = mutableMapOf<String, Int>()
        fillerWatchlist.forEach { fillerHits[it] = 0 }
        bodies.forEachIndexed { index, blob ->
            val lower = blob.lowercase()
            bannedPhrases.forEach { phrase ->
                if (phrase in lower) {
                    issues += "$tierLabel#$index: banned phrase '$phrase'"
                }
            }
            fillerWatchlist.forEach { phrase ->
                if (phrase in lower) {
                    fillerHits[phrase] = (fillerHits[phrase] ?: 0) + 1
                }
            }
        }
        fillerHits.forEach { (phrase, count) ->
            if (count >= fillerRepeatThreshold) {
                issues += "$tierLabel: filler '$phrase' repeated $count times"
            }
        }
        return issues
    }
}