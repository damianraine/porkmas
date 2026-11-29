package tv.porkmas.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.sin
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkGreen
import tv.porkmas.app.ui.PorkInk
import tv.porkmas.app.ui.PorkPink
import tv.porkmas.app.ui.PorkRed

@Composable
fun FestiveFarmyard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "farm")
    val twinkle by infinite.animateFloat(
        0f,
        1f,
        infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Reverse),
        label = "twinkle",
    )
    val snowDrift by infinite.animateFloat(
        0f,
        1f,
        infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "snow",
    )

    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val sky = Brush.verticalGradient(
                listOf(Color(0xFF0A1F3D), Color(0xFF143D5C), PorkGreen.copy(alpha = 0.95f)),
                startY = 0f,
                endY = size.height * 0.65f,
            )
            drawRect(sky)
            drawRect(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A4D38), Color(0xFF0F3328), PorkInk),
                    startY = size.height * 0.45f,
                    endY = size.height,
                ),
            )
            drawSnowField(snowDrift)
            drawBarn(size.width * 0.12f, size.height * 0.38f)
            drawFence()
            drawFairyLights(twinkle)
            drawFallingSnow(snowDrift)
        }
        content()
    }
}

private fun DrawScope.drawSnowField(phase: Float) {
    val baseY = size.height * 0.82f
    val path = Path().apply {
        moveTo(0f, size.height)
        lineTo(0f, baseY + 20f)
        var x = 0f
        while (x <= size.width) {
            val bump = sin((x / 80f + phase * 6) * 0.08f) * 28f
            lineTo(x, baseY + bump)
            x += 40f
        }
        lineTo(size.width, size.height)
        close()
    }
    drawPath(path, Color.White.copy(alpha = 0.92f))
    drawPath(path, Color(0xFFE8F4FF).copy(alpha = 0.25f))
}

private fun DrawScope.drawBarn(left: Float, top: Float) {
    val w = size.width * 0.22f
    val h = size.height * 0.28f
    drawRoundRect(PorkRed, Offset(left, top), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(8f))
    val roof = Path().apply {
        moveTo(left - 12f, top)
        lineTo(left + w / 2, top - h * 0.45f)
        lineTo(left + w + 12f, top)
        close()
    }
    drawPath(roof, Color(0xFF5C1018))
    drawRoundRect(PorkInk.copy(alpha = 0.5f), Offset(left + w * 0.35f, top + h * 0.35f), androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.45f), androidx.compose.ui.geometry.CornerRadius(4f))
    drawCircle(PorkGold.copy(alpha = 0.35f), 18f, Offset(left + w * 0.5f, top + h * 0.15f))
}

private fun DrawScope.drawFence() {
    val y = size.height * 0.78f
    val posts = (size.width / 56f).toInt()
    repeat(posts) { i ->
        val x = i * 56f
        drawRoundRect(Color(0xFFDEB887), Offset(x, y), androidx.compose.ui.geometry.Size(10f, 48f), androidx.compose.ui.geometry.CornerRadius(2f))
    }
    drawRoundRect(Color(0xFFC9A66B), Offset(0f, y + 8f), androidx.compose.ui.geometry.Size(size.width, 8f), androidx.compose.ui.geometry.CornerRadius(2f))
    drawRoundRect(Color(0xFFC9A66B), Offset(0f, y + 28f), androidx.compose.ui.geometry.Size(size.width, 8f), androidx.compose.ui.geometry.CornerRadius(2f))
}

private fun DrawScope.drawFairyLights(phase: Float) {
    val colors = listOf(PorkGold, PorkPink, Color.White, Color(0xFF7CFC00), Color(0xFF87CEFA))
    val strands = 3
    repeat(strands) { s ->
        val baseY = size.height * (0.08f + s * 0.04f)
        val count = 18
        repeat(count) { i ->
            val t = i / count.toFloat()
            val x = t * size.width
            val wave = sin(t * PI.toFloat() * 4 + phase * 6 + s) * 22f
            val y = baseY + wave
            val pulse = (sin(phase * PI.toFloat() * 2 + i + s * 3) * 0.5f + 0.5f)
            drawCircle(colors[(i + s) % colors.size].copy(alpha = 0.35f + pulse * 0.65f), 7f + pulse * 4f, Offset(x, y))
        }
    }
}

private fun DrawScope.drawFallingSnow(phase: Float) {
    repeat(55) { i ->
        val seed = i * 97
        val x = ((seed * 13.7f + phase * size.width * 0.4f) % size.width)
        val y = ((seed * 7.3f + phase * size.height * 1.1f) % (size.height * 0.75f))
        drawCircle(Color.White.copy(alpha = 0.25f + (i % 5) * 0.08f), 2f + (i % 3), Offset(x, y))
    }
}