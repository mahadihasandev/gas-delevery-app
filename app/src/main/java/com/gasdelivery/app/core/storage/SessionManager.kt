package com.gasdelivery.app.core.storage

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class AppUserRole(val apiValue: String) {
    CUSTOMER("customer"),
    RIDER("rider"),
    ADMIN("admin"),
    MANAGER("manager");

    val isDashboardStaff: Boolean
        get() = this == ADMIN || this == MANAGER

    companion object {
        fun fromApi(value: String?): AppUserRole =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: CUSTOMER
    }
}

sealed interface SessionState {
    data object Loading : SessionState
    data object Unauthenticated : SessionState
    data object CustomerAuthenticated : SessionState
    data object RiderAuthenticated : SessionState
    data object AdminAuthenticated : SessionState
}

sealed interface AuthSessionEvent {
    data object SessionExpired : AuthSessionEvent
}

data class CachedRiderSession(
    val id: Long,
    val name: String,
    val phone: String,
    val isOnDuty: Boolean,
    val dutyStartedAt: String?,
    val cashInHand: Double,
    val avatarUrl: String? = null
)

data class CachedCustomerSession(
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

data class CachedAdminSession(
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

/**
 * Manages the authenticated session for both Customers and Delivery Riders.
 * Keeps an in-memory token snapshot so OkHttp's AuthInterceptor reads it synchronously.
 */
class SessionManager(
    private val preferencesStore: KeyValueStore
) {
    private val sessionMutex = Mutex()
    private val cachedToken = MutableStateFlow<String?>(null)

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _activeRole = MutableStateFlow<AppUserRole?>(null)
    val activeRole: StateFlow<AppUserRole?> = _activeRole.asStateFlow()

    private val _cachedRider = MutableStateFlow<CachedRiderSession?>(null)
    val cachedRider: StateFlow<CachedRiderSession?> = _cachedRider.asStateFlow()

    private val _cachedCustomer = MutableStateFlow<CachedCustomerSession?>(null)
    val cachedCustomer: StateFlow<CachedCustomerSession?> = _cachedCustomer.asStateFlow()

    private val _cachedAdmin = MutableStateFlow<CachedAdminSession?>(null)
    val cachedAdmin: StateFlow<CachedAdminSession?> = _cachedAdmin.asStateFlow()

    private val _authEvents = MutableSharedFlow<AuthSessionEvent>(extraBufferCapacity = 1)
    val authEvents: SharedFlow<AuthSessionEvent> = _authEvents.asSharedFlow()

    val authToken: Flow<String?> = preferencesStore.observe(KEY_AUTH_TOKEN)
    val isLoggedIn: Flow<Boolean> = authToken.map { !it.isNullOrBlank() }

    suspend fun hydrate() {
        sessionMutex.withLock {
            val token = preferencesStore.get(KEY_AUTH_TOKEN)
            cachedToken.value = token
            if (token.isNullOrBlank()) {
                _activeRole.value = null
                _cachedRider.value = null
                _cachedCustomer.value = null
                _cachedAdmin.value = null
                _sessionState.value = SessionState.Unauthenticated
                return
            }

            val savedRole = preferencesStore.get(KEY_USER_ROLE)
            val role = when {
                savedRole != null -> AppUserRole.fromApi(savedRole)
                preferencesStore.get(KEY_RIDER_ID) != null -> AppUserRole.RIDER
                else -> AppUserRole.CUSTOMER
            }
            _activeRole.value = role

            when {
                role.isDashboardStaff -> {
                    val adminId = preferencesStore.get(KEY_ADMIN_ID)
                    val adminName = preferencesStore.get(KEY_ADMIN_NAME)
                    val adminEmail = preferencesStore.get(KEY_ADMIN_EMAIL)
                    if (adminId != null && adminName != null && adminEmail != null) {
                        val rawPerms = preferencesStore.get(KEY_ADMIN_PERMISSIONS).orEmpty()
                        _cachedAdmin.value = CachedAdminSession(
                            id = adminId,
                            name = adminName,
                            email = adminEmail,
                            phone = preferencesStore.get(KEY_ADMIN_PHONE),
                            role = role,
                            roleLabel = preferencesStore.get(KEY_ADMIN_ROLE_LABEL)
                                ?: if (role == AppUserRole.ADMIN) "Admin" else "Manager",
                            permissions = rawPerms.split(',').filter { it.isNotBlank() }.toSet(),
                            avatarUrl = preferencesStore.get(KEY_ADMIN_AVATAR_URL)
                        )
                    }
                    _cachedRider.value = null
                    _cachedCustomer.value = null
                    _sessionState.value = SessionState.AdminAuthenticated
                }

                role == AppUserRole.RIDER -> {
                    val riderId = preferencesStore.get(KEY_RIDER_ID)
                    val riderName = preferencesStore.get(KEY_RIDER_NAME)
                    val riderPhone = preferencesStore.get(KEY_RIDER_PHONE)
                    if (riderId != null && riderName != null && riderPhone != null) {
                        _cachedRider.value = CachedRiderSession(
                            id = riderId,
                            name = riderName,
                            phone = riderPhone,
                            isOnDuty = preferencesStore.get(KEY_RIDER_ON_DUTY) ?: false,
                            dutyStartedAt = preferencesStore.get(KEY_RIDER_DUTY_STARTED_AT),
                            cashInHand = preferencesStore.get(KEY_RIDER_CASH_IN_HAND) ?: 0.0,
                            avatarUrl = preferencesStore.get(KEY_RIDER_AVATAR_URL)
                        )
                    }
                    _cachedCustomer.value = null
                    _cachedAdmin.value = null
                    _sessionState.value = SessionState.RiderAuthenticated
                }

                else -> {
                    val customerId = preferencesStore.get(KEY_CUSTOMER_ID)
                    val customerName = preferencesStore.get(KEY_CUSTOMER_NAME)
                    val customerEmail = preferencesStore.get(KEY_CUSTOMER_EMAIL)
                    if (customerId != null && customerName != null && customerEmail != null) {
                        _cachedCustomer.value = CachedCustomerSession(
                            id = customerId,
                            name = customerName,
                            email = customerEmail,
                            phone = preferencesStore.get(KEY_CUSTOMER_PHONE),
                            emailVerified = preferencesStore.get(KEY_CUSTOMER_VERIFIED) ?: false,
                            address = preferencesStore.get(KEY_CUSTOMER_ADDRESS),
                            area = preferencesStore.get(KEY_CUSTOMER_AREA),
                            landmark = preferencesStore.get(KEY_CUSTOMER_LANDMARK),
                            avatarUrl = preferencesStore.get(KEY_CUSTOMER_AVATAR_URL)
                        )
                    }
                    _cachedRider.value = null
                    _cachedAdmin.value = null
                    _sessionState.value = SessionState.CustomerAuthenticated
                }
            }
        }
    }

    fun currentToken(): String? = cachedToken.value

    suspend fun saveSession(token: String, rider: CachedRiderSession) {
        sessionMutex.withLock {
            cachedToken.value = token
            _activeRole.value = AppUserRole.RIDER
            _cachedRider.value = rider
            _cachedCustomer.value = null
            _cachedAdmin.value = null
            _sessionState.value = SessionState.RiderAuthenticated
            preferencesStore.set(KEY_AUTH_TOKEN, token)
            preferencesStore.set(KEY_USER_ROLE, AppUserRole.RIDER.apiValue)
            persistRider(rider)
        }
    }

    suspend fun saveCustomerSession(token: String, customer: CachedCustomerSession) {
        sessionMutex.withLock {
            cachedToken.value = token
            _activeRole.value = AppUserRole.CUSTOMER
            _cachedCustomer.value = customer
            _cachedRider.value = null
            _cachedAdmin.value = null
            _sessionState.value = SessionState.CustomerAuthenticated
            preferencesStore.set(KEY_AUTH_TOKEN, token)
            preferencesStore.set(KEY_USER_ROLE, AppUserRole.CUSTOMER.apiValue)
            persistCustomer(customer)
        }
    }

    suspend fun saveAdminSession(token: String, admin: CachedAdminSession) {
        sessionMutex.withLock {
            cachedToken.value = token
            _activeRole.value = admin.role
            _cachedAdmin.value = admin
            _cachedRider.value = null
            _cachedCustomer.value = null
            _sessionState.value = SessionState.AdminAuthenticated
            preferencesStore.set(KEY_AUTH_TOKEN, token)
            preferencesStore.set(KEY_USER_ROLE, admin.role.apiValue)
            persistAdmin(admin)
        }
    }

    suspend fun updateRider(rider: CachedRiderSession) {
        sessionMutex.withLock {
            _cachedRider.value = rider
            persistRider(rider)
        }
    }

    suspend fun updateCustomer(customer: CachedCustomerSession) {
        sessionMutex.withLock {
            _cachedCustomer.value = customer
            persistCustomer(customer)
        }
    }

    suspend fun updateAdmin(admin: CachedAdminSession) {
        sessionMutex.withLock {
            _activeRole.value = admin.role
            _cachedAdmin.value = admin
            preferencesStore.set(KEY_USER_ROLE, admin.role.apiValue)
            persistAdmin(admin)
        }
    }

    suspend fun saveToken(token: String) {
        sessionMutex.withLock {
            cachedToken.value = token
            _sessionState.value = if (token.isNotBlank()) {
                when {
                    _activeRole.value?.isDashboardStaff == true -> SessionState.AdminAuthenticated
                    _activeRole.value == AppUserRole.RIDER -> SessionState.RiderAuthenticated
                    else -> SessionState.CustomerAuthenticated
                }
            } else {
                SessionState.Unauthenticated
            }
            preferencesStore.set(KEY_AUTH_TOKEN, token)
        }
    }

    suspend fun clearSession() {
        sessionMutex.withLock {
            clearInternal()
        }
    }

    suspend fun handleUnauthorized() {
        val shouldEmit = sessionMutex.withLock {
            val hadToken = !cachedToken.value.isNullOrBlank()
            clearInternal()
            hadToken
        }
        if (shouldEmit) {
            _authEvents.tryEmit(AuthSessionEvent.SessionExpired)
        }
    }

    private suspend fun persistRider(rider: CachedRiderSession) {
        preferencesStore.set(KEY_RIDER_ID, rider.id)
        preferencesStore.set(KEY_RIDER_NAME, rider.name)
        preferencesStore.set(KEY_RIDER_PHONE, rider.phone)
        preferencesStore.set(KEY_RIDER_ON_DUTY, rider.isOnDuty)
        if (rider.dutyStartedAt != null) {
            preferencesStore.set(KEY_RIDER_DUTY_STARTED_AT, rider.dutyStartedAt)
        } else {
            preferencesStore.remove(KEY_RIDER_DUTY_STARTED_AT)
        }
        preferencesStore.set(KEY_RIDER_CASH_IN_HAND, rider.cashInHand)
        setOrRemove(KEY_RIDER_AVATAR_URL, rider.avatarUrl)
    }

    private suspend fun persistCustomer(customer: CachedCustomerSession) {
        preferencesStore.set(KEY_CUSTOMER_ID, customer.id)
        preferencesStore.set(KEY_CUSTOMER_NAME, customer.name)
        preferencesStore.set(KEY_CUSTOMER_EMAIL, customer.email)
        preferencesStore.set(KEY_CUSTOMER_VERIFIED, customer.emailVerified)
        setOrRemove(KEY_CUSTOMER_PHONE, customer.phone)
        setOrRemove(KEY_CUSTOMER_ADDRESS, customer.address)
        setOrRemove(KEY_CUSTOMER_AREA, customer.area)
        setOrRemove(KEY_CUSTOMER_LANDMARK, customer.landmark)
        setOrRemove(KEY_CUSTOMER_AVATAR_URL, customer.avatarUrl)
    }

    private suspend fun persistAdmin(admin: CachedAdminSession) {
        preferencesStore.set(KEY_ADMIN_ID, admin.id)
        preferencesStore.set(KEY_ADMIN_NAME, admin.name)
        preferencesStore.set(KEY_ADMIN_EMAIL, admin.email)
        setOrRemove(KEY_ADMIN_PHONE, admin.phone)
        preferencesStore.set(KEY_ADMIN_ROLE_LABEL, admin.roleLabel)
        preferencesStore.set(KEY_ADMIN_PERMISSIONS, admin.permissions.joinToString(","))
        setOrRemove(KEY_ADMIN_AVATAR_URL, admin.avatarUrl)
    }

    private suspend fun setOrRemove(key: androidx.datastore.preferences.core.Preferences.Key<String>, value: String?) {
        if (!value.isNullOrBlank()) {
            preferencesStore.set(key, value)
        } else {
            preferencesStore.remove(key)
        }
    }

    private suspend fun clearInternal() {
        cachedToken.value = null
        _activeRole.value = null
        _cachedRider.value = null
        _cachedCustomer.value = null
        _cachedAdmin.value = null
        _sessionState.value = SessionState.Unauthenticated
        preferencesStore.remove(KEY_AUTH_TOKEN)
        preferencesStore.remove(KEY_USER_ROLE)
        preferencesStore.remove(KEY_RIDER_ID)
        preferencesStore.remove(KEY_RIDER_NAME)
        preferencesStore.remove(KEY_RIDER_PHONE)
        preferencesStore.remove(KEY_RIDER_ON_DUTY)
        preferencesStore.remove(KEY_RIDER_DUTY_STARTED_AT)
        preferencesStore.remove(KEY_RIDER_CASH_IN_HAND)
        preferencesStore.remove(KEY_RIDER_AVATAR_URL)
        preferencesStore.remove(KEY_CUSTOMER_ID)
        preferencesStore.remove(KEY_CUSTOMER_NAME)
        preferencesStore.remove(KEY_CUSTOMER_EMAIL)
        preferencesStore.remove(KEY_CUSTOMER_PHONE)
        preferencesStore.remove(KEY_CUSTOMER_VERIFIED)
        preferencesStore.remove(KEY_CUSTOMER_ADDRESS)
        preferencesStore.remove(KEY_CUSTOMER_AREA)
        preferencesStore.remove(KEY_CUSTOMER_LANDMARK)
        preferencesStore.remove(KEY_CUSTOMER_AVATAR_URL)
        preferencesStore.remove(KEY_ADMIN_ID)
        preferencesStore.remove(KEY_ADMIN_NAME)
        preferencesStore.remove(KEY_ADMIN_EMAIL)
        preferencesStore.remove(KEY_ADMIN_PHONE)
        preferencesStore.remove(KEY_ADMIN_ROLE_LABEL)
        preferencesStore.remove(KEY_ADMIN_PERMISSIONS)
        preferencesStore.remove(KEY_ADMIN_AVATAR_URL)
    }

    private companion object {
        val KEY_AUTH_TOKEN = stringPreferencesKey("auth_token")
        val KEY_USER_ROLE = stringPreferencesKey("user_role")
        val KEY_RIDER_ID = longPreferencesKey("rider_id")
        val KEY_RIDER_NAME = stringPreferencesKey("rider_name")
        val KEY_RIDER_PHONE = stringPreferencesKey("rider_phone")
        val KEY_RIDER_ON_DUTY = booleanPreferencesKey("rider_on_duty")
        val KEY_RIDER_DUTY_STARTED_AT = stringPreferencesKey("rider_duty_started_at")
        val KEY_RIDER_CASH_IN_HAND = doublePreferencesKey("rider_cash_in_hand")
        val KEY_RIDER_AVATAR_URL = stringPreferencesKey("rider_avatar_url")
        val KEY_CUSTOMER_ID = longPreferencesKey("customer_id")
        val KEY_CUSTOMER_NAME = stringPreferencesKey("customer_name")
        val KEY_CUSTOMER_EMAIL = stringPreferencesKey("customer_email")
        val KEY_CUSTOMER_PHONE = stringPreferencesKey("customer_phone")
        val KEY_CUSTOMER_VERIFIED = booleanPreferencesKey("customer_verified")
        val KEY_CUSTOMER_ADDRESS = stringPreferencesKey("customer_address")
        val KEY_CUSTOMER_AREA = stringPreferencesKey("customer_area")
        val KEY_CUSTOMER_LANDMARK = stringPreferencesKey("customer_landmark")
        val KEY_CUSTOMER_AVATAR_URL = stringPreferencesKey("customer_avatar_url")
        val KEY_ADMIN_ID = longPreferencesKey("admin_id")
        val KEY_ADMIN_NAME = stringPreferencesKey("admin_name")
        val KEY_ADMIN_EMAIL = stringPreferencesKey("admin_email")
        val KEY_ADMIN_PHONE = stringPreferencesKey("admin_phone")
        val KEY_ADMIN_ROLE_LABEL = stringPreferencesKey("admin_role_label")
        val KEY_ADMIN_PERMISSIONS = stringPreferencesKey("admin_permissions")
        val KEY_ADMIN_AVATAR_URL = stringPreferencesKey("admin_avatar_url")
    }
}
