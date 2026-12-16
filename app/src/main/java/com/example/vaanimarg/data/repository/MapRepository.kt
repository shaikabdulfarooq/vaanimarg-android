package com.example.vaanimarg.data.repository

import android.util.LruCache
import com.example.vaanimarg.data.models.AirQualityResponse
import com.example.vaanimarg.data.models.CrowdsourceRequest
import com.example.vaanimarg.data.models.CrowdsourceResponse
import com.example.vaanimarg.data.models.DirectionsRequest
import com.example.vaanimarg.data.models.DirectionsResponse
import com.example.vaanimarg.data.models.HealthResponse
import com.example.vaanimarg.data.models.InfrastructureResponse
import com.example.vaanimarg.data.models.LocationPoint
import com.example.vaanimarg.data.models.MapFeaturesDto
import com.example.vaanimarg.data.models.NavigateRequest
import com.example.vaanimarg.data.models.NavigateResponse
import com.example.vaanimarg.data.models.PlaceDto
import com.example.vaanimarg.data.models.PoiDto
import com.example.vaanimarg.data.models.PreemptRequest
import com.example.vaanimarg.data.models.PreemptResponse
import com.example.vaanimarg.data.models.RouteOptionDto
import com.example.vaanimarg.data.models.StopDetailsDto
import com.example.vaanimarg.data.models.StreetViewResponse
import com.example.vaanimarg.data.models.TrafficSignalDto
import com.example.vaanimarg.network.ApiConfig
import kotlinx.serialization.Serializable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.util.Locale

@Serializable
data class ViewportBundle(
    val mapFeatures: MapFeaturesDto,
    val pois: List<PoiDto>,
    val infrastructure: InfrastructureResponse
)

@Serializable
data class PhotonFeatureProperties(
    val name: String = "",
    val country: String? = null,
    val state: String? = null,
    val city: String? = null,
    val street: String? = null
)

@Serializable
data class PhotonGeometry(
    val coordinates: List<Double> = emptyList()
)

@Serializable
data class PhotonFeature(
    val properties: PhotonFeatureProperties = PhotonFeatureProperties(),
    val geometry: PhotonGeometry = PhotonGeometry()
)

@Serializable
data class PhotonResponse(
    val features: List<PhotonFeature> = emptyList()
)

class MapRepository(private val apiConfig: ApiConfig) {

    private val mapFeaturesCache = LruCache<String, MapFeaturesDto>(50)
    private val viewportCache = LruCache<String, ViewportBundle>(40)
    private var activeSearchJob: Job? = null
    private var activeViewportJob: Job? = null

    private fun roundCoord(coord: Double): Double {
        return Math.round(coord * 50.0) / 50.0 // 0.02 degree grid bucket
    }

    private fun buildViewportKey(
        minLat: Double,
        maxLat: Double,
        minLon: Double,
        maxLon: Double,
        zoom: Float,
        category: String? = null
    ): String {
        return String.format(
            Locale.US,
            "bbox:%.2f,%.2f,%.2f,%.2f,z:%.1f,cat:%s",
            roundCoord(minLat), roundCoord(maxLat), roundCoord(minLon), roundCoord(maxLon), zoom, category ?: "all"
        )
    }

    suspend fun checkHealth(): Result<HealthResponse> = withContext(Dispatchers.IO) {
        runCatching { apiConfig.getApiService().checkHealth() }
    }

