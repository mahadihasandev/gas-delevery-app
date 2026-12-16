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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.gasdelivery.app.core.designsystem.theme.InfoBlue
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminManualSaleInput
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductSalesRow
import com.gasdelivery.app.feature.admin.domain.model.AdminSalesPeriodReport
import kotlinx.coroutines.launch

private enum class SalesAccountPeriod(val labelBn: String, val labelEn: String) {
    TODAY("আজকের", "Today"),
    THIS_MONTH("এই মাস", "This Month"),
    ALL_TIME("সব বিক্রি", "All Sales")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSalesAccountsScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onOpenDealerPurchases: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val periods = SalesAccountPeriod.entries
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { periods.size })
    val scope = rememberCoroutineScope()
    val selectedPeriod = periods[pagerState.currentPage.coerceIn(0, periods.lastIndex)]
    var selectedType by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddSaleSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onEvent(AdminDashboardEvent.RefreshSalesAccounts)
        if (state.prices.isEmpty()) onEvent(AdminDashboardEvent.RefreshPrices)
    }

    val payload = state.salesAccounts

    fun money(amount: Double): String =
        if (state.hideAmounts) "৳ ••••" else Formatters.formatCurrency(amount)

    Scaffold(
        topBar = {
            AppTopBar(
                title = "অ্যাকাউন্টস (Accounts)",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (onOpenDealerPurchases != null) {
                        IconButton(onClick = onOpenDealerPurchases) {
                            Icon(Icons.Rounded.TrendingUp, contentDescription = "Dealer Purchase & Profit/Loss")
                        }
                    }
                    IconButton(onClick = { showAddSaleSheet = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add manual sale")
                    }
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
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (state.prices.isEmpty()) onEvent(AdminDashboardEvent.RefreshPrices)
                    showAddSaleSheet = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("বিক্রি যোগ করুন", fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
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
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Sliding 3-period tab bar synced live with HorizontalPager
                AppSegmentedControl(
                    options = periods,
                    selected = selectedPeriod,
                    onSelect = { period ->
                        val targetIdx = periods.indexOf(period).coerceAtLeast(0)
                        scope.launch { pagerState.animateScrollToPage(targetIdx) }
                    },
                    labelProvider = { it.labelBn },
                    subtitleProvider = { it.labelEn },
                    height = 42.dp,
                    pagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )

                // 2. Swipeable pager for Today | This Month | All Sales
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { pageIndex ->
                    val pagePeriod = periods[pageIndex]
                    val pageReport: AdminSalesPeriodReport = when (pagePeriod) {
                        SalesAccountPeriod.TODAY -> payload?.today ?: AdminSalesPeriodReport()
                        SalesAccountPeriod.THIS_MONTH -> payload?.thisMonth ?: AdminSalesPeriodReport()
                        SalesAccountPeriod.ALL_TIME -> payload?.allTime ?: AdminSalesPeriodReport()
                    }
                    val pageSubtitle = when (pagePeriod) {
                        SalesAccountPeriod.TODAY -> payload?.todayLabel?.takeIf { it.isNotBlank() } ?: "আজকের হিসাব"
                        SalesAccountPeriod.THIS_MONTH -> payload?.monthLabel?.takeIf { it.isNotBlank() } ?: "চলতি মাস"
                        SalesAccountPeriod.ALL_TIME -> "সর্বমোট বিক্রির হিসাব"
                    }
                    val pageFilteredRows = remember(pageReport.items, selectedType, searchQuery) {
                        val q = searchQuery.trim().lowercase()
                        pageReport.items.filter { row ->
                            val typeMatch = selectedType == "all" || row.productType.equals(selectedType, ignoreCase = true)
                            val textMatch = q.isEmpty() ||
                                row.productName.lowercase().contains(q) ||
                                row.typeLabel.lowercase().contains(q)
                            typeMatch && textMatch
                        }
                    }
                    val pageFilteredQty = pageFilteredRows.sumOf { it.qtySold }
                    val pageFilteredSales = pageFilteredRows.sumOf { it.totalSales }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        // Compact 3-KPI Mobile Summary Strip
                        item(key = "kpi_strip") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SalesKpiTile(
                                    label = "মোট বিক্রি",
                                    value = money(pageReport.netRevenue),
                                    sub = pageSubtitle,
                                    accent = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1.25f)
                                )
                                SalesKpiTile(
                                    label = "মোট সংখ্যা",
                                    value = "${pageReport.totalQty} টি",
                                    sub = "পণ্য বিক্রি",
                                    accent = SuccessGreen,
                                    modifier = Modifier.weight(0.95f)
                                )
                                SalesKpiTile(
                                    label = "অর্ডার",
                                    value = "${pageReport.ordersCount}",
                                    sub = "ডেলিভারি ${pageReport.deliveredCount}",
                                    accent = InfoBlue,
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                        }

                        // Compact Search + Slim Type Filter Pills
                        item(key = "filters") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                CompactSearchBar(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = "পণ্য খুঁজুন (যেমন: Bashundhara, 12kg)..."
                                )
                                val types = listOf(
                                    "all" to "সব (${pageReport.items.size})",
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

                        // Compact Mobile-Optimized Product Sales Table
                        item(key = "sales_table") {
                            AppCard(
                                elevationDp = 0.dp,
                                contentPadding = PaddingValues(0.dp),
                                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "পণ্য (Product)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1.85f)
                                    )
                                    Text(
                                        text = "সংখ্যা",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.60f)
                                    )
                                    Text(
                                        text = "বিক্রি (৳)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1.05f)
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                                if (pageFilteredRows.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 22.dp, horizontal = 14.dp),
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
                                        pageFilteredRows.forEachIndexed { idx, row ->
                                            SalesTableDataRow(
                                                row = row,
                                                striped = idx % 2 == 1,
                                                hideAmounts = state.hideAmounts
                                            )
                                            if (idx < pageFilteredRows.lastIndex) {
                                                HorizontalDivider(
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (selectedType == "all" && searchQuery.isBlank()) "মোট পণ্য বিক্রি" else "ফিল্টারকৃত মোট",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1.85f)
                                    )
                                    Text(
                                        text = "$pageFilteredQty",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.60f)
                                    )
                                    Text(
                                        text = money(pageFilteredSales),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1.05f)
                                    )
                                }

                                if (selectedType == "all" && searchQuery.isBlank() && (pageReport.deliveryFees > 0 || pageReport.discounts > 0)) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val adjustText = buildString {
                                            if (pageReport.deliveryFees > 0) append("ডেলিভারি +${money(pageReport.deliveryFees)}")
                                            if (pageReport.deliveryFees > 0 && pageReport.discounts > 0) append(" · ")
                                            if (pageReport.discounts > 0) append("ডিসকাউন্ট -${money(pageReport.discounts)}")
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
                                            text = "নিট: ${money(pageReport.netRevenue)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "bottom_spacer") {
                            Spacer(modifier = Modifier.height(72.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddSaleSheet) {
        ManualProductSaleBottomSheet(
            products = state.prices,
            isLoadingProducts = state.isLoadingPrices,
            isSaving = state.isRecordingManualSale,
            onDismiss = { showAddSaleSheet = false },
            onSubmit = { input ->
                showAddSaleSheet = false
                onEvent(AdminDashboardEvent.RecordManualSale(input))
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualProductSaleBottomSheet(
    products: List<AdminPriceItem>,
    isLoadingProducts: Boolean,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AdminManualSaleInput) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("all") }
    var selectedProduct by remember(products) { mutableStateOf(products.firstOrNull()) }
    var quantity by remember { mutableIntStateOf(1) }
    var unitPriceText by remember(selectedProduct?.id) {
        mutableStateOf(selectedProduct?.let { Formatters.formatInputAmount(it.currentPrice) }.orEmpty())
    }
    var paymentMethod by remember { mutableStateOf("cash") }
    var buyerName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val filteredProducts = remember(products, search, typeFilter) {
        val q = search.trim().lowercase()
        products.filter { p ->
            val typeOk = typeFilter == "all" || p.type.equals(typeFilter, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.brandName.orEmpty().lowercase().contains(q)
            typeOk && queryOk
        }
    }

    val parsedPrice = unitPriceText.trim().toDoubleOrNull() ?: selectedProduct?.currentPrice ?: 0.0
    val lineTotal = (parsedPrice * quantity).coerceAtLeast(0.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "ম্যানুয়াল বিক্রি যোগ করুন (Manual Sale)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Product Search + Type Chips
            CompactSearchBar(
                value = search,
                onValueChange = { search = it },
                placeholder = "পণ্য খুঁজুন (যেমন: Bashundhara, 12kg)..."
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(
                    listOf("all" to "সব", "refill" to "রিফিল", "package" to "প্যাকেজ", "accessory" to "এক্সেসরিজ")
                ) { (k, label) ->
                    FilterChip(
                        selected = typeFilter == k,
                        onClick = { typeFilter = k },
                        label = { Text(label) }
                    )
                }
            }

            // Compact scrollable product picker box
            AppCard(
                elevationDp = 0.dp,
                contentPadding = PaddingValues(6.dp),
                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            ) {
                if (isLoadingProducts && products.isEmpty()) {
                    Text(
                        text = "পণ্য লোড হচ্ছে...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                } else if (filteredProducts.isEmpty()) {
                    Text(
                        text = "কোনো পণ্য পাওয়া যায়নি।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 176.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        filteredProducts.forEach { product ->
                            val isSelected = selectedProduct?.id == product.id
                            val title = listOfNotNull(product.brandName, product.name).joinToString(" · ")
                            Surface(
                                shape = RoundedCornerShape(AppRadius.sm),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedProduct = product
                                        unitPriceText = Formatters.formatInputAmount(product.currentPrice)
                                        errorMsg = null
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = Formatters.formatCurrency(product.currentPrice),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quantity + Unit Price Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(AppRadius.md),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(0.95f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            enabled = quantity > 1
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$quantity",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "সংখ্যা",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { if (quantity < 500) quantity++ }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                OutlinedTextField(
                    value = unitPriceText,
                    onValueChange = { unitPriceText = it; errorMsg = null },
                    label = { Text("একক দাম (৳) *") },
                    prefix = { Text("৳") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.05f)
                )
            }

            // Quick quantity presets
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(1, 2, 3, 5, 10)) { preset ->
                    FilterChip(
                        selected = quantity == preset,
                        onClick = { quantity = preset },
                        label = { Text("$preset টি") }
                    )
                }
            }

            // Payment Method selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = paymentMethod == "cash",
                    onClick = { paymentMethod = "cash" },
                    label = { Text("নগদ (Cash)") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = paymentMethod == "bkash",
                    onClick = { paymentMethod = "bkash" },
                    label = { Text("বিকাশ (bKash)") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = buyerName,
                onValueChange = { buyerName = it },
                label = { Text("ক্রেতার নাম (Optional)") },
                placeholder = { Text("যেমন: দোকান বিক্রি / করিম") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("নোট (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Live Total Banner
            Surface(
                shape = RoundedCornerShape(AppRadius.md),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "মোট বিক্রি ($quantity টি)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = Formatters.formatCurrency(lineTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            AppButton(
                text = "বিক্রি সেভ করুন (Save Sale)",
                isLoading = isSaving,
                variant = AppButtonVariant.Success,
                onClick = {
                    val chosen = selectedProduct
                    val price = unitPriceText.trim().toDoubleOrNull()
                    when {
                        chosen == null -> errorMsg = "একটি পণ্য নির্বাচন করুন।"
                        price == null || price <= 0.0 -> errorMsg = "সঠিক দাম লিখুন (0 এর বেশি)।"
                        else -> onSubmit(
                            AdminManualSaleInput(
                                productId = chosen.id,
                                quantity = quantity,
                                unitPrice = price,
                                paymentMethod = paymentMethod,
                                buyerName = buyerName.trim().takeIf { it.isNotBlank() },
                                notes = notes.trim().takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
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
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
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
            style = MaterialTheme.typography.labelLarge,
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
            .padding(horizontal = 10.dp, vertical = 7.dp),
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
