package com.example.vaanimarg.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.vaanimarg.auth.GoogleAuthManager
import com.example.vaanimarg.data.models.CrowdsourceRequest
import com.example.vaanimarg.data.models.DirectionsResponse
import com.example.vaanimarg.data.models.LocationPoint
import com.example.vaanimarg.data.models.MapFeaturesDto
import com.example.vaanimarg.data.models.NavigateResponse
import com.example.vaanimarg.data.models.PlaceDto
import com.example.vaanimarg.data.models.PoiDto
import com.example.vaanimarg.data.models.RouteOptionDto
import com.example.vaanimarg.data.models.TrafficSignalDto
import com.example.vaanimarg.data.models.UserProfileDto
import com.example.vaanimarg.data.models.StreetViewResponse
import com.example.vaanimarg.data.repository.MapRepository
import com.example.vaanimarg.data.repository.UserRepository
import com.example.vaanimarg.location.LocationTracker
import com.example.vaanimarg.network.ApiConfig
import com.example.vaanimarg.data.models.CrowdsourceItem
import com.example.vaanimarg.network.BackendEnvironment
import com.example.vaanimarg.util.AppLanguage
import com.example.vaanimarg.voice.VaaniVoiceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.osmdroid.util.BoundingBox

enum class MapStyleType {
    DEFAULT,
    SATELLITE,
    BIKING,
    TERRAIN
}

enum class DrawerDialogType {
    SAVED,
    RECENTS,
    CONTRIBUTIONS,
    LOCATION_SHARING,
    TIMELINE,
    USER_DATA,
    PERSONALIZATION,
    HELP_TIPS,
    SEARCH_SETTINGS,
    MAPS_HISTORY
}

