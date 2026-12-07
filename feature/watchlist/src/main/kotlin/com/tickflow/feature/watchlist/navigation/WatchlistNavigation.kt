package com.tickflow.feature.watchlist.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tickflow.feature.watchlist.WatchlistRoute
import kotlinx.serialization.Serializable

/** Type-safe route for the Watchlist (start) destination. */
@Serializable
data object Watchlist

/**
 * Registers the Watchlist destination. The app's NavHost calls this; features never
 * navigate to each other directly.
 */
fun NavGraphBuilder.watchlistScreen() {
    composable<Watchlist> { WatchlistRoute() }
}
