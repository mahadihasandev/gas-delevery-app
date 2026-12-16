package com.gasdelivery.app.feature.auth.data.dto

import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.core.storage.CachedAdminSession
import com.gasdelivery.app.core.storage.CachedCustomerSession
import com.gasdelivery.app.feature.auth.domain.model.AdminProfile
import com.gasdelivery.app.feature.auth.domain.model.CustomerProfile
import com.gasdelivery.app.feature.auth.domain.model.UnifiedAuthSession
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UnifiedLoginRequestDto(
    val email: String,
    val password: String,
    @SerialName("device_name") val deviceName: String,
    val lat: Double? = null,
    val lng: Double? = null,
    val address: String? = null,
    val area: String? = null
)

@Serializable
data class CustomerRegisterRequestDto(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val address: String? = null,
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("device_name") val deviceName: String
)

@Serializable
data class GoogleAuthRequestDto(
    @SerialName("id_token") val idToken: String,
    @SerialName("device_name") val deviceName: String,
    val phone: String? = null
)

@Serializable
data class RegisterFcmTokenRequestDto(
    val token: String
)

@Serializable
data class FcmTokenStatusDto(
    val registered: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class UpdateCustomerProfileRequestDto(
    val name: String,
    val phone: String,
    val address: String,
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

@Serializable
data class CustomerDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String? = null,
    val role: String = "customer",
    @SerialName("email_verified") val emailVerified: Boolean = false,
    @SerialName("auth_provider") val authProvider: String? = null,
    @SerialName("google_connected") val googleConnected: Boolean = false,
    @SerialName("google_avatar_url") val googleAvatarUrl: String? = null,
    val address: String? = null,
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

@Serializable
data class AdminDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val role: String = "admin",
    @SerialName("role_label") val roleLabel: String = "Admin",
    val permissions: List<String> = emptyList()
)

@Serializable
data class UploadProfileAvatarRequestDto(
    @SerialName("avatar_data") val avatarData: String
)

@Serializable
data class UploadProfileAvatarDataDto(
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("size_kb") val sizeKb: Int = 0
)

@Serializable
data class UnifiedLoginDataDto(
    val role: String,
    val token: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_at") val expiresAt: String? = null,
    val rider: RiderDto? = null,
    val customer: CustomerDto? = null,
    val admin: AdminDto? = null
)

@Serializable
data class CustomerAuthDataDto(
    val token: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_at") val expiresAt: String? = null,
    val customer: CustomerDto
)

@Serializable
data class EmailVerificationStatusDto(
    @SerialName("email_verified") val emailVerified: Boolean = false
)

fun CustomerDto.toDomain(): CustomerProfile = CustomerProfile(
    id = id,
    name = name,
    email = email,
    phone = phone?.takeIf { it.isNotBlank() },
    emailVerified = emailVerified,
    address = address?.takeIf { it.isNotBlank() },
    area = area?.takeIf { it.isNotBlank() },
    landmark = landmark?.takeIf { it.isNotBlank() },
    lat = lat,
    lng = lng,
    avatarUrl = googleAvatarUrl?.takeIf { it.isNotBlank() }
)

fun CustomerProfile.toCachedSession(): CachedCustomerSession = CachedCustomerSession(
    id = id,
    name = name,
    email = email,
    phone = phone,
    emailVerified = emailVerified,
    address = address,
    area = area,
    landmark = landmark,
    lat = lat,
    lng = lng,
    avatarUrl = avatarUrl
)

fun CachedCustomerSession.toDomain(): CustomerProfile = CustomerProfile(
    id = id,
    name = name,
    email = email,
    phone = phone,
    emailVerified = emailVerified,
    address = address,
    area = area,
    landmark = landmark,
    lat = lat,
    lng = lng,
    avatarUrl = avatarUrl
)

fun AdminDto.toDomain(): AdminProfile = AdminProfile(
    id = id,
    name = name,
    email = email,
    phone = phone?.takeIf { it.isNotBlank() },
    role = AppUserRole.fromApi(role),
    roleLabel = roleLabel.ifBlank { if (role.equals("admin", ignoreCase = true)) "Admin" else "Manager" },
    permissions = permissions.toSet(),
    avatarUrl = avatarUrl?.takeIf { it.isNotBlank() }
)

fun AdminProfile.toCachedSession(): CachedAdminSession = CachedAdminSession(
    id = id,
    name = name,
    email = email,
    phone = phone,
    role = role,
    roleLabel = roleLabel,
    permissions = permissions,
    avatarUrl = avatarUrl
)

fun UnifiedLoginDataDto.toDomain(message: String?): UnifiedAuthSession = UnifiedAuthSession(
    role = AppUserRole.fromApi(role),
    token = token,
    rider = rider?.toDomain(),
    customer = customer?.toDomain(),
    admin = admin?.toDomain(),
    message = message
)
