package com.example.vaanimarg.network

import com.example.vaanimarg.data.models.AirQualityResponse
import com.example.vaanimarg.data.models.AuthResponse
import com.example.vaanimarg.data.models.CrowdsourceRequest
import com.example.vaanimarg.data.models.CrowdsourceResponse
import com.example.vaanimarg.data.models.DirectionsRequest
import com.example.vaanimarg.data.models.DirectionsResponse
import com.example.vaanimarg.data.models.GoogleAuthRequest
import com.example.vaanimarg.data.models.HealthResponse
import com.example.vaanimarg.data.models.InfrastructureResponse
import com.example.vaanimarg.data.models.MapFeaturesDto
import com.example.vaanimarg.data.models.NavigateRequest
import com.example.vaanimarg.data.models.NavigateResponse
import com.example.vaanimarg.data.models.PlaceDto
import com.example.vaanimarg.data.models.PoiDto
import com.example.vaanimarg.data.models.PreemptRequest
import com.example.vaanimarg.data.models.PreemptResponse
import com.example.vaanimarg.data.models.SaveRouteRequest
import com.example.vaanimarg.data.models.StopDetailsDto
import com.example.vaanimarg.data.models.StreetViewResponse
import com.example.vaanimarg.data.models.TrafficSignalDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface VaaniMargApiService {
    @GET("health")
    suspend fun checkHealth(): HealthResponse

    @GET("places/search")
    suspend fun searchPlaces(
        @Query("q") query: String,
        @Query("category") category: String? = null,
        @Query("limit") limit: Int = 12
    ): List<PlaceDto>

    @GET("map-features")
    suspend fun getMapFeatures(
        @Query("min_lat") minLat: Double,
        @Query("max_lat") maxLat: Double,
        @Query("min_lon") minLon: Double,
        @Query("max_lon") maxLon: Double
    ): MapFeaturesDto

    @GET("pois")
    suspend fun getPois(
        @Query("min_lat") minLat: Double,
        @Query("max_lat") maxLat: Double,
        @Query("min_lon") minLon: Double,
        @Query("max_lon") maxLon: Double,
        @Query("limit") limit: Int = 180
    ): List<PoiDto>

    @GET("stop-details")
    suspend fun getStopDetails(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("name") name: String? = null,
        @Query("place_id") placeId: String? = null
    ): StopDetailsDto

    @POST("navigate")
    suspend fun navigate(
        @Body request: NavigateRequest
    ): NavigateResponse

    @POST("directions")
    suspend fun getDirections(
        @Body request: DirectionsRequest
    ): DirectionsResponse

    @GET("signals")
    suspend fun getTrafficSignals(
        @Query("min_lat") minLat: Double,
        @Query("max_lat") maxLat: Double,
        @Query("min_lon") minLon: Double,
        @Query("max_lon") maxLon: Double
    ): List<TrafficSignalDto>

    @POST("ambulance/preempt")
    suspend fun preemptSignal(
        @Body request: PreemptRequest
    ): PreemptResponse

    @GET("street-view")
    suspend fun getStreetView(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("radius") radius: Int = 300
    ): StreetViewResponse

    @GET("infrastructure")
    suspend fun getInfrastructure(
        @Query("min_lat") minLat: Double,
        @Query("max_lat") maxLat: Double,
        @Query("min_lon") minLon: Double,
        @Query("max_lon") maxLon: Double
    ): InfrastructureResponse

    @POST("crowdsource")
    suspend fun submitCrowdsource(
        @Body request: CrowdsourceRequest
    ): CrowdsourceResponse

    @POST("auth/google")
    suspend fun authenticateGoogle(
        @Body request: GoogleAuthRequest
    ): AuthResponse

    @POST("users/save-route")
    suspend fun saveUserRoute(
        @Body request: SaveRouteRequest
    ): AuthResponse

    @GET("https://air-quality-api.open-meteo.com/v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "us_aqi,pm2_5"
    ): AirQualityResponse
}
