package com.milliproductions.upthecount.viewmodels

import androidx.lifecycle.ViewModel
import com.milliproductions.upthecount.models.*
import com.milliproductions.upthecount.data.CategoryStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlin.random.Random

class GameViewModel : ViewModel() {

    companion object {
        val pointsTable: Map<Difficulty, Int> = mapOf(
            Difficulty.EASY to 10,
            Difficulty.MEDIUM to 15,
            Difficulty.HARD to 20,
            Difficulty.EXPERT to 30
        )
    }

    enum class GameScreen {
        START, SETUP, TAG_SELECTION, CATEGORY, BIDDING,
        BID_REVEAL, JUDGE_SELECTION, COUNTING, SCORE, WINNER, HOW_TO
    }

    private val _players = MutableStateFlow<List<Player>>(emptyList())
    val players: StateFlow<List<Player>> = _players.asStateFlow()

    private val _currentRound = MutableStateFlow<GameRound?>(null)
    val currentRound: StateFlow<GameRound?> = _currentRound.asStateFlow()

    private val _currentView = MutableStateFlow(GameScreen.START)
    val currentView: StateFlow<GameScreen> = _currentView.asStateFlow()

    private val _currentRoundNumber = MutableStateFlow(1)
    val currentRoundNumber: StateFlow<Int> = _currentRoundNumber.asStateFlow()

    private val _remainingCategories = MutableStateFlow<List<Category>>(emptyList())
    val remainingCategories: StateFlow<List<Category>> = _remainingCategories.asStateFlow()

    private val _lastRoundResult = MutableStateFlow<RoundResult?>(null)
    val lastRoundResult: StateFlow<RoundResult?> = _lastRoundResult.asStateFlow()

    private val _biddingState = MutableStateFlow<BiddingState?>(null)
    val biddingState: StateFlow<BiddingState?> = _biddingState.asStateFlow()

    private val _selectedTags = MutableStateFlow<Set<String>>(emptySet())
    val selectedTags: StateFlow<Set<String>> = _selectedTags.asStateFlow()

    private val _spinTrigger = MutableStateFlow("")
    val spinTrigger: StateFlow<String> = _spinTrigger.asStateFlow()

    private var biddingLeadIndex: Int = 0
    private var usedCategoryIDs = mutableSetOf<String>()

    private val _maxRounds = MutableStateFlow(10)
    val maxRounds: StateFlow<Int> = _maxRounds.asStateFlow()

    fun increaseRounds() {
        _maxRounds.value = (_maxRounds.value + 1).coerceAtMost(50)
    }

    fun decreaseRounds() {
        _maxRounds.value = (_maxRounds.value - 1).coerceAtLeast(1)
    }

    private var lastJudgeIndex: Int = -1

    fun navigateTo(screen: GameScreen) {
        _currentView.value = screen
    }

    fun addPlayer(player: Player) {
        _players.value = _players.value + player
    }

    fun removePlayer(player: Player) {
        _players.value = _players.value.filter { it.id != player.id }
    }

    fun finishRoundWithCount(count: Int) {
        _currentRound.value = _currentRound.value?.copy(currentCount = count)
        finishRound()
    }

    fun toggleTag(tag: String) {
        val current = _selectedTags.value
        if (current.contains(tag)) {
            if (current.size > 1) {
                _selectedTags.value = current - tag
            }
        } else {
            _selectedTags.value = current + tag
        }
    }

    fun selectAllTags(tags: List<String>) {
        _selectedTags.value = tags.toSet()
    }

    fun selectSingleTag(tag: String) {
        _selectedTags.value = setOf(tag)
    }

    fun startGame() {
        _currentRoundNumber.value = 1
        _lastRoundResult.value = null
        biddingLeadIndex = 0
        _biddingState.value = null
        usedCategoryIDs.clear()
        _selectedTags.value = CategoryStore.shared.allTags.toSet()

        lastJudgeIndex = if (_players.value.isNotEmpty()) {
            Random.nextInt(_players.value.size)
        } else {
            -1
        }

        _players.value = _players.value.map { player ->
            player.copy(score = 0, lastPointsEarned = 0)
        }

        _currentView.value = GameScreen.SETUP
    }

    fun goToTagSelection() {
        _selectedTags.value = CategoryStore.shared.allTags.toSet()
        _currentView.value = GameScreen.TAG_SELECTION
    }

    fun startFirstRound() {
        _remainingCategories.value = freshShuffle()
        startNewRound()
    }

