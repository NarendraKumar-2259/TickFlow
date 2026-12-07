package com.tickflow.feature.watchlist

import androidx.compose.runtime.Immutable

/**
 * What the Watchlist screen renders. This is the bootstrap shape; Phase 1 grows it into the
 * full state from the spec (portfolio card, filter, rows, connection).
 */
@Immutable
sealed interface WatchlistUiState {
    data object Loading : WatchlistUiState

    data object Empty : WatchlistUiState
}

/** User intents on the Watchlist screen. None yet; filters, row taps and favourites come next. */
sealed interface WatchlistAction
