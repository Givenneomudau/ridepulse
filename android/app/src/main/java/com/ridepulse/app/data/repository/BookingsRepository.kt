package com.ridepulse.app.data.repository

import com.ridepulse.app.data.model.Booking
import com.ridepulse.app.data.model.CreateBookingRequest
import com.ridepulse.app.data.network.ApiService
import com.ridepulse.app.data.network.safeApiCall

class BookingsRepository(private val api: ApiService) {

    suspend fun createBooking(
        routeId: String,
        busId: String?,
        seatNumber: String?,
        ticketType: String,
        recurring: Boolean = false
    ): Result<Booking> = safeApiCall {
        api.createBooking(CreateBookingRequest(routeId, busId, seatNumber, ticketType, recurring))
    }.map { it.booking }

    suspend fun getBookings(status: String? = null): Result<List<Booking>> =
        safeApiCall { api.getBookings(status) }.map { it.bookings }

    suspend fun cancelBooking(id: String): Result<Booking> =
        safeApiCall { api.cancelBooking(id) }.map { it.booking }
}
