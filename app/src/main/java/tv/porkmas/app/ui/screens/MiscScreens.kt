package tv.porkmas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tv.porkmas.app.data.MusicController
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.core.music.LrcParser

@Composable
fun JukeboxScreen(
    music: MusicController,
    onSkip: () -> Unit,
    onBack: () -> Unit,
) {
    val trackIndex by music.trackIndex.collectAsStateWithLifecycle()
    val positionMs by music.positionMs.collectAsStateWithLifecycle()
    val lyrics by music.lyrics.collectAsStateWithLifecycle()
    val song = music.songs.getOrNull(trackIndex)
    val active = LrcParser.activeLineIndex(lyrics, positionMs)

    PorkmasScaffold(
        title = "Porkmas Jukebox",
        subtitle = song?.parody_of?.takeIf { it.isNotBlank() } ?: "Karaoke oinks — sing along!",
        nowPlaying = song?.title.orEmpty(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (lyrics.isEmpty()) {
                Text(
                    "No timed lyrics yet — add an LRC next to your MP3 in the manifest.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 20.sp,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lyrics.forEachIndexed { i, line ->
                        val highlight = i == active
                        Text(
                            line.text,
                            color = if (highlight) PorkGold else Color.White.copy(alpha = 0.75f),
                            fontSize = if (highlight) 28.sp else 22.sp,
                            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton("Skip Track", onClick = onSkip)
                PorkButton("Back", onClick = onBack)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    volume: Float,
    muted: Boolean,
    versionLabel: String,
    updateStatus: String?,
    updating: Boolean,
    onVolume: (Float) -> Unit,
    onMute: (Boolean) -> Unit,
    onUpdate: () -> Unit,
    onBack: () -> Unit,
) {
    PorkmasScaffold(title = "Settings", subtitle = "Tweak the trotters") {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Music volume", color = Color.White, fontSize = 22.sp)
            Slider(value = volume, onValueChange = onVolume)
            PorkButton(if (muted) "Unmute Music" else "Mute Music") { onMute(!muted) }
            Text("Installed: $versionLabel", color = PorkGold, fontSize = 20.sp)
            PorkButton(if (updating) "Updating…" else "Update app", selected = true, onClick = onUpdate)
            if (!updateStatus.isNullOrBlank()) {
                Text(updateStatus, color = Color.White, fontSize = 18.sp)
            }
            Text(
                "Updates download from the continuous GitHub release. If install is blocked, allow Porkmas to install unknown apps.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
            )
            PorkButton("Back", onClick = onBack)
        }
    }
}

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    PorkmasScaffold(title = "How to Play", subtitle = "Pass the remote, share the snorts") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("• Pick a trivia tier or Piglet Playground from the menu.", color = Color.White, fontSize = 20.sp)
            Text("• Use the D-pad: Up/Down/Left/Right to move, OK/Enter to select, Back to retreat.", color = Color.White, fontSize = 20.sp)
            Text("• Trivia: set teams, answer in turns, collect curly tails per category.", color = Color.White, fontSize = 20.sp)
            Text("• Music keeps playing — jukebox shows timed lyrics when LRC files are present.", color = Color.White, fontSize = 20.sp)
            PorkButton("Got it!", onClick = onBack)
        }
    }
}

@Composable
fun PlaygroundMenuScreen(onPick: (String) -> Unit, onBack: () -> Unit) {
    val games = listOf(
        "muddy_puddle" to "Muddy Puddle Jump",
        "sausage_catch" to "Catch the Falling Sausages",
        "memory" to "Pig Memory Match",
        "hidden" to "Find the Hidden Piglet",
        "oink_says" to "Oink Says",
        "dress" to "Dress the Pig for Christmas",
        "truffle" to "Truffle Hunt",
    )
    PorkmasScaffold(title = "Piglet Playground", subtitle = "Seven squealy mini-games") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            games.forEach { (id, name) ->
                PorkButton(name, Modifier.fillMaxWidth()) { onPick(id) }
            }
            PorkButton("Back", onClick = onBack)
        }
    }
}