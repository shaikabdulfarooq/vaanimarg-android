package com.example.vaanimarg

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.vaanimarg.auth.GoogleAuthManager
import com.example.vaanimarg.data.repository.MapRepository
import com.example.vaanimarg.data.repository.UserRepository
import com.example.vaanimarg.location.LocationTracker
import com.example.vaanimarg.network.ApiConfig
import com.example.vaanimarg.ui.VaaniMargViewModel
import com.example.vaanimarg.ui.VaaniMargViewModelFactory
import com.example.vaanimarg.ui.components.AccountMenuDialog
import com.example.vaanimarg.ui.components.AskVaaniDialog
import com.example.vaanimarg.ui.components.ContextualMarkerCard
import com.example.vaanimarg.ui.components.CrowdsourceDialog
import com.example.vaanimarg.ui.components.DirectionsSheet
import com.example.vaanimarg.ui.components.DrawerDialogHost
import com.example.vaanimarg.ui.components.FloatingMapControls
import com.example.vaanimarg.ui.components.GreenWaveConsole
import com.example.vaanimarg.ui.components.MapLayersSheet
import com.example.vaanimarg.ui.components.StreetViewDialog
import com.example.vaanimarg.ui.components.TopSearchOverlay
import com.example.vaanimarg.ui.components.VaaniNavigationDrawer
import com.example.vaanimarg.ui.map.VaaniMapView
import com.example.vaanimarg.ui.theme.VaanimargTheme
import com.example.vaanimarg.util.ProvideAppStrings
import com.example.vaanimarg.voice.VaaniVoiceManager
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView

class MainActivity : ComponentActivity() {

    private lateinit var apiConfig: ApiConfig
    private lateinit var mapRepository: MapRepository
    private lateinit var userRepository: UserRepository
    private lateinit var googleAuthManager: GoogleAuthManager
    private lateinit var locationTracker: LocationTracker
    private lateinit var voiceManager: VaaniVoiceManager

