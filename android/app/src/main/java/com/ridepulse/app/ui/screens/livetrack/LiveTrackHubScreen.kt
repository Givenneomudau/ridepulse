package com.ridepulse.app.ui.screens.livetrack

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridepulse.app.ui.AppViewModelFactory
import com.ridepulse.app.ui.components.RouteCard
import com.ridepulse.app.ui.screens.routes.RoutesViewModel
import com.ridepulse.app.util.UiState

/** Reuses RoutesViewModel purely as a route picker feeding into the full-screen live map. */
@Composable
fun LiveTrackHubScreen(
    factory: AppViewModelFactory,
    onTrackRoute: (String) -> Unit
) {
    val viewModel: RoutesViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Live Track") }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                "Pick a route to see its bus moving in real time",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(12.dp))
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(s.message) }
                is UiState.Success -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(s.data, key = { it.id }) { route ->
                            RouteCard(route = route, onClick = { onTrackRoute(route.id) })
                        }
                    }
                }
            }
        }
    }
}
