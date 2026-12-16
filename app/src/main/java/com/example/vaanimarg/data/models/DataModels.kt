package com.example.vaanimarg.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    val status: String = "ok",
    val message: String? = null,
    val version: String? = null
)

@Serializable
data class PlaceDto(
    val id: String = "",
    val name: String,
    @SerialName("telugu_name") val teluguName: String? = null,
    val category: String? = null,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
    val landmark: String? = null,
    val type: String? = null,
    val description: String? = null
)

@Serializable
data class PoiDto(
    val id: String = "",
    val name: String,
    @SerialName("telugu_name") val teluguName: String? = null,
    val category: String? = null,
    val lat: Double,
    val lon: Double,
    val icon: String? = null,
    val address: String? = null
)

@Serializable
data class BusStopDto(
    val id: String = "",
    val name: String,
    @SerialName("telugu_name") val teluguName: String? = null,
    val lat: Double,
    val lon: Double,
    @SerialName("routes_count") val routesCount: Int = 0
)

@Serializable
data class AutoStandDto(
    val id: String = "",
    val name: String,
    @SerialName("telugu_name") val teluguName: String? = null,
    val lat: Double,
    val lon: Double,
    @SerialName("capacity_autos") val capacityAutos: Int = 5,
    @SerialName("driver_phone") val driverPhone: String? = null,
    @SerialName("fare_info") val fareInfo: String? = null
)

@Serializable
data class TrafficSignalDto(
    val id: String = "",
    val name: String,
    @SerialName("telugu_name") val teluguName: String? = null,
    val lat: Double,
    val lon: Double,
    val status: String = "RED",
    @SerialName("current_green_direction") val currentGreenDirection: String = "NORTH_SOUTH",
    @SerialName("green_time_remaining") val greenTimeRemaining: Int = 30,
    @SerialName("cycle_length") val cycleLength: Int = 90,
    @SerialName("is_simulated") val isSimulated: Boolean = true,
    @SerialName("is_preempted") val isPreempted: Boolean = false
)

@Serializable
data class MapFeaturesDto(
    val pois: List<PoiDto> = emptyList(),
    @SerialName("bus_stops") val busStops: List<BusStopDto> = emptyList(),
    @SerialName("auto_stands") val autoStands: List<AutoStandDto> = emptyList(),
    @SerialName("traffic_signals") val trafficSignals: List<TrafficSignalDto> = emptyList()
)

@Serializable
data class StopDetailsDto(
    val id: String = "",
    val name: String,
    @SerialName("telugu_name") val teluguName: String? = null,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
    val district: String? = null,
    @SerialName("data_source") val dataSource: String? = "osm_geofabrik",
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("auto_stands_nearby") val autoStandsNearby: List<AutoStandDto> = emptyList(),
    @SerialName("connecting_routes") val connectingRoutes: List<String> = emptyList(),
    @SerialName("fare_info") val fareInfo: String? = null,
    @SerialName("cutoff_time") val cutoffTime: String? = null,
    @SerialName("nearby_items") val nearbyItems: List<NearbyItemDto> = emptyList()
)

@Serializable
data class NearbyItemDto(
    val name: String = "",
    val category: String = "",
    @SerialName("distance_km") val distanceKm: Double = 0.0
)

@Serializable
data class AirQualityResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val current: AirQualityCurrent? = null
)

@Serializable
data class AirQualityCurrent(
    @SerialName("us_aqi") val usAqi: Int = 48,
    @SerialName("pm2_5") val pm25: Double = 12.0
)

@Serializable
data class LocationPoint(
    val lat: Double,
    val lon: Double,
    val name: String? = null
)

@Serializable
data class NavigateRequest(
    val utterance: String? = null,
    val origin: LocationPoint? = null,
    val destination: LocationPoint? = null,
    @SerialName("origin_query") val originQuery: String? = null,
    @SerialName("dest_query") val destQuery: String? = null,
    val language: String = "en"
)

@Serializable
data class FareBreakdownDto(
    @SerialName("base_fare") val baseFare: Double = 0.0,
    @SerialName("bus_fare") val busFare: Double = 0.0,
    @SerialName("auto_fare") val autoFare: Double = 0.0,
    val total: Double = 0.0,
    val itemized: Map<String, Double> = emptyMap()
)

@Serializable
data class RouteSegmentDto(
    val mode: String = "walk",
    val title: String = "",
    @SerialName("title_te") val titleTe: String? = null,
    @SerialName("distance_km") val distanceKm: Double = 0.0,
    @SerialName("duration_minutes") val durationMinutes: Int = 0,
    val fare: Double = 0.0,
    @SerialName("start_stop") val startStop: String? = null,
    @SerialName("end_stop") val endStop: String? = null,
    @SerialName("route_number") val routeNumber: String? = null,
    val coordinates: List<List<Double>> = emptyList()
)

