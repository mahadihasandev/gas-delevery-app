package com.gasdelivery.app.feature.order.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gasdelivery.app.R
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import com.gasdelivery.app.feature.order.domain.model.PaymentStatus

@Composable
fun OrderStatus.localizedLabel(fallback: String = ""): String = when (this) {
    OrderStatus.PENDING -> stringResource(R.string.status_pending)
    OrderStatus.ASSIGNED -> stringResource(R.string.status_assigned)
    OrderStatus.OUT_FOR_DELIVERY -> stringResource(R.string.status_out_for_delivery)
    OrderStatus.DELIVERED -> stringResource(R.string.status_delivered)
    OrderStatus.CANCELLED -> stringResource(R.string.status_cancelled)
    OrderStatus.UNKNOWN -> fallback
}

@Composable
fun PaymentStatus.localizedLabel(fallback: String = ""): String = when (this) {
    PaymentStatus.UNPAID -> stringResource(R.string.payment_unpaid)
    PaymentStatus.PENDING_VERIFICATION -> stringResource(R.string.payment_pending_verification)
    PaymentStatus.PAID -> stringResource(R.string.payment_paid)
    PaymentStatus.REJECTED -> stringResource(R.string.payment_rejected)
    PaymentStatus.UNKNOWN -> fallback
}

@Composable
fun PaymentMethod.localizedLabel(): String = when (this) {
    PaymentMethod.CASH -> stringResource(R.string.deliver_method_cash)
    PaymentMethod.BKASH -> stringResource(R.string.deliver_method_bkash)
}

@Composable
fun Order.itemSummaryText(): String {
    val first = items.firstOrNull() ?: return ""
    val base = stringResource(R.string.home_item_single_format, first.quantity, first.name)
    val extraCount = items.size - 1
    return if (extraCount > 0) {
        stringResource(R.string.home_item_more_format, base, extraCount)
    } else {
        base
    }
}
