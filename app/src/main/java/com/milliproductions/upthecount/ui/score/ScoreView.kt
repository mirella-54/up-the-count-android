package com.milliproductions.upthecount.ui.score

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.models.PlayerIcon
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.Squiggle
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.viewmodels.GameViewModel
import kotlinx.coroutines.delay
import androidx.compose.runtime.collectAsState

@Composable
fun ScoreView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val players by vm.players.collectAsStateWithLifecycle()
    val currentRoundNumber by vm.currentRoundNumber.collectAsStateWithLifecycle()
    val maxRounds = vm.maxRounds
    val maxRoundsText = maxRounds.collectAsState().value


    // 🎯 Animation Stages
    var showPointsBadge by remember { mutableStateOf(false) }
    var showNewScores by remember { mutableStateOf(false) }
    var sortByNewScores by remember { mutableStateOf(false) }

    // 🎯 Logic: First sort by OLD scores, then flip to NEW scores
    val displayedPlayers = remember(players, sortByNewScores) {
        if (!sortByNewScores) {
            // Sort by what the score WAS before this round
            players.sortedByDescending { it.score - it.lastPointsEarned }
        } else {
            // Sort by current actual score
            players.sortedByDescending { it.score }
        }
    }

    // 🎭 The Choreography Timeline
    LaunchedEffect(Unit) {
        delay(500)
        showPointsBadge = true // 1. Show "+10"
        delay(800)
        showNewScores = true   // 2. Roll numbers 50 -> 60
        delay(1000)
        sortByNewScores = true // 3. Swap the rows
    }

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 🏆 Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 20.dp, bottom = 24.dp)
            ) {
                Squiggle(color = TagColor.pastelPink, modifier = Modifier.size(60.dp, 12.dp))
                Text("Scores", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("Round $currentRoundNumber / $maxRoundsText", fontSize = 16.sp, color = Color.Gray)
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                // 🎯 key = player.id is MANDATORY for the swapping animation to work
                items(items = displayedPlayers, key = { it.id }) { player ->
                    val playerColor = TagColor.fromName(player.colorName)

                    Row(
                        modifier = Modifier
                            // 🎯 THE SWAP: This animates the row moving to its new index
                            .animateItem(
                                placementSpec = spring(
                                    dampingRatio = 0.8f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(playerColor)
                        ) {
                            Icon(
                                imageVector = PlayerIcon.getIconForName(player.iconName),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Player Name
                        Text(
                            text = player.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.weight(1f).padding(start = 12.dp)
                        )

                        // 🎯 POINTS BADGE (+X)
                        if (player.lastPointsEarned != 0) {
                            AnimatedVisibility(
                                visible = showPointsBadge,
                                enter = scaleIn(spring(Spring.DampingRatioLowBouncy)) + fadeIn()
                            ) {
                                Text(
                                    text = if (player.lastPointsEarned > 0) "+${player.lastPointsEarned}" else "${player.lastPointsEarned}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (player.lastPointsEarned > 0) TagColor.pastelGreen else TagColor.pastelPink,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                            }
                        }

                        // 🎯 SCORE ROLLER (50 -> 60)
                        AnimatedContent(
                            targetState = if (showNewScores) player.score else (player.score - player.lastPointsEarned),
                            transitionSpec = {
                                if (targetState > initialState) {
                                    slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
                                } else {
                                    slideInVertically { -it } + fadeIn() togetherWith slideOutVertically { it } + fadeOut()
                                }
                            },
                            label = "RollingScore"
                        ) { displayScore ->
                            Text(
                                text = "$displayScore",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black
                            )
                        }
                    }
                }
            }

            PrimaryButton(
                title = "Next Round",
                onClick = { vm.goToNextRound() },
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            )
        }
    }
}