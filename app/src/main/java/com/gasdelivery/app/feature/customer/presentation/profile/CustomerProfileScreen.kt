package com.gasdelivery.app.feature.customer.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppearancePreferenceCard
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.core.storage.SessionState
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.auth.presentation.LoginScreen
import com.gasdelivery.app.feature.customer.presentation.components.CustomerProfileFormCard
import com.gasdelivery.app.feature.customer.presentation.components.EmailVerificationBannerCard
import kotlinx.coroutines.launch

@Composable
fun CustomerProfileScreen(
    appContainer: AppContainer,
    onRegisterClick: () -> Unit,
    onLoginSuccess: (AppUserRole) -> Unit,
    onShowSnackbar: (String) -> Unit,
    viewModel: CustomerProfileViewModel = viewModel(
        factory = viewModelFactory {
            CustomerProfileViewModel(
                authRepository = appContainer.authRepository,
                sessionManager = appContainer.sessionManager
            )
        }
    )
) {
    val sessionState by appContainer.sessionManager.sessionState.collectAsStateWithLifecycle()
    val isDarkMode by appContainer.themeManager.isDarkMode.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CustomerProfileEffect.ShowMessage -> {
                    onShowSnackbar(effect.message.asString(context))
                }
            }
        }
    }

    // When signed out, render the full Sign In screen directly inside the Profile tab
    if (sessionState != SessionState.CustomerAuthenticated) {
        LoginScreen(
            appContainer = appContainer,
            onNavigateBack = null,
            onNavigateToRegister = onRegisterClick,
            onLoginSuccess = onLoginSuccess
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        if (!state.emailVerified && state.email.isNotBlank()) {
            item(key = "verify_banner") {
                EmailVerificationBannerCard(
                    email = state.email,
                    isResending = state.isResending,
                    isChecking = state.isChecking,
                    onResendClick = { viewModel.onEvent(CustomerProfileEvent.ResendVerification) },
                    onCheckVerifiedClick = { viewModel.onEvent(CustomerProfileEvent.CheckVerification) }
                )
            }
        }

        item(key = "profile_form") {
            CustomerProfileFormCard(
                email = state.email,
                emailVerified = state.emailVerified,
                avatarUrl = state.avatarUrl,
                name = state.name,
                phone = state.phone,
                address = state.address,
                area = state.area,
                landmark = state.landmark,
                isSaving = state.isSaving,
                onNameChange = { viewModel.onEvent(CustomerProfileEvent.NameChanged(it)) },
                onPhoneChange = { viewModel.onEvent(CustomerProfileEvent.PhoneChanged(it)) },
                onAddressChange = { viewModel.onEvent(CustomerProfileEvent.AddressChanged(it)) },
                onAreaChange = { viewModel.onEvent(CustomerProfileEvent.AreaChanged(it)) },
                onLandmarkChange = { viewModel.onEvent(CustomerProfileEvent.LandmarkChanged(it)) },
                onSave = { viewModel.onEvent(CustomerProfileEvent.SaveProfile) }
            )
        }

        item(key = "appearance_card") {
            AppearancePreferenceCard(
                isDarkMode = isDarkMode,
                onToggleDarkMode = { enabled ->
                    scope.launch { appContainer.themeManager.setDarkMode(enabled) }
                }
            )
        }

        item(key = "logout_btn") {
            AppButton(
                text = stringResource(R.string.profile_logout),
                onClick = { viewModel.onEvent(CustomerProfileEvent.Logout) },
                isLoading = state.isLoggingOut,
                variant = AppButtonVariant.Danger
            )
        }
    }
}
