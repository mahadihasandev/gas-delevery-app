package com.gasdelivery.app.feature.admin.presentation

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.VECTOR_MAP_STYLE_URL
import com.gasdelivery.app.core.designsystem.components.createCrispPinBitmap
import com.gasdelivery.app.core.designsystem.components.createCrispRiderDotBitmap
import com.gasdelivery.app.core.designsystem.components.rememberCrispVectorMapView
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.InfoBlue
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderOption
import com.gasdelivery.app.feature.location.service.LocationPermissionHelper
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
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
import org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.textAnchor
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textOffset
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class RankedRiderForOrder(
    val rider: AdminRiderOption,
    val distanceKm: Double?
)

fun haversineDispatchKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

fun formatDispatchDistance(km: Double): String =
    if (km < 1.0) "${(km * 1000).roundToInt()} m" else "${"%.1f".format(km)} km"

/**
 * Ranks all active delivery men by proximity to [order]'s customer GPS pin:
 * 1) On-duty delivery men with GPS (closest first)
 * 2) Off-duty delivery men with GPS (closest first)
 * 3) Delivery men without GPS (on-duty first, then fewest active orders)
 */
fun rankRidersForOrder(order: Order, riders: List<AdminRiderOption>): List<RankedRiderForOrder> {
    val custLat = order.delivery.lat
    val custLng = order.delivery.lng
    return riders
        .map { rider ->
            val dist = if (custLat != null && custLng != null && rider.lat != null && rider.lng != null) {
                haversineDispatchKm(custLat, custLng, rider.lat, rider.lng)
            } else {
                null
            }
            RankedRiderForOrder(rider = rider, distanceKm = dist)
        }
        .sortedWith(
            compareBy<RankedRiderForOrder>(
                {
                    when {
                        it.rider.isOnDuty && it.distanceKm != null -> 0
                        it.distanceKm != null -> 1
                        it.rider.isOnDuty -> 2
                        else -> 3
                    }
                },
                { it.distanceKm ?: Double.MAX_VALUE },
                { it.rider.activeOrdersCount },
                { it.rider.name }
            )
        )
}

fun closestRiderForOrder(order: Order, riders: List<AdminRiderOption>): RankedRiderForOrder? =
    rankRidersForOrder(order, riders).firstOrNull { it.distanceKm != null }

// ============================================================================
// MAP 1: GENERAL DISPATCH MAP (All Customers + All Delivery Men + Closest Lines)
// ============================================================================

