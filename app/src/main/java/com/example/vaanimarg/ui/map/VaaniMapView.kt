package com.example.vaanimarg.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.vaanimarg.data.models.MapFeaturesDto
import com.example.vaanimarg.data.models.PlaceDto
import com.example.vaanimarg.data.models.RouteOptionDto
import com.example.vaanimarg.ui.MapStyleType
import com.example.vaanimarg.ui.VaaniMargViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.events.DelayedMapListener
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

val EsriWorldStreetMapTileSource = object : OnlineTileSourceBase(
    "EsriWorldStreetMap",
    1,
    19,
    256,
    ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        return "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/$z/$y/$x"
    }
}

val EsriWorldImageryTileSource = object : OnlineTileSourceBase(
    "EsriWorldImagery",
    1,
    19,
    256,
    ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        return "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x"
    }
}

private val markerIconCache = mutableMapOf<String, Drawable>()

private fun getCachedMarkerIcon(context: Context, category: String, state: String = "", isSelected: Boolean = false): Drawable {
    val key = "${category}_${state}_$isSelected"
    return markerIconCache.getOrPut(key) {
        val size = if (isSelected) 56 else 48
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = when (category) {
                "bus_stands" -> Color.parseColor("#2563EB")
                "auto_stands" -> Color.parseColor("#D97706")
                "traffic_signals" -> when (state.lowercase()) {
                    "green", "active", "green_preempted" -> Color.parseColor("#10B981")
                    "red" -> Color.parseColor("#EF4444")
                    else -> Color.parseColor("#F59E0B")
                }
                "ambulance" -> Color.parseColor("#DC2626")
                "restaurants", "cafes" -> Color.parseColor("#EC4899")
                "hospitals" -> Color.parseColor("#EF4444")
                "temples" -> Color.parseColor("#8B5CF6")
                "hotels", "malls" -> Color.parseColor("#3B82F6")
                else -> Color.parseColor("#18181B")
            }
        }

        if (isSelected) {
            val ringPaint = Paint().apply {
                isAntiAlias = true
                color = Color.parseColor("#2563EB")
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            canvas.drawCircle(size / 2f, size / 2f, size / 2f - 3f, ringPaint)
        }

        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 8f, paint)
        paint.color = Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 8f, paint)
        BitmapDrawable(context.resources, bitmap)
    }
}

private fun getClusterBadgeIcon(context: Context, count: Int): Drawable {
    val key = "cluster_$count"
    return markerIconCache.getOrPut(key) {
        val size = 52
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#18181B")
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 4f, paint)

        val textPaint = Paint().apply {
            isAntiAlias = true
            color = Color.WHITE
            textSize = 18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        val yOffset = (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(count.toString(), size / 2f, (size / 2f) - yOffset, textPaint)
        BitmapDrawable(context.resources, bitmap)
    }
}

@Composable
fun VaaniMapView(
    viewModel: VaaniMargViewModel,
    modifier: Modifier = Modifier,
    onMapReady: (MapView) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        Configuration.getInstance().apply {
            tileDownloadThreads = 6
            tileFileSystemThreads = 4
            cacheMapTileCount = 48
        }
        MapView(context).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            setTileSource(EsriWorldStreetMapTileSource)
            setMultiTouchControls(true)
            isFlingEnabled = true
            isTilesScaledToDpi = true
            minZoomLevel = 4.0
            maxZoomLevel = 19.0
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(11.5)
            controller.setCenter(GeoPoint(17.08, 81.95))

            // Attach DelayedMapListener for smooth 350ms pan/zoom settling
            addMapListener(
                DelayedMapListener(
                    object : MapListener {
                        override fun onScroll(event: ScrollEvent?): Boolean {
                            boundingBox?.let { box ->
                                viewModel.onViewportChanged(box, zoomLevelDouble.toFloat())
                            }
                            return true
                        }

                        override fun onZoom(event: ZoomEvent?): Boolean {
                            boundingBox?.let { box ->
                                viewModel.onViewportChanged(box, zoomLevelDouble.toFloat())
                            }
                            return true
                        }
                    },
                    350L
                )
            )
        }
    }

    LaunchedEffect(mapView) {
        onMapReady(mapView)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_DESTROY -> mapView.onDetach()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val mapStyle by viewModel.mapStyle.collectAsState()
    val mapFeatures by viewModel.mapFeatures.collectAsState()
    val selectedRoute by viewModel.selectedRouteOption.collectAsState()
    val ambulancePos by viewModel.greenWaveAmbulancePos.collectAsState()
    val signalStates by viewModel.greenWaveSignalStates.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedPlace by viewModel.selectedPlace.collectAsState()

    LaunchedEffect(mapStyle) {
        updateOsmMapStyle(mapView, mapStyle)
    }

    val markersKey = remember(mapFeatures, signalStates, selectedCategory, selectedPlace, mapView.zoomLevelDouble) {
        mapFeatures?.let { f ->
            listOf(
                f.busStops.size,
                f.autoStands.size,
                f.trafficSignals.size,
                f.pois.size,
                selectedCategory ?: "all",
                selectedPlace?.id ?: "",
                (mapView.zoomLevelDouble < 13.0)
            ).hashCode()
        } ?: 0
    }

    LaunchedEffect(markersKey) {
        updateOsmMapFeatures(mapView, mapFeatures, viewModel, context, signalStates, selectedCategory, selectedPlace)
    }

    LaunchedEffect(selectedRoute) {
        updateOsmRoutePolyline(mapView, selectedRoute)
        selectedRoute?.let { route ->
            val points = mutableListOf<GeoPoint>()
            if (route.segments.isNotEmpty()) {
                route.segments.forEach { seg ->
                    seg.coordinates.forEach { points.add(GeoPoint(it[0], it[1])) }
                }
            } else if (route.polylineCoordinates.isNotEmpty()) {
                route.polylineCoordinates.forEach { points.add(GeoPoint(it[0], it[1])) }
            }
            if (points.size >= 2) {
                val bbox = BoundingBox.fromGeoPoints(points)
                mapView.zoomToBoundingBox(bbox, true, 100)
            }
        }
    }

    LaunchedEffect(ambulancePos) {
        updateOsmAmbulanceMarker(mapView, ambulancePos, context)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier.fillMaxSize(),
        update = { /* Strict: NO camera/overlay mutations here to preserve pinch-to-zoom 60fps */ }
    )
}

