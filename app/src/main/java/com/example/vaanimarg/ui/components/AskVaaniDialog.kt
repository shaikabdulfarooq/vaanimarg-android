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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun AskVaaniDialog(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit
) {
    val query by viewModel.askVaaniQuery.collectAsState()
    val response by viewModel.askVaaniResponse.collectAsState()
    val selectedRoute by viewModel.selectedRouteOption.collectAsState()
    val isListening by viewModel.voiceManager.isListening.collectAsState()
    val speechResult by viewModel.voiceManager.speechResult.collectAsState()

    LaunchedEffect(speechResult) {
        if (speechResult.isNotBlank()) {
            viewModel.setAskVaaniQuery(speechResult)
            viewModel.submitAskVaaniQuery()
        }
    }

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
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Charcoal18)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "✨ Ask VaaniMarg", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Text11)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                    }
                }

                Text(
                    text = "Ask transit queries in English or Telugu (e.g. 'Samalkot station nundi Aditya college ki under ₹40 ela vellali?')",
                    fontSize = 12.sp,
                    color = Text52
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Query Input with Mic & Send
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceFA,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicTextField(
                            value = query,
                            onValueChange = { viewModel.setAskVaaniQuery(it) },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = Text11, fontSize = 14.sp),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            if (isListening) viewModel.voiceManager.stopListening()
                            else viewModel.startVoiceListening()
                        }) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Mic",
                                tint = if (isListening) Color.Red else Charcoal18
                            )
                        }
                        IconButton(onClick = { viewModel.submitAskVaaniQuery() }) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Charcoal18)
                        }
                    }
                }

                if (!response.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(text = response!!, fontSize = 13.sp, color = Text11, fontWeight = FontWeight.Medium)

                            if (selectedRoute != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Charcoal18,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.setDirectionsSheetVisible(true)
                                            onDismiss()
                                        }
                                        .padding(vertical = 10.dp, horizontal = 12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(imageVector = Icons.Default.Map, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Show on Map / Directions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = White)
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
