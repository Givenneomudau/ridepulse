package com.ridepulse.app.ui.screens.livetrack

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.ridepulse.app.ui.AppViewModelFactory
import com.ridepulse.app.ui.components.occupancyColor
import com.ridepulse.app.util.UiState

@Composable
fun LiveTrackScreen(
    routeId: String,
    factory: AppViewModelFactory,
    onBack: () -> Unit
) {
    val viewModel: LiveTrackViewModel = viewModel(factory = factory.liveTrackFactory(routeId))
    val routeState by viewModel.routeState.collectAsStateWithLifecycle()
    val livePosition by viewModel.livePosition.collectAsStateWithLifecycle()
    val connectionError by viewModel.connectionError.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val route = (routeState as? UiState.Success)?.data
    val fallbackStop = route?.stops?.firstOrNull()
    val currentLatLng = livePosition?.let { LatLng(it.lat, it.lng) }
        ?: fallbackStop?.let { LatLng(it.lat, it.lng) }
        ?: LatLng(-26.1876, 28.2406)

    val animatedLat by animateFloatAsState(currentLatLng.latitude.toFloat(), tween(1200), label = "lat")
    val animatedLng by animateFloatAsState(currentLatLng.longitude.toFloat(), tween(1200), label = "lng")

    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLatLng, 15f)
    }

    LaunchedEffect(animatedLat, animatedLng) {
        cameraState.position = CameraPosition.fromLatLngZoom(
            LatLng(animatedLat.toDouble(), animatedLng.toDouble()), cameraState.position.zoom
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraState,
            properties = MapProperties(isMyLocationEnabled = false)
        ) {
            route?.stops?.forEach { stop ->
                Marker(
                    state = MarkerState(position = LatLng(stop.lat, stop.lng)),
                    title = stop.name,
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                )
            }
            Marker(
                state = MarkerState(position = LatLng(animatedLat.toDouble(), animatedLng.toDouble())),
                title = route?.name ?: "Bus",
                snippet = livePosition?.let { "Next stop: ${it.nextStop} • ETA ${it.etaMinutes} min" },
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
            )
            route?.stops?.zipWithNext()?.forEach { (a, b) ->
                Polyline(points = listOf(LatLng(a.lat, a.lng), LatLng(b.lat, b.lng)))
            }
        }

        // Top bar overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPaddingCompat()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilledIconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
            FilledIconButton(onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Track my ${route?.name ?: "bus"} live on RidePulse!")
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share live tracking link"))
            }) { Icon(Icons.Filled.Share, contentDescription = "Share live link") }
        }

        // Bottom info card
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        route?.name ?: "Loading route…",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(occupancyColor(livePosition?.occupancy ?: route?.bus?.occupancy))
                    )
                }
                Spacer(Modifier.height(6.dp))
                livePosition?.let {
                    Text("Next stop: ${it.nextStop} • ETA ${it.etaMinutes} min", style = MaterialTheme.typography.bodyMedium)
                    Text("${it.seatsAvailable} of ${it.seatsTotal} seats free", style = MaterialTheme.typography.bodyMedium)
                } ?: Text("Connecting to live GPS feed…", style = MaterialTheme.typography.bodyMedium)

                route?.bus?.driverName?.let {
                    Spacer(Modifier.height(6.dp))
                    Text("Driver: $it • ${route.bus.plate ?: ""}", style = MaterialTheme.typography.bodySmall)
                }

                connectionError?.let { error ->
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = viewModel::retryConnection) { Text("Retry") }
                    }
                }
            }
        }
    }
}

// Small helper to avoid pulling in a separate accompanist-systemuicontroller dependency just for padding.
@androidx.compose.runtime.Composable
private fun Modifier.statusBarsPaddingCompat(): Modifier = this.padding(top = 24.dp)
