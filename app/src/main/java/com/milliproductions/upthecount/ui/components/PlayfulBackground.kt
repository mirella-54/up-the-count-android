package com.milliproductions.upthecount.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.milliproductions.upthecount.ui.TagColor

// Define a cream color matching your SwiftUI app theme
val Cream: Color
    get() = Color(0xFFF6F1E8)

@Composable
fun PlayfulBackground(modifier: Modifier = Modifier) {
    // BoxWithConstraints acts exactly like GeometryReader
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        val width = maxWidth
        val height = maxHeight

        // MARK: - TOP AREA
        ConfettiDot(x = 0.15f, y = 0.12f, size = 10.dp, color = TagColor.pastelPink, parentWidth = width, parentHeight = height)
        ConfettiDot(x = 0.85f, y = 0.15f, size = 8.dp, color = TagColor.pastelBlue, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.20f, y = 0.20f, width = 20.dp, angle = 20f, color = TagColor.pastelYellow, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.80f, y = 0.22f, width = 24.dp, angle = -30f, color = TagColor.pastelGreen, parentWidth = width, parentHeight = height)
        ConfettiDot(x = 0.50f, y = 0.08f, size = 6.dp, color = TagColor.pastelOrange, parentWidth = width, parentHeight = height)

        // MARK: - MID AREA
        ConfettiDot(x = 0.10f, y = 0.35f, size = 10.dp, color = TagColor.pastelBlue, parentWidth = width, parentHeight = height)
        ConfettiDot(x = 0.90f, y = 0.38f, size = 10.dp, color = TagColor.pastelPink, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.25f, y = 0.40f, width = 26.dp, angle = 45f, color = TagColor.pastelOrange, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.75f, y = 0.42f, width = 22.dp, angle = -20f, color = TagColor.pastelYellow, parentWidth = width, parentHeight = height)
        ConfettiDot(x = 0.50f, y = 0.45f, size = 8.dp, color = TagColor.pastelGreen, parentWidth = width, parentHeight = height)

        // MARK: - LOWER MID
        ConfettiDot(x = 0.20f, y = 0.60f, size = 8.dp, color = TagColor.pastelYellow, parentWidth = width, parentHeight = height)
        ConfettiDot(x = 0.80f, y = 0.62f, size = 8.dp, color = TagColor.pastelOrange, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.35f, y = 0.65f, width = 20.dp, angle = -40f, color = TagColor.pastelPink, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.65f, y = 0.68f, width = 20.dp, angle = 30f, color = TagColor.pastelBlue, parentWidth = width, parentHeight = height)

        // MARK: - BOTTOM AREA
        ConfettiDot(x = 0.15f, y = 0.82f, size = 10.dp, color = TagColor.pastelGreen, parentWidth = width, parentHeight = height)
        ConfettiDot(x = 0.85f, y = 0.85f, size = 10.dp, color = TagColor.pastelPink, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.30f, y = 0.88f, width = 24.dp, angle = 15f, color = TagColor.pastelOrange, parentWidth = width, parentHeight = height)
        ConfettiLine(x = 0.70f, y = 0.90f, width = 24.dp, angle = -15f, color = TagColor.pastelYellow, parentWidth = width, parentHeight = height)
        ConfettiDot(x = 0.50f, y = 0.92f, size = 6.dp, color = TagColor.pastelBlue, parentWidth = width, parentHeight = height)
    }
}

// MARK: - Components

@Composable
fun ConfettiDot(
    x: Float,
    y: Float,
    size: Dp,
    color: Color,
    parentWidth: Dp,
    parentHeight: Dp
) {
    Box(
        modifier = Modifier
            // Offset positioning subtracts half the element size to center it on the coordinates
            .offset(
                x = (parentWidth * x) - (size / 2),
                y = (parentHeight * y) - (size / 2)
            )
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.7f))
    )
}

@Composable
fun ConfettiLine(
    x: Float,
    y: Float,
    width: Dp,
    angle: Float,
    color: Color,
    parentWidth: Dp,
    parentHeight: Dp
) {
    val height = 6.dp
    Box(
        modifier = Modifier
            .offset(
                x = (parentWidth * x) - (width / 2),
                y = (parentHeight * y) - (height / 2)
            )
            .size(width = width, height = height)
            .rotate(angle)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
    )
}