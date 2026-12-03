package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.COIN_GAME_DEFINITIONS
import com.example.data.model.CoinGameDefinition
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    currentUser: UserProfile,
    gamesEnabled: Boolean = true,
    minStakeCoins: Long = 10L,
    maxStakeCoins: Long = 1000L,
    onPlayGame: (
        gameTitle: String,
        betCoins: Long,
        payoutCoins: Long,
        summaryText: String,
        onFinished: (Boolean, Long) -> Unit
    ) -> Unit,
    onOpenWallet: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }
    val stakeOptions = remember(minStakeCoins, maxStakeCoins) {
        val base = listOf(10L, 25L, 50L, 100L, 250L, 500L, 1_000L, 2_500L, 5_000L)
        val filtered = base.filter { it in minStakeCoins..maxStakeCoins }
        if (filtered.isNotEmpty()) filtered else listOf(minStakeCoins.coerceAtLeast(1L))
    }
    var selectedGameId by remember { mutableStateOf(COIN_GAME_DEFINITIONS.first().id) }
    var selectedStake by remember { mutableStateOf(stakeOptions.firstOrNull { it >= 50L } ?: stakeOptions.first()) }
    LaunchedEffect(stakeOptions) {
        if (selectedStake !in stakeOptions) {
            selectedStake = stakeOptions.first()
        }
    }
    var isRoundBusy by remember { mutableStateOf(false) }
    var lastOutcomeMessage by remember { mutableStateOf("Pick your coin stake and play any of the 5 Live Star games!") }
    var lastOutcomeWin by remember { mutableStateOf<Boolean?>(null) }

    val selectedGame = COIN_GAME_DEFINITIONS.firstOrNull { it.id == selectedGameId } ?: COIN_GAME_DEFINITIONS.first()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Coins Game Arena",
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("games_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenWallet)
                            .testTag("games_balance_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = "Coins", tint = StarGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = numberFmt.format(currentUser.coins),
                                style = MaterialTheme.typography.labelLarge,
                                color = StarGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.AddCircle, contentDescription = "Add Coins", tint = CyanGlow, modifier = Modifier.size(15.dp))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!gamesEnabled) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = StarGold, modifier = Modifier.size(44.dp))
                        Text("Games Temporarily Paused", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "The 5 Coins Game Arena has been temporarily paused by the Super Admin. Check back soon!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)) {
                            Text("Go Back")
                        }
                    }
                }
            } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .testTag("games_arcade_list")
            ) {
                // 1. Virtual Coin Wallet & Stake Selector Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF28134A), Color(0xFF171333))
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = "Virtual Coin Stake",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyanGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Play with coins • Virtual entertainment only",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC8BEDE)
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "5 Games Live",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StarGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(stakeOptions) { stake ->
                                    val selected = selectedStake == stake
                                    FilterChip(
                                        selected = selected,
                                        onClick = { if (!isRoundBusy) selectedStake = stake },
                                        label = {
                                            Text(
                                                text = "${numberFmt.format(stake)} 🪙",
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CoralPulse,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("game_stake_$stake")
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Five Playable Games Selector Row
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("game_selector_row")
                    ) {
                        items(COIN_GAME_DEFINITIONS, key = { it.id }) { game ->
                            val isSelected = selectedGameId == game.id
                            GameSelectorChipCard(
                                game = game,
                                selected = isSelected,
                                onClick = { if (!isRoundBusy) selectedGameId = game.id }
                            )
                        }
                    }
                }

                // 3. Outcome Toast Banner
                item {
                    val outcomeBg = when (lastOutcomeWin) {
                        true -> Color(0xFF143C2D)
                        false -> Color(0xFF3E1826)
                        null -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Surface(
                        color = outcomeBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                when (lastOutcomeWin) {
                                    true -> EmeraldLive.copy(alpha = 0.6f)
                                    false -> CoralPulse.copy(alpha = 0.5f)
                                    null -> ElectricViolet.copy(alpha = 0.35f)
                                },
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        Text(
                            text = lastOutcomeMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }

                // 4. Active Interactive Game Stage
                item {
                    val launchRound: (Long, String) -> Unit = { payout, summary ->
                        isRoundBusy = true
                        onPlayGame(selectedGame.title, selectedStake, payout, summary) { ok, _ ->
                            isRoundBusy = false
                            if (ok) {
                                val net = payout - selectedStake
                                lastOutcomeWin = net >= 0L
                                lastOutcomeMessage = if (payout > 0L) {
                                    "🎉 ${selectedGame.title}: Won ${numberFmt.format(payout)} Coins! ($summary)"
                                } else {
                                    "Better luck next round! ($summary)"
                                }
                            } else {
                                lastOutcomeWin = false
                                lastOutcomeMessage = "Not enough Coins for ${numberFmt.format(selectedStake)} stake. Recharge in Wallet!"
                            }
                        }
                    }

                    when (selectedGameId) {
                        "lucky_wheel" -> LuckyWheelGameStage(
                            stake = selectedStake,
                            userCoins = currentUser.coins,
                            busy = isRoundBusy,
                            onPlay = { onVisualDone ->
                                isRoundBusy = true
                                val multipliers = listOf(0.0, 1.5, 0.5, 2.0, 0.0, 3.0, 1.0, 5.0)
                                val idx = Random.nextInt(multipliers.size)
                                val mult = multipliers[idx]
                                val payout = (selectedStake * mult).toLong()
                                val label = "${mult}x Wheel"
                                onPlayGame(selectedGame.title, selectedStake, payout, label) { ok, _ ->
                                    isRoundBusy = false
                                    onVisualDone(idx, ok, payout, label)
                                    lastOutcomeWin = payout >= selectedStake
                                    lastOutcomeMessage = if (ok) {
                                        if (payout > 0L) "🎡 Wheel landed on $label (+${numberFmt.format(payout)} Coins)!"
                                        else "🎡 Wheel landed on 0x. Spin again!"
                                    } else {
                                        "Insufficient Coins for spin!"
                                    }
                                }
                            }
                        )

                        "card_duel" -> HighLowCardGameStage(
                            stake = selectedStake,
                            userCoins = currentUser.coins,
                            busy = isRoundBusy,
                            onGuess = { choice ->
                                val dealer = Random.nextInt(2, 14)
                                val player = Random.nextInt(2, 15)
                                val mult = when (choice) {
                                    "HIGH" -> if (player > dealer) 2.0 else 0.0
                                    "LOW" -> if (player < dealer) 2.0 else 0.0
                                    else -> if (player == dealer) 4.0 else 0.0
                                }
                                val payout = (selectedStake * mult).toLong()
                                launchRound(payout, "Card $player vs Dealer $dealer")
                                player to dealer
                            }
                        )

                        "fruit_slots" -> MegaFruitSlotsStage(
                            stake = selectedStake,
                            userCoins = currentUser.coins,
                            busy = isRoundBusy,
                            onSpin = { reels, mult ->
                                val payout = (selectedStake * mult).toLong()
                                launchRound(payout, "Reels ${reels.joinToString(" ")}")
                            }
                        )

                        "dice_arena" -> DiceArenaGameStage(
                            stake = selectedStake,
                            userCoins = currentUser.coins,
                            busy = isRoundBusy,
                            onRoll = { choice ->
                                val d1 = Random.nextInt(1, 7)
                                val d2 = Random.nextInt(1, 7)
                                val sum = d1 + d2
                                val mult = when (choice) {
                                    "UNDER" -> if (sum < 7) 2.0 else 0.0
                                    "EXACT" -> if (sum == 7) 4.0 else 0.0
                                    else -> if (sum > 7) 2.0 else 0.0
                                }
                                val payout = (selectedStake * mult).toLong()
                                launchRound(payout, "Dice $d1 + $d2 = $sum")
                                d1 to d2
                            }
                        )

                        else -> TreasureChestGameStage(
                            stake = selectedStake,
                            userCoins = currentUser.coins,
                            busy = isRoundBusy,
                            onOpenChest = { pickedMult ->
                                val payout = (selectedStake * pickedMult).toLong()
                                launchRound(payout, "Chest revealed ${pickedMult}x")
                            }
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun GameSelectorChipCard(
    game: CoinGameDefinition,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) Color(0xFF2B184F) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(152.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) CoralPulse else Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("select_game_${game.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = if (selected) CoralPulse else ElectricViolet.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = game.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = game.maxMultiplierLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = StarGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = game.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = game.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LuckyWheelGameStage(
    stake: Long,
    userCoins: Long,
    busy: Boolean,
    onPlay: (onResult: (Int, Boolean, Long, String) -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var targetAngle by remember { mutableFloatStateOf(0f) }
    val segmentLabels = listOf("0x", "1.5x", "0.5x", "2x", "0x", "3x", "1x", "5x")
    val segmentColors = listOf(
        Color(0xFF31244E), CoralPulse, Color(0xFF4C3AFF), EmeraldLive,
        Color(0xFF3E1F47), StarGold, Color(0xFF0099B8), Color(0xFFFF3D77)
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = "Lucky Star Wheel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "0x • 0.5x • 1x • 1.5x • 2x • 3x • 5x",
                style = MaterialTheme.typography.labelMedium,
                color = StarGold
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(210.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sweep = 360f / segmentLabels.size
                    rotate(degrees = rotation.value) {
                        segmentLabels.forEachIndexed { idx, _ ->
                            drawArc(
                                color = segmentColors[idx],
                                startAngle = idx * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                        }
                    }
                }
                Surface(
                    color = Color(0xFF120C22),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(58.dp)
                        .border(2.dp, StarGold, CircleShape)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("SPIN", color = StarGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }

            Button(
                onClick = {
                    onPlay { segmentIdx, ok, _, _ ->
                        if (ok) {
                            scope.launch {
                                val extra = 720f + (segmentIdx * 45f)
                                targetAngle += extra
                                rotation.animateTo(
                                    targetValue = targetAngle,
                                    animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                    }
                },
                enabled = !busy && userCoins >= stake,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("play_lucky_wheel_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (userCoins < stake) "Need $stake Coins" else "Spin Wheel (-$stake Coins)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HighLowCardGameStage(
    stake: Long,
    userCoins: Long,
    busy: Boolean,
    onGuess: (String) -> Pair<Int, Int>
) {
    var lastCards by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    fun cardLabel(rank: Int): String = when (rank) {
        11 -> "J"
        12 -> "Q"
        13 -> "K"
        14 -> "A"
        else -> "$rank"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text("High-Low Card Duel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text("Pick whether Your Card is Higher, Lower, or Equal (4x) to Dealer", style = MaterialTheme.typography.labelSmall, color = CyanGlow, textAlign = TextAlign.Center)

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayingCardTile(
                    label = "DEALER",
                    value = lastCards?.second?.let { cardLabel(it) } ?: "?",
                    accent = ElectricViolet
                )
                Text("VS", fontWeight = FontWeight.ExtraBold, color = StarGold)
                PlayingCardTile(
                    label = "YOUR CARD",
                    value = lastCards?.first?.let { cardLabel(it) } ?: "?",
                    accent = CoralPulse
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { lastCards = onGuess("LOW") },
                    enabled = !busy && userCoins >= stake,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("card_low_button")
                ) {
                    Text("LOW (2x)", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = { lastCards = onGuess("TIE") },
                    enabled = !busy && userCoins >= stake,
                    colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = Color(0xFF1A1025)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("card_tie_button")
                ) {
                    Text("TIE (4x)", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
                Button(
                    onClick = { lastCards = onGuess("HIGH") },
                    enabled = !busy && userCoins >= stake,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("card_high_button")
                ) {
                    Text("HIGH (2x)", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PlayingCardTile(label: String, value: String, accent: Color) {
    Surface(
        color = Color(0xFF19122B),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .size(width = 92.dp, height = 118.dp)
            .border(1.5.dp, accent, RoundedCornerShape(16.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(10.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
            Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun MegaFruitSlotsStage(
    stake: Long,
    userCoins: Long,
    busy: Boolean,
    onSpin: (List<String>, Double) -> Unit
) {
    val symbols = listOf("🍒", "🍋", "🔔", "💎", "7️⃣", "👑")
    var reels by remember { mutableStateOf(listOf("🍒", "7️⃣", "👑")) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text("Mega Fruit 777 Slots", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text("Match 3 = up to 8x Jackpot • Match 2 = 1.5x", style = MaterialTheme.typography.labelSmall, color = StarGold)

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                reels.forEach { sym ->
                    Surface(
                        color = Color(0xFF161028),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(86.dp)
                            .border(1.5.dp, StarGold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = sym, fontSize = 34.sp)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val rolled = List(3) { symbols[Random.nextInt(symbols.size)] }
                    reels = rolled
                    val mult = when {
                        rolled[0] == rolled[1] && rolled[1] == rolled[2] -> {
                            if (rolled[0] == "👑" || rolled[0] == "7️⃣") 8.0 else 4.0
                        }
                        rolled[0] == rolled[1] || rolled[1] == rolled[2] || rolled[0] == rolled[2] -> 1.5
                        rolled.contains("👑") -> 0.5
                        else -> 0.0
                    }
                    onSpin(rolled, mult)
                },
                enabled = !busy && userCoins >= stake,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("play_slots_button")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Spin 777 Reels (-$stake Coins)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DiceArenaGameStage(
    stake: Long,
    userCoins: Long,
    busy: Boolean,
    onRoll: (String) -> Pair<Int, Int>
) {
    var dice by remember { mutableStateOf(3 to 4) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text("Dice 7-Up / 7-Down", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF19122B),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(68.dp).border(1.5.dp, CyanGlow, RoundedCornerShape(16.dp))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${dice.first}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
                Text("+", style = MaterialTheme.typography.titleLarge, color = StarGold, fontWeight = FontWeight.ExtraBold)
                Surface(
                    color = Color(0xFF19122B),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(68.dp).border(1.5.dp, CoralPulse, RoundedCornerShape(16.dp))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${dice.second}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
                Text("= ${dice.first + dice.second}", style = MaterialTheme.typography.titleLarge, color = EmeraldLive, fontWeight = FontWeight.ExtraBold)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { dice = onRoll("UNDER") },
                    enabled = !busy && userCoins >= stake,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("dice_under_button")
                ) {
                    Text("2-6 (2x)", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { dice = onRoll("EXACT") },
                    enabled = !busy && userCoins >= stake,
                    colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = Color(0xFF1A1025)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("dice_seven_button")
                ) {
                    Text("7 (4x)", fontWeight = FontWeight.ExtraBold)
                }
                Button(
                    onClick = { dice = onRoll("OVER") },
                    enabled = !busy && userCoins >= stake,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("dice_over_button")
                ) {
                    Text("8-12 (2x)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TreasureChestGameStage(
    stake: Long,
    userCoins: Long,
    busy: Boolean,
    onOpenChest: (Double) -> Unit
) {
    val scope = rememberCoroutineScope()
    var revealedMults by remember { mutableStateOf<List<Double>?>(null) }
    var pickedIndex by remember { mutableIntStateOf(-1) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text("Mystery Treasure Chests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text("Tap 1 of 3 Royal Chests — prizes are 0x, 1.5x, or 3x!", style = MaterialTheme.typography.labelSmall, color = StarGold)

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (i in 0..2) {
                    val mult = revealedMults?.getOrNull(i)
                    val isPicked = pickedIndex == i
                    Surface(
                        color = if (isPicked) Color(0xFF2B184F) else Color(0xFF18112A),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(106.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (isPicked) 2.dp else 1.dp,
                                color = if (isPicked) StarGold else Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(enabled = !busy && userCoins >= stake) {
                                val shuffled = listOf(0.0, 1.5, 3.0).shuffled()
                                revealedMults = shuffled
                                pickedIndex = i
                                onOpenChest(shuffled[i])
                                scope.launch {
                                    delay(1600L)
                                    revealedMults = null
                                    pickedIndex = -1
                                }
                            }
                            .testTag("treasure_chest_$i")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = "Chest ${i + 1}",
                                tint = if (isPicked) StarGold else CoralPulse,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = mult?.let { "${it}x" } ?: "Chest #${i + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (mult != null && mult > 0) EmeraldLive else Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
