package com.gasdelivery.app.feature.order.presentation

import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod

data class DeliverSheetState(
    val isVisible: Boolean = false,
    val isAlreadyPaid: Boolean = false,
    val hasUpfrontBkashPending: Boolean = false,
    val existingBkashTrxId: String? = null,
    val useExistingPayment: Boolean = false,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val amountInput: String = "",
    val bkashTrxId: String = "",
    val bkashSender: String = "",
    val emptyCylindersReceived: Int = 0,
    val riderNotes: String = "",
    val amountError: UiText? = null,
    val trxIdError: UiText? = null,
    val senderError: UiText? = null,
    val notesError: UiText? = null,
    val generalError: UiText? = null,
    val isSubmitting: Boolean = false
)

data class OrderDetailUiState(
    val orderCode: String = "",
    val isLoading: Boolean = true,
    val isStartingDelivery: Boolean = false,
    val showDeliverySuccessOverlay: Boolean = false,
    val order: Order? = null,
    val errorMessage: UiText? = null,
    val deliverSheet: DeliverSheetState = DeliverSheetState()
) : UiState

sealed interface OrderDetailEvent : UiEvent {
    data object LoadOrder : OrderDetailEvent
    data object StartDeliveryClicked : OrderDetailEvent
    data object OpenDeliverSheet : OrderDetailEvent
    data object DismissDeliverSheet : OrderDetailEvent
    data class PaymentMethodSelected(val method: PaymentMethod) : OrderDetailEvent
    data class AmountChanged(val value: String) : OrderDetailEvent
    data class BkashTrxIdChanged(val value: String) : OrderDetailEvent
    data class BkashSenderChanged(val value: String) : OrderDetailEvent
    data object IncrementEmptyCylinders : OrderDetailEvent
    data object DecrementEmptyCylinders : OrderDetailEvent
    data class RiderNotesChanged(val value: String) : OrderDetailEvent
    data object ConfirmDeliveryClicked : OrderDetailEvent
}

sealed interface OrderDetailEffect : UiEffect {
    data class ShowMessage(val message: UiText) : OrderDetailEffect
    data class CompleteAndReturn(val message: UiText) : OrderDetailEffect
    data object EnsureLocationTrackingStarted : OrderDetailEffect
}
