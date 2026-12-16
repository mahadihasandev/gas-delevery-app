package com.gasdelivery.app.feature.auth.data.dto

import com.gasdelivery.app.core.storage.CachedRiderSession
import com.gasdelivery.app.feature.auth.domain.model.AuthSession
import com.gasdelivery.app.feature.auth.domain.model.Rider
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val phone: String,
    val password: String,
    @SerialName("device_name") val deviceName: String
)

@Serializable
data class LoginDataDto(
    val token: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_at") val expiresAt: String? = null,
    val rider: RiderDto
)

@Serializable
data class RiderDto(
    val id: Long,
    val name: String,
    val phone: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_on_duty") val isOnDuty: Boolean = false,
    @SerialName("duty_started_at") val dutyStartedAt: String? = null,
    @SerialName("cash_in_hand") val cashInHand: Double = 0.0
)

fun RiderDto.toDomain(): Rider = Rider(
    id = id,
    name = name,
    phone = phone,
    isOnDuty = isOnDuty,
    dutyStartedAt = dutyStartedAt,
    cashInHand = cashInHand,
    avatarUrl = avatarUrl?.takeIf { it.isNotBlank() }
)

fun Rider.toCachedSession(): CachedRiderSession = CachedRiderSession(
    id = id,
    name = name,
    phone = phone,
    isOnDuty = isOnDuty,
    dutyStartedAt = dutyStartedAt,
    cashInHand = cashInHand,
    avatarUrl = avatarUrl
)

fun CachedRiderSession.toDomain(): Rider = Rider(
    id = id,
    name = name,
    phone = phone,
    isOnDuty = isOnDuty,
    dutyStartedAt = dutyStartedAt,
    cashInHand = cashInHand,
    avatarUrl = avatarUrl
)

fun LoginDataDto.toDomain(message: String? = null): AuthSession = AuthSession(
    token = token,
    tokenType = tokenType,
    expiresAt = expiresAt,
    rider = rider.toDomain(),
    message = message
)
