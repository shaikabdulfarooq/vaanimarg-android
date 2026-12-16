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
import java.util.Locale

@Serializable
data class ViewportBundle(
    val mapFeatures: MapFeaturesDto,
    val pois: List<PoiDto>,
    val infrastructure: InfrastructureResponse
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
            apiConfig.getApiService().searchPlaces(query, category, limit)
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
                val deferredPois = async { apiConfig.getApiService().getPois(minLat, maxLat, minLon, maxLon) }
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
            apiConfig.getApiService().navigate(req)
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
