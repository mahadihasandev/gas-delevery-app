package com.gasdelivery.app.feature.customer.presentation.shop

import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.feature.customer.domain.CartManager
import com.gasdelivery.app.feature.customer.domain.model.CatalogCategory
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import com.gasdelivery.app.feature.customer.domain.model.GasBrand
import com.gasdelivery.app.feature.customer.domain.model.HomeBanner
import com.gasdelivery.app.feature.customer.domain.model.ProductCategory
import com.gasdelivery.app.feature.customer.domain.repository.CustomerRepository

enum class ShopCategoryFilter {
    ALL,
    REFILLS,
    PACKAGES,
    ACCESSORIES
}

enum class ShopSortOrder(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

data class CustomerShopUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: UiText? = null,
    val banners: List<HomeBanner> = emptyList(),
    val categories: List<CatalogCategory> = emptyList(),
    val brands: List<GasBrand> = emptyList(),
    val products: List<CatalogProduct> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ShopCategoryFilter = ShopCategoryFilter.ALL,
    val selectedCategoryId: Long? = null,
    val selectedBrandId: Long? = null,
    val sortOrder: ShopSortOrder = ShopSortOrder.FEATURED,
    val isGridView: Boolean = true,
    val priceRange: ClosedFloatingPointRange<Float> = 0f..6000f,
    val minCatalogPrice: Float = 0f,
    val maxCatalogPrice: Float = 6000f,
    val favoriteIds: Set<Long> = emptySet(),
    val showFilterSheet: Boolean = false
) : UiState {

    val filteredProducts: List<CatalogProduct>
        get() {
            val query = searchQuery.trim().lowercase()
            val base = products.filter { p ->
                val matchesCategory = when (selectedCategory) {
                    ShopCategoryFilter.ALL -> true
                    ShopCategoryFilter.REFILLS -> p.category == ProductCategory.REFILL
                    ShopCategoryFilter.PACKAGES -> p.category == ProductCategory.PACKAGE
                    ShopCategoryFilter.ACCESSORIES -> p.category == ProductCategory.ACCESSORY
                }
                val matchesBrand = selectedBrandId == null || p.brandId == selectedBrandId
                val matchesPrice = p.price.toFloat() in priceRange
                val matchesQuery = query.isEmpty() ||
                    p.name.lowercase().contains(query) ||
                    p.brandName.orEmpty().lowercase().contains(query) ||
                    p.typeLabel.lowercase().contains(query) ||
                    p.description.orEmpty().lowercase().contains(query)
                matchesCategory && matchesBrand && matchesPrice && matchesQuery
            }
            return when (sortOrder) {
                ShopSortOrder.FEATURED -> base
                ShopSortOrder.PRICE_LOW_HIGH -> base.sortedBy { it.price }
                ShopSortOrder.PRICE_HIGH_LOW -> base.sortedByDescending { it.price }
            }
        }

    val hasActiveFilters: Boolean
        get() = selectedCategory != ShopCategoryFilter.ALL ||
            selectedCategoryId != null ||
            selectedBrandId != null ||
            priceRange.start > minCatalogPrice ||
            priceRange.endInclusive < maxCatalogPrice
}

sealed interface CustomerShopEvent : UiEvent {
    data object Refresh : CustomerShopEvent
    data object Retry : CustomerShopEvent
    data class SearchChanged(val query: String) : CustomerShopEvent
    data class SelectCategory(val category: ShopCategoryFilter) : CustomerShopEvent
    data class ApplyCategoryPreset(val category: CatalogCategory) : CustomerShopEvent
    data class SelectBrand(val brandId: Long?) : CustomerShopEvent
    data class SelectSort(val sort: ShopSortOrder) : CustomerShopEvent
    data class ToggleLayoutMode(val isGrid: Boolean) : CustomerShopEvent
    data class ToggleFavorite(val productId: Long) : CustomerShopEvent
    data object OpenFilterSheet : CustomerShopEvent
    data object CloseFilterSheet : CustomerShopEvent
    data class ApplyFilters(
        val category: ShopCategoryFilter,
        val brandId: Long?,
        val priceRange: ClosedFloatingPointRange<Float>,
        val categoryId: Long? = null,
        val searchKeyword: String? = null
    ) : CustomerShopEvent
    data object ResetFilters : CustomerShopEvent
    data class AddToCart(val product: CatalogProduct) : CustomerShopEvent
    data class DecrementFromCart(val productId: Long) : CustomerShopEvent
}

sealed interface CustomerShopEffect : UiEffect

