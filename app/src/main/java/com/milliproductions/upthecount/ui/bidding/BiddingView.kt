package com.milliproductions.upthecount.ui.bidding

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.models.BiddingState
import com.milliproductions.upthecount.models.Player
import com.milliproductions.upthecount.models.PlayerIcon
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.CategoryTypeBadge
import com.milliproductions.upthecount.ui.components.DifficultyBadge
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.viewmodels.GameViewModel
import kotlin.math.min
import com.milliproductions.upthecount.ui.components.repeatWhilePressed

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun BiddingView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val biddingState by vm.biddingState.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()
    val currentRound by vm.currentRound.collectAsStateWithLifecycle()
    val currentRoundNumber by vm.currentRoundNumber.collectAsStateWithLifecycle()

    var showingHandoff by remember { mutableStateOf(true) }
    var currentBidAmount by remember { mutableIntStateOf(1) }

    val colors = listOf(
        TagColor.pastelBlue, TagColor.pastelGreen,
        TagColor.pastelOrange, TagColor.pastelPink, TagColor.pastelYellow
    )

    val currentPlayerIndex = biddingState?.currentPlayerIndex ?: 0
    val currentPlayer = players.getOrNull(currentPlayerIndex)
    val playerColor = colors[currentPlayerIndex % colors.size]

    fun getColor(index: Int): Color = colors[index % colors.size]

    val bidCeiling = currentRound?.category?.totalCount
    val atMaxBid = bidCeiling != null && currentBidAmount >= bidCeiling

    // Side effect to reset bid amount when turn changes
    LaunchedEffect(currentPlayerIndex) {
        if (biddingState != null) {
            val minBid = biddingState?.minimumBid ?: 1
            currentBidAmount = if (bidCeiling != null) min(minBid, bidCeiling) else minBid
            showingHandoff = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        AnimatedContent(
            targetState = showingHandoff,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn(animationSpec = tween(150)))
                    .togetherWith(slideOutHorizontally { -it } + fadeOut(animationSpec = tween(0)))
            },
            label = "HandoffTransition"
        ) { targetShowingHandoff ->
            if (targetShowingHandoff) {
                HandoffScreen(
                    currentPlayer = currentPlayer,
                    playerColor = playerColor,
                    categoryName = currentRound?.category?.name ?: "",
                    players = players,
                    biddingState = biddingState,
                    getColor = ::getColor,
                    onReady = { showingHandoff = false }
                )
            } else {
                BiddingScreen(
                    vm = vm,
                    currentPlayer = currentPlayer,
                    playerColor = playerColor,
                    currentRoundNumber = currentRoundNumber,
                    biddingState = biddingState,
                    getColor = ::getColor,
                    bidCeiling = bidCeiling,
                    currentBidAmount = currentBidAmount,
                    atMaxBid = atMaxBid,
                    onMinusClick = {
                        val minBid = biddingState?.minimumBid ?: 1
                        if (currentBidAmount > minBid) currentBidAmount -= 1
                    },
                    onPlusClick = {
                        if (bidCeiling != null) {
                            if (currentBidAmount < bidCeiling) currentBidAmount += 1
                        } else {
                            currentBidAmount += 1
                        }
                    },
                    onPlaceBid = {
                        // 🎯 POPUP REMOVED: Now finishes bidding immediately even if at max bid
                        showingHandoff = true
                        vm.placeBid(currentBidAmount)
                    },
                    onFoldClick = {
                        showingHandoff = true
                        vm.fold()
                    }
                )
            }
        }
    }
}