@SuppressLint("ClickableViewAccessibility")
@Composable
fun AdminGeneralDispatchMap(
    orders: List<Order>,
    riders: List<AdminRiderOption>,
    canAssign: Boolean,
    onRefresh: () -> Unit,
    onAssignClick: (Order) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val primaryHex = String.format("#%06X", 0xFFFFFF and primaryArgb)
    val onlineArgb = AndroidColor.parseColor("#16A34A")
    val pendingOrderArgb = AndroidColor.parseColor("#D97706")
    val activeOrderArgb = AndroidColor.parseColor("#0284C7")
    val offlineArgb = AndroidColor.parseColor("#64748B")
    val dhakaDefault = remember { LatLng(23.8103, 90.4125) }

    val activeOrders = remember(orders) {
        orders.filter {
            it.status == OrderStatus.PENDING ||
                it.status == OrderStatus.ASSIGNED ||
                it.status == OrderStatus.OUT_FOR_DELIVERY
        }
    }
    val assignableOrders = remember(activeOrders) {
        activeOrders.filter { it.status == OrderStatus.PENDING || it.status == OrderStatus.ASSIGNED }
    }

    var selectedOrderCode by remember(activeOrders) {
        mutableStateOf(assignableOrders.firstOrNull()?.code ?: activeOrders.firstOrNull()?.code)
    }

    val mapView = rememberCrispVectorMapView("general_dispatch_map")
    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }
    var hasFittedOnce by remember { mutableStateOf(false) }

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
            map.cameraPosition = CameraPosition.Builder().target(dhakaDefault).zoom(13.5).build()

            map.setStyle(Style.Builder().fromUri(VECTOR_MAP_STYLE_URL)) { style ->
                style.addImage("disp-pin-pending", createCrispPinBitmap(context, pendingOrderArgb, 32f))
                style.addImage("disp-pin-active", createCrispPinBitmap(context, activeOrderArgb, 30f))
                style.addImage("disp-rider-online", createCrispRiderDotBitmap(context, onlineArgb, "ON", 32f))
                style.addImage("disp-rider-stale", createCrispRiderDotBitmap(context, primaryArgb, "DM", 32f))
                style.addImage("disp-rider-offline", createCrispRiderDotBitmap(context, offlineArgb, "OF", 28f))

                style.addSource(GeoJsonSource("disp-lines-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("disp-orders-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("disp-riders-src", FeatureCollection.fromFeatures(emptyList())))

                // Dashed closest-rider lines connecting pending/selected customer -> nearest delivery man
                style.addLayer(
                    LineLayer("disp-lines-layer", "disp-lines-src").withProperties(
                        lineColor(primaryHex),
                        lineWidth(3.0f),
                        lineOpacity(0.75f),
                        lineDasharray(arrayOf(2.2f, 1.8f)),
                        lineCap(Property.LINE_CAP_ROUND),
                        lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                style.addLayer(
                    SymbolLayer("disp-orders-layer", "disp-orders-src").withProperties(
                        iconImage(Expression.get("icon")),
                        iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                        textField(Expression.get("label")),
                        textSize(11f),
                        textColor("#0F2942"),
                        textHaloColor("#FFFFFF"),
                        textHaloWidth(1.9f),
                        textAnchor(Property.TEXT_ANCHOR_TOP),
                        textOffset(arrayOf(0f, 0.2f)),
                        textAllowOverlap(true)
                    )
                )
                style.addLayer(
                    SymbolLayer("disp-riders-layer", "disp-riders-src").withProperties(
                        iconImage(Expression.get("icon")),
                        iconAnchor(Property.ICON_ANCHOR_CENTER),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                        textField(Expression.get("label")),
                        textSize(11.5f),
                        textColor("#065F46"),
                        textHaloColor("#FFFFFF"),
                        textHaloWidth(2.0f),
                        textAnchor(Property.TEXT_ANCHOR_TOP),
                        textOffset(arrayOf(0f, 1.35f)),
                        textAllowOverlap(true)
                    )
                )
                styleReady = true
            }
        }
    }

    LaunchedEffect(activeOrders, riders, selectedOrderCode, styleReady) {
        val map = mapRef ?: return@LaunchedEffect
        val style = if (styleReady) map.style else return@LaunchedEffect
        if (style == null || !style.isFullyLoaded) return@LaunchedEffect

        val allPoints = mutableListOf<LatLng>()

        val orderFeatures = activeOrders.mapNotNull { order ->
            val lat = order.delivery.lat ?: return@mapNotNull null
            val lng = order.delivery.lng ?: return@mapNotNull null
            allPoints.add(LatLng(lat, lng))
            val iconId = if (order.status == OrderStatus.PENDING) "disp-pin-pending" else "disp-pin-active"
            Feature.fromGeometry(Point.fromLngLat(lng, lat)).apply {
                addStringProperty("icon", iconId)
                addStringProperty("label", "${order.customer.name.substringBefore(' ')} · ${order.code.takeLast(4)}")
            }
        }

        val riderFeatures = riders.mapNotNull { rider ->
            val lat = rider.lat ?: return@mapNotNull null
            val lng = rider.lng ?: return@mapNotNull null
            allPoints.add(LatLng(lat, lng))
            val iconId = when {
                rider.isOnDuty && rider.isFresh -> "disp-rider-online"
                rider.isOnDuty -> "disp-rider-stale"
                else -> "disp-rider-offline"
            }
            Feature.fromGeometry(Point.fromLngLat(lng, lat)).apply {
                addStringProperty("icon", iconId)
                addStringProperty("label", rider.name)
            }
        }

        // Draw dashed line from each pending order (and the selected order) to its closest delivery man
        val lineFeatures = activeOrders.mapNotNull { order ->
            if (order.status != OrderStatus.PENDING && order.code != selectedOrderCode) return@mapNotNull null
            val cLat = order.delivery.lat ?: return@mapNotNull null
            val cLng = order.delivery.lng ?: return@mapNotNull null
            val closest = closestRiderForOrder(order, riders) ?: return@mapNotNull null
            val rLat = closest.rider.lat ?: return@mapNotNull null
            val rLng = closest.rider.lng ?: return@mapNotNull null
            Feature.fromGeometry(
                LineString.fromLngLats(
                    listOf(Point.fromLngLat(cLng, cLat), Point.fromLngLat(rLng, rLat))
                )
            )
        }

        style.getSourceAs<GeoJsonSource>("disp-orders-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(orderFeatures))
        style.getSourceAs<GeoJsonSource>("disp-riders-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(riderFeatures))
        style.getSourceAs<GeoJsonSource>("disp-lines-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(lineFeatures))

        if (!hasFittedOnce && allPoints.isNotEmpty()) {
            hasFittedOnce = true
            fitPointsOnMap(map, allPoints, dhakaDefault, animate = false)
        }
    }

    val pinnedRidersCount = riders.count { it.lat != null && it.lng != null }
    val pinnedCustomersCount = activeOrders.count { it.delivery.lat != null && it.delivery.lng != null }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Legend / counts strip
        Surface(
            shape = RoundedCornerShape(AppRadius.md),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MapLegendDot(color = SuccessGreen, label = "ডেলিভারি ম্যান ($pinnedRidersCount)")
                    MapLegendDot(color = Color(0xFFD97706), label = "কাস্টমার ($pinnedCustomersCount)")
                }
                IconButton(onClick = onRefresh, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", modifier = Modifier.size(17.dp))
                }
            }
        }

        // General Vector Map
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevationDp = 0.dp,
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmallMapActionBtn(Icons.Rounded.Add, "Zoom in") {
                        mapRef?.animateCamera(CameraUpdateFactory.zoomIn(), 220)
                    }
                    SmallMapActionBtn(Icons.Rounded.Remove, "Zoom out") {
                        mapRef?.animateCamera(CameraUpdateFactory.zoomOut(), 220)
                    }
                    SmallMapActionBtn(Icons.Rounded.CropFree, "Fit all") {
                        val pts = buildList {
                            activeOrders.forEach { o ->
                                if (o.delivery.lat != null && o.delivery.lng != null) {
                                    add(LatLng(o.delivery.lat, o.delivery.lng))
                                }
                            }
                            riders.forEach { r ->
                                if (r.lat != null && r.lng != null) add(LatLng(r.lat, r.lng))
                            }
                        }
                        mapRef?.let { fitPointsOnMap(it, pts, dhakaDefault, animate = true) }
                    }
                }
            }
        }

        // Bottom horizontal strip of assignable customer orders with their closest delivery man
        if (assignableOrders.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(assignableOrders, key = { it.code }) { order ->
                    val isSelected = selectedOrderCode == order.code
                    val closest = remember(order, riders) { closestRiderForOrder(order, riders) }
                    AppCard(
                        onClick = {
                            selectedOrderCode = order.code
                            val lat = order.delivery.lat
                            val lng = order.delivery.lng
                            if (lat != null && lng != null) {
                                val pts = buildList {
                                    add(LatLng(lat, lng))
                                    closest?.rider?.let { r ->
                                        if (r.lat != null && r.lng != null) add(LatLng(r.lat, r.lng))
                                    }
                                }
                                mapRef?.let { fitPointsOnMap(it, pts, LatLng(lat, lng), animate = true) }
                            }
                        },
                        elevationDp = 0.dp,
                        borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier.width(248.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.customer.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = order.code.takeLast(7),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = listOf(order.delivery.area, order.delivery.address)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NearMe,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (closest != null && closest.distanceKm != null) {
                                        "কাছে: ${closest.rider.name} (${formatDispatchDistance(closest.distanceKm)})"
                                    } else {
                                        "GPS পিন নেই"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (closest != null) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (canAssign) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    onClick = { onAssignClick(order) },
                                    shape = RoundedCornerShape(AppRadius.pill),
                                    color = SuccessGreen.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "অ্যাসাইন",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// MAP 2: CUSTOMER ASSIGN MAP (Shown inside Assign Sheet — Customer + Nearby Riders)
// ============================================================================

@SuppressLint("ClickableViewAccessibility")
@Composable
fun AdminAssignOrderMapCard(
    order: Order,
    rankedRiders: List<RankedRiderForOrder>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val primaryHex = String.format("#%06X", 0xFFFFFF and primaryArgb)
    val customerArgb = AndroidColor.parseColor("#E65100")
    val closestRiderArgb = AndroidColor.parseColor("#16A34A")
    val otherRiderArgb = AndroidColor.parseColor("#0284C7")
    val offlineRiderArgb = AndroidColor.parseColor("#64748B")

    val custLat = order.delivery.lat
    val custLng = order.delivery.lng

    if (custLat == null || custLng == null) {
        Surface(
            shape = RoundedCornerShape(AppRadius.md),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "কাস্টমারের GPS পিন সংরক্ষিত নেই",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = listOf(order.delivery.area, order.delivery.address)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        return
    }

    val customerPoint = remember(custLat, custLng) { LatLng(custLat, custLng) }
    val closestWithGps = remember(rankedRiders) { rankedRiders.firstOrNull { it.distanceKm != null } }

    val mapView = rememberCrispVectorMapView("assign_map_${order.code}")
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
            map.cameraPosition = CameraPosition.Builder().target(customerPoint).zoom(16.0).build()

            map.setStyle(Style.Builder().fromUri(VECTOR_MAP_STYLE_URL)) { style ->
                style.addImage("assign-pin-customer", createCrispPinBitmap(context, customerArgb, 36f))
                style.addImage("assign-rider-closest", createCrispRiderDotBitmap(context, closestRiderArgb, "★", 34f))
                style.addImage("assign-rider-on", createCrispRiderDotBitmap(context, otherRiderArgb, "ON", 30f))
                style.addImage("assign-rider-off", createCrispRiderDotBitmap(context, offlineRiderArgb, "OF", 26f))

                style.addSource(GeoJsonSource("assign-line-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("assign-riders-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("assign-customer-src", FeatureCollection.fromFeatures(emptyList())))

                style.addLayer(
                    LineLayer("assign-line-layer", "assign-line-src").withProperties(
                        lineColor(primaryHex),
                        lineWidth(3.5f),
                        lineDasharray(arrayOf(2.2f, 1.8f)),
                        lineCap(Property.LINE_CAP_ROUND),
                        lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                style.addLayer(
                    SymbolLayer("assign-riders-layer", "assign-riders-src").withProperties(
                        iconImage(Expression.get("icon")),
                        iconAnchor(Property.ICON_ANCHOR_CENTER),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                        textField(Expression.get("label")),
                        textSize(11f),
                        textColor("#065F46"),
                        textHaloColor("#FFFFFF"),
                        textHaloWidth(1.9f),
                        textAnchor(Property.TEXT_ANCHOR_TOP),
                        textOffset(arrayOf(0f, 1.35f)),
                        textAllowOverlap(true)
                    )
                )
                style.addLayer(
                    SymbolLayer("assign-customer-layer", "assign-customer-src").withProperties(
                        iconImage("assign-pin-customer"),
                        iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                        textField(Expression.get("label")),
                        textSize(12f),
                        textColor("#B45309"),
                        textHaloColor("#FFFFFF"),
                        textHaloWidth(2.0f),
                        textAnchor(Property.TEXT_ANCHOR_TOP),
                        textOffset(arrayOf(0f, 0.25f)),
                        textAllowOverlap(true)
                    )
                )
                styleReady = true
            }
        }
    }

    LaunchedEffect(customerPoint, rankedRiders, styleReady) {
        val map = mapRef ?: return@LaunchedEffect
        val style = if (styleReady) map.style else return@LaunchedEffect
        if (style == null || !style.isFullyLoaded) return@LaunchedEffect

        val custFeature = Feature.fromGeometry(Point.fromLngLat(custLng, custLat)).apply {
            addStringProperty("label", "কাস্টমার: ${order.customer.name.substringBefore(' ')}")
        }
        style.getSourceAs<GeoJsonSource>("assign-customer-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(listOf(custFeature)))

        val riderFeatures = rankedRiders.mapNotNull { entry ->
            val rLat = entry.rider.lat ?: return@mapNotNull null
            val rLng = entry.rider.lng ?: return@mapNotNull null
            val isClosest = closestWithGps?.rider?.id == entry.rider.id
            val iconId = when {
                isClosest -> "assign-rider-closest"
                entry.rider.isOnDuty -> "assign-rider-on"
                else -> "assign-rider-off"
            }
            val distSuffix = entry.distanceKm?.let { " (${formatDispatchDistance(it)})" }.orEmpty()
            Feature.fromGeometry(Point.fromLngLat(rLng, rLat)).apply {
                addStringProperty("icon", iconId)
                addStringProperty("label", "${entry.rider.name}$distSuffix")
            }
        }
        style.getSourceAs<GeoJsonSource>("assign-riders-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(riderFeatures))

        val lineFeatures = closestWithGps?.let { best ->
            val rLat = best.rider.lat
            val rLng = best.rider.lng
            if (rLat != null && rLng != null) {
                listOf(
                    Feature.fromGeometry(
                        LineString.fromLngLats(
                            listOf(Point.fromLngLat(custLng, custLat), Point.fromLngLat(rLng, rLat))
                        )
                    )
                )
            } else emptyList()
        }.orEmpty()
        style.getSourceAs<GeoJsonSource>("assign-line-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(lineFeatures))

        // Focus on Customer + Closest Delivery Man so admin immediately sees where the customer is
        val focusPts = buildList {
            add(customerPoint)
            closestWithGps?.rider?.let { r ->
                if (r.lat != null && r.lng != null) add(LatLng(r.lat, r.lng))
            }
        }
        fitPointsOnMap(map, focusPts, customerPoint, animate = false)
    }

    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .height(225.dp),
        elevationDp = 0.dp,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

            // Top-left customer address pill
            Surface(
                shape = RoundedCornerShape(AppRadius.pill),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = order.delivery.area.ifBlank { order.delivery.address },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom-right quick controls: Zoom +/- , Customer focus, Fit Customer + Riders
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                SmallMapActionBtn(Icons.Rounded.Add, "Zoom in") {
                    mapRef?.animateCamera(CameraUpdateFactory.zoomIn(), 200)
                }
                SmallMapActionBtn(Icons.Rounded.Remove, "Zoom out") {
                    mapRef?.animateCamera(CameraUpdateFactory.zoomOut(), 200)
                }
                SmallMapActionBtn(Icons.Rounded.MyLocation, "Focus customer") {
                    mapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(customerPoint, 16.5), 280)
                }
                SmallMapActionBtn(Icons.Rounded.CropFree, "Fit all") {
                    val pts = buildList {
                        add(customerPoint)
                        rankedRiders.forEach { r ->
                            if (r.rider.lat != null && r.rider.lng != null) add(LatLng(r.rider.lat, r.rider.lng))
                        }
                    }
                    mapRef?.let { fitPointsOnMap(it, pts, customerPoint, animate = true) }
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SmallMapActionBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        shadowElevation = 2.dp,
        modifier = Modifier.size(34.dp)
    ) {
        IconButton(onClick = onClick, modifier = Modifier.fillMaxSize()) {
            Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(18.dp))
        }
    }
}

private fun fitPointsOnMap(
    map: MapLibreMap,
    points: List<LatLng>,
    fallback: LatLng,
    animate: Boolean
) {
    if (points.isEmpty()) {
        val update = CameraUpdateFactory.newLatLngZoom(fallback, 14.5)
        if (animate) map.animateCamera(update, 300) else map.moveCamera(update)
        return
    }
    if (points.size == 1) {
        val update = CameraUpdateFactory.newLatLngZoom(points.first(), 16.0)
        if (animate) map.animateCamera(update, 300) else map.moveCamera(update)
        return
    }
    val bounds = LatLngBounds.Builder().includes(points).build()
    runCatching {
        val update = CameraUpdateFactory.newLatLngBounds(bounds, 84)
        if (animate) map.animateCamera(update, 320) else map.moveCamera(update)
    }.onFailure {
        val update = CameraUpdateFactory.newLatLngZoom(fallback, 15.0)
        if (animate) map.animateCamera(update, 300) else map.moveCamera(update)
    }
}

// ============================================================================
// MANUAL RIDER MAP LOCATION PICKER SHEET (Uber/Pathao-style center pin + tap)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("MissingPermission", "ClickableViewAccessibility")
@Composable
fun AdminSetRiderLocationSheet(
    riderId: Long,
    riderName: String,
    initialLat: Double?,
    initialLng: Double?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (lat: Double, lng: Double) -> Unit
) {
    val context = LocalContext.current
    val startPoint = remember(riderId, initialLat, initialLng) {
        if (initialLat != null && initialLng != null) LatLng(initialLat, initialLng)
        else LatLng(23.8915, 90.3210) // Ashulia / Savar default
    }

    var selectedPoint by remember(riderId) { mutableStateOf(startPoint) }
    var resolvedAddress by remember(riderId) { mutableStateOf<String?>(null) }
    var isFetchingMyGps by remember { mutableStateOf(false) }
    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    val mapView = rememberCrispVectorMapView("manual_rider_pin_$riderId")

    fun moveToAdminCurrentGps() {
        isFetchingMyGps = true
        val client = LocationServices.getFusedLocationProviderClient(context)
        val token = CancellationTokenSource()
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, token.token)
            .addOnSuccessListener { loc ->
                isFetchingMyGps = false
                if (loc != null) {
                    val pt = LatLng(loc.latitude, loc.longitude)
                    selectedPoint = pt
                    mapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(pt, 17.0), 320)
                }
            }
            .addOnFailureListener { isFetchingMyGps = false }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) moveToAdminCurrentGps()
    }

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
                .target(startPoint)
                .zoom(if (initialLat != null) 16.5 else 14.5)
                .build()

            map.setStyle(Style.Builder().fromUri(VECTOR_MAP_STYLE_URL))

            map.addOnCameraIdleListener {
                val target = map.cameraPosition.target
                if (target != null) {
                    selectedPoint = target
                }
            }

            map.addOnMapClickListener { clicked ->
                selectedPoint = clicked
                map.animateCamera(CameraUpdateFactory.newLatLng(clicked), 260)
                true
            }
        }
    }

    // Reverse-geocode human-readable area name whenever pin settles
    LaunchedEffect(selectedPoint) {
        resolvedAddress = withContext(Dispatchers.IO) {
            runCatching {
                @Suppress("DEPRECATION")
                val list = Geocoder(context, Locale.getDefault())
                    .getFromLocation(selectedPoint.latitude, selectedPoint.longitude, 1)
                val addr = list?.firstOrNull()
                addr?.getAddressLine(0)?.takeIf { it.isNotBlank() }
                    ?: listOfNotNull(addr?.subLocality, addr?.locality, addr?.subAdminArea)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                        .takeIf { it.isNotBlank() }
            }.getOrNull()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditLocationAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "লোকেশন পিন করুন — $riderName",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ম্যাপ সরান অথবা যেকোনো জায়গায় ট্যাপ করে পিন বসান",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive Vector Map with fixed center crosshair pin
            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(315.dp),
                elevationDp = 0.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

                    // Fixed center teardrop pin (Uber/Pathao style)
                    Box(
                        modifier = Modifier.align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = 2.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.28f))
                        )
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Selected pin",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .offset(y = (-18).dp)
                                .size(42.dp)
                        )
                    }

                    // Top-left 1-tap "Use My GPS" pill (handy when delivery man is at shop/depot)
                    Surface(
                        onClick = {
                            if (LocationPermissionHelper.hasAnyLocation(context)) {
                                moveToAdminCurrentGps()
                            } else {
                                gpsPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        shape = RoundedCornerShape(AppRadius.pill),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isFetchingMyGps) "খোঁজা হচ্ছে..." else "আমার GPS নিন",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Bottom-right Zoom +/- buttons
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SmallMapActionBtn(Icons.Rounded.Add, "Zoom in") {
                            mapRef?.animateCamera(CameraUpdateFactory.zoomIn(), 200)
                        }
                        SmallMapActionBtn(Icons.Rounded.Remove, "Zoom out") {
                            mapRef?.animateCamera(CameraUpdateFactory.zoomOut(), 200)
                        }
                    }
                }
            }

            // Live resolved address + coordinates summary
            Surface(
                shape = RoundedCornerShape(AppRadius.md),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = resolvedAddress ?: "নির্বাচিত অবস্থান (Pinned Location)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${"%.5f".format(selectedPoint.latitude)}, ${"%.5f".format(selectedPoint.longitude)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AppButton(
                text = "এই লোকেশন সেভ করুন (Save Pin)",
                isLoading = isSaving,
                leadingIcon = Icons.Rounded.EditLocationAlt,
                variant = AppButtonVariant.Success,
                onClick = { onConfirm(selectedPoint.latitude, selectedPoint.longitude) }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
