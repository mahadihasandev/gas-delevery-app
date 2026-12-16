package com.gasdelivery.app.feature.order.domain.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.order.domain.model.DeliverOrderInput
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.PaginatedOrders
import kotlinx.coroutines.flow.SharedFlow

interface OrderRepository {
    val orderUpdates: SharedFlow<String>

    suspend fun getActiveOrders(): AppResult<List<Order>>
    suspend fun getCompletedOrders(page: Int, date: String? = null): AppResult<PaginatedOrders>
    suspend fun getOrderDetail(code: String): AppResult<Order>
    suspend fun startDelivery(code: String): AppResult<Order>
    suspend fun rejectOrder(code: String, reason: String? = null): AppResult<Order>
    suspend fun deliverOrder(code: String, input: DeliverOrderInput): AppResult<Order>
}
