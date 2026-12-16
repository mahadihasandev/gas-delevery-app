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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppSegmentedControl
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.components.CompactSearchBar
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.ErrorRed
import com.gasdelivery.app.core.designsystem.theme.InfoBlue
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.core.designsystem.theme.WarningAmber
import com.gasdelivery.app.feature.admin.domain.model.AdminDealerProfitPeriodReport
import com.gasdelivery.app.feature.admin.domain.model.AdminDealerPurchaseItem
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductProfitLossRow
import com.gasdelivery.app.feature.admin.domain.model.AdminRecordDealerPurchaseInput
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class DealerPeriodTab(val labelBn: String, val labelEn: String) {
    TODAY("আজকের", "Today"),
    THIS_MONTH("এই মাস", "This Month"),
    ALL_TIME("সর্বমোট", "All Time")
}

private enum class DealerViewMode(val label: String) {
    PROFIT_TABLE("লাভ-ক্ষতি টেবিল"),
    VAN_HISTORY("ভ্যান রেকর্ড")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDealerPurchasesScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val periods = DealerPeriodTab.entries
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { periods.size })
    val scope = rememberCoroutineScope()
    val selectedPeriod = periods[pagerState.currentPage.coerceIn(0, periods.lastIndex)]

    var viewMode by remember { mutableStateOf(DealerViewMode.PROFIT_TABLE) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("all") }
    var showAddSheet by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<AdminDealerPurchaseItem?>(null) }

    LaunchedEffect(Unit) {
        onEvent(AdminDashboardEvent.RefreshDealerPurchases)
        if (state.prices.isEmpty()) onEvent(AdminDashboardEvent.RefreshPrices)
    }

    val payload = state.dealerPurchases

    fun money(amount: Double): String =
        if (state.hideAmounts) "৳ ••••" else Formatters.formatCurrency(amount)

    fun signedMoney(amount: Double): String {
        if (state.hideAmounts) return "৳ ••••"
        val sign = when {
            amount > 0.0 -> "+"
            amount < 0.0 -> "-"
            else -> ""
        }
        return "$sign${Formatters.formatCurrency(abs(amount))}"
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "ডিলার ক্রয় ও লাভ-ক্ষতি",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = {
                        if (state.prices.isEmpty()) onEvent(AdminDashboardEvent.RefreshPrices)
                        showAddSheet = true
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Record dealer van purchase")
                    }
                    IconButton(onClick = { onEvent(AdminDashboardEvent.ToggleHideAmounts) }) {
                        Icon(
                            imageVector = if (state.hideAmounts) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle amounts"
                        )
                    }
                    IconButton(onClick = { onEvent(AdminDashboardEvent.RefreshDealerPurchases) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (state.prices.isEmpty()) onEvent(AdminDashboardEvent.RefreshPrices)
                    showAddSheet = true
                },
                icon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null) },
                text = { Text("ভ্যান ক্রয় যোগ", fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        StateContent(
            isLoading = state.isLoadingDealerPurchases && payload == null,
            errorMessage = if (payload == null) state.dealerPurchasesError?.asString() else null,
            isEmpty = false,
            emptyIcon = Icons.Rounded.LocalShipping,
            emptyTitle = "কোনো ডিলার ক্রয় নেই",
            emptyMessage = "ডিলার ভ্যান এলে নিচের 'ভ্যান ক্রয় যোগ' বাটনে ট্যাপ করে এন্ট্রি দিন।",
            onRetry = { onEvent(AdminDashboardEvent.RefreshDealerPurchases) },
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Sliding 3-period tab bar synced live with HorizontalPager
                AppSegmentedControl(
                    options = periods,
                    selected = selectedPeriod,
                    onSelect = { tab ->
                        val idx = periods.indexOf(tab).coerceAtLeast(0)
                        scope.launch { pagerState.animateScrollToPage(idx) }
                    },
                    labelProvider = { it.labelBn },
                    subtitleProvider = { it.labelEn },
                    height = 42.dp,
                    pagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )

                // 2. Swipeable pager across Today | This Month | All Time
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { pageIndex ->
                    val pageTab = periods[pageIndex]
                    val report: AdminDealerProfitPeriodReport = when (pageTab) {
                        DealerPeriodTab.TODAY -> payload?.today ?: AdminDealerProfitPeriodReport()
                        DealerPeriodTab.THIS_MONTH -> payload?.thisMonth ?: AdminDealerProfitPeriodReport()
                        DealerPeriodTab.ALL_TIME -> payload?.allTime ?: AdminDealerProfitPeriodReport()
                    }
                    val periodLabel = when (pageTab) {
                        DealerPeriodTab.TODAY -> payload?.todayLabel?.takeIf { it.isNotBlank() } ?: "আজকের হিসাব"
                        DealerPeriodTab.THIS_MONTH -> payload?.monthLabel?.takeIf { it.isNotBlank() } ?: "চলতি মাস"
                        DealerPeriodTab.ALL_TIME -> "সর্বমোট হিসাব"
                    }

                    val filteredProducts = remember(report.products, selectedType, searchQuery) {
                        val q = searchQuery.trim().lowercase()
                        report.products.filter { row ->
                            val typeOk = selectedType == "all" || row.productType.equals(selectedType, ignoreCase = true)
                            val textOk = q.isEmpty() ||
                                row.productName.lowercase().contains(q) ||
                                row.typeLabel.lowercase().contains(q)
                            typeOk && textOk
                        }
                    }

                    val recentList = payload?.recentPurchases.orEmpty()
                    val filteredPurchases = remember(recentList, searchQuery) {
                        val q = searchQuery.trim().lowercase()
                        if (q.isEmpty()) recentList
                        else recentList.filter { p ->
                            p.productName.lowercase().contains(q) ||
                                p.dealerName.orEmpty().lowercase().contains(q) ||
                                p.vanNumber.orEmpty().lowercase().contains(q)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // A. Profit / Loss Hero Banner
                        item(key = "pl_hero") {
                            val isGain = report.grossProfit >= 0.0
                            val accent = if (isGain) SuccessGreen else ErrorRed
                            AppCard(
                                elevationDp = 0.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                borderColor = accent.copy(alpha = 0.45f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isGain) "প্রকৃত লাভ (Gross Profit) · $periodLabel"
                                            else "প্রকৃত ক্ষতি (Loss) · $periodLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isGain) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = signedMoney(report.grossProfit),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = accent
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(AppRadius.pill),
                                        color = accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = if (report.totalSoldRevenue > 0) "${report.profitMarginPct}% মার্জিন"
                                            else if (isGain) "লাভ" else "ক্ষতি",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "নগদ পার্থক্য (বিক্রি − ক্রয়):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = signedMoney(report.cashFlowDiff),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (report.cashFlowDiff >= 0) SuccessGreen else ErrorRed
                                    )
                                }
                            }
                        }

                        // B. Compact 2x2 KPI Strip (Bought | Sold | Qty Diff | Dealer Due)
                        item(key = "kpi_grid") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    DealerKpiTile(
                                        label = "মোট ক্রয় (Bought)",
                                        value = money(report.totalBoughtCost),
                                        sub = "${report.boughtQty} টি · ভ্যান ${money(report.vanFareTotal)}",
                                        accent = InfoBlue,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DealerKpiTile(
                                        label = "মোট বিক্রি (Sold)",
                                        value = money(report.totalSoldRevenue),
                                        sub = "${report.soldQty} টি · ${report.ordersCount} অর্ডার",
                                        accent = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val diffPrefix = if (report.qtyDiff > 0) "+" else ""
                                    DealerKpiTile(
                                        label = "পার্থক্য (ক্রয় − বিক্রি)",
                                        value = "$diffPrefix${report.qtyDiff} টি",
                                        sub = "খালি ফেরত: ${report.emptyReturnedQty} টি · ${report.tripsCount} ভ্যান",
                                        accent = if (report.qtyDiff >= 0) SuccessGreen else WarningAmber,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DealerKpiTile(
                                        label = "ডিলার বাকি (Due)",
                                        value = money(report.totalDue),
                                        sub = if (report.totalDue > 0) "পরিশোধ ${money(report.totalPaid)}" else "সম্পূর্ণ পরিশোধিত",
                                        accent = if (report.totalDue > 0) ErrorRed else SuccessGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // C. Sliding Sub-Tab: Profit/Loss Table vs Van History
                        item(key = "view_mode_tabs") {
                            AppSegmentedControl(
                                options = DealerViewMode.entries,
                                selected = viewMode,
                                onSelect = { viewMode = it },
                                labelProvider = { mode ->
                                    when (mode) {
                                        DealerViewMode.PROFIT_TABLE -> "লাভ-ক্ষতি টেবিল (${report.products.size})"
                                        DealerViewMode.VAN_HISTORY -> "ভ্যান রেকর্ড (${recentList.size})"
                                    }
                                },
                                height = 36.dp
                            )
                        }

                        // D. Compact Search + Type Filter
                        item(key = "search_bar") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                CompactSearchBar(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = if (viewMode == DealerViewMode.PROFIT_TABLE) {
                                        "পণ্য খুঁজুন (Bashundhara, Omera, 12kg)..."
                                    } else {
                                        "পণ্য, ডিলার বা ভ্যান নম্বর খুঁজুন..."
                                    }
                                )
                                if (viewMode == DealerViewMode.PROFIT_TABLE) {
                                    val types = listOf(
                                        "all" to "সব",
                                        "refill" to "রিফিল",
                                        "package" to "প্যাকেজ",
                                        "accessory" to "এক্সেসরিজ"
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(types) { (key, label) ->
                                            val active = selectedType == key
                                            Surface(
                                                onClick = { selectedType = key },
                                                shape = RoundedCornerShape(AppRadius.pill),
                                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (active) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                                )
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // E. Main Content: Buy-vs-Sell Profit/Loss Table OR Dealer Van History
                        if (viewMode == DealerViewMode.PROFIT_TABLE) {
                            item(key = "profit_loss_table") {
                                AppCard(
                                    elevationDp = 0.dp,
                                    contentPadding = PaddingValues(0.dp),
                                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
                                ) {
                                    // Header Row
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "পণ্য",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1.55f)
                                        )
                                        Text(
                                            text = "ক্রয়",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(0.75f)
                                        )
                                        Text(
                                            text = "বিক্রি",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(0.75f)
                                        )
                                        Text(
                                            text = "লাভ/ক্ষতি",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(0.95f)
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                                    if (filteredProducts.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 22.dp, horizontal = 14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "এই সময়ে কোনো ক্রয় বা বিক্রির হিসাব নেই। নিচের 'ভ্যান ক্রয় যোগ' বাটনে ট্যাপ করুন।",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            filteredProducts.forEachIndexed { idx, row ->
                                                ProfitLossRowView(
                                                    row = row,
                                                    striped = idx % 2 == 1,
                                                    hideAmounts = state.hideAmounts
                                                )
                                                if (idx < filteredProducts.lastIndex) {
                                                    HorizontalDivider(
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Bold Total Footer Row
                                    val sumBoughtQty = filteredProducts.sumOf { it.boughtQty }
                                    val sumSoldQty = filteredProducts.sumOf { it.soldQty }
                                    val sumProfit = filteredProducts.sumOf { it.profitLoss }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "মোট",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.weight(1.55f)
                                        )
                                        Text(
                                            text = "${sumBoughtQty}টি",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InfoBlue,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(0.75f)
                                        )
                                        Text(
                                            text = "${sumSoldQty}টি",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(0.75f)
                                        )
                                        Text(
                                            text = signedMoney(sumProfit),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (sumProfit >= 0) SuccessGreen else ErrorRed,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(0.95f)
                                        )
                                    }
                                }
                            }
                        } else {
                            if (filteredPurchases.isEmpty()) {
                                item(key = "empty_van") {
                                    AppCard(elevationDp = 0.dp) {
                                        Text(
                                            text = "কোনো ডিলার ভ্যান ডেলিভারি রেকর্ড পাওয়া যায়নি। নিচের 'ভ্যান ক্রয় যোগ' বাটনে ট্যাপ করে প্রথম এন্ট্রি দিন।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                items(filteredPurchases, key = { "van_${it.id}" }) { item ->
                                    DealerPurchaseHistoryCard(
                                        item = item,
                                        hideAmounts = state.hideAmounts,
                                        isBusy = state.busyDealerPurchaseId == item.id,
                                        onPayDue = { onEvent(AdminDashboardEvent.PayDealerPurchaseDue(item.id)) },
                                        onDelete = { deleteTarget = item }
                                    )
                                }
                            }
                        }

                        item(key = "bottom_pad") {
                            Spacer(modifier = Modifier.height(74.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        RecordDealerPurchaseBottomSheet(
            products = state.prices,
            isLoadingProducts = state.isLoadingPrices,
            isSaving = state.isSavingDealerPurchase,
            onDismiss = { showAddSheet = false },
            onSubmit = { input ->
                showAddSheet = false
                onEvent(AdminDashboardEvent.RecordDealerPurchase(input))
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("ক্রয় রেকর্ড মুছবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("${target.productName} (${target.quantity} টি · ${Formatters.formatCurrency(target.totalCost)}) রেকর্ডটি মুছে ফেলা হবে।")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(AdminDashboardEvent.DeleteDealerPurchase(target.id))
                        deleteTarget = null
                    }
                ) {
                    Text("মুছে ফেলুন", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun DealerKpiTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier,
        elevationDp = 0.dp,
        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 7.dp),
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
private fun ProfitLossRowView(
    row: AdminProductProfitLossRow,
    striped: Boolean,
    hideAmounts: Boolean
) {
    val bg = if (striped) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f) else Color.Transparent
    val plColor = when {
        !row.hasBuyCost && row.soldQty > 0 -> MaterialTheme.colorScheme.onSurfaceVariant
        row.profitLoss > 0 -> SuccessGreen
        row.profitLoss < 0 -> ErrorRed
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val plText = when {
        hideAmounts -> "৳•••"
        !row.hasBuyCost && row.soldQty > 0 -> "ক্রয় দর নেই"
        row.soldQty == 0 -> "৳0"
        row.profitLoss > 0 -> "+${Formatters.formatCurrency(row.profitLoss)}"
        row.profitLoss < 0 -> "-${Formatters.formatCurrency(abs(row.profitLoss))}"
        else -> "৳0"
    }
    val diffText = if (row.qtyDiff > 0) "+${row.qtyDiff}" else "${row.qtyDiff}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1.55f)
                .padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = row.productName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val rateHint = if (hideAmounts) {
                "পার্থক্য: ${diffText}টি"
            } else if (row.hasBuyCost) {
                "ক্রয় ৳${row.avgBuyCost.toInt()} · পার্থক্য ${diffText}টি"
            } else {
                "পার্থক্য: ${diffText}টি"
            }
            Text(
                text = rateHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier.weight(0.75f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${row.boughtQty}টি",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = InfoBlue
            )
            if (row.boughtQty > 0 && !hideAmounts) {
                Text(
                    text = "৳${row.totalBoughtCost.toInt()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        Column(
            modifier = Modifier.weight(0.75f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${row.soldQty}টি",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (row.soldQty > 0 && !hideAmounts) {
                Text(
                    text = "৳${row.totalSoldRevenue.toInt()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        Text(
            text = plText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = plColor,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(0.95f)
        )
    }
}

@Composable
private fun DealerPurchaseHistoryCard(
    item: AdminDealerPurchaseItem,
    hideAmounts: Boolean,
    isBusy: Boolean,
    onPayDue: () -> Unit,
    onDelete: () -> Unit
) {
    fun fmt(v: Double) = if (hideAmounts) "৳•••" else Formatters.formatCurrency(v)
    val hasDue = item.dueAmount > 0.0

    AppCard(
        elevationDp = 0.dp,
        contentPadding = PaddingValues(10.dp),
        borderColor = if (hasDue) ErrorRed.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val dealerInfo = listOfNotNull(
                    item.purchasedAtLabel,
                    item.dealerName?.takeIf { it.isNotBlank() },
                    item.vanNumber?.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                if (dealerInfo.isNotBlank()) {
                    Text(
                        text = dealerInfo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${item.quantity} টি × ${fmt(item.unitBuyPrice)}" +
                        (if (item.vanFare > 0) " + ভ্যান ${fmt(item.vanFare)}" else "") +
                        (if (item.emptyReturned > 0) " · খালি ফেরত ${item.emptyReturned} টি" else ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!item.notes.isNullOrBlank()) {
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = fmt(item.totalCost),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = InfoBlue
                )
                Surface(
                    shape = RoundedCornerShape(AppRadius.pill),
                    color = if (hasDue) ErrorRed.copy(alpha = 0.14f) else SuccessGreen.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (hasDue) "বাকি ${fmt(item.dueAmount)}" else "পরিশোধিত",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (hasDue) ErrorRed else SuccessGreen,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasDue) {
                Surface(
                    onClick = { if (!isBusy) onPayDue() },
                    shape = RoundedCornerShape(AppRadius.sm),
                    color = SuccessGreen.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isBusy) "অপেক্ষা..." else "বাকি পরিশোধ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }
                }
                Spacer(modifier = Modifier.size(8.dp))
            }
            IconButton(
                onClick = onDelete,
                enabled = !isBusy,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete purchase",
                    tint = ErrorRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordDealerPurchaseBottomSheet(
    products: List<AdminPriceItem>,
    isLoadingProducts: Boolean,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AdminRecordDealerPurchaseInput) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("all") }
    var selectedProduct by remember(products) { mutableStateOf(products.firstOrNull()) }
    var quantity by remember { mutableIntStateOf(10) }
    var emptyReturnedText by remember { mutableStateOf("10") }
    var unitBuyPriceText by remember { mutableStateOf("") }
    var vanFareText by remember { mutableStateOf("") }
    var dealerName by remember { mutableStateOf("") }
    var vanNumber by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("cash") }
    var paidAmountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val filteredProducts = remember(products, search, typeFilter) {
        val q = search.trim().lowercase()
        products.filter { p ->
            val typeOk = typeFilter == "all" || p.type.equals(typeFilter, ignoreCase = true)
            val textOk = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.brandName.orEmpty().lowercase().contains(q)
            typeOk && textOk
        }
    }

    val unitBuy = unitBuyPriceText.trim().toDoubleOrNull() ?: 0.0
    val vanFare = vanFareText.trim().toDoubleOrNull() ?: 0.0
    val totalCost = (quantity * unitBuy) + vanFare
    val landedPerUnit = if (quantity > 0) totalCost / quantity else 0.0
    val currentSell = selectedProduct?.currentPrice ?: 0.0
    val estUnitProfit = if (unitBuy > 0 && currentSell > 0) currentSell - landedPerUnit else null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ডিলার ভ্যান ক্রয় যোগ করুন (Dealer Van Supply)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Compact Product Search + Type Filter
            CompactSearchBar(
                value = search,
                onValueChange = { search = it },
                placeholder = "পণ্য খুঁজুন (Bashundhara, Omera, 12kg)..."
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(
                    listOf("all" to "সব", "refill" to "রিফিল", "package" to "প্যাকেজ", "accessory" to "এক্সেসরিজ")
                ) { (k, label) ->
                    val active = typeFilter == k
                    Surface(
                        onClick = { typeFilter = k },
                        shape = RoundedCornerShape(AppRadius.pill),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Product Picker Box
            AppCard(
                elevationDp = 0.dp,
                contentPadding = PaddingValues(5.dp),
                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            ) {
                if (isLoadingProducts && products.isEmpty()) {
                    Text(
                        text = "পণ্য লোড হচ্ছে...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp)
                    )
                } else if (filteredProducts.isEmpty()) {
                    Text(
                        text = "কোনো পণ্য পাওয়া যায়নি।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        filteredProducts.forEach { product ->
                            val isSelected = selectedProduct?.id == product.id
                            val fullName = listOfNotNull(
                                product.brandName?.takeIf { it.isNotBlank() && !product.name.contains(it, ignoreCase = true) },
                                product.name
                            ).joinToString(" ")
                            Surface(
                                shape = RoundedCornerShape(AppRadius.sm),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent,
                                border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedProduct = product
                                        emptyReturnedText = if (product.type.equals("refill", ignoreCase = true)) {
                                            quantity.toString()
                                        } else {
                                            "0"
                                        }
                                        errorMessage = null
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = fullName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "বিক্রি ${Formatters.formatCurrency(product.currentPrice)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quantity stepper + Buy Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(AppRadius.md),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (quantity > 1) {
                                    quantity--
                                    if (selectedProduct?.type.equals("refill", ignoreCase = true)) {
                                        emptyReturnedText = quantity.toString()
                                    }
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "${quantity} টি",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(
                            onClick = {
                                quantity++
                                if (selectedProduct?.type.equals("refill", ignoreCase = true)) {
                                    emptyReturnedText = quantity.toString()
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = unitBuyPriceText,
                    onValueChange = {
                        unitBuyPriceText = it
                        errorMessage = null
                    },
                    label = { Text("ক্রয় দর / পিস (৳) *") },
                    placeholder = { Text("যেমন: 1280") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.weight(1f)
                )
            }

            // Van Fare + Empty Cylinders Returned
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = vanFareText,
                    onValueChange = { vanFareText = it },
                    label = { Text("ভ্যান ভাড়া / খরচ (৳)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = emptyReturnedText,
                    onValueChange = { emptyReturnedText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("খালি সিলিন্ডার ফেরত") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.weight(1f)
                )
            }

            // Live Total Cost + Expected Profit Preview Strip
            if (unitBuy > 0) {
                val previewColor = if ((estUnitProfit ?: 0.0) >= 0) SuccessGreen else ErrorRed
                Surface(
                    shape = RoundedCornerShape(AppRadius.md),
                    color = previewColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, previewColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "মোট ক্রয়: ${Formatters.formatCurrency(totalCost)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (estUnitProfit != null) {
                            val sign = if (estUnitProfit >= 0) "+" else "-"
                            Text(
                                text = "প্রতি পিস ${if (estUnitProfit >= 0) "লাভ" else "ক্ষতি"}: $sign${Formatters.formatCurrency(abs(estUnitProfit))}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = previewColor
                            )
                        }
                    }
                }
            }

            // Dealer Name + Van Number
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = dealerName,
                    onValueChange = { dealerName = it },
                    label = { Text("ডিলারের নাম (ঐচ্ছিক)") },
                    singleLine = true,
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = vanNumber,
                    onValueChange = { vanNumber = it },
                    label = { Text("ভ্যান নং") },
                    singleLine = true,
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.weight(0.8f)
                )
            }

            // Payment Method Sliding Control: Cash | bKash | Due
            val payMethods = listOf("cash" to "নগদ", "bkash" to "বিকাশ", "due" to "বাকি (Due)")
            val selectedMethod = payMethods.firstOrNull { it.first == paymentMethod } ?: payMethods.first()
            AppSegmentedControl(
                options = payMethods,
                selected = selectedMethod,
                onSelect = { (key, _) -> paymentMethod = key },
                labelProvider = { it.second },
                height = 36.dp
            )

            if (paymentMethod == "due") {
                OutlinedTextField(
                    value = paidAmountText,
                    onValueChange = { paidAmountText = it },
                    label = { Text("এখন কত টাকা দিয়েছেন? (৳) · না দিলে 0") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("নোট / মেমো নং (ঐচ্ছিক)") },
                singleLine = true,
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.fillMaxWidth()
            )

            errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = ErrorRed
                )
            }

            AppButton(
                text = if (totalCost > 0) {
                    "ক্রয় সেভ করুন · ${Formatters.formatCurrency(totalCost)}"
                } else {
                    "ভ্যান ক্রয় সেভ করুন"
                },
                variant = AppButtonVariant.Success,
                isLoading = isSaving,
                onClick = {
                    val chosen = selectedProduct
                    val buyPrice = unitBuyPriceText.trim().toDoubleOrNull()
                    when {
                        chosen == null -> errorMessage = "অনুগ্রহ করে একটি পণ্য নির্বাচন করুন।"
                        buyPrice == null || buyPrice <= 0.0 -> errorMessage = "সঠিক ক্রয় দর লিখুন (যেমন: 1280)।"
                        else -> onSubmit(
                            AdminRecordDealerPurchaseInput(
                                productId = chosen.id,
                                quantity = quantity,
                                emptyReturned = emptyReturnedText.toIntOrNull() ?: 0,
                                unitBuyPrice = buyPrice,
                                vanFare = vanFareText.trim().toDoubleOrNull() ?: 0.0,
                                dealerName = dealerName.trim().takeIf { it.isNotBlank() },
                                vanNumber = vanNumber.trim().takeIf { it.isNotBlank() },
                                paymentMethod = paymentMethod,
                                paidAmount = if (paymentMethod == "due") {
                                    paidAmountText.trim().toDoubleOrNull() ?: 0.0
                                } else {
                                    null
                                },
                                notes = notes.trim().takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
