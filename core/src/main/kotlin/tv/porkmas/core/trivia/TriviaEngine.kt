package tv.porkmas.core.trivia

import tv.porkmas.core.model.GameRound
import tv.porkmas.core.model.Question
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.RewardAnimation
import tv.porkmas.core.model.Team
import tv.porkmas.core.model.TriviaSetup
import kotlin.random.Random

class TriviaEngine(
    setup: TriviaSetup,
    questions: List<Question>,
    private val random: Random = Random.Default,
) {
    val teams: List<Team> = TeamFactory.createTeams(setup.teamCount, setup.teamNames)
    private val session = QuestionSession(questions, random)
    private val pursuitMode = setup.pursuitMode
    private val categoryQueue = QuestionCategory.entries.shuffled(random).toMutableList()
    private var teamTurn = 0
    private var roundNumber = 0
    val totalRounds: Int = minOf(questions.size, 36)
    var finished: Boolean = false
        private set

    val activeTeam: Team get() = teams[teamTurn % teams.size]

    fun currentCategory(): QuestionCategory? =
        if (pursuitMode && categoryQueue.isNotEmpty()) categoryQueue[roundNumber % categoryQueue.size] else null

    fun nextRound(bonus: Boolean = false): GameRound? {
        if (finished || roundNumber >= totalRounds) {
            finished = true
            return null
        }
        val category = if (bonus) null else currentCategory()
        val question = if (bonus) session.nextBonus() else session.nextForCategory(category)
        if (question == null) {
            finished = true
            return null
        }
        return GameRound(question, teamTurn % teams.size, isBonusRound = bonus)
    }

    fun recordAnswer(round: GameRound, correct: Boolean) {
        val team = teams[round.teamIndex]
        if (correct) {
            team.score += round.question.points + if (round.isBonusRound) 2 else 0
            if (pursuitMode) team.curlyTails += round.question.category
        }
        teamTurn++
        roundNumber++
        if (roundNumber >= totalRounds || session.remainingCount == 0) {
            finished = true
        }
    }

    fun winners(): List<Team> {
        val max = teams.maxOf { it.score }
        return teams.filter { it.score == max }
    }

    fun pursuitWinner(): Team? {
        if (!pursuitMode) return null
        val all = QuestionCategory.entries.size
        return teams.filter { it.curlyTails.size >= all }.maxByOrNull { it.score }
            ?: teams.maxByOrNull { it.curlyTails.size }
    }

    fun pickReward(mooningAllowed: Boolean): RewardAnimation {
        val pool = buildList {
            add(RewardAnimation.JIG)
            add(RewardAnimation.DISCO)
            add(RewardAnimation.CONGA)
            add(RewardAnimation.WIGGLE)
            if (mooningAllowed) add(RewardAnimation.MOON)
        }
        return pool[random.nextInt(pool.size)]
    }

    fun wrongReward(): RewardAnimation = RewardAnimation.WIGGLE
}