package com.gasdelivery.app.feature.history.presentation

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class HistoryViewModel(
    private val orderRepository: OrderRepository
) : BaseViewModel<HistoryUiState, HistoryEvent, HistoryEffect>(HistoryUiState()) {

    init {
        orderRepository.orderUpdates
            .onEach { loadPage(page = 1, isRefresh = true, showRefreshIndicator = false) }
            .launchIn(viewModelScope)
    }

    override fun onEvent(event: HistoryEvent) {
        when (event) {
            HistoryEvent.LoadInitial -> loadPage(page = 1, isRefresh = false, showRefreshIndicator = false)
            HistoryEvent.Refresh -> loadPage(page = 1, isRefresh = true, showRefreshIndicator = true)
            HistoryEvent.LoadMore -> loadNextPage()
        }
    }

    private fun loadPage(page: Int, isRefresh: Boolean, showRefreshIndicator: Boolean) {
        val hasExisting = currentState.orders.isNotEmpty()
        executeResult(
            call = { orderRepository.getCompletedOrders(page = page) },
            onStart = {
                updateState {
                    copy(
                        isLoading = !isRefresh && !hasExisting,
                        isRefreshing = showRefreshIndicator,
                        loadMoreError = null,
                        errorMessage = if (isRefresh) null else errorMessage
                    )
                }
            },
            onSuccess = { paginated ->
                val merged = paginated.items.distinctBy { it.code }
                updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        loadMoreError = null,
                        currentPage = paginated.currentPage,
                        lastPage = paginated.lastPage,
                        orders = merged,
                        dayGroups = groupOrdersByDay(merged),
                        errorMessage = null
                    )
                }
            },
            onError = { error ->
                updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (!hasExisting) error.toUiText() else null
                    )
                }
                if (error != AppError.Unauthorized && hasExisting) {
                    sendEffect(HistoryEffect.ShowMessage(error.toUiText()))
                }
            }
        )
    }

    private fun loadNextPage() {
        val snapshot = currentState
        if (snapshot.isLoading || snapshot.isRefreshing || snapshot.isLoadingMore || !snapshot.hasMore) {
            return
        }
        val nextPage = snapshot.currentPage + 1
        executeResult(
            call = { orderRepository.getCompletedOrders(page = nextPage) },
            onStart = {
                updateState { copy(isLoadingMore = true, loadMoreError = null) }
            },
            onSuccess = { paginated ->
                val merged = (currentState.orders + paginated.items).distinctBy { it.code }
                updateState {
                    copy(
                        isLoadingMore = false,
                        loadMoreError = null,
                        currentPage = paginated.currentPage,
                        lastPage = paginated.lastPage,
                        orders = merged,
                        dayGroups = groupOrdersByDay(merged)
                    )
                }
            },
            onError = { error ->
                updateState {
                    copy(
                        isLoadingMore = false,
                        loadMoreError = if (error == AppError.Unauthorized) null else error.toUiText()
                    )
                }
            }
        )
    }

    companion object {
        fun groupOrdersByDay(orders: List<Order>): List<HistoryDayGroup> {
            val grouped = linkedMapOf<String, MutableList<Order>>()
            orders.forEach { order ->
                val timestamp = order.timeline.deliveredAt
                    ?: order.timeline.cancelledAt
                    ?: order.timeline.createdAt
                val dayKey = Formatters.formatDayKey(timestamp).ifBlank { "unknown" }
                grouped.getOrPut(dayKey) { mutableListOf() }.add(order)
            }
            return grouped.map { (key, list) ->
                HistoryDayGroup(dayKey = key, orders = list)
            }
        }
    }
}
