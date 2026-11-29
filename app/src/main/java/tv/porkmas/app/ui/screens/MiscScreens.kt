package tv.porkmas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import tv.porkmas.app.data.SpotifyLauncher
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.RequestInitialFocus

@Composable
fun OpenSpotifyScreen(onBack: () -> Unit) {
    val focus = remember { FocusRequester() }
    val context = LocalContext.current
    RequestInitialFocus(focus)
    PorkmasScaffold(title = "Open Spotify", subtitle = "Party playlist lives in Spotify", compact = true) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BodyCopy(
                "Porkmas does not play background music — start a playlist or album in Spotify, " +
                    "then come back here for trivia and games. Spotify keeps playing underneath.",
            )
            BodyCopy("Start some music in Spotify first, then return to Porkmas.")
            PorkButton("Launch Spotify", Modifier.focusRequester(focus), selected = true) {
                SpotifyLauncher.openSpotify(context)
            }
            PorkButton("Back", onClick = onBack)
        }
    }
}

@Composable
fun SettingsScreen(
    versionLabel: String,
    updateStatus: String?,
    updating: Boolean,
    onUpdate: () -> Unit,
    onBack: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    RequestInitialFocus(focus)

    PorkmasScaffold(title = "Settings", subtitle = "Updates", compact = true) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BodyCopy(
                "Music: use Spotify on this TV. Porkmas only plays short sound effects during games " +
                    "and sends play/pause to Spotify for Musical Porktues.",
            )
            InfoChip("Installed: $versionLabel")
            PorkButton(
                if (updating) "Updating…" else "Update app",
                Modifier.focusRequester(focus),
                selected = true,
                enabled = !updating,
                onClick = onUpdate,
            )
            if (!updateStatus.isNullOrBlank()) {
                BodyCopy(updateStatus)
            }
            BodyCopy(
                "Updates download from the continuous GitHub release. On Amazon Fire TV: Settings → My Fire TV → " +
                    "Developer Options → Install unknown apps → allow Porkmas (ADB/App installs). " +
                    "Same flow on Fire OS 7 (API 28) and Fire OS 8+ (API 30).",
            )
            PorkButton("Back", onClick = onBack)
        }
    }
}

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    val focus = remember { FocusRequester() }
    RequestInitialFocus(focus)
    PorkmasScaffold(title = "How to Play", subtitle = "Remote tips", compact = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BodyCopy("• Start music in Spotify first — Porkmas never plays its own soundtrack.")
            BodyCopy("• Pick trivia, Piglet Playground, Party Pigs, or Musical Porktues from the barn menu.")
            BodyCopy("• Fire TV / Android TV remote: D-pad moves focus, OK / Select / centre activates, Back retreats.")
            BodyCopy("• Trivia: set teams, answer in turns, collect curly tails per category.")
            BodyCopy("• Musical Porktues: dance when music plays, freeze on OINK! Porkmas pauses Spotify on each freeze.")
            PorkButton("Got it!", Modifier.focusRequester(focus), onClick = onBack)
        }
    }
}

@Composable
fun PlaygroundMenuScreen(onPick: (String) -> Unit, onBack: () -> Unit) {
    val focus = remember { FocusRequester() }
    RequestInitialFocus(focus)
    val games = listOf(
        "musical_porktues" to "Musical Porktues",
        "muddy_puddle" to "Muddy Puddle Jump",
        "sausage_catch" to "Catch the Falling Sausages",
        "memory" to "Pig Memory Match",
        "hidden" to "Find the Hidden Piglet",
        "oink_says" to "Oink Says",
        "dress" to "Dress the Pig for Christmas",
        "truffle" to "Truffle Hunt",
    )
    PorkmasScaffold(title = "Piglet Playground", subtitle = "Mini-games", compact = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            games.forEachIndexed { idx, (id, name) ->
                PorkButton(
                    name,
                    Modifier.fillMaxWidth().then(if (idx == 0) Modifier.focusRequester(focus) else Modifier),
                ) { onPick(id) }
            }
            PorkButton("Back", onClick = onBack)
        }
    }
}