    private val viewModel: VaaniMargViewModel by viewModels {
        VaaniMargViewModelFactory(
            apiConfig = apiConfig,
            mapRepository = mapRepository,
            userRepository = userRepository,
            googleAuthManager = googleAuthManager,
            locationTracker = locationTracker,
            voiceManager = voiceManager
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Configure Osmdroid with unique User-Agent, parallel threads, cache, & clear tile cache to purge 403 blocks
        try {
            val config = Configuration.getInstance()
            config.load(
                applicationContext,
                applicationContext.getSharedPreferences("osmdroid", MODE_PRIVATE)
            )
            config.userAgentValue = "VaaniMarg-Android/1.0 (com.example.vaanimarg)"
            config.tileDownloadThreads = 4
            config.tileFileSystemThreads = 4
            config.cacheMapTileCount = 32

            val tileCacheDir = config.osmdroidTileCache
            if (tileCacheDir != null && tileCacheDir.exists()) {
                tileCacheDir.deleteRecursively()
            }
        } catch (e: Exception) {
            Log.e("VaaniMarg", "osmdroid init error", e)
        }

        // 2. Safe MapLibre fallback init
        try {
            MapLibre.getInstance(applicationContext)
        } catch (e: Throwable) {
            Log.e("VaaniMarg", "MapLibre init error", e)
        }

        // 3. Safe initialization of Managers & Repositories
        try {
            apiConfig = ApiConfig(applicationContext)
            mapRepository = MapRepository(apiConfig)
            userRepository = UserRepository(applicationContext, apiConfig)
            googleAuthManager = GoogleAuthManager(applicationContext, apiConfig, userRepository)
            locationTracker = LocationTracker(applicationContext)
            voiceManager = VaaniVoiceManager(applicationContext)
        } catch (e: Exception) {
            Log.e("VaaniMarg", "Managers initialization failed", e)
        }

        // Start location tracking safely if available
        try {
            if (::locationTracker.isInitialized && locationTracker.hasLocationPermission()) {
                locationTracker.startLocationUpdates()
            }
        } catch (e: Exception) {
            Log.e("VaaniMarg", "LocationTracker start failed", e)
        }

        setContent {
            val appLanguage by viewModel.appLanguage.collectAsState()

            ProvideAppStrings(language = appLanguage) {
                VaanimargTheme {
                    VaaniMargAppContent(viewModel = viewModel)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (::locationTracker.isInitialized) {
                locationTracker.stopLocationUpdates()
            }
            if (::voiceManager.isInitialized) {
                voiceManager.destroy()
            }
        } catch (e: Exception) {
            Log.e("VaaniMarg", "Destroy failed", e)
        }
    }
}

@Composable
fun VaaniMargAppContent(viewModel: VaaniMargViewModel) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var mapViewInstance by remember { mutableStateOf<MapView?>(null) }

    val isDirectionsVisible by viewModel.isDirectionsSheetVisible.collectAsState()
    val isLayersVisible by viewModel.isMapLayersSheetVisible.collectAsState()
    val isStreetViewVisible by viewModel.isStreetViewVisible.collectAsState()
    val isCrowdsourceVisible by viewModel.isCrowdsourceSheetVisible.collectAsState()
    val isAskVaaniVisible by viewModel.isAskVaaniVisible.collectAsState()
    val isAccountMenuVisible by viewModel.isAccountMenuVisible.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            VaaniNavigationDrawer(
                viewModel = viewModel,
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Full-Bleed Map Canvas with ready callback
                VaaniMapView(
                    viewModel = viewModel,
                    onMapReady = { mapViewInstance = it }
                )

                // Top Floating Search Pill & Category Chips
                TopSearchOverlay(
                    viewModel = viewModel,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onAnimateTo = { lat, lon, zoom ->
                        mapViewInstance?.controller?.animateTo(GeoPoint(lat, lon))
                        mapViewInstance?.controller?.setZoom(zoom)
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // 108 Green-Wave Active Console
                GreenWaveConsole(
                    viewModel = viewModel,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Bottom-Right Floating Controls with Zoom In/Out & Locate Me wired up
                FloatingMapControls(
                    viewModel = viewModel,
                    onZoomIn = { mapViewInstance?.controller?.zoomIn() },
                    onZoomOut = { mapViewInstance?.controller?.zoomOut() },
                    onLocateMe = {
                        viewModel.locationTracker.startLocationUpdates()
                        viewModel.locationTracker.currentLatLng.value?.let { (lat, lon) ->
                            mapViewInstance?.controller?.animateTo(GeoPoint(lat, lon))
                            mapViewInstance?.controller?.setZoom(16.0)
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomEnd)
                )

                // Contextual Marker Card
                ContextualMarkerCard(
                    viewModel = viewModel,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    // BottomSheets & Dialogs
    if (isDirectionsVisible) {
        DirectionsSheet(
            viewModel = viewModel,
            onDismiss = { viewModel.setDirectionsSheetVisible(false) }
        )
    }

    if (isLayersVisible) {
        MapLayersSheet(
            viewModel = viewModel,
            onDismiss = { viewModel.setMapLayersSheetVisible(false) }
        )
    }

    if (isStreetViewVisible) {
        StreetViewDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.setStreetViewVisible(false) }
        )
    }

    if (isCrowdsourceVisible) {
        CrowdsourceDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.setCrowdsourceSheetVisible(false) }
        )
    }

    if (isAskVaaniVisible) {
        AskVaaniDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.setAskVaaniVisible(false) }
        )
    }

    if (isAccountMenuVisible) {
        AccountMenuDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.setAccountMenuVisible(false) }
        )
    }

    DrawerDialogHost(
        viewModel = viewModel,
        onDismiss = { viewModel.openDrawerDialog(null) }
    )
}