    suspend fun searchPlaces(
        query: String,
        category: String? = null,
        limit: Int = 12
    ): Result<List<PlaceDto>> = withContext(Dispatchers.IO) {
        activeSearchJob?.cancel()
        val job = Job()
        activeSearchJob = job
        runCatching {
            if (job.isCancelled) throw CancellationException("Search cancelled")
            val localPlaces = runCatching { apiConfig.getApiService().searchPlaces(query, category, limit) }.getOrDefault(emptyList())

            if (localPlaces.size < 3) {
                val photonRes = runCatching {
                    val client = okhttp3.OkHttpClient()
                    val req = okhttp3.Request.Builder()
                        .url("https://photon.komoot.io/api/?q=${URLEncoder.encode(query, "UTF-8")}&limit=6")
                        .build()
                    val resp = client.newCall(req).execute()
                    val bodyStr = resp.body?.string() ?: "{}"
                    val photonJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
                    photonJson.decodeFromString<PhotonResponse>(bodyStr)
                }.getOrNull()

                val photonPlaces = photonRes?.features?.mapNotNull { f ->
                    if (f.geometry.coordinates.size >= 2) {
                        val lon = f.geometry.coordinates[0]
                        val lat = f.geometry.coordinates[1]
                        val name = f.properties.name.ifBlank { "Unknown Place" }
                        val addr = listOfNotNull(f.properties.street, f.properties.city, f.properties.state, f.properties.country).joinToString(", ")
                        PlaceDto(
                            id = "photon_${name.hashCode()}",
                            name = name,
                            lat = lat,
                            lon = lon,
                            address = addr,
                            category = "photon"
                        )
                    } else null
                } ?: emptyList()

                (localPlaces + photonPlaces).distinctBy { it.id }.take(limit)
            } else {
                localPlaces
            }
        }
    }

    suspend fun getViewportBundle(
        minLat: Double,
        maxLat: Double,
        minLon: Double,
        maxLon: Double,
        zoom: Float = 14f,
        category: String? = null
    ): Result<ViewportBundle> = withContext(Dispatchers.IO) {
        val cacheKey = buildViewportKey(minLat, maxLat, minLon, maxLon, zoom, category)
        val cached = viewportCache.get(cacheKey)
        if (cached != null) {
            return@withContext Result.success(cached)
        }

        activeViewportJob?.cancel()
        val job = Job()
        activeViewportJob = job

        runCatching {
            if (job.isCancelled) throw CancellationException("Viewport fetch cancelled")

            coroutineScope {
                val deferredFeatures = async { apiConfig.getApiService().getMapFeatures(minLat, maxLat, minLon, maxLon) }
                val deferredPois = async { apiConfig.getApiService().getPois(minLat, maxLat, minLon, maxLon, 180) }
                val deferredInfra = async { apiConfig.getApiService().getInfrastructure(minLat, maxLat, minLon, maxLon) }

                val bundle = ViewportBundle(
                    mapFeatures = deferredFeatures.await(),
                    pois = deferredPois.await(),
                    infrastructure = deferredInfra.await()
                )
                viewportCache.put(cacheKey, bundle)
                bundle
            }
        }
    }

    suspend fun getMapFeatures(
        minLat: Double,
        maxLat: Double,
        minLon: Double,
        maxLon: Double,
        zoom: Float = 14f
    ): Result<MapFeaturesDto> = withContext(Dispatchers.IO) {
        val bundleRes = getViewportBundle(minLat, maxLat, minLon, maxLon, zoom)
        bundleRes.map { it.mapFeatures }
    }

    suspend fun getPois(
        minLat: Double,
        maxLat: Double,
        minLon: Double,
        maxLon: Double,
        limit: Int = 180
    ): Result<List<PoiDto>> = withContext(Dispatchers.IO) {
        runCatching {
            apiConfig.getApiService().getPois(minLat, maxLat, minLon, maxLon, limit)
        }
    }

    suspend fun getStopDetails(
        lat: Double,
        lon: Double,
        name: String? = null,
        placeId: String? = null
    ): Result<StopDetailsDto> = withContext(Dispatchers.IO) {
        runCatching {
            apiConfig.getApiService().getStopDetails(lat, lon, name, placeId)
        }
    }

