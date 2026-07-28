package com.ridepulse.app

import android.app.Application
import com.ridepulse.app.data.local.RidePulseDatabase
import com.ridepulse.app.data.local.SettingsDataStore
import com.ridepulse.app.data.local.TokenManager
import com.ridepulse.app.data.network.RetrofitClient
import com.ridepulse.app.data.network.WebSocketManager
import com.ridepulse.app.data.repository.AuthRepository
import com.ridepulse.app.data.repository.BookingsRepository
import com.ridepulse.app.data.repository.RoutesRepository
import com.ridepulse.app.data.repository.SettingsRepository

/**
 * Lightweight manual dependency container. A real production app would use
 * Hilt/Koin, but a hand-rolled container keeps the prototype easy to read
 * and avoids extra annotation-processing setup for a course assignment.
 */
class RidePulseApp : Application() {

    lateinit var tokenManager: TokenManager
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var routesRepository: RoutesRepository
        private set
    lateinit var bookingsRepository: BookingsRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var webSocketManager: WebSocketManager
        private set

    override fun onCreate() {
        super.onCreate()

        tokenManager = TokenManager(this)
        RetrofitClient.init(tokenManager)

        val db = RidePulseDatabase.getInstance(this)
        val settingsDataStore = SettingsDataStore(this)

        authRepository = AuthRepository(RetrofitClient.api, tokenManager)
        routesRepository = RoutesRepository(RetrofitClient.api, db.cachedRouteDao())
        bookingsRepository = BookingsRepository(RetrofitClient.api)
        settingsRepository = SettingsRepository(RetrofitClient.api, settingsDataStore)
        webSocketManager = WebSocketManager(tokenManager, RetrofitClient.okHttpClient)
    }
}
