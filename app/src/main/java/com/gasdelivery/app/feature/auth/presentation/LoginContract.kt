package com.gasdelivery.app.feature.auth.presentation

import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.storage.AppUserRole

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val selectedLat: Double? = null,
    val selectedLng: Double? = null,
    val selectedAddress: String? = null,
    val selectedArea: String? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val generalError: UiText? = null,
    val isSubmitting: Boolean = false,
    val isGoogleSubmitting: Boolean = false
) : UiState

sealed interface LoginEvent : UiEvent {
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
    data class LiveLocationSelected(
        val lat: Double,
        val lng: Double,
        val address: String?,
        val area: String?
    ) : LoginEvent
    data object ClearLiveLocation : LoginEvent
    data object Submit : LoginEvent
    data class GoogleIdTokenReceived(val idToken: String) : LoginEvent
    data class GoogleSignInError(val message: String) : LoginEvent
    data object DismissGeneralError : LoginEvent
}

sealed interface LoginEffect : UiEffect {
    data class NavigateAfterLogin(val role: AppUserRole) : LoginEffect
    data class ShowMessage(val message: UiText) : LoginEffect
}
