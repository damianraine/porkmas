package tv.porkmas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkRoute
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.core.model.TriviaTier

@Composable
fun MainMenuScreen(
    nowPlaying: String,
    onNavigate: (PorkRoute) -> Unit,
) {
    val focus = remember { FocusRequester() }
    RequestInitialFocus(focus)
    PorkmasScaffold(
        title = "🐷 Porkmas",
        subtitle = "The oinkiest family party on telly — grab the remote!",
        nowPlaying = nowPlaying,
        showMascot = true,
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BodyCopy("Pick trivia, playground games, jukebox karaoke, or settings. D-pad to move · OK to select · Back to retreat.")
            Spacer(Modifier.height(4.dp))
            PorkButton("Kids Trivia", Modifier.width(420.dp).focusRequester(focus)) {
                onNavigate(PorkRoute.TriviaSetup(TriviaTier.KIDS))
            }
            PorkButton("Family Trivia", Modifier.width(420.dp)) {
                onNavigate(PorkRoute.TriviaSetup(TriviaTier.FAMILY))
            }
            PorkButton("Adults Trivia", Modifier.width(420.dp)) {
                onNavigate(PorkRoute.TriviaSetup(TriviaTier.ADULTS))
            }
            PorkButton("🎮 Piglet Playground", Modifier.width(420.dp)) {
                onNavigate(PorkRoute.PlaygroundMenu)
            }
            PorkButton("💃 Musical Porktues", Modifier.width(420.dp)) {
                onNavigate(PorkRoute.MusicalPorktues)
            }
            MenuRow(
                listOf(
                    "🎵 Jukebox" to { onNavigate(PorkRoute.Jukebox) },
                    "⚙ Settings" to { onNavigate(PorkRoute.Settings) },
                    "❓ How to Play" to { onNavigate(PorkRoute.HowToPlay) },
                ),
            )
        }
    }
}