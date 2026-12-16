package com.gasdelivery.app.feature.customer.presentation.cart

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.BdPhoneValidationResult
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.common.util.Validators
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.core.storage.SessionState
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.customer.domain.CartManager
import com.gasdelivery.app.feature.customer.domain.repository.CustomerRepository
import com.gasdelivery.app.feature.customer.domain.repository.PlaceOrderInput
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import kotlinx.coroutines.launch

data class CustomerCartUiState(
    val phone: String = "",
    val phoneError: UiText? = null,
    val address: String = "",
    val addressError: UiText? = null,
    val userEditedAddress: Boolean = false,
    val area: String = "",
    val notes: String = "",
    val currentLat: Double? = null,
    val currentLng: Double? = null,
    val isLocatingGps: Boolean = false,
    val gpsError: UiText? = null,
    val pendingPlaceOrderAfterGps: Boolean = false,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val bkashTrxId: String = "",
    val bkashTrxError: UiText? = null,
    val bkashSender: String = "",
    val bkashSenderError: UiText? = null,
    val generalError: UiText? = null,
    val isSubmitting: Boolean = false,
    val isResendingVerification: Boolean = false,
    val isCheckingVerification: Boolean = false,
    val placedOrderCode: String? = null
) : UiState

sealed interface CustomerCartEvent : UiEvent {
    data class PhoneChanged(val value: String) : CustomerCartEvent
    data class AddressChanged(val value: String) : CustomerCartEvent
    data class NotesChanged(val value: String) : CustomerCartEvent
    data class PaymentMethodSelected(val method: PaymentMethod) : CustomerCartEvent
    data class BkashTrxChanged(val value: String) : CustomerCartEvent
    data class BkashSenderChanged(val value: String) : CustomerCartEvent
    data object RequestGpsCapture : CustomerCartEvent
    data class GpsLocatingChanged(val locating: Boolean) : CustomerCartEvent
    data class GpsLocationCaptured(
        val lat: Double,
        val lng: Double,
        val areaHint: String? = null,
        val addressHint: String? = null
    ) : CustomerCartEvent
    data class GpsFailed(val message: String) : CustomerCartEvent
    data object PlaceOrder : CustomerCartEvent
    data class ConfirmPhoneAndPlaceOrder(val phone: String) : CustomerCartEvent
    data object ResendVerification : CustomerCartEvent
    data object CheckVerification : CustomerCartEvent
    data object DismissOrderSuccess : CustomerCartEvent
}

sealed interface CustomerCartEffect : UiEffect {
    data object RequireLogin : CustomerCartEffect
    data object RequestCurrentGpsLocation : CustomerCartEffect
    data object PromptPhoneNumber : CustomerCartEffect
    data class ShowMessage(val message: UiText) : CustomerCartEffect
}

