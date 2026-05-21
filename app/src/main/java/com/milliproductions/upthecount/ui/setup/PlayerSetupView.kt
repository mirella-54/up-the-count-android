package com.milliproductions.upthecount.ui.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.models.Player
import com.milliproductions.upthecount.models.PlayerIcon
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.ui.components.Squiggle
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.ui.components.PlayerRow
import com.milliproductions.upthecount.viewmodels.GameViewModel
import androidx.compose.ui.draw.drawWithContent

@Composable
fun PlayerSetupView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val players by vm.players.collectAsStateWithLifecycle()

    var newPlayerName by remember { mutableStateOf("") }
    var isAddingPlayer by remember { mutableStateOf(false) }

    var showMinPlayersAlert by remember { mutableStateOf(false) }
    var showMaxPlayersAlert by remember { mutableStateOf(false) }
    var showDuplicateNameAlert by remember { mutableStateOf(false) }

    val maxPlayers = 8
    val colorNames = listOf("blue", "green", "orange", "pink", "yellow")

    val scrollState = rememberScrollState()

    // Add Player Logic
    val addPlayerAction: () -> Unit = {
        val trimmedName = newPlayerName.trim()
        if (trimmedName.isNotBlank()) {
            // Check for duplicates (case-insensitive)
            val isDuplicate = players.any { it.name.equals(trimmedName, ignoreCase = true) }

            if (isDuplicate) {
                showDuplicateNameAlert = true
            } else if (players.size >= maxPlayers) {
                showMaxPlayersAlert = true
            } else {
                val usedIcons = players.map { it.iconName }
                val availableIcons = PlayerIcon.all.filter { !usedIcons.contains(it) }

                val icon = availableIcons.randomOrNull()
                    ?: PlayerIcon.all.randomOrNull()
                    ?: "walk"

                val colorName = colorNames[players.size % colorNames.size]

                vm.addPlayer(
                    Player(
                        name = trimmedName,
                        score = 0,
                        iconName = icon,
                        colorName = colorName
                    )
                )
                newPlayerName = ""
                isAddingPlayer = false
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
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

            // ✨ Header Text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Squiggle(color = TagColor.pastelPink, modifier = Modifier.size(60.dp, 40.dp))
                Text(
                    text = "Add Players",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // 👥 Player List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                players.forEach { player ->
                    PlayerRow(
                        player = player,
                        color = TagColor.fromName(player.colorName),
                        onDelete = { vm.removePlayer(player) }
                    )
                }
            }

            // ➕ Add Player Interactive Field / Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isAddingPlayer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = newPlayerName,
                            onValueChange = { newPlayerName = it },
                            placeholder = { Text("Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = Color.LightGray,
                                unfocusedBorderColor = Color.LightGray
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = addPlayerAction,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(TagColor.pastelGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Confirm",
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    val stroke = Stroke(
                        width = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable(enabled = players.size < maxPlayers) {
                                if (players.size >= maxPlayers) {
                                    showMaxPlayersAlert = true
                                } else {
                                    isAddingPlayer = true
                                }
                            }
                            .border(1.dp, Color.Transparent, RoundedCornerShape(20.dp))
                            .drawDashedOutline(stroke, Color.Black.copy(alpha = 0.3f))
                            .background(
                                Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.Black.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "Add Player",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ▶️ Start Game Action Button
            PrimaryButton(
                title = "Let's Play!",
                onClick = {
                    if (players.size < 2) {
                        showMinPlayersAlert = true
                    } else {
                        vm.navigateTo(GameViewModel.GameScreen.TAG_SELECTION)
                    }
                },
                enabled = players.size >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }

        // --- Alert Dialogs ---

        if (showMinPlayersAlert) {
            AlertDialog(
                onDismissRequest = { showMinPlayersAlert = false },
                confirmButton = {
                    TextButton(onClick = { showMinPlayersAlert = false }) {
                        Text("OK")
                    }
                },
                title = { Text("Not enough players") },
                text = { Text("You need at least 2 players to start the game.") }
            )
        }

        if (showMaxPlayersAlert) {
            AlertDialog(
                onDismissRequest = { showMaxPlayersAlert = false },
                confirmButton = {
                    TextButton(onClick = { showMaxPlayersAlert = false }) {
                        Text("OK")
                    }
                },
                title = { Text("Maximum players reached") },
                text = { Text("You can add up to $maxPlayers players.") }
            )
        }

        if (showDuplicateNameAlert) {
            AlertDialog(
                onDismissRequest = { showDuplicateNameAlert = false },
                confirmButton = {
                    TextButton(onClick = { showDuplicateNameAlert = false }) {
                        Text("Got it")
                    }
                },
                title = { Text("Name Taken") },
                text = { Text("Someone is already using that name. Please pick something else!") }
            )
        }
    }
}

// Custom Draw Helper
private fun Modifier.drawDashedOutline(
    stroke: Stroke,
    color: Color
): Modifier = this.drawWithContent {
    drawContent()
    drawRoundRect(
        color = color,
        style = stroke,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx(), 20.dp.toPx())
    )
}