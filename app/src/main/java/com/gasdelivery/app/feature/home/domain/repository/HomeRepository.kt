package com.gasdelivery.app.feature.home.domain.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.auth.domain.model.Rider
import com.gasdelivery.app.feature.home.domain.model.TodaySummary

interface HomeRepository {
    suspend fun getRiderProfile(): AppResult<Rider>
    suspend fun getTodaySummary(): AppResult<TodaySummary>
    suspend fun startDuty(): AppResult<Rider>
    suspend fun endDuty(): AppResult<Rider>
}
