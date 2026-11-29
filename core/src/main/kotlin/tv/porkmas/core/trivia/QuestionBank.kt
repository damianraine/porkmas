package tv.porkmas.core.trivia

import kotlinx.serialization.builtins.ListSerializer
import tv.porkmas.core.json.PorkmasJson
import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionDto
import tv.porkmas.core.model.TriviaTier
import kotlin.random.Random

class QuestionBank(
    private val byTier: Map<TriviaTier, List<Question>>,
) {
    val counts: Map<TriviaTier, Int> = byTier.mapValues { it.value.size }

    fun questionsFor(tier: TriviaTier): List<Question> = byTier[tier].orEmpty()

    companion object {
        fun fromJsonStrings(
            kids: String,
            family: String,
            adults: String,
        ): QuestionBank {
            val k = parseTier(kids, TriviaTier.KIDS)
            val f = parseTier(family, TriviaTier.FAMILY)
            val a = parseTier(adults, TriviaTier.ADULTS)
            return QuestionBank(
                mapOf(
                    TriviaTier.KIDS to k,
                    TriviaTier.FAMILY to f,
                    TriviaTier.ADULTS to a,
                ),
            )
        }

        private fun parseTier(json: String, tier: TriviaTier): List<Question> {
            val dtos = PorkmasJson.decodeFromString(ListSerializer(QuestionDto.serializer()), json)
            return dtos.mapNotNull { it.toQuestion() }
        }
    }
}

class QuestionSession(
  private val pool: List<Question>,
  private val random: Random = Random.Default,
) {
    private val remaining = pool.shuffled(random).toMutableList()
    private val usedIds = mutableSetOf<String>()

    val remainingCount: Int get() = remaining.size

    fun nextForCategory(category: QuestionCategory?): Question? {
        if (remaining.isEmpty()) return null
        val idx = if (category != null) {
            remaining.indexOfFirst { it.category == category }.takeIf { it >= 0 } ?: 0
        } else {
            0
        }
        val q = remaining.removeAt(idx)
        usedIds += q.id
        return QuestionPlayShuffle.shuffleOptionsForPlay(q, random)
    }

    fun nextBonus(): Question? {
        if (remaining.isEmpty()) return null
        val idx = remaining.indices.maxByOrNull { remaining[it].points } ?: 0
        val q = remaining.removeAt(idx)
        usedIds += q.id
        return QuestionPlayShuffle.shuffleOptionsForPlay(q, random)
    }

    fun hasRepeat(id: String): Boolean = id in usedIds
}