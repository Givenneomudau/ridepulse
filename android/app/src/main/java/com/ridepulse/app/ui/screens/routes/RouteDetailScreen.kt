package com.ridepulse.app.ui.screens.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridepulse.app.ui.AppViewModelFactory
import com.ridepulse.app.util.UiState

@Composable
fun RouteDetailScreen(
    routeId: String,
    factory: AppViewModelFactory,
    onBack: () -> Unit,
    onBooked: (routeId: String) -> Unit
) {
    val viewModel: RouteDetailViewModel = viewModel(factory = factory.routeDetailFactory(routeId))
    val routeState by viewModel.routeState.collectAsStateWithLifecycle()
    val bookingState by viewModel.bookingState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Route Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        when (val s = routeState) {
            is UiState.Loading, UiState.Idle -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(s.message) }
            is UiState.Success -> {
                val route = s.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(Modifier.height(4.dp))
                    Text(route.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("R${"%.2f".format(route.price)} per trip", style = MaterialTheme.typography.bodyMedium)

                    Spacer(Modifier.height(16.dp))
                    Text("Stop-by-stop timeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    route.stops.forEachIndexed { index, stop ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            Icon(Icons.Filled.Circle, contentDescription = null, modifier = Modifier.size(10.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text("${index + 1}. ${stop.name}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Text("Ticket type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("single" to "Single", "return" to "Return", "day" to "Day pass").forEach { (key, label) ->
                            FilterChip(
                                selected = viewModel.ticketType == key,
                                onClick = { viewModel.setTicketType(key) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Text("Select your seat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.height(180.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(viewModel.allSeats) { seat ->
                            val taken = seat in viewModel.takenSeats
                            val selected = seat == viewModel.selectedSeat
                            val bg = when {
                                taken -> MaterialTheme.colorScheme.surfaceVariant
                                selected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .height(40.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                TextButton(onClick = { viewModel.selectSeat(seat) }, enabled = !taken) {
                                    Text(
                                        seat,
                                        color = when {
                                            selected -> MaterialTheme.colorScheme.onPrimary
                                            taken -> MaterialTheme.colorScheme.onSurfaceVariant
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (bookingState is UiState.Error) {
                        Spacer(Modifier.height(8.dp))
                        Text((bookingState as UiState.Error).message, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { viewModel.bookSeat() },
                        enabled = bookingState !is UiState.Loading,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (bookingState is UiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Book this ride")
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }

                if (bookingState is UiState.Success) {
                    AlertDialog(
                        onDismissRequest = { viewModel.dismissBookingResult() },
                        title = { Text("Booking confirmed 🎉") },
                        text = { Text("Your digital ticket is ready in the Bookings tab, complete with a scannable QR code.") },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.dismissBookingResult()
                                onBooked(route.id)
                            }) { Text("Track my bus") }
                        },
                        dismissButton = {
                            TextButton(onClick = { viewModel.dismissBookingResult() }) { Text("Close") }
                        }
                    )
                }
            }
        }
    }
}
