package com.milliproductions.upthecount.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> FlowLayout(
    data: Collection<T>,
    modifier: Modifier = Modifier,
    spacing: Dp = 8.dp,
    content: @Composable (T) -> Unit
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        // Automatically handles spacing between items in a row
        horizontalArrangement = Arrangement.spacedBy(spacing),
        // Automatically handles spacing between rows when wrapping
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        data.forEach { item ->
            content(item)
        }
    }
}