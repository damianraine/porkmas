package tv.porkmas.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme

val PorkRed = Color(0xFF8B1A2B)
val PorkGreen = Color(0xFF165B33)
val PorkGold = Color(0xFFF5C542)
val PorkPink = Color(0xFFFFB6C8)
val PorkCream = Color(0xFFFFF8E7)
val PorkInk = Color(0xFF1B0F12)

val SnowBg = Brush.verticalGradient(
    listOf(Color(0xFF0B3D2E), Color(0xFF165B33), Color(0xFF0B3D2E)),
)

@Composable
fun PorkmasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PorkGold,
            secondary = PorkPink,
            background = PorkGreen,
            onPrimary = PorkInk,
        ),
        content = content,
    )
}

@Composable
fun PorkButton(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.08f else 1f, label = "btn")
    val shape = RoundedCornerShape(12.dp)
    val fill = when {
        selected -> PorkGold
        focused -> PorkPink
        else -> PorkRed
    }
    Box(
        modifier
            .scale(scale)
            .clip(shape)
            .background(fill)
            .then(if (focused) Modifier.border(4.dp, Color.White, shape) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(PaddingValues(horizontal = 20.dp, vertical = 14.dp)),
    ) {
        Text(
            label,
            color = if (selected || focused) PorkInk else PorkCream,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}