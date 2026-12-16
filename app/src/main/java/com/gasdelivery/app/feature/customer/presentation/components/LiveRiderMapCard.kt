package com.gasdelivery.app.feature.customer.presentation.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.VECTOR_MAP_STYLE_URL
import com.gasdelivery.app.core.designsystem.components.createCrispPinBitmap
import com.gasdelivery.app.core.designsystem.components.createCrispRiderDotBitmap
import com.gasdelivery.app.core.designsystem.components.rememberCrispVectorMapView
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.customer.domain.model.OrderTrackingInfo
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconAnchor
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
import org.maplibre.android.style.layers.PropertyFactory.lineCap
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineDasharray
import org.maplibre.android.style.layers.PropertyFactory.lineJoin
import org.maplibre.android.style.layers.PropertyFactory.lineOpacity
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Full-bleed GPU vector live tracking map card wrapping [AppCard]:
 * - Powered by MapLibre GL + OpenFreeMap Liberty vector tiles (razor-sharp on every DPI)
 * - Glowing breadcrumb trail tracing where the delivery man started -> every point traveled -> live position
 * - Dashed remaining route line to customer's delivery pin + live distance, traveled km & ETA
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
fun LiveRiderMapCard(
    tracking: OrderTrackingInfo,
    onCallRider: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val primaryHex = String.format("#%06X", 0xFFFFFF and primaryArgb)
    val startPinArgb = AndroidColor.parseColor("#16A34A")
    val destPinArgb = AndroidColor.parseColor("#0284C7")

    val rider = tracking.rider
    val riderPoint = remember(rider?.lat, rider?.lng) {
        if (rider?.lat != null && rider.lng != null) LatLng(rider.lat, rider.lng) else null
    }
    val destPoint = remember(tracking.destination.lat, tracking.destination.lng) {
        if (tracking.destination.lat != null && tracking.destination.lng != null) {
            LatLng(tracking.destination.lat, tracking.destination.lng)
        } else {
            null
        }
    }
    val trailPoints = remember(tracking.trail, riderPoint) {
        val pts = tracking.trail.map { LatLng(it.lat, it.lng) }.toMutableList()
        if (riderPoint != null && (pts.isEmpty() || haversineKm(pts.last().latitude, pts.last().longitude, riderPoint.latitude, riderPoint.longitude) > 0.003)) {
            pts.add(riderPoint)
        }
        pts.toList()
    }
    val dhakaDefault = remember { LatLng(23.7808, 90.4071) }

    val remainingKm = remember(riderPoint, destPoint) {
        if (riderPoint != null && destPoint != null) {
            haversineKm(riderPoint.latitude, riderPoint.longitude, destPoint.latitude, destPoint.longitude)
        } else {
            null
        }
    }
    val traveledKm = remember(trailPoints) {
        if (trailPoints.size >= 2) {
            trailPoints.zipWithNext { a, b ->
                haversineKm(a.latitude, a.longitude, b.latitude, b.longitude)
            }.sum()
        } else {
            0.0
        }
    }

    var hasCenteredInitial by remember { mutableStateOf(false) }
    var focusRiderTrigger by remember { mutableIntStateOf(0) }
    var fitAllTrigger by remember { mutableIntStateOf(0) }

    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "live_dot_alpha"
    )

    val mapView = rememberCrispVectorMapView()
    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }

    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            mapRef = map
            map.uiSettings.apply {
                isCompassEnabled = false
                isRotateGesturesEnabled = false
                isTiltGesturesEnabled = false
                isLogoEnabled = false
                isAttributionEnabled = false
            }
            map.setMinZoomPreference(5.0)
            map.setMaxZoomPreference(20.0)
            map.cameraPosition = CameraPosition.Builder()
                .target(riderPoint ?: destPoint ?: dhakaDefault)
                .zoom(DEFAULT_STREET_ZOOM)
                .build()

            map.setStyle(Style.Builder().fromUri(VECTOR_MAP_STYLE_URL)) { style ->
                style.addImage("track-pin-start", createCrispPinBitmap(context, startPinArgb, 28f))
                style.addImage("track-pin-dest", createCrispPinBitmap(context, destPinArgb, 34f))
                style.addImage(
                    "track-pin-rider",
                    createCrispRiderDotBitmap(context, primaryArgb, rider?.name ?: "DM", 34f)
                )

                style.addSource(GeoJsonSource("track-trail-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("track-rem-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("track-pins-src", FeatureCollection.fromFeatures(emptyList())))

                // Glowing outer trail + crisp inner trail
                style.addLayer(
                    LineLayer("track-trail-glow", "track-trail-src").withProperties(
                        lineColor(primaryHex),
                        lineWidth(12f),
                        lineOpacity(0.28f),
                        lineCap(Property.LINE_CAP_ROUND),
                        lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                style.addLayer(
                    LineLayer("track-trail-solid", "track-trail-src").withProperties(
                        lineColor(primaryHex),
                        lineWidth(4.5f),
                        lineCap(Property.LINE_CAP_ROUND),
                        lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                // Remaining dashed route to destination
                style.addLayer(
                    LineLayer("track-rem-line", "track-rem-src").withProperties(
                        lineColor("#0284C7"),
                        lineWidth(3.5f),
                        lineDasharray(arrayOf(2.2f, 1.8f)),
                        lineCap(Property.LINE_CAP_ROUND),
                        lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                // Crisp vector pins
                style.addLayer(
                    SymbolLayer("track-pins-layer", "track-pins-src").withProperties(
                        iconImage(Expression.get("icon")),
                        iconAnchor(Expression.get("anchor")),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true)
                    )
                )
                styleReady = true
            }
        }
    }

    LaunchedEffect(trailPoints, riderPoint, destPoint, styleReady) {
        val map = mapRef ?: return@LaunchedEffect
        val style = if (styleReady) map.style else return@LaunchedEffect
        if (style == null || !style.isFullyLoaded) return@LaunchedEffect

        val trailFeatures = if (trailPoints.size >= 2) {
            listOf(Feature.fromGeometry(LineString.fromLngLats(trailPoints.map { Point.fromLngLat(it.longitude, it.latitude) })))
        } else {
            emptyList()
        }
        style.getSourceAs<GeoJsonSource>("track-trail-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(trailFeatures))

        val remFeatures = if (riderPoint != null && destPoint != null) {
            listOf(
                Feature.fromGeometry(
                    LineString.fromLngLats(
                        listOf(
                            Point.fromLngLat(riderPoint.longitude, riderPoint.latitude),
                            Point.fromLngLat(destPoint.longitude, destPoint.latitude)
                        )
                    )
                )
            )
        } else {
            emptyList()
        }
        style.getSourceAs<GeoJsonSource>("track-rem-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(remFeatures))

        val pinFeatures = buildList {
            if (trailPoints.size >= 2) {
                val start = trailPoints.first()
                add(
                    Feature.fromGeometry(Point.fromLngLat(start.longitude, start.latitude)).apply {
                        addStringProperty("icon", "track-pin-start")
                        addStringProperty("anchor", Property.ICON_ANCHOR_BOTTOM)
                    }
                )
            }
            destPoint?.let { pt ->
                add(
                    Feature.fromGeometry(Point.fromLngLat(pt.longitude, pt.latitude)).apply {
                        addStringProperty("icon", "track-pin-dest")
                        addStringProperty("anchor", Property.ICON_ANCHOR_BOTTOM)
                    }
                )
            }
            riderPoint?.let { pt ->
                add(
                    Feature.fromGeometry(Point.fromLngLat(pt.longitude, pt.latitude)).apply {
                        addStringProperty("icon", "track-pin-rider")
                        addStringProperty("anchor", Property.ICON_ANCHOR_CENTER)
                    }
                )
            }
        }
        style.getSourceAs<GeoJsonSource>("track-pins-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(pinFeatures))

        if (!hasCenteredInitial) {
            val target = riderPoint ?: destPoint ?: dhakaDefault
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(target, DEFAULT_STREET_ZOOM))
            hasCenteredInitial = true
        }
    }

    LaunchedEffect(focusRiderTrigger) {
        if (focusRiderTrigger > 0) {
            val map = mapRef ?: return@LaunchedEffect
            val target = riderPoint ?: destPoint ?: dhakaDefault
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, DEFAULT_STREET_ZOOM), 350)
        }
    }

    LaunchedEffect(fitAllTrigger) {
        if (fitAllTrigger > 0) {
            val map = mapRef ?: return@LaunchedEffect
            fitVectorTrailBounds(map, trailPoints, destPoint, riderPoint, dhakaDefault)
        }
    }

    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(364.dp)
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )

            // Floating Top-Left Live Status + Distance + ETA Pill
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(AppRadius.pill),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val liveColor = if (rider?.isFresh == false) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        SuccessGreen
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(if (tracking.trackingActive && rider?.isFresh != false) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(liveColor)
                    )
                    val statusChipText = buildString {
                        append(
                            when {
                                !tracking.trackingActive -> tracking.statusLabel
                                rider?.isFresh == false -> "LAST SEEN"
                                else -> stringResource(R.string.customer_tracking_live_badge)
                            }
                        )
                        if (remainingKm != null && tracking.trackingActive) {
                            val etaMinutes = max(2, ((remainingKm / 18.0) * 60.0).roundToInt())
                            val dist = if (remainingKm < 1.0) {
                                "${(remainingKm * 1000).roundToInt()} m"
                            } else {
                                "${"%.1f".format(remainingKm)} km"
                            }
                            append(" • $dist • ~$etaMinutes min")
                        }
                    }
                    Text(
                        text = statusChipText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Floating Top-Right Map Controls (Zoom to Delivery Man / Fit Full Trail)
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = { focusRiderTrigger++ },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 1.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Zoom to delivery man",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (trailPoints.size >= 2 || (riderPoint != null && destPoint != null)) {
                    Surface(
                        onClick = { fitAllTrigger++ },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        shadowElevation = 1.dp,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CropFree,
                                contentDescription = "Fit full route",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Floating Bottom Delivery Man Info + Traveled Distance + Call Overlay
            if (rider != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(AppRadius.md),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeliveryDining,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rider.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val detailLine = buildString {
                                    if (traveledKm >= 0.05) {
                                        val tr = if (traveledKm < 1.0) {
                                            "${(traveledKm * 1000).roundToInt()} m tracked"
                                        } else {
                                            "${"%.2f".format(traveledKm)} km tracked"
                                        }
                                        append(tr)
                                        if (!rider.phone.isNullOrBlank()) append(" • ")
                                    }
                                    rider.phone?.let { append(it) }
                                }
                                if (detailLine.isNotBlank()) {
                                    Text(
                                        text = detailLine,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        rider.phone?.let { phone ->
                            FilledTonalIconButton(
                                onClick = { onCallRider(phone) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = stringResource(R.string.order_call_customer),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            } else if (riderPoint == null && tracking.trackingActive) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(AppRadius.pill),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.customer_tracking_no_gps),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private const val DEFAULT_STREET_ZOOM = 16.5

private fun fitVectorTrailBounds(
    map: MapLibreMap,
    trailPoints: List<LatLng>,
    destPoint: LatLng?,
    riderPoint: LatLng?,
    fallback: LatLng
) {
    val all = buildList {
        addAll(trailPoints)
        destPoint?.let { add(it) }
        riderPoint?.let { add(it) }
    }
    if (all.size >= 2) {
        val bounds = LatLngBounds.Builder().includes(all).build()
        runCatching {
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 96, 120, 96, 180), 400)
        }.onFailure {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(riderPoint ?: fallback, DEFAULT_STREET_ZOOM), 350)
        }
    } else {
        val target = riderPoint ?: destPoint ?: fallback
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, DEFAULT_STREET_ZOOM), 350)
    }
}

private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return earthRadiusKm * c
}
