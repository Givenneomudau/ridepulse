package com.ridepulse.app.ui.screens.routes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridepulse.app.data.model.Booking
import com.ridepulse.app.data.model.Route
import com.ridepulse.app.data.repository.BookingsRepository
import com.ridepulse.app.data.repository.RoutesRepository
import com.ridepulse.app.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RouteDetailViewModel(
    private val routeId: String,
    private val routesRepository: RoutesRepository,
    private val bookingsRepository: BookingsRepository
) : ViewModel() {

    private val _routeState = MutableStateFlow<UiState<Route>>(UiState.Loading)
    val routeState: StateFlow<UiState<Route>> = _routeState.asStateFlow()

    private val _bookingState = MutableStateFlow<UiState<Booking>>(UiState.Idle)
    val bookingState: StateFlow<UiState<Booking>> = _bookingState.asStateFlow()

    var selectedSeat by mutableStateOf<String?>(null)
        private set
    var ticketType by mutableStateOf("single")
        private set

    // A simple 4x4 interactive cabin layout; a subset are pre-marked "taken" for realism.
    val takenSeats = setOf("1A", "3B", "4C")
    val allSeats = (1..4).flatMap { row -> listOf("A", "B", "C", "D").map { col -> "$row$col" } }

    init {
        loadRoute()
    }

    fun loadRoute() {
        _routeState.value = UiState.Loading
        viewModelScope.launch {
            routesRepository.getRoute(routeId)
                .onSuccess { _routeState.value = UiState.Success(it) }
                .onFailure { _routeState.value = UiState.Error(it.message ?: "Couldn't load route details.") }
        }
    }

    fun selectSeat(seat: String) {
        if (seat in takenSeats) return
        selectedSeat = if (selectedSeat == seat) null else seat
    }

    fun setTicketType(type: String) {
        ticketType = type
    }

    fun bookSeat() {
        val route = (_routeState.value as? UiState.Success)?.data ?: return
        _bookingState.value = UiState.Loading
        viewModelScope.launch {
            bookingsRepository.createBooking(
                routeId = route.id,
                busId = route.bus?.id,
                seatNumber = selectedSeat,
                ticketType = ticketType
            ).onSuccess { _bookingState.value = UiState.Success(it) }
                .onFailure { _bookingState.value = UiState.Error(it.message ?: "Booking failed. Please try again.") }
        }
    }

    fun dismissBookingResult() {
        _bookingState.value = UiState.Idle
    }
}
