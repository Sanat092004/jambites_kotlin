package com.sanat.jambites.feature.corridor

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.i18n.LocalHostContext
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.GeoPoint
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.RoadWaypoint
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.value.LineCap
import org.maplibre.compose.expressions.value.LineJoin
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.map.AndroidRenderMode
import org.maplibre.compose.map.CameraConstraints
import org.maplibre.compose.map.MapEvent
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MapUiOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.StyleLoadState
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.map.renderMode
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.DpPadding
import org.maplibre.spatialk.geojson.BoundingBox
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Geometry
import org.maplibre.spatialk.geojson.LineString
import org.maplibre.spatialk.geojson.Position
import kotlin.math.abs

const val OPEN_FREE_MAP_LIBERTY_URL = "https://tiles.openfreemap.org/styles/liberty"
const val OPEN_FREE_MAP_DARK_URL = "https://tiles.openfreemap.org/styles/dark"
private const val MAP_LOAD_TIMEOUT_MS = 6_500L
private const val CORRIDOR_MIN_ZOOM = 11.5
private const val CORRIDOR_MAX_ZOOM = 18.0
private const val CORRIDOR_PAN_BUFFER_DEG = 0.025 // ~2.7 km around active corridor

// Retains last settled framing per corridor across tab switches / Dark-mode style reloads.
private object CorridorCameraMemory {
    private val positions = mutableMapOf<String, CameraPosition>()

    fun getValid(corridorId: String, maxBounds: BoundingBox): CameraPosition? {
        val pos = positions[corridorId] ?: return null
        return pos.takeIf { it.zoom >= CORRIDOR_MIN_ZOOM && isInsideBounds(it.target, maxBounds) }
    }

    fun put(corridorId: String, position: CameraPosition, maxBounds: BoundingBox) {
        if (position.zoom >= CORRIDOR_MIN_ZOOM && isInsideBounds(position.target, maxBounds)) {
            positions[corridorId] = position
        }
    }
}

private fun isInsideBounds(position: Position, bounds: BoundingBox): Boolean =
    position.latitude in bounds.south..bounds.north &&
        position.longitude in bounds.west..bounds.east

private fun paddedMaxBounds(bounds: BoundingBox): BoundingBox = BoundingBox(
    west = bounds.west - CORRIDOR_PAN_BUFFER_DEG,
    south = bounds.south - CORRIDOR_PAN_BUFFER_DEG,
    east = bounds.east + CORRIDOR_PAN_BUFFER_DEG,
    north = bounds.north + CORRIDOR_PAN_BUFFER_DEG,
)

private sealed interface MapCallout {
    data class LayBy(val waypoint: RoadWaypoint) : MapCallout
    data class VendorPin(val vendor: Vendor) : MapCallout
}

/**
 * Interactive MapLibre Compose 0.18.0 map rendering full-resolution static OSM GeoJSON
 * Delhi corridors, high-contrast casings, per-severity jam sub-segments, a road-locked
 * dashed teal 2W bypass using screen-space line offset (never cutting across blocks),
 * Hindi tile label localization via `name:hi` coalesce, circular "P" lay-by badges,
 * pulsing charcoal car pin, bounds-fit camera with theme-matched Re-center button,
 * and reactive `key(styleUrl)` dark/light base-style locking.
 */
