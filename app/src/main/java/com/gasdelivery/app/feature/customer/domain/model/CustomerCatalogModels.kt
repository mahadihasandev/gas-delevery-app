package com.gasdelivery.app.feature.customer.domain.model

import com.gasdelivery.app.feature.order.domain.model.OrderStatus

enum class ProductCategory(val apiValue: String) {
    REFILL("refill"),
    PACKAGE("package"),
    ACCESSORY("accessory");

    companion object {
        fun fromApi(value: String?): ProductCategory =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: ACCESSORY
    }
}

data class GasBrand(
    val id: Long,
    val name: String,
    val slug: String
)

data class CatalogProduct(
    val id: Long,
    val category: ProductCategory,
    val typeLabel: String,
    val name: String,
    val brandId: Long?,
    val brandName: String?,
    val sizeKg: Double?,
    val description: String?,
    val price: Double,
    val priceUpdatedAt: String?,
    val imageUrl: String? = null
) {
    val displayTitle: String
        get() = if (!brandName.isNullOrBlank()) "$brandName $name" else name
}

data class HomeBanner(
    val id: Long,
    val tag: String?,
    val title: String,
    val subtitle: String?,
    val ctaLabel: String?,
    val actionType: String,
    val imageUrl: String
)

data class CatalogCategory(
    val id: Long,
    val parentId: Long? = null,
    val name: String,
    val slug: String,
    val subtitle: String? = null,
    val imageUrl: String? = null,
    val isAccordion: Boolean = false,
    val filterType: String = "all",
    val brandId: Long? = null,
    val searchKeyword: String? = null,
    val sortOrder: Int = 0,
    val children: List<CatalogCategory> = emptyList()
)

data class CatalogData(
    val banners: List<HomeBanner> = emptyList(),
    val categories: List<CatalogCategory> = emptyList(),
    val brands: List<GasBrand>,
    val products: List<CatalogProduct>,
    val deliveryFee: Double
)

data class CartItem(
    val product: CatalogProduct,
    val quantity: Int
) {
    val lineTotal: Double get() = product.price * quantity
}

data class CartState(
    val items: List<CartItem> = emptyList(),
    val deliveryFee: Double = 0.0
) {
    val isEmpty: Boolean get() = items.isEmpty()
    val totalItemCount: Int get() = items.sumOf { it.quantity }
    val subtotal: Double get() = items.sumOf { it.lineTotal }
    val total: Double get() = if (items.isEmpty()) 0.0 else subtotal + deliveryFee
    val emptyCylindersExpected: Int
        get() = items.filter { it.product.category == ProductCategory.REFILL }.sumOf { it.quantity }

    fun quantityOf(productId: Long): Int =
        items.firstOrNull { it.product.id == productId }?.quantity ?: 0
}

data class TrackedRider(
    val name: String,
    val phone: String?,
    val isOnDuty: Boolean,
    val lat: Double?,
    val lng: Double?,
    val lastLocationAt: String?,
    val isFresh: Boolean
)

data class TrackedDestination(
    val address: String,
    val area: String,
    val landmark: String?,
    val lat: Double?,
    val lng: Double?
)

data class TrailPoint(
    val lat: Double,
    val lng: Double,
    val recordedAt: String? = null
)

data class OrderTrackingInfo(
    val orderCode: String,
    val status: OrderStatus,
    val statusLabel: String,
    val trackingActive: Boolean,
    val rider: TrackedRider?,
    val destination: TrackedDestination,
    val trail: List<TrailPoint> = emptyList()
)
