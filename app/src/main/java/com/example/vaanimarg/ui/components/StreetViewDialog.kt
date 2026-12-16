package com.example.vaanimarg.ui.components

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Streetview
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.SurfaceFA
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White

@Composable
fun StreetViewDialog(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit
) {
    val svData by viewModel.streetViewData.collectAsState()
    val imageUrl = svData?.imageUrl ?: svData?.panoramaUrl
    val isAvailable = !imageUrl.isNullOrBlank()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = White,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderE4, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Streetview, contentDescription = null, tint = Charcoal18)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Street-Level Imagery", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Text11)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isAvailable) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceFA)
                    ) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Street View Ground Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = svData?.name ?: "Pan-India Road Survey Point",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Text11
                    )
                    Text(
                        text = "Captured: ${svData?.capturedDate ?: "OSINT Open Survey"} • 360° View",
                        fontSize = 12.sp,
                        color = Text52
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stepping Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceFA,
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                                .clickable {
                                    val currentLat = svData?.lat ?: 17.08
                                    val currentLon = svData?.lon ?: 81.95
                                    viewModel.fetchStreetView(currentLat - 0.001, currentLon - 0.001)
                                }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, tint = Text11, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "⬇ Move Back", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text11)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Charcoal18,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val currentLat = svData?.lat ?: 17.08
                                    val currentLon = svData?.lon ?: 81.95
                                    viewModel.fetchStreetView(currentLat + 0.001, currentLon + 0.001)
                                }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(text = "⬆ Move Forward", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                } else {
                    // Honest empty state for rural spots without imagery
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(SurfaceFA, RoundedCornerShape(12.dp))
                            .padding(20.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Text52, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No street-level imagery available at this exact location yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Text11,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try tapping another road or urban transit hub.",
                            fontSize = 12.sp,
                            color = Text52,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