@Serializable
data class RouteOptionDto(
    @SerialName("route_id") val routeId: String = "",
    val title: String = "",
    @SerialName("title_te") val titleTe: String? = null,
    @SerialName("total_fare") val totalFare: Double = 0.0,
    @SerialName("total_duration_minutes") val totalDurationMinutes: Int = 0,
    @SerialName("distance_km") val distanceKm: Double = 0.0,
    val mode: String = "multimodal",
    @SerialName("cutoff_time") val cutoffTime: String? = null,
    @SerialName("is_cutoff_exceeded") val isCutoffExceeded: Boolean = false,
    @SerialName("spoken_instruction_te") val spokenInstructionTe: String? = null,
    @SerialName("spoken_instruction_en") val spokenInstructionEn: String? = null,
    val segments: List<RouteSegmentDto> = emptyList(),
    @SerialName("fare_breakdown") val fareBreakdown: FareBreakdownDto? = null,
    @SerialName("polyline_coordinates") val polylineCoordinates: List<List<Double>> = emptyList()
)

@Serializable
data class NavigateResponse(
    val routes: List<RouteOptionDto> = emptyList(),
    @SerialName("spoken_instruction_te") val spokenInstructionTe: String? = null,
    @SerialName("spoken_instruction_en") val spokenInstructionEn: String? = null,
    @SerialName("origin_name") val originName: String? = null,
    @SerialName("destination_name") val destinationName: String? = null
)

@Serializable
data class DirectionsRequest(
    @SerialName("origin_lat") val originLat: Double,
    @SerialName("origin_lon") val originLon: Double,
    @SerialName("dest_lat") val destLat: Double,
    @SerialName("dest_lon") val destLon: Double,
    val mode: String = "driving"
)

@Serializable
data class DirectionStepDto(
    val instruction: String = "",
    @SerialName("instruction_te") val instructionTe: String? = null,
    @SerialName("distance_km") val distanceKm: Double = 0.0,
    @SerialName("duration_minutes") val durationMinutes: Int = 0
)

@Serializable
data class DirectionsResponse(
    val status: String = "OK",
    @SerialName("distance_km") val distanceKm: Double = 0.0,
    @SerialName("duration_minutes") val durationMinutes: Int = 0,
    val polyline: String? = null,
    val geometry: List<List<Double>> = emptyList(),
    val steps: List<DirectionStepDto> = emptyList()
)

@Serializable
data class PreemptRequest(
    @SerialName("signal_id") val signalId: String,
    @SerialName("ambulance_id") val ambulanceId: String = "108-AMB-01",
    @SerialName("duration_seconds") val durationSeconds: Int = 45,
    val lat: Double,
    val lon: Double
)

@Serializable
data class PreemptResponse(
    val success: Boolean = false,
    val message: String = "",
    @SerialName("signal_id") val signalId: String = "",
    @SerialName("preempted_until") val preemptedUntil: String? = null
)

@Serializable
data class StreetViewResponse(
    val id: String = "",
    val name: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("panorama_url") val panoramaUrl: String? = null,
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    @SerialName("captured_date") val capturedDate: String? = null
)

@Serializable
data class InfraPointDto(
    val id: String = "",
    val name: String = "",
    @SerialName("telugu_name") val teluguName: String? = null,
    val type: String = "",
    val lat: Double = 0.0,
    val lon: Double = 0.0
)

@Serializable
data class InfrastructureResponse(
    @SerialName("bus_bays") val busBays: List<InfraPointDto> = emptyList(),
    @SerialName("auto_stands") val autoStands: List<InfraPointDto> = emptyList(),
    @SerialName("public_toilets") val publicToilets: List<InfraPointDto> = emptyList(),
    @SerialName("ev_charging") val evCharging: List<InfraPointDto> = emptyList()
)

@Serializable
data class CrowdsourceRequest(
    val name: String,
    @SerialName("telugu_alias") val teluguAlias: String? = null,
    val lat: Double,
    val lon: Double,
    @SerialName("fare_inr") val fareInr: Double? = null,
    @SerialName("cutoff_time") val cutoffTime: String? = null,
    val landmark: String? = null,
    @SerialName("submitted_by_email") val submittedByEmail: String? = null
)

@Serializable
data class CrowdsourceResponse(
    val success: Boolean = false,
    val id: String? = null,
    val message: String = ""
)

@Serializable
data class GoogleAuthRequest(
    val token: String,
    @SerialName("id_token") val idToken: String? = null
)

@Serializable
data class SavedRouteDto(
    val id: String = "",
    val title: String = "",
    @SerialName("origin_name") val originName: String = "",
    @SerialName("destination_name") val destinationName: String = "",
    val fare: Double = 0.0,
    @SerialName("saved_at") val savedAt: String = ""
)

@Serializable
data class UserProfileDto(
    val sub: String = "",
    val email: String = "",
    val name: String = "",
    val picture: String? = null,
    @SerialName("saved_routes") val savedRoutes: List<SavedRouteDto> = emptyList()
)

@Serializable
data class AuthResponse(
    val success: Boolean = false,
    val token: String? = null,
    val user: UserProfileDto? = null,
    val message: String? = null
)

@Serializable
data class SaveRouteRequest(
    val email: String,
    @SerialName("route_id") val routeId: String,
    val title: String,
    @SerialName("origin_name") val originName: String,
    @SerialName("destination_name") val destinationName: String,
    val fare: Double
)

@Serializable
data class CrowdsourceItem(
    val id: String = "",
    val name: String = "",
    @SerialName("telugu_alias") val teluguAlias: String? = null,
    @SerialName("fare_inr") val fareInr: Double? = null,
    @SerialName("cutoff_time") val cutoffTime: String? = null,
    val landmark: String? = null,
    val status: String = "Community Unverified"
)
