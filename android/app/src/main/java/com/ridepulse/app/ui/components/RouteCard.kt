package com.ridepulse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessible
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ridepulse.app.data.model.Route
import com.ridepulse.app.ui.theme.RidePulseGreen
import com.ridepulse.app.ui.theme.RidePulseRed
import com.ridepulse.app.ui.theme.RidePulseYellow

fun occupancyColor(occupancy: String?): Color = when (occupancy) {
    "red" -> RidePulseRed
    "yellow" -> RidePulseYellow
    else -> RidePulseGreen
}

@Composable
fun RouteCard(route: Route, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.DirectionsBus, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(route.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "R${"%.0f".format(route.price)} • ${route.seatsAvailableLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    if (route.isAccessible) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Filled.Accessible,
                            contentDescription = "Wheelchair accessible",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (route.isEco) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Filled.Eco,
                            contentDescription = "Eco-friendly",
                            modifier = Modifier.size(16.dp),
                            tint = RidePulseGreen
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(occupancyColor(route.bus?.occupancy))
            )
        }
    }
}
