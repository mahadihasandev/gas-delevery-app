package com.gasdelivery.app.feature.auth.data.repository

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.map
import com.gasdelivery.app.core.common.result.onSuccess
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.mapData
import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.auth.data.dto.CustomerRegisterRequestDto
import com.gasdelivery.app.feature.auth.data.dto.GoogleAuthRequestDto
import com.gasdelivery.app.feature.auth.data.dto.LoginRequestDto
import com.gasdelivery.app.feature.auth.data.dto.RegisterFcmTokenRequestDto
import com.gasdelivery.app.feature.auth.data.dto.UnifiedLoginRequestDto
import com.gasdelivery.app.feature.auth.data.dto.UpdateCustomerProfileRequestDto
import com.gasdelivery.app.feature.auth.data.dto.UploadProfileAvatarRequestDto
import com.gasdelivery.app.feature.auth.data.dto.toCachedSession
import com.gasdelivery.app.feature.auth.data.dto.toDomain
import com.gasdelivery.app.feature.auth.domain.model.AdminProfile
import com.gasdelivery.app.feature.auth.domain.model.AuthSession
import com.gasdelivery.app.feature.auth.domain.model.CustomerProfile
import com.gasdelivery.app.feature.auth.domain.model.UnifiedAuthSession
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.auth.domain.repository.CustomerRegisterInput
import com.gasdelivery.app.feature.auth.domain.repository.UpdateCustomerProfileInput

