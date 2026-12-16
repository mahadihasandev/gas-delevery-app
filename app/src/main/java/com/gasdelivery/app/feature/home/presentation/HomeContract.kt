package com.gasdelivery.app.feature.home.presentation

import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.feature.auth.domain.model.Rider
import com.gasdelivery.app.feature.home.domain.model.TodaySummary
import com.gasdelivery.app.feature.order.domain.model.Order

enum class DayPeriod {
    MORNING,
    AFTERNOON,
    EVENING
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isTogglingDuty: Boolean = false,
    val busyOrderCode: String? = null,
    val dayPeriod: DayPeriod = DayPeriod.MORNING,
    val rider: Rider? = null,
    val summary: TodaySummary? = null,
    val activeOrders: List<Order> = emptyList(),
    val errorMessage: UiText? = null
) : UiState

sealed interface HomeEvent : UiEvent {
    data object LoadInitial : HomeEvent
    data object Refresh : HomeEvent
    data object StartDutyConfirmed : HomeEvent
    data object EndDutyClicked : HomeEvent
    data class AcceptAssignedOrder(val code: String) : HomeEvent
    data class RejectAssignedOrder(val code: String) : HomeEvent
}

sealed interface HomeEffect : UiEffect {
    data class SyncLocationTracking(val shouldRun: Boolean) : HomeEffect
    data class ShowMessage(val message: UiText) : HomeEffect
    data class OpenOrderDetail(val code: String) : HomeEffect
}
