package com.gasdelivery.app.feature.profile.data.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.map
import com.gasdelivery.app.core.common.result.onSuccess
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.mapData
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.auth.data.dto.toCachedSession
import com.gasdelivery.app.feature.auth.data.dto.toDomain
import com.gasdelivery.app.feature.auth.domain.model.Rider
import com.gasdelivery.app.feature.profile.domain.repository.ProfileRepository

class ProfileRepositoryImpl(
    private val api: GasDeliveryApi,
    private val sessionManager: SessionManager
) : ProfileRepository {

    override suspend fun getProfile(): AppResult<Rider> =
        api.getMe()
            .mapData { it.toDomain() }
            .onSuccess { sessionManager.updateRider(it.toCachedSession()) }

    override suspend fun logout(): AppResult<Unit> =
        api.logout()
            .map { Unit }
            .onSuccess {
                sessionManager.clearSession()
            }
}
