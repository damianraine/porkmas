package tv.porkmas.core.trivia

import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.Team

data class TeamScoreLine(
    val teamId: Int,
    val name: String,
    val colourArgb: Long,
    val score: Int,
    val tailsCollected: Int,
    val tailGoal: Int,
)

object TriviaScoreboard {
    fun lines(engine: TriviaEngine): List<TeamScoreLine> {
        val goal = QuestionCategory.entries.size
        return engine.teams.map { team ->
            TeamScoreLine(
                teamId = team.id,
                name = team.name,
                colourArgb = team.colourArgb,
                score = team.score,
                tailsCollected = team.curlyTails.size,
                tailGoal = goal,
            )
        }
    }

    fun lineForTeam(engine: TriviaEngine, teamIndex: Int): TeamScoreLine? {
        val team = engine.teams.getOrNull(teamIndex) ?: return null
        return lineForTeam(team)
    }

    fun lineForTeam(team: Team): TeamScoreLine = TeamScoreLine(
        teamId = team.id,
        name = team.name,
        colourArgb = team.colourArgb,
        score = team.score,
        tailsCollected = team.curlyTails.size,
        tailGoal = QuestionCategory.entries.size,
    )
}