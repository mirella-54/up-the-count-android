package com.milliproductions.upthecount.models

import java.util.UUID

data class Player(
    val id: UUID = UUID.randomUUID(),
    var name: String,
    var score: Int = 0,
    var lastPointsEarned: Int = 0, // 🎯 Add this line
    var iconName: String,
    var colorName: String
)