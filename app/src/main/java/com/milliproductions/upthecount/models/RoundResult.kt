package com.milliproductions.upthecount.models

import kotlin.math.abs

data class RoundResult(
    val bid: Int,
    val actual: Int,
    val category: Category,
    val success: Boolean,
    val isSweep: Boolean,
    val basePoints: Int,
    val pointsAwarded: Int
) {
    val diffSummary: String
        get() {
            val diff = actual - bid
            return when {
                diff == 0 -> "Exactly on target!"
                diff > 0 -> "$diff over — nice!"
                else -> "${abs(diff)} short of bid"
            }
        }

    val sweepSummary: String?
        get() {
            if (!isSweep) return null
            val total = category.totalCount ?: return null
            return "SWEEP! All $total named 🎉"
        }
}