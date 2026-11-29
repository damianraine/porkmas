package tv.porkmas.core.porkcut

import tv.porkmas.core.model.RewardAnimation
import tv.porkmas.core.model.Team
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.trivia.TeamFactory
import tv.porkmas.core.trivia.TeamScoreLine
import kotlin.random.Random

data class CutRound(
    val cut: PorkCut,
    val options: List<String>,
    val correctIndex: Int,
    val teamIndex: Int,
)

class NameTheCutEngine(
    setup: TriviaSetup,
    val totalRounds: Int = setup.cutRounds ?: 10,
    private val random: Random = Random.Default,
) {
    val teams: List<Team> = TeamFactory.createTeams(setup.teamCount, setup.teamNames)
    private val cutQueue = PorkCut.entries.shuffled(random).toMutableList()
    private var extraPool = PorkCut.entries.shuffled(random)
    private var teamTurn = 0
    private var roundNumber = 0
    var finished: Boolean = false
        private set

    val activeTeam: Team get() = teams[teamTurn % teams.size]

    fun nextRound(): CutRound? {
        if (finished || roundNumber >= totalRounds) {
            finished = true
            return null
        }
        val cut = nextCut()
        val options = buildOptions(cut)
        val correctIndex = options.indexOf(cut.label)
        val round = CutRound(cut, options, correctIndex, teamTurn % teams.size)
        return round
    }

    fun recordAnswer(round: CutRound, correct: Boolean) {
        val team = teams[round.teamIndex]
        if (correct) {
            team.score += 1
            team.cutsCollected += round.cut.id
        }
        teamTurn++
        roundNumber++
        if (roundNumber >= totalRounds) finished = true
    }

    fun winners(): List<Team> {
        val max = teams.maxOf { it.score }
        return teams.filter { it.score == max }
    }

    fun pickReward(mooningAllowed: Boolean = true): RewardAnimation {
        val pool = buildList {
            add(RewardAnimation.JIG)
            add(RewardAnimation.DISCO)
            add(RewardAnimation.CONGA)
            add(RewardAnimation.WIGGLE)
            if (mooningAllowed) add(RewardAnimation.MOON)
        }
        return pool[random.nextInt(pool.size)]
    }

    private fun nextCut(): PorkCut {
        if (cutQueue.isEmpty()) {
            cutQueue.addAll(extraPool.shuffled(random))
        }
        return cutQueue.removeAt(0)
    }

    private fun buildOptions(correct: PorkCut): List<String> {
        val others = PorkCut.entries.filter { it != correct }.shuffled(random).take(3).map { it.label }
        return (others + correct.label).shuffled(random)
    }
}

object CutScoreboard {
    fun lines(engine: NameTheCutEngine): List<TeamScoreLine> {
        val goal = PorkCut.entries.size
        return engine.teams.map { team ->
            TeamScoreLine(
                teamId = team.id,
                name = team.name,
                colourArgb = team.colourArgb,
                score = team.score,
                tailsCollected = team.cutsCollected.size,
                tailGoal = goal,
            )
        }
    }
}