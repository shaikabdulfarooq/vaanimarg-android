package com.example.vaanimarg.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocalTaxi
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vaanimarg.data.models.PlaceDto
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.SurfaceFA
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White
import com.example.vaanimarg.util.AppLanguage
import com.example.vaanimarg.util.LocalAppStrings

data class CategoryChipData(
    val id: String,
    val labelEn: String,
    val labelTe: String,
    val icon: ImageVector
)

data class HubData(
    val nameEn: String,
    val nameTe: String,
    val lat: Double,
    val lon: Double
)

val CATEGORY_CHIPS = listOf(
    CategoryChipData("all", "All Places", "అన్ని స్థలాలు", Icons.Default.Place),
    CategoryChipData("auto_stands", "Auto Stands", "ఆటో స్టాండ్లు", Icons.Default.LocalTaxi),
    CategoryChipData("bus_stands", "Bus Stands", "బస్సు స్టాండ్లు", Icons.Default.DirectionsBus),
    CategoryChipData("traffic_signals", "Traffic Signals", "ట్రాఫిక్ సిగ్నల్స్", Icons.Default.Traffic),
    CategoryChipData("hospitals", "Hospitals", "ఆసుపత్రులు", Icons.Default.LocalHospital),
    CategoryChipData("education", "Schools & Colleges", "విద్యాసంస్థలు", Icons.Default.School),
    CategoryChipData("petrol_stations", "Petrol Stations", "పెట్రోల్ బంకులు", Icons.Default.LocalGasStation),
    CategoryChipData("restaurants", "Restaurants", "రెస్టారెంట్లు", Icons.Default.Restaurant),
    CategoryChipData("parking_areas", "Parking Areas", "పార్కింగ్ ప్రాంతాలు", Icons.Default.LocalParking),
    CategoryChipData("public_services", "Public Services", "ప్రభుత్వ సేవలు", Icons.Default.Build)
)

val POPULAR_HUBS = listOf(
    HubData("Samalkot Railway Station", "సమర్లకోట జంక్షన్", 17.050, 82.170),
    HubData("Rajahmundry RTC Complex", "రాజమండ్రి ఆర్టీసీ కాంప్లెక్స్", 17.000, 81.780),
    HubData("Surampalem / Aditya University", "సూరంపాలెం ఆదిత్య యూనివర్సిటీ", 17.087, 82.062),
    HubData("Kakinada Port Bus Stand", "కాకినాడ పోర్ట్ బస్ స్టాండ్", 16.938, 82.241)
)

