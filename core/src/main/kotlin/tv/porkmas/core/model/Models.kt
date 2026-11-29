package tv.porkmas.core.model

import kotlinx.serialization.Serializable

enum class TriviaTier { KIDS, FAMILY, ADULTS }

enum class QuestionType {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    GUESS_NUMBER,
    PICTURE,
}

enum class QuestionCategory(val label: String) {
    PIG_FACTS("Pig Facts"),
    PORK_FOOD("Pork Pies & Food"),
    FAMOUS_PIGS("Famous Pigs"),
    PIG_PUNS("Pig Puns"),
    CHRISTMAS_PIGS("Christmas Pigs"),
    DOWN_ON_FARM("Down on the Farm"),
    ;

    companion object {
        fun fromLabel(label: String): QuestionCategory? =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) }
    }
}

@Serializable
data class QuestionDto(
    val id: String,
    val category: String,
    val type: String,
    val question: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val correctBool: Boolean = true,
    val correctNumber: Int = 0,
    val numberTolerance: Int = 0,
    val pictureEmoji: String = "🐷",
    val funFact: String = "",
    val difficulty: Int = 1,
)

data class Question(
    val id: String,
    val category: QuestionCategory,
    val type: QuestionType,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val correctBool: Boolean,
    val correctNumber: Int,
    val numberTolerance: Int,
    val pictureEmoji: String,
    val funFact: String,
    val difficulty: Int,
) {
    fun isCorrect(
        choiceIndex: Int? = null,
        boolAnswer: Boolean? = null,
        numberGuess: Int? = null,
    ): Boolean = when (type) {
        QuestionType.MULTIPLE_CHOICE -> choiceIndex == correctIndex
        QuestionType.TRUE_FALSE -> boolAnswer == correctBool
        QuestionType.GUESS_NUMBER -> {
            val guess = numberGuess ?: return false
            kotlin.math.abs(guess - correctNumber) <= numberTolerance
        }
        QuestionType.PICTURE -> choiceIndex == correctIndex
    }

    val points: Int
        get() = when (type) {
            QuestionType.GUESS_NUMBER -> 2
            else -> 1
        }
}

data class Team(
    val id: Int,
    var name: String,
    val colourArgb: Long,
    var score: Int = 0,
    val curlyTails: MutableSet<QuestionCategory> = mutableSetOf(),
    val cutsCollected: MutableSet<String> = mutableSetOf(),
)

enum class RewardAnimation {
    JIG,
    DISCO,
    CONGA,
    MOON,
    WIGGLE,
}

data class TriviaSetup(
    val tier: TriviaTier,
    val teamCount: Int,
    val teamNames: List<String>,
    val timerSeconds: Int? = null,
    val pursuitMode: Boolean = true,
    val cutRounds: Int? = null,
)

data class GameRound(
    val question: Question,
    val teamIndex: Int,
    val isBonusRound: Boolean = false,
)