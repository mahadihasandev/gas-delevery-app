package com.gasdelivery.app.feature.auth.presentation

import android.os.Build
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.common.util.Validators
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val deviceNameProvider: () -> String = { Build.MODEL.orEmpty().ifBlank { "Android" } }
) : BaseViewModel<LoginUiState, LoginEvent, LoginEffect>(LoginUiState()) {

    override fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> updateState {
                copy(email = event.value, emailError = null, generalError = null)
            }

            is LoginEvent.PasswordChanged -> updateState {
                copy(password = event.value, passwordError = null, generalError = null)
            }

            LoginEvent.TogglePasswordVisibility -> updateState {
                copy(isPasswordVisible = !isPasswordVisible)
            }

            is LoginEvent.LiveLocationSelected -> updateState {
                copy(
                    selectedLat = event.lat,
                    selectedLng = event.lng,
                    selectedAddress = event.address,
                    selectedArea = event.area
                )
            }

            LoginEvent.ClearLiveLocation -> updateState {
                copy(
                    selectedLat = null,
                    selectedLng = null,
                    selectedAddress = null,
                    selectedArea = null
                )
            }

            LoginEvent.DismissGeneralError -> updateState {
                copy(generalError = null)
            }

            LoginEvent.Submit -> submitEmailLogin()

            is LoginEvent.GoogleIdTokenReceived -> submitGoogleLogin(event.idToken)

            is LoginEvent.GoogleSignInError -> updateState {
                copy(isGoogleSubmitting = false, generalError = UiText.Dynamic(event.message))
            }
        }
    }

    private fun submitEmailLogin() {
        val snapshot = currentState
        if (snapshot.isSubmitting || snapshot.isGoogleSubmitting) return

        val emailError = when {
            snapshot.email.isBlank() -> UiText.Resource(R.string.validation_email_required)
            Validators.validateEmail(snapshot.email) != null -> UiText.Resource(R.string.validation_email_invalid)
            else -> null
        }
        val passwordError = if (snapshot.password.isBlank()) {
            UiText.Resource(R.string.validation_password_required)
        } else {
            null
        }

        if (emailError != null || passwordError != null) {
            updateState {
                copy(emailError = emailError, passwordError = passwordError, generalError = null)
            }
            return
        }

        executeResult(
            call = {
                authRepository.unifiedLogin(
                    email = snapshot.email.trim(),
                    password = snapshot.password,
                    deviceName = deviceNameProvider(),
                    lat = snapshot.selectedLat,
                    lng = snapshot.selectedLng,
                    address = snapshot.selectedAddress,
                    area = snapshot.selectedArea
                )
            },
            onStart = {
                updateState {
                    copy(isSubmitting = true, emailError = null, passwordError = null, generalError = null)
                }
            },
            onSuccess = { session ->
                updateState { copy(isSubmitting = false) }
                if (!session.message.isNullOrBlank()) {
                    sendEffect(LoginEffect.ShowMessage(UiText.Dynamic(session.message)))
                }
                sendEffect(LoginEffect.NavigateAfterLogin(session.role))
            },
            onError = { error -> handleLoginError(error) }
        )
    }

    private fun submitGoogleLogin(idToken: String) {
        if (currentState.isSubmitting || currentState.isGoogleSubmitting) return

        executeResult(
            call = {
                authRepository.loginWithGoogle(
                    idToken = idToken,
                    deviceName = deviceNameProvider()
                )
            },
            onStart = {
                updateState { copy(isGoogleSubmitting = true, generalError = null) }
            },
            onSuccess = { session ->
                updateState { copy(isGoogleSubmitting = false) }
                if (!session.message.isNullOrBlank()) {
                    sendEffect(LoginEffect.ShowMessage(UiText.Dynamic(session.message)))
                }
                sendEffect(LoginEffect.NavigateAfterLogin(session.role))
            },
            onError = { error -> handleLoginError(error) }
        )
    }

    private fun handleLoginError(error: AppError) {
        when (error) {
            is AppError.Validation -> {
                val fieldEmail = error.fieldErrors["email"]?.firstOrNull()
                    ?: error.fieldErrors["identifier"]?.firstOrNull()
                val fieldPassword = error.fieldErrors["password"]?.firstOrNull()
                val hasFieldErrors = fieldEmail != null || fieldPassword != null
                updateState {
                    copy(
                        isSubmitting = false,
                        isGoogleSubmitting = false,
                        emailError = fieldEmail?.let { UiText.Dynamic(it) },
                        passwordError = fieldPassword?.let { UiText.Dynamic(it) },
                        generalError = if (!hasFieldErrors) error.toUiText() else null
                    )
                }
            }

            else -> updateState {
                copy(
                    isSubmitting = false,
                    isGoogleSubmitting = false,
                    generalError = error.toUiText()
                )
            }
        }
    }
}
