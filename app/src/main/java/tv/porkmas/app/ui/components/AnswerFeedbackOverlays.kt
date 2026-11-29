package tv.porkmas.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkInk
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class TriviaAnswerMoment(
    val correct: Boolean,
    val teamName: String,
    val poseVariant: Int,
)

@Composable
fun TriviaAnswerFxOverlay(
    moment: TriviaAnswerMoment?,
    modifier: Modifier = Modifier,
) {
    val m = moment ?: return
    var progress by remember(m) { mutableFloatStateOf(0f) }
    val infinite = rememberInfiniteTransition(label = "fx")
    val tailWag by infinite.animateFloat(
        -22f,
        22f,
        infiniteRepeatable(tween(180), RepeatMode.Reverse),
        label = "wag",
    )
    val wobble by infinite.animateFloat(
        -6f,
        6f,
        infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "wob",
    )
    LaunchedEffect(m) {
        val anim = Animatable(0f)
        try {
            anim.snapTo(0f)
            progress = 0f
            anim.animateTo(
                1f,
                tween(if (m.correct) 2_500 else 2_000, easing = FastOutSlowInEasing),
            ) {
                progress = value
            }
            progress = 1f
        } catch (_: Exception) {
            progress = 1f
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .focusProperties { canFocus = false },
        contentAlignment = Alignment.Center,
    ) {
        if (m.correct) {
            CorrectCelebrationPanel(m, progress, tailWag)
        } else {
            SickPigPanel(progress, wobble)
        }
    }
}

@Composable
private fun CorrectCelebrationPanel(moment: TriviaAnswerMoment, progress: Float, tailWag: Float) {
    val fade = (1f - ((progress - 0.82f) / 0.18f).coerceIn(0f, 1f))
    Box(
        Modifier
            .fillMaxSize()
            .background(PorkInk.copy(0.55f * fade)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawFireworksBurst(progress, size.minDimension)
            drawConfettiBurst(progress)
        }
        Text(
            "${moment.teamName.uppercase()} · CORRECT!",
            color = PorkGold.copy(alpha = fade),
            fontSize = 42.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp),
        )
        Canvas(
            Modifier
                .fillMaxSize()
                .padding(vertical = 48.dp),
        ) {
            val scale = size.minDimension * 0.92f
            val c = Offset(size.width / 2f, size.height * 0.58f)
            drawDetailedHamCelebration(
                centre = c,
                sizePx = scale,
                pose = moment.poseVariant % 3,
                tailWagDeg = tailWag,
                alpha = fade,
            )
        }
    }
}

@Composable
private fun SickPigPanel(progress: Float, wobble: Float) {
    val fade = (1f - ((progress - 0.78f) / 0.22f).coerceIn(0f, 1f))
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.62f * fade)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "BLEURGH!",
            color = Color(0xFFAAFF88).copy(alpha = fade),
            fontSize = 56.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 28.dp),
        )
        Canvas(Modifier.fillMaxSize()) {
            if (size.minDimension < 1f) return@Canvas
            try {
                drawSickPigScene(
                    centre = Offset(size.width / 2f, size.height * 0.52f),
                    sizePx = size.minDimension * 0.55f,
                    wobble = wobble,
                    erupt = (progress * 2.5f).coerceIn(0f, 1.2f),
                    alpha = fade.coerceIn(0f, 1f),
                )
            } catch (_: Exception) {
                // Decorative only — never take down gameplay.
            }
        }
    }
}

private fun DrawScope.drawFireworksBurst(progress: Float, dim: Float) {
    val burst = (progress * 3f).coerceIn(0f, 1f)
    val colours = listOf(Color(0xFFFFD700), Color(0xFFFF6B9D), Color.White, Color(0xFF7CFC00))
    repeat(28) { i ->
        val ang = i * (360f / 28f) + progress * 120f
        val len = dim * 0.22f * burst
        val cx = size.width * (0.2f + (i % 5) * 0.15f)
        val cy = size.height * (0.15f + (i % 4) * 0.12f)
        val rad = Math.toRadians(ang.toDouble())
        val ex = cx + cos(rad).toFloat() * len
        val ey = cy + sin(rad).toFloat() * len
        drawLine(colours[i % colours.size].copy(0.8f), Offset(cx, cy), Offset(ex, ey), strokeWidth = 5f)
        drawCircle(colours[i % colours.size], 8f + (i % 3) * 4f, Offset(ex, ey))
    }
}

