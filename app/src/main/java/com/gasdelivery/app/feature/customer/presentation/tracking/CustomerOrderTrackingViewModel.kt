package com.gasdelivery.app.feature.customer.presentation.tracking

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.result.onSuccess
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.feature.customer.domain.model.OrderTrackingInfo
import com.gasdelivery.app.feature.customer.domain.repository.CustomerRepository
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class CustomerOrderTrackingUiState(
    val isLoading: Boolean = true,
    val isCancelling: Boolean = false,
    val error: UiText? = null,
    val order: Order? = null,
    val tracking: OrderTrackingInfo? = null
) : UiState

sealed interface CustomerOrderTrackingEvent : UiEvent {
    data object Refresh : CustomerOrderTrackingEvent
    data object CancelOrder : CustomerOrderTrackingEvent
}

sealed interface CustomerOrderTrackingEffect : UiEffect {
    data class ShowMessage(val message: UiText) : CustomerOrderTrackingEffect
}

class CustomerOrderTrackingViewModel(
    private val orderCode: String,
    private val customerRepository: CustomerRepository
) : BaseViewModel<CustomerOrderTrackingUiState, CustomerOrderTrackingEvent, CustomerOrderTrackingEffect>(
    CustomerOrderTrackingUiState()
) {

    init {
        loadAll()
        startLivePolling()
    }

    override fun onEvent(event: CustomerOrderTrackingEvent) {
        when (event) {
            CustomerOrderTrackingEvent.Refresh -> loadAll()
            CustomerOrderTrackingEvent.CancelOrder -> cancelOrder()
        }
    }

    private fun loadAll() {
        executeResult(
            call = { customerRepository.getOrderDetail(orderCode) },
            onStart = { updateState { copy(isLoading = order == null, error = null) } },
            onSuccess = { order ->
                updateState { copy(isLoading = false, order = order, error = null) }
                refreshTrackingOnce()
            },
            onError = { err ->
                updateState { copy(isLoading = false, error = err.toUiText()) }
            }
        )
    }

    private fun refreshTrackingOnce() {
        launchSafe {
            customerRepository.getOrderTracking(orderCode).onSuccess { tracking ->
                updateState { copy(tracking = tracking) }
            }
        }
    }

    private fun startLivePolling() {
        viewModelScope.launch {
            while (isActive) {
                delay(10_000L)
                val status = currentState.order?.status
                if (status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED) {
                    break
                }
                customerRepository.getOrderTracking(orderCode).onSuccess { tracking ->
                    val statusChanged = currentState.order?.status != tracking.status
                    updateState { copy(tracking = tracking) }
                    if (statusChanged) {
                        val riderName = tracking.rider?.name ?: "Delivery man"
                        when (tracking.status) {
                            OrderStatus.ASSIGNED -> sendEffect(
                                CustomerOrderTrackingEffect.ShowMessage(UiText.Dynamic("Order assigned to $riderName"))
                            )
                            OrderStatus.OUT_FOR_DELIVERY -> sendEffect(
                                CustomerOrderTrackingEffect.ShowMessage(UiText.Dynamic("$riderName accepted your delivery & is on the way!"))
                            )
                            OrderStatus.DELIVERED -> sendEffect(
                                CustomerOrderTrackingEffect.ShowMessage(UiText.Dynamic("Delivery confirmed by $riderName!"))
                            )
                            else -> Unit
                        }
                        customerRepository.getOrderDetail(orderCode).onSuccess { updatedOrder ->
                            updateState { copy(order = updatedOrder) }
                        }
                    }
                }
            }
        }
    }

    private fun cancelOrder() {
        if (currentState.isCancelling) return
        executeResult(
            call = { customerRepository.cancelOrder(orderCode) },
            onStart = { updateState { copy(isCancelling = true) } },
            onSuccess = { cancelled ->
                updateState { copy(isCancelling = false, order = cancelled) }
                refreshTrackingOnce()
                sendEffect(CustomerOrderTrackingEffect.ShowMessage(UiText.Dynamic("Order cancelled.")))
            },
            onError = { err ->
                updateState { copy(isCancelling = false) }
                sendEffect(CustomerOrderTrackingEffect.ShowMessage(err.toUiText()))
            }
        )
    }
}
