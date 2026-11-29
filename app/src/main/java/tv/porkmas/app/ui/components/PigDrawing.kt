package tv.porkmas.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import tv.porkmas.core.model.RewardAnimation
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawCartoonPig(
    centre: Offset,
    sizePx: Float,
    body: Color = Color(0xFFFFB6C8),
    snout: Color = Color(0xFFE87A9A),
    showMoon: Boolean = false,
    rotation: Float = 0f,
    jumpY: Float = 0f,
) {
    rotate(rotation, centre) {
        val c = centre + Offset(0f, jumpY)
        val r = sizePx * 0.35f
        drawCircle(body, r, c)
        drawCircle(body, r * 0.55f, c + Offset(-r * 0.95f, -r * 0.3f))
        drawCircle(body, r * 0.55f, c + Offset(r * 0.95f, -r * 0.3f))
        val hatC = c + Offset(0f, -r * 1.1f)
        drawRect(Color(0xFF8B1A2B), hatC + Offset(-r * 0.7f, -r * 0.3f), androidx.compose.ui.geometry.Size(r * 1.4f, r * 0.35f))
        drawRect(Color.White, hatC + Offset(-r * 0.9f, r * 0.02f), androidx.compose.ui.geometry.Size(r * 1.8f, r * 0.18f))
        drawCircle(Color(0xFF1E1E1E), r * 0.12f, c + Offset(-r * 0.35f, -r * 0.15f))
        drawCircle(Color(0xFF1E1E1E), r * 0.12f, c + Offset(r * 0.35f, -r * 0.15f))
        val snoutC = c + Offset(0f, r * 0.25f)
        drawCircle(snout, r * 0.42f, snoutC)
        drawCircle(Color(0xFFC45A7A), r * 0.08f, snoutC + Offset(-r * 0.15f, r * 0.02f))
        drawCircle(Color(0xFFC45A7A), r * 0.08f, snoutC + Offset(r * 0.15f, r * 0.02f))
        if (showMoon) {
            drawCircle(body, r * 0.38f, c + Offset(0f, r * 0.85f))
            drawArc(
                Color(0xFFFFC0CB),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = c + Offset(-r * 0.35f, r * 0.55f),
                size = androidx.compose.ui.geometry.Size(r * 0.7f, r * 0.55f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
            )
        }
    }
}

@Composable
fun RewardPigOverlay(
    animation: RewardAnimation,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 220.dp,
    kidsMode: Boolean = false,
    onDone: () -> Unit = {},
) {
    val spin = remember { Animatable(0f) }
    val bounce = remember { Animatable(0f) }
    val moon = animation == RewardAnimation.MOON && !kidsMode || animation == RewardAnimation.WIGGLE && kidsMode
    val infinite = rememberInfiniteTransition(label = "disco")
    val disco by infinite.animateFloat(
        0f,
        360f,
        infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "d",
    )
    LaunchedEffect(animation) {
        spin.snapTo(0f)
        when (animation) {
            RewardAnimation.JIG -> {
                repeat(6) {
                    bounce.animateTo(-18f, tween(120))
                    bounce.animateTo(0f, tween(120))
                }
            }
            RewardAnimation.DISCO -> {
                spin.animateTo(720f, tween(1400))
            }
            RewardAnimation.CONGA -> {
                repeat(8) {
                    spin.animateTo(12f, tween(100))
                    spin.animateTo(-12f, tween(100))
                }
                spin.animateTo(0f, tween(80))
            }
            RewardAnimation.MOON, RewardAnimation.WIGGLE -> {
                bounce.animateTo(8f, tween(200))
            }
            else -> Unit
        }
        onDone()
    }
    Box(modifier.then(Modifier.size(sizeDp)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val rot = when (animation) {
                RewardAnimation.DISCO -> disco
                RewardAnimation.CONGA -> spin.value
                else -> spin.value * 0.1f
            }
            drawCartoonPig(
                centre = center,
                sizePx = size.minDimension,
                showMoon = moon,
                rotation = rot,
                jumpY = bounce.value,
            )
        }
    }
}

@Composable
fun ConfettiLayer(active: Boolean, modifier: Modifier = Modifier) {
    if (!active) return
    val transition = rememberInfiniteTransition(label = "conf")
    val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2400)), label = "cf")
    Canvas(modifier.fillMaxSize()) {
        val colours = listOf(Color(0xFFF5C542), Color(0xFFFFB6C8), Color.White, Color(0xFF8B1A2B))
        repeat(40) { i ->
            val x = (sin(i * 1.7 + t * 6) * 0.45 + 0.5) * size.width
            val y = ((i * 37 + t * size.height * 1.3) % size.height)
            drawCircle(colours[i % colours.size], 6f, Offset(x.toFloat(), y.toFloat()))
        }
    }
}