private fun DrawScope.drawConfettiBurst(progress: Float) {
    val t = progress
    val colours = listOf(Color(0xFFF5C542), Color(0xFFFFB6C8), Color.White, Color(0xFF8B1A2B))
    repeat(55) { i ->
        val x = (sin(i * 1.9 + t * 8) * 0.48 + 0.5) * size.width
        val y = ((i * 41 + t * size.height * 1.8) % (size.height * 1.1f))
        drawCircle(colours[i % colours.size].copy(0.9f), 5f + i % 4, Offset(x.toFloat(), y.toFloat()))
    }
}

private fun DrawScope.drawDetailedHamCelebration(
    centre: Offset,
    sizePx: Float,
    pose: Int,
    tailWagDeg: Float,
    alpha: Float,
) {
    val body = Color(0xFFFF9FBE).copy(alpha)
    val shadow = Color(0xFFE36B92).copy(alpha * 0.75f)
    val highlight = Color.White.copy(alpha * 0.45f)
    val r = sizePx * 0.22f
    val lean = when (pose) {
        1 -> 12f
        2 -> -8f
        else -> 0f
    }
    rotate(lean, centre) {
        val torso = centre + Offset(0f, -r * 0.35f)
        drawCircle(body, r * 1.15f, torso)
        drawCircle(highlight, r * 0.35f, torso + Offset(-r * 0.35f, -r * 0.4f))
        drawCircle(body, r * 0.5f, centre + Offset(-r * 1.05f, r * 0.15f))
        drawCircle(body, r * 0.5f, centre + Offset(r * 1.05f, r * 0.15f))
        drawHamCheeks(centre, r, body, shadow, highlight)
        val ankleY = centre.y + r * 1.45f
        drawShortsDropped(centre, r, ankleY, alpha)
        drawTrotters(centre + Offset(-r * 0.55f, r * 1.05f), r * 0.28f, alpha)
        drawTrotters(centre + Offset(r * 0.55f, r * 1.05f), r * 0.28f, alpha)
        val tailBase = centre + Offset(0f, r * 1.05f)
        rotate(tailWagDeg, tailBase) {
            drawArc(
                Color(0xFFFFC0CB).copy(alpha),
                startAngle = 240f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = tailBase + Offset(-r * 0.35f, -r * 0.1f),
                size = Size(r * 0.95f, r * 0.85f),
                style = Stroke(width = r * 0.14f),
            )
        }
        if (pose != 2) {
            drawSparkleLabel(centre + Offset(r * 0.95f, -r * 1.1f), r * 0.35f, alpha)
        }
    }
}

private fun DrawScope.drawHamCheeks(centre: Offset, r: Float, body: Color, shadow: Color, highlight: Color) {
    val cheekC = centre + Offset(0f, r * 0.55f)
    drawCircle(body, r * 0.95f, cheekC)
    drawCircle(shadow, r * 0.72f, cheekC + Offset(0f, r * 0.08f))
    drawCircle(body.copy(0.95f), r * 0.62f, cheekC + Offset(-r * 0.12f, -r * 0.05f))
    drawCircle(highlight, r * 0.22f, cheekC + Offset(-r * 0.35f, -r * 0.25f))
    drawCircle(highlight, r * 0.15f, cheekC + Offset(r * 0.2f, -r * 0.18f))
}

private fun DrawScope.drawShortsDropped(centre: Offset, r: Float, ankleY: Float, alpha: Float) {
    val shortColour = Color(0xFF3D5A80).copy(alpha)
    val wrinkle = Color(0xFF5C7AB0).copy(alpha)
    drawRect(shortColour, Offset(centre.x - r * 0.7f, ankleY - r * 0.12f), Size(r * 1.4f, r * 0.22f))
    drawLine(wrinkle, Offset(centre.x - r * 0.5f, ankleY), Offset(centre.x + r * 0.5f, ankleY), strokeWidth = 3f)
    drawRect(shortColour.copy(0.7f), Offset(centre.x - r * 0.55f, centre.y + r * 0.45f), Size(r * 0.35f, (ankleY - centre.y - r * 0.45f).coerceAtLeast(r * 0.3f)))
    drawRect(shortColour.copy(0.7f), Offset(centre.x + r * 0.2f, centre.y + r * 0.48f), Size(r * 0.35f, (ankleY - centre.y - r * 0.48f).coerceAtLeast(r * 0.28f)))
}

private fun DrawScope.drawTrotters(at: Offset, r: Float, alpha: Float) {
    drawCircle(Color(0xFFFFB6C8).copy(alpha), r, at)
    drawCircle(Color(0xFFE87A9A).copy(alpha * 0.8f), r * 0.55f, at + Offset(0f, r * 0.15f))
    repeat(3) { i ->
        val x = at.x + (i - 1) * r * 0.35f
        drawCircle(Color(0xFFC45A7A).copy(alpha), r * 0.18f, Offset(x, at.y + r * 0.35f))
    }
}

