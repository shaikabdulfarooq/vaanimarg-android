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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
import com.example.vaanimarg.util.LocalAppStrings
import kotlinx.coroutines.launch

@Composable
fun AccountMenuDialog(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val userProfile by viewModel.userProfile.collectAsState()
    val scope = rememberCoroutineScope()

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
                    Text(text = "Account Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Text11)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Text52)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (userProfile != null) {
                    val user = userProfile!!
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Charcoal18,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = user.name.take(1).uppercase(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(text = user.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Text11)
                            Text(text = user.email, fontSize = 13.sp, color = Text52)
                            Text(text = "${user.savedRoutes.size} Saved Routes", fontSize = 12.sp, color = Text52, fontWeight = FontWeight.Medium)
                        }
                    }

                    HorizontalDivider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 16.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceFA,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                            .clickable {
                                scope.launch {
                                    viewModel.googleAuthManager.signOut()
                                    onDismiss()
                                }
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Logout, contentDescription = null, tint = Text11, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = strings.signOut, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text11)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null, tint = Charcoal18, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Not Signed In", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Text11)
                            Text(text = "Sign in with Google to sync saved routes", fontSize = 12.sp, color = Text52)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Charcoal18,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    viewModel.googleAuthManager.signIn(context)
                                    onDismiss()
                                }
                            }
                    ) {
                        Text(
                            text = strings.signIn + " with Google",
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
}
