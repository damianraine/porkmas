package tv.porkmas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.porkmas.app.ui.PorkBerry
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkCream
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkInk
import tv.porkmas.app.ui.PorkRed
import tv.porkmas.app.ui.components.AutoSizeText
import tv.porkmas.app.ui.components.RewardPigOverlay
import tv.porkmas.app.ui.components.drawCartoonPig
import tv.porkmas.app.ui.tvBringIntoViewOnFocus
import tv.porkmas.app.ui.tvClickable
import tv.porkmas.core.model.RewardAnimation
import tv.porkmas.core.model.Team
import tv.porkmas.core.trivia.TeamScoreLine

@Composable
fun CompactGameHeader(
    scoreLines: List<TeamScoreLine>,
    activeTeamIndex: Int?,
    turnLabel: String,
    metaLine: String,
    progressLabel: String = "Tails",
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            turnLabel,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(metaLine, color = PorkGold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            scoreLines.forEachIndexed { index, line ->
                val active = index == activeTeamIndex
                val colour = Color(line.colourArgb)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) colour.copy(0.35f) else Color.Black.copy(0.35f))
                        .border(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) colour else Color.White.copy(0.15f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Text(
                        line.name,
                        color = if (active) Color.White else PorkCream.copy(0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "Sc ${line.score} · ${progressLabel.take(1)}${line.tailsCollected}/${line.tailGoal}",
                        color = PorkGold,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun AnswerOptionGrid(
    options: List<String>,
    enabled: Boolean,
    focusSeed: Any?,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    onPick: (Int) -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(focusSeed, options) {
        if (options.isNotEmpty()) {
            firstFocus.requestFocus()
        }
    }
    val rows = when (options.size) {
        2 -> listOf(options)
        3 -> listOf(options.take(2), listOf(options[2]))
        else -> options.chunked(2)
    }
    val buttonHeight = if (scrollable) 68.dp else null
    Column(
        modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier else Modifier.fillMaxHeight()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        rows.forEachIndexed { rowIndex, rowOptions ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .then(if (!scrollable) Modifier.weight(1f) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowOptions.forEachIndexed { colIndex, label ->
                    val flatIndex = when {
                        options.size == 2 -> colIndex
                        options.size == 3 && rowIndex == 1 -> 2
                        options.size == 3 -> colIndex
                        else -> rowIndex * 2 + colIndex
                    }
                    val btnMod = Modifier
                        .weight(1f)
                        .then(
                            if (buttonHeight != null) {
                                Modifier.heightIn(min = buttonHeight)
                            } else {
                                Modifier.fillMaxHeight()
                            },
                        )
                        .then(
                            if (flatIndex == 0) Modifier.focusRequester(firstFocus) else Modifier,
                        )
                        .tvBringIntoViewOnFocus()
                    CompactAnswerButton(
                        label = label,
                        enabled = enabled,
                        modifier = btnMod,
                        onClick = { onPick(flatIndex) },
                    )
                }
                if (rowOptions.size == 1 && options.size != 2) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Question + options in a scrollable column; D-pad moves between focusable answers and
 * [tvBringIntoViewOnFocus] keeps the focused option visible when content overflows.
 */
@Composable
fun ScrollableQuestionAndAnswers(
    modifier: Modifier = Modifier,
    focusSeed: Any?,
    enabled: Boolean,
    optionLabels: List<String>,
    onPick: (Int) -> Unit,
    questionContent: @Composable () -> Unit,
    belowOptions: @Composable () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(focusSeed) {
        scrollState.scrollTo(0)
    }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        questionContent()
        AnswerOptionGrid(
            options = optionLabels,
            enabled = enabled,
            focusSeed = focusSeed,
            scrollable = true,
            modifier = Modifier.fillMaxWidth(),
            onPick = onPick,
        )
        belowOptions()
    }
}

@Composable
private fun CompactAnswerButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val fill = when {
        !enabled -> Color.Gray.copy(0.35f)
        focused -> PorkRed
        else -> PorkBerry.copy(0.92f)
    }
  val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .clip(shape)
            .background(fill)
            .border(
                if (focused) 3.dp else 1.dp,
                if (focused) Color.White else Color.White.copy(0.2f),
                shape,
            )
            .onFocusChanged { focused = it.isFocused }
            .then(if (enabled) Modifier.tvClickable(onClick, interaction) else Modifier)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        AutoSizeText(
            text = label,
            color = if (enabled) PorkCream else PorkCream.copy(0.5f),
            maxLines = 3,
            maxFontSize = 17.sp,
            minFontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
fun TeamGameRewardColumn(
    showReward: RewardAnimation?,
    mascotTeam: Team,
    kidsMode: Boolean,
) {
    Box(
        Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(0.22f))
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (showReward != null) {
            RewardPigOverlay(
                animation = showReward,
                kidsMode = kidsMode,
                sizeDp = 200.dp,
                modifier = Modifier.fillMaxSize(),
            ) {}
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TeamPigAvatar(mascotTeam, size = 120.dp)
                Spacer(Modifier.height(4.dp))
                Text(
                    mascotTeam.name,
                    color = Color(mascotTeam.colourArgb),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun TeamPigAvatar(team: Team, size: androidx.compose.ui.unit.Dp) {
    val px = with(LocalDensity.current) { size.toPx() }
    androidx.compose.foundation.Canvas(
        Modifier
            .height(size)
            .fillMaxWidth(),
    ) {
        drawCartoonPig(
            centre = center,
            sizePx = this.size.minDimension.coerceAtMost(px),
            body = Color(team.colourArgb).copy(alpha = 0.85f),
        )
    }
}