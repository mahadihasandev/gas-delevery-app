package com.gasdelivery.app.feature.home.data.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.onSuccess
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.mapData
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.auth.data.dto.toCachedSession
import com.gasdelivery.app.feature.auth.data.dto.toDomain
import com.gasdelivery.app.feature.auth.domain.model.Rider
import com.gasdelivery.app.feature.home.data.dto.toDomain
import com.gasdelivery.app.feature.home.domain.model.TodaySummary
import com.gasdelivery.app.feature.home.domain.repository.HomeRepository

class HomeRepositoryImpl(
    private val api: GasDeliveryApi,
    private val sessionManager: SessionManager
) : HomeRepository {

    override suspend fun getRiderProfile(): AppResult<Rider> =
        api.getMe()
            .mapData { it.toDomain() }
            .onSuccess { sessionManager.updateRider(it.toCachedSession()) }

    override suspend fun getTodaySummary(): AppResult<TodaySummary> =
        api.getTodaySummary().mapData { it.toDomain() }

    override suspend fun startDuty(): AppResult<Rider> =
        api.startDuty()
            .mapData { it.toDomain() }
            .onSuccess { sessionManager.updateRider(it.toCachedSession()) }

    override suspend fun endDuty(): AppResult<Rider> =
        api.endDuty()
            .mapData { it.toDomain() }
            .onSuccess { sessionManager.updateRider(it.toCachedSession()) }
}
