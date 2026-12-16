package com.gasdelivery.app.feature.customer.domain

import com.gasdelivery.app.feature.customer.domain.model.CartItem
import com.gasdelivery.app.feature.customer.domain.model.CartState
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Shared reactive shopping cart held in [com.gasdelivery.app.di.AppContainer].
 * Drives the floating cart bar, bottom nav badge, and checkout screen with instant updates.
 */
class CartManager {
    private val _state = MutableStateFlow(CartState())
    val state: StateFlow<CartState> = _state.asStateFlow()

    fun setDeliveryFee(fee: Double) {
        _state.update { it.copy(deliveryFee = fee.coerceAtLeast(0.0)) }
    }

    fun addProduct(product: CatalogProduct) {
        _state.update { current ->
            val existing = current.items.firstOrNull { it.product.id == product.id }
            val updated = if (existing != null) {
                current.items.map {
                    if (it.product.id == product.id) {
                        it.copy(product = product, quantity = (it.quantity + 1).coerceAtMost(20))
                    } else {
                        it
                    }
                }
            } else {
                current.items + CartItem(product = product, quantity = 1)
            }
            current.copy(items = updated)
        }
    }

    fun decrementProduct(productId: Long) {
        _state.update { current ->
            val updated = current.items.mapNotNull { item ->
                if (item.product.id != productId) {
                    item
                } else if (item.quantity > 1) {
                    item.copy(quantity = item.quantity - 1)
                } else {
                    null
                }
            }
            current.copy(items = updated)
        }
    }

    fun removeProduct(productId: Long) {
        _state.update { current ->
            current.copy(items = current.items.filterNot { it.product.id == productId })
        }
    }

    fun clear() {
        _state.update { it.copy(items = emptyList()) }
    }
}
