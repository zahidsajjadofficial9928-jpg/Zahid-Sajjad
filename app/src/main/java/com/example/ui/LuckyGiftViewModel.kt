package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ActivityRecord
import com.example.data.GiftCatalog
import com.example.data.GiftItem
import com.example.data.LuckyGiftRepository
import com.example.data.RoundSummary
import com.example.data.TabDestination
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LuckyGiftUiState(
    val selectedTab: TabDestination = TabDestination.HOME,
    val coins: Int = 0,
    val bestScore: Int = 0,
    val roundsPlayed: Int = 0,
    val dailyBonusCollectedToday: Boolean = false,
    val activityLog: List<ActivityRecord> = emptyList(),
    val gifts: List<GiftItem> = GiftCatalog.items,
    val isGameActive: Boolean = false,
    val gameSessionId: Int = 0,
    val pendingRoundSummary: RoundSummary? = null,
    val pendingRedeemGift: GiftItem? = null,
    val showEasypaisaDialog: Boolean = false,
    val isLoaded: Boolean = false
) {
    val level: Int get() = 1 + (bestScore / 50)
    val levelProgress: Float get() = (bestScore % 50) / 50f
    val missionPlayProgress: Int get() = minOf(roundsPlayed, 1)
    val missionScoreProgress: Int get() = minOf(bestScore, 20)
    val missionDailyProgress: Int get() = if (dailyBonusCollectedToday) 1 else 0
}

sealed interface UiMessageEvent {
    data class ShowMessage(val messageRes: Int) : UiMessageEvent
}

class LuckyGiftViewModel(
    application: Application,
    private val repository: LuckyGiftRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(LuckyGiftUiState())
    val uiState: StateFlow<LuckyGiftUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessageEvent>(extraBufferCapacity = 4)
    val messages: SharedFlow<UiMessageEvent> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { progress ->
                val today = repository.currentDayKey()
                _uiState.update { state ->
                    state.copy(
                        coins = progress.coins,
                        bestScore = progress.bestScore,
                        roundsPlayed = progress.roundsPlayed,
                        dailyBonusCollectedToday = progress.dailyBonusDate == today,
                        activityLog = progress.activityLog,
                        isLoaded = true
                    )
                }
            }
        }
    }

    fun selectTab(tab: TabDestination) {
        _uiState.update { current ->
            val keepGameRunning = tab == TabDestination.GAMES && current.isGameActive
            current.copy(
                selectedTab = tab,
                isGameActive = keepGameRunning
            )
        }
    }

    fun startGame() {
        _uiState.update {
            it.copy(
                selectedTab = TabDestination.GAMES,
                isGameActive = true,
                gameSessionId = it.gameSessionId + 1,
                pendingRoundSummary = null
            )
        }
    }

    fun finishGameRound(score: Int) {
        if (!_uiState.value.isGameActive) return
        _uiState.update { it.copy(isGameActive = false) }
        viewModelScope.launch {
            val summary = repository.recordGameRound(score)
            _uiState.update { it.copy(pendingRoundSummary = summary) }
        }
    }

    fun dismissRoundSummary() {
        _uiState.update { it.copy(pendingRoundSummary = null) }
    }

    fun collectDailyBonus() {
        viewModelScope.launch {
            val claimed = repository.claimDailyBonus()
            if (claimed) {
                _messages.emit(UiMessageEvent.ShowMessage(R.string.msg_daily_bonus_added))
            } else {
                _messages.emit(UiMessageEvent.ShowMessage(R.string.msg_daily_bonus_already))
            }
        }
    }

    fun requestRedeem(gift: GiftItem) {
        if (_uiState.value.coins < gift.costCoins) {
            viewModelScope.launch {
                _messages.emit(UiMessageEvent.ShowMessage(R.string.msg_not_enough_coins))
            }
            return
        }
        _uiState.update { it.copy(pendingRedeemGift = gift) }
    }

    fun dismissRedeemDialog() {
        _uiState.update { it.copy(pendingRedeemGift = null) }
    }

    fun confirmRedeem() {
        val gift = _uiState.value.pendingRedeemGift ?: return
        _uiState.update { it.copy(pendingRedeemGift = null) }
        viewModelScope.launch {
            val ok = repository.redeemGift(gift.nameFallback, gift.costCoins)
            if (ok) {
                _messages.emit(UiMessageEvent.ShowMessage(R.string.msg_redeem_success))
            } else {
                _messages.emit(UiMessageEvent.ShowMessage(R.string.msg_not_enough_coins))
            }
        }
    }

    fun showEasypaisaDialog() {
        _uiState.update { it.copy(showEasypaisaDialog = true) }
    }

    fun dismissEasypaisaDialog() {
        _uiState.update { it.copy(showEasypaisaDialog = false) }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LuckyGiftViewModel(
                application = application,
                repository = LuckyGiftRepository(application.applicationContext)
            ) as T
        }
    }
}
