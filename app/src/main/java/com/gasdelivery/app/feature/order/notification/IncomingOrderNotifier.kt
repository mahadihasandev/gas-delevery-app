package com.gasdelivery.app.feature.order.notification

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.gasdelivery.app.MainActivity
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.feature.location.service.LocationPermissionHelper
import com.gasdelivery.app.feature.order.domain.model.Order

/**
 * Posts high-priority heads-up Android notifications whenever a new delivery order
 * is assigned to the signed-in rider.
 */
object IncomingOrderNotifier {

    const val CHANNEL_ID = "gas_delivery_incoming_orders"
    const val ORDER_UPDATES_CHANNEL_ID = "gas_delivery_order_updates"
    private const val CHANNEL_NAME = "নতুন ডেলিভারি অর্ডার (Incoming Orders)"
    private const val CHANNEL_DESCRIPTION = "Alerts delivery riders when a new LPG order is assigned"
    private const val ORDER_UPDATES_NAME = "অর্ডার আপডেট (Order Updates)"
    private const val ORDER_UPDATES_DESCRIPTION = "Live status alerts for your gas cylinder orders"

    fun ensureAllChannels(context: Context) {
        ensureChannel(context)
        ensureOrderUpdatesChannel(context)
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 260, 140, 260)
            setSound(soundUri, audioAttributes)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    private fun ensureOrderUpdatesChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(ORDER_UPDATES_CHANNEL_ID) != null) return

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            ORDER_UPDATES_CHANNEL_ID,
            ORDER_UPDATES_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = ORDER_UPDATES_DESCRIPTION
            enableVibration(true)
            setSound(soundUri, audioAttributes)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun notifyNewOrder(context: Context, order: Order) {
        if (!LocationPermissionHelper.hasNotificationPermission(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ORDER_CODE, order.code)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            order.code.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val areaPrefix = order.delivery.area.takeIf { it.isNotBlank() }?.let { "$it • " }.orEmpty()
        val totalText = Formatters.formatCurrency(order.totals.total)
        val summary = order.items
            .joinToString(", ") { "${it.quantity}× ${it.name}" }
            .ifBlank { "LPG Cylinder Delivery" }
        val bigBody = buildString {
            append("${order.customer.name} (${order.delivery.area.ifBlank { order.delivery.address }})\n")
            append("$summary • $totalText\n")
            append("Tap to Accept, Reject, or Minimize")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("New Delivery Order • ${order.code}")
            .setContentText("$areaPrefix${order.customer.name} • $totalText")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(
                NOTIFICATION_ID_BASE + (order.code.hashCode() and 0x0FFF),
                notification
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun notifyRemotePush(
        context: Context,
        title: String,
        body: String,
        orderCode: String? = null,
        isRiderAlert: Boolean = false
    ) {
        if (!LocationPermissionHelper.hasNotificationPermission(context)) return
        ensureAllChannels(context)

        val channelId = if (isRiderAlert) CHANNEL_ID else ORDER_UPDATES_CHANNEL_ID
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!orderCode.isNullOrBlank()) {
                putExtra(EXTRA_ORDER_CODE, orderCode)
            }
        }
        val requestCode = (orderCode ?: title).hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(
                NOTIFICATION_ID_BASE + (requestCode and 0x0FFF),
                notification
            )
        }
    }

    private const val NOTIFICATION_ID_BASE = 2100
    const val EXTRA_ORDER_CODE = "extra_incoming_order_code"
}
