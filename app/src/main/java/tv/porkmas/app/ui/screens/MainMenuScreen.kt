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
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkRoute
import tv.porkmas.core.model.TriviaTier
import androidx.compose.runtime.LaunchedEffect

@Composable
fun MainMenuScreen(
    nowPlaying: String,
    onNavigate: (PorkRoute) -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    PorkmasScaffold(
        title = "🐷 Porkmas",
        subtitle = "The oinkiest family party on telly",
        nowPlaying = nowPlaying,
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            PorkButton("Kids Trivia", Modifier.width(360.dp).focusRequester(focus)) {
                onNavigate(PorkRoute.TriviaSetup(TriviaTier.KIDS))
            }
            PorkButton("Family Trivia", Modifier.width(360.dp)) {
                onNavigate(PorkRoute.TriviaSetup(TriviaTier.FAMILY))
            }
            PorkButton("Adults Trivia", Modifier.width(360.dp)) {
                onNavigate(PorkRoute.TriviaSetup(TriviaTier.ADULTS))
            }
            PorkButton("Piglet Playground", Modifier.width(360.dp)) {
                onNavigate(PorkRoute.PlaygroundMenu)
            }
            MenuRow(
                listOf(
                    "Jukebox" to { onNavigate(PorkRoute.Jukebox) },
                    "Settings" to { onNavigate(PorkRoute.Settings) },
                    "How to Play" to { onNavigate(PorkRoute.HowToPlay) },
                ),
            )
        }
    }
}