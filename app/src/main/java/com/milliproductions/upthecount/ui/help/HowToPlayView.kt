package com.milliproductions.upthecount.ui.help

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.milliproductions.upthecount.models.Difficulty
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.ui.components.Squiggle
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.viewmodels.GameViewModel

@Composable
fun HowToPlayView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 🔙 Back Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(
                    onClick = { vm.navigateTo(GameViewModel.GameScreen.START) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.DarkGray
                    )
                }
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ✨ Title Header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Squiggle(color = TagColor.pastelPink, modifier = Modifier.size(60.dp, 12.dp))
                    Text(
                        text = "How to Play",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // 📦 Steps / Instruction Cards Stack
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    InstructionCard(
                        icon = Icons.Default.Groups,
                        color = TagColor.pastelBlue,
                        title = "Add Players",
                        text = "Add everyone who's playing before starting. The more the merrier!"
                    )

                    InstructionCard(
                        icon = Icons.Default.AutoAwesome,
                        color = TagColor.pastelPink,
                        title = "Get a Category",
                        text = "A random category is revealed each round, from Countries in Africa to Types of Pasta."
                    )

                    InstructionCard(
                        icon = Icons.Default.CheckCircle,
                        color = TagColor.pastelGreen,
                        title = "Verified vs. Social",
                        text = "Verified categories have a fixed answer list and the app checks your answers. Social categories are judged by the group."
                    )

                    InstructionCard(
                        icon = Icons.Default.VisibilityOff,
                        color = TagColor.pastelOrange,
                        title = "Secret Bidding",
                        text = "Each player secretly bids how many answers they think they can name. Pass the phone around and make sure that no one sees anyone else's bid! You can also fold if you'd rather sit this round out."
                    )

                    InstructionCard(
                        icon = Icons.Default.Casino,
                        color = TagColor.pastelPink,
                        title = "Bids Revealed",
                        text = "Once everyone has bid, the highest bid is revealed. If two or more players tied for the highest bid, the app randomly picks one of them to go."
                    )

                    InstructionCard(
                        icon = Icons.Default.Gavel,
                        color = TagColor.pastelYellow,
                        title = "The Judge",
                        text = "Once the winner is decided, a judge is randomly chosen from the remaining players to monitor the round and confirm the answers."
                    )

                    InstructionCard(
                        icon = Icons.Default.TouchApp,
                        color = TagColor.pastelGreen,
                        title = "Start Naming!",
                        text = "The winning bidder names answers out loud. For Verified categories, the judge searches and taps each one to confirm it. For Social categories, the judge taps Correct or Wrong for each answer called out."
                    )

                    InstructionCard(
                        icon = Icons.Default.Star,
                        color = TagColor.pastelBlue,
                        title = "Sweep Bonus",
                        text = "On a Verified category, if the naming player manages to name every single answer, they earn double points for that round!"
                    )

                    ScoringCard()

                    InstructionCard(
                        icon = Icons.Default.EmojiEvents,
                        color = TagColor.pastelOrange,
                        title = "Win the Game",
                        text = "After 10 rounds, the player with the highest score wins. Scores can go negative, so think carefully before you bid big!"
                    )

                    PrimaryButton(
                        title = "Start Game",
                        onClick = { vm.startGame() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// MARK: - Scoring Card Component

@Composable
private fun ScoringCard() {
    val rows = listOf(
        Pair(Difficulty.EASY, 10),
        Pair(Difficulty.MEDIUM, 15),
        Pair(Difficulty.HARD, 20),
        Pair(Difficulty.EXPERT, 30)
    )

    val getDifficultyColor: (Difficulty) -> Color = { difficulty ->
        when (difficulty) {
            Difficulty.EASY -> TagColor.pastelGreen
            Difficulty.MEDIUM -> TagColor.pastelYellow
            Difficulty.HARD -> TagColor.pastelOrange
            Difficulty.EXPERT -> TagColor.pastelPink
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TagColor.pastelBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Exposure,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "Scoring",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Hit your bid and you score. Miss it and you lose the same amount. The harder the category, the higher the stakes.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

        // Grid Headers
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Difficulty",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Hit bid",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp)
            )
            Text(
                text = "Miss bid",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp)
            )
            Text(
                text = "Sweep",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp)
            )
        }

        // Data Rows
        rows.forEach { (difficulty, pts) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Difficulty Badge
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = difficulty.rawValue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(getDifficultyColor(difficulty).copy(alpha = 0.85f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "+$pts",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TagColor.pastelGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(64.dp)
                )

                Text(
                    text = "−$pts",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TagColor.pastelPink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(64.dp)
                )

                Text(
                    text = "+${pts * 2}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5A900),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(64.dp)
                )
            }
        }
    }
}

// MARK: - Instruction Card Component

@Composable
private fun InstructionCard(
    icon: ImageVector,
    color: Color,
    title: String,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = text,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}