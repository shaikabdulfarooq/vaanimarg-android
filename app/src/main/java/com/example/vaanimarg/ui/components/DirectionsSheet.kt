package com.example.vaanimarg.ui.components

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vaanimarg.data.models.RouteOptionDto
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.SurfaceFA
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White
import com.example.vaanimarg.util.AppLanguage

data class QuickCorridor(val label: String, val orig: String, val dest: String)

val QUICK_CORRIDORS = listOf(
    QuickCorridor("Samalkot → Aditya College", "Samalkot Railway Station", "Aditya Degree & Engineering College, Surampalem"),
    QuickCorridor("Kakinada → Peddapuram", "Kakinada Main Bus Stand", "Peddapuram Main Center"),
    QuickCorridor("Rajahmundry → Samalkot", "Rajahmundry Bus Station", "Samalkot Junction")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectionsSheet(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appLanguage by viewModel.appLanguage.collectAsState()
    val originQuery by viewModel.originQuery.collectAsState()
    val destinationQuery by viewModel.destinationQuery.collectAsState()
    val navigateResponse by viewModel.navigateResponse.collectAsState()
    val selectedRoute by viewModel.selectedRouteOption.collectAsState()
    val isListening by viewModel.voiceManager.isListening.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    var activeInputFocus by remember { mutableStateOf<String?>(null) } // "origin" or "dest"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = White,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Origin ➔ Destination Journey Planner",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Text11
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Google Maps-Style Inputs Container
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceFA,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderE4, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        // Origin Field
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "A", fontWeight = FontWeight.Bold, color = Charcoal18, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (originQuery.isEmpty()) {
                                    Text(text = "Origin / Choose Location", color = Text52, fontSize = 14.sp)
                                }
                                BasicTextField(
                                    value = originQuery,
                                    onValueChange = {
                                        viewModel.setOrigin(it, null)
                                        viewModel.onSearchQueryChanged(it)
                                        activeInputFocus = "origin"
                                    },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 14.sp)
                                )
                            }
                            IconButton(onClick = { viewModel.setUseGpsAsOrigin() }) {
                                Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Use GPS", tint = Charcoal18, modifier = Modifier.size(20.dp))
                            }
                        }

                        HorizontalDivider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                        // Destination Field
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "B", fontWeight = FontWeight.Bold, color = Charcoal18, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (destinationQuery.isEmpty()) {
                                    Text(text = "Destination / Directions Here", color = Text52, fontSize = 14.sp)
                                }
                                BasicTextField(
                                    value = destinationQuery,
                                    onValueChange = {
                                        viewModel.setDestination(it, null)
                                        viewModel.onSearchQueryChanged(it)
                                        activeInputFocus = "dest"
                                    },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 14.sp)
                                )
                            }
                            IconButton(onClick = { viewModel.startVoiceListening() }) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice Input",
                                    tint = if (isListening) Color.Red else Text11,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Swap Button
                    IconButton(
                        onClick = { viewModel.swapOriginDestination() },
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(White)
                            .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                    ) {
                        Icon(imageVector = Icons.Default.SwapVert, contentDescription = "Swap", tint = Text11)
                    }
                }
            }

            // Zero-Query Recommendations / Live Autocomplete Dropdown
            if (searchResults.isNotEmpty() && activeInputFocus != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        searchResults.take(5).forEach { place ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val name = place.name
                                        val point = com.example.vaanimarg.data.models.LocationPoint(place.lat, place.lon, name)
                                        if (activeInputFocus == "origin") {
                                            viewModel.setOrigin(name, point)
                                        } else {
                                            viewModel.setDestination(name, point)
                                        }
                                        activeInputFocus = null
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Map, contentDescription = null, tint = Text52, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = if (appLanguage == AppLanguage.TE && !place.teluguName.isNullOrBlank()) place.teluguName else place.name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Text11)
                                    if (!place.address.isNullOrBlank()) {
                                        Text(text = place.address, fontSize = 11.sp, color = Text52)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Corridor Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QUICK_CORRIDORS) { corridor ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .border(1.dp, BorderE4, RoundedCornerShape(16.dp))
                            .clickable {
                                viewModel.setOrigin(corridor.orig, null)
                                viewModel.setDestination(corridor.dest, null)
                                viewModel.calculateRoute()
                            }
                    ) {
                        Text(
                            text = corridor.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Text11,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Route Action Button with Smart Routing Waterfall
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Charcoal18,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.calculateRoute() }
            ) {
                Text(
                    text = "Find Multi-Modal Routes",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Multi-Alternative Route Tabs & List
            val routes = navigateResponse?.routes ?: emptyList()
            if (routes.isNotEmpty()) {
                Text(
                    text = "Available Options (${routes.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Text11
                )
                Spacer(modifier = Modifier.height(10.dp))

                routes.forEach { option ->
                    RouteOptionCard(
                        option = option,
                        isSelected = selectedRoute?.routeId == option.routeId,
                        appLanguage = appLanguage,
                        onSelect = { viewModel.selectRouteOption(option) },
                        onReplayAudio = { viewModel.replayRouteInstruction() },
                        onSaveRoute = { viewModel.saveRoute(option) },
                        onShareWhatsApp = { shareRouteWhatsApp(context, option, originQuery, destinationQuery) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun RouteOptionCard(
    option: RouteOptionDto,
    isSelected: Boolean,
    appLanguage: AppLanguage,
    onSelect: () -> Unit,
    onReplayAudio: () -> Unit,
    onSaveRoute: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val titleText = if (appLanguage == AppLanguage.TE && !option.titleTe.isNullOrBlank()) option.titleTe else option.title

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) White else SurfaceFA,
        shadowElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) Charcoal18 else BorderE4, RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .padding(14.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (option.mode.contains("cab", ignoreCase = true)) Icons.Default.LocalTaxi else Icons.Default.DirectionsBus,
                        contentDescription = null,
                        tint = Charcoal18,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = titleText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Text11
                    )
                }

                Text(
                    text = "₹${option.totalFare.toInt()}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Charcoal18
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${option.totalDurationMinutes} mins • ${option.distanceKm} km",
                    fontSize = 13.sp,
                    color = Text52,
                    fontWeight = FontWeight.Medium
                )
                if (option.cutoffTime != null) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Cutoff", tint = Color(0xFFD97706), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Cutoff: ${option.cutoffTime}",
                            fontSize = 11.sp,
                            color = Color(0xFFD97706),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Telugu Voice Guidance Banner in Noto Sans Telugu
            val spokenText = if (appLanguage == AppLanguage.TE) option.spokenInstructionTe else option.spokenInstructionEn
            if (!spokenText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceFA)
                        .clickable(onClick = onReplayAudio)
                        .padding(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Audio", tint = Charcoal18, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = spokenText,
                        fontSize = 12.sp,
                        color = Text11,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Step-by-step intermediate stops & landmarks
            if (option.segments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column {
                    option.segments.forEachIndexed { idx, seg ->
                        val segTitle = if (appLanguage == AppLanguage.TE && !seg.titleTe.isNullOrBlank()) seg.titleTe else seg.title
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                            Text(text = "${idx + 1}.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = segTitle, fontSize = 13.sp, color = Text11, modifier = Modifier.weight(1f))
                            Text(text = "₹${seg.fare.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
                        }
                    }
                }
            }

            // Itemized Fare Breakdown Table Expandable
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = if (isExpanded) "Hide Itemized Fare Breakdown" else "View Itemized Fare Breakdown",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Charcoal18
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Charcoal18,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (isExpanded && option.fareBreakdown != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceFA,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Base Fare: ₹${option.fareBreakdown.baseFare}", fontSize = 12.sp, color = Text52)
                        Text(text = "Distance Charge: ₹${option.fareBreakdown.busFare}", fontSize = 12.sp, color = Text52)
                        Text(text = "Waiting / Night Surcharge: ₹${option.fareBreakdown.autoFare}", fontSize = 12.sp, color = Text52)
                        HorizontalDivider(color = BorderE4, thickness = 1.dp)
                        Text(text = "Total Estimated Fare: ₹${option.totalFare}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
                        Text(text = "*Tariff aligned with APSRTC & Regional Transport Authority guidelines.", fontSize = 10.sp, color = Text52)
                    }
                }
            }

            // Actions Row
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
                            .clickable(onClick = onSaveRoute)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Icon(imageVector = Icons.Default.Bookmark, contentDescription = "Save", tint = Text11, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Save Route", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Text11)
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 1-Tap WhatsApp Share (#25D366)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF25D366),
                        modifier = Modifier.clickable(onClick = onShareWhatsApp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "WhatsApp Share", tint = White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "WhatsApp Share", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = White)
                        }
                    }
                }
            }
        }
    }
}

private fun shareRouteWhatsApp(
    context: Context,
    route: RouteOptionDto,
    origin: String,
    dest: String
) {
    val text = "🚌 VaaniMarg Verified Route Plan: $origin ➔ $dest\n" +
            "• Mode: ${route.title}\n" +
            "• Total Fare: ₹${route.totalFare}\n" +
            "• Duration: ${route.totalDurationMinutes} mins | Distance: ${route.distanceKm} km\n" +
            "• Evening Cutoff: ${route.cutoffTime ?: "Normal Service"}\n" +
            "Download VaaniMarg App for live vernacular transit updates!"

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        setPackage("com.whatsapp")
    }
    val finalIntent = if (intent.resolveActivity(context.packageManager) != null) {
        intent
    } else {
        Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }, "Share Route")
    }
    context.startActivity(finalIntent)
}
