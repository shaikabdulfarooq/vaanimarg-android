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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.Charcoal18
import com.example.vaanimarg.ui.theme.SurfaceFA
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White

@Composable
fun CrowdsourceDialog(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var teluguAlias by remember { mutableStateOf("") }
    var fareInr by remember { mutableStateOf("") }
    var cutoffTime by remember { mutableStateOf("20:00") }
    var landmark by remember { mutableStateOf("") }

    val gps by viewModel.locationTracker.currentLatLng.collectAsState()
    val lat = gps?.first ?: 17.08
    val lon = gps?.second ?: 81.95

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = White,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderE4, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AddLocationAlt, contentDescription = null, tint = Charcoal18)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Add Missing Auto Stand", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Text11)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                    }
                }

                Text(text = "Crowdsource local transit points across India.", fontSize = 12.sp, color = Text52)

                Spacer(modifier = Modifier.height(14.dp))

                // Name Input
                Text(text = "Stand / Place Name (English)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceFA,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderE4, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 14.sp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Telugu Alias Input
                Text(text = "Telugu Name / Alias (తెలుగు పేరు)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceFA,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderE4, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    BasicTextField(
                        value = teluguAlias,
                        onValueChange = { teluguAlias = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 14.sp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Fare & Cutoff Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Estimated Fare (₹)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceFA,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderE4, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            BasicTextField(
                                value = fareInr,
                                onValueChange = { fareInr = it },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 14.sp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Cutoff Time (e.g. 20:00)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Text52)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceFA,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderE4, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            BasicTextField(
                                value = cutoffTime,
                                onValueChange = { cutoffTime = it },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 14.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Submit Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Charcoal18,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (name.isNotBlank()) {
                                viewModel.submitCrowdsource(
                                    name = name,
                                    teluguAlias = teluguAlias.ifBlank { null },
                                    lat = lat,
                                    lon = lon,
                                    fareInr = fareInr.toDoubleOrNull(),
                                    cutoffTime = cutoffTime,
                                    landmark = landmark.ifBlank { null }
                                )
                            }
                        }
                ) {
                    Text(
                        text = "Submit Crowdsource Entry",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
