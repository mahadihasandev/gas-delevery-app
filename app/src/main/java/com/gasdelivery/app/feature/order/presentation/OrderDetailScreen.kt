package com.gasdelivery.app.feature.order.presentation

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.components.OrderListSkeleton
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.DeliveredEmeraldContainerLight
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.location.service.LocationPermissionHelper
import com.gasdelivery.app.feature.location.service.LocationTrackingService
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderDelivery
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.presentation.components.CustomerContactCard
import com.gasdelivery.app.feature.order.presentation.components.DeliverOrderBottomSheet
import com.gasdelivery.app.feature.order.presentation.components.DeliveryAddressCard
import com.gasdelivery.app.feature.order.presentation.components.DeliveryRouteMapCard
import com.gasdelivery.app.feature.order.presentation.components.OrderItemsCard
import com.gasdelivery.app.feature.order.presentation.components.OrderNotesCard
import com.gasdelivery.app.feature.order.presentation.components.OrderPaymentInfoCard
import com.gasdelivery.app.feature.order.presentation.components.OrderStatusHeaderCard
import com.gasdelivery.app.feature.order.presentation.components.OrderTimelineCard
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

@Composable
fun OrderDetailScreen(
    orderCode: String,
    appContainer: AppContainer,
    onNavigateBack: () -> Unit,
    onDeliveredSuccess: (String) -> Unit,
    viewModel: OrderDetailViewModel = viewModel(
        key = "order_detail_$orderCode",
        factory = viewModelFactory {
            OrderDetailViewModel(
                orderCode = orderCode,
                orderRepository = appContainer.orderRepository
            )
        }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var riderLat by remember { mutableStateOf<Double?>(null) }
    var riderLng by remember { mutableStateOf<Double?>(null) }

    @SuppressLint("MissingPermission")
    LaunchedEffect(Unit) {
        if (LocationPermissionHelper.hasAnyLocation(context)) {
            runCatching {
                LocationServices.getFusedLocationProviderClient(context).lastLocation
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            riderLat = loc.latitude
                            riderLng = loc.longitude
                        }
                    }
            }
        }
    }

    LaunchedEffect(orderCode) {
        viewModel.onEvent(OrderDetailEvent.LoadOrder)
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is OrderDetailEffect.ShowMessage -> {
                    val resolved = resolveUiText(context, effect.message)
                    appContainer.toastManager.success(resolved)
                }

                is OrderDetailEffect.CompleteAndReturn -> {
                    val resolved = resolveUiText(context, effect.message)
                    onDeliveredSuccess(resolved)
                }

                OrderDetailEffect.EnsureLocationTrackingStarted -> {
                    LocationTrackingService.start(context)
                    appContainer.sessionManager.cachedRider.value?.let { cached ->
                        if (!cached.isOnDuty) {
                            appContainer.sessionManager.updateRider(cached.copy(isOnDuty = true))
                        }
                    }
                }
            }
        }
    }

    val resolvedError = state.errorMessage?.let { resolveUiText(context, it) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = state.order?.code ?: stringResource(R.string.order_detail_title),
                onNavigateBack = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            val order = state.order
            if (order != null &&
                !state.showDeliverySuccessOverlay &&
                (order.status == OrderStatus.ASSIGNED || order.status == OrderStatus.OUT_FOR_DELIVERY)
            ) {
                OrderPrimaryActionBar(
                    order = order,
                    isStartingDelivery = state.isStartingDelivery,
                    onStartDelivery = { viewModel.onEvent(OrderDetailEvent.StartDeliveryClicked) },
                    onOpenDeliverSheet = { viewModel.onEvent(OrderDetailEvent.OpenDeliverSheet) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            StateContent(
                isLoading = state.isLoading,
                errorMessage = resolvedError,
                onRetry = { viewModel.onEvent(OrderDetailEvent.LoadOrder) },
                loadingContent = {
                    Column(modifier = Modifier.padding(AppSpacing.md)) {
                        OrderListSkeleton(itemCount = 3)
                    }
                }
            ) {
                val order = state.order
                if (order != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = AppSpacing.md,
                            end = AppSpacing.md,
                            top = 10.dp,
                            bottom = AppSpacing.lg
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "header") {
                            OrderStatusHeaderCard(order = order)
                        }

                        if (order.delivery.lat != null && order.delivery.lng != null) {
                            item(key = "route_map") {
                                DeliveryRouteMapCard(
                                    orderCode = order.code,
                                    customerName = order.customer.name,
                                    delivery = order.delivery,
                                    riderLat = riderLat,
                                    riderLng = riderLng,
                                    onNavigateClick = { delivery ->
                                        if (!openNavigationMaps(context, delivery)) {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    context.getString(R.string.order_no_maps_app)
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        item(key = "delivery") {
                            DeliveryAddressCard(
                                delivery = order.delivery,
                                onNavigateClick = { delivery ->
                                    if (!openNavigationMaps(context, delivery)) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                context.getString(R.string.order_no_maps_app)
                                            )
                                        }
                                    }
                                }
                            )
                        }

                        item(key = "customer") {
                            CustomerContactCard(
                                customer = order.customer,
                                onCallClick = { phone ->
                                    if (!dialCustomer(context, phone)) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                context.getString(R.string.order_no_dialer)
                                            )
                                        }
                                    }
                                }
                            )
                        }

                        item(key = "items") {
                            OrderItemsCard(order = order)
                        }

                        if (!order.notes.isNullOrBlank() || !order.riderNotes.isNullOrBlank()) {
                            item(key = "notes") {
                                OrderNotesCard(
                                    adminNotes = order.notes,
                                    riderNotes = order.riderNotes
                                )
                            }
                        }

                        if (order.payment != null) {
                            item(key = "payment") {
                                OrderPaymentInfoCard(payment = order.payment)
                            }
                        }

                        item(key = "timeline") {
                            OrderTimelineCard(
                                timeline = order.timeline,
                                status = order.status
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = state.showDeliverySuccessOverlay,
                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                DeliverySuccessOverlay()
            }
        }
    }

    val currentOrder = state.order
    if (currentOrder != null && state.deliverSheet.isVisible) {
        DeliverOrderBottomSheet(
            order = currentOrder,
            state = state.deliverSheet,
            onDismiss = { viewModel.onEvent(OrderDetailEvent.DismissDeliverSheet) },
            onPaymentMethodSelect = { method ->
                viewModel.onEvent(OrderDetailEvent.PaymentMethodSelected(method))
            },
            onAmountChange = { viewModel.onEvent(OrderDetailEvent.AmountChanged(it)) },
            onTrxIdChange = { viewModel.onEvent(OrderDetailEvent.BkashTrxIdChanged(it)) },
            onSenderChange = { viewModel.onEvent(OrderDetailEvent.BkashSenderChanged(it)) },
            onIncrementCylinders = { viewModel.onEvent(OrderDetailEvent.IncrementEmptyCylinders) },
            onDecrementCylinders = { viewModel.onEvent(OrderDetailEvent.DecrementEmptyCylinders) },
            onNotesChange = { viewModel.onEvent(OrderDetailEvent.RiderNotesChanged(it)) },
            onConfirm = { viewModel.onEvent(OrderDetailEvent.ConfirmDeliveryClicked) }
        )
    }
}

@Composable
private fun OrderPrimaryActionBar(
    order: Order,
    isStartingDelivery: Boolean,
    onStartDelivery: () -> Unit,
    onOpenDeliverSheet: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        tonalElevation = 0.dp,
        shadowElevation = 2.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.md, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (order.status) {
                OrderStatus.ASSIGNED -> {
                    Text(
                        text = "Accept this assignment to start live GPS tracking",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AppButton(
                        text = stringResource(R.string.order_action_start_delivery),
                        onClick = onStartDelivery,
                        isLoading = isStartingDelivery,
                        leadingIcon = Icons.Rounded.LocalShipping,
                        variant = AppButtonVariant.Success
                    )
                }

                OrderStatus.OUT_FOR_DELIVERY -> {
                    Text(
                        text = "Hand over cylinder & log cash/bKash payment to complete",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AppButton(
                        text = stringResource(R.string.order_action_deliver_collect),
                        onClick = onOpenDeliverSheet,
                        leadingIcon = Icons.Rounded.Payments,
                        variant = AppButtonVariant.Success
                    )
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun DeliverySuccessOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.94f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(DeliveredEmeraldContainerLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(modifier = Modifier.height(AppSpacing.md))
            Text(
                text = stringResource(R.string.deliver_success_banner),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

private fun dialCustomer(context: Context, phone: String): Boolean {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

private fun openNavigationMaps(context: Context, delivery: OrderDelivery): Boolean {
    val addressQuery = listOfNotNull(
        delivery.address.takeIf { it.isNotBlank() },
        delivery.area.takeIf { it.isNotBlank() }
    ).joinToString(", ")

    val candidates = buildList {
        if (delivery.lat != null && delivery.lng != null) {
            add(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("google.navigation:q=${delivery.lat},${delivery.lng}")
                ).setPackage("com.google.android.apps.maps")
            )
            add(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "geo:${delivery.lat},${delivery.lng}?q=${delivery.lat},${delivery.lng}(${Uri.encode(addressQuery)})"
                    )
                )
            )
            add(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=${delivery.lat},${delivery.lng}")
                )
            )
        } else {
            val encoded = Uri.encode(addressQuery)
            add(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("google.navigation:q=$encoded")
                ).setPackage("com.google.android.apps.maps")
            )
            add(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("geo:0,0?q=$encoded")
                )
            )
            add(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
                )
            )
        }
    }

    for (intent in candidates) {
        try {
            context.startActivity(intent)
            return true
        } catch (_: ActivityNotFoundException) {
            // Try next fallback
        }
    }
    return false
}

private fun resolveUiText(context: Context, uiText: UiText): String = when (uiText) {
    is UiText.Dynamic -> uiText.value
    is UiText.Resource -> context.getString(uiText.resId, *uiText.args.toTypedArray())
}
