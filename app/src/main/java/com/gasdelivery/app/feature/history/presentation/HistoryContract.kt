package com.gasdelivery.app.feature.history.presentation

import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.feature.order.domain.model.Order

data class HistoryDayGroup(
    val dayKey: String,
    val orders: List<Order>
)

data class HistoryUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val loadMoreError: UiText? = null,
    val currentPage: Int = 0,
    val lastPage: Int = 1,
    val orders: List<Order> = emptyList(),
    val dayGroups: List<HistoryDayGroup> = emptyList(),
    val errorMessage: UiText? = null
) : UiState {
    val hasMore: Boolean get() = currentPage < lastPage
}

sealed interface HistoryEvent : UiEvent {
    data object LoadInitial : HistoryEvent
    data object Refresh : HistoryEvent
    data object LoadMore : HistoryEvent
}

sealed interface HistoryEffect : UiEffect {
    data class ShowMessage(val message: UiText) : HistoryEffect
}
