package com.ridepulse.app.ui.screens.routes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridepulse.app.data.model.Route
import com.ridepulse.app.data.repository.RoutesRepository
import com.ridepulse.app.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoutesViewModel(private val routesRepository: RoutesRepository) : ViewModel() {

    var query by mutableStateOf("")
        private set
    var accessibleOnly by mutableStateOf(false)
        private set
    var ecoOnly by mutableStateOf(false)
        private set

    private val _state = MutableStateFlow<UiState<List<Route>>>(UiState.Idle)
    val state: StateFlow<UiState<List<Route>>> = _state.asStateFlow()

    init {
        search()
    }

    fun onQueryChange(value: String) {
        query = value
        search()
    }

    fun toggleAccessible() {
        accessibleOnly = !accessibleOnly
        search()
    }

    fun toggleEco() {
        ecoOnly = !ecoOnly
        search()
    }

    fun search() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            routesRepository.searchRoutes(query = query, accessibleOnly = accessibleOnly, ecoOnly = ecoOnly)
                .onSuccess { _state.value = UiState.Success(it.routes) }
                .onFailure { _state.value = UiState.Error(it.message ?: "Search failed.") }
        }
    }
}
