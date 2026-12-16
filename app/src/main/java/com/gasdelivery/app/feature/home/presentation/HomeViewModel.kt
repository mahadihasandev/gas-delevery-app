package com.gasdelivery.app.feature.home.presentation

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.auth.data.dto.toDomain
import com.gasdelivery.app.feature.home.domain.repository.HomeRepository
import com.gasdelivery.app.feature.order.domain.IncomingOrderQueueManager
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.Calendar

class HomeViewModel(
    private val homeRepository: HomeRepository,
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager,
    private val incomingOrderQueueManager: IncomingOrderQueueManager = IncomingOrderQueueManager(),
    private val currentHourProvider: () -> Int = { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
) : BaseViewModel<HomeUiState, HomeEvent, HomeEffect>(
    HomeUiState(
        dayPeriod = resolveDayPeriod(currentHourProvider()),
        rider = sessionManager.cachedRider.value?.toDomain()
    )
) {

    init {
        orderRepository.orderUpdates
            .onEach { loadDashboard(isRefresh = true, showRefreshIndicator = false) }
            .launchIn(viewModelScope)
    }

    override fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.LoadInitial -> loadDashboard(isRefresh = false, showRefreshIndicator = false)
            HomeEvent.Refresh -> loadDashboard(isRefresh = true, showRefreshIndicator = true)
            HomeEvent.StartDutyConfirmed -> toggleDuty(start = true)
            HomeEvent.EndDutyClicked -> toggleDuty(start = false)
            is HomeEvent.AcceptAssignedOrder -> acceptAssignedOrder(event.code)
            is HomeEvent.RejectAssignedOrder -> rejectAssignedOrder(event.code)
        }
    }

    private fun acceptAssignedOrder(code: String) {
        if (currentState.busyOrderCode != null) return
        val inProgress = currentState.activeOrders.firstOrNull { it.status == OrderStatus.OUT_FOR_DELIVERY }
        if (inProgress != null) {
            sendEffect(
                HomeEffect.ShowMessage(
                    UiText.Dynamic("Finish active delivery ${inProgress.code} first (one order at a time).")
                )
            )
            return
        }

        executeResult(
            call = { orderRepository.startDelivery(code) },
            onStart = { updateState { copy(busyOrderCode = code) } },
            onSuccess = {
                incomingOrderQueueManager.markHandled(code)
                updateState { copy(busyOrderCode = null) }
                sendEffect(HomeEffect.SyncLocationTracking(true))
                sendEffect(HomeEffect.ShowMessage(UiText.Dynamic("Accepted $code — delivery started!")))
                sendEffect(HomeEffect.OpenOrderDetail(code))
            },
            onError = { error ->
                updateState { copy(busyOrderCode = null) }
                if (error != AppError.Unauthorized) {
                    sendEffect(HomeEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }

    private fun rejectAssignedOrder(code: String) {
        if (currentState.busyOrderCode != null) return
        executeResult(
            call = { orderRepository.rejectOrder(code) },
            onStart = { updateState { copy(busyOrderCode = code) } },
            onSuccess = {
                incomingOrderQueueManager.markHandled(code)
                updateState { copy(busyOrderCode = null) }
                sendEffect(HomeEffect.ShowMessage(UiText.Dynamic("Order $code rejected and returned to dispatch.")))
            },
            onError = { error ->
                updateState { copy(busyOrderCode = null) }
                if (error != AppError.Unauthorized) {
                    sendEffect(HomeEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }

    private fun loadDashboard(isRefresh: Boolean, showRefreshIndicator: Boolean) {
        launchSafe(
            onError = { error ->
                val uiError = error.toUiText()
                updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (summary == null && activeOrders.isEmpty()) uiError else null
                    )
                }
                if (isRefresh) {
                    sendEffect(HomeEffect.ShowMessage(uiError))
                }
            }
        ) {
            val hasExistingContent = currentState.summary != null || currentState.activeOrders.isNotEmpty()
            updateState {
                copy(
                    dayPeriod = resolveDayPeriod(currentHourProvider()),
                    isLoading = !isRefresh && !hasExistingContent,
                    isRefreshing = showRefreshIndicator,
                    errorMessage = if (isRefresh) null else errorMessage
                )
            }

            coroutineScope {
                val riderDeferred = async { homeRepository.getRiderProfile() }
                val summaryDeferred = async { homeRepository.getTodaySummary() }
                val ordersDeferred = async { orderRepository.getActiveOrders() }

                val riderResult = riderDeferred.await()
                val summaryResult = summaryDeferred.await()
                val ordersResult = ordersDeferred.await()

                val firstError = listOf(riderResult, summaryResult, ordersResult)
                    .filterIsInstance<AppResult.Error>()
                    .firstOrNull()
                    ?.error

                if (firstError == AppError.Unauthorized) {
                    updateState { copy(isLoading = false, isRefreshing = false) }
                    return@coroutineScope
                }

                val updatedRider = (riderResult as? AppResult.Success)?.data ?: currentState.rider
                val updatedSummary = (summaryResult as? AppResult.Success)?.data ?: currentState.summary
                val updatedOrders = (ordersResult as? AppResult.Success)?.data ?: currentState.activeOrders

                val allFailed = riderResult is AppResult.Error &&
                    summaryResult is AppResult.Error &&
                    ordersResult is AppResult.Error

                updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        rider = updatedRider,
                        summary = updatedSummary,
                        activeOrders = updatedOrders,
                        errorMessage = if (allFailed && !hasExistingContent) {
                            firstError?.toUiText()
                        } else {
                            null
                        }
                    )
                }

                if (riderResult is AppResult.Success) {
                    sendEffect(HomeEffect.SyncLocationTracking(riderResult.data.isOnDuty))
                }

                if (firstError != null && (hasExistingContent || !allFailed)) {
                    sendEffect(HomeEffect.ShowMessage(firstError.toUiText()))
                }
            }
        }
    }

    private fun toggleDuty(start: Boolean) {
        if (currentState.isTogglingDuty) return
        executeResult(
            call = { if (start) homeRepository.startDuty() else homeRepository.endDuty() },
            onStart = { updateState { copy(isTogglingDuty = true) } },
            onSuccess = { updatedRider ->
                updateState {
                    copy(
                        isTogglingDuty = false,
                        rider = updatedRider
                    )
                }
                sendEffect(HomeEffect.SyncLocationTracking(updatedRider.isOnDuty))
            },
            onError = { error ->
                updateState { copy(isTogglingDuty = false) }
                if (error != AppError.Unauthorized) {
                    sendEffect(HomeEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }

    companion object {
        fun resolveDayPeriod(hourOfDay: Int): DayPeriod = when (hourOfDay) {
            in 5..11 -> DayPeriod.MORNING
            in 12..16 -> DayPeriod.AFTERNOON
            else -> DayPeriod.EVENING
        }
    }
}
