package tv.porkmas.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Decorative margin peek pig — never focusable; sits in screen corners only. */
@Composable
fun BoxScope.GameWinkingPigsOverlay() {
    WinkingPigSurpriseLayer(
        Modifier
            .align(Alignment.Center)
            .fillMaxSize()
            .padding(6.dp)
            .focusProperties { canFocus = false },
    )
}

@Composable
fun GameSurpriseHost(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.fillMaxSize()) {
        content()
        GameWinkingPigsOverlay()
    }
}

enum class WinkAccessory { NONE, SANTA, SUNGLASSES, BOWTIE, PARTY_HAT, CROWN }

private enum class PeekEdge { BOTTOM_LEFT, BOTTOM_RIGHT, TOP_LEFT, TOP_RIGHT, LEFT, RIGHT }

private data class WinkMoment(
    val edge: PeekEdge,
    val accessory: WinkAccessory,
    val body: Color,
    val sizeRatio: Float,
    val cheekyBum: Boolean,
)

@Composable
private fun WinkingPigSurpriseLayer(modifier: Modifier = Modifier) {
    var moment by remember { mutableStateOf<WinkMoment?>(null) }
    val peek = remember { Animatable(1f) }
    val wink = remember { Animatable(0f) }
    val cheekyPhase = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(15_000, 40_000))
            val m = randomMoment()
            moment = m
            peek.snapTo(1f)
            wink.snapTo(0f)
            cheekyPhase.snapTo(0f)
            peek.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
            if (m.cheekyBum) {
                cheekyPhase.animateTo(1f, tween(1_650, easing = FastOutSlowInEasing))
                wink.snapTo(1f)
                delay(220)
                wink.snapTo(0.4f)
                delay(380)
            } else {
                wink.animateTo(1f, tween(120))
                delay(180)
                wink.animateTo(0.35f, tween(100))
                delay(900)
            }
            peek.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            moment = null
        }
    }

    val active = moment
    if (active != null) {
        Canvas(modifier) {
            val sizePx = size.minDimension * active.sizeRatio
            val centre = peekCentre(active.edge, peek.value, sizePx)
            if (active.cheekyBum) {
                drawCheekyBumPeek(
                    centre = centre,
                    sizePx = sizePx,
                    body = active.body,
                    phase = cheekyPhase.value,
                    winkAmount = wink.value,
                    accessory = active.accessory,
                )
            } else {
                drawPeekPig(
                    centre = centre,
                    sizePx = sizePx,
                    body = active.body,
                    winkAmount = wink.value,
                    accessory = active.accessory,
                )
            }
        }
    }
}

private fun randomMoment(): WinkMoment {
    val edges = PeekEdge.entries
    val accessories = WinkAccessory.entries
    val colours = listOf(
        Color(0xFFFFB6C8),
        Color(0xFFE8A0B4),
        Color(0xFFFFC9DA),
        Color(0xFFF5A8C0),
    )
    return WinkMoment(
        edge = edges.random(),
        accessory = accessories.random(),
        body = colours.random(),
        sizeRatio = Random.nextDouble(0.12, 0.18).toFloat(),
        cheekyBum = Random.nextInt(3) == 0,
    )
}

private fun DrawScope.peekCentre(edge: PeekEdge, peek: Float, sizePx: Float): Offset {
    val pad = sizePx * 0.15f
    val w = size.width
    val h = size.height
    val slide = sizePx * 0.85f * peek
    return when (edge) {
        PeekEdge.BOTTOM_LEFT -> Offset(pad + sizePx * 0.5f, h - pad - sizePx * 0.35f + slide)
        PeekEdge.BOTTOM_RIGHT -> Offset(w - pad - sizePx * 0.5f, h - pad - sizePx * 0.35f + slide)
        PeekEdge.TOP_LEFT -> Offset(pad + sizePx * 0.5f, pad + sizePx * 0.5f - slide)
        PeekEdge.TOP_RIGHT -> Offset(w - pad - sizePx * 0.5f, pad + sizePx * 0.5f - slide)
        PeekEdge.LEFT -> Offset(pad + sizePx * 0.25f - slide, h * 0.55f)
        PeekEdge.RIGHT -> Offset(w - pad - sizePx * 0.25f + slide, h * 0.55f)
    }
}

