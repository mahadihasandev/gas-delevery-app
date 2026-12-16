package com.gasdelivery.app.feature.profile.domain.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.auth.domain.model.Rider

interface ProfileRepository {
    suspend fun getProfile(): AppResult<Rider>
    suspend fun logout(): AppResult<Unit>
}
