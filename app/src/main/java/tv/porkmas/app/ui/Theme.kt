package tv.porkmas.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme

val PorkRed = Color(0xFF9E1B32)
val PorkGreen = Color(0xFF1A6B4B)
val PorkGold = Color(0xFFFFD35A)
val PorkPink = Color(0xFFFF9FC9)
val PorkCream = Color(0xFFFFF4D6)
val PorkInk = Color(0xFF1B0F12)
val PorkSnow = Color(0xFFF2FAFF)
val PorkBerry = Color(0xFF6E1A4A)

val SnowBg = Brush.verticalGradient(
    listOf(Color(0xFF0A1F3D), Color(0xFF165B33), Color(0xFF0B3D2E)),
)

val TitleShadow = Brush.verticalGradient(listOf(Color.White.copy(0.35f), Color.Transparent))

@Composable
fun PorkmasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PorkGold,
            secondary = PorkPink,
            background = PorkGreen,
            onPrimary = PorkInk,
            surface = PorkInk.copy(alpha = 0.72f),
            onSurface = PorkCream,
        ),
        content = content,
    )
}

@Composable
fun PorkButton(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (focused) 1.1f else 1f,
        animationSpec = spring(stiffness = 520f),
        label = "btn",
    )
    val shape = RoundedCornerShape(18.dp)
    val fill = when {
        !enabled -> Brush.linearGradient(listOf(PorkRed.copy(0.45f), PorkBerry.copy(0.45f)))
        selected -> Brush.linearGradient(listOf(PorkGold, Color(0xFFE8B123)))
        focused -> Brush.linearGradient(listOf(PorkPink, Color(0xFFFF7EB6)))
        else -> Brush.linearGradient(listOf(PorkRed, PorkBerry))
    }
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .tvBringIntoViewOnFocus()
            .scale(scale)
            .shadow(if (focused) 18.dp else 6.dp, shape, ambientColor = PorkGold.copy(0.6f), spotColor = PorkPink.copy(0.5f))
            .clip(shape)
            .background(fill)
            .then(
                if (focused) {
                    Modifier
                        .border(4.dp, Color.White, shape)
                        .drawBehind {
                            drawRoundRect(
                                PorkGold.copy(0.55f),
                                cornerRadius = CornerRadius(18.dp.toPx()),
                                style = Stroke(width = 10.dp.toPx()),
                            )
                        }
                } else {
                    Modifier.border(2.dp, Color.White.copy(0.18f), shape)
                },
            )
            .onFocusChanged { focused = it.isFocused }
            .then(if (enabled) Modifier.tvClickable(onClick, interaction) else Modifier.skipIfDisabled(false))
            .padding(PaddingValues(horizontal = 18.dp, vertical = 12.dp)),
    ) {
        Text(
            label,
            color = when {
                !enabled -> PorkCream.copy(0.6f)
                selected || focused -> PorkInk
                else -> PorkCream
            },
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        color = PorkGold,
        fontSize = 34.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.sp,
    )
}

@Composable
fun BodyCopy(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        color = PorkSnow,
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 30.sp,
    )
}