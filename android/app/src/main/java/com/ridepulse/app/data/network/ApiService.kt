package com.ridepulse.app.data.network

import com.ridepulse.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @GET("auth/me")
    suspend fun me(): Response<Map<String, User>>

    @GET("routes")
    suspend fun getRoutes(
        @Query("query") query: String? = null,
        @Query("accessible") accessible: Int? = null,
        @Query("maxPrice") maxPrice: Double? = null,
        @Query("eco") eco: Int? = null
    ): Response<RoutesResponse>

    @GET("routes/{id}")
    suspend fun getRoute(@Path("id") id: String): Response<RouteResponse>

    @GET("routes/{id}/bus")
    suspend fun getRouteBus(@Path("id") id: String): Response<BusResponse>

    @POST("bookings")
    suspend fun createBooking(@Body body: CreateBookingRequest): Response<BookingResponse>

    @GET("bookings")
    suspend fun getBookings(@Query("status") status: String? = null): Response<BookingsResponse>

    @PATCH("bookings/{id}/cancel")
    suspend fun cancelBooking(@Path("id") id: String): Response<BookingResponse>

    @GET("profile/settings")
    suspend fun getSettings(): Response<SettingsResponse>

    @PUT("profile/settings")
    suspend fun updateSettings(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<SettingsResponse>
}
