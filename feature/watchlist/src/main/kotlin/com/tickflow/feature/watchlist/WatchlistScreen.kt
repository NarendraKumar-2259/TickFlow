package com.tickflow.feature.watchlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tickflow.core.designsystem.theme.TickFlowTheme

/** Connects [WatchlistViewModel] to the stateless [WatchlistScreen]. */
@Composable
fun WatchlistRoute(viewModel: WatchlistViewModel = hiltViewModel()) {
    // collectAsStateWithLifecycle stops collecting when the app goes to the background,
    // so a hidden screen never keeps market data flowing.
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    WatchlistScreen(state = state, onAction = viewModel::onAction)
}

/**
 * The Watchlist screen. Stateless: it renders [state] and reports intents through [onAction],
 * which keeps it previewable and testable without a ViewModel.
 */
@Composable
fun WatchlistScreen(
    state: WatchlistUiState,
    @Suppress("UnusedParameter") onAction: (WatchlistAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(TickFlowTheme.colors.bg)
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.watchlist_overline).uppercase(),
            style = TickFlowTheme.typography.overline,
            color = TickFlowTheme.colors.text3,
        )
        Text(
            text = stringResource(R.string.watchlist_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TickFlowTheme.colors.text1,
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                WatchlistUiState.Loading -> {
                    CircularProgressIndicator(color = TickFlowTheme.colors.text2)
                }

                WatchlistUiState.Empty -> {
                    Text(
                        text = stringResource(R.string.watchlist_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TickFlowTheme.colors.text2,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun WatchlistScreenEmptyPreview() {
    TickFlowTheme {
        WatchlistScreen(state = WatchlistUiState.Empty, onAction = {})
    }
}