class AuthRepositoryImpl(
    private val api: GasDeliveryApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun unifiedLogin(
        email: String,
        password: String,
        deviceName: String,
        lat: Double?,
        lng: Double?,
        address: String?,
        area: String?
    ): AppResult<UnifiedAuthSession> {
        val request = UnifiedLoginRequestDto(
            email = email.trim().lowercase(),
            password = password,
            deviceName = deviceName.ifBlank { "Android" },
            lat = lat,
            lng = lng,
            address = address?.trim()?.takeIf { it.isNotBlank() },
            area = area?.trim()?.takeIf { it.isNotBlank() }
        )
        return when (val result = api.unifiedLogin(request)) {
            is AppResult.Error -> result
            is AppResult.Success -> {
                val payload = result.data.data
                if (result.data.success && payload != null) {
                    val session = payload.toDomain(result.data.message)
                    persistUnifiedSession(session)
                    AppResult.Success(session)
                } else {
                    AppResult.Error(AppError.Unknown(message = result.data.message))
                }
            }
        }
    }

    override suspend fun registerCustomer(
        input: CustomerRegisterInput,
        deviceName: String
    ): AppResult<UnifiedAuthSession> {
        val request = CustomerRegisterRequestDto(
            name = input.name.trim(),
            email = input.email.trim().lowercase(),
            phone = input.phone.trim(),
            password = input.password,
            address = input.address?.trim()?.takeIf { it.isNotBlank() },
            area = input.area?.trim()?.takeIf { it.isNotBlank() },
            landmark = input.landmark?.trim()?.takeIf { it.isNotBlank() },
            lat = input.lat,
            lng = input.lng,
            deviceName = deviceName.ifBlank { "Android" }
        )
        return when (val result = api.registerCustomer(request)) {
            is AppResult.Error -> result
            is AppResult.Success -> {
                val payload = result.data.data
                if (result.data.success && payload != null) {
                    val customer = payload.customer.toDomain()
                    val session = UnifiedAuthSession(
                        role = AppUserRole.CUSTOMER,
                        token = payload.token,
                        customer = customer,
                        message = result.data.message
                    )
                    sessionManager.saveCustomerSession(payload.token, customer.toCachedSession())
                    AppResult.Success(session)
                } else {
                    AppResult.Error(AppError.Unknown(message = result.data.message))
                }
            }
        }
    }

    override suspend fun loginWithGoogle(
        idToken: String,
        deviceName: String
    ): AppResult<UnifiedAuthSession> {
        val request = GoogleAuthRequestDto(
            idToken = idToken,
            deviceName = deviceName.ifBlank { "Android" }
        )
        return when (val result = api.loginWithGoogle(request)) {
            is AppResult.Error -> result
            is AppResult.Success -> {
                val payload = result.data.data
                if (result.data.success && payload != null) {
                    val customer = payload.customer.toDomain()
                    val session = UnifiedAuthSession(
                        role = AppUserRole.CUSTOMER,
                        token = payload.token,
                        customer = customer,
                        message = result.data.message
                    )
                    sessionManager.saveCustomerSession(payload.token, customer.toCachedSession())
                    AppResult.Success(session)
                } else {
                    AppResult.Error(AppError.Unknown(message = result.data.message))
                }
            }
        }
    }

    override suspend fun logoutCustomer(): AppResult<Unit> {
        runCatching { api.unregisterFcmToken() }
        val result = api.logoutCustomer().map { Unit }
        sessionManager.clearSession()
        return result
    }

    override suspend fun resendVerificationEmail(): AppResult<String> {
        return when (val result = api.resendCustomerVerification()) {
            is AppResult.Error -> result
            is AppResult.Success -> {
                val verified = result.data.data?.emailVerified ?: false
                if (verified) {
                    sessionManager.cachedCustomer.value?.let {
                        sessionManager.updateCustomer(it.copy(emailVerified = true))
                    }
                }
                AppResult.Success(result.data.message ?: "Verification email sent.")
            }
        }
    }

    override suspend fun refreshCustomerProfile(): AppResult<CustomerProfile> {
        return api.getCustomerMe()
            .mapData { it.toDomain() }
            .onSuccess { profile ->
                sessionManager.updateCustomer(profile.toCachedSession())
            }
    }

    override suspend fun updateCustomerProfile(
        input: UpdateCustomerProfileInput
    ): AppResult<CustomerProfile> {
        val request = UpdateCustomerProfileRequestDto(
            name = input.name.trim(),
            phone = input.phone.trim(),
            address = input.address.trim(),
            area = input.area?.trim()?.takeIf { it.isNotBlank() },
            landmark = input.landmark?.trim()?.takeIf { it.isNotBlank() }
        )
        return api.updateCustomerProfile(request)
            .mapData { it.toDomain() }
            .onSuccess { profile ->
                sessionManager.updateCustomer(profile.toCachedSession())
            }
    }

    override suspend fun login(
        phone: String,
        password: String,
        deviceName: String
    ): AppResult<AuthSession> {
        val request = LoginRequestDto(
            phone = phone.trim(),
            password = password,
            deviceName = deviceName.ifBlank { "Android" }
        )
        return when (val result = api.login(request)) {
            is AppResult.Error -> result
            is AppResult.Success -> {
                val response = result.data
                val payload = response.data
                if (response.success && payload != null) {
                    val session = payload.toDomain(message = response.message)
                    sessionManager.saveSession(
                        token = session.token,
                        rider = session.rider.toCachedSession()
                    )
                    AppResult.Success(session)
                } else {
                    result.mapData { it.toDomain(response.message) }
                }
            }
        }
    }

    override suspend fun logout(): AppResult<Unit> {
        runCatching { api.unregisterFcmToken() }
        val result = api.logout().map { Unit }
        sessionManager.clearSession()
        return result
    }

    override suspend fun logoutAdmin(): AppResult<Unit> {
        runCatching { api.unregisterFcmToken() }
        val result = api.logoutAdmin().map { Unit }
        sessionManager.clearSession()
        return result
    }

    override suspend fun refreshAdminProfile(): AppResult<AdminProfile> {
        return api.getAdminMe()
            .mapData { it.toDomain() }
            .onSuccess { profile ->
                sessionManager.updateAdmin(profile.toCachedSession())
            }
    }

    override suspend fun uploadProfileAvatar(avatarData: String): AppResult<String> {
        return when (val result = api.uploadProfileAvatar(UploadProfileAvatarRequestDto(avatarData = avatarData))) {
            is AppResult.Error -> result
            is AppResult.Success -> {
                val url = result.data.data?.avatarUrl?.takeIf { it.isNotBlank() }
                if (url != null) {
                    sessionManager.cachedRider.value?.let { current ->
                        sessionManager.updateRider(current.copy(avatarUrl = url))
                    }
                    sessionManager.cachedAdmin.value?.let { current ->
                        sessionManager.updateAdmin(current.copy(avatarUrl = url))
                    }
                    sessionManager.cachedCustomer.value?.let { current ->
                        sessionManager.updateCustomer(current.copy(avatarUrl = url))
                    }
                    AppResult.Success(url)
                } else {
                    AppResult.Error(com.gasdelivery.app.core.common.result.AppError.Unknown("Could not update profile photo."))
                }
            }
        }
    }

    override suspend fun registerFcmToken(token: String): AppResult<Unit> {
        val cleaned = token.trim()
        if (cleaned.isBlank()) return AppResult.Success(Unit)
        return api.registerFcmToken(RegisterFcmTokenRequestDto(token = cleaned)).map { Unit }
    }

    override suspend fun unregisterFcmToken(): AppResult<Unit> =
        api.unregisterFcmToken().map { Unit }

    private suspend fun persistUnifiedSession(session: UnifiedAuthSession) {
        when (session.role) {
            AppUserRole.ADMIN, AppUserRole.MANAGER -> {
                session.admin?.let { admin ->
                    sessionManager.saveAdminSession(session.token, admin.toCachedSession())
                }
            }
            AppUserRole.RIDER -> {
                session.rider?.let { rider ->
                    sessionManager.saveSession(session.token, rider.toCachedSession())
                }
            }
            AppUserRole.CUSTOMER -> {
                session.customer?.let { customer ->
                    sessionManager.saveCustomerSession(session.token, customer.toCachedSession())
                }
            }
        }
    }
}
