package com.sanat.jambites.feature.tracking

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.i18n.LocalHostContext
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.GeoPoint
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.RiderInfo
import com.sanat.jambites.domain.model.RoadWaypoint
import com.sanat.jambites.feature.corridor.MapViewMode
import com.sanat.jambites.feature.corridor.OPEN_FREE_MAP_DARK_URL
import com.sanat.jambites.feature.corridor.OPEN_FREE_MAP_LIBERTY_URL
import com.sanat.jambites.feature.corridor.RadarFallbackReason
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.value.LineCap
import org.maplibre.compose.expressions.value.LineJoin
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.map.AndroidRenderMode
import org.maplibre.compose.map.MapEvent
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
import kotlin.math.hypot
import kotlin.math.roundToInt

private const val TRACKING_MAP_TIMEOUT_MS = 6_500L

@Composable
fun TrackingMapRadarCard(
    corridor: Corridor,
    stage: OrderStage,
    etaSeconds: Int,
    rider: RiderInfo?,
    userWaypointIndex: Int,
    activeLayBy: RoadWaypoint?,
    severityOverride: JamSeverity?,
    shouldRenderRadar: Boolean,
    fallbackReason: RadarFallbackReason,
    language: AppLanguage,
    onSelectMapMode: (MapViewMode) -> Unit,
    onFallback: (RadarFallbackReason) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp),
        ) {
            if (shouldRenderRadar) {
                TrackingRadarCanvas(
                    corridor = corridor,
                    rider = rider,
                    userWaypointIndex = userWaypointIndex,
                    activeLayBy = activeLayBy,
                    severityOverride = severityOverride,
                    fallbackReason = fallbackReason,
                    language = language,
                )
            } else {
                TrackingMapLibreView(
                    corridor = corridor,
                    stage = stage,
                    rider = rider,
                    userWaypointIndex = userWaypointIndex,
                    activeLayBy = activeLayBy,
                    severityOverride = severityOverride,
                    onFallbackRequested = onFallback,
                )
            }

            // Floating Map | Radar toggle pill top-right
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(JambitesSpacing.sm),
                shape = JambitesShapeTokens.pill,
                color = colors.surface.copy(alpha = 0.96f),
                border = BorderStroke(colors.borderStrokeWidth, colors.border),
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    TrackingTogglePill(
                        label = stringResource(R.string.toggle_map),
                        icon = Icons.Rounded.Map,
                        selected = !shouldRenderRadar,
                        onClick = { onSelectMapMode(MapViewMode.MAP) },
                    )
                    TrackingTogglePill(
                        label = stringResource(R.string.toggle_radar),
                        icon = Icons.Rounded.Radar,
                        selected = shouldRenderRadar,
                        onClick = { onSelectMapMode(MapViewMode.RADAR) },
                    )
                }
            }

            // Floating ETA countdown pill bottom-left (tnum)
            val etaLabel = when (stage) {
                OrderStage.HANDED_OVER -> stringResource(R.string.tracking_eta_delivered)
                OrderStage.CANCELLED -> stringResource(R.string.stage_cancelled)
                OrderStage.VERIFY_PIN -> stringResource(R.string.tracking_eta_at_handoff)
                else -> {
                    val mins = etaSeconds / 60
                    val secs = etaSeconds % 60
                    if (mins > 0) {
                        stringResource(R.string.tracking_eta_countdown_min_sec, mins, secs)
                    } else {
                        stringResource(R.string.tracking_eta_countdown_sec, secs.coerceAtLeast(1))
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(JambitesSpacing.sm),
                shape = JambitesShapeTokens.pill,
                color = if (stage == OrderStage.HANDED_OVER) {
                    colors.clearEmerald
                } else if (stage == OrderStage.CANCELLED) {
                    colors.jamCrimson
                } else {
                    Color(0xFF14181B)
                },
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (stage.isTerminal) colors.surface else colors.primary,
                ),
                shadowElevation = 5.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = JambitesSpacing.md, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TwoWheeler,
                        contentDescription = null,
                        tint = if (stage.isTerminal) Color.White else colors.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = etaLabel,
                        style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackingTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = JambitesTheme.colors
    Surface(
        onClick = onClick,
        shape = JambitesShapeTokens.pill,
        color = if (selected) colors.primary else Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TrackingMapLibreView(
    corridor: Corridor,
    stage: OrderStage,
    rider: RiderInfo?,
    userWaypointIndex: Int,
    activeLayBy: RoadWaypoint?,
    severityOverride: JamSeverity?,
    onFallbackRequested: (RadarFallbackReason) -> Unit,
) {
    val colors = JambitesTheme.colors
    val styleUrl = if (colors.isDark) OPEN_FREE_MAP_DARK_URL else OPEN_FREE_MAP_LIBERTY_URL
    val hostContext = LocalHostContext.current
    val mapUiOptions = remember(colors.background) {
        MapUiOptions(MapUiOptions.Standard) {
            renderMode = AndroidRenderMode.Texture
            loadColor = colors.background
        }
    }

    key(styleUrl, corridor.id) {
        val scope = rememberCoroutineScope()
        var styleReady by remember { mutableStateOf(false) }
        var isPanEnabled by remember { mutableStateOf(false) }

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

        val routePoints = remember(corridor.id) {
            corridor.routeGeometry.ifEmpty { corridor.waypoints.map { GeoPoint(it.lat, it.lng) } }
        }
        val bounds = remember(corridor.id, routePoints) {
            BoundingBox(
                west = routePoints.minOf { it.lng },
                south = routePoints.minOf { it.lat },
                east = routePoints.maxOf { it.lng },
                north = routePoints.maxOf { it.lat },
            )
        }
        val center = remember(bounds) {
            Position(
                longitude = (bounds.west + bounds.east) / 2.0,
                latitude = (bounds.south + bounds.north) / 2.0,
            )
        }
        val fitPadding = remember {
            DpPadding(left = 44.dp, top = 66.dp, right = 44.dp, bottom = 66.dp)
        }

        val casingColor = if (colors.isDark) Color(0xFF0E1113) else Color.White
        val jamColor = when (severityOverride ?: corridor.primarySeverity) {
            JamSeverity.CLEAR -> colors.clearEmerald
            JamSeverity.MODERATE -> colors.primary
            JamSeverity.HEAVY -> if (colors.isDark) Color(0xFFFB923C) else Color(0xFFEA580C)
            JamSeverity.STANDSTILL -> colors.jamCrimson
        }
        val routeCollection = remember(corridor.id, routePoints) {
            FeatureCollection(
                features = listOf(
                    Feature<Geometry, JsonObject>(
                        geometry = LineString(
                            coordinates = routePoints.map { Position(it.lng, it.lat) },
                        ),
                        properties = JsonObject(emptyMap()),
                    ),
                ),
            )
        }

        val mapState = rememberMapState(
            baseStyle = BaseStyle.Uri(styleUrl),
            initialCameraPosition = CameraPosition(target = center, zoom = 12.6),
            content = {
                val source = rememberGeoJsonSource(data = GeoJsonData.Features(routeCollection))
                LineLayer(
                    id = "tracking-casing",
                    source = source,
                    color = const(casingColor),
                    width = const(9.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )
                LineLayer(
                    id = "tracking-jam",
                    source = source,
                    color = const(jamColor),
                    width = const(5.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                )
                LineLayer(
                    id = "tracking-bypass",
                    source = source,
                    color = const(colors.expressTeal),
                    width = const(3.2.dp),
                    offset = const(6.dp),
                    cap = const(LineCap.Round),
                    join = const(LineJoin.Round),
                    dasharray = const(listOf(2.4f, 1.9f)),
                )
            },
        )

        val isReady = styleReady || mapState.style.loadState is StyleLoadState.Ready

        LaunchedEffect(isReady, corridor.id) {
            if (!isReady) return@LaunchedEffect
            runCatching { mapState.awaitViewport() }
            runCatching {
                mapState.setCameraPosition(
                    mapState.cameraForBounds(boundingBox = bounds, fitPadding = fitPadding),
                )
            }
        }

        LaunchedEffect(mapState) {
            mapState.events.collect { event ->
                when (event) {
                    MapEvent.StyleLoaded -> styleReady = true
                    is MapEvent.StyleLoadFailed -> onFallbackRequested(RadarFallbackReason.TILE_ERROR)
                    is MapEvent.SourceDataFailed -> onFallbackRequested(RadarFallbackReason.TILE_ERROR)
                    else -> Unit
                }
            }
        }

        LaunchedEffect(isReady) {
            if (!isReady) {
                delay(TRACKING_MAP_TIMEOUT_MS)
                if (!isReady) onFallbackRequested(RadarFallbackReason.TILE_TIMEOUT)
            }
        }

        val userWp = corridor.waypoints.getOrNull(userWaypointIndex) ?: corridor.waypoints.firstOrNull()
        val nudgeOffset = if (stage == OrderStage.HANDED_OVER || stage == OrderStage.VERIFY_PIN) 0.0014 else 0.0

        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
            CompositionLocalProvider(LocalContext provides hostContext) {
                MaplibreMap(
                    modifier = Modifier.fillMaxSize(),
                    state = mapState,
                    interactions = mapInteractions,
                    uiOptions = mapUiOptions,
                ) {
                    // Active safe lay-by pin (slightly nudged on handover so it never hides behind car pin)
                    activeLayBy?.let { layBy ->
                        Surface(
                            modifier = Modifier
                                .zIndex(3f)
                                .placedAt(
                                    position = Position(layBy.lng - nudgeOffset, layBy.lat + nudgeOffset * 0.6),
                                    alignment = Alignment.Center,
                                ),
                            shape = CircleShape,
                            color = colors.clearEmerald,
                            border = BorderStroke(2.dp, colors.surface),
                            shadowElevation = 5.dp,
                        ) {
                            Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.map_parking_glyph),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    // User car pin
                    userWp?.let { wp ->
                        Surface(
                            modifier = Modifier
                                .zIndex(2f)
                                .placedAt(
                                    position = Position(wp.lng, wp.lat),
                                    alignment = Alignment.Center,
                                ),
                            shape = CircleShape,
                            color = Color(0xFF14181B),
                            border = BorderStroke(2.dp, colors.primary),
                            shadowElevation = 5.dp,
                        ) {
                            Box(modifier = Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsCar,
                                    contentDescription = stringResource(R.string.map_user_pin_cd),
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    // Moving rider bike pin
                    rider?.let { r ->
                        Surface(
                            modifier = Modifier
                                .zIndex(4f)
                                .placedAt(
                                    position = Position(r.currentLng + nudgeOffset, r.currentLat - nudgeOffset * 0.5),
                                    alignment = Alignment.Center,
                                ),
                            shape = CircleShape,
                            color = colors.expressTeal,
                            border = BorderStroke(2.5.dp, Color.White),
                            shadowElevation = 6.dp,
                        ) {
                            Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.TwoWheeler,
                                    contentDescription = stringResource(R.string.tracking_rider_pin_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Subtle theme-matched loading overlay while OpenFreeMap style loads (never flashes Radar).
            if (!isReady) {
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

            // Scroll-safe Lock / Move map pill top-left (defaults locked while scrolling tracking page)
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
                    modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 5.dp),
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

            // Re-center button bottom-right
            Surface(
                onClick = {
                    scope.launch {
                        runCatching {
                            mapState.animateCameraToBounds(boundingBox = bounds, fitPadding = fitPadding)
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(JambitesSpacing.sm)
                    .semantics { contentDescription = "Re-center map" },
                shape = CircleShape,
                color = colors.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, colors.border),
                shadowElevation = 4.dp,
            ) {
                Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackingRadarCanvas(
    corridor: Corridor,
    rider: RiderInfo?,
    userWaypointIndex: Int,
    activeLayBy: RoadWaypoint?,
    severityOverride: JamSeverity?,
    fallbackReason: RadarFallbackReason,
    language: AppLanguage,
) {
    val colors = JambitesTheme.colors
    val density = LocalDensity.current
    val pulseTransition = rememberInfiniteTransition(label = "trackingPulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )

    val bg = if (colors.isDark) Color(0xFF0B1316) else Color(0xFFF1F5F4)
    val grid = if (colors.isDark) Color(0xFF2DD4BF).copy(alpha = 0.14f) else Color(0xFF0F766E).copy(alpha = 0.13f)
    val jamColor = when (severityOverride ?: corridor.primarySeverity) {
        JamSeverity.CLEAR -> colors.clearEmerald
        JamSeverity.MODERATE -> colors.primary
        JamSeverity.HEAVY -> if (colors.isDark) Color(0xFFFB923C) else Color(0xFFEA580C)
        JamSeverity.STANDSTILL -> colors.jamCrimson
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
    ) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val padX = with(density) { 40.dp.toPx() }
        val padTop = with(density) { 44.dp.toPx() }
        val padBottom = with(density) { 52.dp.toPx() }
        val routePts = remember(corridor.id) {
            corridor.routeGeometry.ifEmpty { corridor.waypoints.map { GeoPoint(it.lat, it.lng) } }
        }
        val minLat = routePts.minOf { it.lat }
        val maxLat = routePts.maxOf { it.lat }
        val minLng = routePts.minOf { it.lng }
        val maxLng = routePts.maxOf { it.lng }
        val lngSpan = (maxLng - minLng).coerceAtLeast(0.004)
        val latSpan = (maxLat - minLat).coerceAtLeast(0.004)
        val scale = minOf((w - padX * 2f) / lngSpan.toFloat(), (h - padTop - padBottom) / latSpan.toFloat())
        val offsetX = padX + ((w - padX * 2f) - lngSpan.toFloat() * scale) / 2f
        val offsetY = padTop + ((h - padTop - padBottom) - latSpan.toFloat() * scale) / 2f

        fun project(lat: Double, lng: Double) = Offset(
            x = offsetX + (lng - minLng).toFloat() * scale,
            y = offsetY + (maxLat - lat).toFloat() * scale,
        )

        val routeOffsets = routePts.map { project(it.lat, it.lng) }
        val shiftPx = with(density) { 7.dp.toPx() }
        val bypassOffsets = routeOffsets.mapIndexed { idx, pt ->
            val prev = routeOffsets.getOrElse(idx - 1) { pt }
            val next = routeOffsets.getOrElse(idx + 1) { pt }
            val dx = next.x - prev.x
            val dy = next.y - prev.y
            val len = hypot(dx, dy).takeIf { it > 0.5f } ?: 1f
            Offset(pt.x - (dy / len) * shiftPx, pt.y + (dx / len) * shiftPx)
        }
        val userWp = corridor.waypoints.getOrNull(userWaypointIndex) ?: corridor.waypoints.firstOrNull()
        val userOffset = userWp?.let { project(it.lat, it.lng) } ?: routeOffsets.first()

        Canvas(modifier = Modifier.fillMaxSize()) {
            listOf(52f, 108f, 170f).forEach { r ->
                drawCircle(color = grid, radius = r, center = userOffset, style = Stroke(1.3f))
            }
            for (i in 0 until routeOffsets.lastIndex) {
                drawLine(jamColor, routeOffsets[i], routeOffsets[i + 1], strokeWidth = 11f, cap = StrokeCap.Round)
            }
            val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
            for (i in 0 until bypassOffsets.lastIndex) {
                drawLine(
                    colors.expressTeal,
                    bypassOffsets[i],
                    bypassOffsets[i + 1],
                    strokeWidth = 6f,
                    cap = StrokeCap.Round,
                    pathEffect = dash,
                )
            }
            drawCircle(
                color = colors.primary.copy(alpha = (1f - pulse) * 0.4f),
                radius = 16f + pulse * 36f,
                center = userOffset,
                style = Stroke(2.5f),
            )
        }

        // Status pill top-left
        val statusRes = when (fallbackReason) {
            RadarFallbackReason.MANUAL_TOGGLE -> R.string.radar_status_manual
            RadarFallbackReason.FORCED_DEMO -> R.string.radar_status_forced
            RadarFallbackReason.OFFLINE -> R.string.radar_status_offline
            RadarFallbackReason.TILE_ERROR -> R.string.radar_status_tile_error
            RadarFallbackReason.TILE_TIMEOUT -> R.string.radar_status_timeout
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(JambitesSpacing.sm),
            shape = JambitesShapeTokens.pill,
            color = colors.surface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, colors.expressTeal),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = if (fallbackReason == RadarFallbackReason.OFFLINE) Icons.Rounded.WifiOff else Icons.Rounded.Radar,
                    contentDescription = null,
                    tint = colors.expressTeal,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = stringResource(statusRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurface,
                )
            }
        }

        // Active safe lay-by pin
        activeLayBy?.let { layBy ->
            val pt = project(layBy.lat, layBy.lng)
            val half = with(density) { 13.dp.roundToPx() }
            Surface(
                modifier = Modifier
                    .zIndex(1f)
                    .offset { IntOffset(pt.x.roundToInt() - half, pt.y.roundToInt() - half) }
                    .semantics {
                        contentDescription = if (language == AppLanguage.HINDI) layBy.landmarkNameHi else layBy.landmarkNameEn
                    },
                shape = CircleShape,
                color = colors.clearEmerald,
                border = BorderStroke(2.dp, colors.surface),
            ) {
                Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.map_parking_glyph),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                    )
                }
            }
        }

        // User car pin
        val userHalf = with(density) { 15.dp.roundToPx() }
        Surface(
            modifier = Modifier
                .zIndex(2f)
                .offset { IntOffset(userOffset.x.roundToInt() - userHalf, userOffset.y.roundToInt() - userHalf) },
            shape = CircleShape,
            color = Color(0xFF14181B),
            border = BorderStroke(2.dp, colors.primary),
        ) {
            Box(modifier = Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = stringResource(R.string.map_user_pin_cd),
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Moving rider bike pin
        rider?.let { r ->
            val pt = project(r.currentLat, r.currentLng)
            val half = with(density) { 17.dp.roundToPx() }
            Surface(
                modifier = Modifier
                    .zIndex(3f)
                    .offset { IntOffset(pt.x.roundToInt() - half, pt.y.roundToInt() - half) }
                    .scale(1f + (1f - pulse) * 0.05f),
                shape = CircleShape,
                color = colors.expressTeal,
                border = BorderStroke(2.5.dp, Color.White),
                shadowElevation = 6.dp,
            ) {
                Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.TwoWheeler,
                        contentDescription = stringResource(R.string.tracking_rider_pin_cd),
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}
