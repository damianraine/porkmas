package tv.porkmas.app.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import tv.porkmas.core.party.PartyPig
import tv.porkmas.core.party.PigBehavior

fun DrawScope.drawPartyPig(pig: PartyPig, beatPulse: Float) {
    val cx = pig.normX * size.width
    val cy = pig.normY * size.height
    val baseSize = size.minDimension * 0.11f * pig.scale * (0.92f + beatPulse * 0.08f)
    rotate(pig.rotation, Offset(cx, cy)) {
        drawCartoonPig(
            centre = Offset(cx, cy),
            sizePx = baseSize,
            body = Color(pig.bodyColor),
            showMoon = pig.mooning,
        )
        drawChristmasJumper(cx, cy, baseSize, Color(pig.jumperColor))
        when (pig.behavior) {
            PigBehavior.EAT_SAUSAGE -> drawSausage(cx + baseSize * 0.35f, cy + baseSize * 0.15f, baseSize)
            PigBehavior.EAT_PIG_IN_BLANKET -> drawPigInBlanket(cx + baseSize * 0.4f, cy + baseSize * 0.12f, baseSize)
            else -> Unit
        }
    }
}

private fun DrawScope.drawChristmasJumper(cx: Float, cy: Float, baseSize: Float, colour: Color) {
    val w = baseSize * 0.55f
    val h = baseSize * 0.35f
    val topLeft = Offset(cx - w / 2f, cy - baseSize * 0.05f)
    drawRect(colour, topLeft, Size(w, h))
    repeat(4) { i ->
        val stripe = Color.White.copy(alpha = 0.85f)
        drawRect(stripe, topLeft + Offset(w * 0.15f + i * w * 0.18f, 0f), Size(w * 0.08f, h))
    }
}

private fun DrawScope.drawSausage(cx: Float, cy: Float, baseSize: Float) {
    val len = baseSize * 0.5f
    drawRoundRect(
        Color(0xFFC45A2B),
        Offset(cx, cy),
        Size(len, baseSize * 0.12f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(baseSize * 0.06f),
    )
    drawCircle(Color(0xFF8B4513), baseSize * 0.07f, Offset(cx + len, cy + baseSize * 0.06f))
}

private fun DrawScope.drawPigInBlanket(cx: Float, cy: Float, baseSize: Float) {
    drawRoundRect(
        Color(0xFFFFF8E1),
        Offset(cx, cy),
        Size(baseSize * 0.35f, baseSize * 0.22f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(baseSize * 0.08f),
    )
    drawCircle(Color(0xFFFFB6C8), baseSize * 0.1f, Offset(cx + baseSize * 0.12f, cy + baseSize * 0.08f))
}