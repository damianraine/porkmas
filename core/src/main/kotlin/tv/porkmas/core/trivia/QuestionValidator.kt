package tv.porkmas.core.trivia

import tv.porkmas.core.json.PorkmasJson
import tv.porkmas.core.model.QuestionDto
import tv.porkmas.core.model.QuestionType
import tv.porkmas.core.model.TriviaTier
import kotlinx.serialization.builtins.ListSerializer

data class ValidationIssue(val tier: TriviaTier, val message: String)

object QuestionValidator {
    const val MIN_PER_TIER = 150

    fun validateTier(json: String, tier: TriviaTier): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        val dtos = try {
            PorkmasJson.decodeFromString(ListSerializer(QuestionDto.serializer()), json)
        } catch (e: Exception) {
            return listOf(ValidationIssue(tier, "Invalid JSON: ${e.message}"))
        }
        if (dtos.size < MIN_PER_TIER) {
            issues += ValidationIssue(tier, "Count ${dtos.size} < $MIN_PER_TIER")
        }
        val ids = mutableSetOf<String>()
        dtos.forEach { dto ->
            if (!ids.add(dto.id)) issues += ValidationIssue(tier, "Duplicate id ${dto.id}")
            if (dto.question.isBlank()) issues += ValidationIssue(tier, "Blank question ${dto.id}")
            val q = dto.toQuestion()
            if (q == null) issues += ValidationIssue(tier, "Unmappable question ${dto.id}")
            else when (q.type) {
                QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE -> {
                    if (q.options.size < 2) issues += ValidationIssue(tier, "Too few options ${dto.id}")
                    if (tier == TriviaTier.KIDS) {
                        if (q.options.size > 3) issues += ValidationIssue(tier, "Kids max 3 options ${dto.id}")
                        if (dto.difficulty != 1) issues += ValidationIssue(tier, "Kids difficulty must be 1 ${dto.id}")
                        if (dto.question.length > 72) issues += ValidationIssue(tier, "Kids question too long ${dto.id}")
                    }
                }
                QuestionType.GUESS_NUMBER ->
                    if (tier == TriviaTier.KIDS) issues += ValidationIssue(tier, "Kids cannot use guess_number ${dto.id}")
                else -> Unit
            }
        }
        return issues
    }

    fun validateAll(kids: String, family: String, adults: String): List<ValidationIssue> =
        validateTier(kids, TriviaTier.KIDS) +
            validateTier(family, TriviaTier.FAMILY) +
            validateTier(adults, TriviaTier.ADULTS)
}