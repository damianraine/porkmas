package tv.porkmas.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import tv.porkmas.app.MusicalPorktuesViewModel
import tv.porkmas.app.PorktuesPhase
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkInk
import tv.porkmas.app.ui.PorkPink
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.app.ui.TvKeys
import tv.porkmas.app.ui.components.FestiveFarmyard
import tv.porkmas.app.ui.components.drawCartoonPig
import tv.porkmas.app.data.SpotifyLauncher
import tv.porkmas.core.porktues.DanceGapPreset
import tv.porkmas.core.porktues.FreezePausePreset
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MusicalPorktuesScreen(
    onBack: () -> Unit,
    viewModel: MusicalPorktuesViewModel = viewModel(),
) {
    val phase = viewModel.phase
  BackHandler {
        viewModel.exitGame()
        onBack()
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.exitGame() }
    }

    when (phase) {
        PorktuesPhase.Setup -> PorktuesSetup(viewModel, onBack)
        else -> PorktuesArena(viewModel, onBack)
    }
}

@Composable
private fun PorktuesSetup(vm: MusicalPorktuesViewModel, onBack: () -> Unit) {
    val focus = remember { FocusRequester() }
    val context = LocalContext.current
    val spotifyMode = vm.usesSpotify
    RequestInitialFocus(focus)
    PorkmasScaffold(
        title = "Musical Porktues",
        subtitle = "Dance · freeze on OINK",
        compact = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BodyCopy("Like musical statues, but oinkier. When the music stops and you hear OINK!, everyone freezes.")
            BodyCopy("Dance gap: ${vm.gapPreset.label} (${vm.gapPreset.minSec}–${vm.gapPreset.maxSec}s between oinks)")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton("Gap: ${vm.gapPreset.label}") { vm.cycleGapPreset() }
                PorkButton("Freeze: ${vm.freezePreset.label}") { vm.cycleFreezePreset() }
            }
            if (spotifyMode) {
                BodyCopy(
                    "Start some music in Spotify first, then come back here and press Start. " +
                        "Porkmas will pause Spotify on each freeze and resume when dancing again.",
                )
                PorkButton("Open Spotify") { SpotifyLauncher.openSpotify(context) }
            } else {
                BodyCopy("OK during play = pause/resume music · Back = exit · Host can tap Oink now!")
            }
            PorkButton("Start the stomp!", Modifier.focusRequester(focus), selected = true) { vm.startGame() }
            PorkButton("Back", onClick = onBack)
        }
    }
}

@Composable
private fun PorktuesArena(vm: MusicalPorktuesViewModel, onBack: () -> Unit) {
    val phase = vm.phase
    val pose = vm.currentPose
    val infinite = rememberInfiniteTransition(label = "disco")
    val disco by infinite.animateFloat(
        0f,
        360f,
        infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "spin",
    )
    val bounce by infinite.animateFloat(
        -22f,
        22f,
        infiniteRepeatable(tween(480, easing = LinearEasing), RepeatMode.Reverse),
        label = "bounce",
    )
    val frozen = phase == PorktuesPhase.Frozen
    val hostPaused = phase == PorktuesPhase.HostPaused

    FestiveFarmyard(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyUp) return@onKeyEvent false
                    val native = event.nativeKeyEvent
                    when {
                        TvKeys.isActivateNativeKey(native.keyCode, native.action) ||
                            event.key == Key.DirectionCenter ||
                            event.key == Key.Enter -> {
                            vm.toggleHostPause()
                            true
                        }
                        else -> false
                    }
                }
                .focusable()
                .padding(36.dp),
        ) {
            DiscoFloor(Modifier.fillMaxSize(), disco)
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        when (phase) {
                            PorktuesPhase.Dancing -> "DANCE!"
                            PorktuesPhase.Frozen -> "STOP!"
                            PorktuesPhase.HostPaused -> "PAUSED"
                            PorktuesPhase.Setup -> ""
                        },
                        color = if (frozen) Color.White else PorkGold,
                        fontSize = if (frozen) 72.sp else 56.sp,
                        fontWeight = FontWeight.Black,
                    )
                    if (frozen) {
                        Text(
                            "Freeze like a pig!",
                            color = PorkPink,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(pose.label, color = Color.White, fontSize = 28.sp)
                    } else if (hostPaused) {
                        BodyCopy("Host paused — press OK to resume dancing.")
                    } else {
                        BodyCopy("Round ${vm.roundsPlayed + 1} · Gap: ${vm.gapPreset.minSec}–${vm.gapPreset.maxSec}s")
                    }
                }
                Canvas(Modifier.size(380.dp)) {
                    val rot = if (frozen) pose.rotation else disco * 0.35f + bounce * 0.15f
                    val jump = if (frozen) pose.jumpY else bounce
                    drawCartoonPig(
                        centre = center,
                        sizePx = size.minDimension,
                        rotation = rot,
                        jumpY = jump,
                        showMoon = frozen && pose.showMoon,
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    PorkButton("Oink now!") { vm.oinkNow() }
                    PorkButton(if (hostPaused) "Resume (OK)" else "Pause (OK)") { vm.toggleHostPause() }
                    PorkButton("Exit") {
                        vm.exitGame()
                        onBack()
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoFloor(modifier: Modifier = Modifier, spin: Float) {
    Canvas(
        modifier
            .fillMaxWidth()
            .height(420.dp)
            .background(PorkInk.copy(0.35f)),
    ) {
        val colours = listOf(PorkGold, PorkPink, Color.White, Color(0xFF7CFC00), Color(0xFF87CEFA))
        repeat(48) { i ->
            val angle = Math.toRadians((spin + i * 15).toDouble())
            val r = size.minDimension * 0.45f
            val cx = center.x + cos(angle).toFloat() * r * 0.7f
            val cy = center.y + sin(angle).toFloat() * r * 0.35f
            drawCircle(colours[i % colours.size].copy(0.55f), 14f + (i % 4) * 4f, Offset(cx, cy))
        }
        drawRect(
            Brush.radialGradient(
                colours.map { it.copy(0.25f) },
                center = center,
                radius = size.minDimension * 0.6f,
            ),
        )
    }
}