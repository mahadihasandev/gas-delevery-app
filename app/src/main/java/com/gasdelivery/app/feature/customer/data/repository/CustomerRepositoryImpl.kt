package com.gasdelivery.app.feature.customer.data.repository

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.onSuccess
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.mapData
import com.gasdelivery.app.feature.customer.data.dto.CancelOrderRequestDto
import com.gasdelivery.app.feature.customer.data.dto.CreateCustomerOrderRequestDto
import com.gasdelivery.app.feature.customer.data.dto.OrderItemRequestDto
import com.gasdelivery.app.feature.customer.data.dto.toDomain
import com.gasdelivery.app.feature.customer.domain.CartManager
import com.gasdelivery.app.feature.customer.domain.model.CatalogData
import com.gasdelivery.app.feature.customer.domain.model.OrderTrackingInfo
import com.gasdelivery.app.feature.customer.domain.repository.CustomerRepository
import com.gasdelivery.app.feature.customer.domain.repository.PlaceOrderInput
import com.gasdelivery.app.feature.customer.domain.repository.ProductDetailBundle
import com.gasdelivery.app.feature.order.data.dto.toDomain
import com.gasdelivery.app.feature.order.domain.model.Order

class CustomerRepositoryImpl(
    private val api: GasDeliveryApi,
    private val cartManager: CartManager
) : CustomerRepository {

    @Volatile
    private var cachedCatalog: CatalogData? = null

    override suspend fun getCatalog(forceRefresh: Boolean): AppResult<CatalogData> {
        if (!forceRefresh) {
            cachedCatalog?.let { return AppResult.Success(it) }
        }
        return api.getCatalog()
            .mapData { it.toDomain() }
            .onSuccess { catalog ->
                cachedCatalog = catalog
                cartManager.setDeliveryFee(catalog.deliveryFee)
            }
    }

    override fun getCachedProductDetail(productId: Long): ProductDetailBundle? {
        val all = cachedCatalog?.products ?: return null
        val product = all.firstOrNull { it.id == productId } ?: return null
        val related = all
            .filter { it.id != product.id }
            .sortedByDescending {
                (if (it.category == product.category) 2 else 0) +
                    (if (it.brandId != null && it.brandId == product.brandId) 1 else 0)
            }
            .take(6)
        return ProductDetailBundle(product = product, relatedProducts = related)
    }

    override suspend fun getProductDetail(productId: Long): AppResult<ProductDetailBundle> {
        getCachedProductDetail(productId)?.let { return AppResult.Success(it) }
        val catalogResult = getCatalog(forceRefresh = false)
        return when (catalogResult) {
            is AppResult.Error -> catalogResult
            is AppResult.Success -> {
                getCachedProductDetail(productId)?.let { AppResult.Success(it) }
                    ?: AppResult.Error(AppError.Server(code = 404, message = "Product not found"))
            }
        }
    }

    override suspend fun getOrders(status: String): AppResult<List<Order>> =
        api.getCustomerOrders(status).mapData { list -> list.map { it.toDomain() } }

    override suspend fun placeOrder(input: PlaceOrderInput): AppResult<Order> {
        val request = CreateCustomerOrderRequestDto(
            items = input.items.map { OrderItemRequestDto(productId = it.product.id, quantity = it.quantity) },
            paymentMethod = input.paymentMethod.apiValue,
            bkashTrxId = input.bkashTrxId?.trim()?.uppercase()?.takeIf { it.isNotBlank() },
            bkashSender = input.bkashSender?.trim()?.takeIf { it.isNotBlank() },
            phone = input.phone.trim(),
            address = input.address.trim(),
            area = input.area?.trim()?.takeIf { it.isNotBlank() },
            landmark = input.landmark?.trim()?.takeIf { it.isNotBlank() },
            lat = input.lat,
            lng = input.lng,
            notes = input.notes?.trim()?.takeIf { it.isNotBlank() }
        )
        return api.createCustomerOrder(request).mapData { it.toDomain() }
    }

    override suspend fun getOrderDetail(code: String): AppResult<Order> =
        api.getCustomerOrderDetail(code).mapData { it.toDomain() }

    override suspend fun getOrderTracking(code: String): AppResult<OrderTrackingInfo> =
        api.getCustomerOrderTracking(code).mapData { it.toDomain() }

    override suspend fun cancelOrder(code: String, reason: String): AppResult<Order> =
        api.cancelCustomerOrder(code, CancelOrderRequestDto(reason = reason)).mapData { it.toDomain() }
}
