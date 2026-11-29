package tv.porkmas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tv.porkmas.app.data.MusicController
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.core.music.LrcParser
import tv.porkmas.core.music.MusicSource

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
    val focus = remember { FocusRequester() }
    val porkmasTracks = music.isPorkmasSource()
    RequestInitialFocus(focus)

    PorkmasScaffold(
        title = "Porkmas Jukebox",
        subtitle = song?.parody_of?.takeIf { it.isNotBlank() } ?: "Karaoke",
        nowPlaying = song?.title.orEmpty(),
        compact = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!porkmasTracks) {
                BodyCopy(
                    "Spotify is selected in Settings — open Spotify for music, or switch to Porkmas songs.",
                )
            } else if (lyrics.isEmpty()) {
                BodyCopy("No timed lyrics yet — add an LRC next to your MP3 in the manifest.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lyrics.forEachIndexed { i, line ->
                        val highlight = i == active
                        Text(
                            line.text,
                            color = if (highlight) PorkGold else Color.White.copy(alpha = 0.82f),
                            fontSize = if (highlight) 32.sp else 24.sp,
                            fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 3.dp),
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton("Skip Track", Modifier.focusRequester(focus), onClick = onSkip)
                PorkButton("Back", onClick = onBack)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    volume: Float,
    muted: Boolean,
    musicSource: MusicSource,
    versionLabel: String,
    updateStatus: String?,
    updating: Boolean,
    onVolume: (Float) -> Unit,
    onMute: (Boolean) -> Unit,
    onMusicSource: () -> Unit,
    onUpdate: () -> Unit,
    onBack: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    RequestInitialFocus(focus)
    val volPct = (volume * 100).toInt().coerceIn(0, 100)

    PorkmasScaffold(title = "Settings", subtitle = "Volume & updates", compact = true) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PorkButton(
                "Music source: ${musicSource.label}",
                Modifier.focusRequester(focus),
                selected = musicSource == MusicSource.SPOTIFY,
            ) { onMusicSource() }
            if (musicSource == MusicSource.SPOTIFY) {
                BodyCopy(
                    "Spotify mode: Porkmas does not play its own songs. Musical Porktues sends play/pause to Spotify. " +
                        "Start music in the Spotify app first.",
                )
            } else {
                Text("Music volume: $volPct%", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PorkButton("Quieter") { onVolume((volume - 0.1f).coerceAtLeast(0f)) }
                    PorkButton("Louder") { onVolume((volume + 0.1f).coerceAtMost(1f)) }
                }
                PorkButton(if (muted) "Unmute Music" else "Mute Music") { onMute(!muted) }
            }
            InfoChip("Installed: $versionLabel")
            PorkButton(
                if (updating) "Updating…" else "Update app",
                selected = true,
                enabled = !updating,
                onClick = onUpdate,
            )
            if (!updateStatus.isNullOrBlank()) {
                BodyCopy(updateStatus)
            }
            BodyCopy(
                "Updates download from the continuous GitHub release. On Amazon Fire TV: Settings → My Fire TV → Developer Options → Install unknown apps → allow Porkmas (ADB/App installs). Same flow on Fire OS 7 (API 28) and Fire OS 8+ (API 30).",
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
            BodyCopy("• Pick trivia, Piglet Playground, or jukebox from the barn menu.")
            BodyCopy("• Fire TV / Android TV remote: D-pad moves focus, OK / Select / centre activates, Back retreats.")
            BodyCopy("• Trivia: set teams, answer in turns, collect curly tails per category.")
            BodyCopy("• Music keeps playing — jukebox shows timed lyrics when LRC files are present.")
            BodyCopy("• Musical Porktues: dance when the pig dances, freeze on OINK! Host can press Oink now.")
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