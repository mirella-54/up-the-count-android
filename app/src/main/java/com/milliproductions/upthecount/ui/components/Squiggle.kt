package com.milliproductions.upthecount.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.milliproductions.upthecount.ui.TagColor

@Composable
fun Squiggle(
    modifier: Modifier = Modifier,
    color: Color = TagColor.pastelPink
) {
    // We remove the hardcoded .size(100.dp) from here.
    // This allows the 'modifier' passed from CategoryView (size(60.dp, 12.dp))
    // to actually take effect!
    Icon(
        imageVector = Icons.Default.Gesture,
        contentDescription = null,
        tint = color,
        modifier = modifier
    )
}