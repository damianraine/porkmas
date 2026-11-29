package tv.porkmas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkRoute
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.app.ui.tvBringIntoViewOnFocus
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
        subtitle = "D-pad · OK · Back",
        nowPlaying = nowPlaying,
        compact = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PorkButton(
                    "Kids Trivia",
                    Modifier
                        .weight(1f)
                        .focusRequester(focus)
                        .tvBringIntoViewOnFocus(),
                ) { onNavigate(PorkRoute.TriviaSetup(TriviaTier.KIDS)) }
                PorkButton("Family Trivia", Modifier.weight(1f).tvBringIntoViewOnFocus()) {
                    onNavigate(PorkRoute.TriviaSetup(TriviaTier.FAMILY))
                }
                PorkButton("Adults Trivia", Modifier.weight(1f).tvBringIntoViewOnFocus()) {
                    onNavigate(PorkRoute.TriviaSetup(TriviaTier.ADULTS))
                }
                PorkButton("Playground", Modifier.weight(1f).tvBringIntoViewOnFocus()) {
                    onNavigate(PorkRoute.PlaygroundMenu)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PorkButton("Musical Porktues", Modifier.weight(1f).tvBringIntoViewOnFocus()) {
                    onNavigate(PorkRoute.MusicalPorktues)
                }
                PorkButton("Jukebox", Modifier.weight(1f).tvBringIntoViewOnFocus()) {
                    onNavigate(PorkRoute.Jukebox)
                }
                PorkButton("Settings", Modifier.weight(1f).tvBringIntoViewOnFocus()) {
                    onNavigate(PorkRoute.Settings)
                }
                PorkButton("How to Play", Modifier.weight(1f).tvBringIntoViewOnFocus()) {
                    onNavigate(PorkRoute.HowToPlay)
                }
            }
        }
    }
}