private fun DrawScope.drawCheekyBumPeek(
    centre: Offset,
    sizePx: Float,
    body: Color,
    phase: Float,
    winkAmount: Float,
    accessory: WinkAccessory,
) {
    val r = sizePx * 0.35f
    val turnBack = ((phase - 0.12f) / 0.28f).coerceIn(0f, 1f)
    val wagT = phase.coerceIn(0.3f, 0.72f)
    val wagAngle = if (wagT in 0.3f..0.72f) sin((phase - 0.3f) * 24f * PI.toFloat()) * 18f else 0f
    val pantsDrop = ((phase - 0.22f) / 0.22f).coerceIn(0f, 1f)
    val glance = ((phase - 0.68f) / 0.32f).coerceIn(0f, 1f)

    val bodyRotation = 180f * turnBack + 55f * glance
    rotate(bodyRotation, centre) {
        val c = centre
        drawCircle(body, r, c)
        drawCircle(body, r * 0.55f, c + Offset(-r * 0.95f, -r * 0.3f))
        drawCircle(body, r * 0.55f, c + Offset(r * 0.95f, -r * 0.3f))
        if (turnBack < 0.85f && glance < 0.4f) {
            val snoutC = c + Offset(0f, r * 0.25f)
            drawCircle(Color(0xFFE87A9A), r * 0.42f, snoutC)
        }
        if (turnBack > 0.55f && glance < 0.5f) {
            val moonC = c + Offset(0f, r * 0.85f)
            drawCircle(body, r * 0.38f, moonC)
            drawArc(
                Color(0xFFFFC0CB),
                startAngle = 200f + wagAngle,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = moonC + Offset(-r * 0.35f, -r * 0.28f),
                size = Size(r * 0.7f, r * 0.55f),
                style = Stroke(width = 3f),
            )
            val shortsTop = c + Offset(0f, r * 0.52f)
            val dropY = pantsDrop * r * 0.45f
            drawRect(
                Color(0xFF4A6FA5),
                shortsTop + Offset(-r * 0.55f, dropY),
                Size(r * 1.1f, r * 0.28f * (1f - pantsDrop * 0.85f)),
            )
            rotate(wagAngle, moonC) {
                drawArc(
                    Color(0xFFFFC0CB),
                    startAngle = 250f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = moonC + Offset(-r * 0.12f, r * 0.22f),
                    size = Size(r * 0.35f, r * 0.35f),
                    style = Stroke(width = 4f),
                )
            }
        }
    }

    if (glance > 0.35f) {
        val headCentre = centre + Offset(r * 0.55f, -r * 0.75f)
        rotate(-35f + 20f * glance, headCentre) {
            val hc = headCentre
            val hr = r * 0.55f
            drawCircle(body, hr, hc)
            drawCircle(body, hr * 0.45f, hc + Offset(-hr * 0.75f, -hr * 0.2f))
            drawCircle(body, hr * 0.45f, hc + Offset(hr * 0.5f, -hr * 0.22f))
            drawOpenOrWinkEye(hc + Offset(-hr * 0.3f, -hr * 0.1f), hr * 0.11f, winkAmount * 0.4f)
            drawOpenOrWinkEye(hc + Offset(hr * 0.12f, -hr * 0.12f), hr * 0.11f, winkAmount)
            if (winkAmount > 0.5f) drawSparkle(hc + Offset(hr * 0.35f, -hr * 0.28f), hr * 0.18f)
            val snoutC = hc + Offset(hr * 0.08f, hr * 0.18f)
            drawCircle(Color(0xFFE87A9A), hr * 0.34f, snoutC)
        }
    } else if (turnBack < 0.35f) {
        drawPeekPig(centre, sizePx, body, winkAmount * 0.6f, accessory)
    }

    if (turnBack > 0.5f && glance < 0.3f) {
        drawBowtie(centre + Offset(0f, -r * 0.15f), r * 0.2f)
    }
}

private fun DrawScope.drawPeekPig(
    centre: Offset,
    sizePx: Float,
    body: Color,
    winkAmount: Float,
    accessory: WinkAccessory,
) {
    val snout = Color(0xFFE87A9A)
    val r = sizePx * 0.35f
    drawCircle(body, r, centre)
    drawCircle(body, r * 0.55f, centre + Offset(-r * 0.95f, -r * 0.3f))
    drawCircle(body, r * 0.55f, centre + Offset(r * 0.95f, -r * 0.3f))
    val leftEye = centre + Offset(-r * 0.35f, -r * 0.15f)
    val rightEye = centre + Offset(r * 0.35f, -r * 0.15f)
    drawOpenOrWinkEye(leftEye, r * 0.12f, winkAmount * 0.35f)
    drawOpenOrWinkEye(rightEye, r * 0.12f, winkAmount)
    if (winkAmount > 0.55f) {
        drawSparkle(rightEye + Offset(r * 0.25f, -r * 0.2f), r * 0.14f)
    }
    val snoutC = centre + Offset(0f, r * 0.25f)
    drawCircle(snout, r * 0.42f, snoutC)
    drawCircle(Color(0xFFC45A7A), r * 0.08f, snoutC + Offset(-r * 0.15f, r * 0.02f))
    drawCircle(Color(0xFFC45A7A), r * 0.08f, snoutC + Offset(r * 0.15f, r * 0.02f))
    when (accessory) {
        WinkAccessory.SANTA -> drawSantaHat(centre, r)
        WinkAccessory.SUNGLASSES -> drawSunglasses(centre, r)
        WinkAccessory.BOWTIE -> drawBowtie(centre + Offset(0f, r * 0.55f), r * 0.35f)
        WinkAccessory.PARTY_HAT -> drawPartyHat(centre, r)
        WinkAccessory.CROWN -> drawCrown(centre + Offset(0f, -r * 1.05f), r * 0.55f)
        WinkAccessory.NONE -> Unit
    }
}