class VaaniMargViewModel(
    val apiConfig: ApiConfig,
    val mapRepository: MapRepository,
    val userRepository: UserRepository,
    val googleAuthManager: GoogleAuthManager,
    val locationTracker: LocationTracker,
    val voiceManager: VaaniVoiceManager
) : ViewModel() {

    private val _networkStatusMessage = MutableStateFlow("Connecting to AWS EC2 live backend...")
    val networkStatusMessage: StateFlow<String> = _networkStatusMessage.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val health = mapRepository.checkHealth()
                health.onSuccess {
                    _networkStatusMessage.value = "Connected to AWS EC2 backend"
                }.onFailure {
                    _networkStatusMessage.value = "EC2 failed: ${it.localizedMessage}. Using Render backup."
                }
            }
            // Immediate initial fetch for default Godavari bounding box
            fetchMapFeaturesForViewport(16.85, 17.30, 81.70, 82.35, 11.5f)
        }
    }

    private val _appLanguage = MutableStateFlow(AppLanguage.EN)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<PlaceDto>>(emptyList())
    val searchResults: StateFlow<List<PlaceDto>> = _searchResults.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>("all")
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _mapFeatures = MutableStateFlow<MapFeaturesDto?>(null)
    val mapFeatures: StateFlow<MapFeaturesDto?> = _mapFeatures.asStateFlow()

    private val _selectedPlace = MutableStateFlow<PlaceDto?>(null)
    val selectedPlace: StateFlow<PlaceDto?> = _selectedPlace.asStateFlow()

    private val _selectedStopDetails = MutableStateFlow<com.example.vaanimarg.data.models.StopDetailsDto?>(null)
    val selectedStopDetails: StateFlow<com.example.vaanimarg.data.models.StopDetailsDto?> = _selectedStopDetails.asStateFlow()

    private val _selectedSignal = MutableStateFlow<TrafficSignalDto?>(null)
    val selectedSignal: StateFlow<TrafficSignalDto?> = _selectedSignal.asStateFlow()

    private val _selectedPoi = MutableStateFlow<PoiDto?>(null)
    val selectedPoi: StateFlow<PoiDto?> = _selectedPoi.asStateFlow()

    private val _originQuery = MutableStateFlow("")
    val originQuery: StateFlow<String> = _originQuery.asStateFlow()

    private val _destinationQuery = MutableStateFlow("")
    val destinationQuery: StateFlow<String> = _destinationQuery.asStateFlow()

    private val _originLocation = MutableStateFlow<LocationPoint?>(null)
    val originLocation: StateFlow<LocationPoint?> = _originLocation.asStateFlow()

    private val _destinationLocation = MutableStateFlow<LocationPoint?>(null)
    val destinationLocation: StateFlow<LocationPoint?> = _destinationLocation.asStateFlow()

    private val _navigateResponse = MutableStateFlow<NavigateResponse?>(null)
    val navigateResponse: StateFlow<NavigateResponse?> = _navigateResponse.asStateFlow()

    private val _directionsResponse = MutableStateFlow<DirectionsResponse?>(null)
    val directionsResponse: StateFlow<DirectionsResponse?> = _directionsResponse.asStateFlow()

    private val _selectedRouteOption = MutableStateFlow<RouteOptionDto?>(null)
    val selectedRouteOption: StateFlow<RouteOptionDto?> = _selectedRouteOption.asStateFlow()

    private val _isDirectionsSheetVisible = MutableStateFlow(false)
    val isDirectionsSheetVisible: StateFlow<Boolean> = _isDirectionsSheetVisible.asStateFlow()

    private val _mapStyle = MutableStateFlow(MapStyleType.DEFAULT)
    val mapStyle: StateFlow<MapStyleType> = _mapStyle.asStateFlow()

    private val _isMapLayersSheetVisible = MutableStateFlow(false)
    val isMapLayersSheetVisible: StateFlow<Boolean> = _isMapLayersSheetVisible.asStateFlow()

    private val _isStreetViewVisible = MutableStateFlow(false)
    val isStreetViewVisible: StateFlow<Boolean> = _isStreetViewVisible.asStateFlow()

    private val _streetViewData = MutableStateFlow<StreetViewResponse?>(null)
    val streetViewData: StateFlow<StreetViewResponse?> = _streetViewData.asStateFlow()

    private val _isGreenWaveActive = MutableStateFlow(false)
    val isGreenWaveActive: StateFlow<Boolean> = _isGreenWaveActive.asStateFlow()

    private val _greenWaveSignalStates = MutableStateFlow<Map<String, String>>(emptyMap())
    val greenWaveSignalStates: StateFlow<Map<String, String>> = _greenWaveSignalStates.asStateFlow()

    private val _greenWaveAmbulancePos = MutableStateFlow<Pair<Double, Double>?>(null)
    val greenWaveAmbulancePos: StateFlow<Pair<Double, Double>?> = _greenWaveAmbulancePos.asStateFlow()

    private val _isCrowdsourceSheetVisible = MutableStateFlow(false)
    val isCrowdsourceSheetVisible: StateFlow<Boolean> = _isCrowdsourceSheetVisible.asStateFlow()

    private val _isAskVaaniVisible = MutableStateFlow(false)
    val isAskVaaniVisible: StateFlow<Boolean> = _isAskVaaniVisible.asStateFlow()

    private val _askVaaniQuery = MutableStateFlow("")
    val askVaaniQuery: StateFlow<String> = _askVaaniQuery.asStateFlow()

    private val _askVaaniResponse = MutableStateFlow<String?>(null)
    val askVaaniResponse: StateFlow<String?> = _askVaaniResponse.asStateFlow()

    private val _activeDrawerDialog = MutableStateFlow<DrawerDialogType?>(null)
    val activeDrawerDialog: StateFlow<DrawerDialogType?> = _activeDrawerDialog.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<String>>(listOf("Samalkot Junction", "Aditya College", "Kakinada Port Bus Stand", "Peddapuram Center"))
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    private val _userContributions = MutableStateFlow<List<CrowdsourceItem>>(listOf(
        CrowdsourceItem("stand_01", "Kakinada Main Auto Stand", "కాకినాడ ఆటో స్టాండ్", 14.0, "22:00", "Near Railway Station", "Community Unverified"),
        CrowdsourceItem("stand_02", "Peddapuram Junction Stand", "పెద్దాపురం జంక్షన్", 20.0, "21:30", "Opposite Clock Tower", "Verified")
    ))
    val userContributions: StateFlow<List<CrowdsourceItem>> = _userContributions.asStateFlow()

    private val _corridorPriority = MutableStateFlow(true)
    val corridorPriority: StateFlow<Boolean> = _corridorPriority.asStateFlow()

    private val _ttsSpeechRate = MutableStateFlow(1.0f)
    val ttsSpeechRate: StateFlow<Float> = _ttsSpeechRate.asStateFlow()

    private val _preferredTransportMode = MutableStateFlow("Bus + Shared Auto")
    val preferredTransportMode: StateFlow<String> = _preferredTransportMode.asStateFlow()

    private val _isAccountMenuVisible = MutableStateFlow(false)
    val isAccountMenuVisible: StateFlow<Boolean> = _isAccountMenuVisible.asStateFlow()

    private val _isMeasuringDistance = MutableStateFlow(false)
    val isMeasuringDistance: StateFlow<Boolean> = _isMeasuringDistance.asStateFlow()

    private val _measurePoints = MutableStateFlow<List<Pair<Double, Double>>>(emptyList())
    val measurePoints: StateFlow<List<Pair<Double, Double>>> = _measurePoints.asStateFlow()

    private val _travelTimeRadiusKm = MutableStateFlow<Double?>(null)
    val travelTimeRadiusKm: StateFlow<Double?> = _travelTimeRadiusKm.asStateFlow()

    private val _airQualityAqi = MutableStateFlow<Int?>(48)
    val airQualityAqi: StateFlow<Int?> = _airQualityAqi.asStateFlow()

    private var debounceSearchJob: Job? = null
    private var debounceViewportJob: Job? = null
    private var greenWaveAnimationJob: Job? = null

    val userProfile: StateFlow<UserProfileDto?> = userRepository.userProfile
    val activeEnvironment: StateFlow<BackendEnvironment> = apiConfig.activeEnvironment

    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
    }

    fun setBackendEnvironment(env: BackendEnvironment) {
        apiConfig.setEnvironment(env)
        mapRepository.clearCache()
    }

    val activeApiKey: StateFlow<String> = apiConfig.activeApiKey

    fun setApiKey(apiKey: String) {
        apiConfig.setApiKey(apiKey)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        debounceSearchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        debounceSearchJob = viewModelScope.launch {
            delay(250)
            val result = mapRepository.searchPlaces(query, _selectedCategory.value)
            result.onSuccess { places ->
                _searchResults.value = places
            }.onFailure {
                _searchResults.value = emptyList()
            }
        }
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        if (_searchQuery.value.isNotBlank()) {
            onSearchQueryChanged(_searchQuery.value)
        }
    }

    fun onViewportChanged(boundingBox: BoundingBox, zoom: Float) {
        fetchMapFeaturesForViewport(
            minLat = boundingBox.latSouth,
            maxLat = boundingBox.latNorth,
            minLon = boundingBox.lonWest,
            maxLon = boundingBox.lonEast,
            zoom = zoom
        )
    }

    fun fetchMapFeaturesForViewport(
        minLat: Double,
        maxLat: Double,
        minLon: Double,
        maxLon: Double,
        zoom: Float
    ) {
        debounceViewportJob?.cancel()
        debounceViewportJob = viewModelScope.launch {
            delay(300)
            val result = mapRepository.getMapFeatures(minLat, maxLat, minLon, maxLon, zoom)
            result.onSuccess { features ->
                _mapFeatures.value = features
                val totalCount = features.busStops.size + features.autoStands.size + features.trafficSignals.size + features.pois.size
                _networkStatusMessage.value = "Loaded $totalCount stops, signals & POIs from EC2"
            }.onFailure { err ->
                _networkStatusMessage.value = "Network load error: ${err.localizedMessage}"
            }
        }
    }

    fun selectPlace(place: PlaceDto?) {
        _selectedPlace.value = place
        _selectedStopDetails.value = null
        _selectedPoi.value = null
        _selectedSignal.value = null
        if (place != null) {
            fetchStopDetails(place.lat, place.lon, place.name, place.id)
            fetchStreetView(place.lat, place.lon)
        }
    }

    fun selectPoi(poi: PoiDto?) {
        _selectedPoi.value = poi
        _selectedPlace.value = null
        _selectedStopDetails.value = null
        _selectedSignal.value = null
        if (poi != null) {
            fetchStreetView(poi.lat, poi.lon)
        }
    }

    fun selectSignal(signal: TrafficSignalDto?) {
        _selectedSignal.value = signal
        _selectedPlace.value = null
        _selectedStopDetails.value = null
        _selectedPoi.value = null
    }

    private fun fetchStopDetails(lat: Double, lon: Double, name: String, id: String) {
        viewModelScope.launch {
            val res = mapRepository.getStopDetails(lat, lon, name, id)
            res.onSuccess { details ->
                _selectedStopDetails.value = details
            }
        }
    }

    fun fetchStreetView(lat: Double, lon: Double) {
        viewModelScope.launch {
            val res = mapRepository.getStreetView(lat, lon, 300)
            res.onSuccess { sv ->
                _streetViewData.value = sv
            }
        }
    }

    fun setDirectionsSheetVisible(visible: Boolean) {
        _isDirectionsSheetVisible.value = visible
    }

    fun setOrigin(query: String, point: LocationPoint?) {
        _originQuery.value = query
        _originLocation.value = point
    }

    fun setDestination(query: String, point: LocationPoint?) {
        _destinationQuery.value = query
        _destinationLocation.value = point
    }

    fun swapOriginDestination() {
        val tempQ = _originQuery.value
        val tempL = _originLocation.value
        _originQuery.value = _destinationQuery.value
        _originLocation.value = _destinationLocation.value
        _destinationQuery.value = tempQ
        _destinationLocation.value = tempL
    }

    fun setUseGpsAsOrigin() {
        val gps = locationTracker.currentLatLng.value
        if (gps != null) {
            _originQuery.value = "My GPS Location"
            _originLocation.value = LocationPoint(gps.first, gps.second, "My Location")
        }
    }

    fun calculateRoute(utterance: String? = null) {
        val orig = _originLocation.value
        val dest = _destinationLocation.value
        val origQ = _originQuery.value.ifBlank { null }
        val destQ = _destinationQuery.value.ifBlank { null }

        viewModelScope.launch {
            val lang = if (_appLanguage.value == AppLanguage.TE) "te" else "en"
            val res = mapRepository.navigate(
                utterance = utterance,
                origin = orig,
                destination = dest,
                originQuery = origQ,
                destQuery = destQ,
                language = lang
            )
            res.onSuccess { nav ->
                _navigateResponse.value = nav
                if (nav.routes.isNotEmpty()) {
                    _selectedRouteOption.value = nav.routes.first()
                }
                nav.spokenInstructionTe?.let { text ->
                    if (_appLanguage.value == AppLanguage.TE) {
                        voiceManager.speak(text, AppLanguage.TE)
                    }
                }
            }

            if (orig != null && dest != null) {
                val dirRes = mapRepository.getDirections(orig.lat, orig.lon, dest.lat, dest.lon)
                dirRes.onSuccess { dir ->
                    _directionsResponse.value = dir
                }
            }
        }
    }

    fun selectRouteOption(option: RouteOptionDto) {
        _selectedRouteOption.value = option
        val instruction = if (_appLanguage.value == AppLanguage.TE) {
            option.spokenInstructionTe
        } else {
            option.spokenInstructionEn
        }
        if (!instruction.isNullOrBlank()) {
            voiceManager.speak(instruction, _appLanguage.value)
        }
    }

    fun replayRouteInstruction() {
        val opt = _selectedRouteOption.value ?: return
        val text = if (_appLanguage.value == AppLanguage.TE) {
            opt.spokenInstructionTe ?: navInstructionFallback(opt)
        } else {
            opt.spokenInstructionEn ?: navInstructionFallback(opt)
        }
        voiceManager.speak(text, _appLanguage.value)
    }

    private fun navInstructionFallback(opt: RouteOptionDto): String {
        return "${opt.title}. Total fare ₹${opt.totalFare}, Duration ${opt.totalDurationMinutes} minutes."
    }

    fun setMapStyle(style: MapStyleType) {
        _mapStyle.value = style
    }

    fun setMapLayersSheetVisible(visible: Boolean) {
        _isMapLayersSheetVisible.value = visible
    }

    fun setStreetViewVisible(visible: Boolean) {
        _isStreetViewVisible.value = visible
    }

    fun toggleGreenWaveMode() {
        val next = !_isGreenWaveActive.value
        _isGreenWaveActive.value = next
        if (next) {
            startGreenWavePreemptionSimulation()
        } else {
            stopGreenWavePreemptionSimulation()
        }
    }

    private fun startGreenWavePreemptionSimulation() {
        greenWaveAnimationJob?.cancel()
        greenWaveAnimationJob = viewModelScope.launch {
            val points = listOf(
                Pair(17.050, 82.138),
                Pair(17.060, 82.155),
                Pair(17.070, 82.175),
                Pair(17.080, 82.195),
                Pair(17.090, 82.215),
                Pair(17.095, 82.230)
            )

            var step = 0
            while (_isGreenWaveActive.value) {
                val pos = points[step % points.size]
                _greenWaveAmbulancePos.value = pos

                val signals = _mapFeatures.value?.trafficSignals ?: emptyList()
                val signalMap = mutableMapOf<String, String>()
                for (sig in signals) {
                    val distKm = calculateDistanceKm(pos.first, pos.second, sig.lat, sig.lon)
                    if (distKm <= 0.8) {
                        signalMap[sig.id] = "GREEN_PREEMPTED"
                        mapRepository.preemptSignal(sig.id, "108-AMB-01", 35, pos.first, pos.second)
                    } else {
                        signalMap[sig.id] = sig.status
                    }
                }
                _greenWaveSignalStates.value = signalMap

                delay(60)
                step++
            }
        }
    }

    private fun stopGreenWavePreemptionSimulation() {
        greenWaveAnimationJob?.cancel()
        _greenWaveAmbulancePos.value = null
        _greenWaveSignalStates.value = emptyMap()
    }

    private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    fun setCrowdsourceSheetVisible(visible: Boolean) {
        _isCrowdsourceSheetVisible.value = visible
    }

    fun submitCrowdsource(
        name: String,
        teluguAlias: String?,
        lat: Double,
        lon: Double,
        fareInr: Double?,
        cutoffTime: String?,
        landmark: String?
    ) {
        viewModelScope.launch {
            val email = userRepository.userProfile.value?.email
            val req = CrowdsourceRequest(
                name = name,
                teluguAlias = teluguAlias,
                lat = lat,
                lon = lon,
                fareInr = fareInr,
                cutoffTime = cutoffTime,
                landmark = landmark,
                submittedByEmail = email
            )
            mapRepository.submitCrowdsource(req)
            _isCrowdsourceSheetVisible.value = false
        }
    }

    fun setAskVaaniVisible(visible: Boolean) {
        _isAskVaaniVisible.value = visible
    }

    fun setAskVaaniQuery(q: String) {
        _askVaaniQuery.value = q
    }

    fun submitAskVaaniQuery() {
        val q = _askVaaniQuery.value
        if (q.isBlank()) return
        viewModelScope.launch {
            _askVaaniResponse.value = "Searching multimodal transit for '$q'..."
            val res = mapRepository.navigate(utterance = q, language = if (_appLanguage.value == AppLanguage.TE) "te" else "en")
            res.onSuccess { nav ->
                _navigateResponse.value = nav
                if (nav.routes.isNotEmpty()) {
                    _selectedRouteOption.value = nav.routes.first()
                    _isDirectionsSheetVisible.value = true
                    val ans = nav.spokenInstructionTe ?: nav.spokenInstructionEn ?: "Routes loaded successfully."
                    _askVaaniResponse.value = ans
                    voiceManager.speak(ans, _appLanguage.value)
                } else {
                    val ans = "No routes found for '$q'."
                    _askVaaniResponse.value = ans
                    voiceManager.speak(ans, _appLanguage.value)
                }
            }.onFailure {
                val ans = "Error retrieving answer: ${it.localizedMessage}"
                _askVaaniResponse.value = ans
                voiceManager.speak(ans, _appLanguage.value)
            }
        }
    }

    fun openDrawerDialog(type: DrawerDialogType?) {
        _activeDrawerDialog.value = type
    }

    fun setCorridorPriority(priority: Boolean) {
        _corridorPriority.value = priority
    }

    fun setTtsSpeechRate(rate: Float) {
        _ttsSpeechRate.value = rate
    }

    fun setPreferredTransportMode(mode: String) {
        _preferredTransportMode.value = mode
    }

    fun clearSearchHistory() {
        _searchHistory.value = emptyList()
    }

    fun setAccountMenuVisible(visible: Boolean) {
        _isAccountMenuVisible.value = visible
    }

    fun setMeasuringDistance(measuring: Boolean) {
        _isMeasuringDistance.value = measuring
        if (!measuring) _measurePoints.value = emptyList()
    }

    fun addMeasurePoint(lat: Double, lon: Double) {
        _measurePoints.value = _measurePoints.value + Pair(lat, lon)
    }

    fun clearMeasurePoints() {
        _measurePoints.value = emptyList()
    }

    fun setTravelTimeRadiusKm(km: Double?) {
        _travelTimeRadiusKm.value = km
    }

    fun saveRoute(option: RouteOptionDto) {
        viewModelScope.launch {
            userRepository.saveRoute(
                routeId = option.routeId.ifBlank { "route_${System.currentTimeMillis()}" },
                title = option.title,
                originName = _originQuery.value.ifBlank { "Origin" },
                destinationName = _destinationQuery.value.ifBlank { "Destination" },
                fare = option.totalFare
            )
        }
    }

    fun startVoiceListening() {
        voiceManager.startListening(_appLanguage.value)
    }
}

class VaaniMargViewModelFactory(
    private val apiConfig: ApiConfig,
    private val mapRepository: MapRepository,
    private val userRepository: UserRepository,
    private val googleAuthManager: GoogleAuthManager,
    private val locationTracker: LocationTracker,
    private val voiceManager: VaaniVoiceManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return VaaniMargViewModel(
            apiConfig,
            mapRepository,
            userRepository,
            googleAuthManager,
            locationTracker,
            voiceManager
        ) as T
    }
}
