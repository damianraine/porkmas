package tv.porkmas.core.trivia

import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionDto
import tv.porkmas.core.model.QuestionType

fun QuestionDto.toQuestion(): Question? {
    val cat = QuestionCategory.fromLabel(category) ?: QuestionCategory.PIG_FACTS
    val type = when (type.lowercase().replace("-", "_")) {
        "multiple_choice" -> QuestionType.MULTIPLE_CHOICE
        "true_false" -> QuestionType.TRUE_FALSE
        "guess_number" -> QuestionType.GUESS_NUMBER
        "picture" -> QuestionType.PICTURE
        else -> return null
    }
    if (question.isBlank()) return null
    when (type) {
        QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE -> {
            if (options.size < 2) return null
            if (correctIndex !in options.indices) return null
        }
        else -> Unit
    }
    return Question(
        id = id,
        category = cat,
        type = type,
        question = question,
        options = options,
        correctIndex = correctIndex,
        correctBool = correctBool,
        correctNumber = correctNumber,
        numberTolerance = numberTolerance.coerceAtLeast(0),
        pictureEmoji = pictureEmoji.ifBlank { "🐷" },
        funFact = funFact,
        difficulty = difficulty.coerceIn(1, 5),
    )
}