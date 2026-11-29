package tv.porkmas.core.trivia

import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionType
import kotlin.random.Random

/** Per-round option order so the correct answer is not fixed to slot A in the bank JSON. */
object QuestionPlayShuffle {
    fun shuffleOptionsForPlay(question: Question, random: Random): Question {
        if (question.type != QuestionType.MULTIPLE_CHOICE && question.type != QuestionType.PICTURE) {
            return question
        }
        if (question.options.size < 2) return question
        val correctText = question.options[question.correctIndex]
        val shuffled = question.options.shuffled(random)
        val newIndex = shuffled.indexOf(correctText)
        if (newIndex < 0) return question
        return question.copy(options = shuffled, correctIndex = newIndex)
    }
}