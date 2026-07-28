package com.ridepulse.app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: String,
    val name: String,
    val email: String
)

data class AuthResponse(
    val token: String,
    val user: User
)

data class ApiErrorBody(
    val errors: List<String>? = null
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class Stop(
    val id: String,
    @SerializedName("route_id") val routeId: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val sequence: Int
)

data class Bus(
    val id: String,
    @SerializedName("route_id") val routeId: String,
    val plate: String?,
    @SerializedName("driver_name") val driverName: String?,
    @SerializedName("driver_photo_url") val driverPhotoUrl: String?,
    val lat: Double?,
    val lng: Double?,
    val progress: Double = 0.0,
    val occupancy: String = "green",
    @SerializedName("seats_total") val seatsTotal: Int = 40,
    @SerializedName("seats_taken") val seatsTaken: Int = 0
)

data class Route(
    val id: String,
    val name: String,
    @SerializedName("short_name") val shortName: String?,
    val accessible: Int = 0,
    val price: Double = 0.0,
    @SerializedName("eco_friendly") val ecoFriendly: Int = 0,
    val stops: List<Stop> = emptyList(),
    val bus: Bus? = null,
    val buses: List<Bus> = emptyList()
) {
    val isAccessible get() = accessible == 1
    val isEco get() = ecoFriendly == 1
    val seatsAvailableLabel: String
        get() = bus?.let { "${it.seatsTotal - it.seatsTaken} seats free" } ?: "—"
}

data class RoutesResponse(val routes: List<Route>)
data class RouteResponse(val route: Route)
data class BusResponse(val bus: Bus)

data class Booking(
    val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("route_id") val routeId: String,
    @SerializedName("bus_id") val busId: String?,
    @SerializedName("seat_number") val seatNumber: String?,
    @SerializedName("ticket_type") val ticketType: String,
    val status: String,
    @SerializedName("qr_code") val qrCode: String,
    val price: Double,
    val recurring: Int = 0,
    @SerializedName("created_at") val createdAt: String
)

data class BookingsResponse(val bookings: List<Booking>)
data class BookingResponse(val booking: Booking)

data class CreateBookingRequest(
    @SerializedName("route_id") val routeId: String,
    @SerializedName("bus_id") val busId: String?,
    @SerializedName("seat_number") val seatNumber: String?,
    @SerializedName("ticket_type") val ticketType: String,
    val recurring: Boolean = false
)

data class UserSettings(
    @SerializedName("user_id") val userId: String,
    @SerializedName("notifications_arrival") val notificationsArrival: Int = 1,
    @SerializedName("notifications_delay") val notificationsDelay: Int = 1,
    @SerializedName("notifications_promo") val notificationsPromo: Int = 0,
    @SerializedName("dark_mode") val darkMode: Int = 0,
    @SerializedName("large_text") val largeText: Int = 0,
    @SerializedName("high_contrast") val highContrast: Int = 0,
    @SerializedName("voice_guidance") val voiceGuidance: Int = 0,
    val language: String = "en"
)

data class SettingsResponse(val settings: UserSettings)

/** Live position pushed over the WebSocket from the tracking server. */
data class BusPositionUpdate(
    val type: String,
    val busId: String,
    val routeId: String,
    val lat: Double,
    val lng: Double,
    val nextStop: String,
    val etaMinutes: Int,
    val occupancy: String,
    val seatsAvailable: Int,
    val seatsTotal: Int
)