class CustomerCartViewModel(
    val cartManager: CartManager,
    private val customerRepository: CustomerRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : BaseViewModel<CustomerCartUiState, CustomerCartEvent, CustomerCartEffect>(CustomerCartUiState()) {

    init {
        viewModelScope.launch {
            sessionManager.cachedCustomer.collect { customer ->
                if (customer != null) {
                    updateState {
                        copy(
                            phone = phone.ifBlank { customer.phone.orEmpty() },
                            address = address.ifBlank { customer.address.orEmpty() },
                            area = area.ifBlank { customer.area.orEmpty() }
                        )
                    }
                }
            }
        }
    }

    override fun onEvent(event: CustomerCartEvent) {
        when (event) {
            is CustomerCartEvent.PhoneChanged -> updateState { copy(phone = event.value, phoneError = null, generalError = null) }
            is CustomerCartEvent.AddressChanged -> updateState {
                copy(
                    address = event.value,
                    addressError = null,
                    userEditedAddress = true,
                    generalError = null
                )
            }
            is CustomerCartEvent.NotesChanged -> updateState { copy(notes = event.value) }
            is CustomerCartEvent.PaymentMethodSelected -> updateState {
                copy(paymentMethod = event.method, bkashTrxError = null, bkashSenderError = null)
            }
            is CustomerCartEvent.BkashTrxChanged -> updateState {
                copy(bkashTrxId = event.value.uppercase(), bkashTrxError = null)
            }
            is CustomerCartEvent.BkashSenderChanged -> updateState {
                copy(bkashSender = event.value, bkashSenderError = null)
            }
            CustomerCartEvent.RequestGpsCapture -> {
                updateState { copy(gpsError = null, userEditedAddress = false) }
                sendEffect(CustomerCartEffect.RequestCurrentGpsLocation)
            }
            is CustomerCartEvent.GpsLocatingChanged -> updateState {
                copy(isLocatingGps = event.locating, gpsError = if (event.locating) null else gpsError)
            }
            is CustomerCartEvent.GpsLocationCaptured -> {
                val shouldAutoSubmit = currentState.pendingPlaceOrderAfterGps
                val capturedAddress = event.addressHint?.trim()?.takeIf { it.isNotBlank() }
                    ?: "GPS: ${"%.5f".format(event.lat)}, ${"%.5f".format(event.lng)}"
                updateState {
                    copy(
                        currentLat = event.lat,
                        currentLng = event.lng,
                        isLocatingGps = false,
                        gpsError = null,
                        pendingPlaceOrderAfterGps = false,
                        area = event.areaHint?.trim()?.takeIf { it.isNotBlank() } ?: area,
                        address = if (!userEditedAddress || address.isBlank()) capturedAddress else address,
                        addressError = null
                    )
                }
                if (shouldAutoSubmit) {
                    submitOrder()
                }
            }
            is CustomerCartEvent.GpsFailed -> updateState {
                copy(
                    isLocatingGps = false,
                    pendingPlaceOrderAfterGps = false,
                    gpsError = UiText.Dynamic(event.message)
                )
            }
            CustomerCartEvent.PlaceOrder -> submitOrder()
            is CustomerCartEvent.ConfirmPhoneAndPlaceOrder -> {
                updateState { copy(phone = event.phone.trim(), phoneError = null, generalError = null) }
                submitOrder()
            }
            CustomerCartEvent.ResendVerification -> resendVerification()
            CustomerCartEvent.CheckVerification -> checkVerification()
            CustomerCartEvent.DismissOrderSuccess -> updateState { copy(placedOrderCode = null) }
        }
    }

    private fun submitOrder() {
        if (sessionManager.sessionState.value != SessionState.CustomerAuthenticated) {
            sendEffect(CustomerCartEffect.RequireLogin)
            return
        }

        val cart = cartManager.state.value
        val s = currentState
        if (cart.isEmpty || s.isSubmitting) return

        val phoneVal = Validators.validateBdPhone(s.phone)
        val phoneErr = when (phoneVal) {
            is BdPhoneValidationResult.Valid -> null
            BdPhoneValidationResult.Required -> UiText.Resource(R.string.validation_phone_required)
            BdPhoneValidationResult.InvalidFormat -> UiText.Resource(R.string.validation_bd_phone_invalid)
        }
        val addrErr = if (s.address.trim().length < 5) UiText.Resource(R.string.validation_address_required) else null

        var trxErr: UiText? = null
        var senderErr: UiText? = null
        var normalizedSender: String? = null
        if (s.paymentMethod == PaymentMethod.BKASH && s.bkashTrxId.isNotBlank()) {
            if (!Regex("^[A-Z0-9]{8,12}$").matches(s.bkashTrxId.trim().uppercase())) {
                trxErr = UiText.Resource(R.string.validation_bkash_trx_invalid)
            }
            when (val senderVal = Validators.validateBdPhone(s.bkashSender)) {
                is BdPhoneValidationResult.Valid -> normalizedSender = senderVal.normalized
                BdPhoneValidationResult.Required -> senderErr = UiText.Resource(R.string.validation_bkash_sender_required)
                BdPhoneValidationResult.InvalidFormat -> senderErr = UiText.Resource(R.string.validation_bd_phone_invalid)
            }
        }

        if (phoneErr != null) {
            updateState {
                copy(
                    phoneError = phoneErr,
                    addressError = addrErr,
                    bkashTrxError = trxErr,
                    bkashSenderError = senderErr
                )
            }
            // Prompt users (especially Google Sign-In users who have no saved phone) to enter their number right away
            sendEffect(CustomerCartEffect.PromptPhoneNumber)
            return
        }

        if (addrErr != null || trxErr != null || senderErr != null) {
            updateState {
                copy(
                    phoneError = null,
                    addressError = addrErr,
                    bkashTrxError = trxErr,
                    bkashSenderError = senderErr
                )
            }
            return
        }

        val normalizedPhone = (phoneVal as BdPhoneValidationResult.Valid).normalized

        // Ensure customer's live current GPS location is captured before placing the order
        if (s.currentLat == null || s.currentLng == null) {
            updateState { copy(pendingPlaceOrderAfterGps = true, gpsError = null) }
            sendEffect(CustomerCartEffect.RequestCurrentGpsLocation)
            return
        }

        executeResult(
            call = {
                customerRepository.placeOrder(
                    PlaceOrderInput(
                        items = cart.items,
                        paymentMethod = s.paymentMethod,
                        bkashTrxId = s.bkashTrxId.trim().takeIf { s.paymentMethod == PaymentMethod.BKASH && it.isNotBlank() },
                        bkashSender = normalizedSender,
                        phone = normalizedPhone,
                        address = s.address.trim(),
                        area = s.area.trim().takeIf { it.isNotBlank() },
                        landmark = null,
                        lat = s.currentLat,
                        lng = s.currentLng,
                        notes = s.notes.trim().takeIf { it.isNotBlank() }
                    )
                )
            },
            onStart = { updateState { copy(isSubmitting = true, generalError = null) } },
            onSuccess = { order ->
                cartManager.clear()
                viewModelScope.launch {
                    runCatching { authRepository.refreshCustomerProfile() }
                }
                updateState {
                    copy(
                        isSubmitting = false,
                        notes = "",
                        bkashTrxId = "",
                        bkashSender = "",
                        placedOrderCode = order.code
                    )
                }
            },
            onError = { err ->
                when (err) {
                    is AppError.Validation -> updateState {
                        copy(
                            isSubmitting = false,
                            phoneError = err.fieldErrors["phone"]?.firstOrNull()?.let { UiText.Dynamic(it) },
                            addressError = err.fieldErrors["address"]?.firstOrNull()?.let { UiText.Dynamic(it) },
                            bkashTrxError = err.fieldErrors["bkash_trx_id"]?.firstOrNull()?.let { UiText.Dynamic(it) },
                            bkashSenderError = err.fieldErrors["bkash_sender"]?.firstOrNull()?.let { UiText.Dynamic(it) },
                            generalError = if (err.fieldErrors.isEmpty()) err.toUiText() else null
                        )
                    }
                    else -> updateState { copy(isSubmitting = false, generalError = err.toUiText()) }
                }
            }
        )
    }

    private fun resendVerification() {
        executeResult(
            call = { authRepository.resendVerificationEmail() },
            onStart = { updateState { copy(isResendingVerification = true) } },
            onSuccess = { msg ->
                updateState { copy(isResendingVerification = false) }
                sendEffect(CustomerCartEffect.ShowMessage(UiText.Dynamic(msg)))
            },
            onError = { err ->
                updateState { copy(isResendingVerification = false) }
                sendEffect(CustomerCartEffect.ShowMessage(err.toUiText()))
            }
        )
    }

    private fun checkVerification() {
        executeResult(
            call = { authRepository.refreshCustomerProfile() },
            onStart = { updateState { copy(isCheckingVerification = true) } },
            onSuccess = { profile ->
                updateState { copy(isCheckingVerification = false, generalError = null) }
                val msg = if (profile.emailVerified) {
                    "Email verified! You can place your order now."
                } else {
                    "Not verified yet — please click the link in your email inbox."
                }
                sendEffect(CustomerCartEffect.ShowMessage(UiText.Dynamic(msg)))
            },
            onError = { err ->
                updateState { copy(isCheckingVerification = false) }
                sendEffect(CustomerCartEffect.ShowMessage(err.toUiText()))
            }
        )
    }
}
