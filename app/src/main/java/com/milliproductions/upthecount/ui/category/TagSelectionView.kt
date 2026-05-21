package com.milliproductions.upthecount.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.RemoveCircle
import com.milliproductions.upthecount.data.CategoryStore
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.ui.components.Squiggle
import com.milliproductions.upthecount.viewmodels.GameViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagSelectionView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTags by vm.selectedTags.collectAsStateWithLifecycle()
    val allTags = CategoryStore.shared.allTags
    val allSelected = selectedTags.size == allTags.size

    val scrollState = rememberScrollState()

    // Filter math (Equivalent to SwiftUI computed property)
    val matchingCount = CategoryStore.shared.all.count { category ->
        category.tags.any { selectedTags.contains(it) }
    }

    // Default initializer to match SwiftUI's .onAppear
    LaunchedEffect(Unit) {
        if (selectedTags.isEmpty()) {
            vm.selectAllTags(allTags)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ✨ Header Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Squiggle(color = TagColor.pastelPink, modifier = Modifier.size(60.dp, 40.dp))
                Text(
                    text = "Choose Categories",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Select the topics you want in this game.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }

            // 🌀 Scrollable Flow of Custom Chips
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Centered Tag Chips
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center, // Handles CenteredFlowLayout behavior
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allTags.forEach { tag ->
                        val isSelected = selectedTags.contains(tag)
                        val chipColor = TagColor.color(tag)

                        TagChip(
                            label = tag,
                            color = chipColor,
                            isSelected = isSelected,
                            onClick = { vm.toggleTag(tag) },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                // Select / Deselect All Capsule Button
                Button(
                    onClick = {
                        if (allSelected) {
                            allTags.firstOrNull()?.let { vm.selectSingleTag(it) }
                        } else {
                            vm.selectAllTags(allTags)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.8f)
                    ),
                    shape = CircleShape,
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = if (allSelected) "Deselect All" else "Select All",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 📦 Availability Counter Pill
            val unitLabel = if (matchingCount == 1) "category" else "categories"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Layers, // Matches "square.stack.fill"
                    contentDescription = null,
                    tint = TagColor.pastelBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$matchingCount $unitLabel available",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Number of rounds",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )

                val rounds by vm.maxRounds.collectAsStateWithLifecycle()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveCircle,
                        contentDescription = null,
                        tint = TagColor.pastelBlue,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { vm.decreaseRounds() }
                    )

                    Text(
                        text = "$rounds",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )

                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = null,
                        tint = TagColor.pastelBlue,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { vm.increaseRounds() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ▶️ Start Game Action Button
            PrimaryButton(
                title = "Let's Play!",
                onClick = { vm.startFirstRound() },
                enabled = matchingCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
    }
}

// MARK: - TagChip Composable

@Composable
private fun TagChip(
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) color else color.copy(alpha = 0.12f)
    val contentColor = if (isSelected) Color.White else color

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .border(
                width = 1.5.dp,
                color = color.copy(alpha = if (isSelected) 0f else 0.4f),
                shape = CircleShape
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}