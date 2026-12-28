package com.sanat.jambites.feature.corridor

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.GeoPoint
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import kotlin.math.roundToInt

/**
 * Pure Compose Canvas Corridor Radar fallback visually aligned with the real road-following
 * Delhi corridor geometry, per-severity jam sub-segments, distinct 2W bypass path,
 * circular "P" safe lay-by badges, and pulsing user vehicle pin.
 */
@Composable
fun CorridorRadarCanvas(
    corridor: Corridor,
    severityOverride: JamSeverity?,
    userWaypointIndex: Int,
    vendors: List<Vendor>,
    selectedVendorId: String?,
    highlightLayBys: Boolean,
    fallbackReason: RadarFallbackReason,
    language: AppLanguage,
    onVendorClick: (Vendor) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val density = LocalDensity.current

    val pulseTransition = rememberInfiniteTransition(label = "radarPulse")
    val pulseProgress by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulseProgress",
    )

    val radarBg = if (colors.isDark) Color(0xFF0B1316) else Color(0xFFF1F5F4)
    val gridColor = if (colors.isDark) {
        Color(0xFF2DD4BF).copy(alpha = 0.14f)
    } else {
        Color(0xFF0F766E).copy(alpha = 0.13f)
    }
    val casingColor = if (colors.isDark) Color(0xFF0E1113) else Color(0xFFFFFFFF)
    val heavyColor = if (colors.isDark) Color(0xFFFB923C) else Color(0xFFEA580C)
    val bypassColor = colors.expressTeal

    val radarCd = stringResource(
        R.string.radar_canvas_cd,
        if (language == AppLanguage.HINDI) corridor.nameHi else corridor.nameEn,
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(radarBg)
            .semantics { contentDescription = radarCd },
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val padX = with(density) { 42.dp.toPx() }
        val padTop = with(density) { 46.dp.toPx() }
        val padBottom = with(density) { 44.dp.toPx() }

        val routePoints = remember(corridor) {
            corridor.routeGeometry.ifEmpty { corridor.waypoints.map { GeoPoint(it.lat, it.lng) } }
        }
        val bypassPoints = remember(corridor) {
            corridor.twoWheelerBypassGeometry.ifEmpty { routePoints }
        }

        val projector = remember(corridor.id, widthPx, heightPx) {
            val allPts = routePoints + bypassPoints + corridor.waypoints.map { GeoPoint(it.lat, it.lng) }
            val minLat = allPts.minOf { it.lat }
            val maxLat = allPts.maxOf { it.lat }
            val minLng = allPts.minOf { it.lng }
            val maxLng = allPts.maxOf { it.lng }
            val lngSpan = (maxLng - minLng).coerceAtLeast(0.004)
            val latSpan = (maxLat - minLat).coerceAtLeast(0.004)
            val availW = (widthPx - padX * 2f).coerceAtLeast(1f)
            val availH = (heightPx - padTop - padBottom).coerceAtLeast(1f)
            val scale = minOf(availW / lngSpan.toFloat(), availH / latSpan.toFloat())
            val drawnW = lngSpan.toFloat() * scale
            val drawnH = latSpan.toFloat() * scale
            val offsetX = padX + (availW - drawnW) / 2f
            val offsetY = padTop + (availH - drawnH) / 2f

            fun project(lat: Double, lng: Double): Offset = Offset(
                x = offsetX + ((lng - minLng).toFloat() * scale),
                y = offsetY + ((maxLat - lat).toFloat() * scale),
            )
            ::project
        }

        val routeOffsets = remember(corridor.id, widthPx, heightPx) {
            routePoints.map { projector(it.lat, it.lng) }
        }
        val bypassOffsets = remember(corridor.id, widthPx, heightPx) {
            val base = routeOffsets
            val shiftPx = with(density) { 8.dp.toPx() }
            base.mapIndexed { idx, pt ->
                val prev = base.getOrElse(idx - 1) { pt }
                val next = base.getOrElse(idx + 1) { pt }
                val dx = next.x - prev.x
                val dy = next.y - prev.y
                val len = kotlin.math.hypot(dx, dy).takeIf { it > 0.5f } ?: 1f
                Offset(pt.x - (dy / len) * shiftPx, pt.y + (dx / len) * shiftPx)
            }
        }
        val waypointOffsets = remember(corridor.id, widthPx, heightPx) {
            corridor.waypoints.map { projector(it.lat, it.lng) }
        }
        val userPt = waypointOffsets.getOrElse(userWaypointIndex) { waypointOffsets.first() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle radar arcs centered on user pin
            listOf(56f, 114f, 178f, 248f).forEach { radius ->
                drawCircle(
                    color = gridColor,
                    radius = radius,
                    center = userPt,
                    style = Stroke(width = 1.4f),
                )
            }

            // Light grid lines
            val step = 68f
            var gx = step
            while (gx < size.width) {
                drawLine(gridColor.copy(alpha = 0.4f), Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += step
            }
            var gy = step
            while (gy < size.height) {
                drawLine(gridColor.copy(alpha = 0.4f), Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += step
            }

            // Layer 1: High-contrast corridor route casing
            for (i in 0 until routeOffsets.lastIndex) {
                drawLine(
                    color = casingColor,
                    start = routeOffsets[i],
                    end = routeOffsets[i + 1],
                    strokeWidth = 22f,
                    cap = StrokeCap.Round,
                )
            }

            // Layer 2: Severity-colored jam sub-segments with subtle hatching for HEAVY / STANDSTILL
            corridor.jamSegments.forEach { seg ->
                val segSeverity = severityOverride ?: seg.severity
                val segColor = when (segSeverity) {
                    JamSeverity.CLEAR -> colors.clearEmerald
                    JamSeverity.MODERATE -> colors.primary
                    JamSeverity.HEAVY -> heavyColor
                    JamSeverity.STANDSTILL -> colors.jamCrimson
                }
                val startIdx = seg.routeStartIndex.coerceIn(0, routeOffsets.lastIndex)
                val endIdx = seg.routeEndIndex.coerceIn(startIdx, routeOffsets.lastIndex)
                for (i in startIdx until endIdx) {
                    val p0 = routeOffsets[i]
                    val p1 = routeOffsets[i + 1]
                    drawLine(
                        color = segColor,
                        start = p0,
                        end = p1,
                        strokeWidth = if (segSeverity == JamSeverity.STANDSTILL) 13f else 11f,
                        cap = StrokeCap.Round,
                    )
                    if (segSeverity == JamSeverity.STANDSTILL || segSeverity == JamSeverity.HEAVY) {
                        drawLine(
                            color = colors.surface.copy(alpha = 0.45f),
                            start = p0,
                            end = p1,
                            strokeWidth = 2.5f,
                            cap = StrokeCap.Butt,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 11f), 0f),
                        )
                    }
                }
            }

            // Layer 3: Distinct 2W bypass casing + rounded dashed teal path
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
            for (i in 0 until bypassOffsets.lastIndex) {
                drawLine(
                    color = casingColor.copy(alpha = 0.85f),
                    start = bypassOffsets[i],
                    end = bypassOffsets[i + 1],
                    strokeWidth = 11f,
                    cap = StrokeCap.Round,
                )
            }
            for (i in 0 until bypassOffsets.lastIndex) {
                drawLine(
                    color = bypassColor,
                    start = bypassOffsets[i],
                    end = bypassOffsets[i + 1],
                    strokeWidth = 6.5f,
                    cap = StrokeCap.Round,
                    pathEffect = dashEffect,
                )
            }

            // Soft pulsing halo ring at user vehicle position
            drawCircle(
                color = colors.primary.copy(alpha = (1f - pulseProgress) * 0.45f),
                radius = 18f + pulseProgress * 42f,
                center = userPt,
                style = Stroke(width = 3f),
            )
        }

        // Distance marker pills along bottom of radar lane
        val markerPositions = listOf(0, 250, 500, 750)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            markerPositions.forEach { meters ->
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = stringResource(R.string.radar_mile_marker_format, meters),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }

        // Top-left status pill explaining why Radar is active
        val statusLabelRes = when (fallbackReason) {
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
                modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                Icon(
                    imageVector = if (fallbackReason == RadarFallbackReason.OFFLINE) {
                        Icons.Rounded.WifiOff
                    } else {
                        Icons.Rounded.Radar
                    },
                    contentDescription = null,
                    tint = colors.expressTeal,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(statusLabelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurface,
                )
            }
        }

        // Layer 4: Vendor markers slightly offset from corridor stops
        val vendorHalfPx = with(density) { 14.dp.roundToPx() }
        vendors.forEachIndexed { listIdx, vendor ->
            val pt = waypointOffsets.getOrElse(vendor.waypointIndex) { waypointOffsets.last() }
            val side = if (listIdx % 2 == 0) 1f else -1f
            val isSelected = vendor.id == selectedVendorId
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
            val vendorCd = stringResource(
                R.string.map_vendor_cd_format,
                vendor.localizedName(language),
                vendor.distanceAheadMeters,
            )

            Surface(
                onClick = { onVendorClick(vendor) },
                modifier = Modifier
                    .zIndex(1f)
                    .offset {
                        IntOffset(
                            x = (pt.x + 28f * side).roundToInt() - vendorHalfPx,
                            y = (pt.y - 26f).roundToInt() - vendorHalfPx,
                        )
                    }
                    .semantics { contentDescription = vendorCd },
                shape = CircleShape,
                color = markerBg,
                border = BorderStroke(
                    width = if (isSelected) 2.5.dp else 1.5.dp,
                    color = colors.surface,
                ),
                shadowElevation = if (isSelected) 6.dp else 2.dp,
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

        // Layer 5: Circular "P" safe lay-by badges matching MapLibre
        val pinHalfPx = with(density) { 13.dp.roundToPx() }
        corridor.waypoints.forEachIndexed { idx, wp ->
            if (!wp.isSafeLayBy) return@forEachIndexed
            val pt = waypointOffsets[idx]
            val layByName = if (language == AppLanguage.HINDI) wp.landmarkNameHi else wp.landmarkNameEn
            Surface(
                modifier = Modifier
                    .zIndex(2f)
                    .offset {
                        IntOffset(
                            x = pt.x.roundToInt() - pinHalfPx,
                            y = pt.y.roundToInt() - pinHalfPx,
                        )
                    }
                    .semantics { contentDescription = layByName },
                shape = CircleShape,
                color = if (highlightLayBys) colors.clearEmerald else colors.surface,
                border = BorderStroke(
                    width = if (highlightLayBys) 2.dp else 1.8.dp,
                    color = colors.clearEmerald,
                ),
                shadowElevation = 3.dp,
            ) {
                Box(
                    modifier = Modifier.size(26.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.map_parking_glyph),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (highlightLayBys) colors.surface else colors.clearEmerald,
                        maxLines = 1,
                    )
                }
            }
        }

        // Layer 6 (top): User vehicle pin
        val userHalfPx = with(density) { 16.dp.roundToPx() }
        val userPinCd = stringResource(R.string.map_user_pin_cd)
        Surface(
            modifier = Modifier
                .zIndex(3f)
                .offset {
                    IntOffset(
                        x = userPt.x.roundToInt() - userHalfPx,
                        y = userPt.y.roundToInt() - userHalfPx,
                    )
                }
                .semantics { contentDescription = userPinCd },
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

        // Compact 2W lane badge at bottom-right
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(JambitesSpacing.sm),
            shape = JambitesShapeTokens.pill,
            color = colors.surface.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, colors.border.copy(alpha = 0.25f)),
        ) {
            Text(
                text = stringResource(R.string.radar_2w_lane_tag),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.expressTeal,
                modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 2.dp),
            )
        }
    }
}
