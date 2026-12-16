package com.gasdelivery.app.feature.auth.domain.model

data class Rider(
    val id: Long,
    val name: String,
    val phone: String,
    val isOnDuty: Boolean,
    val dutyStartedAt: String?,
    val cashInHand: Double,
    val avatarUrl: String? = null
)

data class AuthSession(
    val token: String,
    val tokenType: String,
    val expiresAt: String?,
    val rider: Rider,
    val message: String?
)
