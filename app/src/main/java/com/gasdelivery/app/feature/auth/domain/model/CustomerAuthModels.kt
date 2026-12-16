package com.gasdelivery.app.feature.auth.domain.model

import com.gasdelivery.app.core.storage.AppUserRole

data class CustomerProfile(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val emailVerified: Boolean,
    val address: String?,
    val area: String?,
    val landmark: String?,
    val lat: Double? = null,
    val lng: Double? = null,
    val avatarUrl: String? = null
)

data class AdminProfile(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val role: AppUserRole,
    val roleLabel: String,
    val permissions: Set<String>,
    val avatarUrl: String? = null
) {
    fun hasPermission(permission: String): Boolean = permissions.contains(permission)
}

data class UnifiedAuthSession(
    val role: AppUserRole,
    val token: String,
    val rider: Rider? = null,
    val customer: CustomerProfile? = null,
    val admin: AdminProfile? = null,
    val message: String? = null
)
