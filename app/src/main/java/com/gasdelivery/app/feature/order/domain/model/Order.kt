package com.gasdelivery.app.feature.order.domain.model

import com.gasdelivery.app.core.designsystem.components.StatusTone

enum class OrderStatus(val apiValue: String) {
    PENDING("pending"),
    ASSIGNED("assigned"),
    OUT_FOR_DELIVERY("out_for_delivery"),
    DELIVERED("delivered"),
    CANCELLED("cancelled"),
    UNKNOWN("unknown");

    fun toStatusTone(): StatusTone = when (this) {
        PENDING -> StatusTone.Pending
        ASSIGNED -> StatusTone.Assigned
        OUT_FOR_DELIVERY -> StatusTone.OutForDelivery
        DELIVERED -> StatusTone.Delivered
        CANCELLED -> StatusTone.Cancelled
        UNKNOWN -> StatusTone.Neutral
    }

    companion object {
        fun fromApi(value: String?): OrderStatus =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: UNKNOWN
    }
}

enum class PaymentStatus(val apiValue: String) {
    UNPAID("unpaid"),
    PENDING_VERIFICATION("pending_verification"),
    PAID("paid"),
    REJECTED("rejected"),
    UNKNOWN("unknown");

    fun toStatusTone(): StatusTone = when (this) {
        UNPAID -> StatusTone.Neutral
        PENDING_VERIFICATION -> StatusTone.Pending
        PAID -> StatusTone.Delivered
        REJECTED -> StatusTone.Cancelled
        UNKNOWN -> StatusTone.Neutral
    }

    companion object {
        fun fromApi(value: String?): PaymentStatus =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: UNKNOWN
    }
}

enum class PaymentMethod(val apiValue: String) {
    CASH("cash"),
    BKASH("bkash");

    companion object {
        fun fromApi(value: String?): PaymentMethod? =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
    }
}

data class Order(
    val code: String,
    val status: OrderStatus,
    val statusLabel: String,
    val paymentStatus: PaymentStatus,
    val paymentStatusLabel: String,
    val paymentMethod: PaymentMethod?,
    val customer: OrderCustomer,
    val rider: OrderRider? = null,
    val delivery: OrderDelivery,
    val items: List<OrderItem>,
    val totals: OrderTotals,
    val emptyCylindersExpected: Int,
    val emptyCylindersReceived: Int?,
    val notes: String?,
    val riderNotes: String?,
    val payment: OrderPayment?,
    val timeline: OrderTimeline
)

data class OrderCustomer(
    val name: String,
    val phone: String,
    val altPhone: String?
)

data class OrderRider(
    val id: Long,
    val name: String,
    val phone: String?,
    val isOnDuty: Boolean
)

data class OrderDelivery(
    val address: String,
    val area: String,
    val landmark: String?,
    val lat: Double?,
    val lng: Double?
)

data class OrderItem(
    val name: String,
    val type: String,
    val typeLabel: String,
    val unitPrice: Double,
    val quantity: Int,
    val lineTotal: Double
)

data class OrderTotals(
    val subtotal: Double,
    val deliveryFee: Double,
    val discount: Double,
    val total: Double,
    val amountPaid: Double,
    val amountDue: Double
)

data class OrderPayment(
    val method: PaymentMethod?,
    val amount: Double,
    val status: PaymentStatus,
    val statusLabel: String,
    val bkashTrxId: String?,
    val bkashSender: String?,
    val collectedAt: String?,
    val rejectionReason: String?
)

data class OrderTimeline(
    val createdAt: String?,
    val assignedAt: String?,
    val outForDeliveryAt: String?,
    val deliveredAt: String?,
    val cancelledAt: String?
)

data class PaginatedOrders(
    val items: List<Order>,
    val currentPage: Int,
    val lastPage: Int,
    val perPage: Int,
    val total: Int
) {
    val hasMore: Boolean get() = currentPage < lastPage
}

data class DeliverOrderInput(
    val paymentMethod: PaymentMethod,
    val amount: Double,
    val emptyCylindersReceived: Int,
    val bkashTrxId: String? = null,
    val bkashSender: String? = null,
    val riderNotes: String? = null,
    val useExistingPayment: Boolean = false
)
