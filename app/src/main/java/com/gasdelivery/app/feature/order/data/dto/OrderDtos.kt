package com.gasdelivery.app.feature.order.data.dto

import com.gasdelivery.app.feature.order.domain.model.DeliverOrderInput
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderCustomer
import com.gasdelivery.app.feature.order.domain.model.OrderDelivery
import com.gasdelivery.app.feature.order.domain.model.OrderItem
import com.gasdelivery.app.feature.order.domain.model.OrderPayment
import com.gasdelivery.app.feature.order.domain.model.OrderRider
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.OrderTimeline
import com.gasdelivery.app.feature.order.domain.model.OrderTotals
import com.gasdelivery.app.feature.order.domain.model.PaginatedOrders
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import com.gasdelivery.app.feature.order.domain.model.PaymentStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderDto(
    val code: String,
    val status: String,
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("payment_status") val paymentStatus: String = "unpaid",
    @SerialName("payment_status_label") val paymentStatusLabel: String = "",
    @SerialName("payment_method") val paymentMethod: String? = null,
    val customer: OrderCustomerDto,
    val rider: OrderRiderDto? = null,
    val delivery: OrderDeliveryDto,
    val items: List<OrderItemDto> = emptyList(),
    val totals: OrderTotalsDto = OrderTotalsDto(),
    @SerialName("empty_cylinders_expected") val emptyCylindersExpected: Int = 0,
    @SerialName("empty_cylinders_received") val emptyCylindersReceived: Int? = null,
    val notes: String? = null,
    @SerialName("rider_notes") val riderNotes: String? = null,
    val payment: OrderPaymentDto? = null,
    val timeline: OrderTimelineDto = OrderTimelineDto()
)

@Serializable
data class OrderCustomerDto(
    val name: String = "",
    val phone: String = "",
    @SerialName("alt_phone") val altPhone: String? = null
)

@Serializable
data class OrderRiderDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
    @SerialName("is_on_duty") val isOnDuty: Boolean = false
)

