package com.gasdelivery.app.feature.admin.presentation

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderOption
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrdersScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var assignTargetOrder by remember { mutableStateOf<Order?>(null) }
    var cancelTargetOrder by remember { mutableStateOf<Order?>(null) }
    var cancelReason by remember { mutableStateOf("") }
    var showDispatchMap by remember { mutableStateOf(false) }
    var pinRiderTarget by remember { mutableStateOf<AdminRiderOption?>(null) }

    LaunchedEffect(Unit) {
        if (state.orders.isEmpty() && !state.isLoadingOrders) {
            onEvent(AdminDashboardEvent.LoadOrders())
        }
    }

    val statusFilters = listOf(
        "all" to "সব অর্ডার (All)",
        "pending" to "পেন্ডিং (Pending)",
        "assigned" to "অ্যাসাইনড (Assigned)",
        "out_for_delivery" to "পথে আছে (Out for Delivery)",
        "delivered" to "ডেলিভারড (Delivered)",
        "cancelled" to "বাতিল (Cancelled)"
    )
    var statusAccordionExpanded by remember { mutableStateOf(false) }
    val statusChevronRotation by animateFloatAsState(
        targetValue = if (statusAccordionExpanded) 180f else 0f,
        label = "order_status_accordion_chevron"
    )
    val selectedStatusLabel = statusFilters.firstOrNull { it.first == state.selectedOrderStatus }?.second
        ?: statusFilters.first().second
    val orderedStatusFilters = remember(state.selectedOrderStatus) {
        val current = statusFilters.firstOrNull { it.first == state.selectedOrderStatus }
        if (current != null) listOf(current) + statusFilters.filter { it.first != current.first }
        else statusFilters
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Mode switcher: Orders List vs General Dispatch Map (Customers + Delivery Men + Closest Match)
        Surface(
            shape = RoundedCornerShape(AppRadius.md),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = { showDispatchMap = false },
                    shape = RoundedCornerShape(AppRadius.sm),
                    color = if (!showDispatchMap) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = if (!showDispatchMap) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "অর্ডার তালিকা",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (!showDispatchMap) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = {
                        showDispatchMap = true
                        onEvent(AdminDashboardEvent.LoadOrders())
                    },
                    shape = RoundedCornerShape(AppRadius.sm),
                    color = if (showDispatchMap) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = null,
                            tint = if (showDispatchMap) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "ডিসপ্যাচ ম্যাপ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (showDispatchMap) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (showDispatchMap) {
            AdminGeneralDispatchMap(
                orders = state.orders,
                riders = state.activeRiders,
                canAssign = state.hasPermission("orders.assign"),
                onRefresh = { onEvent(AdminDashboardEvent.LoadOrders()) },
                onAssignClick = { order -> assignTargetOrder = order },
                modifier = Modifier.weight(1f)
            )
        } else {
        // Search + Expandable Status Accordion (selected status shown at top, no reload button)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.orderSearch,
                onValueChange = { onEvent(AdminDashboardEvent.OrderSearchChanged(it)) },
                placeholder = { Text("অর্ডার কোড, নাম বা ফোন খুঁজুন...") },
                singleLine = true,
                shape = RoundedCornerShape(AppRadius.md),
                trailingIcon = {
                    IconButton(onClick = { onEvent(AdminDashboardEvent.LoadOrders()) }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search")
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onEvent(AdminDashboardEvent.LoadOrders()) }),
                modifier = Modifier.fillMaxWidth()
            )

            AppCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { statusAccordionExpanded = !statusAccordionExpanded }
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterList,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = selectedStatusLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = if (statusAccordionExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(statusChevronRotation)
                    )
                }

                AnimatedVisibility(
                    visible = statusAccordionExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        orderedStatusFilters.forEach { (key, label) ->
                            val isSelected = state.selectedOrderStatus == key
                            Surface(
                                onClick = {
                                    statusAccordionExpanded = false
                                    onEvent(AdminDashboardEvent.LoadOrders(status = key))
                                },
                                shape = RoundedCornerShape(AppRadius.md),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        StateContent(
            isLoading = state.isLoadingOrders && state.orders.isEmpty(),
            errorMessage = if (state.orders.isEmpty()) state.ordersError?.asString() else null,
            isEmpty = state.orders.isEmpty(),
            emptyIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
            emptyTitle = "কোনো অর্ডার পাওয়া যায়নি",
            emptyMessage = "অন্য স্ট্যাটাস বা সার্চ দিয়ে চেষ্টা করুন।",
            onRetry = { onEvent(AdminDashboardEvent.LoadOrders()) },
            modifier = Modifier.weight(1f)
        ) {
            PullToRefreshBox(
                isRefreshing = state.isLoadingOrders,
                onRefresh = { onEvent(AdminDashboardEvent.LoadOrders()) },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = AppSpacing.md, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.orders, key = { it.code }) { order ->
                        val closest = remember(order, state.activeRiders) {
                            closestRiderForOrder(order, state.activeRiders)
                        }
                        AdminOrderCard(
                            order = order,
                            closestRider = closest,
                            isSubmitting = state.submittingOrderCode == order.code,
                            canAssign = state.hasPermission("orders.assign") &&
                                (order.status == OrderStatus.PENDING || order.status == OrderStatus.ASSIGNED),
                            canCancel = state.hasPermission("orders.cancel") &&
                                (order.status == OrderStatus.PENDING || order.status == OrderStatus.ASSIGNED),
                            onCallCustomer = { phone ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                }
                            },
                            onAssignClick = { assignTargetOrder = order },
                            onCancelClick = {
                                cancelReason = ""
                                cancelTargetOrder = order
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
        }
    }

    // Assign Delivery Man Bottom Sheet (Map 2: Customer Location Map + Closest Ranked Delivery Men)
    val targetForAssign = assignTargetOrder
    if (targetForAssign != null) {
        val rankedRiders = remember(targetForAssign, state.activeRiders) {
            rankRidersForOrder(targetForAssign, state.activeRiders)
        }
        val closestRiderId = rankedRiders.firstOrNull { it.distanceKm != null }?.rider?.id

        ModalBottomSheet(
            onDismissRequest = { assignTargetOrder = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.md, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "ডেলিভারি ম্যান নির্বাচন করুন (${targetForAssign.code})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${targetForAssign.customer.name} · ${listOf(targetForAssign.delivery.area, targetForAssign.delivery.address).filter { it.isNotBlank() }.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Map 2: Interactive map showing where the customer is + nearby delivery men
                AdminAssignOrderMapCard(
                    order = targetForAssign,
                    rankedRiders = rankedRiders
                )

                if (rankedRiders.isEmpty()) {
                    Text(
                        text = "কোনো সক্রিয় ডেলিভারি ম্যান নেই।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    rankedRiders.forEach { ranked ->
                        RiderPickerRow(
                            rider = ranked.rider,
                            distanceKm = ranked.distanceKm,
                            isClosest = closestRiderId != null && ranked.rider.id == closestRiderId,
                            isCurrentlyAssigned = targetForAssign.rider?.id == ranked.rider.id,
                            onPinLocationClick = { pinRiderTarget = ranked.rider },
                            onSelect = {
                                assignTargetOrder = null
                                onEvent(AdminDashboardEvent.AssignRider(targetForAssign.code, ranked.rider.id))
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    val riderToPin = pinRiderTarget
    if (riderToPin != null) {
        AdminSetRiderLocationSheet(
            riderId = riderToPin.id,
            riderName = riderToPin.name,
            initialLat = riderToPin.lat,
            initialLng = riderToPin.lng,
            isSaving = state.pinningRiderId == riderToPin.id,
            onDismiss = { pinRiderTarget = null },
            onConfirm = { lat, lng ->
                val id = riderToPin.id
                pinRiderTarget = null
                onEvent(AdminDashboardEvent.SetRiderLocation(id, lat, lng))
            }
        )
    }

    // Cancel Order Confirmation Dialog
    val targetForCancel = cancelTargetOrder
    if (targetForCancel != null) {
        AlertDialog(
            onDismissRequest = { cancelTargetOrder = null },
            title = { Text("অর্ডার বাতিল করুন (${targetForCancel.code})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "বাতিলের কারণ লিখুন (কমপক্ষে ৩ অক্ষর):",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        placeholder = { Text("যেমন: কাস্টমার অর্ডার বাতিল করেছে") },
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = cancelReason.trim().length >= 3,
                    onClick = {
                        val code = targetForCancel.code
                        val reason = cancelReason.trim()
                        cancelTargetOrder = null
                        onEvent(AdminDashboardEvent.CancelOrder(code, reason))
                    }
                ) {
                    Text("বাতিল নিশ্চিত করুন", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTargetOrder = null }) {
                    Text("ফিরে যান")
                }
            }
        )
    }
}

@Composable
private fun AdminOrderCard(
    order: Order,
    closestRider: RankedRiderForOrder?,
    isSubmitting: Boolean,
    canAssign: Boolean,
    canCancel: Boolean,
    onCallCustomer: (String) -> Unit,
    onAssignClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    AppCard(contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.code,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = Formatters.formatIsoDateTime(order.timeline.createdAt) ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(AppRadius.pill),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = order.statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.customer.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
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
            if (order.customer.phone.isNotBlank()) {
                IconButton(onClick = { onCallCustomer(order.customer.phone) }) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call customer",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (order.items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = order.items.joinToString(", ") { "${it.quantity}× ${it.name}" },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "মোট: ${Formatters.formatCurrency(order.totals.total)} · ${order.paymentStatusLabel}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = order.rider?.name?.let { "রাইডার: $it" } ?: "রাইডার অ্যাসাইন হয়নি",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (canAssign && closestRider != null && closestRider.distanceKm != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(AppRadius.pill),
                color = SuccessGreen.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NearMe,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "সবচেয়ে কাছে: ${closestRider.rider.name} · ${formatDispatchDistance(closestRider.distanceKm)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF15803D)
                    )
                }
            }
        }

        if (canAssign || canCancel) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canAssign) {
                    AppButton(
                        text = if (order.rider != null) "রাইডার পরিবর্তন" else "রাইডার দিন (Assign)",
                        onClick = onAssignClick,
                        isLoading = isSubmitting,
                        leadingIcon = Icons.Rounded.DeliveryDining,
                        variant = AppButtonVariant.Success,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (canCancel) {
                    AppButton(
                        text = "বাতিল",
                        onClick = onCancelClick,
                        enabled = !isSubmitting,
                        fillWidth = false,
                        leadingIcon = Icons.Rounded.Cancel,
                        variant = AppButtonVariant.Danger
                    )
                }
            }
        }
    }
}

@Composable
private fun RiderPickerRow(
    rider: AdminRiderOption,
    distanceKm: Double?,
    isClosest: Boolean,
    isCurrentlyAssigned: Boolean,
    onPinLocationClick: () -> Unit,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(AppRadius.md),
        color = when {
            isCurrentlyAssigned -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            isClosest -> SuccessGreen.copy(alpha = 0.11f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = if (isClosest) BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (rider.isOnDuty) SuccessGreen else MaterialTheme.colorScheme.outline)
            )
            Icon(
                imageVector = Icons.Rounded.DeliveryDining,
                contentDescription = null,
                tint = if (isClosest) SuccessGreen else MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = rider.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (isClosest) {
                        Surface(
                            shape = RoundedCornerShape(AppRadius.pill),
                            color = SuccessGreen.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "সবচেয়ে কাছে",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${if (rider.isOnDuty) "অন-ডিউটি" else "অফলাইন"} · ${rider.activeOrdersCount}টি সক্রিয় অর্ডার" +
                        (rider.lastSeenHuman?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                if (distanceKm != null) {
                    Text(
                        text = formatDispatchDistance(distanceKm),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isClosest) Color(0xFF15803D) else MaterialTheme.colorScheme.primary
                    )
                }
                if (isCurrentlyAssigned) {
                    Text(
                        text = "বর্তমান",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(
                onClick = onPinLocationClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditLocationAlt,
                    contentDescription = "Set delivery man map pin",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
