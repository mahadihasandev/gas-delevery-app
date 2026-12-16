package com.gasdelivery.app.core.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations across Customer storefront, Unified Auth, and Rider workspace.
 */
sealed interface AppRoute {
    // Auth
    @Serializable
    data object Login : AppRoute

    @Serializable
    data object Register : AppRoute

    // Customer Mode (Default Entry)
    @Serializable
    data object CustomerGraph : AppRoute

    @Serializable
    data object CustomerShop : AppRoute

    @Serializable
    data object CustomerCategories : AppRoute

    @Serializable
    data object CustomerCart : AppRoute

    @Serializable
    data object CustomerOrders : AppRoute

    @Serializable
    data object CustomerProfile : AppRoute

    @Serializable
    data class CustomerOrderTracking(val orderCode: String) : AppRoute

    @Serializable
    data class ProductDetail(val productId: Long) : AppRoute

    // Delivery Employee / Rider Mode (Auto-activated on staff login)
    @Serializable
    data object MainGraph : AppRoute

    @Serializable
    data object Home : AppRoute

    @Serializable
    data object History : AppRoute

    @Serializable
    data object Profile : AppRoute

    @Serializable
    data class OrderDetail(val orderCode: String) : AppRoute

    // Admin & Manager Dashboard Mode (Auto-activated on admin/manager login)
    @Serializable
    data object AdminGraph : AppRoute

    @Serializable
    data object AdminOverview : AppRoute

    @Serializable
    data object AdminOrders : AppRoute

    @Serializable
    data object AdminRiders : AppRoute

    @Serializable
    data object AdminOps : AppRoute

    @Serializable
    data object AdminAccount : AppRoute

    @Serializable
    data object AdminCreateOrder : AppRoute

    @Serializable
    data object AdminPrices : AppRoute

    @Serializable
    data object AdminBrands : AppRoute

    @Serializable
    data object AdminCategories : AppRoute

    @Serializable
    data object AdminBanners : AppRoute

    @Serializable
    data object AdminSalesAccounts : AppRoute

    @Serializable
    data object AdminDealerPurchases : AppRoute
}
