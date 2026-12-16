package com.gasdelivery.app.feature.order.presentation.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.VECTOR_MAP_STYLE_URL
import com.gasdelivery.app.core.designsystem.components.createCrispPinBitmap
import com.gasdelivery.app.core.designsystem.components.createCrispRiderDotBitmap
import com.gasdelivery.app.core.designsystem.components.rememberCrispVectorMapView
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.order.domain.model.OrderDelivery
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
 * Full-bleed delivery destination map card wrapping [AppCard] with `PaddingValues(0.dp)` so
 * the interactive OpenStreetMap fills 100% of the card's width and height.
 *
 * Includes a dedicated Full-Screen button that launches an immersive full-screen map dialog
 * with zoom controls, route fit, customer GPS pin, rider origin pin, and one-tap navigation.
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
fun DeliveryRouteMapCard(
    orderCode: String,
    customerName: String,
    delivery: OrderDelivery,
    riderLat: Double?,
    riderLng: Double?,
    onNavigateClick: (OrderDelivery) -> Unit,
    modifier: Modifier = Modifier
) {
    val destPoint = remember(delivery.lat, delivery.lng) {
        if (delivery.lat != null && delivery.lng != null) LatLng(delivery.lat, delivery.lng) else null
    } ?: return

    val riderPoint = remember(riderLat, riderLng) {
        if (riderLat != null && riderLng != null) LatLng(riderLat, riderLng) else null
    }
    val distanceKm = remember(riderPoint, destPoint) {
        if (riderPoint != null) haversineKm(riderPoint, destPoint) else null
    }
    val etaMinutes = remember(distanceKm) {
        distanceKm?.let { max(2, (it / 22.0 * 60.0).roundToInt()) }
    }

    var isFullScreen by remember { mutableStateOf(false) }

    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(AppRadius.lg))
        ) {
            if (!isFullScreen) {
                DeliveryOsmMapSurface(
                    destPoint = destPoint,
                    riderPoint = riderPoint,
                    customerName = customerName,
                    delivery = delivery,
                    distanceKm = distanceKm,
                    etaMinutes = etaMinutes,
                    isFullScreen = false,
                    onToggleFullScreen = { isFullScreen = true },
                    onNavigateClick = { onNavigateClick(delivery) },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Lightweight placeholder while the full-screen MapView owns the tile session
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Map open in Full Screen",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (isFullScreen) {
        FullScreenDeliveryMapDialog(
            orderCode = orderCode,
            customerName = customerName,
            delivery = delivery,
            destPoint = destPoint,
            riderPoint = riderPoint,
            distanceKm = distanceKm,
            etaMinutes = etaMinutes,
            onDismiss = { isFullScreen = false },
            onNavigateClick = { onNavigateClick(delivery) }
        )
    }
}

@Composable
private fun FullScreenDeliveryMapDialog(
    orderCode: String,
    customerName: String,
    delivery: OrderDelivery,
    destPoint: LatLng,
    riderPoint: LatLng?,
    distanceKm: Double?,
    etaMinutes: Int?,
    onDismiss: () -> Unit,
    onNavigateClick: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            DeliveryOsmMapSurface(
                destPoint = destPoint,
                riderPoint = riderPoint,
                customerName = customerName,
                delivery = delivery,
                distanceKm = distanceKm,
                etaMinutes = etaMinutes,
                isFullScreen = true,
                onToggleFullScreen = onDismiss,
                onNavigateClick = onNavigateClick,
                modifier = Modifier.fillMaxSize()
            )

            // Floating top header bar in full-screen mode
            Surface(
                shape = RoundedCornerShape(AppRadius.lg),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 1.dp,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$orderCode • $customerName",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = buildString {
                            if (delivery.area.isNotBlank()) append(delivery.area)
                            if (distanceKm != null) {
                                if (isNotEmpty()) append(" • ")
                                append(formatDistance(distanceKm))
                            }
                            if (etaMinutes != null) {
                                append(" (~$etaMinutes min)")
                            }
                        }.ifBlank { "${"%.5f".format(destPoint.latitude)}, ${"%.5f".format(destPoint.longitude)}" }
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FullscreenExit,
                            contentDescription = "Exit full screen",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Floating bottom address & navigation sheet in full-screen mode
            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                shadowElevation = 2.dp,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = AppSpacing.md, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = delivery.address,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!delivery.landmark.isNullOrBlank()) {
                        Text(
                            text = "Landmark: ${delivery.landmark}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AppButton(
                        text = "Start Turn-by-Turn Navigation",
                        onClick = onNavigateClick,
                        leadingIcon = Icons.Rounded.Navigation,
                        variant = AppButtonVariant.Primary
                    )
                }
            }
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun DeliveryOsmMapSurface(
    destPoint: LatLng,
    riderPoint: LatLng?,
    customerName: String,
    delivery: OrderDelivery,
    distanceKm: Double?,
    etaMinutes: Int?,
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    onNavigateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val primaryHex = String.format("#%06X", 0xFFFFFF and primaryArgb)
    val riderPinArgb = AndroidColor.parseColor("#16A34A")
    val destPinArgb = primaryArgb

    var cameraTick by remember { mutableIntStateOf(0) }
    var fitAllMode by remember { mutableStateOf(false) }
    var zoomDelta by remember { mutableIntStateOf(0) }
    var initializedCamera by remember { mutableStateOf(false) }

    val mapView = rememberCrispVectorMapView(destPoint, isFullScreen)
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
                .target(destPoint)
                .zoom(16.5)
                .build()

            map.setStyle(Style.Builder().fromUri(VECTOR_MAP_STYLE_URL)) { style ->
                style.addImage("route-pin-dest", createCrispPinBitmap(context, destPinArgb, 34f))
                style.addImage("route-pin-rider", createCrispRiderDotBitmap(context, riderPinArgb, "ME", 32f))

                style.addSource(GeoJsonSource("route-line-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("route-pins-src", FeatureCollection.fromFeatures(emptyList())))

                style.addLayer(
                    LineLayer("route-line-layer", "route-line-src").withProperties(
                        lineColor(primaryHex),
                        lineWidth(4.2f),
                        lineDasharray(arrayOf(2.4f, 1.8f)),
                        lineCap(Property.LINE_CAP_ROUND),
                        lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                style.addLayer(
                    SymbolLayer("route-pins-layer", "route-pins-src").withProperties(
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

    LaunchedEffect(destPoint, riderPoint, styleReady) {
        val map = mapRef ?: return@LaunchedEffect
        val style = if (styleReady) map.style else return@LaunchedEffect
        if (style == null || !style.isFullyLoaded) return@LaunchedEffect

        val hasDistance = riderPoint != null && haversineKm(riderPoint, destPoint) > 0.025
        val lineFeatures = if (hasDistance && riderPoint != null) {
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
        style.getSourceAs<GeoJsonSource>("route-line-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(lineFeatures))

        val pinFeatures = buildList {
            add(
                Feature.fromGeometry(Point.fromLngLat(destPoint.longitude, destPoint.latitude)).apply {
                    addStringProperty("icon", "route-pin-dest")
                    addStringProperty("anchor", Property.ICON_ANCHOR_BOTTOM)
                }
            )
            if (hasDistance && riderPoint != null) {
                add(
                    Feature.fromGeometry(Point.fromLngLat(riderPoint.longitude, riderPoint.latitude)).apply {
                        addStringProperty("icon", "route-pin-rider")
                        addStringProperty("anchor", Property.ICON_ANCHOR_CENTER)
                    }
                )
            }
        }
        style.getSourceAs<GeoJsonSource>("route-pins-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(pinFeatures))

        if (!initializedCamera) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(destPoint, 16.5))
            initializedCamera = true
        }
    }

    LaunchedEffect(cameraTick) {
        if (cameraTick > 0) {
            val map = mapRef ?: return@LaunchedEffect
            if (fitAllMode && riderPoint != null && haversineKm(riderPoint, destPoint) > 0.03) {
                val bounds = LatLngBounds.Builder().include(riderPoint).include(destPoint).build()
                runCatching {
                    map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100), 380)
                }.onFailure {
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(destPoint, 16.5), 350)
                }
            } else {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(destPoint, 16.5), 350)
            }
        }
    }

    LaunchedEffect(zoomDelta) {
        if (zoomDelta != 0) {
            val map = mapRef ?: return@LaunchedEffect
            if (zoomDelta > 0) map.animateCamera(CameraUpdateFactory.zoomIn(), 200)
            else map.animateCamera(CameraUpdateFactory.zoomOut(), 200)
            zoomDelta = 0
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )

        // Compact Card Overlays (when NOT in full-screen dialog)
        if (!isFullScreen) {
            // Top-left floating GPS / Distance pill
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(AppRadius.pill),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen)
                    )
                    Text(
                        text = if (distanceKm != null && etaMinutes != null) {
                            "${formatDistance(distanceKm)} • ~$etaMinutes min"
                        } else {
                            "GPS Pin • ${"%.4f".format(destPoint.latitude)}, ${"%.4f".format(destPoint.longitude)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Top-right Full-Screen button pill
            Surface(
                onClick = onToggleFullScreen,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shape = RoundedCornerShape(AppRadius.pill),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = "Full screen map",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Full Screen",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Bottom-left quick one-tap Navigate pill
            Surface(
                onClick = onNavigateClick,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(AppRadius.pill),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Navigation,
                        contentDescription = "Navigate",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Navigate",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Right-side map controls (Zoom +/-, Re-center, Fit Route)
        Column(
            modifier = Modifier
                .align(if (isFullScreen) Alignment.CenterEnd else Alignment.BottomEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isFullScreen) {
                MapFloatingControlButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Zoom in",
                    onClick = { zoomDelta = 1 }
                )
                MapFloatingControlButton(
                    icon = Icons.Rounded.Remove,
                    contentDescription = "Zoom out",
                    onClick = { zoomDelta = -1 }
                )
            }
            MapFloatingControlButton(
                icon = Icons.Rounded.MyLocation,
                contentDescription = "Center on delivery pin",
                onClick = {
                    fitAllMode = false
                    cameraTick++
                }
            )
            if (riderPoint != null) {
                MapFloatingControlButton(
                    icon = Icons.Rounded.CropFree,
                    contentDescription = "Fit route",
                    onClick = {
                        fitAllMode = true
                        cameraTick++
                    }
                )
            }
        }
    }
}

@Composable
private fun MapFloatingControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        shadowElevation = 1.dp,
        modifier = Modifier.size(38.dp)
    ) {
        FilledTonalIconButton(
            onClick = onClick,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

private fun haversineKm(a: LatLng, b: LatLng): Double {
    val r = 6371.0
    val dLat = Math.toRadians(b.latitude - a.latitude)
    val dLng = Math.toRadians(b.longitude - a.longitude)
    val lat1 = Math.toRadians(a.latitude)
    val lat2 = Math.toRadians(b.latitude)
    val h = sin(dLat / 2) * sin(dLat / 2) +
        cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
    return 2 * r * atan2(sqrt(h), sqrt(1 - h))
}

private fun formatDistance(km: Double): String =
    if (km < 1.0) "${(km * 1000).roundToInt()} m" else "${"%.1f".format(km)} km"