@Composable
fun TopSearchOverlay(
    viewModel: VaaniMargViewModel,
    onOpenDrawer: () -> Unit,
    onAnimateTo: (Double, Double, Double) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isListening by viewModel.voiceManager.isListening.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()
    val networkStatus by viewModel.networkStatusMessage.collectAsState()

    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Floating White Glassmorphic Search Pill
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = White,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderE4, RoundedCornerShape(16.dp))
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    // Navigation Drawer Menu Button (40dp touch target)
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Drawer",
                            tint = Text11,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Center Search Input with flex sizing (weight(1f)) and unclipped single line
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        if (searchQuery.isEmpty() && !isFocused) {
                            Text(
                                text = strings.searchPlaceholder,
                                color = Text52,
                                fontSize = 14.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            singleLine = true,
                            maxLines = 1,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Text11,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isFocused = it.isFocused }
                        )
                    }

                    // Clear Button
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.onSearchQueryChanged("") },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search",
                                tint = Text52,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Native Voice Search Mic Button
                    IconButton(
                        onClick = { viewModel.startVoiceListening() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Search",
                            tint = if (isListening) Color.Red else Text11,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Directions Button
                    IconButton(
                        onClick = { viewModel.setDirectionsSheetVisible(true) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = "Directions",
                            tint = Charcoal18,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    // EN | తెలుగు Segmented Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(SurfaceFA)
                            .border(1.dp, BorderE4, RoundedCornerShape(20.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EN",
                            fontSize = 10.sp,
                            fontWeight = if (appLanguage == AppLanguage.EN) FontWeight.Bold else FontWeight.Normal,
                            color = if (appLanguage == AppLanguage.EN) White else Text52,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (appLanguage == AppLanguage.EN) Charcoal18 else Color.Transparent)
                                .clickable { viewModel.setLanguage(AppLanguage.EN) }
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                        Text(
                            text = "తెలుగు",
                            fontSize = 10.sp,
                            fontWeight = if (appLanguage == AppLanguage.TE) FontWeight.Bold else FontWeight.Normal,
                            color = if (appLanguage == AppLanguage.TE) White else Text52,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (appLanguage == AppLanguage.TE) Charcoal18 else Color.Transparent)
                                .clickable { viewModel.setLanguage(AppLanguage.TE) }
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Account Avatar or Sign-in
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { viewModel.setAccountMenuVisible(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (userProfile != null) {
                            Text(
                                text = userProfile?.name?.take(1)?.uppercase() ?: "U",
                                fontWeight = FontWeight.Bold,
                                color = White,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Charcoal18)
                                    .wrapContentSize(Alignment.Center)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = strings.signIn,
                                tint = Charcoal18,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Autocomplete & Zero-Query Suggestions Dropdown
                AnimatedVisibility(
                    visible = isFocused,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(White)
                            .heightIn(max = 360.dp)
                            .border(1.dp, BorderE4, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    ) {
                        HorizontalDivider(color = BorderE4, thickness = 1.dp)

                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            if (searchQuery.isBlank()) {
                                // 1. Current Location Quick Action
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.locationTracker.startLocationUpdates()
                                                viewModel.locationTracker.currentLatLng.value?.let { (lat, lon) ->
                                                    onAnimateTo(lat, lon, 16.0)
                                                }
                                                viewModel.onSearchQueryChanged("")
                                            }
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, tint = Charcoal18, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(text = "📍 Your Current GPS Location", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Text11)
                                    }
                                }

                                // 2. Choose on Map Quick Action
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.onSearchQueryChanged("")
                                            }
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Map, contentDescription = null, tint = Charcoal18, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(text = "🗺️ Choose Point on Map", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Text11)
                                    }
                                }

                                // 3. Recent Searches Header
                                if (searchHistory.isNotEmpty()) {
                                    item {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.History, contentDescription = null, tint = Text52, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = "Recent Searches", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Text52)
                                        }
                                    }
                                    items(searchHistory) { historyItem ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.onSearchQueryChanged(historyItem)
                                                }
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                        ) {
                                            Spacer(modifier = Modifier.width(26.dp))
                                            Text(text = historyItem, fontSize = 13.sp, color = Text11)
                                        }
                                    }
                                }

                                // 4. Popular Hubs Header
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Place, contentDescription = null, tint = Text52, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Popular Regional Hubs", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Text52)
                                    }
                                }
                                items(POPULAR_HUBS) { hub ->
                                    val displayName = if (appLanguage == AppLanguage.TE) hub.nameTe else hub.nameEn
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onAnimateTo(hub.lat, hub.lon, 16.0)
                                                viewModel.selectPlace(
                                                    PlaceDto(
                                                        id = "hub_${hub.nameEn.hashCode()}",
                                                        name = hub.nameEn,
                                                        teluguName = hub.nameTe,
                                                        lat = hub.lat,
                                                        lon = hub.lon,
                                                        category = "hub"
                                                    )
                                                )
                                                viewModel.onSearchQueryChanged("")
                                            }
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Text52, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(text = displayName, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Text11)
                                            Text(text = "Andhra Pradesh Transport Hub", fontSize = 11.sp, color = Text52)
                                        }
                                    }
                                }
                            } else {
                                // Live Search Results
                                if (searchResults.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Searching places or loading Photon fallback...",
                                            fontSize = 13.sp,
                                            color = Text52,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                } else {
                                    items(searchResults) { place ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.selectPlace(place)
                                                    onAnimateTo(place.lat, place.lon, 16.0)
                                                    viewModel.onSearchQueryChanged("")
                                                }
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = Text52,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = if (appLanguage == AppLanguage.TE && !place.teluguName.isNullOrBlank()) place.teluguName else place.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Text11
                                                )
                                                if (!place.address.isNullOrBlank()) {
                                                    Text(
                                                        text = place.address,
                                                        fontSize = 12.sp,
                                                        color = Text52
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Horizontal Category Filter Chips (All 10 Requested Categories)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(CATEGORY_CHIPS) { chip ->
                val isSelected = selectedCategory == chip.id
                val chipText = if (appLanguage == AppLanguage.TE) chip.labelTe else chip.labelEn

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) Charcoal18 else White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .border(1.dp, if (isSelected) Charcoal18 else BorderE4, RoundedCornerShape(20.dp))
                        .clickable {
                            if (isSelected) {
                                viewModel.selectCategory("all")
                            } else {
                                viewModel.selectCategory(chip.id)
                            }
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = chip.icon,
                            contentDescription = null,
                            tint = if (isSelected) White else Text11,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = chipText,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) White else Text11
                        )
                    }
                }
            }
        }

        // Visible Diagnostic Status Banner
        if (networkStatus.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceFA,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Charcoal18, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = networkStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Text11,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
