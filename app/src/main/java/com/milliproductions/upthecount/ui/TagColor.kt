package com.milliproductions.upthecount.ui

import androidx.compose.ui.graphics.Color
import com.milliproductions.upthecount.data.CategoryStore

object TagColor {

    // MARK: - Color Palette (Equivalent to Color + Theme)
    val pastelBlue = Color(fromHex("#99B7F5"))
    val pastelGreen = Color(fromHex("#267F53"))
    val pastelOrange = Color(fromHex("#F5793B"))
    val pastelPink = Color(fromHex("#F296BD"))
    val pastelYellow = Color(fromHex("#FCCA59"))
    val cream = Color(fromHex("#F6F1E8"))
    val background = cream

    val palette: List<Color> = listOf(
        pastelBlue, pastelGreen, pastelOrange, pastelPink, pastelYellow
    )

    // MARK: - Color Mapping Helpers

    /**
     * Map a string name to a theme color (Equivalent to Color + Player Swift Extension)
     */
    fun fromName(name: String): Color {
        return when (name.lowercase()) {
            "blue" -> pastelBlue
            "green" -> pastelGreen
            "orange" -> pastelOrange
            "pink" -> pastelPink
            "yellow" -> pastelYellow
            else -> Color.Gray
        }
    }

    /**
     * Get a tag-consistent color based on index
     */
    fun color(tag: String): Color {
        val tags = CategoryStore.shared.allTags
        val index = tags.indexOf(tag)
        if (index == -1) return pastelBlue
        return palette[index % palette.size]
    }

    // MARK: - HEX Parser Support

    /**
     * Parse hex string to Jetpack Compose Color
     */
    private fun fromHex(hex: String): Int {
        // Clean up the string to make sure it is in a standard #RRGGBB format
        var cleanedHex = hex.trim().replace("#", "")
        if (cleanedHex.length == 6) {
            cleanedHex = "FF$cleanedHex" // Add alpha channel if missing
        }
        return try {
            android.graphics.Color.parseColor("#$cleanedHex")
        } catch (e: Exception) {
            android.graphics.Color.WHITE // Fallback
        }
    }
}