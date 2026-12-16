package com.gasdelivery.app.feature.auth.presentation

import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.util.UiText

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val area: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val nameError: UiText? = null,
    val emailError: UiText? = null,
    val phoneError: UiText? = null,
    val passwordError: UiText? = null,
    val generalError: UiText? = null,
    val isSubmitting: Boolean = false
) : UiState

sealed interface RegisterEvent : UiEvent {
    data class NameChanged(val value: String) : RegisterEvent
    data class EmailChanged(val value: String) : RegisterEvent
    data class PhoneChanged(val value: String) : RegisterEvent
    data class AddressChanged(val value: String) : RegisterEvent
    data class AreaChanged(val value: String) : RegisterEvent
    data class LiveLocationSelected(val lat: Double, val lng: Double, val address: String?, val area: String?) : RegisterEvent
    data object ClearLiveLocation : RegisterEvent
    data class PasswordChanged(val value: String) : RegisterEvent
    data object TogglePasswordVisibility : RegisterEvent
    data object Submit : RegisterEvent
}

sealed interface RegisterEffect : UiEffect {
    data class Registered(val message: UiText) : RegisterEffect
}
