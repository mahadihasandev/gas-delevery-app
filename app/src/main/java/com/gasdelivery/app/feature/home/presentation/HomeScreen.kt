package com.gasdelivery.app.feature.home.presentation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PropaneTank
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.designsystem.components.EmptyState
import com.gasdelivery.app.core.designsystem.components.OrderCard
import com.gasdelivery.app.core.designsystem.components.OrderListSkeleton
import com.gasdelivery.app.core.designsystem.components.SectionHeader
import com.gasdelivery.app.core.designsystem.components.StaggeredSlideDownItem
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.components.SummaryCardSkeleton
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.AssignedSkyContainerLight
import com.gasdelivery.app.core.designsystem.theme.AssignedSkyContentLight
import com.gasdelivery.app.core.designsystem.theme.DeliveredEmeraldContainerLight
import com.gasdelivery.app.core.designsystem.theme.DeliveredEmeraldContentLight
import com.gasdelivery.app.core.designsystem.theme.OutForDeliveryVioletContainerLight
import com.gasdelivery.app.core.designsystem.theme.OutForDeliveryVioletContentLight
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.home.domain.model.TodaySummary
import com.gasdelivery.app.feature.home.presentation.components.DutyToggleCard
import com.gasdelivery.app.feature.home.presentation.components.LocationPermissionDeniedDialog
import com.gasdelivery.app.feature.home.presentation.components.LocationPermissionRationaleDialog
import com.gasdelivery.app.feature.home.presentation.components.MinimizedOrderQueueItemCard
import com.gasdelivery.app.feature.home.presentation.components.SummaryMetricCard
import com.gasdelivery.app.feature.location.service.LocationPermissionHelper
import com.gasdelivery.app.feature.location.service.LocationTrackingService
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.presentation.components.itemSummaryText
import com.gasdelivery.app.feature.order.presentation.components.localizedLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    appContainer: AppContainer,
    onOrderClick: (String) -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            HomeViewModel(
                homeRepository = appContainer.homeRepository,
                orderRepository = appContainer.orderRepository,
                sessionManager = appContainer.sessionManager,
                incomingOrderQueueManager = appContainer.incomingOrderQueueManager
            )
        }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val queueState by appContainer.incomingOrderQueueManager.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showPermissionRationale by remember { mutableStateOf(false) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (LocationPermissionHelper.hasFineLocation(context) ||
            LocationPermissionHelper.hasAnyLocation(context)
        ) {
            if (!LocationPermissionHelper.hasNotificationPermission(context)) {
                onShowSnackbar(context.getString(R.string.permission_notifications_hint))
            }
            viewModel.onEvent(HomeEvent.StartDutyConfirmed)
        } else {
            showPermissionDeniedDialog = true
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onEvent(HomeEvent.LoadInitial)
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.SyncLocationTracking -> {
                    if (effect.shouldRun) {
                        if (LocationPermissionHelper.hasAnyLocation(context)) {
                            LocationTrackingService.start(context)
                        }
                    } else {
                        LocationTrackingService.stop(context)
                    }
                }

                is HomeEffect.ShowMessage -> {
                    val resolved = when (val msg = effect.message) {
                        is UiText.Dynamic -> msg.value
                        is UiText.Resource -> context.getString(msg.resId, *msg.args.toTypedArray())
                    }
                    onShowSnackbar(resolved)
                }

                is HomeEffect.OpenOrderDetail -> {
                    onOrderClick(effect.code)
                }
            }
        }
    }

    fun handleDutyToggle(turnOn: Boolean) {
        if (!turnOn) {
            viewModel.onEvent(HomeEvent.EndDutyClicked)
            return
        }
        if (LocationPermissionHelper.hasAllDutyPermissions(context)) {
            viewModel.onEvent(HomeEvent.StartDutyConfirmed)
            return
        }
        val activity = context.findActivity()
        val shouldShowRationale = activity != null &&
            LocationPermissionHelper.requiredPermissionsForDuty().any { permission ->
                ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            }
        if (shouldShowRationale || !LocationPermissionHelper.hasFineLocation(context)) {
            showPermissionRationale = true
        } else {
            permissionLauncher.launch(LocationPermissionHelper.requiredPermissionsForDuty())
        }
    }

    if (showPermissionRationale) {
        LocationPermissionRationaleDialog(
            onContinue = {
                showPermissionRationale = false
                permissionLauncher.launch(LocationPermissionHelper.requiredPermissionsForDuty())
            },
            onDismiss = { showPermissionRationale = false }
        )
    }

    if (showPermissionDeniedDialog) {
        LocationPermissionDeniedDialog(
            onOpenSettings = {
                showPermissionDeniedDialog = false
                LocationPermissionHelper.openAppSettings(context)
            },
            onDismiss = { showPermissionDeniedDialog = false }
        )
    }

    val resolvedError = state.errorMessage?.let { msg ->
        when (msg) {
            is UiText.Dynamic -> msg.value
            is UiText.Resource -> stringResource(msg.resId, *msg.args.toTypedArray())
        }
    }

    StateContent(
        isLoading = state.isLoading,
        errorMessage = resolvedError,
        onRetry = { viewModel.onEvent(HomeEvent.LoadInitial) },
        modifier = modifier,
        loadingContent = { HomeLoadingSkeleton() }
    ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.onEvent(HomeEvent.Refresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = AppSpacing.md,
                    end = AppSpacing.md,
                    top = 8.dp,
                    bottom = AppSpacing.lg
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "duty_toggle") {
                    StaggeredSlideDownItem(index = 0) {
                        val displayName = state.rider?.name?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.home_greeting_fallback)
                        val greetingRes = when (state.dayPeriod) {
                            DayPeriod.MORNING -> R.string.home_greeting_morning
                            DayPeriod.AFTERNOON -> R.string.home_greeting_afternoon
                            DayPeriod.EVENING -> R.string.home_greeting_evening
                        }
                        val dateLabel = Formatters.formatDayDisplay(
                            dayKey = Formatters.formatDayKey(Formatters.formatIsoTimestampNow()),
                            todayLabel = stringResource(R.string.history_day_today),
                            yesterdayLabel = stringResource(R.string.history_day_yesterday)
                        )
                        DutyToggleCard(
                            isOnDuty = state.rider?.isOnDuty == true,
                            dutyStartedAt = state.rider?.dutyStartedAt,
                            isToggling = state.isTogglingDuty,
                            onToggleDuty = ::handleDutyToggle,
                            greetingText = stringResource(greetingRes, displayName),
                            dateText = dateLabel
                        )
                    }
                }

                item(key = "summary_grid") {
                    StaggeredSlideDownItem(index = 1) {
                        TodaySummaryGrid(summary = state.summary)
                    }
                }

                val inProgressOrders = state.activeOrders.filter { it.status == OrderStatus.OUT_FOR_DELIVERY }
                    .ifEmpty { listOfNotNull(queueState.activeInProgressOrder) }
                val assignedMap = linkedMapOf<String, Order>()
                queueState.minimizedOrders.forEach { assignedMap[it.code] = it }
                queueState.allAssignedOrders.forEach { assignedMap.putIfAbsent(it.code, it) }
                state.activeOrders
                    .filter { it.status == OrderStatus.ASSIGNED }
                    .forEach { assignedMap.putIfAbsent(it.code, it) }
                val minimizedOrWaitingOrders = assignedMap.values.toList()
                val activeInProgressOrder = inProgressOrders.firstOrNull()

                if (inProgressOrders.isEmpty() && minimizedOrWaitingOrders.isEmpty()) {
                    item(key = "active_orders_header") {
                        SectionHeader(
                            title = stringResource(R.string.home_active_orders_title),
                            count = 0
                        )
                    }
                    item(key = "active_orders_empty") {
                        EmptyState(
                            icon = Icons.Rounded.LocalShipping,
                            title = stringResource(R.string.home_active_orders_title),
                            message = stringResource(R.string.home_active_orders_empty)
                        )
                    }
                } else {
                    // 1. Current Active Delivery (One order at a time)
                    if (inProgressOrders.isNotEmpty()) {
                        item(key = "active_orders_header") {
                            SectionHeader(
                                title = "চলমান ডেলিভারি (In Progress)",
                                count = inProgressOrders.size
                            )
                        }
                        itemsIndexed(
                            items = inProgressOrders,
                            key = { _, it -> "active_${it.code}" }
                        ) { idx, order ->
                            StaggeredSlideDownItem(index = idx + 2) {
                                OrderCard(
                                    code = order.code,
                                    statusLabel = order.status.localizedLabel(order.statusLabel),
                                    statusTone = order.status.toStatusTone(),
                                    customerName = order.customer.name,
                                    area = order.delivery.area,
                                    address = order.delivery.address,
                                    itemSummary = order.itemSummaryText(),
                                    totalAmount = order.totals.total,
                                    onClick = { onOrderClick(order.code) }
                                )
                            }
                        }
                    }

                    // 2. Minimized / Waiting Assigned Orders List (One order at a time queue)
                    if (minimizedOrWaitingOrders.isNotEmpty()) {
                        item(key = "waiting_queue_header") {
                            StaggeredSlideDownItem(index = 3) {
                                SectionHeader(
                                    title = "অপেক্ষমাণ তালিকা (Minimized Queue)",
                                    count = minimizedOrWaitingOrders.size
                                )
                            }
                        }
                        items(
                            items = minimizedOrWaitingOrders.withIndex().toList(),
                            key = { (_, order) -> "waiting_${order.code}" }
                        ) { (index, order) ->
                            StaggeredSlideDownItem(index = (index + 4).coerceAtMost(7)) {
                                MinimizedOrderQueueItemCard(
                                    order = order,
                                    queuePosition = index + 1,
                                    hasActiveInProgressOrder = activeInProgressOrder != null,
                                    activeOrderCode = activeInProgressOrder?.code,
                                    isBusy = state.busyOrderCode == order.code,
                                    onReopenPopup = {
                                        appContainer.incomingOrderQueueManager.reopenFromMinimized(order.code)
                                    },
                                    onAccept = {
                                        viewModel.onEvent(HomeEvent.AcceptAssignedOrder(order.code))
                                    },
                                    onReject = {
                                        viewModel.onEvent(HomeEvent.RejectAssignedOrder(order.code))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodaySummaryGrid(summary: TodaySummary?) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            SummaryMetricCard(
                label = stringResource(R.string.home_summary_deliveries),
                icon = Icons.Rounded.CheckCircle,
                iconTint = DeliveredEmeraldContentLight,
                iconContainerColor = DeliveredEmeraldContainerLight,
                numericValue = summary?.deliveries ?: 0,
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                label = stringResource(R.string.home_summary_cash_in_hand),
                icon = Icons.Rounded.AccountBalanceWallet,
                iconTint = MaterialTheme.colorScheme.primary,
                iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                currencyAmount = summary?.cashInHand ?: 0.0,
                animateCurrency = true,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            SummaryMetricCard(
                label = stringResource(R.string.home_summary_bkash_collected),
                icon = Icons.Rounded.PhoneAndroid,
                iconTint = OutForDeliveryVioletContentLight,
                iconContainerColor = OutForDeliveryVioletContainerLight,
                currencyAmount = summary?.bkashCollected ?: 0.0,
                animateCurrency = true,
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                label = stringResource(R.string.home_summary_empty_cylinders),
                icon = Icons.Rounded.PropaneTank,
                iconTint = AssignedSkyContentLight,
                iconContainerColor = AssignedSkyContainerLight,
                numericValue = summary?.emptyCylindersReceived ?: 0,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HomeLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            SummaryCardSkeleton(modifier = Modifier.weight(1f))
            SummaryCardSkeleton(modifier = Modifier.weight(1f))
        }
        OrderListSkeleton(itemCount = 3)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