@Composable
fun CorridorMapView(
    corridor: Corridor,
    severityOverride: JamSeverity?,
    userWaypointIndex: Int,
    vendors: List<Vendor>,
    selectedVendorId: String?,
    highlightLayBys: Boolean,
    language: AppLanguage,
    onVendorClick: (Vendor) -> Unit,
    onFallbackRequested: (RadarFallbackReason) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val styleUrl = if (colors.isDark) OPEN_FREE_MAP_DARK_URL else OPEN_FREE_MAP_LIBERTY_URL
    val hostContext = LocalHostContext.current
    var activeCallout by remember(corridor.id) { mutableStateOf<MapCallout?>(null) }
    val mapUiOptions = remember(colors.background) {
        MapUiOptions(MapUiOptions.Standard) {
            renderMode = AndroidRenderMode.Texture
            loadColor = colors.background
        }
    }

    // Keep MapState & OpenFreeMap style alive across corridor switches so Dark/Light tiles
    // stay cached and crisp; only recreate the base style when switching Light <-> Dark.
    key(styleUrl) {
        val scope = rememberCoroutineScope()
        val lifecycleOwner = LocalLifecycleOwner.current
        var styleLoadedEventSeen by remember { mutableStateOf(false) }
        var resumeTick by remember { mutableIntStateOf(0) }
        var styleLoadedTick by remember { mutableIntStateOf(0) }
        var framedCorridorId by remember { mutableStateOf<String?>(null) }
        var isPanEnabled by remember { mutableStateOf(false) }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    resumeTick++
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        val routePoints = corridor.routeGeometry.ifEmpty {
            corridor.waypoints.map { GeoPoint(it.lat, it.lng) }
        }

        val bounds = remember(corridor.id, routePoints) { corridorBounds(routePoints, corridor.waypoints) }
        val maxBounds = remember(bounds) { paddedMaxBounds(bounds) }
        val cameraConstraints = remember(maxBounds) {
            CameraConstraints(
                minZoom = CORRIDOR_MIN_ZOOM,
                maxZoom = CORRIDOR_MAX_ZOOM,
                minPitch = 0.0,
                maxPitch = 60.0,
                boundingBox = maxBounds,
            )
        }
        val mapInteractions = remember(isPanEnabled) {
            MapInteractions(MapInteractions.Standard) {
                camera {
                    pan { enabled = isPanEnabled }
                    zoom { enabled = isPanEnabled }
                    rotate { enabled = isPanEnabled }
                    tilt { enabled = isPanEnabled }
                }
            }
        }
        val centerPosition = remember(bounds) {
            Position(
                longitude = (bounds.west + bounds.east) / 2.0,
                latitude = (bounds.south + bounds.north) / 2.0,
            )
        }
        val initialCamera = remember(corridor.id, bounds, maxBounds) {
            CorridorCameraMemory.getValid(corridor.id, maxBounds) ?: CameraPosition(
                target = centerPosition,
                zoom = estimateCorridorZoom(bounds),
            )
        }
        val fitPadding = remember {
            DpPadding(left = 42.dp, top = 54.dp, right = 42.dp, bottom = 48.dp)
        }

        val casingColor = if (colors.isDark) Color(0xFF0E1113) else Color(0xFFFFFFFF)
        val bypassCasingColor = if (colors.isDark) {
            Color(0xFF0E1113).copy(alpha = 0.88f)
        } else {
            Color(0xFFFFFFFF).copy(alpha = 0.90f)
        }
        val clearColor = colors.clearEmerald
        val moderateColor = colors.primary
        val heavyColor = if (colors.isDark) Color(0xFFFB923C) else Color(0xFFEA580C)
        val standstillColor = colors.jamCrimson
        val bypassColor = colors.expressTeal

        val corridorOutlineCollection = remember(corridor.id, routePoints) {
            lineCollectionFromPoints(routePoints)
        }
        val clearSegments = remember(corridor.id, routePoints, severityOverride) {
            buildSeveritySegmentsCollection(corridor, routePoints, JamSeverity.CLEAR, severityOverride)
        }
        val moderateSegments = remember(corridor.id, routePoints, severityOverride) {
            buildSeveritySegmentsCollection(corridor, routePoints, JamSeverity.MODERATE, severityOverride)
        }
        val heavySegments = remember(corridor.id, routePoints, severityOverride) {
            buildSeveritySegmentsCollection(corridor, routePoints, JamSeverity.HEAVY, severityOverride)
        }
        val standstillSegments = remember(corridor.id, routePoints, severityOverride) {
            buildSeveritySegmentsCollection(corridor, routePoints, JamSeverity.STANDSTILL, severityOverride)
        }

        val mapState = rememberMapState(
            baseStyle = BaseStyle.Uri(styleUrl),
            initialCameraPosition = initialCamera,
            content = {
                val outlineSource = rememberGeoJsonSource(data = GeoJsonData.Features(corridorOutlineCollection))
                val clearSource = rememberGeoJsonSource(data = GeoJsonData.Features(clearSegments))
                val moderateSource = rememberGeoJsonSource(data = GeoJsonData.Features(moderateSegments))
                val heavySource = rememberGeoJsonSource(data = GeoJsonData.Features(heavySegments))
                val standstillSource = rememberGeoJsonSource(data = GeoJsonData.Features(standstillSegments))

                // Layer 1 (bottom): high-contrast corridor route casing
                LineLayer(
                    id = "jambites-corridor-casing",
                    source = outlineSource,
                    color = const(casingColor),
                    width = const(10.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )

                // Layer 2: per-severity jam sub-segments snapped strictly to OSM road geometry
                LineLayer(
                    id = "jambites-jam-clear",
                    source = clearSource,
                    color = const(clearColor),
                    width = const(5.5.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )
                LineLayer(
                    id = "jambites-jam-moderate",
                    source = moderateSource,
                    color = const(moderateColor),
                    width = const(5.5.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )
                LineLayer(
                    id = "jambites-jam-heavy",
                    source = heavySource,
                    color = const(heavyColor),
                    width = const(6.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )
                LineLayer(
                    id = "jambites-jam-standstill",
                    source = standstillSource,
                    color = const(standstillColor),
                    width = const(6.5.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )

                // Layer 3: 2W bypass derived from the EXACT same snapped GeoJSON with screen-space offset
                // so it hugs every roundabout, tunnel, and curve cleanly at every zoom level.
                LineLayer(
                    id = "jambites-bypass-casing",
                    source = outlineSource,
                    color = const(bypassCasingColor),
                    width = const(5.5.dp),
                    offset = const(6.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )
                LineLayer(
                    id = "jambites-2w-bypass",
                    source = outlineSource,
                    color = const(bypassColor),
                    width = const(3.2.dp),
                    offset = const(6.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                    dasharray = const(listOf(2.4f, 1.9f)),
                )
            },
        )

        val isStyleReady = styleLoadedEventSeen || mapState.style.loadState is StyleLoadState.Ready
        val mapAlpha by animateFloatAsState(
            targetValue = if (isStyleReady) 1f else 0f,
            animationSpec = tween(durationMillis = 200),
            label = "mapTileFadeIn",
        )

        // Frame camera strictly to the active corridor bounds whenever corridor changes or style loads.
        // Wait for the real laid-out viewport so cameraForBounds/animateCameraToBounds never clips top/bottom pins.
        LaunchedEffect(corridor.id, isStyleReady, styleLoadedTick) {
            if (!isStyleReady) return@LaunchedEffect
            val isCorridorSwitch = framedCorridorId != null && framedCorridorId != corridor.id
            if (framedCorridorId == corridor.id && !isCorridorSwitch) return@LaunchedEffect

            runCatching { mapState.awaitViewport() }
            val saved = if (isCorridorSwitch) null else CorridorCameraMemory.getValid(corridor.id, maxBounds)
            if (saved != null) {
                mapState.setCameraPosition(saved)
            } else {
                val fitted = runCatching {
                    mapState.cameraForBounds(
                        boundingBox = bounds,
                        fitPadding = fitPadding,
                    )
                }.getOrNull()?.takeIf {
                    it.zoom in CORRIDOR_MIN_ZOOM..CORRIDOR_MAX_ZOOM && isInsideBounds(it.target, maxBounds)
                } ?: CameraPosition(
                    target = centerPosition,
                    zoom = estimateCorridorZoom(bounds),
                )
                if (isCorridorSwitch) {
                    runCatching {
                        mapState.animateCameraToBounds(
                            boundingBox = bounds,
                            fitPadding = fitPadding,
                        )
                    }.onFailure {
                        mapState.setCameraPosition(fitted)
                    }
                } else {
                    mapState.setCameraPosition(fitted)
                }
                CorridorCameraMemory.put(corridor.id, fitted, maxBounds)
            }
            framedCorridorId = corridor.id
        }

        // Persist user-settled camera position strictly inside active corridor maxBounds.
        LaunchedEffect(mapState.isCameraMoving, corridor.id, isStyleReady) {
            if (isStyleReady && !mapState.isCameraMoving && framedCorridorId == corridor.id) {
                CorridorCameraMemory.put(corridor.id, mapState.cameraPosition, maxBounds)
            }
        }

        // Immediate symbol-layer text-field update whenever language changes on a loaded style
        // (no waiting for onStyleLoaded to fire again).
        LaunchedEffect(language, isStyleReady) {
            if (!isStyleReady) return@LaunchedEffect
            syncMapSymbolLabels(mapState = mapState, language = language)
        }

        // Follow-up sync on style reloads, theme switches, and ON_RESUME to catch async tile layers.
        LaunchedEffect(isStyleReady, styleUrl, styleLoadedTick, resumeTick) {
            if (!isStyleReady) return@LaunchedEffect
            syncMapSymbolLabels(mapState = mapState, language = language)
            delay(150L)
            syncMapSymbolLabels(mapState = mapState, language = language)
            delay(500L)
            syncMapSymbolLabels(mapState = mapState, language = language)
        }

        // Listen for style/source load errors and switch seamlessly to Canvas Radar.
        LaunchedEffect(mapState) {
            mapState.events.collect { event ->
                when (event) {
                    MapEvent.StyleLoaded -> {
                        styleLoadedEventSeen = true
                        styleLoadedTick++
                    }
                    is MapEvent.StyleLoadFailed -> onFallbackRequested(RadarFallbackReason.TILE_ERROR)
                    is MapEvent.SourceDataFailed -> onFallbackRequested(RadarFallbackReason.TILE_ERROR)
                    else -> Unit
                }
            }
        }

        // Auto-fallback if OpenFreeMap tiles time out on weak mobile data.
        LaunchedEffect(corridor.id, styleUrl, isStyleReady) {
            if (!isStyleReady) {
                delay(MAP_LOAD_TIMEOUT_MS)
                if (!isStyleReady) {
                    onFallbackRequested(RadarFallbackReason.TILE_TIMEOUT)
                }
            }
        }

        val pulseTransition = rememberInfiniteTransition(label = "mapUserPulse")
        val pulseScale by pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.65f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "userPulseScale",
        )
        val pulseAlpha by pulseTransition.animateFloat(
            initialValue = 0.48f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "userPulseAlpha",
        )

        val userWaypoint = corridor.waypoints.getOrNull(userWaypointIndex) ?: corridor.waypoints.firstOrNull()

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.background),
        ) {
            // Keep MaplibreMap bound to the stable Activity hostContext so EN <-> HI toggles
            // never recreate the GL texture; symbol labels update in place via style layers.
            CompositionLocalProvider(LocalContext provides hostContext) {
                MaplibreMap(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(mapAlpha),
                    state = mapState,
                    cameraConstraints = cameraConstraints,
                    interactions = mapInteractions,
                    uiOptions = mapUiOptions,
                ) {
                // Layer 4: vendor markers snapped adjacent to corridor vertices
                vendors.forEach { vendor ->
                    val wp = corridor.waypoints.getOrNull(vendor.waypointIndex) ?: return@forEach
                    val isSelected = vendor.id == selectedVendorId ||
                        (activeCallout as? MapCallout.VendorPin)?.vendor?.id == vendor.id
                    val markerPos = offsetForVendorMarker(wp, vendor.id)
                    val markerBg = when (vendor.category) {
                        VendorCategory.PHARMACY -> colors.pharmacyBlue
                        VendorCategory.BEVERAGES -> colors.expressTeal
                        VendorCategory.SNACKS -> colors.primary
                        VendorCategory.QUICK_ESSENTIALS -> colors.clearEmerald
                    }
                    val markerIcon = when (vendor.category) {
                        VendorCategory.PHARMACY -> Icons.Rounded.LocalPharmacy
                        VendorCategory.BEVERAGES -> Icons.Rounded.LocalCafe
                        VendorCategory.SNACKS -> Icons.Rounded.Fastfood
                        VendorCategory.QUICK_ESSENTIALS -> Icons.Rounded.ShoppingBag
                    }
                    val localizedVendorName = vendor.localizedName(language)
                    val vendorCd = stringResource(
                        R.string.map_vendor_cd_format,
                        localizedVendorName,
                        vendor.distanceAheadMeters,
                    )

                    Surface(
                        onClick = { activeCallout = MapCallout.VendorPin(vendor) },
                        modifier = Modifier
                            .zIndex(1f)
                            .placedAt(
                                position = markerPos,
                                alignment = Alignment.Center,
                            )
                            .semantics { contentDescription = vendorCd },
                        shape = CircleShape,
                        color = markerBg,
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            color = colors.surface,
                        ),
                        shadowElevation = if (isSelected) 6.dp else 3.dp,
                    ) {
                        Box(
                            modifier = Modifier.size(28.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = markerIcon,
                                contentDescription = null,
                                tint = colors.surface,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }

                // Layer 5: compact circular "P" safe lay-by badges (zero label clipping)
                corridor.safeLayBys.forEach { layBy ->
                    val layByName = if (language == AppLanguage.HINDI) layBy.landmarkNameHi else layBy.landmarkNameEn
                    val layByCd = stringResource(R.string.map_layby_cd_format, layByName)
                    val isSelected = (activeCallout as? MapCallout.LayBy)?.waypoint?.sequenceIndex == layBy.sequenceIndex

                    Surface(
                        onClick = { activeCallout = MapCallout.LayBy(layBy) },
                        modifier = Modifier
                            .zIndex(2f)
                            .placedAt(
                                position = Position(longitude = layBy.lng, latitude = layBy.lat),
                                alignment = Alignment.Center,
                            )
                            .semantics { contentDescription = layByCd },
                        shape = CircleShape,
                        color = if (highlightLayBys || isSelected) colors.clearEmerald else colors.surface,
                        border = BorderStroke(
                            width = if (highlightLayBys || isSelected) 2.dp else 1.8.dp,
                            color = colors.clearEmerald,
                        ),
                        shadowElevation = if (highlightLayBys || isSelected) 5.dp else 3.dp,
                    ) {
                        Box(
                            modifier = Modifier.size(26.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.map_parking_glyph),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (highlightLayBys || isSelected) colors.surface else colors.clearEmerald,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Layer 6 (top): dark charcoal user vehicle pin with soft pulsing amber halo
                if (userWaypoint != null) {
                    val userPinCd = stringResource(R.string.map_user_pin_cd)
                    Box(
                        modifier = Modifier
                            .zIndex(3f)
                            .placedAt(
                                position = Position(longitude = userWaypoint.lng, latitude = userWaypoint.lat),
                                alignment = Alignment.Center,
                            )
                            .semantics { contentDescription = userPinCd },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .scale(pulseScale)
                                .background(
                                    color = colors.primary.copy(alpha = pulseAlpha),
                                    shape = CircleShape,
                                ),
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF14181B),
                            border = BorderStroke(2.5.dp, colors.primary),
                            shadowElevation = 6.dp,
                        ) {
                            Box(
                                modifier = Modifier.size(32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsCar,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }
            }
            }

            // Subtle theme-matched loading pill while OpenFreeMap fetches initial vector tiles.
            if (!isStyleReady) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = JambitesShapeTokens.pill,
                        color = colors.surface,
                        border = BorderStroke(colors.borderStrokeWidth, colors.border),
                        shadowElevation = 2.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = JambitesSpacing.md, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = colors.primary,
                            )
                            Text(
                                text = stringResource(R.string.tracking_map_loading),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Compact Lock / Move map pill prevents accidental pan/zoom during vertical scrolling.
            val panToggleCd = stringResource(R.string.map_pan_toggle_cd)
            Surface(
                onClick = { isPanEnabled = !isPanEnabled },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(JambitesSpacing.sm)
                    .semantics { contentDescription = panToggleCd },
                shape = JambitesShapeTokens.pill,
                color = if (isPanEnabled) colors.primaryContainer else colors.surface.copy(alpha = 0.96f),
                border = BorderStroke(
                    width = colors.borderStrokeWidth,
                    color = if (isPanEnabled) colors.primary else colors.border,
                ),
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (isPanEnabled) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (isPanEnabled) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(
                            if (isPanEnabled) R.string.map_pan_active else R.string.map_pan_locked,
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isPanEnabled) colors.onPrimaryContainer else colors.onSurface,
                        maxLines = 1,
                    )
                }
            }

            // Theme-matched Re-center button (#171C20 + #2A3238 border in Dark; white + charcoal border in Daylight)
            val recenterCd = stringResource(R.string.action_recenter_map)
            val recenterBg = if (colors.isDark) Color(0xFF171C20) else Color(0xFFFFFFFF)
            val recenterBorder = if (colors.isDark) Color(0xFF2A3238) else Color(0xFF1F2421)
            val recenterTint = if (colors.isDark) Color(0xFFF3F5F7) else Color(0xFF111312)

            Surface(
                onClick = {
                    scope.launch {
                        runCatching {
                            mapState.animateCameraToBounds(
                                boundingBox = bounds,
                                fitPadding = fitPadding,
                            )
                            val fitted = mapState.cameraForBounds(
                                boundingBox = bounds,
                                fitPadding = fitPadding,
                            )
                            CorridorCameraMemory.put(corridor.id, fitted, maxBounds)
                        }.onFailure {
                            val fallback = CameraPosition(target = centerPosition, zoom = estimateCorridorZoom(bounds))
                            mapState.setCameraPosition(fallback)
                            CorridorCameraMemory.put(corridor.id, fallback, maxBounds)
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(JambitesSpacing.sm)
                    .semantics { contentDescription = recenterCd },
                shape = CircleShape,
                color = recenterBg,
                border = BorderStroke(if (colors.isDark) 1.2.dp else 1.5.dp, recenterBorder),
                shadowElevation = 5.dp,
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = null,
                        tint = recenterTint,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            // Dismissible tap callout chip for "P" lay-bys and vendor markers (fully localized EN/HI)
            activeCallout?.let { callout ->
                Surface(
                    onClick = {
                        when (callout) {
                            is MapCallout.VendorPin -> {
                                activeCallout = null
                                onVendorClick(callout.vendor)
                            }
                            is MapCallout.LayBy -> activeCallout = null
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = JambitesSpacing.sm, bottom = JambitesSpacing.sm, end = 60.dp),
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.surface.copy(alpha = 0.96f),
                    border = BorderStroke(
                        width = colors.borderStrokeWidth,
                        color = if (callout is MapCallout.LayBy) colors.clearEmerald else colors.primary,
                    ),
                    shadowElevation = 5.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = JambitesSpacing.sm,
                            end = 2.dp,
                            top = JambitesSpacing.xs,
                            bottom = JambitesSpacing.xs,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            when (callout) {
                                is MapCallout.LayBy -> {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) {
                                            callout.waypoint.landmarkNameHi
                                        } else {
                                            callout.waypoint.landmarkNameEn
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = stringResource(R.string.legend_layby),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.clearEmerald,
                                    )
                                }
                                is MapCallout.VendorPin -> {
                                    Text(
                                        text = callout.vendor.localizedName(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.map_callout_vendor_tap,
                                            JambitesFormat.distance(callout.vendor.distanceAheadMeters),
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryText,
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { activeCallout = null },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_dismiss),
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun syncMapSymbolLabels(
    mapState: MapState,
    language: AppLanguage,
) {
    val localizedExpr = buildNameCoalesceExpression(language)
    runCatching {
        mapState.style.layers.forEach { layer ->
            if (layer.type != "symbol" || layer.id.startsWith("jambites-")) return@forEach
            val lowerId = layer.id.lowercase()
            if (lowerId.contains("shield") || lowerId.contains("highway_ref") || lowerId.contains("road_ref") || lowerId.endsWith("_ref")) {
                return@forEach
            }
            val matchesLabelId = lowerId.contains("label") ||
                lowerId.contains("place") ||
                lowerId.contains("road") ||
                lowerId.contains("water") ||
                lowerId.contains("park") ||
                lowerId.contains("poi") ||
                lowerId.contains("country") ||
                lowerId.contains("state") ||
                lowerId.contains("city") ||
                lowerId.contains("town") ||
                lowerId.contains("village") ||
                lowerId.contains("suburb") ||
                lowerId.contains("neighbourhood") ||
                lowerId.contains("aerodrome")
            if (matchesLabelId) {
                // Direct layout setter avoids per-layer native getProperty() round-trips for instant EN <-> HI swaps.
                runCatching {
                    layer.asMutable?.setLayoutProperty("text-field", localizedExpr)
                }
            } else {
                runCatching {
                    val currentField = layer.getProperty("text-field")?.toString().orEmpty()
                    if (containsNameToken(currentField) && !currentField.contains("\"ref\"")) {
                        layer.asMutable?.setLayoutProperty("text-field", localizedExpr)
                    }
                }
            }
        }
    }
}

private fun buildNameCoalesceExpression(language: AppLanguage): JsonArray = buildJsonArray {
    add(JsonPrimitive("coalesce"))
    if (language == AppLanguage.HINDI) {
        add(
            buildJsonArray {
                add(JsonPrimitive("get"))
                add(JsonPrimitive("name:hi"))
            },
        )
    }
    add(
        buildJsonArray {
            add(JsonPrimitive("get"))
            add(JsonPrimitive("name:en"))
        },
    )
    add(
        buildJsonArray {
            add(JsonPrimitive("get"))
            add(JsonPrimitive("name"))
        },
    )
}

private fun containsNameToken(serializedExpr: String): Boolean =
    serializedExpr.contains("\"name\"") ||
        serializedExpr.contains("\"name:en\"") ||
        serializedExpr.contains("\"name:hi\"") ||
        serializedExpr.contains("{name}") ||
        serializedExpr.contains("name_en")

private fun corridorBounds(
    routePoints: List<GeoPoint>,
    waypoints: List<RoadWaypoint>,
): BoundingBox {
    val allPoints = buildList {
        addAll(routePoints)
        addAll(waypoints.map { GeoPoint(it.lat, it.lng) })
    }
    if (allPoints.isEmpty()) {
        return BoundingBox(west = 77.21, south = 28.61, east = 77.24, north = 28.64)
    }
    val minLat = allPoints.minOf { it.lat }
    val maxLat = allPoints.maxOf { it.lat }
    val minLng = allPoints.minOf { it.lng }
    val maxLng = allPoints.maxOf { it.lng }
    val padLat = (maxLat - minLat).coerceAtLeast(0.005) * 0.08
    val padLng = (maxLng - minLng).coerceAtLeast(0.005) * 0.08
    return BoundingBox(
        west = minLng - padLng,
        south = minLat - padLat,
        east = maxLng + padLng,
        north = maxLat + padLat,
    )
}

private fun estimateCorridorZoom(bounds: BoundingBox): Double {
    val span = maxOf(abs(bounds.north - bounds.south), abs(bounds.east - bounds.west))
    return when {
        span > 0.045 -> 11.7
        span > 0.032 -> 12.2
        else -> 12.6
    }
}

private fun offsetForVendorMarker(wp: RoadWaypoint, vendorId: String): Position {
    val hash = vendorId.hashCode()
    val signLng = if (hash % 2 == 0) 1.0 else -1.0
    val signLat = if ((hash / 2) % 2 == 0) 1.0 else -1.0
    return Position(
        longitude = wp.lng + (0.00055 * signLng),
        latitude = wp.lat + (0.00035 * signLat),
    )
}

private fun lineCollectionFromPoints(
    points: List<GeoPoint>,
): FeatureCollection<Geometry, JsonObject> {
    if (points.size < 2) return FeatureCollection()
    val positions = points.map { Position(longitude = it.lng, latitude = it.lat) }
    return FeatureCollection(
        listOf(Feature(geometry = LineString(positions), properties = JsonObject(emptyMap()))),
    )
}

private fun buildSeveritySegmentsCollection(
    corridor: Corridor,
    routePoints: List<GeoPoint>,
    targetSeverity: JamSeverity,
    override: JamSeverity?,
): FeatureCollection<Geometry, JsonObject> {
    if (routePoints.size < 2) return FeatureCollection()

    val features = corridor.jamSegments.mapNotNull { segment ->
        val segmentSeverity = override ?: segment.severity
        if (segmentSeverity != targetSeverity) return@mapNotNull null
        val start = segment.routeStartIndex.coerceIn(0, routePoints.lastIndex)
        val end = segment.routeEndIndex.coerceIn(start, routePoints.lastIndex)
        if (end <= start) return@mapNotNull null
        val slice = routePoints.subList(start, end + 1).map {
            Position(longitude = it.lng, latitude = it.lat)
        }
        Feature<Geometry, JsonObject>(geometry = LineString(slice), properties = JsonObject(emptyMap()))
    }
    return FeatureCollection(features)
}
