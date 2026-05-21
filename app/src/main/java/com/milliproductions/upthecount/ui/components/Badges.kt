package com.milliproductions.upthecount.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.milliproductions.upthecount.models.CategoryType
import com.milliproductions.upthecount.models.Difficulty
import com.milliproductions.upthecount.ui.TagColor

@Composable
fun DifficultyBadge(
    difficulty: Difficulty,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (difficulty) {
        Difficulty.EASY -> TagColor.pastelGreen
        Difficulty.MEDIUM -> TagColor.pastelYellow
        Difficulty.HARD -> TagColor.pastelOrange
        Difficulty.EXPERT -> TagColor.pastelPink
    }

    Text(
        text = difficulty.rawValue,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = modifier
            // CircleShape acts as our Capsule() clip
            .clip(CircleShape)
            .background(backgroundColor.copy(alpha = 0.9f))
            // Compose uses density-independent pixels (.dp) instead of raw numbers
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun CategoryTypeBadge(
    type: CategoryType,
    modifier: Modifier = Modifier
) {
    val icon = if (type == CategoryType.sealed) {
        Icons.Default.Verified
    } else {
        Icons.Default.People
    }

    val label = if (type == CategoryType.sealed) "Verified" else "Social"

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.85f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.Gray, // Maps to .secondary foreground
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
    }
}