private fun updateOsmMapStyle(mapView: MapView, styleType: MapStyleType) {
    val tileSource = when (styleType) {
        MapStyleType.DEFAULT -> EsriWorldStreetMapTileSource
        MapStyleType.SATELLITE -> EsriWorldImageryTileSource
        MapStyleType.BIKING -> EsriWorldStreetMapTileSource
        MapStyleType.TERRAIN -> TileSourceFactory.OpenTopo
    }
    if (mapView.tileProvider.tileSource != tileSource) {
        mapView.setTileSource(tileSource)
    }
}

private val currentActiveMarkers = mutableMapOf<String, Marker>()
private val activeOsmPolylines = mutableListOf<Polyline>()
private var ambulanceOsmMarker: Marker? = null

private data class RawMapItem(
    val id: String,
    val name: String,
    val teluguName: String?,
    val category: String,
    val lat: Double,
    val lon: Double,
    val snippet: String
)

private fun updateOsmMapFeatures(
    mapView: MapView,
    features: MapFeaturesDto?,
    viewModel: VaaniMargViewModel,
    context: Context,
    signalStates: Map<String, String>,
    selectedCategory: String?,
    selectedPlace: PlaceDto?
) {
    if (features == null) return

    val allItems = mutableListOf<RawMapItem>()

    fun addMatch(id: String, name: String, teluguName: String?, cat: String, lat: Double, lon: Double, snippet: String) {
        if (selectedCategory == null || selectedCategory == "all" || selectedCategory == cat) {
            allItems.add(RawMapItem(id, name, teluguName, cat, lat, lon, snippet))
        }
    }

    features.busStops.forEach { stop ->
        addMatch(stop.id, stop.name, stop.teluguName, "bus_stands", stop.lat, stop.lon, "Bus Stand • ${stop.routesCount} routes")
    }
    features.autoStands.forEach { stand ->
        addMatch(stand.id, stand.name, stand.teluguName, "auto_stands", stand.lat, stand.lon, "Auto Stand • Capacity: ${stand.capacityAutos}")
    }
    features.trafficSignals.forEach { signal ->
        val state = signalStates[signal.id] ?: signal.status
        addMatch(signal.id, signal.name, signal.teluguName, "traffic_signals", signal.lat, signal.lon, "Signal • Status: $state")
    }
    features.pois.forEach { poi ->
        val cat = poi.category ?: "pois"
        addMatch(poi.id, poi.name, poi.teluguName, cat, poi.lat, poi.lon, poi.category ?: "Point of Interest")
    }

    val isClustering = mapView.zoomLevelDouble < 13.0
    val newMarkerIds = mutableSetOf<String>()
    val itemsToCreate = mutableListOf<Triple<String, GeoPoint, Marker.() -> Unit>>()

    if (isClustering) {
        val gridMap = mutableMapOf<String, MutableList<RawMapItem>>()
        val gridSize = 0.04
        allItems.forEach { item ->
            val gx = (item.lon / gridSize).toInt()
            val gy = (item.lat / gridSize).toInt()
            val key = "$gx,$gy"
            gridMap.getOrPut(key) { mutableListOf() }.add(item)
        }

        gridMap.forEach { (key, group) ->
            if (group.size == 1) {
                val item = group.first()
                val isSel = selectedPlace?.id == item.id
                addMatchMarker(item.id, GeoPoint(item.lat, item.lon), item.name, item.snippet, item.category, "", isSel, context, viewModel, item, newMarkerIds, itemsToCreate)
            } else {
                val clusterId = "cluster_$key"
                val avgLat = group.map { it.lat }.average()
                val avgLon = group.map { it.lon }.average()
                newMarkerIds.add(clusterId)
                if (!currentActiveMarkers.containsKey(clusterId)) {
                    itemsToCreate.add(Triple(clusterId, GeoPoint(avgLat, avgLon)) {
                        position = GeoPoint(avgLat, avgLon)
                        title = "${group.size} Places"
                        snippet = "Cluster of ${group.size} infrastructure points"
                        icon = getClusterBadgeIcon(context, group.size)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        setOnMarkerClickListener { _, _ ->
                            mapView.controller.animateTo(GeoPoint(avgLat, avgLon))
                            mapView.controller.setZoom(14.0)
                            true
                        }
                    })
                }
            }
        }
    } else {
        allItems.forEach { item ->
            val isSel = selectedPlace?.id == item.id
            val state = if (item.category == "traffic_signals") (signalStates[item.id] ?: "") else ""
            addMatchMarker(item.id, GeoPoint(item.lat, item.lon), item.name, item.snippet, item.category, state, isSel, context, viewModel, item, newMarkerIds, itemsToCreate)
        }
    }

    val markersToRemove = currentActiveMarkers.keys.filter { it !in newMarkerIds }
    markersToRemove.forEach { id ->
        currentActiveMarkers[id]?.let { mapView.overlays.remove(it) }
        currentActiveMarkers.remove(id)
    }

    itemsToCreate.forEach { (id, _, init) ->
        val m = Marker(mapView)
        m.init()
        mapView.overlays.add(m)
        currentActiveMarkers[id] = m
    }
}

