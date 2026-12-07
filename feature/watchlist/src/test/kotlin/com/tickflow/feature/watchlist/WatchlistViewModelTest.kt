package com.tickflow.feature.watchlist

import app.cash.turbine.test
import com.tickflow.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class WatchlistViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `state starts loading then becomes empty when collected`() =
        runTest {
            val viewModel = WatchlistViewModel()

            // Before anyone collects, stateIn exposes its initial value.
            assertEquals(WatchlistUiState.Loading, viewModel.uiState.value)

            viewModel.uiState.test {
                assertEquals(WatchlistUiState.Empty, awaitItem())
            }
        }
}
