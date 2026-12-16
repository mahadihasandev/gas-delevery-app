package com.gasdelivery.app.util

import androidx.datastore.preferences.core.Preferences
import com.gasdelivery.app.core.storage.KeyValueStore
import com.gasdelivery.app.feature.auth.domain.model.Rider
import com.gasdelivery.app.feature.home.domain.model.TodaySummary
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderCustomer
import com.gasdelivery.app.feature.order.domain.model.OrderDelivery
import com.gasdelivery.app.feature.order.domain.model.OrderItem
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.OrderTimeline
import com.gasdelivery.app.feature.order.domain.model.OrderTotals
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import com.gasdelivery.app.feature.order.domain.model.PaymentStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeKeyValueStore : KeyValueStore {
    private val mapFlow = MutableStateFlow<Map<Preferences.Key<*>, Any>>(emptyMap())

    @Suppress("UNCHECKED_CAST")
    override fun <T> observe(key: Preferences.Key<T>): Flow<T?> =
        mapFlow.map { it[key] as? T }

    @Suppress("UNCHECKED_CAST")
    override suspend fun <T> get(key: Preferences.Key<T>): T? =
        mapFlow.value[key] as? T

    override suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        mapFlow.value = mapFlow.value.toMutableMap().apply { put(key, value as Any) }
    }

    override suspend fun <T> remove(key: Preferences.Key<T>) {
        mapFlow.value = mapFlow.value.toMutableMap().apply { remove(key) }
    }

    override suspend fun clear() {
        mapFlow.value = emptyMap()
    }
}

object FakeTestFixtures {
    fun sampleRider(isOnDuty: Boolean = false): Rider = Rider(
        id = 3L,
        name = "Rahim",
        phone = "01710000001",
        isOnDuty = isOnDuty,
        dutyStartedAt = if (isOnDuty) "2026-12-11T09:00:00+06:00" else null,
        cashInHand = 8700.0
    )

    fun sampleSummary(): TodaySummary = TodaySummary(
        deliveries = 6,
        activeOrders = 2,
        cashCollected = 8700.0,
        bkashCollected = 2900.0,
        cashInHand = 8700.0,
        emptyCylindersReceived = 5
    )

    fun sampleOrder(
        code: String = "GD-261211-0042",
        status: OrderStatus = OrderStatus.ASSIGNED,
        amountDue: Double = 2950.0,
        expectedEmpty: Int = 2,
        paymentMethod: PaymentMethod? = null,
        paymentStatus: PaymentStatus = PaymentStatus.UNPAID
    ): Order = Order(
        code = code,
        status = status,
        statusLabel = status.apiValue,
        paymentStatus = paymentStatus,
        paymentStatusLabel = paymentStatus.apiValue,
        paymentMethod = paymentMethod,
        customer = OrderCustomer(
            name = "Ayesha Rahman",
            phone = "01811000001",
            altPhone = null
        ),
        delivery = OrderDelivery(
            address = "House 12, Road 7, Dhanmondi",
            area = "Dhanmondi",
            landmark = "Near Rapa Plaza",
            lat = 23.7461,
            lng = 90.3742
        ),
        items = listOf(
            OrderItem(
                name = "Bashundhara 12 kg Refill",
                type = "refill",
                typeLabel = "Refill",
                unitPrice = 1450.0,
                quantity = 2,
                lineTotal = 2900.0
            )
        ),
        totals = OrderTotals(
            subtotal = 2900.0,
            deliveryFee = 50.0,
            discount = 0.0,
            total = 2950.0,
            amountPaid = 0.0,
            amountDue = amountDue
        ),
        emptyCylindersExpected = expectedEmpty,
        emptyCylindersReceived = null,
        notes = "Call before arriving",
        riderNotes = null,
        payment = null,
        timeline = OrderTimeline(
            createdAt = "2026-12-11T19:00:00+06:00",
            assignedAt = "2026-12-11T19:15:00+06:00",
            outForDeliveryAt = null,
            deliveredAt = null,
            cancelledAt = null
        )
    )
}
