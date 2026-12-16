package com.gasdelivery.app.feature.admin.presentation

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PriceChange
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenBorderDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenBorderLight
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContainerDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContainerLight
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContentDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContentLight
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContainerDark
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContainerLight
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContentDark
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContentLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedContentLight
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.core.designsystem.theme.WarningAmber
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import kotlin.math.abs
import kotlin.math.max

/**
 * Dedicated full-screen Daily LPG Refill & Product Prices editor modeled directly after
 * the Laravel web dashboard (`/admin/prices`):
 * - Today's confirmation status banner (stale vs all-confirmed)
 * - Quick category filter defaulting to daily changeable Refill cylinders
 * - Per-cylinder +/- 10 BDT quick steppers, previous price, live price delta badge, and direct ৳ input
 * - Sticky bottom confirmation bar that updates prices and pushes notifications to customers
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDailyPricesScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        if (state.prices.isEmpty() && !state.isLoadingPrices) {
            onEvent(AdminDashboardEvent.RefreshPrices)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "আজকের রিফিল ও পণ্যের দাম",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        AdminDailyPricesContent(
            state = state,
            onEvent = onEvent,
            includeBottomNavPadding = true,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDailyPricesContent(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    includeBottomNavPadding: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hasRefills = remember(state.prices) {
        state.prices.any { it.type.equals("refill", ignoreCase = true) }
    }
    var selectedFilter by remember(hasRefills) {
        mutableStateOf(if (hasRefills) "refill" else "all")
    }

    val filteredPrices = remember(state.prices, selectedFilter) {
        when (selectedFilter) {
            "all" -> state.prices
            else -> state.prices.filter { it.type.equals(selectedFilter, ignoreCase = true) }
        }
    }

    val staleCount = remember(state.prices) { state.prices.count { it.isStale } }
    val modifiedCount = remember(state.prices, state.priceDrafts) {
        state.prices.count { item ->
            val draft = state.priceDrafts[item.id]?.trim()?.toDoubleOrNull()
            draft != null && abs(draft - item.currentPrice) > 0.001
        }
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    StateContent(
        isLoading = state.isLoadingPrices && state.prices.isEmpty(),
        errorMessage = if (state.prices.isEmpty()) state.pricesError?.asString() else null,
        isEmpty = state.prices.isEmpty(),
        emptyIcon = Icons.Rounded.PriceChange,
        emptyTitle = "কোনো পণ্য নেই",
        emptyMessage = "সক্রিয় পণ্য যুক্ত হলে এখানে প্রতিদিনের রিফিল দাম আপডেট করা যাবে।",
        onRetry = { onEvent(AdminDashboardEvent.RefreshPrices) },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            PullToRefreshBox(
                isRefreshing = state.isLoadingPrices,
                onRefresh = { onEvent(AdminDashboardEvent.RefreshPrices) },
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Web Dashboard-style Daily Status Banner
                    item(key = "daily_status_banner") {
                        val bannerBg = when {
                            staleCount > 0 -> if (isDark) PendingAmberContainerDark else PendingAmberContainerLight
                            else -> if (isDark) AcceptGreenContainerDark else AcceptGreenContainerLight
                        }
                        val bannerFg = when {
                            staleCount > 0 -> if (isDark) PendingAmberContentDark else PendingAmberContentLight
                            else -> if (isDark) AcceptGreenContentDark else AcceptGreenContentLight
                        }
                        val bannerBorder = when {
                            staleCount > 0 -> WarningAmber.copy(alpha = 0.45f)
                            else -> if (isDark) AcceptGreenBorderDark.copy(alpha = 0.45f) else AcceptGreenBorderLight
                        }

                        Surface(
                            shape = RoundedCornerShape(AppRadius.lg),
                            color = bannerBg,
                            border = BorderStroke(1.dp, bannerBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (staleCount > 0) FlameOrange else SuccessGreen)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (staleCount > 0) {
                                            "${staleCount}টি পণ্যের আজকের দাম এখনো আপডেট হয়নি"
                                        } else {
                                            "আজকের সব ${state.prices.size}টি পণ্যের দাম নিশ্চিত করা হয়েছে"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = bannerFg
                                    )
                                    Text(
                                        text = "এলপিজি রিফিল দাম প্রতিদিন বদলায় — পরিবর্তন করে এক ক্লিকে সেভ করুন।",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bannerFg.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    // 2. Category Filter Chips (Refill first for everyday changes)
                    item(key = "type_filter_chips") {
                        val filters = listOf(
                            "refill" to "রিফিল সিলিন্ডার (${state.prices.count { it.type.equals("refill", true) }})",
                            "all" to "সব পণ্য (${state.prices.size})",
                            "package" to "নতুন প্যাকেজ (${state.prices.count { it.type.equals("package", true) }})",
                            "accessory" to "এক্সেসরিজ (${state.prices.count { it.type.equals("accessory", true) }})"
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(filters, key = { it.first }) { (key, label) ->
                                FilterChip(
                                    selected = selectedFilter == key,
                                    onClick = { selectedFilter = key },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selectedFilter == key) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // 3. Dashboard-style grouped or filtered price cards
                    if (selectedFilter == "all") {
                        val grouped = filteredPrices.groupBy { it.typeLabel }
                        grouped.forEach { (groupLabel, groupItems) ->
                            item(key = "header_$groupLabel") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = groupLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${groupItems.size}টি পণ্য",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            items(groupItems, key = { it.id }) { item ->
                                DailyPriceDashboardCard(
                                    item = item,
                                    draftValue = state.priceDrafts[item.id]
                                        ?: Formatters.formatInputAmount(item.currentPrice),
                                    enabled = !state.isSavingPrices,
                                    onValueChange = {
                                        onEvent(AdminDashboardEvent.PriceDraftChanged(item.id, it))
                                    }
                                )
                            }
                        }
                    } else {
                        items(filteredPrices, key = { it.id }) { item ->
                            DailyPriceDashboardCard(
                                item = item,
                                draftValue = state.priceDrafts[item.id]
                                    ?: Formatters.formatInputAmount(item.currentPrice),
                                enabled = !state.isSavingPrices,
                                onValueChange = {
                                    onEvent(AdminDashboardEvent.PriceDraftChanged(item.id, it))
                                }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(6.dp)) }
                }
            }

            // 4. Sticky Bottom Save Bar (mirrors Web Dashboard sticky footer)
            Surface(
                color = if (isDark) MaterialTheme.colorScheme.surface else Color.White,
                shadowElevation = 2.dp,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { if (includeBottomNavPadding) it.navigationBarsPadding() else it }
                ) {
                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.md, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = FlameOrange,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (modifiedCount > 0) {
                                    "${modifiedCount}টি পণ্যের দাম পরিবর্তিত হয়েছে — সেভ করলে কাস্টমারদের নোটিফিকেশন যাবে।"
                                } else {
                                    "দাম পরিবর্তন করলে কাস্টমার অ্যাপে সাথে সাথে নোটিফিকেশন যাবে।"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AppButton(
                            text = if (modifiedCount > 0) {
                                "পরিবর্তিত দাম সেভ করুন (${modifiedCount}টি)"
                            } else {
                                "আজকের দাম নিশ্চিত ও সেভ করুন"
                            },
                            onClick = { onEvent(AdminDashboardEvent.SaveAllPrices) },
                            isLoading = state.isSavingPrices,
                            variant = AppButtonVariant.Success,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyPriceDashboardCard(
    item: AdminPriceItem,
    draftValue: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val parsedDraft = draftValue.trim().toDoubleOrNull()
    val diff = if (parsedDraft != null) parsedDraft - item.currentPrice else 0.0
    val isModified = parsedDraft != null && abs(diff) > 0.001

    val cardBg = when {
        isModified -> if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFFFFBF7)
        item.isStale -> if (isDark) PendingAmberContainerDark.copy(alpha = 0.35f) else Color(0xFFFFFBEB)
        else -> MaterialTheme.colorScheme.surface
    }
    val cardBorder = when {
        isModified -> FlameOrange.copy(alpha = 0.65f)
        item.isStale -> WarningAmber.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    }

    AppCard(
        containerColor = cardBg,
        borderColor = cardBorder,
        elevationDp = 0.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        // Top row: Brand + Product Name + Status Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = listOfNotNull(item.brandName, item.name).joinToString(" · "),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buildString {
                            append(item.typeLabel)
                            item.sizeKg?.let { append(" · ${Formatters.formatWeightKg(it)}") }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "· পূর্বের: ${Formatters.formatCurrency(item.currentPrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Status Badge (Today confirmed vs Not updated today)
            val statusBg = if (item.isStale) {
                if (isDark) PendingAmberContainerDark else PendingAmberContainerLight
            } else {
                if (isDark) AcceptGreenContainerDark else AcceptGreenContainerLight
            }
            val statusFg = if (item.isStale) {
                if (isDark) PendingAmberContentDark else PendingAmberContentLight
            } else {
                if (isDark) AcceptGreenContentDark else AcceptGreenContentLight
            }
            Surface(
                shape = RoundedCornerShape(AppRadius.pill),
                color = statusBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (item.isStale) Icons.Rounded.Schedule else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = statusFg,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (item.isStale) "আপডেট বাকি" else "নিশ্চিত",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusFg
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom row: Quick -10 / ৳ Input / +10 Steppers + Live Delta pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PriceStepButton(
                icon = Icons.Rounded.Remove,
                label = "10",
                enabled = enabled,
                onClick = {
                    val base = parsedDraft ?: item.currentPrice
                    val next = max(1.0, base - 10.0)
                    onValueChange(Formatters.formatInputAmount(next))
                }
            )

            OutlinedTextField(
                value = draftValue,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                prefix = {
                    Text(
                        text = "৳ ",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                textStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(AppRadius.md),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FlameOrange,
                    unfocusedBorderColor = if (isModified) FlameOrange else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.weight(1f)
            )

            PriceStepButton(
                icon = Icons.Rounded.Add,
                label = "10",
                enabled = enabled,
                onClick = {
                    val base = parsedDraft ?: item.currentPrice
                    val next = base + 10.0
                    onValueChange(Formatters.formatInputAmount(next))
                }
            )
        }

        if (isModified) {
            Spacer(modifier = Modifier.height(6.dp))
            val isIncrease = diff > 0
            val diffText = if (isIncrease) {
                "+৳${Formatters.formatInputAmount(diff)} বৃদ্ধি"
            } else {
                "-৳${Formatters.formatInputAmount(abs(diff))} হ্রাস"
            }
            Text(
                text = "নতুন পরিবর্তন: $diffText",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isIncrease) RejectRedContentLight else AcceptGreenContentLight
            )
        }
    }
}

@Composable
private fun PriceStepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(AppRadius.md),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