    fun startNewRound() {
        var list = _remainingCategories.value.toMutableList()
        if (list.isEmpty()) {
            usedCategoryIDs.clear()
            list = freshShuffle().toMutableList()
        }

        if (list.isEmpty()) return

        val category = list.removeAt(0)
        usedCategoryIDs.add(category.id)
        _remainingCategories.value = list

        _currentRound.value = GameRound(
            category = category,
            targetNumber = 0,
            currentCount = 0,
            activePlayerIndex = 0,
            judgeIndex = 0
        )

        _spinTrigger.value = UUID.randomUUID().toString()
        _currentView.value = GameScreen.CATEGORY
    }

    fun rerollCategory() {
        val round = _currentRound.value ?: return
        val list = _remainingCategories.value.toMutableList()
        usedCategoryIDs.remove(round.category.id)
        list.add(round.category)

        if (list.filter { it.id != round.category.id }.isEmpty()) {
            usedCategoryIDs.clear()
            list.clear()
            list.addAll(freshShuffle())
        }

        val newCategory = list.firstOrNull { it.id != round.category.id } ?: return
        list.removeAll { it.id == newCategory.id }
        usedCategoryIDs.add(newCategory.id)

        _remainingCategories.value = list
        _currentRound.value = GameRound(
            category = newCategory,
            targetNumber = 0,
            currentCount = 0,
            activePlayerIndex = round.activePlayerIndex,
            judgeIndex = round.judgeIndex
        )
    }

    private fun freshShuffle(): List<Category> {
        return CategoryStore.shared.all
            .filter { !usedCategoryIDs.contains(it.id) }
            .filter { it.tags.any { tag -> _selectedTags.value.contains(tag) } }
            .shuffled()
    }

    fun startBidding() {
        val count = _players.value.size
        if (count <= 0) return

        if (count == 1) {
            _currentRound.value = _currentRound.value?.copy(
                activePlayerIndex = 0,
                judgeIndex = 0,
                targetNumber = 1
            )
            _currentView.value = GameScreen.COUNTING
            return
        }

        val order = (0 until count).map { (it + biddingLeadIndex) % count }

        _biddingState.value = BiddingState(
            playerOrder = order,
            currentTurnIndex = 0,
            activePlayers = (0 until count).toSet(),
            currentHighestBid = 0,
            currentHighestBidderIndex = null,
            // All players start with no bid recorded (null = hasn't bid yet)
            playerBids = (0 until count).associateWith { null }
        )

        _currentView.value = GameScreen.BIDDING
    }

    fun placeBid(amount: Int) {
        val state = _biddingState.value ?: return
        val currentPlayer = state.currentPlayerIndex

        val updatedBids = state.playerBids.toMutableMap()
        updatedBids[currentPlayer] = amount

        // Recompute highest bid across all submitted bids so far
        val allSubmittedBids = updatedBids.entries.filter { it.value != null }
        val highestBid = allSubmittedBids.maxOfOrNull { it.value!! } ?: amount
        val topBidders = allSubmittedBids.filter { it.value == highestBid }.map { it.key }
        // null means tie (resolved later on reveal screen), single entry means clear leader
        val highestBidder = if (topBidders.size == 1) topBidders.first() else null

        _biddingState.value = state.copy(
            playerBids = updatedBids,
            currentHighestBid = highestBid,
            currentHighestBidderIndex = highestBidder
        )

        advanceBidding()
    }

    fun fold() {
        val state = _biddingState.value ?: return
        val currentPlayer = state.currentPlayerIndex

        // Record fold as null bid and remove from active players
        val updatedBids = state.playerBids.toMutableMap()
        updatedBids[currentPlayer] = null

        val updatedActivePlayers = state.activePlayers - currentPlayer

        _biddingState.value = state.copy(
            playerBids = updatedBids,
            activePlayers = updatedActivePlayers
        )

        advanceBidding()
    }

    private fun advanceBidding() {
        val state = _biddingState.value ?: return

        // All active players have placed a bid when every player in activePlayers
        // has a non-null entry in playerBids
        val allActiveBid = state.activePlayers.all { playerIndex ->
            state.playerBids[playerIndex] != null
        }

        // Everyone has either bid or folded — go to reveal
        val allFolded = state.activePlayers.isEmpty()

        if (allFolded || allActiveBid) {
            _biddingState.value = state.copy(allBidsIn = true)
            _currentView.value = GameScreen.BID_REVEAL
            return
        }

        // Advance to the next active player who hasn't bid yet
        var next = (state.currentTurnIndex + 1) % state.playerOrder.size
        var safetyCounter = 0
        while (
            !state.activePlayers.contains(state.playerOrder[next]) ||
            state.playerBids[state.playerOrder[next]] != null
        ) {
            next = (next + 1) % state.playerOrder.size
            safetyCounter++
            if (safetyCounter > state.playerOrder.size) break
        }

        _biddingState.value = state.copy(currentTurnIndex = next)
    }

