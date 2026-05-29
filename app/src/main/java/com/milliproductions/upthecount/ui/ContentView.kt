package com.milliproductions.upthecount.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.ui.bidding.BidRevealView
import com.milliproductions.upthecount.viewmodels.GameViewModel
import com.milliproductions.upthecount.ui.start.StartView
import com.milliproductions.upthecount.ui.setup.PlayerSetupView
import com.milliproductions.upthecount.ui.category.CategoryView
import com.milliproductions.upthecount.ui.category.TagSelectionView
import com.milliproductions.upthecount.ui.bidding.BiddingView
import com.milliproductions.upthecount.ui.judge.JudgeSelectionView
import com.milliproductions.upthecount.ui.validation.ValidationView
import com.milliproductions.upthecount.ui.score.ScoreView
import com.milliproductions.upthecount.ui.winner.WinnerView
import com.milliproductions.upthecount.ui.help.HowToPlayView

@Composable
fun ContentView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    // Reactively observe the current screen state flow
    val currentView by vm.currentView.collectAsStateWithLifecycle()

    // Clean structural routing mapping exactly matching the SwiftUI switch block
    when (currentView) {
        GameViewModel.GameScreen.START -> StartView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.SETUP -> PlayerSetupView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.CATEGORY -> CategoryView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.COUNTING -> ValidationView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.SCORE -> ScoreView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.WINNER -> WinnerView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.HOW_TO -> HowToPlayView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.BIDDING -> BiddingView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.BID_REVEAL -> BidRevealView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.JUDGE_SELECTION -> JudgeSelectionView(vm = vm, modifier = modifier)
        GameViewModel.GameScreen.TAG_SELECTION -> TagSelectionView(vm = vm, modifier = modifier)
    }
}