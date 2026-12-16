package com.gasdelivery.app.feature.auth.presentation

import android.os.Build
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.BdPhoneValidationResult
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.common.util.Validators
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.auth.domain.repository.CustomerRegisterInput

class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val deviceNameProvider: () -> String = { Build.MODEL.orEmpty().ifBlank { "Android" } }
) : BaseViewModel<RegisterUiState, RegisterEvent, RegisterEffect>(RegisterUiState()) {

    override fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.NameChanged -> updateState { copy(name = event.value, nameError = null, generalError = null) }
            is RegisterEvent.EmailChanged -> updateState { copy(email = event.value, emailError = null, generalError = null) }
            is RegisterEvent.PhoneChanged -> updateState { copy(phone = event.value, phoneError = null, generalError = null) }
            is RegisterEvent.AddressChanged -> updateState { copy(address = event.value, generalError = null) }
            is RegisterEvent.AreaChanged -> updateState { copy(area = event.value, generalError = null) }
            is RegisterEvent.LiveLocationSelected -> updateState {
                copy(
                    lat = event.lat,
                    lng = event.lng,
                    address = if (address.isBlank() && !event.address.isNullOrBlank()) event.address else address,
                    area = if (area.isBlank() && !event.area.isNullOrBlank()) event.area else area,
                    generalError = null
                )
            }
            RegisterEvent.ClearLiveLocation -> updateState { copy(lat = null, lng = null) }
            is RegisterEvent.PasswordChanged -> updateState { copy(password = event.value, passwordError = null, generalError = null) }
            RegisterEvent.TogglePasswordVisibility -> updateState { copy(isPasswordVisible = !isPasswordVisible) }
            RegisterEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = currentState
        if (s.isSubmitting) return

        val nameErr = if (s.name.trim().length < 2) UiText.Resource(R.string.validation_name_required) else null
        val emailErr = when {
            s.email.isBlank() -> UiText.Resource(R.string.validation_email_required)
            Validators.validateEmail(s.email) != null -> UiText.Resource(R.string.validation_email_invalid)
            else -> null
        }
        val phoneVal = Validators.validateBdPhone(s.phone)
        val phoneErr = when (phoneVal) {
            is BdPhoneValidationResult.Valid -> null
            BdPhoneValidationResult.Required -> UiText.Resource(R.string.validation_phone_required)
            BdPhoneValidationResult.InvalidFormat -> UiText.Resource(R.string.validation_bd_phone_invalid)
        }
        val passErr = when {
            s.password.isBlank() -> UiText.Resource(R.string.validation_password_required)
            s.password.length < 8 -> UiText.Resource(R.string.validation_password_min)
            else -> null
        }

        if (nameErr != null || emailErr != null || phoneErr != null || passErr != null) {
            updateState {
                copy(nameError = nameErr, emailError = emailErr, phoneError = phoneErr, passwordError = passErr)
            }
            return
        }

        val normalizedPhone = (phoneVal as BdPhoneValidationResult.Valid).normalized

        executeResult(
            call = {
                authRepository.registerCustomer(
                    input = CustomerRegisterInput(
                        name = s.name.trim(),
                        email = s.email.trim(),
                        phone = normalizedPhone,
                        password = s.password,
                        address = s.address.trim().takeIf { it.isNotBlank() },
                        area = s.area.trim().takeIf { it.isNotBlank() },
                        lat = s.lat,
                        lng = s.lng
                    ),
                    deviceName = deviceNameProvider()
                )
            },
            onStart = { updateState { copy(isSubmitting = true, generalError = null) } },
            onSuccess = { session ->
                updateState { copy(isSubmitting = false) }
                sendEffect(
                    RegisterEffect.Registered(
                        UiText.Dynamic(
                            session.message ?: "Account created! Please check your email for a verification link."
                        )
                    )
                )
            },
            onError = { error -> handleRegisterError(error) }
        )
    }

    private fun handleRegisterError(error: AppError) {
        when (error) {
            is AppError.Validation -> {
                val n = error.fieldErrors["name"]?.firstOrNull()
                val e = error.fieldErrors["email"]?.firstOrNull()
                val p = error.fieldErrors["phone"]?.firstOrNull()
                val pw = error.fieldErrors["password"]?.firstOrNull()
                val anyField = n != null || e != null || p != null || pw != null
                updateState {
                    copy(
                        isSubmitting = false,
                        nameError = n?.let { UiText.Dynamic(it) },
                        emailError = e?.let { UiText.Dynamic(it) },
                        phoneError = p?.let { UiText.Dynamic(it) },
                        passwordError = pw?.let { UiText.Dynamic(it) },
                        generalError = if (!anyField) error.toUiText() else null
                    )
                }
            }
            else -> updateState { copy(isSubmitting = false, generalError = error.toUiText()) }
        }
    }
}
