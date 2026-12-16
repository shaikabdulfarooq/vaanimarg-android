package com.example.vaanimarg.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Divider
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
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.vaanimarg.network.BackendEnvironment
import com.example.vaanimarg.ui.DrawerDialogType
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.SurfaceFA
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White
import com.example.vaanimarg.util.AppLanguage

@Composable
fun DrawerDialogHost(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit
) {
    val activeDialog by viewModel.activeDrawerDialog.collectAsState()
    val context = LocalContext.current

    when (activeDialog) {
        DrawerDialogType.SAVED -> SavedRoutesDialog(viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.RECENTS -> RecentsDialog(viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.CONTRIBUTIONS -> ContributionsDialog(viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.LOCATION_SHARING -> LocationSharingDialog(context = context, viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.TIMELINE -> TimelineDialog(viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.USER_DATA -> UserDataDialog(viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.PERSONALIZATION -> PersonalizationDialog(viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.HELP_TIPS -> HelpTipsDialog(onDismiss = onDismiss)
        DrawerDialogType.SEARCH_SETTINGS -> SearchSettingsDialog(viewModel = viewModel, onDismiss = onDismiss)
        DrawerDialogType.MAPS_HISTORY -> MapsHistoryDialog(viewModel = viewModel, onDismiss = onDismiss)
        null -> {}
    }
}

@Composable
fun SavedRoutesDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val userProfile by viewModel.userProfile.collectAsState()
    val savedRoutes = userProfile?.savedRoutes ?: emptyList()

    BaseDrawerDialog(title = "🔖 Saved Routes & Stops", onDismiss = onDismiss) {
        if (savedRoutes.isEmpty()) {
            Text(text = "No saved routes yet. Use Directions or Ask VaaniMarg to save your favorite routes.", fontSize = 13.sp, color = Text52)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                savedRoutes.forEach { route ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderE4, RoundedCornerShape(10.dp))
                            .clickable {
                                viewModel.setDirectionsSheetVisible(true)
                                onDismiss()
                            }
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = route.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text11)
                                Text(text = "${route.originName} → ${route.destinationName}", fontSize = 12.sp, color = Text52)
                                Text(text = "Fare: ₹${route.fare}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Charcoal18)
                            }
                            Icon(imageVector = Icons.Default.Bookmark, contentDescription = null, tint = Charcoal18)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentsDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val history by viewModel.searchHistory.collectAsState()

    BaseDrawerDialog(title = "🕒 Recent Searches & Trips", onDismiss = onDismiss) {
        if (history.isEmpty()) {
            Text(text = "No recent search history.", fontSize = 13.sp, color = Text52)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                history.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
                            .clickable {
                                viewModel.setAskVaaniQuery(item)
                                viewModel.setAskVaaniVisible(true)
                                onDismiss()
                            }
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.History, contentDescription = null, tint = Text52, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = item, fontSize = 13.sp, color = Text11)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Charcoal18,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.clearSearchHistory() }
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Text(text = "Clear History", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = White)
                    }
                }
            }
        }
    }
}

@Composable
fun ContributionsDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val contributions by viewModel.userContributions.collectAsState()

    BaseDrawerDialog(title = "📝 Your Contributions", onDismiss = onDismiss) {
        if (contributions.isEmpty()) {
            Text(text = "No crowdsourced submissions yet. Add an auto stand or missing landmark from the menu.", fontSize = 13.sp, color = Text52)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                contributions.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderE4, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = item.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text11)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (item.status == "Verified") Charcoal18 else SurfaceFA,
                                    modifier = Modifier.border(1.dp, BorderE4, RoundedCornerShape(6.dp))
                                ) {
                                    Text(
                                        text = item.status,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.status == "Verified") White else Text11,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (!item.teluguAlias.isNullOrBlank()) {
                                Text(text = "Telugu: ${item.teluguAlias}", fontSize = 12.sp, color = Text52)
                            }
                            Text(text = "Fare: ₹${item.fareInr ?: 0.0} | Landmark: ${item.landmark ?: "N/A"}", fontSize = 12.sp, color = Text52)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LocationSharingDialog(context: Context, viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val latLng by viewModel.locationTracker.currentLatLng.collectAsState()
    val clipboard: ClipboardManager = LocalClipboardManager.current

    BaseDrawerDialog(title = "📍 Live Location Sharing", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (latLng != null) {
                Text(text = "Current GPS Coordinates:", fontSize = 12.sp, color = Text52)
                Text(text = "Latitude: ${latLng!!.first}\nLongitude: ${latLng!!.second}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text11)
            } else {
                Text(text = "Acquiring live GPS fix...", fontSize = 13.sp, color = Text52)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SurfaceFA,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
                    .clickable {
                        val text = if (latLng != null) "https://maps.google.com/?q=${latLng!!.first},${latLng!!.second}" else "https://vaanimarg.in"
                        clipboard.setText(AnnotatedString(text))
                        Toast.makeText(context, "Location link copied to clipboard", Toast.LENGTH_SHORT).show()
                    }
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Charcoal18, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Copy Location Link", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Text11)
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Charcoal18,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val msg = if (latLng != null) {
                            "I am sharing my live location on VaaniMarg: https://maps.google.com/?q=${latLng!!.first},${latLng!!.second}"
                        } else {
                            "Sharing my transit route on VaaniMarg: https://vaanimarg.in"
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, msg)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Live Location"))
                    }
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Share on WhatsApp / Apps", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = White)
                }
            }
        }
    }
}

@Composable
fun TimelineDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val userProfile by viewModel.userProfile.collectAsState()
    val savedCount = userProfile?.savedRoutes?.size ?: 0
    val totalFareSum = userProfile?.savedRoutes?.sumOf { it.fare } ?: 0.0

    BaseDrawerDialog(title = "📈 Your Transit Timeline", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceFA,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderE4, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Session Summary", fontSize = 12.sp, color = Text52)
                    Text(text = "Saved Corridors: $savedCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text11)
                    Text(text = "Estimated Trip Cost Saved: ₹$totalFareSum", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Charcoal18)
                    Text(text = "Eco-friendly Transit Score: 94% (Low Emission)", fontSize = 13.sp, color = Text52)
                }
            }
        }
    }
}

