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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkCream
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkInk
import tv.porkmas.app.ui.components.FestiveFarmyard

@Composable
fun PorkmasScaffold(
    title: String,
    subtitle: String = "",
    nowPlaying: String = "",
    compact: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val padH = if (compact) 32.dp else 40.dp
    val padV = if (compact) 20.dp else 28.dp
    val titleSize = if (compact) 30.sp else 34.sp
    FestiveFarmyard(modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = padH, vertical = padV),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        color = PorkGold,
                        fontSize = titleSize,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotEmpty()) {
                        Text(
                            subtitle,
                            color = PorkCream,
                            fontSize = if (compact) 18.sp else 20.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (nowPlaying.isNotEmpty()) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(PorkInk.copy(0.55f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            "🎵 $nowPlaying",
                            color = PorkCream,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(PorkInk.copy(alpha = 0.58f))
                    .padding(16.dp),
            ) {
                val scroll = rememberScrollState()
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun MenuRow(items: List<Pair<String, () -> Unit>>, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.forEach { (label, onClick) ->
            PorkButton(label, Modifier.weight(1f), onClick = onClick)
        }
    }
}

@Composable
fun MenuGrid(rows: List<List<Pair<String, () -> Unit>>>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            MenuRow(row)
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
        fontSize = 28.sp,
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
        fontSize = 18.sp,
    )
}