package com.gasdelivery.app.feature.order.notification

import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Fetches the current Firebase Cloud Messaging (FCM) device token and uploads it
 * to the Laravel backend so Customers and Riders receive real-time push alerts.
 */
object FcmTokenSyncHelper {

    suspend fun syncCurrentToken(authRepository: AuthRepository) {
        val token = fetchTokenOrNull() ?: return
        runCatching {
            authRepository.registerFcmToken(token)
        }
    }

    private suspend fun fetchTokenOrNull(): String? = runCatching {
        suspendCancellableCoroutine { continuation ->
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (continuation.isActive) {
                        continuation.resume(token?.takeIf { it.isNotBlank() })
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
        }
    }.getOrNull()
}
