package com.gasdelivery.app.feature.profile.presentation

import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.feature.auth.domain.model.Rider

data class ProfileUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoggingOut: Boolean = false,
    val showLogoutConfirmation: Boolean = false,
    val rider: Rider? = null,
    val errorMessage: UiText? = null
) : UiState

sealed interface ProfileEvent : UiEvent {
    data object LoadProfile : ProfileEvent
    data object Refresh : ProfileEvent
    data object RequestLogout : ProfileEvent
    data object DismissLogoutDialog : ProfileEvent
    data object ConfirmLogout : ProfileEvent
}

sealed interface ProfileEffect : UiEffect {
    data object LoggedOut : ProfileEffect
    data class ShowMessage(val message: UiText) : ProfileEffect
}
