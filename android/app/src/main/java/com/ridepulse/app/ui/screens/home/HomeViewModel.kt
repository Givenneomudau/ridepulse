package com.ridepulse.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridepulse.app.data.model.Route
import com.ridepulse.app.data.repository.AuthRepository
import com.ridepulse.app.data.repository.RoutesRepository
import com.ridepulse.app.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val routesRepository: RoutesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Route>>>(UiState.Idle)
    val state: StateFlow<UiState<List<Route>>> = _state.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    val userName: String get() = authRepository.currentUserName()?.substringBefore(" ") ?: "there"

    init {
        loadNearbyRoutes()
    }

    fun loadNearbyRoutes() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            routesRepository.searchRoutes()
                .onSuccess { result ->
                    _isOffline.value = result.fromCache
                    _state.value = UiState.Success(result.routes)
                }
                .onFailure {
                    _state.value = UiState.Error(it.message ?: "Couldn't load nearby routes.")
                }
        }
    }
}
