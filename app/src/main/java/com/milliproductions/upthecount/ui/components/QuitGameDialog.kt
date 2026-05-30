package com.milliproductions.upthecount.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.viewmodels.GameViewModel

/**
 * Drop-in back/quit button for any in-game screen.
 * Shows a confirmation dialog before resetting all game state.
 */
@Composable
fun QuitGameButton(
    vm: GameViewModel,
    modifier: Modifier = Modifier,
    tint: Color = Color.DarkGray,
    background: Color = Color.White.copy(alpha = 0.9f)
) {
    var showDialog by remember { mutableStateOf(false) }

    IconButton(
        onClick = { showDialog = true },
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(background)
    ) {
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Quit game",
            tint = tint
        )
    }

    if (showDialog) {
        QuitGameDialog(
            onConfirm = {
                showDialog = false
                vm.resetGame()
            },
            onDismiss = { showDialog = false }
        )
    }
}

/**
 * Confirmation dialog shown before quitting an in-progress game.
 * Warns the user that all round progress will be lost.
 */
@Composable
fun QuitGameDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .padding(28.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Icon
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(TagColor.pastelPink.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsScore,
                        contentDescription = null,
                        tint = TagColor.pastelPink,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Title
                Text(
                    text = "Quit the game?",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                // Body
                Text(
                    text = "This will end the current game and delete all round progress.",
                    fontSize = 15.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Buttons
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TagColor.pastelPink
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Yes, quit",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.DarkGray,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = Color.Gray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Keep playing",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}