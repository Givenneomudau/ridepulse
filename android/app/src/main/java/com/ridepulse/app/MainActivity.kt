package com.ridepulse.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ridepulse.app.data.model.UserSettings
import com.ridepulse.app.ui.AppViewModelFactory
import com.ridepulse.app.ui.navigation.RidePulseNavGraph
import com.ridepulse.app.ui.theme.RidePulseTheme

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* Results handled implicitly — screens gracefully degrade without location/notifications. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestRuntimePermissions()

        val app = application as RidePulseApp
        val factory = AppViewModelFactory(app)

        setContent {
            val settings by app.settingsRepository.localSettings.collectAsState(initial = UserSettings(userId = ""))

            RidePulseTheme(
                darkTheme = settings.darkMode == 1,
                highContrast = settings.highContrast == 1,
                largeText = settings.largeText == 1
            ) {
                RidePulseNavGraph(factory = factory, startLoggedIn = app.authRepository.isLoggedIn())
            }
        }
    }

    private fun requestRuntimePermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }
}
