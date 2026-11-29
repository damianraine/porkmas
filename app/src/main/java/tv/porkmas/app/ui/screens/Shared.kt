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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkCream
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkInk
import tv.porkmas.app.ui.SectionTitle
import tv.porkmas.app.ui.components.FestiveFarmyard
import tv.porkmas.app.ui.components.MenuPigMascot

@Composable
fun PorkmasScaffold(
    title: String,
    subtitle: String = "",
    nowPlaying: String = "",
    showMascot: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    FestiveFarmyard(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 36.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    SectionTitle(title)
                    if (subtitle.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        BodyCopy(subtitle)
                    }
                }
                if (showMascot) {
                    MenuPigMascot(Modifier.padding(start = 16.dp))
                }
                if (nowPlaying.isNotEmpty()) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(PorkInk.copy(0.55f))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Text("🎵 $nowPlaying", color = PorkCream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PorkInk.copy(alpha = 0.58f))
                    .padding(28.dp),
            ) {
                content()
            }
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
            PorkButton(label, Modifier.weight(1f), onClick = onClick)
        }
    }
}

@Composable
fun TitleBlock(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = PorkGold,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
fun InfoChip(label: String) {
    Text(
        label,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(0.08f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        color = PorkCream,
        fontSize = 20.sp,
    )
}