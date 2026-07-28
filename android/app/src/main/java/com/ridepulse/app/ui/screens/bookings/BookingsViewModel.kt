package com.ridepulse.app.ui.screens.bookings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridepulse.app.data.model.Booking
import com.ridepulse.app.data.repository.BookingsRepository
import com.ridepulse.app.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingsViewModel(private val bookingsRepository: BookingsRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Booking>>>(UiState.Idle)
    val state: StateFlow<UiState<List<Booking>>> = _state.asStateFlow()

    var selectedTab by mutableStateOf("upcoming")
        private set

    init {
        load()
    }

    fun selectTab(tab: String) {
        selectedTab = tab
        load()
    }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            bookingsRepository.getBookings(status = selectedTab)
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(it.message ?: "Couldn't load bookings.") }
        }
    }

    fun cancel(bookingId: String) {
        viewModelScope.launch {
            bookingsRepository.cancelBooking(bookingId).onSuccess { load() }
        }
    }
}