@Serializable
data class OrderDeliveryDto(
    val address: String = "",
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

@Serializable
data class OrderItemDto(
    val name: String,
    val type: String = "",
    @SerialName("type_label") val typeLabel: String = "",
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    val quantity: Int = 1,
    @SerialName("line_total") val lineTotal: Double = 0.0
)

@Serializable
data class OrderTotalsDto(
    val subtotal: Double = 0.0,
    @SerialName("delivery_fee") val deliveryFee: Double = 0.0,
    val discount: Double = 0.0,
    val total: Double = 0.0,
    @SerialName("amount_paid") val amountPaid: Double = 0.0,
    @SerialName("amount_due") val amountDue: Double = 0.0
)

@Serializable
data class OrderPaymentDto(
    val method: String? = null,
    val amount: Double = 0.0,
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("bkash_trx_id") val bkashTrxId: String? = null,
    @SerialName("bkash_sender") val bkashSender: String? = null,
    @SerialName("collected_at") val collectedAt: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null
)

@Serializable
data class OrderTimelineDto(
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("assigned_at") val assignedAt: String? = null,
    @SerialName("out_for_delivery_at") val outForDeliveryAt: String? = null,
    @SerialName("delivered_at") val deliveredAt: String? = null,
    @SerialName("cancelled_at") val cancelledAt: String? = null
)

@Serializable
data class PaginatedOrdersDto(
    val items: List<OrderDto> = emptyList(),
    val meta: PaginationMetaDto = PaginationMetaDto()
)

@Serializable
data class PaginationMetaDto(
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("last_page") val lastPage: Int = 1,
    @SerialName("per_page") val perPage: Int = 15,
    val total: Int = 0
)

@Serializable
data class RejectOrderRequestDto(
    val reason: String? = null
)

@Serializable
data class DeliverOrderRequestDto(
    @SerialName("payment_method") val paymentMethod: String,
    val amount: Double,
    @SerialName("empty_cylinders_received") val emptyCylindersReceived: Int,
    @SerialName("bkash_trx_id") val bkashTrxId: String? = null,
    @SerialName("bkash_sender") val bkashSender: String? = null,
    @SerialName("rider_notes") val riderNotes: String? = null,
    @SerialName("use_existing_payment") val useExistingPayment: Boolean? = null
)

fun DeliverOrderInput.toDto(): DeliverOrderRequestDto = DeliverOrderRequestDto(
    paymentMethod = paymentMethod.apiValue,
    amount = amount,
    emptyCylindersReceived = emptyCylindersReceived,
    bkashTrxId = bkashTrxId?.takeIf { it.isNotBlank() },
    bkashSender = bkashSender?.takeIf { it.isNotBlank() },
    riderNotes = riderNotes?.takeIf { it.isNotBlank() },
    useExistingPayment = if (useExistingPayment) true else null
)

fun OrderDto.toDomain(): Order = Order(
    code = code,
    status = OrderStatus.fromApi(status),
    statusLabel = statusLabel.ifBlank { status.replace('_', ' ').replaceFirstChar { it.uppercase() } },
    paymentStatus = PaymentStatus.fromApi(paymentStatus),
    paymentStatusLabel = paymentStatusLabel.ifBlank {
        paymentStatus.replace('_', ' ').replaceFirstChar { it.uppercase() }
    },
    paymentMethod = PaymentMethod.fromApi(paymentMethod),
    customer = OrderCustomer(
        name = customer.name,
        phone = customer.phone,
        altPhone = customer.altPhone?.takeIf { it.isNotBlank() }
    ),
    rider = rider?.let {
        OrderRider(
            id = it.id,
            name = it.name,
            phone = it.phone?.takeIf { p -> p.isNotBlank() },
            isOnDuty = it.isOnDuty
        )
    },
    delivery = OrderDelivery(
        address = delivery.address,
        area = delivery.area.orEmpty(),
        landmark = delivery.landmark?.takeIf { it.isNotBlank() },
        lat = delivery.lat,
        lng = delivery.lng
    ),
    items = items.map { item ->
        OrderItem(
            name = item.name,
            type = item.type,
            typeLabel = item.typeLabel,
            unitPrice = item.unitPrice,
            quantity = item.quantity,
            lineTotal = item.lineTotal
        )
    },
    totals = OrderTotals(
        subtotal = totals.subtotal,
        deliveryFee = totals.deliveryFee,
        discount = totals.discount,
        total = totals.total,
        amountPaid = totals.amountPaid,
        amountDue = totals.amountDue
    ),
    emptyCylindersExpected = emptyCylindersExpected,
    emptyCylindersReceived = emptyCylindersReceived,
    notes = notes?.takeIf { it.isNotBlank() },
    riderNotes = riderNotes?.takeIf { it.isNotBlank() },
    payment = payment?.toDomain(),
    timeline = OrderTimeline(
        createdAt = timeline.createdAt,
        assignedAt = timeline.assignedAt,
        outForDeliveryAt = timeline.outForDeliveryAt,
        deliveredAt = timeline.deliveredAt,
        cancelledAt = timeline.cancelledAt
    )
)

fun OrderPaymentDto.toDomain(): OrderPayment = OrderPayment(
    method = PaymentMethod.fromApi(method),
    amount = amount,
    status = PaymentStatus.fromApi(status),
    statusLabel = statusLabel.ifBlank { status.replace('_', ' ').replaceFirstChar { it.uppercase() } },
    bkashTrxId = bkashTrxId?.takeIf { it.isNotBlank() },
    bkashSender = bkashSender?.takeIf { it.isNotBlank() },
    collectedAt = collectedAt,
    rejectionReason = rejectionReason?.takeIf { it.isNotBlank() }
)

fun PaginatedOrdersDto.toDomain(): PaginatedOrders = PaginatedOrders(
    items = items.map { it.toDomain() },
    currentPage = meta.currentPage,
    lastPage = meta.lastPage,
    perPage = meta.perPage,
    total = meta.total
)
