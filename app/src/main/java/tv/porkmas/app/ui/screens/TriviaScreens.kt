package tv.porkmas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.app.ui.tvBringIntoViewOnFocus
import tv.porkmas.app.ui.components.ConfettiLayer
import tv.porkmas.app.ui.components.RewardPigOverlay
import tv.porkmas.core.model.GameRound
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionType
import tv.porkmas.core.model.RewardAnimation
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.trivia.TeamFactory
import tv.porkmas.core.trivia.TriviaEngine

@Composable
fun TriviaSetupScreen(
    tier: TriviaTier,
    onStart: (TriviaSetup) -> Unit,
    onBack: () -> Unit,
) {
    val isKids = tier == TriviaTier.KIDS
    var teams by remember { mutableIntStateOf(if (isKids) 2 else 3) }
    var names by remember { mutableStateOf(TeamFactory.suggestedNames(if (isKids) 2 else 3)) }
    var timerOn by remember { mutableStateOf(!isKids) }
    LaunchedEffect(teams) {
        names = names.take(teams) + TeamFactory.suggestedNames(teams).drop(names.size).take((teams - names.size).coerceAtLeast(0))
        if (names.size < teams) names = names + TeamFactory.suggestedNames(teams).take(teams - names.size)
    }
    val startFocus = remember { FocusRequester() }
    RequestInitialFocus(startFocus, delayMs = 150L)
    PorkmasScaffold(
        title = "${tierLabel(tier)} Trivia",
        subtitle = "Teams & timer",
        compact = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BodyCopy("Teams: $teams")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton("Fewer", Modifier.tvBringIntoViewOnFocus()) { if (teams > 2) teams-- }
                PorkButton("More", Modifier.tvBringIntoViewOnFocus()) { if (teams < 6) teams++ }
            }
            names.take(teams).forEachIndexed { i, name ->
                Text("Team ${i + 1}: $name", color = PorkGold, fontSize = 18.sp)
            }
            PorkButton("Shuffle Silly Names", Modifier.tvBringIntoViewOnFocus()) {
                names = TeamFactory.suggestedNames(teams).shuffled().take(teams)
            }
            if (isKids) {
                BodyCopy("No timer — take your time!")
            } else {
                PorkButton(
                    if (timerOn) "Timer: 20s ON" else "Timer: OFF",
                    Modifier.tvBringIntoViewOnFocus(),
                ) { timerOn = !timerOn }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton(
                    "Start Game!",
                    Modifier
                        .focusRequester(startFocus)
                        .tvBringIntoViewOnFocus(),
                    selected = true,
                ) {
                    onStart(
                        TriviaSetup(
                            tier = tier,
                            teamCount = teams,
                            teamNames = names.take(teams),
                            timerSeconds = if (timerOn) 20 else null,
                        ),
                    )
                }
                PorkButton("Back", Modifier.tvBringIntoViewOnFocus(), onClick = onBack)
            }
        }
    }
}

