package com.gasdelivery.app.feature.auth.domain.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.auth.domain.model.AdminProfile
import com.gasdelivery.app.feature.auth.domain.model.AuthSession
import com.gasdelivery.app.feature.auth.domain.model.CustomerProfile
import com.gasdelivery.app.feature.auth.domain.model.UnifiedAuthSession

data class CustomerRegisterInput(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val address: String? = null,
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

data class UpdateCustomerProfileInput(
    val name: String,
    val phone: String,
    val address: String,
    val area: String? = null,
    val landmark: String? = null
)

interface AuthRepository {
    suspend fun unifiedLogin(
        email: String,
        password: String,
        deviceName: String,
        lat: Double? = null,
        lng: Double? = null,
        address: String? = null,
        area: String? = null
    ): AppResult<UnifiedAuthSession>

    suspend fun registerCustomer(input: CustomerRegisterInput, deviceName: String): AppResult<UnifiedAuthSession>

    suspend fun loginWithGoogle(idToken: String, deviceName: String): AppResult<UnifiedAuthSession>

    suspend fun logoutCustomer(): AppResult<Unit>

    suspend fun resendVerificationEmail(): AppResult<String>

    suspend fun refreshCustomerProfile(): AppResult<CustomerProfile>

    suspend fun updateCustomerProfile(input: UpdateCustomerProfileInput): AppResult<CustomerProfile>

    // Legacy direct rider phone login kept for rider compatibility
    suspend fun login(phone: String, password: String, deviceName: String): AppResult<AuthSession>

    suspend fun logout(): AppResult<Unit>

    suspend fun logoutAdmin(): AppResult<Unit>

    suspend fun refreshAdminProfile(): AppResult<AdminProfile>

    suspend fun uploadProfileAvatar(avatarData: String): AppResult<String>

    suspend fun registerFcmToken(token: String): AppResult<Unit>

    suspend fun unregisterFcmToken(): AppResult<Unit>
}
