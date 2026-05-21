package com.milliproductions.upthecount.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.data.CategoryStore
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.CategoryTypeBadge
import com.milliproductions.upthecount.ui.components.DifficultyBadge
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.ui.components.Squiggle
import com.milliproductions.upthecount.viewmodels.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun CategoryView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val currentRound by vm.currentRound.collectAsStateWithLifecycle()
    val category = currentRound?.category

    var isSpinning by remember { mutableStateOf(true) }
    var displayedCategory by remember { mutableStateOf("") }
    var ghostCategories by remember { mutableStateOf(listOf<String>()) }

    // The whole spin animation runs inside this LaunchedEffect.
    // Keyed on category.id, so every reroll restarts the animation.
    // When the key changes, Compose cancels the running coroutine
    // and starts a fresh one — no orphaned timers.
    LaunchedEffect(category?.id) {
        android.util.Log.d("Reroll", "SPIN: ${category?.name} (id=${category?.id})")
        val targetName = category?.name ?: return@LaunchedEffect

        isSpinning = true
        displayedCategory = ""
        ghostCategories = randomGhosts(5)

        val totalTicks = 18
        for (tick in 1..totalTicks) {
            delay(90)
            when {
                tick >= totalTicks -> {
                    displayedCategory = targetName
                    isSpinning = false
                }
                tick >= totalTicks - 3 -> {
                    displayedCategory = targetName
                    ghostCategories = randomGhosts(5)
                }
                else -> {
                    displayedCategory = randomCategoryName(excluding = targetName)
                    ghostCategories = randomGhosts(5)
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 🔙 Back
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(
                    onClick = { vm.navigateTo(GameViewModel.GameScreen.SETUP) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.DarkGray)
                }
            }

            // ✨ Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Squiggle(color = TagColor.pastelPink, modifier = Modifier.size(60.dp, 40.dp))
                Text("This Round's Category", fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(
                    "Discuss amongst yourselves — then start bidding!",
                    fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center
                )
            }

            // 🎡 Category Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(TagColor.pastelBlue.copy(alpha = 0.8f))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Status row — "Spinning..." pill OR badge row
                    Box(
                        modifier = Modifier.height(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSpinning) {
                            Text(
                                text = "Spinning...",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TagColor.pastelBlue)
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        } else if (category != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DifficultyBadge(difficulty = category.difficulty)
                                CategoryTypeBadge(type = category.type)
                                category.tags.forEach { tag ->
                                    TagBadge(label = tag, color = TagColor.color(tag))
                                }
                            }
                        }
                    }

                    // Cream content card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(TagColor.cream)
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Squiggle(color = TagColor.pastelGreen, modifier = Modifier.size(50.dp, 30.dp))
                            Spacer(modifier = Modifier.height(8.dp))

                            if (isSpinning) {
                                ghostCategories.take(3).forEach { name ->
                                    GhostText(name)
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }

                            Text(
                                text = displayedCategory,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            if (isSpinning) {
                                ghostCategories.drop(3).take(2).forEach { name ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    GhostText(name)
                                }
                            }

                            if (!isSpinning && category != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = Color.LightGray.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    category.totalCount?.let { total ->
                                        InfoChip(icon = Icons.Default.List, text = "$total answers", tint = Color.Gray)
                                    }
                                    if (category.hasSweepBonus) {
                                        InfoChip(
                                            icon = Icons.Default.Star,
                                            text = "Sweep bonus",
                                            tint = TagColor.pastelYellow,
                                            iconTint = TagColor.pastelYellow
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 🔄 Spin Again — only shown after the spin settles
            if (!isSpinning) {
                Button(
                    onClick = { vm.rerollCategory() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.85f)),
                    shape = CircleShape,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                        Text("Spin Again", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    }
                }
            } else {
                // Reserve the same vertical space so the layout doesn't jump
                Spacer(modifier = Modifier.height(60.dp))
            }

            PrimaryButton(
                title = "Start Bidding!",
                onClick = { vm.startBidding() },
                enabled = !isSpinning,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GhostText(name: String) {
    Text(
        text = name,
        fontSize = 14.sp,
        color = Color.Gray.copy(alpha = 0.35f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color,
    iconTint: Color = tint
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        Text(text = text, fontSize = 12.sp, color = tint)
    }
}

@Composable
fun TagBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.9f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

private fun randomCategoryName(excluding: String): String =
    CategoryStore.shared.all
        .map { it.name }
        .filter { it != excluding }
        .randomOrNull() ?: excluding

private fun randomGhosts(count: Int): List<String> =
    CategoryStore.shared.all
        .map { it.name }
        .shuffled()
        .take(count)