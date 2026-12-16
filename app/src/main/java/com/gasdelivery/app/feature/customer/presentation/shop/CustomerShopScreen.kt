package com.gasdelivery.app.feature.customer.presentation.shop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.gasdelivery.app.core.designsystem.components.ShimmerBox
import com.gasdelivery.app.core.designsystem.components.StaggeredSlideDownItem
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.TealLight
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.customer.presentation.components.CompleteSetupBannerCard
import com.gasdelivery.app.feature.customer.presentation.components.BrandFilterSlider
import com.gasdelivery.app.feature.customer.presentation.components.FilterProductsBottomSheet
import com.gasdelivery.app.feature.customer.presentation.components.FloatingCartBar
import com.gasdelivery.app.feature.customer.presentation.components.HeroBannerAction
import com.gasdelivery.app.feature.customer.presentation.components.HeroBannerCarousel
import com.gasdelivery.app.feature.customer.presentation.components.LpgTrustStripCard
import com.gasdelivery.app.feature.customer.presentation.components.ProductGridCard
import com.gasdelivery.app.feature.customer.presentation.components.ProductListCard
import com.gasdelivery.app.feature.customer.presentation.components.PromoOfferCard
import com.gasdelivery.app.feature.customer.presentation.components.QuickCategoryTileRow
import com.gasdelivery.app.feature.customer.presentation.components.SearchAndFilterBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerShopScreen(
    appContainer: AppContainer,
    initialCategoryFilter: ShopCategoryFilter? = null,
    initialBrandId: Long? = null,
    onConsumeInitialFilters: () -> Unit = {},
    onProductClick: (Long) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    viewModel: CustomerShopViewModel = viewModel(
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
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showSortMenu by remember { mutableStateOf(false) }

    val isSearchingOrFiltering = state.searchQuery.isNotBlank() || state.hasActiveFilters

    // Pressing system Back while viewing a filtered category/banner/search returns to Home instead of exiting
    BackHandler(enabled = isSearchingOrFiltering) {
        viewModel.onEvent(CustomerShopEvent.ResetFilters)
        scope.launch { listState.animateScrollToItem(0) }
    }

    LaunchedEffect(initialCategoryFilter, initialBrandId) {
        if (initialCategoryFilter != null || initialBrandId != null) {
            if (initialCategoryFilter != null) {
                viewModel.onEvent(CustomerShopEvent.SelectCategory(initialCategoryFilter))
            }
            if (initialBrandId != null) {
                viewModel.onEvent(CustomerShopEvent.SelectBrand(initialBrandId))
            }
            onConsumeInitialFilters()
        }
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

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.onEvent(CustomerShopEvent.Refresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            AnimatedContent(
                targetState = Triple(state.isLoading, state.error != null && state.products.isEmpty(), state.products.isEmpty()),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "shop_content_state"
            ) { (loading, hasError, isEmpty) ->
                when {
                    loading -> AppLoadingState(
                        message = "এলপিজি ক্যাটালগ লোড হচ্ছে…",
                        subtitle = "আজকের লাইভ সিলিন্ডার দাম আনা হচ্ছে"
                    )
                    hasError -> ErrorState(
                        message = state.error?.asString() ?: stringResource(R.string.error_generic),
                        actionLabel = stringResource(R.string.retry),
                        onRetry = { viewModel.onEvent(CustomerShopEvent.Retry) }
                    )
                    isEmpty -> EmptyState(
                        title = stringResource(R.string.empty_title),
                        message = stringResource(R.string.shop_empty_catalog),
                        actionLabel = stringResource(R.string.refresh),
                        onAction = { viewModel.onEvent(CustomerShopEvent.Retry) }
                    )
                    else -> {
                        val visibleProducts = state.filteredProducts
                        val hasLargeProductList = !isSearchingOrFiltering || visibleProducts.size > 6
                        var isSearchBarVisible by remember { mutableStateOf(true) }
                        val searchScrollConnection = remember(hasLargeProductList) {
                            object : NestedScrollConnection {
                                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                                    if (!hasLargeProductList) {
                                        isSearchBarVisible = true
                                        return Offset.Zero
                                    }
                                    if (available.y < -8f) {
                                        isSearchBarVisible = false
                                    } else if (available.y > 8f) {
                                        isSearchBarVisible = true
                                    }
                                    return Offset.Zero
                                }
                            }
                        }
                        val atTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
                        val showSearchBar = !hasLargeProductList || isSearchBarVisible || atTop || state.searchQuery.isNotEmpty()

                        Column(modifier = Modifier.fillMaxSize()) {
                            AnimatedVisibility(
                                visible = showSearchBar,
                                enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(180)),
                                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(150))
                            ) {
                                SearchAndFilterBar(
                                    query = state.searchQuery,
                                    hasActiveFilters = state.hasActiveFilters,
                                    onQueryChange = { viewModel.onEvent(CustomerShopEvent.SearchChanged(it)) },
                                    onOpenFilter = { viewModel.onEvent(CustomerShopEvent.OpenFilterSheet) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(horizontal = AppSpacing.md, vertical = 6.dp)
                                )
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .nestedScroll(searchScrollConnection),
                                contentPadding = PaddingValues(
                                    top = 2.dp,
                                    bottom = if (cartState.isEmpty) AppSpacing.lg else 96.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // 1. Auto-sliding Hero Banner directly beneath the collapsible Search bar
                                if (!isSearchingOrFiltering) {
                                    item(key = "hero_banner") {
                                        StaggeredSlideDownItem(index = 0) {
                                            HeroBannerCarousel(
                                                banners = state.banners,
                                                onActionClick = { action ->
                                                    when (action) {
                                                        HeroBannerAction.ORDER_REFILL -> {
                                                            viewModel.onEvent(CustomerShopEvent.SelectCategory(ShopCategoryFilter.REFILLS))
                                                            scope.launch { listState.animateScrollToItem(1) }
                                                        }
                                                        HeroBannerAction.VIEW_PACKAGES -> {
                                                            viewModel.onEvent(CustomerShopEvent.SelectCategory(ShopCategoryFilter.PACKAGES))
                                                            scope.launch { listState.animateScrollToItem(1) }
                                                        }
                                                        HeroBannerAction.VIEW_ACCESSORIES -> {
                                                            viewModel.onEvent(CustomerShopEvent.SelectCategory(ShopCategoryFilter.ACCESSORIES))
                                                            scope.launch { listState.animateScrollToItem(1) }
                                                        }
                                                        HeroBannerAction.TRACK_ORDERS -> onOpenOrders()
                                                        HeroBannerAction.NONE -> Unit
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                            // 3. Visual 4-tile Category Strip + Tightly-paired Subtle LPG Trust Strip + Special Offer Banner
                            if (!isSearchingOrFiltering) {
                                item(key = "quick_categories_and_trust") {
                                    StaggeredSlideDownItem(index = 1) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            QuickCategoryTileRow(
                                                selectedCategory = state.selectedCategory,
                                                onSelectCategory = { viewModel.onEvent(CustomerShopEvent.SelectCategory(it)) },
                                                modifier = Modifier.padding(horizontal = AppSpacing.md)
                                            )
                                            LpgTrustStripCard(
                                                modifier = Modifier.padding(horizontal = AppSpacing.md)
                                            )
                                        }
                                    }
                                }

                                item(key = "promo_offer") {
                                    StaggeredSlideDownItem(index = 2) {
                                        PromoOfferCard(
                                            onOrderRefillClick = {
                                                viewModel.onEvent(CustomerShopEvent.SelectCategory(ShopCategoryFilter.REFILLS))
                                            },
                                            modifier = Modifier.padding(horizontal = AppSpacing.md)
                                        )
                                    }
                                }
                            }

                            // 4. Tactile Horizontal Brand Tab Slider (All 7 Brands)
                            if (state.brands.isNotEmpty() && state.selectedCategory != ShopCategoryFilter.ACCESSORIES) {
                                item(key = "brand_pills") {
                                    StaggeredSlideDownItem(index = 4) {
                                        BrandFilterSlider(
                                            brands = state.brands,
                                            totalProductsCount = state.products.size,
                                            selectedBrandId = state.selectedBrandId,
                                            isAllSelected = state.selectedBrandId == null && state.selectedCategory == ShopCategoryFilter.ALL,
                                            onSelectAll = {
                                                isSearchBarVisible = true
                                                viewModel.onEvent(CustomerShopEvent.ResetFilters)
                                            },
                                            onSelectBrand = { brandId ->
                                                isSearchBarVisible = true
                                                viewModel.onEvent(CustomerShopEvent.SelectBrand(brandId))
                                                scope.launch { listState.animateScrollToItem(0) }
                                            }
                                        )
                                    }
                                }
                            }

                            // 5. Results Header + Back to Home pill (when filtered) + Sort + Grid/List Toggle
                            item(key = "catalog_toolbar") {
                                StaggeredSlideDownItem(index = 5) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = AppSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isSearchingOrFiltering) {
                                        Surface(
                                            onClick = {
                                                viewModel.onEvent(CustomerShopEvent.ResetFilters)
                                                scope.launch { listState.animateScrollToItem(0) }
                                            },
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(AppRadius.pill)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                    contentDescription = "Back to Home",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "হোমে ফিরুন (Back to Home)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.5.dp)
                                                .height(28.dp)
                                                .clip(RoundedCornerShape(AppRadius.pill))
                                                .background(
                                                    Brush.verticalGradient(listOf(FlameOrange, FlameAmber))
                                                )
                                        )
                                        Column {
                                            Text(
                                                text = when (state.selectedCategory) {
                                                    ShopCategoryFilter.ALL -> "জনপ্রিয় গ্যাস পণ্য (Products)"
                                                    ShopCategoryFilter.REFILLS -> "রিফিল সিলিন্ডার (Refills)"
                                                    ShopCategoryFilter.PACKAGES -> "নতুন প্যাকেজ (Packages)"
                                                    ShopCategoryFilter.ACCESSORIES -> "চুলা ও পাইপ (Accessories)"
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${visibleProducts.size} টি পণ্য পাওয়া যাচ্ছে",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                                        text = "সাজান (Sort)",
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

                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(AppRadius.sm)
                                        ) {
                                            Row {
                                                IconButton(
                                                    onClick = { viewModel.onEvent(CustomerShopEvent.ToggleLayoutMode(true)) },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.GridView,
                                                        contentDescription = "Grid view",
                                                        tint = if (state.isGridView) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { viewModel.onEvent(CustomerShopEvent.ToggleLayoutMode(false)) },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                                        contentDescription = "List view",
                                                        tint = if (!state.isGridView) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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

                            // 6. Tight 2-Column Full-Bleed Product Grid (6.dp gap) OR List View
                            if (visibleProducts.isEmpty()) {
                                item(key = "no_matches") {
                                    EmptyState(
                                        title = "কোনো পণ্য পাওয়া যায়নি (No matches)",
                                        message = "অন্য নাম বা ফিল্টার দিয়ে চেষ্টা করুন।",
                                        actionLabel = "ফিল্টার রিসেট (Reset)",
                                        onAction = { viewModel.onEvent(CustomerShopEvent.ResetFilters) }
                                    )
                                }
                            } else if (state.isGridView) {
                                val rows = visibleProducts.chunked(2)
                                itemsIndexed(rows, key = { _, pair -> "row_${pair.first().id}" }) { rowIndex, rowProducts ->
                                    StaggeredSlideDownItem(index = (rowIndex + 1).coerceAtMost(5)) {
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
                                                    onDecrement = {
                                                        viewModel.onEvent(CustomerShopEvent.DecrementFromCart(product.id))
                                                    },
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
                                itemsIndexed(visibleProducts, key = { _, item -> "list_${item.id}" }) { idx, product ->
                                    StaggeredSlideDownItem(index = (idx + 1).coerceAtMost(5)) {
                                        ProductListCard(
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
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        )
                                    }
                                }
                            }

                            // 7. Complete Kitchen Setup Banner Footer
                            item(key = "setup_footer") {
                                StaggeredSlideDownItem(index = 2) {
                                    Column {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        CompleteSetupBannerCard(
                                            onClick = {
                                                viewModel.onEvent(CustomerShopEvent.SelectCategory(ShopCategoryFilter.PACKAGES))
                                                scope.launch { listState.animateScrollToItem(0) }
                                            },
                                            modifier = Modifier.padding(horizontal = AppSpacing.md)
                                        )
                                    }
                                }
                            }
                        }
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

@Composable
private fun ShopLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md)
                .height(44.dp),
            shape = RoundedCornerShape(AppRadius.pill)
        )
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(204.dp),
            shape = RoundedCornerShape(0.dp)
        )
        Column(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(228.dp),
                    shape = RoundedCornerShape(AppRadius.lg)
                )
                ShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(228.dp),
                    shape = RoundedCornerShape(AppRadius.lg)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(228.dp),
                    shape = RoundedCornerShape(AppRadius.lg)
                )
                ShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(228.dp),
                    shape = RoundedCornerShape(AppRadius.lg)
                )
            }
        }
    }
}
