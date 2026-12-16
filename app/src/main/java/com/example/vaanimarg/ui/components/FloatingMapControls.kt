package com.example.vaanimarg.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Streetview
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.GreenWave108Active
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.White

@Composable
fun FloatingMapControls(
    viewModel: VaaniMargViewModel,
    onZoomIn: () -> Unit = {},
    onZoomOut: () -> Unit = {},
    onLocateMe: () -> Unit = { viewModel.locationTracker.startLocationUpdates() },
    onRecenter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isGreenWaveActive by viewModel.isGreenWaveActive.collectAsState()

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .navigationBarsPadding()
            .padding(end = 12.dp, bottom = 24.dp)
    ) {
        // 🚑 108 Green-Wave Toggle Pill (placed neatly above stack)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (isGreenWaveActive) GreenWave108Active else White,
            shadowElevation = 6.dp,
            modifier = Modifier
                .border(1.dp, if (isGreenWaveActive) GreenWave108Active else BorderE4, RoundedCornerShape(20.dp))
                .clickable { viewModel.toggleGreenWaveMode() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocalHospital,
                    contentDescription = "108 Green Wave",
                    tint = if (isGreenWaveActive) White else Charcoal18,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "108 Green-Wave",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isGreenWaveActive) White else Text11
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Unified Zoom In (+) and Zoom Out (-) Pill Container
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = White,
            shadowElevation = 6.dp,
            modifier = Modifier
                .size(44.dp, 88.dp)
                .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Zoom In
                Surface(
                    color = White,
                    modifier = Modifier
                        .size(44.dp, 43.dp)
                        .clickable(onClick = onZoomIn)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Zoom In", tint = Charcoal18, modifier = Modifier.size(20.dp))
                    }
                }
                HorizontalDivider(color = BorderE4, thickness = 1.dp)
                // Zoom Out
                Surface(
                    color = White,
                    modifier = Modifier
                        .size(44.dp, 43.dp)
                        .clickable(onClick = onZoomOut)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Zoom Out", tint = Charcoal18, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // My Location Button (44x44 touch target)
        MapControlButton(
            icon = Icons.Default.MyLocation,
            contentDescription = "My Location",
            onClick = onLocateMe
        )

        // Recenter Button
        MapControlButton(
            icon = Icons.Default.Refresh,
            contentDescription = "Recenter Map",
            onClick = onRecenter
        )

        // Map Layers Button
        MapControlButton(
            icon = Icons.Default.Layers,
            contentDescription = "Map Layers",
            onClick = { viewModel.setMapLayersSheetVisible(true) }
        )

        // Street View Pegman Button
        MapControlButton(
            icon = Icons.Default.Streetview,
            contentDescription = "Street View",
            onClick = { viewModel.setStreetViewVisible(true) }
        )
    }
}

@Composable
private fun MapControlButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = White,
        shadowElevation = 6.dp,
        modifier = Modifier
            .size(44.dp)
            .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Charcoal18,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