@Composable
fun TriviaPlayScreen(
    setup: TriviaSetup,
    engine: TriviaEngine,
    nowPlaying: String,
    onFinish: () -> Unit,
    onHome: () -> Unit,
) {
    var round by remember { mutableStateOf<GameRound?>(null) }
    var showReward by remember { mutableStateOf<RewardAnimation?>(null) }
    var feedback by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(setup.timerSeconds ?: 0) }
    val kids = setup.tier == TriviaTier.KIDS

    LaunchedEffect(engine) {
        round = engine.nextRound()
    }

    LaunchedEffect(round, setup.timerSeconds) {
        val t = setup.timerSeconds ?: return@LaunchedEffect
        secondsLeft = t
        while (secondsLeft > 0 && round != null) {
            delay(1000)
            secondsLeft--
        }
    }

    val r = round
    PorkmasScaffold(
        title = "Curly Tail Pursuit",
        subtitle = tierLabel(setup.tier),
        nowPlaying = nowPlaying,
        compact = true,
    ) {
        Column {
            ScoreRow(engine)
            Spacer(Modifier.height(12.dp))
            if (r == null || engine.finished) {
                Text("Final squeal! Well played.", color = Color.White, fontSize = 28.sp)
                PorkButton("See Winners") { onFinish() }
                return@Column
            }
            val cat = engine.currentCategory()
            Text(
                "Round — ${engine.activeTeam.name}${if (cat != null) " · ${cat.label}" else ""}",
                color = PorkGold,
                fontSize = 22.sp,
            )
            if (setup.timerSeconds != null) {
                Text("Time: $secondsLeft", color = Color.White)
            }
            Spacer(Modifier.height(8.dp))
            Text(r.question.question, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            if (r.question.type == QuestionType.PICTURE) {
                Text(r.question.pictureEmoji, fontSize = 72.sp)
            }
            Spacer(Modifier.height(12.dp))
            when (r.question.type) {
                QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE -> {
                    r.question.options.forEachIndexed { idx, opt ->
                        PorkButton(opt) {
                            val ok = r.question.isCorrect(choiceIndex = idx)
                            finishAnswer(engine, r, ok, kids) { anim, msg ->
                                showReward = anim
                                feedback = msg
                                round = engine.nextRound()
                            }
                        }
                    }
                }
                QuestionType.TRUE_FALSE -> {
                    PorkButton("True") {
                        val ok = r.question.isCorrect(boolAnswer = true)
                        finishAnswer(engine, r, ok, kids) { a, m ->
                            showReward = a; feedback = m; round = engine.nextRound()
                        }
                    }
                    PorkButton("False") {
                        val ok = r.question.isCorrect(boolAnswer = false)
                        finishAnswer(engine, r, ok, kids) { a, m ->
                            showReward = a; feedback = m; round = engine.nextRound()
                        }
                    }
                }
                QuestionType.GUESS_NUMBER -> {
                    val guesses = listOf(
                        r.question.correctNumber - r.question.numberTolerance,
                        r.question.correctNumber,
                        r.question.correctNumber + r.question.numberTolerance,
                        r.question.correctNumber + r.question.numberTolerance * 2,
                    ).distinct().sorted()
                    guesses.forEach { g ->
                        PorkButton("$g") {
                            val ok = r.question.isCorrect(numberGuess = g)
                            finishAnswer(engine, r, ok, kids) { a, m ->
                                showReward = a; feedback = m; round = engine.nextRound()
                            }
                        }
                    }
                }
            }
            if (feedback.isNotEmpty()) Text(feedback, color = PorkGold, fontSize = 20.sp)
            showReward?.let { RewardPigOverlay(it, kidsMode = kids) { showReward = null } }
            PorkButton("Quit to Menu", onClick = onHome)
        }
    }
}

private fun finishAnswer(
    engine: TriviaEngine,
    round: GameRound,
    correct: Boolean,
    kids: Boolean,
    onResult: (RewardAnimation, String) -> Unit,
) {
    engine.recordAnswer(round, correct)
    if (correct) {
        val anim = if (kids) RewardAnimation.JIG else engine.pickReward(mooningAllowed = true)
        val msg = if (kids) {
            "Brilliant oink! You're amazing! +${round.question.points}"
        } else {
            "OINK YES! +${round.question.points}"
        }
        onResult(anim, msg)
    } else {
        val msg = if (kids) {
            "Good try! You'll get the next one!"
        } else {
            "Splat! Wrong — mud on the snout."
        }
        onResult(RewardAnimation.WIGGLE, msg)
    }
}

@Composable
private fun ScoreRow(engine: TriviaEngine) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        engine.teams.forEach { team ->
            Column(
                Modifier
                    .weight(1f)
                    .background(Color(0xFF1E1E1E).copy(alpha = 0.6f))
                    .padding(8.dp),
            ) {
                Text(team.name, color = Color(team.colourArgb), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Score: ${team.score}", color = Color.White)
                Text("Tails: ${team.curlyTails.size}/${QuestionCategory.entries.size}", color = PorkGold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun TriviaWinnerScreen(
    setup: TriviaSetup,
    engine: TriviaEngine?,
    onHome: () -> Unit,
) {
    if (engine == null) {
        PorkmasScaffold(title = "Victory Trot!") {
            Text("No game data.", color = Color.White)
            PorkButton("Back to Menu", onClick = onHome)
        }
        return
    }
    val e = engine
    PorkmasScaffold(title = "Victory Trot!", subtitle = "Winners", compact = true) {
        Box {
            ConfettiLayer(true, Modifier.fillMaxWidth().height(300.dp))
            Column {
                e.winners().forEach { w ->
                    Text("🏆 ${w.name} — ${w.score} points", color = PorkGold, fontSize = 28.sp)
                }
                e.pursuitWinner()?.let {
                    Text("Most curly tails: ${it.name}", color = Color.White, fontSize = 22.sp)
                }
                RewardPigOverlay(RewardAnimation.CONGA, kidsMode = setup.tier == TriviaTier.KIDS)
                PorkButton("Back to Menu", onClick = onHome)
            }
        }
    }
}

fun tierLabel(tier: TriviaTier) = when (tier) {
    TriviaTier.KIDS -> "Kids"
    TriviaTier.FAMILY -> "Family"
    TriviaTier.ADULTS -> "Adults"
}