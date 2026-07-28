package com.ridepulse.app.ui.screens.bookings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridepulse.app.data.model.Booking
import com.ridepulse.app.ui.AppViewModelFactory
import com.ridepulse.app.util.QrCodeGenerator
import com.ridepulse.app.util.UiState

@Composable
fun BookingsScreen(factory: AppViewModelFactory) {
    val viewModel: BookingsViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    var expandedBookingId by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("My Bookings") }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = listOf("upcoming", "past", "cancelled").indexOf(viewModel.selectedTab)) {
                listOf("upcoming" to "Upcoming", "past" to "Past", "cancelled" to "Cancelled").forEach { (key, label) ->
                    Tab(
                        selected = viewModel.selectedTab == key,
                        onClick = { viewModel.selectTab(key) },
                        text = { Text(label) }
                    )
                }
            }

            when (val s = state) {
                is UiState.Loading, UiState.Idle -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(s.message) }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No ${viewModel.selectedTab} bookings yet.")
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.data, key = { it.id }) { booking ->
                                BookingCard(
                                    booking = booking,
                                    expanded = expandedBookingId == booking.id,
                                    onToggle = {
                                        expandedBookingId = if (expandedBookingId == booking.id) null else booking.id
                                    },
                                    onCancel = { viewModel.cancel(booking.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: Booking,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCancel: () -> Unit
) {
    ElevatedCard(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ticket #${booking.id.take(8)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${booking.ticketType.replaceFirstChar { it.uppercase() }} • R${"%.2f".format(booking.price)}" +
                            (booking.seatNumber?.let { " • Seat $it" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                AssistChip(onClick = {}, label = { Text(booking.status.replaceFirstChar { it.uppercase() }) })
            }

            if (expanded) {
                Spacer(Modifier.height(16.dp))
                val qrBitmap = remember(booking.qrCode) { QrCodeGenerator.generate(booking.qrCode) }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Scannable digital ticket QR code",
                        modifier = Modifier.size(180.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Show this QR code to the driver to board",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                if (booking.status == "upcoming") {
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel booking")
                    }
                }
            }
        }
    }
}
