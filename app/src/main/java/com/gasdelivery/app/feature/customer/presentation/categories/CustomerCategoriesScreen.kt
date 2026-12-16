package com.gasdelivery.app.feature.customer.presentation.categories

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppLoadingState
import com.gasdelivery.app.core.designsystem.components.EmptyState
import com.gasdelivery.app.core.designsystem.components.ErrorState
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.customer.presentation.components.CompleteSetupBannerCard
import com.gasdelivery.app.feature.customer.presentation.components.FilterProductsBottomSheet
import com.gasdelivery.app.feature.customer.presentation.components.FloatingCartBar
import com.gasdelivery.app.feature.customer.presentation.components.ProductGridCard
import com.gasdelivery.app.feature.customer.presentation.components.SearchAndFilterBar
import com.gasdelivery.app.feature.customer.presentation.components.TopCategoriesAccordionCard
import com.gasdelivery.app.feature.customer.presentation.components.VisualCategoryCard
import com.gasdelivery.app.feature.customer.presentation.components.categoryFallbackDrawable
import com.gasdelivery.app.feature.customer.presentation.shop.CustomerShopEvent
import com.gasdelivery.app.feature.customer.presentation.shop.CustomerShopViewModel
import com.gasdelivery.app.feature.customer.presentation.shop.ShopCategoryFilter
import com.gasdelivery.app.feature.customer.presentation.shop.ShopSortOrder

