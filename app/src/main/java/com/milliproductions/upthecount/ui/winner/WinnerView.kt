package com.milliproductions.upthecount.ui.winner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.models.Player
import com.milliproductions.upthecount.models.PlayerIcon
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.ConfettiView
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.ui.components.Squiggle
import com.milliproductions.upthecount.viewmodels.GameViewModel

@Composable
fun WinnerView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val players by vm.players.collectAsStateWithLifecycle()

    // Dynamic, reactive sorting (Equivalent to SwiftUI sortedPlayers)
    val sortedPlayers = players.sortedByDescending { it.score }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // 🎨 Background
        PlayfulBackground()

        // 🎉 Confetti overlay
        ConfettiView()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // 🏆 Header / Title Block
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Squiggle(color = TagColor.pastelPink, modifier = Modifier.size(60.dp, 40.dp))
                Text(
                    text = "Winner!",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // 🥇🥈🥉 Top 3 Podium
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {
                // 2nd Place (Silver)
                if (sortedPlayers.size > 1) {
                    PodiumPlayer(
                        player = sortedPlayers[1],
                        rank = 2,
                        podiumHeight = 100.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                }

                // 1st Place (Gold)
                if (sortedPlayers.isNotEmpty()) {
                    PodiumPlayer(
                        player = sortedPlayers[0],
                        rank = 1,
                        podiumHeight = 140.dp
                    )
                }

                // 3rd Place (Bronze)
                if (sortedPlayers.size > 2) {
                    Spacer(modifier = Modifier.width(16.dp))
                    PodiumPlayer(
                        player = sortedPlayers[2],
                        rank = 3,
                        podiumHeight = 80.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (sortedPlayers.size > 3) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sortedPlayers.drop(3).forEachIndexed { index, player ->
                        val playerColor = TagColor.fromName(player.colorName)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Avatar
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(playerColor.copy(alpha = 0.9f))
                            ) {
                                Icon(
                                    imageVector = PlayerIcon.getIconForName(player.iconName),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Name
                            Text(
                                text = player.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )

                            // Score
                            Text(
                                text = "${player.score}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1.5f))

            // 🔁 Back to Start Button
            PrimaryButton(
                title = "Back to Start",
                onClick = { vm.resetGame() },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// MARK: - Podium Player Component

@Composable
private fun PodiumPlayer(
    player: Player,
    rank: Int,
    podiumHeight: Dp
) {
    val playerColor = TagColor.fromName(player.colorName)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 🏆 Rank Icon
        Icon(
            imageVector = getRankIcon(rank),
            contentDescription = "Rank $rank",
            tint = Color(0xFFFFD700), // Gold/Yellow tint
            modifier = Modifier.size(32.dp)
        )

        // 👤 Player Avatar with color background
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(playerColor)
            )
            Icon(
                imageVector = PlayerIcon.getIconForName(player.iconName),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        // Name
        Text(
            text = player.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        // Score
        Text(
            text = "${player.score}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        // 🧱 Podium block
        Box(
            modifier = Modifier
                .size(width = 70.dp, height = podiumHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(playerColor)
        )
    }
}

// MARK: - Rank Icon Mapping Helper

private fun getRankIcon(rank: Int): ImageVector {
    return when (rank) {
        1 -> Icons.Default.EmojiEvents   // "trophy.fill"
        2 -> Icons.Default.MilitaryTech  // "medal.fill"
        3 -> Icons.Default.MilitaryTech  // "medal" (Using MilitaryTech as standard fallback)
        else -> Icons.Default.Star       // "circle" standard fallback
    }
}