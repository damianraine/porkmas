package tv.porkmas.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MenuPigMascot(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "mascot")
    val bob by infinite.animateFloat(
        -10f,
        10f,
        infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "bob",
    )
    Canvas(modifier.size(140.dp)) {
        drawCartoonPig(
            centre = center + androidx.compose.ui.geometry.Offset(0f, bob),
            sizePx = size.minDimension * 0.95f,
            showMoon = false,
            rotation = bob * 0.4f,
            jumpY = 0f,
        )
    }
}