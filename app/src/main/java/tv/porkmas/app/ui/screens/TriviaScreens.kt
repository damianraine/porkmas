package tv.porkmas.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import tv.porkmas.app.ui.components.drawCartoonPig
import tv.porkmas.core.model.GameRound
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionType
import tv.porkmas.core.model.RewardAnimation
import tv.porkmas.core.model.Team
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.trivia.TeamFactory
import tv.porkmas.core.trivia.TriviaEngine
import tv.porkmas.core.trivia.TriviaScoreboard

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
    onFinish: () -> Unit,
    onHome: () -> Unit,
) {
    var round by remember { mutableStateOf<GameRound?>(null) }
    var showReward by remember { mutableStateOf<RewardAnimation?>(null) }
    var feedback by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(setup.timerSeconds ?: 0) }
    var scoreboardTick by remember { mutableIntStateOf(0) }
    var answerGeneration by remember { mutableIntStateOf(0) }
    var awaitingNextRound by remember { mutableStateOf(false) }
    var nextUpTeam by remember { mutableStateOf<String?>(null) }
    val kids = setup.tier == TriviaTier.KIDS

    LaunchedEffect(engine) {
        round = engine.nextRound()
    }

    LaunchedEffect(answerGeneration) {
        if (answerGeneration == 0) return@LaunchedEffect
        delay(if (kids) 1_600L else 1_200L)
        round = engine.nextRound()
        awaitingNextRound = false
        nextUpTeam = null
        showReward = null
        feedback = ""
    }

    LaunchedEffect(round, setup.timerSeconds) {
        val t = setup.timerSeconds ?: return@LaunchedEffect
        secondsLeft = t
        while (secondsLeft > 0 && round != null && !awaitingNextRound) {
            delay(1000)
            secondsLeft--
        }
    }

    val r = round
    val scoreLines = remember(scoreboardTick, engine) { TriviaScoreboard.lines(engine) }

    PorkmasScaffold(
        title = "Curly Tail Pursuit",
        subtitle = tierLabel(setup.tier),
        compact = true,
        scrollContent = false,
    ) {
        Column(Modifier.fillMaxSize()) {
            if (r != null) {
                val answering = engine.teams[r.teamIndex]
                if (nextUpTeam != null) {
                    NextUpBanner(nextUpTeam!!)
                } else {
                    TeamTurnBanner(answering)
                }
            }
            Spacer(Modifier.height(8.dp))
            ScoreRow(
                scoreLines = scoreLines,
                activeTeamIndex = r?.teamIndex,
            )
            Spacer(Modifier.height(10.dp))
            if (r == null || engine.finished) {
                Text("Final squeal! Well played.", color = Color.White, fontSize = 28.sp)
                PorkButton("See Winners") { onFinish() }
                return@Column
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val cat = engine.currentCategory()
                    Text(
                        "Round · ${if (cat != null) cat.label else "Bonus"}",
                        color = PorkGold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (setup.timerSeconds != null) {
                        Text("Time: $secondsLeft", color = Color.White, fontSize = 18.sp)
                    }
                    Text(
                        r.question.question,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 32.sp,
                        softWrap = true,
                    )
                    if (r.question.type == QuestionType.PICTURE) {
                        Text(r.question.pictureEmoji, fontSize = 64.sp)
                    }
                    val answersEnabled = !awaitingNextRound
                    when (r.question.type) {
                        QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE -> {
                            r.question.options.forEachIndexed { idx, opt ->
                                PorkButton(opt, enabled = answersEnabled) {
                                    val ok = r.question.isCorrect(choiceIndex = idx)
                                    submitAnswer(engine, r, ok, kids, onScoreTick = { scoreboardTick++ }) { anim, msg, nextName ->
                                        showReward = anim
                                        feedback = msg
                                        nextUpTeam = nextName
                                        awaitingNextRound = true
                                        answerGeneration++
                                    }
                                }
                            }
                        }
                        QuestionType.TRUE_FALSE -> {
                            PorkButton("True", enabled = answersEnabled) {
                                val ok = r.question.isCorrect(boolAnswer = true)
                                submitAnswer(engine, r, ok, kids, onScoreTick = { scoreboardTick++ }) { a, m, n ->
                                    showReward = a; feedback = m; nextUpTeam = n; awaitingNextRound = true; answerGeneration++
                                }
                            }
                            PorkButton("False", enabled = answersEnabled) {
                                val ok = r.question.isCorrect(boolAnswer = false)
                                submitAnswer(engine, r, ok, kids, onScoreTick = { scoreboardTick++ }) { a, m, n ->
                                    showReward = a; feedback = m; nextUpTeam = n; awaitingNextRound = true; answerGeneration++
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
                                PorkButton("$g", enabled = answersEnabled) {
                                    val ok = r.question.isCorrect(numberGuess = g)
                                    submitAnswer(engine, r, ok, kids, onScoreTick = { scoreboardTick++ }) { a, m, n ->
                                        showReward = a; feedback = m; nextUpTeam = n; awaitingNextRound = true; answerGeneration++
                                    }
                                }
                            }
                        }
                    }
                    if (feedback.isNotEmpty()) {
                        Text(feedback, color = PorkGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    PorkButton("Quit to Menu", onClick = onHome)
                }
                Box(
                    Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val anim = showReward
                    if (anim != null) {
                        RewardPigOverlay(
                            animation = anim,
                            kidsMode = kids,
                            sizeDp = 300.dp,
                            modifier = Modifier.fillMaxSize(),
                        ) { /* cleared when next round loads */ }
                    } else {
                        val mascot = engine.teams[r.teamIndex]
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TeamPigAvatar(mascot, size = 200.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Cheer for\n${mascot.name}!",
                                color = Color(mascot.colourArgb),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun submitAnswer(
    engine: TriviaEngine,
    round: GameRound,
    correct: Boolean,
    kids: Boolean,
    onScoreTick: () -> Unit,
    onResult: (RewardAnimation, String, String) -> Unit,
) {
    engine.recordAnswer(round, correct)
    onScoreTick()
    val nextName = engine.activeTeam.name
    if (correct) {
        val anim = if (kids) RewardAnimation.JIG else engine.pickReward(mooningAllowed = true)
        val msg = if (kids) {
            "Brilliant oink! You're amazing! +${round.question.points}"
        } else {
            "OINK YES! +${round.question.points}"
        }
        onResult(anim, msg, nextName)
    } else {
        val msg = if (kids) {
            "Good try! You'll get the next one!"
        } else {
            "Splat! Wrong — mud on the snout."
        }
        onResult(RewardAnimation.WIGGLE, msg, nextName)
    }
}

@Composable
private fun TeamTurnBanner(team: Team) {
    val colour = Color(team.colourArgb)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colour.copy(alpha = 0.32f))
            .border(3.dp, colour, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TeamPigAvatar(team, size = 56.dp)
        Text(
            "${team.name}'s turn!",
            color = Color.White,
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
private fun NextUpBanner(teamName: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PorkGold.copy(alpha = 0.25f))
            .border(2.dp, PorkGold, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Next up: $teamName",
            color = PorkGold,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun TeamPigAvatar(team: Team, size: androidx.compose.ui.unit.Dp) {
    Canvas(Modifier.width(size).height(size)) {
        drawCartoonPig(
            centre = center,
            sizePx = this.size.minDimension,
            body = Color(team.colourArgb).copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun ScoreRow(
    scoreLines: List<tv.porkmas.core.trivia.TeamScoreLine>,
    activeTeamIndex: Int?,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        scoreLines.forEachIndexed { index, line ->
            val isActive = index == activeTeamIndex
            val colour = Color(line.colourArgb)
            Column(
                Modifier
                    .weight(1f)
                    .graphicsLayer {
                        alpha = if (isActive) 1f else 0.48f
                        scaleX = if (isActive) 1.05f else 0.95f
                        scaleY = if (isActive) 1.05f else 0.95f
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isActive) colour.copy(0.38f) else Color(0xFF1E1E1E).copy(0.55f))
                    .border(
                        width = if (isActive) 3.dp else 1.dp,
                        color = if (isActive) colour else Color.White.copy(0.2f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    line.name,
                    color = colour,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isActive) 18.sp else 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("Score: ${line.score}", color = Color.White, fontSize = if (isActive) 20.sp else 16.sp)
                Text(
                    "Tails: ${line.tailsCollected}/${line.tailGoal}",
                    color = PorkGold,
                    fontSize = 14.sp,
                )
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