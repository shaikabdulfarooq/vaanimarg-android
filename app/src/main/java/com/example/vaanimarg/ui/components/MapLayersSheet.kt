package com.example.vaanimarg.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vaanimarg.ui.MapStyleType
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.SurfaceFA
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapLayersSheet(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentStyle by viewModel.mapStyle.collectAsState()
    val isMeasuring by viewModel.isMeasuringDistance.collectAsState()
    val radiusKm by viewModel.travelTimeRadiusKm.collectAsState()
    val aqi by viewModel.airQualityAqi.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = White,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Map Details & Tools", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Text11)
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "Map Type", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text52)
            Spacer(modifier = Modifier.height(8.dp))

            // Map Style Grid
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MapStyleType.entries.forEach { style ->
                    val isSel = currentStyle == style
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) Charcoal18 else SurfaceFA,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, if (isSel) Charcoal18 else BorderE4, RoundedCornerShape(12.dp))
                            .clickable { viewModel.setMapStyle(style) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Layers, contentDescription = null, tint = if (isSel) White else Text11)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = style.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) White else Text11)
                        }
                    }
                }
            }

            HorizontalDivider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 16.dp))

            Text(text = "Map Tools & Overlays", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text52)
            Spacer(modifier = Modifier.height(10.dp))

            // Measure Distance Tool
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.setMeasuringDistance(!isMeasuring) }
                    .padding(vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Rule, contentDescription = null, tint = Text11)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "📏 Measure Distance", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Text11)
                        Text(text = if (isMeasuring) "Active - Tap points on map" else "Multi-point ruler", fontSize = 12.sp, color = Text52)
                    }
                }
                Text(text = if (isMeasuring) "ON" else "OFF", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isMeasuring) Charcoal18 else Text52)
            }

            // Travel Time Radius Rings Tool
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val nextRadius = when (radiusKm) {
                            null -> 5.0
                            5.0 -> 10.0
                            10.0 -> 15.0
                            else -> null
                        }
                        viewModel.setTravelTimeRadiusKm(nextRadius)
                    }
                    .padding(vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Timer, contentDescription = null, tint = Text11)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "⏱️ Travel Time Radius", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Text11)
                        Text(text = if (radiusKm != null) "Isoline radius: ${radiusKm?.toInt()} km" else "Show 10/20/30 min travel distance", fontSize = 12.sp, color = Text52)
                    }
                }
                Text(text = radiusKm?.let { "${it.toInt()} km" } ?: "OFF", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Charcoal18)
            }

            // Air Quality Overlay
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Air, contentDescription = null, tint = Text11)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Air Quality (Open-Meteo)", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Text11)
                        Text(text = "Real-time AQI index", fontSize = 12.sp, color = Text52)
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = SurfaceFA, modifier = Modifier.border(1.dp, BorderE4, RoundedCornerShape(12.dp))) {
                    Text(text = "AQI: ${aqi ?: 48} (Good)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text11, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }
    }
}
