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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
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
        // Search + Expandable Status Accordion (selected status shown at top, no reload button)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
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
                        AdminOrderCard(
                            order = order,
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

    // Assign Rider Bottom Sheet
    val targetForAssign = assignTargetOrder
    if (targetForAssign != null) {
        ModalBottomSheet(
            onDismissRequest = { assignTargetOrder = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.md, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "রাইডার নির্বাচন করুন (${targetForAssign.code})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (state.activeRiders.isEmpty()) {
                    Text(
                        text = "কোনো সক্রিয় রাইডার নেই।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.activeRiders.forEach { rider ->
                        RiderPickerRow(
                            rider = rider,
                            isCurrentlyAssigned = targetForAssign.rider?.id == rider.id,
                            onSelect = {
                                assignTargetOrder = null
                                onEvent(AdminDashboardEvent.AssignRider(targetForAssign.code, rider.id))
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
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
    isCurrentlyAssigned: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(AppRadius.md),
        color = if (isCurrentlyAssigned) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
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
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rider.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${if (rider.isOnDuty) "অন-ডিউটি" else "অফলাইন"} · ${rider.activeOrdersCount}টি সক্রিয় অর্ডার",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}
