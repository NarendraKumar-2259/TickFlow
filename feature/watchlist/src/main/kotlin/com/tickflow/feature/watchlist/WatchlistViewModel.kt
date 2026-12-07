package com.tickflow.feature.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Owns the Watchlist state.
 *
 * The state is built with `stateIn(WhileSubscribed(5_000))`: upstream work runs only while the
 * screen is visible, and survives a configuration change (which resubscribes within 5 s)
 * without restarting. In Phase 1 the `flowOf` source becomes `MarketRepository.tickers`.
 */
@HiltViewModel
class WatchlistViewModel
    @Inject
    constructor() : ViewModel() {
        val uiState: StateFlow<WatchlistUiState> =
            flowOf(WatchlistUiState.Empty)
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = WatchlistUiState.Loading,
                )

        @Suppress("UnusedParameter") // No actions exist yet; the entry point is wired for Phase 1.
        fun onAction(action: WatchlistAction) = Unit

        private companion object {
            const val STOP_TIMEOUT_MS = 5_000L
        }
    }
