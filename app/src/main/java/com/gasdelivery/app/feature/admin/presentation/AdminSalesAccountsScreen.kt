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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.InfoBlue
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminProductSalesRow
import com.gasdelivery.app.feature.admin.domain.model.AdminSalesPeriodReport

private enum class SalesAccountPeriod(val labelBn: String, val labelEn: String) {
    TODAY("আজকের", "Today"),
    THIS_MONTH("এই মাস", "This Month"),
    ALL_TIME("সব বিক্রি", "All Sales")
}

@Composable
fun AdminSalesAccountsScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPeriod by remember { mutableStateOf(SalesAccountPeriod.TODAY) }
    var selectedType by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        onEvent(AdminDashboardEvent.RefreshSalesAccounts)
    }

    val payload = state.salesAccounts
    val report: AdminSalesPeriodReport = when (selectedPeriod) {
        SalesAccountPeriod.TODAY -> payload?.today ?: AdminSalesPeriodReport()
        SalesAccountPeriod.THIS_MONTH -> payload?.thisMonth ?: AdminSalesPeriodReport()
        SalesAccountPeriod.ALL_TIME -> payload?.allTime ?: AdminSalesPeriodReport()
    }
    val periodSubtitle = when (selectedPeriod) {
        SalesAccountPeriod.TODAY -> payload?.todayLabel?.takeIf { it.isNotBlank() } ?: "আজকের হিসাব"
        SalesAccountPeriod.THIS_MONTH -> payload?.monthLabel?.takeIf { it.isNotBlank() } ?: "চলতি মাস"
        SalesAccountPeriod.ALL_TIME -> "সর্বমোট বিক্রির হিসাব"
    }

    val filteredRows = remember(report.items, selectedType, searchQuery) {
        val q = searchQuery.trim().lowercase()
        report.items.filter { row ->
            val typeMatch = selectedType == "all" || row.productType.equals(selectedType, ignoreCase = true)
            val textMatch = q.isEmpty() ||
                row.productName.lowercase().contains(q) ||
                row.typeLabel.lowercase().contains(q)
            typeMatch && textMatch
        }
    }

    val filteredQty = filteredRows.sumOf { it.qtySold }
    val filteredSales = filteredRows.sumOf { it.totalSales }

    fun money(amount: Double): String =
        if (state.hideAmounts) "৳ ••••" else Formatters.formatCurrency(amount)

    Scaffold(
        topBar = {
            AppTopBar(
                title = "অ্যাকাউন্টস (Accounts)",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { onEvent(AdminDashboardEvent.ToggleHideAmounts) }) {
                        Icon(
                            imageVector = if (state.hideAmounts) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle amounts"
                        )
                    }
                    IconButton(onClick = { onEvent(AdminDashboardEvent.RefreshSalesAccounts) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        StateContent(
            isLoading = state.isLoadingSalesAccounts && payload == null,
            errorMessage = if (payload == null) state.salesAccountsError?.asString() else null,
            isEmpty = false,
            emptyIcon = Icons.Rounded.AccountBalance,
            emptyTitle = "কোনো হিসাব নেই",
            emptyMessage = "অর্ডার তৈরি হলে এখানে বিক্রির টেবিল দেখাবে।",
            onRetry = { onEvent(AdminDashboardEvent.RefreshSalesAccounts) },
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Segmented 3-period selector: Today | This Month | All Sales
                item(key = "period_tabs") {
                    Surface(
                        shape = RoundedCornerShape(AppRadius.md),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SalesAccountPeriod.entries.forEach { period ->
                                val active = selectedPeriod == period
                                Surface(
                                    onClick = { selectedPeriod = period },
                                    shape = RoundedCornerShape(AppRadius.sm),
                                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = period.labelBn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = period.labelEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Compact 3-KPI Mobile Summary Strip
                item(key = "kpi_strip") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SalesKpiTile(
                            label = "মোট বিক্রি",
                            value = money(report.netRevenue),
                            sub = periodSubtitle,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1.25f)
                        )
                        SalesKpiTile(
                            label = "মোট সংখ্যা",
                            value = "${report.totalQty} টি",
                            sub = "পণ্য বিক্রি",
                            accent = SuccessGreen,
                            modifier = Modifier.weight(0.95f)
                        )
                        SalesKpiTile(
                            label = "অর্ডার",
                            value = "${report.ordersCount}",
                            sub = "ডেলিভারি ${report.deliveredCount}",
                            accent = InfoBlue,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }

                // 3. Search + Type filter chips
                item(key = "filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("পণ্য খুঁজুন (যেমন: Bashundhara, 12kg)...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(AppRadius.md),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val types = listOf(
                            "all" to "সব (${report.items.size})",
                            "refill" to "রিফিল",
                            "package" to "প্যাকেজ",
                            "accessory" to "এক্সেসরিজ"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(types) { (key, label) ->
                                FilterChip(
                                    selected = selectedType == key,
                                    onClick = { selectedType = key },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }

                // 4. Mobile-Optimized Product Sales Table
                item(key = "sales_table") {
                    AppCard(
                        elevationDp = 0.dp,
                        contentPadding = PaddingValues(0.dp),
                        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
                    ) {
                        // Table Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "পণ্য (Product)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1.85f)
                            )
                            Text(
                                text = "সংখ্যা",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(0.60f)
                            )
                            Text(
                                text = "বিক্রি (৳)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1.05f)
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        if (filteredRows.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "এই সময়ে কোনো পণ্য বিক্রির রেকর্ড নেই।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                filteredRows.forEachIndexed { idx, row ->
                                    SalesTableDataRow(
                                        row = row,
                                        striped = idx % 2 == 1,
                                        hideAmounts = state.hideAmounts
                                    )
                                    if (idx < filteredRows.lastIndex) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                        )
                                    }
                                }
                            }
                        }

                        // Bold Total Footer Row
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedType == "all" && searchQuery.isBlank()) "মোট পণ্য বিক্রি" else "ফিল্টারকৃত মোট",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1.85f)
                            )
                            Text(
                                text = "$filteredQty",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(0.60f)
                            )
                            Text(
                                text = money(filteredSales),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1.05f)
                            )
                        }

                        // Net reconciliation footnote (delivery fee / discount -> net revenue)
                        if (selectedType == "all" && searchQuery.isBlank() && (report.deliveryFees > 0 || report.discounts > 0)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val adjustText = buildString {
                                    if (report.deliveryFees > 0) append("ডেলিভারি +${money(report.deliveryFees)}")
                                    if (report.deliveryFees > 0 && report.discounts > 0) append(" · ")
                                    if (report.discounts > 0) append("ডিসকাউন্ট -${money(report.discounts)}")
                                }
                                Text(
                                    text = adjustText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "নিট: ${money(report.netRevenue)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SalesKpiTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier,
        elevationDp = 0.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SalesTableDataRow(
    row: AdminProductSalesRow,
    striped: Boolean,
    hideAmounts: Boolean
) {
    val bg = if (striped) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f) else Color.Transparent
    val typeBn = when (row.productType.lowercase()) {
        "refill" -> "রিফিল"
        "package" -> "প্যাকেজ"
        "accessory" -> "এক্সেসরিজ"
        else -> row.typeLabel
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1.85f)
                .padding(end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = row.productName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val avgText = if (hideAmounts) "৳•••" else Formatters.formatCurrency(row.avgUnitPrice)
            Text(
                text = "$typeBn · ${row.ordersCount} অর্ডার · গড় $avgText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier.weight(0.60f),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(AppRadius.pill),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ) {
                Text(
                    text = "${row.qtySold}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Text(
            text = if (hideAmounts) "৳ ••••" else Formatters.formatCurrency(row.totalSales),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(1.05f)
        )
    }
}
