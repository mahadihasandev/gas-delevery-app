package com.gasdelivery.app.feature.profile.presentation

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.auth.data.dto.toDomain
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import com.gasdelivery.app.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val sessionManager: SessionManager,
    orderRepository: OrderRepository
) : BaseViewModel<ProfileUiState, ProfileEvent, ProfileEffect>(
    ProfileUiState(rider = sessionManager.cachedRider.value?.toDomain())
) {

    init {
        sessionManager.cachedRider
            .onEach { cached ->
                if (cached != null) {
                    updateState { copy(rider = cached.toDomain(), isLoading = false) }
                }
            }
            .launchIn(viewModelScope)

        orderRepository.orderUpdates
            .onEach { fetchProfile(isRefresh = true, showRefreshIndicator = false) }
            .launchIn(viewModelScope)
    }

    override fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.LoadProfile -> fetchProfile(isRefresh = false, showRefreshIndicator = false)
            ProfileEvent.Refresh -> fetchProfile(isRefresh = true, showRefreshIndicator = true)
            ProfileEvent.RequestLogout -> updateState { copy(showLogoutConfirmation = true) }
            ProfileEvent.DismissLogoutDialog -> updateState { copy(showLogoutConfirmation = false) }
            ProfileEvent.ConfirmLogout -> performLogout()
        }
    }

    private fun fetchProfile(isRefresh: Boolean, showRefreshIndicator: Boolean) {
        val hasCached = currentState.rider != null
        executeResult(
            call = { profileRepository.getProfile() },
            onStart = {
                updateState {
                    copy(
                        isLoading = !isRefresh && !hasCached,
                        isRefreshing = showRefreshIndicator,
                        errorMessage = if (isRefresh) null else errorMessage
                    )
                }
            },
            onSuccess = { rider ->
                updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        rider = rider,
                        errorMessage = null
                    )
                }
            },
            onError = { error ->
                updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (!hasCached) error.toUiText() else null
                    )
                }
                if (error != AppError.Unauthorized && hasCached) {
                    sendEffect(ProfileEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }

    private fun performLogout() {
        if (currentState.isLoggingOut) return
        executeResult(
            call = { profileRepository.logout() },
            onStart = {
                updateState {
                    copy(
                        showLogoutConfirmation = false,
                        isLoggingOut = true
                    )
                }
            },
            onSuccess = {
                updateState { copy(isLoggingOut = false) }
                sendEffect(ProfileEffect.LoggedOut)
            },
            onError = { error ->
                updateState { copy(isLoggingOut = false) }
                if (error != AppError.Unauthorized) {
                    sendEffect(ProfileEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }
}
