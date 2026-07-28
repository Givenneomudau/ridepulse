package com.ridepulse.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.ridepulse.app.RidePulseApp
import com.ridepulse.app.ui.screens.auth.LoginViewModel
import com.ridepulse.app.ui.screens.auth.RegisterViewModel
import com.ridepulse.app.ui.screens.bookings.BookingsViewModel
import com.ridepulse.app.ui.screens.home.HomeViewModel
import com.ridepulse.app.ui.screens.livetrack.LiveTrackViewModel
import com.ridepulse.app.ui.screens.profile.ProfileViewModel
import com.ridepulse.app.ui.screens.routes.RouteDetailViewModel
import com.ridepulse.app.ui.screens.routes.RoutesViewModel

/**
 * Hand-rolled ViewModelProvider.Factory: since this project uses manual DI
 * (see RidePulseApp) instead of Hilt, this factory pulls repositories out of
 * the Application container and passes them to whichever ViewModel is
 * being created.
 */
class AppViewModelFactory(private val app: RidePulseApp) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when (modelClass) {
            LoginViewModel::class.java -> LoginViewModel(app.authRepository)
            RegisterViewModel::class.java -> RegisterViewModel(app.authRepository)
            HomeViewModel::class.java -> HomeViewModel(app.routesRepository, app.authRepository)
            RoutesViewModel::class.java -> RoutesViewModel(app.routesRepository)
            BookingsViewModel::class.java -> BookingsViewModel(app.bookingsRepository)
            ProfileViewModel::class.java -> ProfileViewModel(app.settingsRepository, app.authRepository)
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        } as T
    }

    /** Route-scoped factory for the Route Detail screen (needs the selected route's id). */
    fun routeDetailFactory(routeId: String): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            return RouteDetailViewModel(routeId, app.routesRepository, app.bookingsRepository) as T
        }
    }

    /** Route-scoped factory for the Live Track screen (needs the route id being tracked). */
    fun liveTrackFactory(routeId: String): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            return LiveTrackViewModel(app.webSocketManager, app.routesRepository, routeId) as T
        }
    }
}
