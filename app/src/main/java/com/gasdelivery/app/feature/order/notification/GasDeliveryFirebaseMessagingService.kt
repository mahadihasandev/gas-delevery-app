package com.gasdelivery.app.feature.order.notification

import com.gasdelivery.app.GasDeliveryApp
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receives real-time Firebase Cloud Messaging (FCM) push notifications for both
 * Delivery Riders (new order assignment) and Customers (order status updates),
 * and keeps the server's FCM token in sync whenever Firebase rotates it.
 */
class GasDeliveryFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val app = application as? GasDeliveryApp ?: return
        val container = app.container
        serviceScope.launch {
            if (container.sessionManager.currentToken() != null) {
                runCatching {
                    container.authRepository.registerFcmToken(token)
                }
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val data = message.data
        val title = message.notification?.title
            ?: data["title"]
            ?: "Gas Delivery"
        val body = message.notification?.body
            ?: data["body"]
            ?: return

        val type = data["type"].orEmpty()
        val orderCode = data["order_code"]
        val isRiderAlert = type == "rider_order_assigned"

        IncomingOrderNotifier.notifyRemotePush(
            context = applicationContext,
            title = title,
            body = body,
            orderCode = orderCode,
            isRiderAlert = isRiderAlert
        )

        val app = application as? GasDeliveryApp ?: return
        val container = app.container
        container.toastManager.info("$title — $body")

        if (isRiderAlert) {
            serviceScope.launch {
                runCatching { container.orderRepository.getActiveOrders() }
            }
        }
    }
}