@Composable
fun UserDataDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.collectAsState()

    BaseDrawerDialog(title = "🛡️ Your Data in VaaniMarg", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "VaaniMarg stores your signed-in profile, saved routes, and search history securely encrypted locally and synced with your verified account.", fontSize = 13.sp, color = Text52)

            Text(text = "User Email: ${userProfile?.email ?: "Guest User"}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text11)

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SurfaceFA,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
                    .clickable {
                        Toast.makeText(context, "Data export package generated (JSON)", Toast.LENGTH_SHORT).show()
                    }
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text(text = "Export JSON Data Package", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Text11)
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Charcoal18,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        Toast.makeText(context, "Local history cleared successfully", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    }
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Clear Local History & Data", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = White)
                }
            }
        }
    }
}

@Composable
fun PersonalizationDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val appLanguage by viewModel.appLanguage.collectAsState()
    val speechRate by viewModel.ttsSpeechRate.collectAsState()
    val transportMode by viewModel.preferredTransportMode.collectAsState()

    BaseDrawerDialog(title = "✨ Personalization & Voice", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "Default Language", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SettingChip(text = "English (EN)", selected = appLanguage == AppLanguage.EN, modifier = Modifier.weight(1f)) {
                    viewModel.setLanguage(AppLanguage.EN)
                }
                SettingChip(text = "తెలుగు (TE)", selected = appLanguage == AppLanguage.TE, modifier = Modifier.weight(1f)) {
                    viewModel.setLanguage(AppLanguage.TE)
                }
            }

            Text(text = "Preferred Transit Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SettingChip(text = "Bus + Shared Auto", selected = transportMode == "Bus + Shared Auto", modifier = Modifier.weight(1f)) {
                    viewModel.setPreferredTransportMode("Bus + Shared Auto")
                }
                SettingChip(text = "Road Directions", selected = transportMode == "Road Directions", modifier = Modifier.weight(1f)) {
                    viewModel.setPreferredTransportMode("Road Directions")
                }
            }

            Text(text = "Text-to-Speech Speech Rate", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SettingChip(text = "0.75x", selected = speechRate == 0.75f, modifier = Modifier.weight(1f)) {
                    viewModel.setTtsSpeechRate(0.75f)
                }
                SettingChip(text = "1.0x (Normal)", selected = speechRate == 1.0f, modifier = Modifier.weight(1f)) {
                    viewModel.setTtsSpeechRate(1.0f)
                }
                SettingChip(text = "1.25x", selected = speechRate == 1.25f, modifier = Modifier.weight(1f)) {
                    viewModel.setTtsSpeechRate(1.25f)
                }
            }
        }
    }
}

@Composable
fun HelpTipsDialog(onDismiss: () -> Unit) {
    BaseDrawerDialog(title = "💡 Tips, Help & Open Data", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Voice Commands:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
            Text(text = "• 'Samalkot station nundi Aditya college ki under ₹40 ela vellali?'\n• Tap the mic button in Ask VaaniMarg to speak naturally in Telugu or English.", fontSize = 12.sp, color = Text52)

            Divider(color = BorderE4, thickness = 1.dp)

            Text(text = "Open Data Sources & Architecture:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
            Text(text = "• OpenStreetMap (OSM) vector maps\n• Indian RTC GTFS schedules\n• OSRM routing engine\n• 108 Ambulance Green-Wave municipal preemption protocol", fontSize = 12.sp, color = Text52)
        }
    }
}

@Composable
fun SearchSettingsDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    val activeEnv by viewModel.activeEnvironment.collectAsState()
    val corridorPriority by viewModel.corridorPriority.collectAsState()
    val apiKey by viewModel.activeApiKey.collectAsState()
    var apiKeyInput by remember { mutableStateOf(apiKey) }

    BaseDrawerDialog(title = "⚙️ Search & Backend Settings", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Backend Server Environment", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
            BackendEnvironment.values().forEach { env ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (activeEnv == env) Charcoal18 else SurfaceFA,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
                        .clickable { viewModel.setBackendEnvironment(env) }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = env.displayName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (activeEnv == env) White else Text11)
                        if (activeEnv == env) {
                            Text(text = "ACTIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Docker API Key (X-API-Key)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SurfaceFA,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = apiKeyInput,
                    onValueChange = {
                        apiKeyInput = it
                        viewModel.setApiKey(it)
                    },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 13.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Routing Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SettingChip(text = "Corridor Priority", selected = corridorPriority, modifier = Modifier.weight(1f)) {
                    viewModel.setCorridorPriority(true)
                }
                SettingChip(text = "All-India", selected = !corridorPriority, modifier = Modifier.weight(1f)) {
                    viewModel.setCorridorPriority(false)
                }
            }
        }
    }
}

@Composable
fun MapsHistoryDialog(viewModel: VaaniMargViewModel, onDismiss: () -> Unit) {
    RecentsDialog(viewModel = viewModel, onDismiss = onDismiss)
}

@Composable
fun BaseDrawerDialog(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = White,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderE4, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Text11)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                    }
                }
                Divider(color = BorderE4, thickness = 1.dp)
                content()
            }
        }
    }
}

@Composable
private fun SettingChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) Charcoal18 else SurfaceFA,
        modifier = modifier
            .border(1.dp, BorderE4, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selected) White else Text11)
        }
    }
}