private fun DrawScope.drawSparkleLabel(at: Offset, r: Float, alpha: Float) {
    repeat(4) { i ->
        rotate(i * 90f + 20f, at) {
            drawLine(Color.White.copy(0.9f * alpha), at - Offset(0f, r), at + Offset(0f, r * 0.4f), 4f)
        }
    }
    drawCircle(Color(0xFFFFE066).copy(alpha), r * 0.2f, at)
}

private fun DrawScope.drawSickPigScene(
    centre: Offset,
    sizePx: Float,
    wobble: Float,
    erupt: Float,
    alpha: Float,
) {
    if (sizePx < 1f || !sizePx.isFinite() || !alpha.isFinite()) return
    val body = Color(0xFF7EE8A0).copy(alpha)
    val snout = Color(0xFF5BCB82).copy(alpha)
    val r = sizePx * 0.35f
    val c = centre + Offset(wobble * 2.5f, 0f)
    drawCircle(body, r, c)
    drawCircle(body, r * 0.55f, c + Offset(-r * 0.95f, -r * 0.3f))
    drawCircle(body, r * 0.55f, c + Offset(r * 0.95f, -r * 0.3f))
    val eyeL = c + Offset(-r * 0.35f, -r * 0.12f)
    val eyeR = c + Offset(r * 0.35f, -r * 0.12f)
    drawWobblyEye(eyeL, r * 0.14f, wobble, alpha)
    drawWobblyEye(eyeR, r * 0.14f, -wobble, alpha)
    val snoutC = c + Offset(0f, r * 0.22f)
    drawCircle(snout, r * 0.45f, snoutC)
    drawCircle(Color(0xFF3FA066).copy(alpha), r * 0.1f, snoutC + Offset(-r * 0.15f, r * 0.05f))
    drawCircle(Color(0xFF3FA066).copy(alpha), r * 0.1f, snoutC + Offset(r * 0.15f, r * 0.05f))
    val mouth = c + Offset(0f, r * 0.42f)
    drawArc(Color(0xFF2D7A4F).copy(alpha), 10f, 160f, false, mouth + Offset(-r * 0.35f, 0f), Size(r * 0.7f, r * 0.35f), style = Stroke(5f))
    drawVomitSplash(mouth + Offset(0f, r * 0.25f), r * erupt, alpha)
}

private fun DrawScope.drawWobblyEye(centre: Offset, radius: Float, drift: Float, alpha: Float) {
    drawCircle(Color.White.copy(alpha), radius * 1.1f, centre + Offset(drift, drift * 0.3f))
    drawCircle(Color(0xFF1E1E1E).copy(alpha), radius * 0.55f, centre + Offset(drift * 0.6f, 0f))
    drawLine(
        Color(0xFF1E1E1E).copy(alpha),
        centre + Offset(-radius, -radius * 0.2f),
        centre + Offset(radius, -radius * 0.5f),
        strokeWidth = radius * 0.35f,
    )
}

private fun DrawScope.drawVomitSplash(from: Offset, scale: Float, alpha: Float) {
    val s = scale.coerceAtLeast(0.05f)
    val radius = (s * 1.8f).coerceAtLeast(1f)
    if (!from.x.isFinite() || !from.y.isFinite()) return
    val goo = Brush.radialGradient(
        listOf(
            Color(0xFF9AFF6A).copy(alpha),
            Color(0xFF5AD442).copy(alpha * 0.85f),
            Color(0xFF2E8B2E).copy(alpha * 0.4f),
        ),
        center = from,
        radius = radius,
    )
    val path = Path().apply {
        moveTo(from.x, from.y)
        quadraticTo(
            from.x + s * 0.8f,
            from.y + s * 0.4f,
            from.x + s * 1.6f,
            from.y + s * 1.1f,
        )
        quadraticTo(
            from.x + s * 0.4f,
            from.y + s * 1.4f,
            from.x - s * 1.2f,
            from.y + s * 1.0f,
        )
        quadraticTo(from.x - s * 0.5f, from.y + s * 0.35f, from.x, from.y)
        close()
    }
    drawPath(path, goo)
    repeat(6) { i ->
        val sp = from + Offset((i - 3) * s * 0.25f, s * (0.6f + i * 0.12f))
        drawCircle(Color(0xFFB8FF90).copy(alpha * 0.8f), (s * 0.12f).coerceAtLeast(1f), sp)
    }
}