package tv.porkmas.app.ui.minigames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.components.FestiveFarmyard
import tv.porkmas.app.ui.components.GameSurpriseHost
import tv.porkmas.app.ui.components.RewardPigOverlay
import tv.porkmas.core.model.RewardAnimation

@Composable
fun MiniGameHost(gameId: String, onBack: () -> Unit) {
    FestiveFarmyard(Modifier.fillMaxSize()) {
        GameSurpriseHost(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
        when (gameId) {
            "muddy_puddle" -> MuddyPuddleGame(onBack)
            "sausage_catch" -> SausageCatchGame(onBack)
            "memory" -> MemoryGame(onBack)
            "hidden" -> HiddenPigletGame(onBack)
            "oink_says" -> OinkSaysGame(onBack)
            "dress" -> DressPigGame(onBack)
            "truffle" -> TruffleHuntGame(onBack)
            else -> Column { Text("Unknown game"); PorkButton("Back", onClick = onBack) }
        }
        }
        }
    }
}

@Composable
private fun MiniHeader(title: String, score: Int, onBack: () -> Unit, extra: String = "") {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = PorkGold, fontSize = 28.sp)
        Text("Score: $score $extra", color = Color.White, fontSize = 22.sp)
        PorkButton("Back", onClick = onBack)
    }
}

@Composable
fun MuddyPuddleGame(onBack: () -> Unit) {
    var lane by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var puddleLane by remember { mutableIntStateOf(Random.nextInt(3)) }
    var winFlash by remember { mutableStateOf(false) }
    Column {
        MiniHeader("Muddy Puddle Jump", score, onBack)
        Text("Land on the puddle! Left/Right then Jump.", color = Color.White)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PorkButton("◀ Left") { lane = (lane - 1).coerceAtLeast(0) }
            PorkButton("Jump!") {
                if (lane == puddleLane) {
                    score++
                    winFlash = true
                } else score = (score - 1).coerceAtLeast(0)
                puddleLane = Random.nextInt(3)
            }
            PorkButton("Right ▶") { lane = (lane + 1).coerceAtMost(2) }
        }
        Canvas(Modifier.fillMaxWidth().height(180.dp)) {
            repeat(3) { l ->
                drawCircle(
                    if (l == puddleLane) Color(0xFF4A3728) else Color(0xFF2B4D3E),
                    40f,
                    Offset(size.width * (0.25f + l * 0.25f), size.height * 0.6f),
                )
            }
            drawCircle(Color(0xFFFFB6C8), 36f, Offset(size.width * (0.25f + lane * 0.25f), size.height * 0.3f))
        }
        if (winFlash) RewardPigOverlay(RewardAnimation.JIG, kidsMode = true) { winFlash = false }
    }
}

@Composable
fun SausageCatchGame(onBack: () -> Unit) {
    var basket by remember { mutableIntStateOf(2) }
    var sausageLane by remember { mutableIntStateOf(Random.nextInt(5)) }
    var score by remember { mutableIntStateOf(0) }
    Column {
        MiniHeader("Catch the Falling Sausages", score, onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PorkButton("◀") { basket = (basket - 1).coerceAtLeast(0) }
            PorkButton("Catch!") {
                if (basket == sausageLane) score += 2 else score--
                sausageLane = Random.nextInt(5)
            }
            PorkButton("▶") { basket = (basket + 1).coerceAtMost(4) }
        }
        Canvas(Modifier.fillMaxWidth().height(200.dp)) {
            drawRoundRect(
                Color(0xFF8B1A2B),
                Offset(size.width * sausageLane / 5f, 0f),
                Size(40f, 80f),
                CornerRadius(8f, 8f),
            )
            drawRect(Color(0xFFF5C542), Offset(size.width * basket / 5f, size.height - 40f), Size(60f, 20f))
        }
    }
}

@Composable
fun MemoryGame(onBack: () -> Unit) {
    val emojis = listOf("🐷", "🥓", "🌭", "🎄", "⭐", "🧦")
    val cards = remember { (emojis + emojis).shuffled() }
    val faceUp = remember { mutableStateListOf<Boolean>().apply { repeat(cards.size) { add(false) } } }
    var first by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var cursor by remember { mutableIntStateOf(0) }
    Column {
        MiniHeader("Pig Memory Match", score, onBack, "Pairs: $score/6")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PorkButton("◀") { cursor = (cursor - 1).coerceAtLeast(0) }
            PorkButton("Flip") {
                if (!faceUp[cursor]) {
                    faceUp[cursor] = true
                    val f = first
                    if (f == null) first = cursor
                    else {
                        if (cards[f] == cards[cursor]) score++
                        else {
                            faceUp[f] = false
                            faceUp[cursor] = false
                        }
                        first = null
                    }
                }
            }
            PorkButton("▶") { cursor = (cursor + 1).coerceAtMost(cards.lastIndex) }
        }
        Text(
            cards.indices.joinToString(" ") { i ->
                if (faceUp[i] || i == cursor) cards[i] else "▢"
            },
            fontSize = 28.sp,
        )
    }
}

