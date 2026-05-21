package com.milliproductions.upthecount.models

data class BiddingState(
    val playerOrder: List<Int>,
    var currentTurnIndex: Int,
    var activePlayers: Set<Int>,
    var currentHighestBid: Int,
    var currentHighestBidderIndex: Int?
) {
    val currentPlayerIndex: Int
        get() = playerOrder[currentTurnIndex]

    val minimumBid: Int
        get() = maxOf(currentHighestBid + 1, 1)

    val openingBidPlaced: Boolean
        get() = currentHighestBidderIndex != null
}