    suspend fun navigate(
        utterance: String? = null,
        origin: LocationPoint? = null,
        destination: LocationPoint? = null,
        originQuery: String? = null,
        destQuery: String? = null,
        language: String = "en"
    ): Result<NavigateResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val req = NavigateRequest(
                utterance = utterance,
                origin = origin,
                destination = destination,
                originQuery = originQuery,
                destQuery = destQuery,
                language = language
            )
            val navResult = runCatching { apiConfig.getApiService().navigate(req) }.getOrNull()
            if (navResult != null && navResult.routes.isNotEmpty()) {
                navResult
            } else if (origin != null && destination != null) {
                val dirRes = apiConfig.getApiService().getDirections(
                    DirectionsRequest(origin.lat, origin.lon, destination.lat, destination.lon, "driving")
                )
                val routeOption = RouteOptionDto(
                    routeId = "osrm_fallback_${System.currentTimeMillis()}",
                    title = "Road Route via OSRM",
                    totalFare = 45.0,
                    totalDurationMinutes = dirRes.durationMinutes,
                    distanceKm = dirRes.distanceKm,
                    mode = "driving",
                    polylineCoordinates = dirRes.geometry,
                    spokenInstructionEn = "Drive ${dirRes.distanceKm} kilometers, taking approximately ${dirRes.durationMinutes} minutes."
                )
                NavigateResponse(
                    routes = listOf(routeOption),
                    originName = origin.name ?: "Origin",
                    destinationName = destination.name ?: "Destination",
                    spokenInstructionEn = "Calculated road route via OSRM fallback."
                )
            } else {
                navResult ?: NavigateResponse()
            }
        }
    }

    suspend fun getDirections(
        originLat: Double,
        originLon: Double,
        destLat: Double,
        destLon: Double,
        mode: String = "driving"
    ): Result<DirectionsResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val req = DirectionsRequest(
                originLat = originLat,
                originLon = originLon,
                destLat = destLat,
                destLon = destLon,
                mode = mode
            )
            apiConfig.getApiService().getDirections(req)
        }
    }

    suspend fun getTrafficSignals(
        minLat: Double,
        maxLat: Double,
        minLon: Double,
        maxLon: Double
    ): Result<List<TrafficSignalDto>> = withContext(Dispatchers.IO) {
        runCatching {
            apiConfig.getApiService().getTrafficSignals(minLat, maxLat, minLon, maxLon)
        }
    }

    suspend fun preemptSignal(
        signalId: String,
        ambulanceId: String = "108-AMB-01",
        durationSeconds: Int = 45,
        lat: Double,
        lon: Double
    ): Result<PreemptResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val req = PreemptRequest(
                signalId = signalId,
                ambulanceId = ambulanceId,
                durationSeconds = durationSeconds,
                lat = lat,
                lon = lon
            )
            apiConfig.getApiService().preemptSignal(req)
        }
    }

    suspend fun getStreetView(
        lat: Double,
        lon: Double,
        radius: Int = 300
    ): Result<StreetViewResponse> = withContext(Dispatchers.IO) {
        runCatching {
            apiConfig.getApiService().getStreetView(lat, lon, radius)
        }
    }

    suspend fun getInfrastructure(
        minLat: Double,
        maxLat: Double,
        minLon: Double,
        maxLon: Double
    ): Result<InfrastructureResponse> = withContext(Dispatchers.IO) {
        runCatching {
            apiConfig.getApiService().getInfrastructure(minLat, maxLat, minLon, maxLon)
        }
    }

    suspend fun submitCrowdsource(
        request: CrowdsourceRequest
    ): Result<CrowdsourceResponse> = withContext(Dispatchers.IO) {
        runCatching {
            apiConfig.getApiService().submitCrowdsource(request)
        }
    }

    suspend fun getAirQuality(lat: Double, lon: Double): Result<AirQualityResponse> = withContext(Dispatchers.IO) {
        runCatching {
            apiConfig.getApiService().getAirQuality(lat, lon)
        }
    }

    fun clearCache() {
        mapFeaturesCache.evictAll()
        viewportCache.evictAll()
    }
}
