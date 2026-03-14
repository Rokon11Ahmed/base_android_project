package com.interview.baseapp.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.interview.baseapp.domain.usecase.GetItemsUseCase
import com.interview.baseapp.domain.usecase.RefreshItemsUseCase
import com.interview.baseapp.util.NetworkMonitor
import com.interview.baseapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getItemsUseCase: GetItemsUseCase,
    private val refreshItemsUseCase: RefreshItemsUseCase,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    // One-time events channel (snackbar, navigation)
    private val _events = Channel<HomeUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Observe network state
    val isOffline: StateFlow<Boolean> = networkMonitor.observeConnectivity
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), networkMonitor.isOnline)
        .let { flow ->
            val mutable = MutableStateFlow(!networkMonitor.isOnline)
            flow.onEach { connected -> mutable.value = !connected }.launchIn(viewModelScope)
            mutable
        }

    init {
        loadItems()
    }

    fun loadItems(forceRefresh: Boolean = false) {
        getItemsUseCase(forceRefresh).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true, error = null) }
                }
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            items = result.data,
                            isLoading = false,
                            isRefreshing = false,
                            error = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = result.exception.message
                        )
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onRefresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            val result = refreshItemsUseCase()
            if (result is Resource.Success) {
                _uiState.update {
                    it.copy(
                        items = result.data,
                        isRefreshing = false,
                        error = null
                    )
                }
            } else if (result is Resource.Error) {
                _uiState.update { it.copy(isRefreshing = false) }
                _events.send(HomeUiEvent.ShowSnackbar(result.exception.message ?: "Refresh failed"))
            }
        }
    }

    fun onRetry() {
        loadItems(forceRefresh = true)
    }
}
