package com.gasdelivery.app.feature.customer.domain.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.customer.domain.model.CartItem
import com.gasdelivery.app.feature.customer.domain.model.CatalogData
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import com.gasdelivery.app.feature.customer.domain.model.OrderTrackingInfo
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod

data class ProductDetailBundle(
    val product: CatalogProduct,
    val relatedProducts: List<CatalogProduct>
)

data class PlaceOrderInput(
    val items: List<CartItem>,
    val paymentMethod: PaymentMethod,
    val bkashTrxId: String? = null,
    val bkashSender: String? = null,
    val phone: String,
    val address: String,
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val notes: String? = null
)

interface CustomerRepository {
    suspend fun getCatalog(forceRefresh: Boolean = false): AppResult<CatalogData>
    fun getCachedProductDetail(productId: Long): ProductDetailBundle? = null
    suspend fun getProductDetail(productId: Long): AppResult<ProductDetailBundle>
    suspend fun getOrders(status: String = "all"): AppResult<List<Order>>
    suspend fun placeOrder(input: PlaceOrderInput): AppResult<Order>
    suspend fun getOrderDetail(code: String): AppResult<Order>
    suspend fun getOrderTracking(code: String): AppResult<OrderTrackingInfo>
    suspend fun cancelOrder(code: String, reason: String = "Cancelled by customer"): AppResult<Order>
}
