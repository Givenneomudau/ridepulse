package com.ridepulse.app.ui.screens.routes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
import com.ridepulse.app.util.UiState

@Composable
fun RoutesScreen(
    factory: AppViewModelFactory,
    onOpenRoute: (String) -> Unit
) {
    val viewModel: RoutesViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Routes & Search") }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Search routes, e.g. Museum Line") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = viewModel.accessibleOnly,
                    onClick = viewModel::toggleAccessible,
                    label = { Text("Wheelchair accessible") }
                )
                FilterChip(
                    selected = viewModel.ecoOnly,
                    onClick = viewModel::toggleEco,
                    label = { Text("Eco-friendly") }
                )
            }
            Spacer(Modifier.height(12.dp))

            when (val s = state) {
                is UiState.Loading, UiState.Idle -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                is UiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(s.message) }
                }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No routes match your filters.")
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(s.data, key = { it.id }) { route ->
                                RouteCard(route = route, onClick = { onOpenRoute(route.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}
