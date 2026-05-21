package com.milliproductions.upthecount.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.milliproductions.upthecount.ui.TagColor
import kotlin.random.Random
import androidx.compose.ui.unit.Dp

@Composable
fun ConfettiView(modifier: Modifier = Modifier) {
    val colors = listOf(
        TagColor.pastelBlue,
        TagColor.pastelGreen,
        TagColor.pastelOrange,
        TagColor.pastelPink,
        TagColor.pastelYellow
    )

    // Remember the configuration parameters across recompositions so they don't jump around
    val confettiCount = 30
    val confettiDataList = remember {
        List(confettiCount) { index ->
            ConfettiData(
                color = colors[index % colors.size],
                // Random horizontal position (percentage of screen width: 0.0 to 1.0)
                xPercent = Random.nextFloat(),
                // Random duration between 2000ms and 4000ms
                durationMillis = Random.nextInt(2000, 4001),
                // Random start delay so they don't all drop at once
                delayMillis = Random.nextInt(0, 1500)
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
    ) {
        val widthDp = maxWidth
        val heightDp = maxHeight

        confettiDataList.forEach { data ->
            // Create an infinite falling animation for each dot
            val infiniteTransition = rememberInfiniteTransition(label = "ConfettiTransition")

            // Explicitly typing the method call as <Dp, AnimationVector1D> solves the type inference issue
            val animatedY by infiniteTransition.animateValue(
                initialValue = -20.dp, // Starts just above the screen
                targetValue = heightDp + 20.dp, // Ends just below the screen
                typeConverter = Dp.VectorConverter, // Corrected parameter name!
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = data.durationMillis,
                        delayMillis = data.delayMillis,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "FallingY"
            )

            // Render the falling circle
            Box(
                modifier = Modifier
                    .offset(
                        x = widthDp * data.xPercent,
                        y = animatedY
                    )
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(data.color)
            )
        }
    }
}

// Helper data structure to hold the random parameters of each confetti piece
private data class ConfettiData(
    val color: androidx.compose.ui.graphics.Color,
    val xPercent: Float,
    val durationMillis: Int,
    val delayMillis: Int
)