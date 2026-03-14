package com.interview.baseapp.presentation.screens.home

import com.interview.baseapp.domain.model.Item

/**
 * UI state for the Home screen.
 * The ViewModel exposes a single StateFlow<HomeUiState>.
 */
data class HomeUiState(
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false
)

/**
 * One-time UI events (navigation, snackbar, etc.)
 */
sealed interface HomeUiEvent {
    data class ShowSnackbar(val message: String) : HomeUiEvent
    data class NavigateToDetails(val itemId: Int) : HomeUiEvent
}
