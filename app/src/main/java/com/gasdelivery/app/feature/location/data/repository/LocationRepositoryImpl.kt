package com.gasdelivery.app.feature.location.data.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.mapData
import com.gasdelivery.app.feature.location.data.dto.LocationsBatchRequestDto
import com.gasdelivery.app.feature.location.data.dto.toDto
import com.gasdelivery.app.feature.location.domain.model.LocationPoint
import com.gasdelivery.app.feature.location.domain.repository.LocationRepository

class LocationRepositoryImpl(
    private val api: GasDeliveryApi
) : LocationRepository {

    override suspend fun sendLocations(points: List<LocationPoint>): AppResult<Int> {
        if (points.isEmpty()) return AppResult.Success(0)
        return api.postLocations(
            LocationsBatchRequestDto(points = points.map { it.toDto() })
        ).mapData { it.saved }
    }
}
