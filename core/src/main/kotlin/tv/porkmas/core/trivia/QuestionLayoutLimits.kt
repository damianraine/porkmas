package tv.porkmas.core.trivia

import tv.porkmas.core.model.TriviaTier

/** Layout constraints for 960×540dp trivia play (1080p with overscan). */
object QuestionLayoutLimits {
    const val MAX_QUESTION_CHARS = 220
    const val MAX_OPTION_CHARS = 120
    const val MAX_OPTIONS_PER_QUESTION = 4

    data class WorstCase(
        val longestQuestionChars: Int,
        val longestOptionChars: Int,
        val longestQuestionTier: String,
        val longestOptionTier: String,
    )

    fun worstCase(bank: QuestionBank): WorstCase {
        var lq = 0
        var lqTier = ""
        var lo = 0
        var loTier = ""
        for (tier in TriviaTier.entries) {
            bank.questionsFor(tier).forEach { q ->
                if (q.question.length > lq) {
                    lq = q.question.length
                    lqTier = tier.name
                }
                q.options.forEach { opt ->
                    if (opt.length > lo) {
                        lo = opt.length
                        loTier = tier.name
                    }
                }
            }
        }
        return WorstCase(lq, lo, lqTier, loTier)
    }

    fun validateBank(bank: QuestionBank): List<String> {
        val w = worstCase(bank)
        val issues = mutableListOf<String>()
        if (w.longestQuestionChars > MAX_QUESTION_CHARS) {
            issues += "Longest question (${w.longestQuestionChars} in $w.longestQuestionTier) exceeds $MAX_QUESTION_CHARS"
        }
        if (w.longestOptionChars > MAX_OPTION_CHARS) {
            issues += "Longest option (${w.longestOptionChars} in $w.longestOptionTier) exceeds $MAX_OPTION_CHARS"
        }
        return issues
    }
}