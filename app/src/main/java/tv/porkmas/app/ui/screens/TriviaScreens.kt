package tv.porkmas.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import tv.porkmas.app.data.TriviaAnswerSfx
import tv.porkmas.app.ui.components.AutoSizeText
import tv.porkmas.app.ui.components.ConfettiLayer
import tv.porkmas.app.ui.components.GameSurpriseHost
import tv.porkmas.app.ui.components.RewardPigOverlay
import tv.porkmas.app.ui.components.TriviaAnswerFxOverlay
import tv.porkmas.app.ui.components.TriviaAnswerMoment
import tv.porkmas.core.model.RewardAnimation
import androidx.compose.ui.platform.LocalContext
import tv.porkmas.core.model.GameRound
import tv.porkmas.core.model.QuestionCategory
import tv.porkmas.core.model.QuestionType

import kotlin.random.Random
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
    var answerFx by remember { mutableStateOf<TriviaAnswerMoment?>(null) }
    var lastAnswerOk by remember { mutableStateOf<Boolean?>(null) }
    var feedback by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(setup.timerSeconds ?: 0) }
    var scoreboardTick by remember { mutableIntStateOf(0) }
    var answerGeneration by remember { mutableIntStateOf(0) }
    var awaitingNextRound by remember { mutableStateOf(false) }
    var nextUpTeam by remember { mutableStateOf<String?>(null) }
    val kids = setup.tier == TriviaTier.KIDS
    val context = LocalContext.current
    val sfx = remember { TriviaAnswerSfx(context) }
    DisposableEffect(Unit) { onDispose { sfx.release() } }

    LaunchedEffect(engine) {
        round = engine.nextRound()
    }

    LaunchedEffect(answerGeneration) {
        if (answerGeneration == 0) return@LaunchedEffect
        delay(
            when (lastAnswerOk) {
                true -> 2_550L
                false -> 2_050L
                null -> if (kids) 1_600L else 1_200L
            },
        )
        round = engine.nextRound()
        awaitingNextRound = false
        nextUpTeam = null
        answerFx = null
        lastAnswerOk = null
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
        title = "${tierLabel(setup.tier)} · Curly Tail",
        subtitle = "",
        compact = true,
        scrollContent = false,
    ) {
        GameSurpriseHost(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
            if (r == null || engine.finished) {
                Text("Final squeal! Well played.", color = Color.White, fontSize = 24.sp)
                PorkButton("See Winners") { onFinish() }
                return@Column
            }
            val cat = engine.currentCategory()
            val metaLine = buildString {
                append("Round · ${cat?.label ?: "Bonus"}")
                if (setup.timerSeconds != null) append(" · Time ${secondsLeft}s")
            }
            val turnLabel = nextUpTeam?.let { "Next up: $it" }
                ?: "${engine.teams[r.teamIndex].name}'s turn!"
            CompactGameHeader(
                scoreLines = scoreLines,
                activeTeamIndex = r.teamIndex,
                turnLabel = turnLabel,
                metaLine = metaLine,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    Modifier
                        .weight(0.56f)
                        .fillMaxHeight(),
                ) {
                    val optionLabels = playOptionLabels(r)
                    val answersEnabled = !awaitingNextRound
                    ScrollableQuestionAndAnswers(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        focusSeed = r.question.id,
                        enabled = answersEnabled,
                        optionLabels = optionLabels,
                        onPick = { pickedIndex ->
                            val ok = isPlayAnswerCorrect(r, pickedIndex)
                            submitAnswer(engine, r, ok, kids, sfx, onScoreTick = { scoreboardTick++ }) { moment, msg, nextName ->
                                answerFx = moment
                                lastAnswerOk = ok
                                feedback = msg
                                nextUpTeam = nextName
                                awaitingNextRound = true
                                answerGeneration++
                            }
                        },
                        questionContent = {
                            AutoSizeText(
                                text = r.question.question,
                                maxLines = 3,
                                maxFontSize = 20.sp,
                                minFontSize = 14.sp,
                            )
                            if (r.question.type == QuestionType.PICTURE) {
                                Text(r.question.pictureEmoji, fontSize = 36.sp)
                            }
                        },
                        belowOptions = {
                            if (feedback.isNotEmpty()) {
                                Text(
                                    feedback,
                                    color = PorkGold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.tvBringIntoViewOnFocus(),
                                )
                            }
                        },
                    )
                    PorkButton("Quit", Modifier.tvBringIntoViewOnFocus(), onClick = onHome)
                }
                Box(Modifier.weight(0.44f).fillMaxHeight()) {
                    TeamGameRewardColumn(
                        showReward = null,
                        mascotTeam = engine.teams[r.teamIndex],
                        kidsMode = kids,
                    )
                }
            }
            }
            TriviaAnswerFxOverlay(answerFx)
            }
        }
    }
}

private fun playOptionLabels(round: GameRound): List<String> = when (round.question.type) {
    QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE -> round.question.options
    QuestionType.TRUE_FALSE -> listOf("True", "False")
    QuestionType.GUESS_NUMBER -> {
        val q = round.question
        listOf(
            q.correctNumber - q.numberTolerance,
            q.correctNumber,
            q.correctNumber + q.numberTolerance,
            q.correctNumber + q.numberTolerance * 2,
        ).distinct().sorted().map { it.toString() }
    }
}

private fun isPlayAnswerCorrect(round: GameRound, index: Int): Boolean = when (round.question.type) {
    QuestionType.MULTIPLE_CHOICE, QuestionType.PICTURE -> round.question.isCorrect(choiceIndex = index)
    QuestionType.TRUE_FALSE -> round.question.isCorrect(boolAnswer = index == 0)
    QuestionType.GUESS_NUMBER -> {
        val q = round.question
        val guesses = playOptionLabels(round).mapNotNull { it.toIntOrNull() }
        val guess = guesses.getOrNull(index) ?: return false
        q.isCorrect(numberGuess = guess)
    }
}

private fun submitAnswer(
    engine: TriviaEngine,
    round: GameRound,
    correct: Boolean,
    kids: Boolean,
    sfx: TriviaAnswerSfx,
    onScoreTick: () -> Unit,
    onResult: (TriviaAnswerMoment, String, String) -> Unit,
) {
    engine.recordAnswer(round, correct)
    onScoreTick()
    if (correct) sfx.playCorrect() else sfx.playIncorrect()
    val nextName = engine.activeTeam.name
    val teamName = engine.teams[round.teamIndex].name
    val moment = TriviaAnswerMoment(correct, teamName, Random.nextInt(3))
    if (correct) {
        val msg = if (kids) {
            "Brilliant! +${round.question.points} points."
        } else {
            "Correct! +${round.question.points} points."
        }
        onResult(moment, msg, nextName)
    } else {
        val msg = if (kids) {
            "Not quite — try the next one!"
        } else {
            "Wrong answer — next team's turn."
        }
        onResult(moment, msg, nextName)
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