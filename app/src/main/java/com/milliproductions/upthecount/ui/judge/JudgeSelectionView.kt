package com.milliproductions.upthecount.ui.judge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.viewmodels.GameViewModel
import com.milliproductions.upthecount.models.PlayerIcon
import androidx.compose.ui.text.style.TextAlign

@Composable
fun JudgeSelectionView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val currentRound by vm.currentRound.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()

    val colors = listOf(
        TagColor.pastelBlue, TagColor.pastelGreen,
        TagColor.pastelOrange, TagColor.pastelPink, TagColor.pastelYellow
    )

    val judgeIndex = currentRound?.judgeIndex
    val judge = judgeIndex?.let { players.getOrNull(it) }
    val judgeColor = judgeIndex?.let { colors[it % colors.size] } ?: TagColor.pastelBlue

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                // 🎯 Added statusBarsPadding to prevent overlap with camera hole
                .statusBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // 👑 Title
            Text(
                text = "Judge Selected",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // 🎯 Judge Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    // 🎯 CHANGED: Using heightIn instead of a hard height
                    // This prevents clipping on smaller screens or long names
                    .heightIn(min = 260.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(judgeColor.copy(alpha = 0.8f))
                    .padding(24.dp), // Slightly more padding for breath
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp) // Slightly tighter spacing
                ) {
                    if (judge != null) {
                        // Avatar
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                            )
                            Icon(
                                imageVector = PlayerIcon.getIconForName(judge.iconName),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                        }

                        // Name
                        Text(
                            text = judge.name,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        // Role Label
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "is the Judge this round",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.95f),
                                // 🎯 Added MaxLines and Overflow to be safe
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 📱 Instruction
            Text(
                text = "Pass the phone to the judge.",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 24.dp)
            )

            Spacer(modifier = Modifier.weight(1.2f))

            // ▶️ Continue / Start Round Button
            PrimaryButton(
                title = "Start Round",
                onClick = { vm.startCounting() },
                modifier = Modifier.fillMaxWidth()
            )

            // 🎯 Added small bottom spacer for navigation bar clearance
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}