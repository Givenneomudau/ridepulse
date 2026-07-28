package com.ridepulse.app.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridepulse.app.ui.AppViewModelFactory

@Composable
fun ProfileScreen(
    factory: AppViewModelFactory,
    onLoggedOut: () -> Unit
) {
    val viewModel: ProfileViewModel = viewModel(factory = factory)
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Profile & Settings") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(56.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(viewModel.userName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(viewModel.userEmail, style = MaterialTheme.typography.bodyMedium)
                }
            }

            SectionTitle("Notifications")
            SettingSwitch("Arrival alerts", settings.notificationsArrival == 1, viewModel::toggleArrivalNotifications)
            SettingSwitch("Delay alerts", settings.notificationsDelay == 1, viewModel::toggleDelayNotifications)
            SettingSwitch("Promotions", settings.notificationsPromo == 1, viewModel::togglePromoNotifications)

            SectionTitle("Accessibility")
            SettingSwitch("Larger text", settings.largeText == 1, viewModel::toggleLargeText)
            SettingSwitch("High contrast", settings.highContrast == 1, viewModel::toggleHighContrast)
            SettingSwitch("Voice guidance", settings.voiceGuidance == 1, viewModel::toggleVoiceGuidance)

            SectionTitle("Appearance")
            SettingSwitch("Dark mode", settings.darkMode == 1, viewModel::toggleDarkMode)

            SectionTitle("Language")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("en" to "English", "af" to "Afrikaans", "zu" to "isiZulu").forEach { (code, label) ->
                    FilterChip(
                        selected = settings.language == code,
                        onClick = { viewModel.setLanguage(code) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            OutlinedButton(
                onClick = {
                    viewModel.logout()
                    onLoggedOut()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Log out")
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Spacer(Modifier.height(20.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