class CustomerShopViewModel(
    private val customerRepository: CustomerRepository,
    val cartManager: CartManager
) : BaseViewModel<CustomerShopUiState, CustomerShopEvent, CustomerShopEffect>(CustomerShopUiState()) {

    init {
        loadCatalog(forceRefresh = false, isPullToRefresh = false)
    }

    override fun onEvent(event: CustomerShopEvent) {
        when (event) {
            CustomerShopEvent.Refresh -> loadCatalog(forceRefresh = true, isPullToRefresh = true)
            CustomerShopEvent.Retry -> loadCatalog(forceRefresh = true, isPullToRefresh = false)
            is CustomerShopEvent.SearchChanged -> updateState { copy(searchQuery = event.query) }
            is CustomerShopEvent.SelectCategory -> updateState {
                copy(
                    selectedCategory = event.category,
                    selectedCategoryId = null,
                    selectedBrandId = if (event.category == ShopCategoryFilter.ACCESSORIES) null else selectedBrandId
                )
            }
            is CustomerShopEvent.ApplyCategoryPreset -> updateState {
                val filter = when (event.category.filterType.lowercase()) {
                    "refill" -> ShopCategoryFilter.REFILLS
                    "package" -> ShopCategoryFilter.PACKAGES
                    "accessory" -> ShopCategoryFilter.ACCESSORIES
                    else -> ShopCategoryFilter.ALL
                }
                copy(
                    selectedCategory = filter,
                    selectedCategoryId = event.category.id,
                    selectedBrandId = event.category.brandId,
                    searchQuery = event.category.searchKeyword.orEmpty()
                )
            }
            is CustomerShopEvent.SelectBrand -> updateState {
                copy(selectedBrandId = if (selectedBrandId == event.brandId) null else event.brandId)
            }
            is CustomerShopEvent.SelectSort -> updateState { copy(sortOrder = event.sort) }
            is CustomerShopEvent.ToggleLayoutMode -> updateState { copy(isGridView = event.isGrid) }
            is CustomerShopEvent.ToggleFavorite -> updateState {
                val updated = if (event.productId in favoriteIds) {
                    favoriteIds - event.productId
                } else {
                    favoriteIds + event.productId
                }
                copy(favoriteIds = updated)
            }
            CustomerShopEvent.OpenFilterSheet -> updateState { copy(showFilterSheet = true) }
            CustomerShopEvent.CloseFilterSheet -> updateState { copy(showFilterSheet = false) }
            is CustomerShopEvent.ApplyFilters -> updateState {
                copy(
                    selectedCategory = event.category,
                    selectedCategoryId = event.categoryId,
                    selectedBrandId = event.brandId,
                    priceRange = event.priceRange,
                    searchQuery = event.searchKeyword ?: searchQuery,
                    showFilterSheet = false
                )
            }
            CustomerShopEvent.ResetFilters -> updateState {
                copy(
                    selectedCategory = ShopCategoryFilter.ALL,
                    selectedCategoryId = null,
                    selectedBrandId = null,
                    searchQuery = "",
                    sortOrder = ShopSortOrder.FEATURED,
                    priceRange = minCatalogPrice..maxCatalogPrice
                )
            }
            is CustomerShopEvent.AddToCart -> cartManager.addProduct(event.product)
            is CustomerShopEvent.DecrementFromCart -> cartManager.decrementProduct(event.productId)
        }
    }

    private fun loadCatalog(forceRefresh: Boolean, isPullToRefresh: Boolean) {
        executeResult(
            call = { customerRepository.getCatalog(forceRefresh) },
            onStart = {
                updateState {
                    if (isPullToRefresh) copy(isRefreshing = true, error = null)
                    else copy(isLoading = products.isEmpty(), error = null)
                }
            },
            onSuccess = { catalog ->
                val minP = catalog.products.minOfOrNull { it.price.toFloat() } ?: 0f
                val maxP = catalog.products.maxOfOrNull { it.price.toFloat() } ?: 6000f
                val resetRange = currentState.products.isEmpty()
                updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = null,
                        banners = catalog.banners,
                        categories = catalog.categories,
                        brands = catalog.brands,
                        products = catalog.products,
                        minCatalogPrice = minP,
                        maxCatalogPrice = maxP,
                        priceRange = if (resetRange) minP..maxP else priceRange
                    )
                }
            },
            onError = { err ->
                updateState {
                    copy(isLoading = false, isRefreshing = false, error = err.toUiText())
                }
            }
        )
    }
}
