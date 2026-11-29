package tv.porkmas.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkPink
import tv.porkmas.core.porkcut.PorkCut

private data class RegionSpec(val cut: PorkCut, val rect: Rect)

private val regions = listOf(
    RegionSpec(PorkCut.JOWL, Rect(0.02f, 0.28f, 0.2f, 0.42f)),
    RegionSpec(PorkCut.COLLAR, Rect(0.18f, 0.18f, 0.38f, 0.32f)),
    RegionSpec(PorkCut.SHOULDER, Rect(0.2f, 0.3f, 0.42f, 0.5f)),
    RegionSpec(PorkCut.PICNIC, Rect(0.26f, 0.48f, 0.42f, 0.68f)),
    RegionSpec(PorkCut.LOIN, Rect(0.38f, 0.22f, 0.62f, 0.42f)),
    RegionSpec(PorkCut.TENDERLOIN, Rect(0.44f, 0.36f, 0.58f, 0.46f)),
    RegionSpec(PorkCut.BELLY, Rect(0.38f, 0.44f, 0.7f, 0.62f)),
    RegionSpec(PorkCut.RIBS, Rect(0.42f, 0.42f, 0.66f, 0.58f)),
    RegionSpec(PorkCut.BACK_FAT, Rect(0.4f, 0.12f, 0.78f, 0.24f)),
    RegionSpec(PorkCut.CHUMP, Rect(0.62f, 0.26f, 0.82f, 0.46f)),
    RegionSpec(PorkCut.LEG, Rect(0.66f, 0.4f, 0.92f, 0.72f)),
    RegionSpec(PorkCut.HOCK, Rect(0.7f, 0.66f, 0.86f, 0.84f)),
    RegionSpec(PorkCut.TROTTER, Rect(0.72f, 0.82f, 0.9f, 0.96f)),
)

@Composable
fun PorkCutDiagram(
    highlight: PorkCut,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier
            .fillMaxWidth()
            .height(160.dp),
    ) {
        drawPorkSideOutline(size)
        for (spec in regions) {
            val r = spec.rect
            val left = r.left * size.width
            val top = r.top * size.height
            val w = r.width * size.width
            val h = r.height * size.height
            val highlighted = spec.cut == highlight
            val fill = if (highlighted) PorkGold.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f)
            val stroke = if (highlighted) PorkGold else Color.White.copy(alpha = 0.25f)
            drawRoundRect(
                fill,
                Offset(left, top),
                Size(w, h),
                cornerRadius = CornerRadius(12f, 12f),
            )
            drawRoundRect(
                stroke,
                Offset(left, top),
                Size(w, h),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = if (highlighted) 4f else 1.5f),
            )
        }
        drawCartoonPigSide(size)
    }
}

private fun DrawScope.drawPorkSideOutline(canvas: Size) {
    val path = Path().apply {
        val w = canvas.width
        val h = canvas.height
        moveTo(w * 0.05f, h * 0.55f)
        cubicTo(w * 0.02f, h * 0.25f, w * 0.25f, h * 0.08f, w * 0.5f, h * 0.12f)
        cubicTo(w * 0.78f, h * 0.1f, w * 0.95f, h * 0.35f, w * 0.92f, h * 0.62f)
        cubicTo(w * 0.9f, h * 0.88f, w * 0.55f, h * 0.92f, w * 0.35f, h * 0.78f)
        cubicTo(w * 0.18f, h * 0.7f, w * 0.08f, h * 0.65f, w * 0.05f, h * 0.55f)
        close()
    }
    drawPath(path, PorkPink.copy(alpha = 0.35f))
    drawPath(path, Color.White.copy(alpha = 0.35f), style = Stroke(3f))
}

private fun DrawScope.drawCartoonPigSide(canvas: Size) {
    val cx = canvas.width * 0.48f
    val cy = canvas.height * 0.52f
    val r = canvas.minDimension * 0.22f
    drawCircle(PorkPink.copy(0.45f), r * 1.1f, Offset(cx, cy))
    drawCircle(Color(0xFF1E1E1E), r * 0.08f, Offset(cx - r * 0.35f, cy - r * 0.2f))
    drawCircle(Color(0xFF1E1E1E), r * 0.08f, Offset(cx - r * 0.1f, cy - r * 0.22f))
    drawCircle(Color(0xFFE87A9A), r * 0.25f, Offset(cx - r * 0.75f, cy - r * 0.05f))
}