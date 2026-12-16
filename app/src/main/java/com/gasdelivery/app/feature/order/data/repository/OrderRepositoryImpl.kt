package com.gasdelivery.app.feature.order.data.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.onSuccess
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.mapData
import com.gasdelivery.app.feature.order.data.dto.RejectOrderRequestDto
import com.gasdelivery.app.feature.order.data.dto.toDomain
import com.gasdelivery.app.feature.order.data.dto.toDto
import com.gasdelivery.app.feature.order.domain.model.DeliverOrderInput
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.PaginatedOrders
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class OrderRepositoryImpl(
    private val api: GasDeliveryApi
) : OrderRepository {

    private val _orderUpdates = MutableSharedFlow<String>(extraBufferCapacity = 4)
    override val orderUpdates: SharedFlow<String> = _orderUpdates.asSharedFlow()

    override suspend fun getActiveOrders(): AppResult<List<Order>> =
        api.getActiveOrders().mapData { list -> list.map { it.toDomain() } }

    override suspend fun getCompletedOrders(page: Int, date: String?): AppResult<PaginatedOrders> =
        api.getCompletedOrders(page = page, date = date).mapData { it.toDomain() }

    override suspend fun getOrderDetail(code: String): AppResult<Order> =
        api.getOrderDetail(code).mapData { it.toDomain() }

    override suspend fun startDelivery(code: String): AppResult<Order> =
        api.startOrderDelivery(code)
            .mapData { it.toDomain() }
            .onSuccess { _orderUpdates.tryEmit(code) }

    override suspend fun rejectOrder(code: String, reason: String?): AppResult<Order> =
        api.rejectOrderAssignment(code, RejectOrderRequestDto(reason = reason?.trim()?.takeIf { it.isNotBlank() }))
            .mapData { it.toDomain() }
            .onSuccess { _orderUpdates.tryEmit(code) }

    override suspend fun deliverOrder(code: String, input: DeliverOrderInput): AppResult<Order> =
        api.deliverOrder(code, input.toDto())
            .mapData { it.toDomain() }
            .onSuccess { _orderUpdates.tryEmit(code) }
}