@Composable
fun HiddenPigletGame(onBack: () -> Unit) {
    val hide = remember { Random.nextInt(16) }
    val revealed = remember { mutableStateListOf<Boolean>().apply { repeat(16) { add(false) } } }
    var cursor by remember { mutableIntStateOf(0) }
    var found by remember { mutableStateOf(false) }
    Column {
        MiniHeader("Find the Hidden Piglet", if (found) 10 else 0, onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PorkButton("Move") { cursor = (cursor + 1) % 16 }
            PorkButton("Peek") {
                revealed[cursor] = true
                if (cursor == hide) found = true
            }
        }
        Text(
            (0 until 16).joinToString(" ") { i ->
                when {
                    i == hide && found -> "🐷"
                    revealed[i] && i == hide -> "🐷"
                    revealed[i] -> "🌿"
                    else -> "❓"
                }
            },
            fontSize = 22.sp,
        )
        if (found) RewardPigOverlay(RewardAnimation.WIGGLE, kidsMode = true)
    }
}

@Composable
fun OinkSaysGame(onBack: () -> Unit) {
    var seq by remember { mutableStateOf(listOf(Random.nextInt(4))) }
    var input by remember { mutableStateOf(listOf<Int>()) }
    var score by remember { mutableIntStateOf(0) }
    val labels = listOf("Oink!", "Squeal!", "Snort!", "Grunt!")
    Column {
        MiniHeader("Oink Says", score, onBack)
        Text("Repeat the sequence: ${seq.joinToString { labels[it] }}", color = Color.White)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            labels.forEachIndexed { i, lab ->
                PorkButton(lab) {
                    input = input + i
                    if (input == seq) {
                        score++
                        seq = seq + Random.nextInt(4)
                        input = emptyList()
                    } else if (input.size >= seq.size || input != seq.take(input.size)) {
                        input = emptyList()
                        score = 0
                        seq = listOf(Random.nextInt(4))
                    }
                }
            }
        }
    }
}

@Composable
fun DressPigGame(onBack: () -> Unit) {
    var hat by remember { mutableIntStateOf(0) }
    var jumper by remember { mutableIntStateOf(0) }
    var scarf by remember { mutableIntStateOf(0) }
    val hats = listOf("Santa hat", "Bobble hat", "Top hat")
    val jumpers = listOf("Red jumper", "Green jumper", "Fair Isle")
    val scarves = listOf("Gold scarf", "Stripey scarf", "No scarf")
    val score = if (hat == 0 && jumper == 1 && scarf == 0) 10 else hat + jumper + scarf + 1
    Column {
        MiniHeader("Dress the Pig for Christmas", score, onBack)
        PorkButton("Hat: ${hats[hat]}") { hat = (hat + 1) % hats.size }
        PorkButton("Jumper: ${jumpers[jumper]}") { jumper = (jumper + 1) % jumpers.size }
        PorkButton("Scarf: ${scarves[scarf]}") { scarf = (scarf + 1) % scarves.size }
        Text("🐷 wearing ${hats[hat]}, ${jumpers[jumper]}, ${scarves[scarf]}", color = Color.White, fontSize = 22.sp)
    }
}

@Composable
fun TruffleHuntGame(onBack: () -> Unit) {
    val truffles = remember { List(9) { Random.nextBoolean() } }
    val dug = remember { mutableStateListOf<Boolean>().apply { repeat(9) { add(false) } } }
    var cursor by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    Column {
        MiniHeader("Truffle Hunt", score, onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PorkButton("◀▶") { cursor = (cursor + 1) % 9 }
            PorkButton("Dig!") {
                if (!dug[cursor]) {
                    dug[cursor] = true
                    if (truffles[cursor]) score += 3
                }
            }
        }
        Text((0 until 9).joinToString(" ") { i ->
            when {
                !dug[i] -> "🟫"
                truffles[i] -> "🍄"
                else -> "💨"
            }
        }, fontSize = 24.sp)
    }
}