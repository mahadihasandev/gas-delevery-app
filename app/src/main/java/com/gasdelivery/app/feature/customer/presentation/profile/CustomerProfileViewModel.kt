package com.gasdelivery.app.feature.customer.presentation.profile

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.core.storage.SessionState
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.auth.domain.repository.UpdateCustomerProfileInput
import kotlinx.coroutines.launch

data class CustomerProfileUiState(
    val email: String = "",
    val emailVerified: Boolean = false,
    val avatarUrl: String? = null,
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val area: String = "",
    val landmark: String = "",
    val isSaving: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isResending: Boolean = false,
    val isChecking: Boolean = false
) : UiState

sealed interface CustomerProfileEvent : UiEvent {
    data class NameChanged(val value: String) : CustomerProfileEvent
    data class PhoneChanged(val value: String) : CustomerProfileEvent
    data class AddressChanged(val value: String) : CustomerProfileEvent
    data class AreaChanged(val value: String) : CustomerProfileEvent
    data class LandmarkChanged(val value: String) : CustomerProfileEvent
    data object SaveProfile : CustomerProfileEvent
    data object ResendVerification : CustomerProfileEvent
    data object CheckVerification : CustomerProfileEvent
    data object Logout : CustomerProfileEvent
}

sealed interface CustomerProfileEffect : UiEffect {
    data class ShowMessage(val message: UiText) : CustomerProfileEffect
}

class CustomerProfileViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : BaseViewModel<CustomerProfileUiState, CustomerProfileEvent, CustomerProfileEffect>(CustomerProfileUiState()) {

    init {
        viewModelScope.launch {
            sessionManager.cachedCustomer.collect { customer ->
                if (customer != null) {
                    updateState {
                        copy(
                            email = customer.email,
                            emailVerified = customer.emailVerified,
                            avatarUrl = customer.avatarUrl,
                            name = customer.name,
                            phone = customer.phone.orEmpty(),
                            address = customer.address.orEmpty(),
                            area = customer.area.orEmpty(),
                            landmark = customer.landmark.orEmpty()
                        )
                    }
                }
            }
        }
        if (sessionManager.sessionState.value == SessionState.CustomerAuthenticated) {
            launchSafe { authRepository.refreshCustomerProfile() }
        }
    }

    override fun onEvent(event: CustomerProfileEvent) {
        when (event) {
            is CustomerProfileEvent.NameChanged -> updateState { copy(name = event.value) }
            is CustomerProfileEvent.PhoneChanged -> updateState { copy(phone = event.value) }
            is CustomerProfileEvent.AddressChanged -> updateState { copy(address = event.value) }
            is CustomerProfileEvent.AreaChanged -> updateState { copy(area = event.value) }
            is CustomerProfileEvent.LandmarkChanged -> updateState { copy(landmark = event.value) }
            CustomerProfileEvent.SaveProfile -> save()
            CustomerProfileEvent.ResendVerification -> resend()
            CustomerProfileEvent.CheckVerification -> checkVerified()
            CustomerProfileEvent.Logout -> logout()
        }
    }

    private fun save() {
        val s = currentState
        if (s.isSaving) return
        executeResult(
            call = {
                authRepository.updateCustomerProfile(
                    UpdateCustomerProfileInput(
                        name = s.name,
                        phone = s.phone,
                        address = s.address,
                        area = s.area,
                        landmark = s.landmark
                    )
                )
            },
            onStart = { updateState { copy(isSaving = true) } },
            onSuccess = {
                updateState { copy(isSaving = false) }
                sendEffect(CustomerProfileEffect.ShowMessage(UiText.Resource(R.string.customer_profile_saved)))
            },
            onError = { err ->
                updateState { copy(isSaving = false) }
                sendEffect(CustomerProfileEffect.ShowMessage(err.toUiText()))
            }
        )
    }

    private fun resend() {
        executeResult(
            call = { authRepository.resendVerificationEmail() },
            onStart = { updateState { copy(isResending = true) } },
            onSuccess = { msg ->
                updateState { copy(isResending = false) }
                sendEffect(CustomerProfileEffect.ShowMessage(UiText.Dynamic(msg)))
            },
            onError = { err ->
                updateState { copy(isResending = false) }
                sendEffect(CustomerProfileEffect.ShowMessage(err.toUiText()))
            }
        )
    }

    private fun checkVerified() {
        executeResult(
            call = { authRepository.refreshCustomerProfile() },
            onStart = { updateState { copy(isChecking = true) } },
            onSuccess = { profile ->
                updateState { copy(isChecking = false, emailVerified = profile.emailVerified) }
                val msg = if (profile.emailVerified) "Email verified!" else "Still pending — check your inbox."
                sendEffect(CustomerProfileEffect.ShowMessage(UiText.Dynamic(msg)))
            },
            onError = { err ->
                updateState { copy(isChecking = false) }
                sendEffect(CustomerProfileEffect.ShowMessage(err.toUiText()))
            }
        )
    }

    private fun logout() {
        if (currentState.isLoggingOut) return
        launchSafe {
            updateState { copy(isLoggingOut = true) }
            authRepository.logoutCustomer()
            updateState { copy(isLoggingOut = false) }
            sendEffect(CustomerProfileEffect.ShowMessage(UiText.Dynamic("Signed out.")))
        }
    }
}
