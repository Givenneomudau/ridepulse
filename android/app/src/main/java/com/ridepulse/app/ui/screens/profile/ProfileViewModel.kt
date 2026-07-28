package com.ridepulse.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridepulse.app.data.model.UserSettings
import com.ridepulse.app.data.repository.AuthRepository
import com.ridepulse.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.localSettings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings(userId = "")
    )

    val userName: String get() = authRepository.currentUserName() ?: "RidePulse User"
    val userEmail: String get() = authRepository.currentUserEmail() ?: ""

    init {
        viewModelScope.launch { settingsRepository.refreshFromServer() }
    }

    fun toggleDarkMode(enabled: Boolean) = update { it.copy(darkMode = if (enabled) 1 else 0) }
    fun toggleLargeText(enabled: Boolean) = update { it.copy(largeText = if (enabled) 1 else 0) }
    fun toggleHighContrast(enabled: Boolean) = update { it.copy(highContrast = if (enabled) 1 else 0) }
    fun toggleVoiceGuidance(enabled: Boolean) = update { it.copy(voiceGuidance = if (enabled) 1 else 0) }
    fun toggleArrivalNotifications(enabled: Boolean) = update { it.copy(notificationsArrival = if (enabled) 1 else 0) }
    fun toggleDelayNotifications(enabled: Boolean) = update { it.copy(notificationsDelay = if (enabled) 1 else 0) }
    fun togglePromoNotifications(enabled: Boolean) = update { it.copy(notificationsPromo = if (enabled) 1 else 0) }
    fun setLanguage(lang: String) = update { it.copy(language = lang) }

    private fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            val current = settings.value
            settingsRepository.updateSettings(transform(current))
        }
    }

    fun logout() = authRepository.logout()
}
