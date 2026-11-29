package tv.porkmas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkCream
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.SnowBg

@Composable
fun PorkmasScaffold(
    title: String,
    subtitle: String = "",
    nowPlaying: String = "",
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier.fillMaxSize().background(SnowBg)) {
        Column(Modifier.fillMaxSize().padding(32.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(title, fontSize = 40.sp, fontWeight = FontWeight.Black, color = PorkGold)
                    if (subtitle.isNotEmpty()) {
                        Text(subtitle, fontSize = 20.sp, color = PorkCream)
                    }
                }
                if (nowPlaying.isNotEmpty()) {
                    Text("🎵 $nowPlaying", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun MenuRow(items: List<Pair<String, () -> Unit>>, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items.forEach { (label, onClick) ->
            PorkButton(label, onClick = onClick)
        }
    }
}

@Composable
fun TitleBlock(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = PorkCream,
        fontSize = 26.sp,
        fontWeight = FontWeight.SemiBold,
    )
}