private fun addMatchMarker(
    id: String,
    geoPoint: GeoPoint,
    titleText: String,
    snippetText: String,
    category: String,
    state: String,
    isSelected: Boolean,
    context: Context,
    viewModel: VaaniMargViewModel,
    item: RawMapItem,
    newMarkerIds: MutableSet<String>,
    itemsToCreate: MutableList<Triple<String, GeoPoint, Marker.() -> Unit>>
) {
    newMarkerIds.add(id)
    if (!currentActiveMarkers.containsKey(id)) {
        itemsToCreate.add(Triple(id, geoPoint) {
            position = geoPoint
            title = titleText
            snippet = snippetText
            icon = getCachedMarkerIcon(context, category, state, isSelected)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            setOnMarkerClickListener { _, _ ->
                viewModel.selectPlace(
                    PlaceDto(
                        id = item.id,
                        name = item.name,
                        teluguName = item.teluguName,
                        category = item.category,
                        lat = item.lat,
                        lon = item.lon
                    )
                )
                true
            }
        })
    }
}

private fun updateOsmRoutePolyline(mapView: MapView, route: RouteOptionDto?) {
    activeOsmPolylines.forEach { mapView.overlays.remove(it) }
    activeOsmPolylines.clear()

    if (route == null) return

    if (route.segments.isNotEmpty()) {
        route.segments.forEach { seg ->
            val points = seg.coordinates.map { GeoPoint(it[0], it[1]) }
            if (points.size >= 2) {
                val colorHex = when (seg.mode.lowercase()) {
                    "bus" -> "#2563EB"
                    "shared_auto", "auto" -> "#D97706"
                    else -> "#18181B"
                }
                val polyline = Polyline(mapView).apply {
                    setPoints(points)
                    outlinePaint.color = Color.parseColor(colorHex)
                    outlinePaint.strokeWidth = 10f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                }
                mapView.overlays.add(polyline)
                activeOsmPolylines.add(polyline)
            }
        }
    } else if (route.polylineCoordinates.isNotEmpty()) {
        val points = route.polylineCoordinates.map { GeoPoint(it[0], it[1]) }
        if (points.size >= 2) {
            val polyline = Polyline(mapView).apply {
                setPoints(points)
                outlinePaint.color = Color.parseColor("#2563EB")
                outlinePaint.strokeWidth = 10f
                outlinePaint.strokeCap = Paint.Cap.ROUND
            }
            mapView.overlays.add(polyline)
            activeOsmPolylines.add(polyline)
        }
    }
}

private fun updateOsmAmbulanceMarker(mapView: MapView, pos: Pair<Double, Double>?, context: Context) {
    val currentMarker = ambulanceOsmMarker
    if (pos == null) {
        if (currentMarker != null) {
            mapView.overlays.remove(currentMarker)
            ambulanceOsmMarker = null
        }
        return
    }

    val geoPoint = GeoPoint(pos.first, pos.second)
    if (currentMarker == null) {
        val m = Marker(mapView).apply {
            position = geoPoint
            title = "108 Ambulance Green-Wave"
            snippet = "ACTIVE PREEMPTION EN ROUTE"
            icon = getCachedMarkerIcon(context, "ambulance", "", true)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        }
        mapView.overlays.add(m)
        ambulanceOsmMarker = m
    } else {
        currentMarker.position = geoPoint
    }
}
