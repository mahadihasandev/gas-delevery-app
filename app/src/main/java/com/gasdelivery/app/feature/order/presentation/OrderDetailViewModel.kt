package com.gasdelivery.app.feature.order.presentation

import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.fold
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.BdPhoneValidationResult
import com.gasdelivery.app.core.common.util.BkashTrxIdValidationResult
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.common.util.Validators
import com.gasdelivery.app.feature.order.domain.model.DeliverOrderInput
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import com.gasdelivery.app.feature.order.domain.model.PaymentStatus
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import kotlinx.coroutines.delay

class OrderDetailViewModel(
    private val orderCode: String,
    private val orderRepository: OrderRepository,
    private val successDelayMillis: Long = DEFAULT_SUCCESS_DELAY_MS
) : BaseViewModel<OrderDetailUiState, OrderDetailEvent, OrderDetailEffect>(
    OrderDetailUiState(orderCode = orderCode)
) {

    override fun onEvent(event: OrderDetailEvent) {
        when (event) {
            OrderDetailEvent.LoadOrder -> loadOrder()
            OrderDetailEvent.StartDeliveryClicked -> startDelivery()
            OrderDetailEvent.OpenDeliverSheet -> openDeliverSheet()
            OrderDetailEvent.DismissDeliverSheet -> dismissDeliverSheet()
            is OrderDetailEvent.PaymentMethodSelected -> updateState {
                val keepExisting = deliverSheet.isAlreadyPaid ||
                    (deliverSheet.hasUpfrontBkashPending && event.method == PaymentMethod.BKASH)
                copy(
                    deliverSheet = deliverSheet.copy(
                        paymentMethod = event.method,
                        useExistingPayment = keepExisting,
                        trxIdError = null,
                        senderError = null,
                        generalError = null
                    )
                )
            }

            is OrderDetailEvent.AmountChanged -> updateState {
                copy(
                    deliverSheet = deliverSheet.copy(
                        amountInput = event.value,
                        amountError = null,
                        generalError = null
                    )
                )
            }

            is OrderDetailEvent.BkashTrxIdChanged -> updateState {
                copy(
                    deliverSheet = deliverSheet.copy(
                        bkashTrxId = event.value.uppercase(),
                        trxIdError = null,
                        generalError = null
                    )
                )
            }

            is OrderDetailEvent.BkashSenderChanged -> updateState {
                copy(
                    deliverSheet = deliverSheet.copy(
                        bkashSender = event.value,
                        senderError = null,
                        generalError = null
                    )
                )
            }

            OrderDetailEvent.IncrementEmptyCylinders -> updateState {
                val next = (deliverSheet.emptyCylindersReceived + 1).coerceAtMost(MAX_CYLINDERS)
                copy(deliverSheet = deliverSheet.copy(emptyCylindersReceived = next))
            }

            OrderDetailEvent.DecrementEmptyCylinders -> updateState {
                val next = (deliverSheet.emptyCylindersReceived - 1).coerceAtLeast(0)
                copy(deliverSheet = deliverSheet.copy(emptyCylindersReceived = next))
            }

            is OrderDetailEvent.RiderNotesChanged -> updateState {
                copy(
                    deliverSheet = deliverSheet.copy(
                        riderNotes = event.value,
                        notesError = null,
                        generalError = null
                    )
                )
            }

            OrderDetailEvent.ConfirmDeliveryClicked -> submitDelivery()
        }
    }

    private fun loadOrder() {
        executeResult(
            call = { orderRepository.getOrderDetail(orderCode) },
            onStart = {
                updateState {
                    copy(
                        isLoading = order == null,
                        errorMessage = null
                    )
                }
            },
            onSuccess = { order ->
                updateState {
                    copy(
                        isLoading = false,
                        order = order,
                        errorMessage = null
                    )
                }
            },
            onError = { error ->
                updateState { copy(isLoading = false) }
                if (error == AppError.Unauthorized) return@executeResult
                if (currentState.order == null) {
                    updateState { copy(errorMessage = error.toUiText()) }
                } else {
                    sendEffect(OrderDetailEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }

    private fun startDelivery() {
        val currentOrder = currentState.order ?: return
        if (currentState.isStartingDelivery || currentOrder.status != OrderStatus.ASSIGNED) return

        executeResult(
            call = { orderRepository.startDelivery(currentOrder.code) },
            onStart = { updateState { copy(isStartingDelivery = true) } },
            onSuccess = { updatedOrder ->
                updateState {
                    copy(
                        isStartingDelivery = false,
                        order = updatedOrder
                    )
                }
                sendEffect(OrderDetailEffect.ShowMessage(UiText.Resource(R.string.order_start_success)))
                sendEffect(OrderDetailEffect.EnsureLocationTrackingStarted)
            },
            onError = { error ->
                updateState { copy(isStartingDelivery = false) }
                if (error != AppError.Unauthorized) {
                    sendEffect(OrderDetailEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }

    private fun openDeliverSheet() {
        val currentOrder = currentState.order ?: return
        if (currentOrder.status != OrderStatus.OUT_FOR_DELIVERY) return
        val alreadyPaid = currentOrder.paymentStatus == PaymentStatus.PAID
        val upfrontBkashPending = currentOrder.paymentStatus == PaymentStatus.PENDING_VERIFICATION &&
            currentOrder.payment?.method == PaymentMethod.BKASH &&
            !currentOrder.payment.bkashTrxId.isNullOrBlank()
        val preselectedMethod = when {
            alreadyPaid -> currentOrder.paymentMethod ?: PaymentMethod.BKASH
            upfrontBkashPending -> PaymentMethod.BKASH
            else -> currentOrder.paymentMethod ?: PaymentMethod.CASH
        }
        val defaultAmount = if (alreadyPaid) {
            currentOrder.totals.amountPaid.takeIf { it > 0.0 } ?: currentOrder.totals.total
        } else {
            currentOrder.totals.amountDue.takeIf { it > 0.0 } ?: currentOrder.totals.total
        }
        updateState {
            copy(
                deliverSheet = DeliverSheetState(
                    isVisible = true,
                    isAlreadyPaid = alreadyPaid,
                    hasUpfrontBkashPending = upfrontBkashPending,
                    existingBkashTrxId = currentOrder.payment?.bkashTrxId,
                    useExistingPayment = alreadyPaid || upfrontBkashPending,
                    paymentMethod = preselectedMethod,
                    amountInput = Formatters.formatInputAmount(defaultAmount),
                    bkashTrxId = currentOrder.payment?.bkashTrxId.orEmpty(),
                    bkashSender = currentOrder.payment?.bkashSender.orEmpty(),
                    emptyCylindersReceived = currentOrder.emptyCylindersExpected.coerceAtLeast(0),
                    riderNotes = currentOrder.riderNotes.orEmpty()
                )
            )
        }
    }

    private fun dismissDeliverSheet() {
        if (currentState.deliverSheet.isSubmitting) return
        updateState {
            copy(deliverSheet = deliverSheet.copy(isVisible = false))
        }
    }

    private fun submitDelivery() {
        val currentOrder = currentState.order ?: return
        val sheet = currentState.deliverSheet
        if (sheet.isSubmitting) return

        val reusingPayment = sheet.isAlreadyPaid ||
            (sheet.hasUpfrontBkashPending && sheet.useExistingPayment && sheet.paymentMethod == PaymentMethod.BKASH)

        val parsedAmount = if (reusingPayment) {
            sheet.amountInput.trim().toDoubleOrNull() ?: currentOrder.totals.total
        } else {
            sheet.amountInput.trim().toDoubleOrNull()
        }
        val amountError = if (reusingPayment) {
            null
        } else {
            when {
                parsedAmount == null -> UiText.Resource(R.string.validation_amount_required)
                currentOrder.totals.amountDue > 0.0 && parsedAmount <= 0.0 ->
                    UiText.Resource(R.string.validation_amount_positive)
                parsedAmount < 0.0 -> UiText.Resource(R.string.validation_amount_required)
                else -> null
            }
        }

        var trxIdError: UiText? = null
        var senderError: UiText? = null
        var normalizedTrxId: String? = null
        var normalizedSender: String? = null

        if (!reusingPayment && sheet.paymentMethod == PaymentMethod.BKASH) {
            when (val trxValidation = Validators.validateBkashTrxId(sheet.bkashTrxId)) {
                is BkashTrxIdValidationResult.Valid -> normalizedTrxId = trxValidation.normalized
                BkashTrxIdValidationResult.Required ->
                    trxIdError = UiText.Resource(R.string.validation_bkash_trx_required)
                BkashTrxIdValidationResult.InvalidFormat ->
                    trxIdError = UiText.Resource(R.string.validation_bkash_trx_invalid)
            }

            when (val senderValidation = Validators.validateBdPhone(sheet.bkashSender)) {
                is BdPhoneValidationResult.Valid -> normalizedSender = senderValidation.normalized
                BdPhoneValidationResult.Required ->
                    senderError = UiText.Resource(R.string.validation_bkash_sender_required)
                BdPhoneValidationResult.InvalidFormat ->
                    senderError = UiText.Resource(R.string.validation_bd_phone_invalid)
            }
        } else if (reusingPayment) {
            normalizedTrxId = sheet.existingBkashTrxId
            normalizedSender = sheet.bkashSender.takeIf { it.isNotBlank() }
        }

        if (amountError != null || trxIdError != null || senderError != null) {
            updateState {
                copy(
                    deliverSheet = deliverSheet.copy(
                        amountError = amountError,
                        trxIdError = trxIdError,
                        senderError = senderError,
                        generalError = null
                    )
                )
            }
            return
        }

        val input = DeliverOrderInput(
            paymentMethod = sheet.paymentMethod,
            amount = parsedAmount ?: 0.0,
            emptyCylindersReceived = sheet.emptyCylindersReceived,
            bkashTrxId = normalizedTrxId,
            bkashSender = normalizedSender,
            riderNotes = sheet.riderNotes.trim().takeIf { it.isNotBlank() },
            useExistingPayment = reusingPayment
        )

        launchSafe(onError = { error -> handleDeliverError(error) }) {
            updateState {
                copy(
                    deliverSheet = deliverSheet.copy(
                        isSubmitting = true,
                        amountError = null,
                        trxIdError = null,
                        senderError = null,
                        notesError = null,
                        generalError = null
                    )
                )
            }
            val result = orderRepository.deliverOrder(currentOrder.code, input)
            result.fold(
                onSuccess = { deliveredOrder ->
                    updateState {
                        copy(
                            order = deliveredOrder,
                            showDeliverySuccessOverlay = true,
                            deliverSheet = deliverSheet.copy(
                                isVisible = false,
                                isSubmitting = false
                            )
                        )
                    }
                    if (successDelayMillis > 0L) {
                        delay(successDelayMillis)
                    }
                    sendEffect(
                        OrderDetailEffect.CompleteAndReturn(
                            UiText.Resource(R.string.deliver_success_snackbar, deliveredOrder.code)
                        )
                    )
                },
                onError = { error ->
                    handleDeliverError(error)
                }
            )
        }
    }

    private fun handleDeliverError(error: AppError) {
        when (error) {
            AppError.Unauthorized -> {
                updateState {
                    copy(deliverSheet = deliverSheet.copy(isSubmitting = false, isVisible = false))
                }
            }

            is AppError.Validation -> {
                val amountErr = error.fieldErrors["amount"]?.firstOrNull()
                val trxErr = error.fieldErrors["bkash_trx_id"]?.firstOrNull()
                val senderErr = error.fieldErrors["bkash_sender"]?.firstOrNull()
                val notesErr = error.fieldErrors["rider_notes"]?.firstOrNull()
                val hasMappedField = amountErr != null || trxErr != null || senderErr != null || notesErr != null

                updateState {
                    copy(
                        deliverSheet = deliverSheet.copy(
                            isSubmitting = false,
                            amountError = amountErr?.let { UiText.Dynamic(it) },
                            trxIdError = trxErr?.let { UiText.Dynamic(it) },
                            senderError = senderErr?.let { UiText.Dynamic(it) },
                            notesError = notesErr?.let { UiText.Dynamic(it) },
                            generalError = if (!hasMappedField) error.toUiText() else null
                        )
                    )
                }
            }

            else -> {
                updateState {
                    copy(
                        deliverSheet = deliverSheet.copy(
                            isSubmitting = false,
                            generalError = error.toUiText()
                        )
                    )
                }
            }
        }
    }

    companion object {
        const val DEFAULT_SUCCESS_DELAY_MS = 850L
        private const val MAX_CYLINDERS = 99
    }
}
