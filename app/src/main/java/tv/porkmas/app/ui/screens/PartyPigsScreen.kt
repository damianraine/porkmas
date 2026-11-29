package tv.porkmas.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import tv.porkmas.app.data.SpotifyLauncher
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkInk
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.app.ui.TvKeys
import tv.porkmas.app.ui.components.drawPartyPig
import tv.porkmas.core.party.PartyPigsSim
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class PartyPhase { Setup, Running }

@Composable
fun PartyPigsScreen(onBack: () -> Unit) {
    var phase by remember { mutableStateOf(PartyPhase.Setup) }
    when (phase) {
        PartyPhase.Setup -> PartyPigsSetup(
            onStart = { phase = PartyPhase.Running },
            onBack = onBack,
        )
        PartyPhase.Running -> PartyPigsArena(onExit = onBack)
    }
}

@Composable
private fun PartyPigsSetup(onStart: () -> Unit, onBack: () -> Unit) {
    val focus = remember { FocusRequester() }
    val context = LocalContext.current
    RequestInitialFocus(focus)
    PorkmasScaffold(
        title = "Party Pigs",
        subtitle = "Ambient pig party for Spotify nights",
        compact = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BodyCopy("Start some music in Spotify first — Porkmas never pauses or controls Spotify.")
            PorkButton("Open Spotify") { SpotifyLauncher.openSpotify(context) }
            PorkButton(
                "Start the party!",
                Modifier.focusRequester(focus),
                selected = true,
            ) { onStart() }
            BodyCopy("Full-screen dancing pigs, snow, disco lights, and confetti — leave it running while you play.")
            PorkButton("Back", onClick = onBack)
        }
    }
}

@Composable
private fun PartyPigsArena(onExit: () -> Unit) {
    val sim = remember { PartyPigsSim(pigCount = 20, random = Random(42)) }
    var frame by remember { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var showOverlay by remember { mutableStateOf(false) }
    var overlayHideAt by remember { mutableLongStateOf(0L) }
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) { focus.requestFocus() }

    BackHandler(onBack = onExit)

    LaunchedEffect(paused) {
        var last = 0L
        while (isActive) {
            val now = withFrameNanos { it }
            if (last == 0L) {
                last = now
                continue
            }
            val dt = (now - last) / 1_000_000_000f
            last = now
            sim.tick(dt, paused = paused)
            frame++
        }
    }

    fun flashOverlay() {
        showOverlay = true
        overlayHideAt = System.currentTimeMillis() + 3_000L
    }

    LaunchedEffect(showOverlay, overlayHideAt) {
        if (!showOverlay) return@LaunchedEffect
        val wait = overlayHideAt - System.currentTimeMillis()
        if (wait > 0) delay(wait)
        if (System.currentTimeMillis() >= overlayHideAt) showOverlay = false
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(PorkInk)
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { event ->
                flashOverlay()
                if (event.type != KeyEventType.KeyUp) return@onKeyEvent true
                val native = event.nativeKeyEvent
                if (native.keyCode == android.view.KeyEvent.KEYCODE_BACK ||
                    event.key == Key.Back
                ) {
                    onExit()
                    return@onKeyEvent true
                }
                if (TvKeys.isActivateNativeKey(native.keyCode, native.action) ||
                    event.key == Key.DirectionCenter ||
                    event.key == Key.Enter
                ) {
                    paused = !paused
                    return@onKeyEvent true
                }
                true
            },
    ) {
        val beat = sim.beatPulse
        val disco = sim.discoSpin
        Canvas(Modifier.fillMaxSize()) {
            if (size.width > 1f) sim.resize(size.width, size.height)
            drawRect(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0D2818),
                        Color(0xFF1A0A12),
                        Color(0xFF0A1628),
                    ),
                ),
            )
            val colours = listOf(
                Color(0xFFFFEB3B),
                Color(0xFFE91E63),
                Color(0xFF00E5FF),
                Color(0xFF76FF03),
            )
            repeat(6) { i ->
                val angle = Math.toRadians((disco + i * 60).toDouble())
                val r = size.minDimension * (0.35f + 0.08f * beat)
                val cx = center.x + cos(angle).toFloat() * r * 0.65f
                val cy = center.y + sin(angle).toFloat() * r * 0.4f
                drawCircle(colours[i % colours.size].copy(alpha = 0.18f * beat), r * 0.35f, Offset(cx, cy))
            }
            repeat(PartyPigsSim.SNOW_COUNT) { i ->
                val x = sim.snowXNorm(i) * size.width
                val y = sim.snowOffsetY(i) * size.height
                drawCircle(Color.White.copy(0.85f), 4f + (i % 3), Offset(x, y))
            }
            val confettiColours = listOf(PorkGold, Color(0xFFFFB6C8), Color.White, Color(0xFF8B1A2B))
            repeat(PartyPigsSim.CONFETTI_COUNT) { i ->
                val x = sim.confettiXNorm(i) * size.width
                val y = sim.confettiY(i) * size.height
                drawCircle(confettiColours[i % confettiColours.size], 5f + (i % 4), Offset(x, y))
            }
            @Suppress("UNUSED_VARIABLE")
            val tick = frame
            for (pig in sim.pigs) {
                drawPartyPig(pig, beat)
            }
        }

        AnimatedVisibility(
            visible = showOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
        ) {
            Box(
                Modifier
                    .background(Color.Black.copy(0.72f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 28.dp, vertical = 16.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (paused) "Paused" else "Party rolling",
                        color = PorkGold,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Back = exit · OK = pause",
                        color = Color.White,
                        fontSize = 18.sp,
                    )
                }
            }
        }
    }
}