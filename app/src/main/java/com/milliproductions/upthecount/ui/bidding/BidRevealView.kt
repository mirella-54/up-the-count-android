package com.milliproductions.upthecount.ui.bidding

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.models.Player
import com.milliproductions.upthecount.models.PlayerIcon
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.viewmodels.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun BidRevealView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val biddingState by vm.biddingState.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()

    val colors = listOf(
        TagColor.pastelBlue, TagColor.pastelGreen,
        TagColor.pastelOrange, TagColor.pastelPink, TagColor.pastelYellow
    )
    fun getColor(i: Int): Color = colors[i % colors.size]

    val bids = biddingState?.playerBids ?: emptyMap()
    // activePlayers at this point contains only those who didn't fold
    val activePlayers = biddingState?.activePlayers ?: emptySet()

    // Entries where the player placed an actual bid (not folded)
    val actualBids = bids.entries.filter { (playerIndex, bid) ->
        bid != null && activePlayers.contains(playerIndex)
    }

    val allFolded = actualBids.isEmpty()
    val highestBid = if (allFolded) 0 else actualBids.maxOf { it.value!! }
    val topBidders = actualBids.filter { it.value == highestBid }.map { it.key }
    val isTie = topBidders.size > 1

    // Tie-breaking state
    var resolvedWinner by remember { mutableStateOf<Int?>(null) }
    var isAnimating by remember { mutableStateOf(false) }
    val tieResolved = resolvedWinner != null

    // If no tie, pre-resolve the winner immediately
    LaunchedEffect(Unit) {
        if (!allFolded && !isTie) {
            resolvedWinner = topBidders.firstOrNull()
        }
    }

    // Rapid-fire animation through top bidders before landing on a random winner
    LaunchedEffect(isAnimating) {
        if (!isAnimating) return@LaunchedEffect
        val steps = 22
        repeat(steps) { i ->
            resolvedWinner = topBidders[i % topBidders.size]
            // Start fast, slow down toward the end
            val delayMs = (60L + i * 10L).coerceAtMost(200L)
            delay(delayMs)
        }
        // Final random pick
        resolvedWinner = topBidders.random()
        isAnimating = false
    }

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // ── Header ──────────────────────────────────────────────────────
            when {
                allFolded -> {
                    Icon(
                        imageVector = Icons.Default.SentimentDissatisfied,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Nobody Bid!",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Everyone folded — moving on to the next round.",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center
                    )
                }

                isTie && !tieResolved -> {
                    Icon(
                        imageVector = Icons.Default.Balance,
                        contentDescription = null,
                        tint = TagColor.pastelOrange,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "It's a Tie!",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Multiple players bid $highestBid. Tap below to randomly pick who goes!",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center
                    )
                }

                else -> {
                    // Winner known
                    val winnerColor = resolvedWinner?.let { getColor(it) } ?: MaterialTheme.colorScheme.primary
                    WinnerBurst(
                        winner = resolvedWinner?.let { players.getOrNull(it) },
                        winnerColor = winnerColor,
                        winningBid = highestBid,
                        wasTie = isTie
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Bid cards — only show top bidder(s) ─────────────────────────
            if (!allFolded) {
                val label = if (topBidders.size > 1) "Tied highest bids" else "Winning bid"
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                topBidders.forEach { playerIndex ->
                    val player = players.getOrNull(playerIndex) ?: return@forEach
                    val bid = bids[playerIndex]
                    val isHighlighted = resolvedWinner == playerIndex
                    val playerColor = getColor(playerIndex)

                    BidRevealRow(
                        player = player,
                        playerColor = playerColor,
                        bid = bid,
                        folded = false,
                        isHighlighted = isHighlighted,
                        isAnimatingHighlight = isAnimating && resolvedWinner == playerIndex
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Action button ────────────────────────────────────────────────
            when {
                allFolded -> {
                    Button(
                        onClick = { vm.confirmBidReveal(resolvedWinner = null) },
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Next Round", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.ArrowCircleRight, null, modifier = Modifier.size(24.dp))
                        }
                    }
                }

                isTie && !tieResolved -> {
                    Button(
                        onClick = { isAnimating = true },
                        enabled = !isAnimating,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TagColor.pastelOrange
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Casino, null, modifier = Modifier.size(24.dp))
                            Text(
                                text = if (isAnimating) "Picking…" else "Pick a Player!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                else -> {
                    val winnerColor = resolvedWinner?.let { getColor(it) } ?: MaterialTheme.colorScheme.primary
                    Button(
                        onClick = { vm.confirmBidReveal(resolvedWinner = resolvedWinner) },
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = winnerColor)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Continue", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Icon(Icons.Default.ArrowCircleRight, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

// ── Sub-components ───────────────────────────────────────────────────────────

/**
 * Large winner announcement with pulsing avatar shown after bids are resolved.
 */
@Composable
fun WinnerBurst(
    winner: Player?,
    winnerColor: Color,
    winningBid: Int,
    wasTie: Boolean
) {
    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val scale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Avatar rings
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(scale)
                .padding(bottom = 4.dp)
        ) {
            Box(modifier = Modifier.size(180.dp).clip(CircleShape).background(winnerColor.copy(alpha = 0.1f)))
            Box(modifier = Modifier.size(130.dp).clip(CircleShape).background(winnerColor.copy(alpha = 0.18f)))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(88.dp).clip(CircleShape).background(winnerColor.copy(alpha = 0.9f))
            ) {
                winner?.let {
                    Icon(
                        imageVector = PlayerIcon.getIconForName(it.iconName),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }

        Text(
            text = winner?.name ?: "Winner",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = winnerColor
        )

        Text(
            text = "bid the most with",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)
        )

        // Big bid number chip
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(winnerColor.copy(alpha = 0.12f))
                .border(2.dp, winnerColor.copy(alpha = 0.3f), RoundedCornerShape(50))
                .padding(horizontal = 28.dp, vertical = 12.dp)
        ) {
            Text(
                text = "$winningBid",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = winnerColor
            )
        }

        Text(
            text = "${winner?.name ?: "They"} must now name $winningBid ${if (winningBid == 1) "item" else "items"}!",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * A single row in the bid reveal list.
 */
@Composable
fun BidRevealRow(
    player: Player,
    playerColor: Color,
    bid: Int?,
    folded: Boolean,
    isHighlighted: Boolean,
    isAnimatingHighlight: Boolean
) {
    val highlightScale by animateFloatAsState(
        targetValue = if (isAnimatingHighlight) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "rowScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(highlightScale)
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    isHighlighted -> playerColor.copy(alpha = 0.15f)
                    folded -> Color.White.copy(alpha = 0.55f)
                    else -> Color.White.copy(alpha = 0.88f)
                }
            )
            .border(
                width = if (isHighlighted) 2.dp else 0.dp,
                color = if (isHighlighted) playerColor else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (folded) Color.Gray.copy(0.15f) else playerColor.copy(0.85f))
        ) {
            Icon(
                imageVector = PlayerIcon.getIconForName(player.iconName),
                contentDescription = null,
                tint = if (folded) Color.Gray.copy(0.5f) else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Name + status label
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = player.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (folded) Color.Gray else Color.Unspecified
            )
            if (folded) {
                Text(text = "Folded", fontSize = 12.sp, color = Color.Gray)
            }
        }

        // Bid amount or fold icon
        if (folded) {
            Icon(
                imageVector = Icons.Default.BackHand,
                contentDescription = null,
                tint = Color.Gray.copy(alpha = 0.4f),
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = "${bid ?: 0}",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) playerColor else MaterialTheme.colorScheme.onBackground
            )
        }

        // Crown for winner
        if (isHighlighted) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFFFC107),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}