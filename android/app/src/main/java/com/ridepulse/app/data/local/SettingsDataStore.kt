package com.ridepulse.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ridepulse.app.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ridepulse_settings")

/**
 * Local cache of user settings so toggles feel instant and the app still
 * shows the right theme/language before the network round-trip to
 * PUT /api/profile/settings completes (and while offline).
 */
class SettingsDataStore(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val VOICE_GUIDANCE = booleanPreferencesKey("voice_guidance")
        val NOTIF_ARRIVAL = booleanPreferencesKey("notif_arrival")
        val NOTIF_DELAY = booleanPreferencesKey("notif_delay")
        val NOTIF_PROMO = booleanPreferencesKey("notif_promo")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: false }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            userId = "",
            notificationsArrival = if (prefs[Keys.NOTIF_ARRIVAL] != false) 1 else 0,
            notificationsDelay = if (prefs[Keys.NOTIF_DELAY] != false) 1 else 0,
            notificationsPromo = if (prefs[Keys.NOTIF_PROMO] == true) 1 else 0,
            darkMode = if (prefs[Keys.DARK_MODE] == true) 1 else 0,
            largeText = if (prefs[Keys.LARGE_TEXT] == true) 1 else 0,
            highContrast = if (prefs[Keys.HIGH_CONTRAST] == true) 1 else 0,
            voiceGuidance = if (prefs[Keys.VOICE_GUIDANCE] == true) 1 else 0,
            language = prefs[Keys.LANGUAGE] ?: "en"
        )
    }

    suspend fun update(settings: UserSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = settings.darkMode == 1
            prefs[Keys.LARGE_TEXT] = settings.largeText == 1
            prefs[Keys.HIGH_CONTRAST] = settings.highContrast == 1
            prefs[Keys.VOICE_GUIDANCE] = settings.voiceGuidance == 1
            prefs[Keys.NOTIF_ARRIVAL] = settings.notificationsArrival == 1
            prefs[Keys.NOTIF_DELAY] = settings.notificationsDelay == 1
            prefs[Keys.NOTIF_PROMO] = settings.notificationsPromo == 1
            prefs[Keys.LANGUAGE] = settings.language
        }
    }
}