@Composable
fun HandoffScreen(
    currentPlayer: Player?,
    playerColor: Color,
    categoryName: String,
    players: List<Player>,
    biddingState: BiddingState?,
    getColor: (Int) -> Color,
    onReady: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(bottom = 28.dp)) {
            Box(modifier = Modifier.size(200.dp).clip(CircleShape).background(playerColor.copy(alpha = 0.12f)))
            Box(modifier = Modifier.size(148.dp).clip(CircleShape).background(playerColor.copy(alpha = 0.22f)))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp).clip(CircleShape).background(playerColor.copy(alpha = 0.9f))) {
                currentPlayer?.let {
                    Icon(
                        imageVector = PlayerIcon.getIconForName(it.iconName),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Pass the phone to", fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Text(currentPlayer?.name ?: "Player", fontSize = 44.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (categoryName.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.88f)).border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(50)).padding(horizontal = 18.dp, vertical = 11.dp)
            ) {
                Icon(Icons.Default.LocalOffer, null, tint = playerColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(categoryName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        PlayerRosterRow(players, biddingState, getColor, modifier = Modifier.padding(bottom = 24.dp))

        Button(
            onClick = onReady,
            colors = ButtonDefaults.buttonColors(containerColor = playerColor),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("I'm Ready!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ArrowCircleRight, null, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(modifier = Modifier.height(70.dp))
    }
}

@Composable
fun BiddingScreen(
    vm: GameViewModel,
    currentPlayer: Player?,
    playerColor: Color,
    currentRoundNumber: Int,
    biddingState: BiddingState?,
    getColor: (Int) -> Color,
    bidCeiling: Int?,
    currentBidAmount: Int,
    atMaxBid: Boolean,
    onMinusClick: () -> Unit,
    onPlusClick: () -> Unit,
    onPlaceBid: () -> Unit,
    onFoldClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val currentRound by vm.currentRound.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        PlayerHeaderBar(currentPlayer, playerColor, currentRoundNumber)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            currentRound?.category?.let {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.88f))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(it.difficulty)
                    Spacer(modifier = Modifier.width(8.dp))
                    CategoryTypeBadge(it.type)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            it.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (it.totalCount != null) {
                            Text(
                                text = "Max bid: ${it.totalCount}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            CurrentHighestBidCard(biddingState, players, getColor)
            PlayerRosterCard(players, biddingState, getColor)
            BidStepperCard(biddingState, playerColor, currentBidAmount, bidCeiling, atMaxBid, onMinusClick, onPlusClick, onPlaceBid)

            val canFold = biddingState?.openingBidPlaced ?: false
            Button(
                onClick = onFoldClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.85f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(
                    Icons.Default.BackHand,
                    null,
                    tint = Color.DarkGray
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Fold",
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun PlayerHeaderBar(
    currentPlayer: Player?,
    playerColor: Color,
    currentRoundNumber: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(playerColor)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        currentPlayer?.let { player ->
            Box(contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
                Icon(imageVector = PlayerIcon.getIconForName(player.iconName), contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = player.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                Text(text = "Your turn to bid", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Surface(shape = CircleShape, color = Color.White) {
            Text(
                text = "Round $currentRoundNumber",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = playerColor
            )
        }
    }
}

@Composable
fun CurrentHighestBidCard(
    biddingState: BiddingState?,
    players: List<Player>,
    getColor: (Int) -> Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.88f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Current highest bid",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )

        val openingPlaced = biddingState?.openingBidPlaced == true
        val bidderIndex = biddingState?.currentHighestBidderIndex

        if (openingPlaced && bidderIndex != null && bidderIndex < players.size) {
            val bidder = players[bidderIndex]
            val bidderColor = getColor(bidderIndex)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(bidderColor.copy(alpha = 0.15f))
                    )
                    Icon(
                        imageVector = PlayerIcon.getIconForName(bidder.iconName),
                        contentDescription = null,
                        tint = bidderColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = bidder.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${biddingState.currentHighestBid}",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = bidderColor
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QuestionMark,
                    contentDescription = null,
                    tint = Color.Gray
                )
                Text(
                    text = "No bid yet — you go first!",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun PlayerRosterCard(
    players: List<Player>,
    biddingState: BiddingState?,
    getColor: (Int) -> Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.88f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Bidding status",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            players.forEachIndexed { index, player ->
                val isActive = biddingState?.activePlayers?.contains(index) ?: true
                val isCurrent = biddingState?.currentPlayerIndex == index
                val playerColor = getColor(index)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isActive) playerColor else Color.Gray.copy(alpha = 0.18f))
                                .border(
                                    width = if (isCurrent) 3.dp else 0.dp,
                                    color = if (isCurrent) playerColor else Color.Transparent,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = PlayerIcon.getIconForName(player.iconName),
                                contentDescription = null,
                                tint = if (isActive) Color.White else Color.Gray.copy(alpha = 0.5f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (!isActive) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                    Text(
                        text = player.name,
                        fontSize = 12.sp,
                        color = if (isActive) Color.Unspecified else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun BidStepperCard(
    biddingState: BiddingState?,
    playerColor: Color,
    currentBidAmount: Int,
    bidCeiling: Int?,
    atMaxBid: Boolean,
    onMinusClick: () -> Unit,
    onPlusClick: () -> Unit,
    onPlaceBid: () -> Unit
) {
    val minBidLimit = biddingState?.minimumBid ?: 1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.88f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Your bid",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            IconButton(
                onClick = onMinusClick,
                enabled = currentBidAmount > minBidLimit,
                modifier = Modifier
                    .size(48.dp)
                    .repeatWhilePressed(
                        onRepeat = {
                            if (currentBidAmount > minBidLimit) onMinusClick()
                        }
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.RemoveCircle,
                    contentDescription = null,
                    tint = if (currentBidAmount > minBidLimit) playerColor else Color.Gray.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = "$currentBidAmount",
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.widthIn(min = 110.dp),
                textAlign = TextAlign.Center
            )

            IconButton(
                onClick = onPlusClick,
                enabled = !atMaxBid,
                modifier = Modifier
                    .size(48.dp)
                    .repeatWhilePressed(
                        onRepeat = {
                            if (!atMaxBid) onPlusClick()
                        }
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = null,
                    tint = if (!atMaxBid) playerColor else Color.Gray.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (biddingState?.openingBidPlaced == true) {
                Text(
                    text = "Must be at least $minBidLimit",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            if (atMaxBid && bidCeiling != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Yellow.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = TagColor.pastelYellow
                    )
                    Text(
                        text = "Maximum! Bidding all $bidCeiling answers",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE5A900)
                    )
                }
            }
        }

        Button(
            onClick = onPlaceBid,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (atMaxBid) Color(0xFFFFC107) else playerColor
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Place Bid",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (atMaxBid) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerRosterRow(
    players: List<Player>,
    biddingState: BiddingState?,
    getColor: (Int) -> Color,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.82f))
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        players.forEachIndexed { index, player ->
            val isActive = biddingState?.activePlayers?.contains(index) ?: true
            val isCurrent = biddingState?.currentPlayerIndex == index
            val playerColor = getColor(index)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isActive) playerColor else Color.Gray.copy(alpha = 0.18f))
                        .border(
                            width = if (isCurrent) 3.dp else 0.dp,
                            color = if (isCurrent) playerColor else Color.Transparent,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = PlayerIcon.getIconForName(player.iconName),
                        contentDescription = null,
                        tint = if (isActive) Color.White else Color.Gray.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = player.name,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isActive) Color.Unspecified else Color.Gray
                )
            }
        }
    }
}