/**
 * Backend-driven Categories screen featuring:
 * - Search bar + Filter bottom sheet + quick chips
 * - Expandable Accordion groups (e.g. "All Refill Cylinders" editable from /admin/categories)
 * - Tight 2-column full-bleed Visual Category cards
 * - Live filtered product grid with Add to Cart & Product Details navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerCategoriesScreen(
    appContainer: AppContainer,
    onSelectCategory: (ShopCategoryFilter) -> Unit,
    onProductClick: (Long) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CustomerShopViewModel = viewModel(
        key = "categories_catalog_vm",
        factory = viewModelFactory {
            CustomerShopViewModel(
                customerRepository = appContainer.customerRepository,
                cartManager = appContainer.cartManager
            )
        }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cartState by appContainer.cartManager.state.collectAsStateWithLifecycle()
    var showSortMenu by remember { mutableStateOf(false) }
    var topCategoriesExpanded by remember { mutableStateOf(false) }

    val isFilteringOrSearching = state.searchQuery.isNotBlank() || state.hasActiveFilters
    val matchingProducts = state.filteredProducts

    // Pressing Back while viewing filtered products returns to the Categories list
    BackHandler(enabled = isFilteringOrSearching) {
        viewModel.onEvent(CustomerShopEvent.ResetFilters)
    }

    if (state.showFilterSheet) {
        FilterProductsBottomSheet(
            brands = state.brands,
            categories = state.categories,
            initialCategory = state.selectedCategory,
            initialCategoryId = state.selectedCategoryId,
            initialBrandId = state.selectedBrandId,
            initialPriceRange = state.priceRange,
            minPrice = state.minCatalogPrice,
            maxPrice = state.maxCatalogPrice,
            onApply = { cat, brandId, range, catId, keyword ->
                viewModel.onEvent(CustomerShopEvent.ApplyFilters(cat, brandId, range, catId, keyword))
            },
            onReset = { viewModel.onEvent(CustomerShopEvent.ResetFilters) },
            onDismiss = { viewModel.onEvent(CustomerShopEvent.CloseFilterSheet) }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (state.isLoading && state.products.isEmpty()) {
            AppLoadingState(
                message = "ক্যাটাগরি লোড হচ্ছে… (Loading)",
                subtitle = "এলপিজি ব্র্যান্ড ও সিলিন্ডার আনা হচ্ছে"
            )
            return@Box
        }

        if (state.error != null && state.products.isEmpty()) {
            ErrorState(
                message = state.error?.asString() ?: stringResource(R.string.error_generic),
                actionLabel = stringResource(R.string.retry),
                onRetry = { viewModel.onEvent(CustomerShopEvent.Retry) }
            )
            return@Box
        }

        val catListState = rememberLazyListState()
        val hasLargeCatList = !isFilteringOrSearching || matchingProducts.size > 6
        var isCatSearchVisible by remember { mutableStateOf(true) }
        val catSearchScrollConnection = remember(hasLargeCatList) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (!hasLargeCatList) {
                        isCatSearchVisible = true
                        return Offset.Zero
                    }
                    if (available.y < -8f) {
                        isCatSearchVisible = false
                    } else if (available.y > 8f) {
                        isCatSearchVisible = true
                    }
                    return Offset.Zero
                }
            }
        }
        val catAtTop = catListState.firstVisibleItemIndex == 0 && catListState.firstVisibleItemScrollOffset == 0
        val showCatSearch = !hasLargeCatList || isCatSearchVisible || catAtTop || state.searchQuery.isNotEmpty()

        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = showCatSearch,
                enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(180)),
                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(150))
            ) {
                SearchAndFilterBar(
                    query = state.searchQuery,
                    hasActiveFilters = state.hasActiveFilters,
                    onQueryChange = { viewModel.onEvent(CustomerShopEvent.SearchChanged(it)) },
                    onOpenFilter = { viewModel.onEvent(CustomerShopEvent.OpenFilterSheet) },
                    placeholder = "Search categories, brands, cylinders…",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = AppSpacing.md, vertical = 6.dp)
                )
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.onEvent(CustomerShopEvent.Refresh) },
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                LazyColumn(
                    state = catListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(catSearchScrollConnection),
                    contentPadding = PaddingValues(
                        top = 2.dp,
                        bottom = if (cartState.isEmpty) AppSpacing.lg else 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {

                // 2. Top Categories Accordion (List View of all backend-managed categories)
                if (state.categories.isNotEmpty()) {
                    item(key = "top_categories_accordion") {
                        TopCategoriesAccordionCard(
                            categories = state.categories,
                            allProducts = state.products,
                            selectedCategoryId = state.selectedCategoryId,
                            expanded = topCategoriesExpanded,
                            onToggleExpand = { topCategoriesExpanded = !topCategoriesExpanded },
                            onSelectAll = {
                                topCategoriesExpanded = false
                                viewModel.onEvent(CustomerShopEvent.ResetFilters)
                            },
                            onSelectCategory = { picked ->
                                topCategoriesExpanded = false
                                viewModel.onEvent(CustomerShopEvent.ApplyCategoryPreset(picked))
                            },
                            modifier = Modifier.padding(horizontal = AppSpacing.md)
                        )
                    }
                }

                if (isFilteringOrSearching) {
                    // Live filtered/search results header with Sort + Clear
                    item(key = "cat_results_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${matchingProducts.size} Matching Products",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap any product for full details",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(AppRadius.pill),
                                        modifier = Modifier.clickable { showSortMenu = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Sort",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false }
                                    ) {
                                        ShopSortOrder.entries.forEach { order ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = order.label,
                                                        fontWeight = if (state.sortOrder == order) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                onClick = {
                                                    showSortMenu = false
                                                    viewModel.onEvent(CustomerShopEvent.SelectSort(order))
                                                }
                                            )
                                        }
                                    }
                                }

                                TextButton(onClick = { viewModel.onEvent(CustomerShopEvent.ResetFilters) }) {
                                    Text("Clear")
                                }
                            }
                        }
                    }

                    if (matchingProducts.isEmpty()) {
                        item(key = "cat_no_results") {
                            EmptyState(
                                title = "No matching products",
                                message = "Try a different brand, category, or price range.",
                                actionLabel = "Reset Filters",
                                onAction = { viewModel.onEvent(CustomerShopEvent.ResetFilters) }
                            )
                        }
                    } else {
                        val rows = matchingProducts.chunked(2)
                        items(rows, key = { pair -> "cat_row_${pair.first().id}" }) { rowProducts ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowProducts.forEach { product ->
                                    ProductGridCard(
                                        product = product,
                                        quantityInCart = cartState.quantityOf(product.id),
                                        isFavorite = product.id in state.favoriteIds,
                                        onClick = { onProductClick(product.id) },
                                        onToggleFavorite = { viewModel.onEvent(CustomerShopEvent.ToggleFavorite(product.id)) },
                                        onAdd = {
                                            viewModel.onEvent(CustomerShopEvent.AddToCart(product))
                                            appContainer.toastManager.success("Added ${product.displayTitle} to cart")
                                        },
                                        onDecrement = { viewModel.onEvent(CustomerShopEvent.DecrementFromCart(product.id)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowProducts.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    val gridCategories = state.categories.filterNot { it.isAccordion || it.children.isNotEmpty() }

                    // 3. Tight 2-column Full-Bleed Visual Category Cards (backend-managed or fallback)
                    item(key = "cat_heading") {
                        Text(
                            text = "Browse Categories",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = AppSpacing.md)
                        )
                    }

                    if (gridCategories.isNotEmpty()) {
                        item(key = "cat_backend_grid") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                gridCategories.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        pair.forEach { cat ->
                                            VisualCategoryCard(
                                                title = cat.name,
                                                subtitle = cat.subtitle.orEmpty(),
                                                imageRes = categoryFallbackDrawable(cat),
                                                imageUrl = cat.imageUrl,
                                                onClick = { viewModel.onEvent(CustomerShopEvent.ApplyCategoryPreset(cat)) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Offline fallback if catalog hasn't finished loading yet
                        item(key = "cat_fallback_grid") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    VisualCategoryCard(
                                        title = "New Packages",
                                        subtitle = "Cylinder + Regulator",
                                        imageRes = R.drawable.prod_omera_package,
                                        onClick = { viewModel.onEvent(CustomerShopEvent.SelectCategory(ShopCategoryFilter.PACKAGES)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    VisualCategoryCard(
                                        title = "1 & 2 Burner Stoves",
                                        subtitle = "Steel & glass top",
                                        imageRes = R.drawable.prod_stove_double,
                                        onClick = { viewModel.onEvent(CustomerShopEvent.SearchChanged("Stove")) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    VisualCategoryCard(
                                        title = "Gas Regulators",
                                        subtitle = "22 mm safety valves",
                                        imageRes = R.drawable.prod_regulator,
                                        onClick = { viewModel.onEvent(CustomerShopEvent.SearchChanged("Regulator")) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    VisualCategoryCard(
                                        title = "Gas Hose Pipes",
                                        subtitle = "Flame-resistant + clamps",
                                        imageRes = R.drawable.prod_hose_pipe,
                                        onClick = { viewModel.onEvent(CustomerShopEvent.SearchChanged("Pipe")) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "cat_setup_banner") {
                        Spacer(modifier = Modifier.height(2.dp))
                        CompleteSetupBannerCard(
                            onClick = { onSelectCategory(ShopCategoryFilter.PACKAGES) },
                            modifier = Modifier.padding(horizontal = AppSpacing.md)
                        )
                    }
                }
            }
            }
        }

        FloatingCartBar(
            itemCount = cartState.totalItemCount,
            totalAmount = cartState.total,
            onViewCart = onOpenCart,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
