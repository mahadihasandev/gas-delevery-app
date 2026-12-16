package com.gasdelivery.app.feature.customer.presentation.orders

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.core.storage.SessionState
import com.gasdelivery.app.feature.customer.domain.repository.CustomerRepository
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import kotlinx.coroutines.launch

enum class CustomerOrdersTab {
    ACTIVE,
    PAST
}

data class CustomerOrdersUiState(
    val selectedTab: CustomerOrdersTab = CustomerOrdersTab.ACTIVE,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: UiText? = null,
    val orders: List<Order> = emptyList()
) : UiState {
    val filteredOrders: List<Order>
        get() = when (selectedTab) {
            CustomerOrdersTab.ACTIVE -> orders.filter {
                it.status in setOf(OrderStatus.PENDING, OrderStatus.ASSIGNED, OrderStatus.OUT_FOR_DELIVERY)
            }
            CustomerOrdersTab.PAST -> orders.filter {
                it.status in setOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED)
            }
        }
}

sealed interface CustomerOrdersEvent : UiEvent {
    data class SelectTab(val tab: CustomerOrdersTab) : CustomerOrdersEvent
    data object OnScreenVisible : CustomerOrdersEvent
    data object Refresh : CustomerOrdersEvent
    data object Retry : CustomerOrdersEvent
}

sealed interface CustomerOrdersEffect : UiEffect

class CustomerOrdersViewModel(
    private val customerRepository: CustomerRepository,
    private val sessionManager: SessionManager
) : BaseViewModel<CustomerOrdersUiState, CustomerOrdersEvent, CustomerOrdersEffect>(CustomerOrdersUiState()) {

    init {
        viewModelScope.launch {
            sessionManager.sessionState.collect { state ->
                if (state == SessionState.CustomerAuthenticated) {
                    loadOrders(isRefresh = false)
                } else {
                    updateState { copy(orders = emptyList(), isLoading = false, error = null) }
                }
            }
        }
    }

    override fun onEvent(event: CustomerOrdersEvent) {
        when (event) {
            is CustomerOrdersEvent.SelectTab -> updateState { copy(selectedTab = event.tab) }
            CustomerOrdersEvent.OnScreenVisible -> loadOrders(isRefresh = false)
            CustomerOrdersEvent.Refresh -> loadOrders(isRefresh = true)
            CustomerOrdersEvent.Retry -> loadOrders(isRefresh = false)
        }
    }

    private fun loadOrders(isRefresh: Boolean) {
        if (sessionManager.sessionState.value != SessionState.CustomerAuthenticated) return
        executeResult(
            call = { customerRepository.getOrders("all") },
            onStart = {
                updateState {
                    if (isRefresh) copy(isRefreshing = true, error = null)
                    else copy(isLoading = orders.isEmpty(), error = null)
                }
            },
            onSuccess = { list ->
                updateState {
                    copy(isLoading = false, isRefreshing = false, orders = list, error = null)
                }
            },
            onError = { err ->
                updateState {
                    copy(isLoading = false, isRefreshing = false, error = err.toUiText())
                }
            }
        )
    }
}
