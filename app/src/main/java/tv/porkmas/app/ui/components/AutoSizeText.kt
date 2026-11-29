package tv.porkmas.app.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun AutoSizeText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    maxLines: Int = 3,
    maxFontSize: TextUnit = 22.sp,
    minFontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign? = null,
) {
    var fontSize by remember(text, maxFontSize) { mutableStateOf(maxFontSize) }
    Text(
        text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = TextOverflow.Clip,
        softWrap = true,
        textAlign = textAlign,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && fontSize > minFontSize) {
                val next = (fontSize.value * 0.92f).sp
                if (next < minFontSize) {
                    fontSize = minFontSize
                } else {
                    fontSize = next
                }
            }
        },
        style = TextStyle(lineHeight = fontSize * 1.15f),
    )
}