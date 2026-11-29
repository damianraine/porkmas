package tv.porkmas.app

import android.app.Application
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import tv.porkmas.app.data.QuestionRepository
import tv.porkmas.app.data.SettingsStore
import tv.porkmas.app.data.SpotifyBridge
import tv.porkmas.app.ui.PorkNavigator
import tv.porkmas.app.ui.PorkRoute
import tv.porkmas.app.ui.PorkmasTheme
import tv.porkmas.app.ui.minigames.MiniGameHost
import tv.porkmas.app.ui.screens.HowToPlayScreen
import tv.porkmas.app.ui.screens.MainMenuScreen
import tv.porkmas.app.ui.screens.OpenSpotifyScreen
import tv.porkmas.app.ui.screens.PlaygroundMenuScreen
import tv.porkmas.app.ui.screens.SettingsScreen
import tv.porkmas.app.ui.screens.TriviaPlayScreen
import tv.porkmas.app.ui.screens.TriviaSetupScreen
import tv.porkmas.app.ui.screens.TriviaWinnerScreen
import tv.porkmas.app.ui.screens.MusicalPorktuesScreen
import tv.porkmas.app.ui.screens.PartyPigsScreen
import tv.porkmas.app.ui.screens.NameTheCutSetupScreen
import tv.porkmas.app.ui.screens.NameTheCutPlayScreen
import tv.porkmas.app.ui.screens.NameTheCutWinnerScreen
import tv.porkmas.core.porkcut.NameTheCutEngine
import tv.porkmas.app.ui.screens.UpdatePromptOverlay
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.trivia.TriviaEngine

class PorkmasApp : Application() {
    lateinit var spotify: SpotifyBridge
        private set
    lateinit var questions: QuestionRepository
        private set
    lateinit var settings: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        spotify = SpotifyBridge(this)
        questions = QuestionRepository(this)
        settings = SettingsStore(this)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        keepScreenAwake()
        val app = application as PorkmasApp
        setContent {
            PorkmasTheme {
                PorkmasRoot(app)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        keepScreenAwake()
    }

    override fun onStop() {
        allowScreenSleep()
        super.onStop()
    }

    private fun keepScreenAwake() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun allowScreenSleep() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}

@Composable
fun PorkmasRoot(app: PorkmasApp) {
    val navigator: PorkNavigator = viewModel()
    val session: TriviaSessionViewModel = viewModel()
    val updates: UpdateViewModel = viewModel()
    val cutSession: CutSessionViewModel = viewModel()
    val route = navigator.route

    BackHandler {
        if (!navigator.pop()) {
            // stay on menu
        }
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            val forward = stackDepth(route) >= stackDepth(initialState)
            val enter = slideInHorizontally(tween(340)) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(280))
            val exit = slideOutHorizontally(tween(280)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(220))
            enter togetherWith exit
        },
        label = "pork-route",
    ) { active ->
        when (active) {
            PorkRoute.MainMenu -> {
                LaunchedEffect(Unit) { updates.checkOnLaunch() }
                Box {
                    MainMenuScreen { navigator.push(it) }
                    updates.updatePrompt?.let { remote ->
                        UpdatePromptOverlay(
                            remote = remote,
                            status = updates.updateStatus,
                            updating = updates.updating,
                            onUpdate = { updates.runUpdate() },
                            onLater = { updates.dismissPrompt() },
                        )
                    }
                }
            }
            is PorkRoute.TriviaSetup -> TriviaSetupScreen(
                active.tier,
                onStart = { setup ->
                    session.setup = setup
                    session.engine = TriviaEngine(setup, app.questions.questions(setup.tier))
                    navigator.push(PorkRoute.TriviaPlay(active.tier))
                },
                onBack = { navigator.pop() },
            )
            is PorkRoute.TriviaPlay -> {
                val setup = session.setup ?: TriviaSetup(active.tier, 2, listOf("Team A", "Team B"))
                val engine = session.engine ?: TriviaEngine(setup, app.questions.questions(setup.tier)).also {
                    session.engine = it
                }
                TriviaPlayScreen(
                    setup = setup,
                    engine = engine,
                    onFinish = { navigator.push(PorkRoute.TriviaWinner(active.tier)) },
                    onHome = { navigator.goHome() },
                )
            }
            is PorkRoute.TriviaWinner -> {
                val setup = session.setup ?: TriviaSetup(active.tier, 2, listOf("Team A", "Team B"))
                TriviaWinnerScreen(
                    setup = setup,
                    engine = session.engine,
                    onHome = { navigator.goHome() },
                )
            }
            PorkRoute.PlaygroundMenu -> PlaygroundMenuScreen(
                onPick = { id ->
                    if (id == "musical_porktues") navigator.push(PorkRoute.MusicalPorktues)
                    else navigator.push(PorkRoute.MiniGame(id))
                },
                onBack = { navigator.pop() },
            )
            is PorkRoute.MiniGame -> MiniGameHost(active.id, onBack = { navigator.pop() })
            PorkRoute.OpenSpotify -> OpenSpotifyScreen(onBack = { navigator.pop() })
            PorkRoute.Settings -> SettingsScreen(
                versionLabel = updates.installedLabel,
                updateStatus = updates.updateStatus,
                updating = updates.updating,
                onUpdate = {
                    updates.dismissPrompt()
                    updates.runUpdate()
                },
                onBack = { navigator.pop() },
            )
            PorkRoute.HowToPlay -> HowToPlayScreen(onBack = { navigator.pop() })
            PorkRoute.MusicalPorktues -> MusicalPorktuesScreen(onBack = { navigator.pop() })
            PorkRoute.PartyPigs -> PartyPigsScreen(onBack = { navigator.pop() })
            PorkRoute.NameTheCutSetup -> NameTheCutSetupScreen(
                onStart = { setup ->
                    cutSession.setup = setup
                    cutSession.engine = NameTheCutEngine(setup)
                    navigator.push(PorkRoute.NameTheCutPlay)
                },
                onBack = { navigator.pop() },
            )
            PorkRoute.NameTheCutPlay -> {
                val setup = cutSession.setup ?: TriviaSetup(TriviaTier.FAMILY, 2, listOf("A", "B"), cutRounds = 10)
                val engine = cutSession.engine ?: NameTheCutEngine(setup).also { cutSession.engine = it }
                NameTheCutPlayScreen(
                    setup = setup,
                    engine = engine,
                    onFinish = { navigator.push(PorkRoute.NameTheCutWinner) },
                    onHome = { navigator.goHome() },
                )
            }
            PorkRoute.NameTheCutWinner -> NameTheCutWinnerScreen(
                engine = cutSession.engine,
                onHome = { navigator.goHome() },
            )
        }
    }
}

private fun stackDepth(route: PorkRoute): Int = when (route) {
    PorkRoute.MainMenu -> 0
    is PorkRoute.TriviaSetup -> 1
    is PorkRoute.TriviaPlay -> 2
    is PorkRoute.TriviaWinner -> 3
    PorkRoute.PlaygroundMenu -> 1
    is PorkRoute.MiniGame -> 2
    PorkRoute.OpenSpotify, PorkRoute.Settings, PorkRoute.HowToPlay, PorkRoute.MusicalPorktues, PorkRoute.PartyPigs,
    PorkRoute.NameTheCutSetup -> 1
    PorkRoute.NameTheCutPlay -> 2
    PorkRoute.NameTheCutWinner -> 3
}