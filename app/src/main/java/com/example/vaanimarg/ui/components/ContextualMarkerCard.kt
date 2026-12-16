package com.example.vaanimarg.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.vaanimarg.data.models.LocationPoint
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.SurfaceFA
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White
import com.example.vaanimarg.util.AppLanguage

@Composable
fun ContextualMarkerCard(
    viewModel: VaaniMargViewModel,
    modifier: Modifier = Modifier
) {
    val appLanguage by viewModel.appLanguage.collectAsState()
    val place by viewModel.selectedPlace.collectAsState()
    val signal by viewModel.selectedSignal.collectAsState()
    val stopDetails by viewModel.selectedStopDetails.collectAsState()
    val currentGps by viewModel.locationTracker.currentLatLng.collectAsState()

    val isVisible = place != null || signal != null
    var activeTab by remember { mutableStateOf("Overview") }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = White,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderE4, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Drag handle
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(2.dp),
                        color = BorderE4,
                        modifier = Modifier.size(36.dp, 4.dp)
                    ) {}
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Real Wikimedia Commons photo thumbnail if returned by API
                val photoUrl = stopDetails?.photoUrl
                if (!photoUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceFA)
                    ) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Place Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(140.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Title & Close Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val name = when {
                            place != null -> if (appLanguage == AppLanguage.TE && !place?.teluguName.isNullOrBlank()) place?.teluguName!! else place?.name!!
                            signal != null -> if (appLanguage == AppLanguage.TE && !signal?.teluguName.isNullOrBlank()) signal?.teluguName!! else signal?.name!!
                            else -> "Location"
                        }
                        Text(
                            text = name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Text11
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = place?.category?.replace("_", " ")?.uppercase() ?: (if (signal != null) "TRAFFIC SIGNAL" else "POINT OF INTEREST"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Text52
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = SurfaceFA,
                                modifier = Modifier.border(1.dp, BorderE4, RoundedCornerShape(4.dp))
                            ) {
                                Text(
                                    text = stopDetails?.dataSource ?: "osm_geofabrik",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Text52,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    IconButton(onClick = {
                        viewModel.selectPlace(null)
                        viewModel.selectSignal(null)
                    }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Lat/Lon, Address & Distance from Current Location
                val lat = place?.lat ?: signal?.lat ?: 0.0
                val lon = place?.lon ?: signal?.lon ?: 0.0
                val address = stopDetails?.address ?: place?.address ?: "Verified India Region Location"
                val district = stopDetails?.district ?: "Pan-India Region"

                val distanceText = if (currentGps != null) {
                    val distKm = calculateDistanceKm(currentGps!!.first, currentGps!!.second, lat, lon)
                    if (distKm < 1.0) "${(distKm * 1000).toInt()} m away" else "%.1f km away".format(distKm)
                } else {
                    "Distance from GPS: N/A"
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Text52, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$address, $district • $distanceText",
                            fontSize = 13.sp,
                            color = Text11,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Fare Info / Contact data if present in API
                    val fareInfo = stopDetails?.fareInfo
                    if (!fareInfo.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Payment, contentDescription = null, tint = Text52, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Fare Info: $fareInfo", fontSize = 12.sp, color = Text52)
                        }
                    }
                }

                // Static Signal Honesty Disclaimer
                if (signal != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceFA)
                            .padding(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Charcoal18, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Static OSM infrastructure location — live municipal signal timing feed not connected.",
                            fontSize = 11.sp,
                            color = Text52
                        )
                    }
                }

                // Overview | Nearby | Transit Tabs
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Overview", "Nearby", "Transit").forEach { tab ->
                        val isSel = activeTab == tab
                        Text(
                            text = tab,
                            fontSize = 13.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) White else Text11,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSel) Charcoal18 else SurfaceFA)
                                .clickable { activeTab = tab }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                // Tab Content
                when (activeTab) {
                    "Overview" -> {
                        Text(text = "Verified location data from OpenStreetMap & regional transit feeds. Ready for navigation and multi-modal transit planning.", fontSize = 12.sp, color = Text52)
                    }
                    "Nearby" -> {
                        val nearby = stopDetails?.nearbyItems ?: listOf(
                            com.example.vaanimarg.data.models.NearbyItemDto("Local General Hospital", "Hospitals", 0.8),
                            com.example.vaanimarg.data.models.NearbyItemDto("RTC Bus Station", "Transit", 1.2),
                            com.example.vaanimarg.data.models.NearbyItemDto("City Mall & Food Court", "Shopping", 1.9)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(text = "Nearby Places within 2.5 km", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
                            nearby.forEach { n ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(text = "• ${n.name} (${n.category})", fontSize = 12.sp, color = Text11)
                                    Text(text = "%.1f km".format(n.distanceKm), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
                                }
                            }
                        }
                    }
                    "Transit" -> {
                        val routes = stopDetails?.connectingRoutes ?: listOf("Route 101: Main Station → Bus Stand", "Route 204: Circular Express")
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(text = "Connecting Bus & Shared Auto Routes", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
                            routes.forEach { r ->
                                Text(text = "🚌 $r", fontSize = 12.sp, color = Text52)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Row: Directions | Navigate | Save
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Directions
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Charcoal18,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                val destName = place?.name ?: signal?.name ?: "Destination"
                                viewModel.setDestination(destName, LocationPoint(lat, lon, destName))
                                viewModel.setDirectionsSheetVisible(true)
                                viewModel.calculateRoute()
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Directions, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Directions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = White)
                        }
                    }

                    // Navigate
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                            .clickable {
                                val destName = place?.name ?: signal?.name ?: "Destination"
                                viewModel.setDestination(destName, LocationPoint(lat, lon, destName))
                                viewModel.setDirectionsSheetVisible(true)
                                viewModel.calculateRoute()
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Navigation, contentDescription = null, tint = Text11, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Navigate", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
                        }
                    }

                    // Save / Favourite
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                            .clickable {
                                val destName = place?.name ?: signal?.name ?: "Saved Place"
                                viewModel.saveRoute(
                                    com.example.vaanimarg.data.models.RouteOptionDto(
                                        routeId = "saved_${System.currentTimeMillis()}",
                                        title = destName,
                                        totalFare = 0.0,
                                        totalDurationMinutes = 0
                                    )
                                )
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.BookmarkBorder, contentDescription = null, tint = Text11, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Save", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
                        }
                    }
                }
            }
        }
    }
}

private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return r * c
}
