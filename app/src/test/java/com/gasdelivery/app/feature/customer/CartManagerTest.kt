package com.gasdelivery.app.feature.customer

import com.gasdelivery.app.feature.customer.domain.CartManager
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import com.gasdelivery.app.feature.customer.domain.model.ProductCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartManagerTest {

    private val refillProduct = CatalogProduct(
        id = 1L,
        category = ProductCategory.REFILL,
        typeLabel = "Refill",
        name = "12 kg Refill Cylinder",
        brandId = 1L,
        brandName = "Bashundhara LP Gas",
        sizeKg = 12.0,
        description = null,
        price = 1450.0,
        priceUpdatedAt = null
    )

    private val stoveProduct = CatalogProduct(
        id = 2L,
        category = ProductCategory.ACCESSORY,
        typeLabel = "Accessory",
        name = "2-Burner Gas Stove",
        brandId = null,
        brandName = null,
        sizeKg = null,
        description = null,
        price = 2650.0,
        priceUpdatedAt = null
    )

    @Test
    fun `tracks totals, quantities, and empty cylinders expected for refills only`() {
        val cart = CartManager()
        cart.setDeliveryFee(50.0)

        cart.addProduct(refillProduct)
        cart.addProduct(refillProduct)
        cart.addProduct(stoveProduct)

        val state = cart.state.value
        assertEquals(3, state.totalItemCount)
        assertEquals(2, state.emptyCylindersExpected)
        assertEquals(5550.0, state.subtotal, 0.01)
        assertEquals(5600.0, state.total, 0.01)

        cart.decrementProduct(refillProduct.id)
        assertEquals(1, cart.state.value.quantityOf(refillProduct.id))
        assertEquals(1, cart.state.value.emptyCylindersExpected)

        cart.clear()
        assertTrue(cart.state.value.isEmpty)
        assertEquals(0.0, cart.state.value.total, 0.01)
    }
}
