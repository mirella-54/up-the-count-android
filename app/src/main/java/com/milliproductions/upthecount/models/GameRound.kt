package com.milliproductions.upthecount.models

// 1. Ensure it is defined as a 'data class' so standard Kotlin copies work flawlessly!
data class GameRound(
    val category: Category,
    val targetNumber: Int = 0,
    val currentCount: Int = 0,
    val activePlayerIndex: Int = 0,
    val judgeIndex: Int = 0
)