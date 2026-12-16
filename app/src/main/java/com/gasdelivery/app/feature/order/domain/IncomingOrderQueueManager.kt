package com.gasdelivery.app.feature.order.domain

import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class IncomingOrderQueueState(
    val popupQueue: List<Order> = emptyList(),
    val minimizedOrders: List<Order> = emptyList(),
    val activeInProgressOrder: Order? = null,
    val allAssignedOrders: List<Order> = emptyList()
) {
    val currentPopupOrder: Order? get() = popupQueue.firstOrNull()
    val hasActiveInProgressOrder: Boolean get() = activeInProgressOrder != null
}

/**
 * Coordinates newly assigned delivery orders across all Rider screens:
 * - Tracks which ASSIGNED orders have already been notified/popped up
 * - Shows one incoming order popup at a time (Accept / Reject / Minimize)
 * - Keeps minimized orders in an ordered waiting list so the rider works one order at a time
 */
class IncomingOrderQueueManager {

    private val lock = Any()
    private val seenAssignedCodes = linkedSetOf<String>()
    private val minimizedCodes = linkedSetOf<String>()
    private val popupOrderCodes = mutableListOf<String>()
    private var latestOrdersByCode: Map<String, Order> = emptyMap()
    private var latestActiveInProgress: Order? = null

    private val _state = MutableStateFlow(IncomingOrderQueueState())
    val state: StateFlow<IncomingOrderQueueState> = _state.asStateFlow()

    /**
     * Syncs the rider's active orders list from the backend and returns any
     * brand-new ASSIGNED orders that should trigger a notification + popup.
     */
    fun syncOrders(orders: List<Order>): List<Order> = synchronized(lock) {
        latestOrdersByCode = orders.associateBy { it.code }
        latestActiveInProgress = orders.firstOrNull { it.status == OrderStatus.OUT_FOR_DELIVERY }

        val assignedOrders = orders.filter { it.status == OrderStatus.ASSIGNED }
        val assignedCodeSet = assignedOrders.map { it.code }.toSet()

        // Prune orders that are no longer ASSIGNED (accepted, rejected, cancelled, or reassigned)
        seenAssignedCodes.retainAll(assignedCodeSet)
        minimizedCodes.retainAll(assignedCodeSet)
        popupOrderCodes.retainAll(assignedCodeSet)

        val newlyArrived = mutableListOf<Order>()
        for (order in assignedOrders) {
            if (seenAssignedCodes.add(order.code)) {
                newlyArrived += order
                if (order.code !in minimizedCodes && order.code !in popupOrderCodes) {
                    popupOrderCodes += order.code
                }
            }
        }

        publishStateLocked(assignedOrders)
        newlyArrived
    }

    /**
     * Moves an incoming order out of the popup and into the Minimized Waiting List
     * so the rider can complete one order at a time.
     */
    fun minimize(code: String) = synchronized(lock) {
        popupOrderCodes.remove(code)
        if (latestOrdersByCode[code]?.status == OrderStatus.ASSIGNED) {
            minimizedCodes.add(code)
        }
        publishStateLocked()
    }

    /**
     * Brings a minimized order back into the Accept / Reject / Minimize popup.
     */
    fun reopenFromMinimized(code: String) = synchronized(lock) {
        if (latestOrdersByCode[code]?.status != OrderStatus.ASSIGNED) return@synchronized
        minimizedCodes.remove(code)
        popupOrderCodes.remove(code)
        popupOrderCodes.add(0, code)
        publishStateLocked()
    }

    /**
     * Immediately removes an order from both the popup and minimized list after Accept or Reject.
     */
    fun markHandled(code: String) = synchronized(lock) {
        popupOrderCodes.remove(code)
        minimizedCodes.remove(code)
        seenAssignedCodes.remove(code)
        latestOrdersByCode = latestOrdersByCode - code
        publishStateLocked()
    }

    fun clear() = synchronized(lock) {
        seenAssignedCodes.clear()
        minimizedCodes.clear()
        popupOrderCodes.clear()
        latestOrdersByCode = emptyMap()
        latestActiveInProgress = null
        _state.value = IncomingOrderQueueState()
    }

    private fun publishStateLocked(
        assignedOrders: List<Order> = latestOrdersByCode.values.filter { it.status == OrderStatus.ASSIGNED }
    ) {
        val byCode = assignedOrders.associateBy { it.code }
        val popups = popupOrderCodes.mapNotNull { byCode[it] }
        val minimized = minimizedCodes.mapNotNull { byCode[it] }
        _state.value = IncomingOrderQueueState(
            popupQueue = popups,
            minimizedOrders = minimized,
            activeInProgressOrder = latestActiveInProgress,
            allAssignedOrders = assignedOrders
        )
    }
}
