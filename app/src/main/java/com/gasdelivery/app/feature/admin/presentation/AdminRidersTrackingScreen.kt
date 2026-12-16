package com.gasdelivery.app.feature.admin.presentation

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppSegmentedControl
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.components.VECTOR_MAP_STYLE_URL
import com.gasdelivery.app.core.designsystem.components.createCrispPinBitmap
import com.gasdelivery.app.core.designsystem.components.createCrispRiderDotBitmap
import com.gasdelivery.app.core.designsystem.components.rememberCrispVectorMapView
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderItem
import com.gasdelivery.app.feature.admin.domain.model.AdminTrackingPayload
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconAnchor
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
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
import org.maplibre.geojson.Point

@Composable
fun AdminRidersTrackingScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var settleTarget by remember { mutableStateOf<AdminRiderItem?>(null) }
    var settleNotes by remember { mutableStateOf("") }
    var pinTargetRider by remember { mutableStateOf<Triple<Long, String, Pair<Double?, Double?>>?>(null) }

    LaunchedEffect(state.ridersMode) {
        when (state.ridersMode) {
            AdminRidersMode.LIST -> {
                if (state.riders.isEmpty()) onEvent(AdminDashboardEvent.RefreshRiders)
            }
            AdminRidersMode.MAP -> {
                while (isActive) {
                    onEvent(AdminDashboardEvent.RefreshTracking)
                    delay(15_000L)
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        val availableModes = buildList {
            if (state.hasPermission("riders.view")) add(AdminRidersMode.LIST)
            if (state.hasPermission("tracking.view")) add(AdminRidersMode.MAP)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (availableModes.isNotEmpty()) {
                AppSegmentedControl(
                    options = availableModes,
                    selected = if (state.ridersMode in availableModes) state.ridersMode else availableModes.first(),
                    onSelect = { onEvent(AdminDashboardEvent.SelectRidersMode(it)) },
                    labelProvider = { mode ->
                        when (mode) {
                            AdminRidersMode.LIST -> "রাইডার ও ক্যাশ"
                            AdminRidersMode.MAP -> "লাইভ ম্যাপ (GPS)"
                        }
                    },
                    iconProvider = { mode ->
                        when (mode) {
                            AdminRidersMode.LIST -> Icons.Rounded.LocalShipping
                            AdminRidersMode.MAP -> Icons.Rounded.Map
                        }
                    },
                    height = 38.dp,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            IconButton(
                onClick = {
                    if (state.ridersMode == AdminRidersMode.LIST) {
                        onEvent(AdminDashboardEvent.RefreshRiders)
                    } else {
                        onEvent(AdminDashboardEvent.RefreshTracking)
                    }
                },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        }

        if (state.ridersMode == AdminRidersMode.LIST) {
            StateContent(
                isLoading = state.isLoadingRiders,
                errorMessage = if (state.riders.isEmpty()) state.ridersError?.asString() else null,
                isEmpty = state.riders.isEmpty(),
                emptyIcon = Icons.Rounded.LocalShipping,
                emptyTitle = "কোনো রাইডার নেই",
                emptyMessage = "সক্রিয় ডেলিভারি ম্যান যুক্ত হলে এখানে দেখাবে।",
                onRetry = { onEvent(AdminDashboardEvent.RefreshRiders) },
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = AppSpacing.md, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.riders, key = { it.id }) { rider ->
                        AdminRiderCard(
                            rider = rider,
                            hideAmounts = state.hideAmounts,
                            isSettling = state.settlingRiderId == rider.id,
                            isPinning = state.pinningRiderId == rider.id,
                            canSettle = state.hasPermission("riders.settle_cash") && rider.cashInHand > 0.0,
                            onCall = { phone ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                }
                            },
                            onSetLocationClick = {
                                pinTargetRider = Triple(rider.id, rider.name, rider.lat to rider.lng)
                            },
                            onSettleClick = {
                                settleNotes = ""
                                settleTarget = rider
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        } else {
            StateContent(
                isLoading = state.isLoadingTracking,
                errorMessage = if (state.tracking == null) state.trackingError?.asString() else null,
                onRetry = { onEvent(AdminDashboardEvent.RefreshTracking) },
                modifier = Modifier.weight(1f)
            ) {
                val tracking = state.tracking ?: return@StateContent
                AdminLiveFleetMap(
                    tracking = tracking,
                    onPinRiderClick = { id, name, lat, lng ->
                        pinTargetRider = Triple(id, name, lat to lng)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = AppSpacing.md, vertical = 4.dp)
                )
            }
        }
    }

    val pinTarget = pinTargetRider
    if (pinTarget != null) {
        AdminSetRiderLocationSheet(
            riderId = pinTarget.first,
            riderName = pinTarget.second,
            initialLat = pinTarget.third.first,
            initialLng = pinTarget.third.second,
            isSaving = state.pinningRiderId == pinTarget.first,
            onDismiss = { pinTargetRider = null },
            onConfirm = { lat, lng ->
                val id = pinTarget.first
                pinTargetRider = null
                onEvent(AdminDashboardEvent.SetRiderLocation(id, lat, lng))
            }
        )
    }

    val target = settleTarget
    if (target != null) {
        AlertDialog(
            onDismissRequest = { settleTarget = null },
            title = { Text("ক্যাশ সেটেল করুন (${target.name})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "হাতে থাকা ক্যাশ: ${Formatters.formatCurrency(target.cashInHand)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = settleNotes,
                        onValueChange = { settleNotes = it },
                        label = { Text("নোট (ঐচ্ছিক)") },
                        placeholder = { Text("যেমন: অফিসে ক্যাশ বুঝে নেওয়া হয়েছে") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = target.id
                        val notes = settleNotes.trim().takeIf { it.isNotBlank() }
                        settleTarget = null
                        onEvent(AdminDashboardEvent.SettleRiderCash(id, notes))
                    }
                ) {
                    Text("নিশ্চিত করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { settleTarget = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun AdminRiderCard(
    rider: AdminRiderItem,
    hideAmounts: Boolean,
    isSettling: Boolean,
    isPinning: Boolean,
    canSettle: Boolean,
    onCall: (String) -> Unit,
    onSetLocationClick: () -> Unit,
    onSettleClick: () -> Unit
) {
    AppCard(contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (rider.isOnDuty) SuccessGreen else MaterialTheme.colorScheme.outline)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rider.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${if (rider.isOnDuty) "অন-ডিউটি" else "অফলাইন"} · ${rider.activeOrdersCount}টি অর্ডার · ${rider.lastSeenHuman}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!rider.phone.isNullOrBlank()) {
                IconButton(onClick = { onCall(rider.phone) }) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call rider",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "হাতে ক্যাশ: ${if (hideAmounts) "৳ ••••" else Formatters.formatCurrency(rider.cashInHand)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppButton(
                text = if (rider.lat == null) "লোকেশন পিন দিন" else "লোকেশন পরিবর্তন",
                onClick = onSetLocationClick,
                isLoading = isPinning,
                leadingIcon = Icons.Rounded.EditLocationAlt,
                variant = AppButtonVariant.Outlined,
                modifier = Modifier.weight(1f)
            )
            if (canSettle) {
                AppButton(
                    text = "সেটেল করুন",
                    onClick = onSettleClick,
                    isLoading = isSettling,
                    fillWidth = false,
                    variant = AppButtonVariant.Success
                )
            }
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun AdminLiveFleetMap(
    tracking: AdminTrackingPayload,
    onPinRiderClick: (id: Long, name: String, lat: Double?, lng: Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val onlineArgb = AndroidColor.parseColor("#16A34A")
    val orderArgb = AndroidColor.parseColor("#0284C7")
    val offlineArgb = AndroidColor.parseColor("#64748B")
    val defaultCenter = remember { LatLng(23.8103, 90.4125) }

    val mapView = rememberCrispVectorMapView()
    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }
    var hasCenteredOnce by remember { mutableStateOf(false) }
    var lastFocusPoint by remember { mutableStateOf<LatLng?>(null) }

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
                .target(defaultCenter)
                .zoom(14.5)
                .build()

            map.setStyle(Style.Builder().fromUri(VECTOR_MAP_STYLE_URL)) { style ->
                style.addImage("admin-pin-order", createCrispPinBitmap(context, orderArgb, 30f))
                style.addImage("admin-pin-online", createCrispRiderDotBitmap(context, onlineArgb, "ON", 32f))
                style.addImage("admin-pin-stale", createCrispRiderDotBitmap(context, primaryArgb, "RD", 32f))
                style.addImage("admin-pin-offline", createCrispRiderDotBitmap(context, offlineArgb, "OF", 30f))

                style.addSource(GeoJsonSource("admin-orders-src", FeatureCollection.fromFeatures(emptyList())))
                style.addSource(GeoJsonSource("admin-riders-src", FeatureCollection.fromFeatures(emptyList())))

                style.addLayer(
                    SymbolLayer("admin-orders-layer", "admin-orders-src").withProperties(
                        iconImage("admin-pin-order"),
                        iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                        textField(Expression.get("label")),
                        textSize(11f),
                        textColor("#0F2942"),
                        textHaloColor("#FFFFFF"),
                        textHaloWidth(1.8f),
                        textAnchor(Property.TEXT_ANCHOR_TOP),
                        textOffset(arrayOf(0f, 0.25f)),
                        textAllowOverlap(true)
                    )
                )
                style.addLayer(
                    SymbolLayer("admin-riders-layer", "admin-riders-src").withProperties(
                        iconImage(Expression.get("icon")),
                        iconAnchor(Property.ICON_ANCHOR_CENTER),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                        textField(Expression.get("label")),
                        textSize(12f),
                        textColor("#0F2942"),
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

    LaunchedEffect(tracking, styleReady) {
        val map = mapRef ?: return@LaunchedEffect
        val style = if (styleReady) map.style else return@LaunchedEffect
        if (style == null || !style.isFullyLoaded) return@LaunchedEffect

        var focusPoint: LatLng? = null

        val orderFeatures = tracking.orders.mapNotNull { order ->
            val lat = order.lat ?: return@mapNotNull null
            val lng = order.lng ?: return@mapNotNull null
            val pt = LatLng(lat, lng)
            if (focusPoint == null) focusPoint = pt
            Feature.fromGeometry(Point.fromLngLat(lng, lat)).apply {
                addStringProperty("label", order.code)
            }
        }

        val riderFeatures = tracking.riders.mapNotNull { rider ->
            val lat = rider.lat ?: return@mapNotNull null
            val lng = rider.lng ?: return@mapNotNull null
            val pt = LatLng(lat, lng)
            if (rider.isOnDuty || focusPoint == null) focusPoint = pt
            val iconId = when {
                rider.isOnDuty && rider.isFresh -> "admin-pin-online"
                rider.isOnDuty -> "admin-pin-stale"
                else -> "admin-pin-offline"
            }
            Feature.fromGeometry(Point.fromLngLat(lng, lat)).apply {
                addStringProperty("icon", iconId)
                addStringProperty("label", rider.name)
            }
        }

        style.getSourceAs<GeoJsonSource>("admin-orders-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(orderFeatures))
        style.getSourceAs<GeoJsonSource>("admin-riders-src")
            ?.setGeoJson(FeatureCollection.fromFeatures(riderFeatures))

        lastFocusPoint = focusPoint
        if (!hasCenteredOnce && focusPoint != null) {
            hasCenteredOnce = true
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(focusPoint, 15.0))
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val onlineCount = tracking.riders.count { it.isOnDuty }
        val pinnedCount = tracking.riders.count { it.lat != null && it.lng != null }
        Surface(
            shape = RoundedCornerShape(AppRadius.md),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "অন-ডিউটি: $onlineCount · জিপিএস পিন: $pinnedCount",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "সক্রিয় অর্ডার: ${tracking.orders.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                // Floating crisp zoom & recenter controls
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        shadowElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = {
                                mapRef?.animateCamera(CameraUpdateFactory.zoomIn(), 220)
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Zoom in", modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        shadowElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = {
                                mapRef?.animateCamera(CameraUpdateFactory.zoomOut(), 220)
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        shadowElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = {
                                val target = lastFocusPoint ?: defaultCenter
                                mapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 15.5), 300)
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                Icons.Rounded.MyLocation,
                                contentDescription = "Recenter",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick-tap bar under the Live Map to pin/move any delivery man's location in 1 tap
        if (tracking.riders.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 6.dp)
            ) {
                items(tracking.riders, key = { it.id }) { r ->
                    FilterChip(
                        selected = false,
                        onClick = { onPinRiderClick(r.id, r.name, r.lat, r.lng) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.EditLocationAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (r.lat == null) "${r.name} (পিন দিন)" else "${r.name} পিন",
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
