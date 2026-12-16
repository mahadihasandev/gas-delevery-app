package com.gasdelivery.app.feature.admin.presentation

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PriceChange
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.DeepNavy
import com.gasdelivery.app.core.designsystem.theme.DeepNavyMid
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.InfoBlue
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.core.designsystem.theme.WarningAmber
import com.gasdelivery.app.feature.order.domain.model.Order

@Composable
fun AdminOverviewScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onOpenOrdersWithStatus: (String) -> Unit,
    onOpenRiders: () -> Unit,
    onOpenDailyPrices: () -> Unit,
    onOpenOpsSection: (AdminOpsSection) -> Unit,
    modifier: Modifier = Modifier
) {
    fun formatMoney(amount: Double): String =
        if (state.hideAmounts) "৳ ••••" else Formatters.formatCurrency(amount)

    StateContent(
        isLoading = state.isLoadingOverview,
        errorMessage = if (state.overview == null) state.overviewError?.asString() else null,
        onRetry = { onEvent(AdminDashboardEvent.RefreshOverview) },
        modifier = modifier.fillMaxSize()
    ) {
        val overview = state.overview

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Branded Admin / Manager Hero Banner with Hide/Show Money Eye Toggle
            item(key = "hero") {
                AppCard(contentPadding = PaddingValues(0.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(DeepNavy, DeepNavyMid)))
                            .padding(AppSpacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(FlameOrange, FlameAmber))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.admin?.name ?: "Dashboard",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.admin?.roleLabel ?: "Staff"} · আজকের অপারেশন ওভারভিউ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(
                                onClick = { onEvent(AdminDashboardEvent.ToggleHideAmounts) }
                            ) {
                                Icon(
                                    imageVector = if (state.hideAmounts) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (state.hideAmounts) "Show amounts" else "Hide amounts",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = { onEvent(AdminDashboardEvent.RefreshOverview) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (overview == null) {
                item(key = "no_overview_perm") {
                    AppCard {
                        Text(
                            text = "আপনার অ্যাকাউন্টে ওভারভিউ দেখার অনুমতি নেই। নিচের ট্যাবগুলো থেকে আপনার অনুমোদিত সেকশন ব্যবহার করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                return@LazyColumn
            }

            // Quick Actions row for Admin (Add Product & Update Prices)
            if (state.hasPermission("products.manage") || state.hasPermission("prices.manage")) {
                item(key = "quick_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.hasPermission("products.manage")) {
                            Surface(
                                onClick = { onOpenOpsSection(AdminOpsSection.PRODUCTS) },
                                shape = RoundedCornerShape(AppRadius.md),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddCircleOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "পণ্য যোগ ও এডিট",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (state.hasPermission("prices.manage")) {
                            Surface(
                                onClick = onOpenDailyPrices,
                                shape = RoundedCornerShape(AppRadius.md),
                                color = FlameOrange.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.28f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PriceChange,
                                        contentDescription = null,
                                        tint = FlameOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "দাম পরিবর্তন করুন",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = FlameOrange,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Actionable Alerts (Pending bKash / Stale Prices)
            if (overview.pendingBkashCount > 0 && state.hasPermission("payments.view")) {
                item(key = "alert_bkash") {
                    AdminAlertBanner(
                        icon = Icons.Rounded.Payments,
                        tint = WarningAmber,
                        title = "${overview.pendingBkashCount}টি বিকাশ পেমেন্ট যাচাই বাকি (${formatMoney(overview.pendingBkashAmount)})",
                        subtitle = "যাচাই করতে ট্যাপ করুন (Verify bKash)",
                        onClick = { onOpenOpsSection(AdminOpsSection.PAYMENTS) }
                    )
                }
            }

            if (overview.stalePricesCount > 0 && state.hasPermission("prices.manage")) {
                item(key = "alert_prices") {
                    AdminAlertBanner(
                        icon = Icons.Rounded.PriceChange,
                        tint = FlameOrange,
                        title = "${overview.stalePricesCount}টি পণ্যের আজকের দাম আপডেট হয়নি",
                        subtitle = "দাম আপডেট করতে ট্যাপ করুন (Update Prices)",
                        onClick = onOpenDailyPrices
                    )
                }
            }

            // 2x2 KPI Grid
            item(key = "kpi_row_1") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminKpiCard(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        tint = FlameOrange,
                        label = "আজকের অর্ডার (Orders)",
                        value = "${overview.totalOrdersToday}",
                        subValue = "${overview.deliveredCountToday} ডেলিভারড",
                        onClick = { onOpenOrdersWithStatus("all") },
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        tint = SuccessGreen,
                        label = "আজকের বিক্রি (Revenue)",
                        value = formatMoney(overview.revenueToday),
                        subValue = "ডেলিভারড অর্ডার",
                        onClick = { onOpenOrdersWithStatus("delivered") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "kpi_row_2") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminKpiCard(
                        icon = Icons.Rounded.Payments,
                        tint = InfoBlue,
                        label = "ক্যাশ ও বিকাশ (Today)",
                        value = formatMoney(overview.cashCollectedToday + overview.bkashVerifiedToday),
                        subValue = "ক্যাশ ${formatMoney(overview.cashCollectedToday)}",
                        onClick = {
                            if (state.hasPermission("payments.view")) onOpenOpsSection(AdminOpsSection.PAYMENTS)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        icon = Icons.Rounded.LocalShipping,
                        tint = WarningAmber,
                        label = "রাইডার অন-ডিউটি",
                        value = "${overview.ridersOnDuty}/${overview.totalActiveRiders}",
                        subValue = "হাতে ক্যাশ ${formatMoney(overview.totalCashHeldByRiders)}",
                        onClick = onOpenRiders,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Order status quick filter pills
            item(key = "status_breakdown") {
                val statusChips = listOf(
                    Triple("pending", "পেন্ডিং", WarningAmber),
                    Triple("assigned", "অ্যাসাইনড", InfoBlue),
                    Triple("out_for_delivery", "পথে আছে", FlameOrange),
                    Triple("delivered", "ডেলিভারড", SuccessGreen),
                    Triple("cancelled", "বাতিল", MaterialTheme.colorScheme.error)
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "আজকের অর্ডার স্ট্যাটাস (Status)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(statusChips) { (key, label, tint) ->
                            val count = overview.ordersByStatus[key] ?: 0
                            Surface(
                                onClick = { onOpenOrdersWithStatus(key) },
                                shape = RoundedCornerShape(AppRadius.md),
                                color = tint.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, tint.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tint
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Orders Header
            item(key = "recent_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "সাম্প্রতিক অর্ডার (Recent Orders)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "সব দেখুন →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onOpenOrdersWithStatus("all") }
                    )
                }
            }

            if (overview.recentOrders.isEmpty()) {
                item(key = "recent_empty") {
                    AppCard {
                        Text(
                            text = "এখনও কোনো অর্ডার নেই।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(overview.recentOrders, key = { it.code }) { order ->
                    AdminRecentOrderRow(
                        order = order,
                        hideAmounts = state.hideAmounts,
                        onClick = { onOpenOrdersWithStatus("all") }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AdminKpiCard(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    subValue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier.clickable(onClick = onClick),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subValue,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AdminAlertBanner(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(AppRadius.md),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AdminRecentOrderRow(
    order: Order,
    hideAmounts: Boolean,
    onClick: () -> Unit
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${order.code} · ${order.customer.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = order.delivery.area.ifBlank { order.delivery.address } +
                        (order.rider?.name?.let { " · রাইডার: $it" } ?: " · রাইডার নেই"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (hideAmounts) "৳ ••••" else Formatters.formatCurrency(order.totals.total),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = order.statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
