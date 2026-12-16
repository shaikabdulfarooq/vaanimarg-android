package com.example.vaanimarg.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.theme.BorderE4
import com.example.vaanimarg.ui.theme.GreenWave108Active
import com.example.vaanimarg.ui.theme.GreenWave108Container
import com.example.vaanimarg.ui.theme.GreenWave108OnContainer
import com.example.vaanimarg.ui.theme.Text11
import com.example.vaanimarg.ui.theme.Text52
import com.example.vaanimarg.ui.theme.White

@Composable
fun GreenWaveConsole(
    viewModel: VaaniMargViewModel,
    modifier: Modifier = Modifier
) {
    val isActive by viewModel.isGreenWaveActive.collectAsState()
    val signalStates by viewModel.greenWaveSignalStates.collectAsState()
    val ambulancePos by viewModel.greenWaveAmbulancePos.collectAsState()

    if (!isActive) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GreenWave108Container,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, GreenWave108Active, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BoxDot()
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "108 AMBULANCE GREEN-WAVE ACTIVE",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenWave108OnContainer
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleGreenWaveMode() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Stop Green Wave", tint = GreenWave108OnContainer)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Emergency Corridor: Samalkot Junction → GGH Kakinada",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Text11
            )
            Text(
                text = "Preemption Token: EMRG_AP108_992 • 35s TTA Signal Overrides Active",
                fontSize = 11.sp,
                color = Text52
            )

            if (ambulancePos != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Ambulance Position: %.4f, %.4f".format(ambulancePos?.first, ambulancePos?.second),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = GreenWave108OnContainer
                )
            }
        }
    }
}

@Composable
private fun BoxDot() {
    Surface(
        shape = CircleShape,
        color = GreenWave108Active,
        modifier = Modifier.size(10.dp)
    ) {}
}
