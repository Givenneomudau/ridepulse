package com.ridepulse.app.data.repository

import com.ridepulse.app.data.local.SettingsDataStore
import com.ridepulse.app.data.model.UserSettings
import com.ridepulse.app.data.network.ApiService
import com.ridepulse.app.data.network.safeApiCall
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val api: ApiService,
    private val localStore: SettingsDataStore
) {
    /** Local-first flow so the UI (theme, text size, language) reacts instantly. */
    val localSettings: Flow<UserSettings> = localStore.settingsFlow
    val darkModeFlow: Flow<Boolean> = localStore.darkModeFlow

    suspend fun refreshFromServer(): Result<UserSettings> =
        safeApiCall { api.getSettings() }.map { it.settings }
            .onSuccess { localStore.update(it) }

    suspend fun updateSettings(settings: UserSettings): Result<UserSettings> {
        // Optimistically update local state so toggles feel instant.
        localStore.update(settings)

        val payload = mapOf(
            "notifications_arrival" to settings.notificationsArrival,
            "notifications_delay" to settings.notificationsDelay,
            "notifications_promo" to settings.notificationsPromo,
            "dark_mode" to settings.darkMode,
            "large_text" to settings.largeText,
            "high_contrast" to settings.highContrast,
            "voice_guidance" to settings.voiceGuidance,
            "language" to settings.language
        )

        return safeApiCall { api.updateSettings(payload) }.map { it.settings }
            .onSuccess { localStore.update(it) }
    }
}
