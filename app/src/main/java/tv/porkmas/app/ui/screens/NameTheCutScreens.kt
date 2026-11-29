package tv.porkmas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import tv.porkmas.app.data.TriviaAnswerSfx
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.app.ui.tvBringIntoViewOnFocus
import tv.porkmas.app.ui.components.ConfettiLayer
import tv.porkmas.app.ui.components.GameSurpriseHost
import tv.porkmas.app.ui.components.TriviaAnswerFxOverlay
import tv.porkmas.app.ui.components.TriviaAnswerMoment
import kotlin.random.Random
import tv.porkmas.app.ui.components.PorkCutDiagram
import tv.porkmas.app.ui.components.RewardPigOverlay
import tv.porkmas.core.model.RewardAnimation
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.porkcut.CutRound
import tv.porkmas.core.porkcut.CutScoreboard
import tv.porkmas.core.porkcut.NameTheCutEngine
import tv.porkmas.core.trivia.TeamFactory

@Composable
fun NameTheCutSetupScreen(
    onStart: (TriviaSetup) -> Unit,
    onBack: () -> Unit,
) {
    var teams by remember { mutableIntStateOf(3) }
    var names by remember { mutableStateOf(TeamFactory.suggestedNames(3)) }
    var rounds by remember { mutableIntStateOf(10) }
    LaunchedEffect(teams) {
        names = TeamFactory.suggestedNames(teams).take(teams)
    }
    val focus = remember { FocusRequester() }
    RequestInitialFocus(focus)
    PorkmasScaffold(title = "Name the Cut", subtitle = "Team butchery quiz", compact = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BodyCopy("Teams: $teams · Rounds: $rounds")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton("Fewer teams") { if (teams > 2) teams-- }
                PorkButton("More teams") { if (teams < 6) teams++ }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton("8 rounds") { rounds = 8 }
                PorkButton("10 rounds", selected = rounds == 10) { rounds = 10 }
                PorkButton("12 rounds") { rounds = 12 }
            }
            PorkButton("Shuffle names") { names = TeamFactory.suggestedNames(teams).shuffled().take(teams) }
            PorkButton(
                "Start butchery!",
                Modifier.focusRequester(focus),
                selected = true,
            ) {
                onStart(
                    TriviaSetup(
                        tier = TriviaTier.FAMILY,
                        teamCount = teams,
                        teamNames = names.take(teams),
                        timerSeconds = null,
                        pursuitMode = false,
                        cutRounds = rounds,
                    ),
                )
            }
            PorkButton("Back", onClick = onBack)
        }
    }
}

@Composable
fun NameTheCutPlayScreen(
    setup: TriviaSetup,
    engine: NameTheCutEngine,
    onFinish: () -> Unit,
    onHome: () -> Unit,
) {
    val context = LocalContext.current
    val sfx = remember { TriviaAnswerSfx(context) }
    DisposableEffect(Unit) { onDispose { sfx.release() } }

    var round by remember { mutableStateOf<CutRound?>(null) }
    var answerFx by remember { mutableStateOf<TriviaAnswerMoment?>(null) }
    var lastAnswerOk by remember { mutableStateOf<Boolean?>(null) }
    var feedback by remember { mutableStateOf("") }
    var scoreboardTick by remember { mutableIntStateOf(0) }
    var answerGeneration by remember { mutableIntStateOf(0) }
    var awaitingNextRound by remember { mutableStateOf(false) }
    var nextUpTeam by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(engine) { round = engine.nextRound() }

    LaunchedEffect(answerGeneration) {
        if (answerGeneration == 0) return@LaunchedEffect
        delay(when (lastAnswerOk) { true -> 2_550L; false -> 2_050L; else -> 1_800L })
        round = engine.nextRound()
        awaitingNextRound = false
        nextUpTeam = null
        answerFx = null
        lastAnswerOk = null
        feedback = ""
    }

    val r = round
    val scoreLines = remember(scoreboardTick, engine) { CutScoreboard.lines(engine) }

    PorkmasScaffold(
        title = "Name the Cut",
        subtitle = "",
        compact = true,
        scrollContent = false,
    ) {
        GameSurpriseHost(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
            if (r == null || engine.finished) {
                Text("No more chops — time to crown a winner!", color = Color.White, fontSize = 24.sp)
                PorkButton("See winners", onClick = onFinish)
                return@Column
            }
            val turnLabel = nextUpTeam?.let { "Next up: $it" }
                ?: "${engine.teams[r.teamIndex].name}'s turn!"
            CompactGameHeader(
                scoreLines = scoreLines,
                activeTeamIndex = r.teamIndex,
                turnLabel = turnLabel,
                metaLine = "Round · Pork cuts",
                progressLabel = "Cuts",
            )
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(0.56f).fillMaxHeight()) {
                    val enabled = !awaitingNextRound
                    ScrollableQuestionAndAnswers(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        focusSeed = "${r.cut.id}-${r.teamIndex}",
                        enabled = enabled,
                        optionLabels = r.options,
                        onPick = { idx ->
                            val ok = idx == r.correctIndex
                            engine.recordAnswer(r, ok)
                            scoreboardTick++
                            val nextName = engine.activeTeam.name
                            val teamName = engine.teams[r.teamIndex].name
                            answerFx = TriviaAnswerMoment(ok, teamName, Random.nextInt(3))
                            lastAnswerOk = ok
                            if (ok) {
                                sfx.playCorrect()
                                feedback = "Correct! That's ${r.cut.label}. ${r.cut.fact}"
                            } else {
                                sfx.playIncorrect()
                                feedback = "It was ${r.cut.label}. ${r.cut.fact}"
                            }
                            nextUpTeam = nextName
                            awaitingNextRound = true
                            answerGeneration++
                        },
                        questionContent = {
                            Text(
                                "Which cut is glowing?",
                                color = PorkGold,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            PorkCutDiagram(highlight = r.cut, modifier = Modifier.height(160.dp))
                        },
                        belowOptions = {
                            if (feedback.isNotEmpty()) {
                                Text(
                                    feedback,
                                    color = PorkGold,
                                    fontSize = 13.sp,
                                    maxLines = 3,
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
                        kidsMode = false,
                    )
                }
            }
            }
            TriviaAnswerFxOverlay(answerFx)
            }
        }
    }
}

@Composable
fun NameTheCutWinnerScreen(
    engine: NameTheCutEngine?,
    onHome: () -> Unit,
) {
    if (engine == null) {
        PorkmasScaffold(title = "Butcher's trophy") {
            PorkButton("Back", onClick = onHome)
        }
        return
    }
    PorkmasScaffold(title = "Butcher's trophy", compact = true) {
        Box {
            ConfettiLayer(true, Modifier.fillMaxWidth().height(280.dp))
            Column {
                engine.winners().forEach { w ->
                    Text("🏆 ${w.name} — ${w.score} points", color = PorkGold, fontSize = 28.sp)
                }
                RewardPigOverlay(RewardAnimation.CONGA, kidsMode = false)
                PorkButton("Back to menu", onClick = onHome)
            }
        }
    }
}