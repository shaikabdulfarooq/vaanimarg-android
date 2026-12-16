package com.example.vaanimarg.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled. Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.vaanimarg.util.LocalAppStrings

@Composable
fun VaaniNavigationDrawer(
    viewModel: VaaniMargViewModel,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val appLanguage by viewModel.appLanguage.collectAsState()
    val activeEnv by viewModel.activeEnvironment.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    ModalDrawerSheet(
        drawerContainerColor = White,
        drawerContentColor = Text11,
        modifier = modifier
            .width(310.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = strings.appName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Text11
                )
                Text(
                    text = "Vernacular Transit & 108 Green-Wave",
                    fontSize = 12.sp,
                    color = Text52
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Ask VaaniMarg Trigger Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceFA,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderE4, RoundedCornerShape(12.dp))
                        .clickable {
                            onCloseDrawer()
                            viewModel.setAskVaaniVisible(true)
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Charcoal18,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "✨ Ask VaaniMarg",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Text11
                        )
                    }
                }
            }

            Divider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

            // Personal Section
            DrawerItem(
                icon = Icons.Default.Bookmark,
                title = strings.savedRoutes,
                subtitle = "${userProfile?.savedRoutes?.size ?: 0} saved routes",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.SAVED)
                }
            )

            DrawerItem(
                icon = Icons.Default.History,
                title = "Recents",
                subtitle = "Search & trip history",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.RECENTS)
                }
            )

            DrawerItem(
                icon = Icons.Default.Create,
                title = "Your contributions",
                subtitle = "Crowdsourced auto stands & landmarks",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.CONTRIBUTIONS)
                }
            )

            Divider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

            // Tracking & Data Section
            DrawerItem(
                icon = Icons.Default.LocationOn,
                title = "Location Sharing",
                subtitle = "Share live GPS on WhatsApp / SMS",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.LOCATION_SHARING)
                }
            )

            DrawerItem(
                icon = Icons.Default.Timeline,
                title = "Your timeline",
                subtitle = "Session transit summary & distance",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.TIMELINE)
                }
            )

            DrawerItem(
                icon = Icons.Default.Settings,
                title = "Your data in VaaniMarg",
                subtitle = "Export JSON or clear local history",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.USER_DATA)
                }
            )

            DrawerItem(
                icon = Icons.Default.Tune,
                title = "Personalization",
                subtitle = "TTS speech rate & preferred modes",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.PERSONALIZATION)
                }
            )

            Divider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

            // Map Utilities Section
            DrawerItem(
                icon = Icons.Default.Share,
                title = "Share map",
                subtitle = "Send VaaniMarg app & map link",
                onClick = {
                    onCloseDrawer()
                    shareAppLink(context)
                }
            )

            DrawerItem(
                icon = Icons.Default.Print,
                title = "Print / Export Route PDF",
                subtitle = "Native PDF print engine",
                onClick = {
                    onCloseDrawer()
                    printRoutePdf(context, viewModel)
                }
            )

            DrawerItem(
                icon = Icons.Default.AddLocation,
                title = strings.addMissingAutoStand,
                subtitle = "Add business or auto stand",
                onClick = {
                    onCloseDrawer()
                    viewModel.setCrowdsourceSheetVisible(true)
                }
            )

            DrawerItem(
                icon = Icons.Default.Create,
                title = "Edit the map",
                subtitle = "Coordinate correction mode",
                onClick = {
                    onCloseDrawer()
                    Toast.makeText(context, "Tap on any map marker or feature to inspect/edit", Toast.LENGTH_SHORT).show()
                }
            )

            Divider(color = BorderE4, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

            // Support & Settings Section
            DrawerItem(
                icon = Icons.Default.Help,
                title = "Tips, help & consumer info",
                subtitle = "Voice commands & open data sources",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.HELP_TIPS)
                }
            )

            DrawerItem(
                icon = Icons.Default.Language,
                title = strings.selectLanguage,
                subtitle = if (appLanguage == AppLanguage.EN) "English" else "తెలుగు",
                onClick = {
                    val nextLang = if (appLanguage == AppLanguage.EN) AppLanguage.TE else AppLanguage.EN
                    viewModel.setLanguage(nextLang)
                }
            )

            DrawerItem(
                icon = Icons.Default.Settings,
                title = "Search settings & Backend",
                subtitle = activeEnv.displayName,
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.SEARCH_SETTINGS)
                }
            )

            DrawerItem(
                icon = Icons.Default.History,
                title = "Maps history",
                subtitle = "View and clear search history",
                onClick = {
                    onCloseDrawer()
                    viewModel.openDrawerDialog(DrawerDialogType.MAPS_HISTORY)
                }
            )
        }
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Text11,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Text11
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Text52
                )
            }
        }
    }
}

private fun shareAppLink(context: Context) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(
            Intent.EXTRA_TEXT,
            "Check out VaaniMarg - Vernacular Multi-Modal Transit & 108 Ambulance Green-Wave: https://vaanimarg-api-latest.onrender.com"
        )
    }
    context.startActivity(Intent.createChooser(intent, "Share VaaniMarg"))
}

private fun printRoutePdf(context: Context, viewModel: VaaniMargViewModel) {
    PrintPdfHelper.printCurrentRoute(context, viewModel)
}
