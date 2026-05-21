package com.milliproductions.upthecount.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

object PlayerIcon {

    // 🎯 1. Updated list to match your map keys exactly
    val all: List<String> = listOf(
        "Biking",
        "Hiking",
        "DownhillSkiing",
        "FitnessCenter",
        "SelfImprovement",
        "Luggage",
        "Accessible",
        "SportsMartialArts",
        "Pool",
        "EmojiEvents",
        "Celebration",
        "Face",
        "RocketLaunch",
        "World",
        "Diamond"
    )

    // 2. Map kept exactly as you requested
    private val iconMap: Map<String, ImageVector> by lazy {
        mapOf(
            "Biking" to Icons.AutoMirrored.Filled.DirectionsBike,
            "Hiking" to Icons.Default.Hiking,
            "DownhillSkiing" to Icons.Default.DownhillSkiing,
            "FitnessCenter" to Icons.Default.FitnessCenter,
            "SelfImprovement" to Icons.Default.SelfImprovement,
            "Luggage" to Icons.Default.Luggage,
            "Accessible" to Icons.AutoMirrored.Filled.Accessible,
            "SportsMartialArts" to Icons.Default.SportsMartialArts,
            "Pool" to Icons.Default.Pool,
            "EmojiEvents" to Icons.Default.EmojiEvents,
            "Celebration" to Icons.Default.Celebration,
            "Face" to Icons.Default.Face,
            "RocketLaunch" to Icons.Default.RocketLaunch,
            "World" to Icons.Default.Public,
            "Diamond" to Icons.Default.Diamond
        )
    }

    fun getIconForName(name: String): ImageVector {
        // Returns the mapped icon, or a generic Person icon if the name isn't found
        return iconMap[name] ?: Icons.Default.Person
    }
}