package com.tickflow.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.tickflow.core.designsystem.theme.TickFlowTheme
import com.tickflow.feature.watchlist.navigation.Watchlist
import com.tickflow.feature.watchlist.navigation.watchlistScreen

/**
 * App shell: the navigation graph. The app module is the only place that knows every feature,
 * so cross-feature navigation (Watchlist to Symbol detail, ticket to Orders) is wired here.
 * The floating nav bar joins in Phase 1.
 */
@Composable
fun TickFlowApp() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Watchlist,
        modifier = Modifier.fillMaxSize().background(TickFlowTheme.colors.bg),
    ) {
        watchlistScreen()
    }
}
