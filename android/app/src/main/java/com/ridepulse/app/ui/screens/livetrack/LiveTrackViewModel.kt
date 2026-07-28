package com.ridepulse.app.ui.screens.livetrack

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridepulse.app.data.model.BusPositionUpdate
import com.ridepulse.app.data.model.Route
import com.ridepulse.app.data.network.WebSocketManager
import com.ridepulse.app.data.repository.RoutesRepository
import com.ridepulse.app.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class LiveTrackViewModel(
    private val webSocketManager: WebSocketManager,
    private val routesRepository: RoutesRepository,
    private val routeId: String
) : ViewModel() {

    private val _routeState = MutableStateFlow<UiState<Route>>(UiState.Loading)
    val routeState: StateFlow<UiState<Route>> = _routeState.asStateFlow()

    private val _livePosition = MutableStateFlow<BusPositionUpdate?>(null)
    val livePosition: StateFlow<BusPositionUpdate?> = _livePosition.asStateFlow()

    private val _connectionError = MutableStateFlow<String?>(null)
    val connectionError: StateFlow<String?> = _connectionError.asStateFlow()

    init {
        loadRoute()
        connectLiveFeed()
    }

    private fun loadRoute() {
        viewModelScope.launch {
            routesRepository.getRoute(routeId)
                .onSuccess { _routeState.value = UiState.Success(it) }
                .onFailure { _routeState.value = UiState.Error(it.message ?: "Couldn't load route.") }
        }
    }

    private fun connectLiveFeed() {
        viewModelScope.launch {
            webSocketManager.observeBusPosition(routeId)
                .catch { _connectionError.value = it.message ?: "Live tracking connection lost." }
                .collect { update ->
                    _connectionError.value = null
                    _livePosition.value = update
                }
        }
    }

    fun retryConnection() {
        _connectionError.value = null
        connectLiveFeed()
    }

    override fun onCleared() {
        super.onCleared()
        webSocketManager.disconnect()
    }
}