    /**
     * Called from BidRevealView when the user taps Continue or Next Round.
     * Handles: everyone folded, clear winner, or tie (winner already resolved
     * on the UI side and passed in as resolvedWinner).
     */
    fun confirmBidReveal(resolvedWinner: Int? = null) {
        val state = _biddingState.value
        val bids = state?.playerBids ?: emptyMap()

        val actualBids = bids.entries.filter { it.value != null }

        // Everyone folded — skip round, award no points
        if (actualBids.isEmpty()) {
            _lastRoundResult.value = RoundResult(
                bid = 0,
                actual = 0,
                category = _currentRound.value!!.category,
                success = false,
                isSweep = false,
                basePoints = 0,
                pointsAwarded = 0
            )
            _players.value = _players.value.map { it.copy(lastPointsEarned = 0) }
            _biddingState.value = null
            _currentView.value =
                if (_currentRoundNumber.value == maxRounds.value) GameScreen.WINNER
                else GameScreen.SCORE
            return
        }

        val highestBid = actualBids.maxOf { it.value!! }
        val topBidders = actualBids.filter { it.value == highestBid }.map { it.key }

        // Use the tie-resolved winner from UI, or the sole top bidder
        val winner = resolvedWinner ?: topBidders.first()

        _currentRound.value = _currentRound.value?.copy(
            activePlayerIndex = winner,
            targetNumber = highestBid
        )

        selectJudge(excluding = winner)
        _biddingState.value = null
        biddingLeadIndex = (biddingLeadIndex + 1) % maxOf(_players.value.size, 1)

        _currentView.value = GameScreen.JUDGE_SELECTION
    }

    private fun finalizeBidding() {
        val state = _biddingState.value ?: return
        val winnerIndex = state.currentHighestBidderIndex
            ?: state.activePlayers.firstOrNull()
            ?: 0

        val winningBid = maxOf(state.currentHighestBid, 1)

        _currentRound.value = _currentRound.value?.copy(
            activePlayerIndex = winnerIndex,
            targetNumber = winningBid
        )

        selectJudge(excluding = winnerIndex)

        _biddingState.value = null
        biddingLeadIndex = (biddingLeadIndex + 1) % maxOf(_players.value.size, 1)

        _currentView.value = GameScreen.JUDGE_SELECTION
    }

    private fun selectJudge(excluding: Int) {
        val playerCount = _players.value.size

        if (playerCount <= 1) {
            _currentRound.value = _currentRound.value?.copy(judgeIndex = excluding)
            return
        }

        var nextJudge = (lastJudgeIndex + 1) % playerCount

        if (nextJudge == excluding) {
            nextJudge = (nextJudge + 1) % playerCount
        }

        lastJudgeIndex = nextJudge

        _currentRound.value = _currentRound.value?.copy(judgeIndex = nextJudge)
    }

    fun startCounting() {
        _currentView.value = GameScreen.COUNTING
    }

    fun incrementCount() {
        val round = _currentRound.value ?: return
        _currentRound.value = round.copy(currentCount = round.currentCount + 1)
    }

    fun finishRound() {
        val round = _currentRound.value ?: return
        val result = calculateResult(round)

        _lastRoundResult.value = result

        _players.value = _players.value.mapIndexed { index, player ->
            if (index == round.activePlayerIndex) {
                player.copy(
                    score = player.score + result.pointsAwarded,
                    lastPointsEarned = result.pointsAwarded
                )
            } else {
                player.copy(lastPointsEarned = 0)
            }
        }

        _currentView.value =
            if (_currentRoundNumber.value == maxRounds.value) GameScreen.WINNER
            else GameScreen.SCORE
    }

    fun goToNextRound() {
        if (_currentRoundNumber.value < maxRounds.value) {
            _currentRoundNumber.value += 1
            startNewRound()
        } else {
            _currentView.value = GameScreen.WINNER
        }
    }

    fun resetGame() {
        _currentRound.value = null
        _currentRoundNumber.value = 1
        _lastRoundResult.value = null
        _biddingState.value = null
        biddingLeadIndex = 0
        usedCategoryIDs.clear()
        _selectedTags.value = emptySet()
        lastJudgeIndex = -1

        _players.value = _players.value.map {
            it.copy(score = 0, lastPointsEarned = 0)
        }

        _currentView.value = GameScreen.START
    }

    private fun calculateResult(round: GameRound): RoundResult {
        val bid = round.targetNumber
        val actual = round.currentCount

        val success = actual >= bid

        val isSweep = round.category.isSealed &&
                (round.category.totalCount?.let { actual >= it } ?: false)

        val base = pointsTable[round.category.difficulty] ?: 10

        val awarded =
            if (success) {
                if (isSweep) base * 2 else base
            } else {
                -base
            }

        return RoundResult(bid, actual, round.category, success, isSweep, base, awarded)
    }
}