package com.interview.baseapp.presentation.screens.details

import com.interview.baseapp.domain.model.Item

data class DetailsUiState(
    val item: Item? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
