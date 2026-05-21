package com.milliproductions.upthecount.ui.start

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.viewmodels.GameViewModel
import com.milliproductions.upthecount.R

@Composable
fun StartView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // 🎨 Background
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // 🧸 LOGO
            Image(
                painter = painterResource(id = R.drawable.up_the_count_logo),
                contentDescription = "Up The Count Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.8f) // Prevents scaling beyond normal boundaries (matches maxWidth: 300 equivalent)
                    .wrapContentHeight()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ✏️ Subtitle
            Text(
                text = "Big guesses.\nBigger risks.",
                fontSize = 20.sp, // Equivalent to title3 size
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color.Black.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.weight(1.2f))

            // Buttons Stack Block
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 🎮 Start Button
                PrimaryButton(
                    title = "Start Game",
                    onClick = { vm.startGame() },
                    modifier = Modifier.fillMaxWidth()
                )

                // ❓ How To Play Button
                Button(
                    onClick = { vm.navigateTo(GameViewModel.GameScreen.HOW_TO) },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = Color.Black.copy(alpha = 0.15f),
                            spotColor = Color.Black.copy(alpha = 0.15f)
                        )
                ) {
                    Text(
                        text = "How to Play",
                        fontSize = 18.sp, // Matches default headline size
                        fontWeight = FontWeight.Bold,
                        color = Color.Black.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}