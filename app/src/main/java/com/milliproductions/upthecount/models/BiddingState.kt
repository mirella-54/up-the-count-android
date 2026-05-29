package com.milliproductions.upthecount.models

data class BiddingState(
    val playerOrder: List<Int>,
    val currentTurnIndex: Int,
    val activePlayers: Set<Int>,
    val currentHighestBid: Int,
    val currentHighestBidderIndex: Int?,
    val playerBids: Map<Int, Int?> = emptyMap(),
    val allBidsIn: Boolean = false,
) {
    val currentPlayerIndex: Int
        get() = playerOrder[currentTurnIndex]

    val minimumBid: Int
        get() = 1

    val openingBidPlaced: Boolean
        get() = currentHighestBidderIndex != null
}