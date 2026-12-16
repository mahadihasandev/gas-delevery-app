package com.gasdelivery.app.feature.location.domain.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.location.domain.model.LocationPoint

interface LocationRepository {
    suspend fun sendLocations(points: List<LocationPoint>): AppResult<Int>
}