private fun DrawScope.drawOpenOrWinkEye(centre: Offset, radius: Float, wink: Float) {
    if (wink > 0.85f) {
        drawLine(
            Color(0xFF1E1E1E),
            start = centre + Offset(-radius, 0f),
            end = centre + Offset(radius, 0f),
            strokeWidth = radius * 0.55f,
        )
    } else {
        val openR = radius * (1f - wink * 0.65f)
        drawCircle(Color(0xFF1E1E1E), openR, centre)
    }
}

private fun DrawScope.drawSparkle(at: Offset, r: Float) {
    repeat(4) { i ->
        val ang = i * 90f + 45f
        rotate(ang, at) {
            drawLine(Color.White.copy(0.85f), at - Offset(0f, r), at + Offset(0f, r * 0.35f), strokeWidth = 2.5f)
        }
    }
    drawCircle(Color(0xFFFFE066), r * 0.18f, at)
}

private fun DrawScope.drawSantaHat(centre: Offset, r: Float) {
    val hatC = centre + Offset(0f, -r * 1.05f)
    drawCircle(Color.White, r * 0.2f, hatC + Offset(0f, -r * 0.55f))
    val path = Path().apply {
        moveTo(hatC.x - r * 0.75f, hatC.y + r * 0.15f)
        lineTo(hatC.x, hatC.y - r * 0.75f)
        lineTo(hatC.x + r * 0.75f, hatC.y + r * 0.15f)
        close()
    }
    drawPath(path, Color(0xFF8B1A2B))
    drawRect(Color.White, hatC + Offset(-r * 0.95f, r * 0.1f), Size(r * 1.9f, r * 0.2f))
}

private fun DrawScope.drawPartyHat(centre: Offset, r: Float) {
    val hatC = centre + Offset(0f, -r * 1.05f)
    val path = Path().apply {
        moveTo(hatC.x - r * 0.6f, hatC.y + r * 0.15f)
        lineTo(hatC.x, hatC.y - r * 0.9f)
        lineTo(hatC.x + r * 0.6f, hatC.y + r * 0.15f)
        close()
    }
    drawPath(path, Color(0xFF6C5CE7))
    drawCircle(Color(0xFFFFE066), r * 0.12f, hatC + Offset(0f, -r * 0.92f))
}

private fun DrawScope.drawSunglasses(centre: Offset, r: Float) {
    val y = centre.y - r * 0.12f
    drawCircle(Color.Black.copy(0.75f), r * 0.2f, Offset(centre.x - r * 0.35f, y))
    drawCircle(Color.Black.copy(0.75f), r * 0.2f, Offset(centre.x + r * 0.35f, y))
    drawLine(Color.Black, Offset(centre.x - r * 0.15f, y), Offset(centre.x + r * 0.15f, y), r * 0.06f)
}

private fun DrawScope.drawBowtie(at: Offset, w: Float) {
    drawCircle(Color(0xFF8B1A2B), w * 0.35f, at)
    val pathL = Path().apply {
        moveTo(at.x, at.y)
        lineTo(at.x - w, at.y - w * 0.5f)
        lineTo(at.x - w, at.y + w * 0.5f)
        close()
    }
    val pathR = Path().apply {
        moveTo(at.x, at.y)
        lineTo(at.x + w, at.y - w * 0.5f)
        lineTo(at.x + w, at.y + w * 0.5f)
        close()
    }
    drawPath(pathL, Color(0xFFC45A7A))
    drawPath(pathR, Color(0xFFC45A7A))
}

private fun DrawScope.drawCrown(at: Offset, w: Float) {
    val path = Path().apply {
        moveTo(at.x - w, at.y + w * 0.35f)
        lineTo(at.x - w * 0.6f, at.y - w * 0.4f)
        lineTo(at.x - w * 0.2f, at.y + w * 0.1f)
        lineTo(at.x, at.y - w * 0.55f)
        lineTo(at.x + w * 0.2f, at.y + w * 0.1f)
        lineTo(at.x + w * 0.6f, at.y - w * 0.4f)
        lineTo(at.x + w, at.y + w * 0.35f)
        close()
    }
    drawPath(path, Color(0xFFFFD700))
}