package com.milliproductions.upthecount.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.milliproductions.upthecount.ui.TagColor // Import your tag colors if they reside here

// 1. Configure the Light Palette
private val LightColorScheme = lightColorScheme(
    background = Cream,         // Sets your global app background to Cream!
    surface = Cream,            // Sets default card/surface backgrounds to Cream!

    // Fallback default system mappings
    primary = TagColor.pastelBlue, // Standard fallback pastelGreen equivalent
    secondary = TagColor.pastelPink // Standard fallback pastelBlue equivalent
)

@Composable
fun Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}