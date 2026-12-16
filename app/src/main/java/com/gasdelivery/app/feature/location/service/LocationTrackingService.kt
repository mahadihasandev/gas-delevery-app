package com.gasdelivery.app.feature.location.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.gasdelivery.app.GasDeliveryApp
import com.gasdelivery.app.MainActivity
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.feature.location.domain.LocationBufferManager
import com.gasdelivery.app.feature.location.domain.LocationFlushResult
import com.gasdelivery.app.feature.location.domain.model.LocationPoint
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground location service active only while the rider is on duty.
 * Collects FusedLocationProvider updates every ~15s, buffers points, and flushes
 * batches of up to 50 points every ~30s to POST /v1/rider/locations.
 */
class LocationTrackingService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var bufferManager: LocationBufferManager
    private lateinit var serviceScope: CoroutineScope

    private var flushLoopJob: Job? = null
    private var updatesRequested = false
    private var hasFlushedFirstPoint = false

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val locations = result.locations
            if (locations.isEmpty()) return
            serviceScope.launch {
                locations.forEach { location ->
                    bufferManager.enqueue(location.toDomainPoint())
                }
                if (!hasFlushedFirstPoint) {
                    hasFlushedFirstPoint = true
                    flushOnce()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val container = (application as GasDeliveryApp).container
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        bufferManager = container.locationBufferManager
        serviceScope = CoroutineScope(SupervisorJob() + container.dispatchers.io)
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopTrackingAndSelf()
            return START_NOT_STICKY
        }

        // Always enter foreground immediately to satisfy Android 8+/14+ startForegroundService contract.
        val notification = buildNotification()
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)

        val container = (application as GasDeliveryApp).container
        val hasToken = !container.sessionManager.currentToken().isNullOrBlank()
        if (!hasToken || !LocationPermissionHelper.hasAnyLocation(this)) {
            stopTrackingAndSelf()
            return START_NOT_STICKY
        }

        _isTracking.value = true
        startLocationUpdatesIfNeeded()
        startFlushLoopIfNeeded()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        _isTracking.value = false
        stopLocationUpdates()
        flushLoopJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdatesIfNeeded() {
        if (updatesRequested || !LocationPermissionHelper.hasAnyLocation(this)) return
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_INTERVAL_MS
        )
            .setMinUpdateIntervalMillis(MIN_LOCATION_INTERVAL_MS)
            .setMaxUpdateDelayMillis(MAX_LOCATION_DELAY_MS)
            .build()

        try {
            // Seed immediately with last known GPS location so customer & admin live maps update right away
            fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                if (lastLoc != null) {
                    serviceScope.launch {
                        bufferManager.enqueue(lastLoc.toDomainPoint())
                        if (!hasFlushedFirstPoint) {
                            hasFlushedFirstPoint = true
                            flushOnce()
                        }
                    }
                }
            }

            fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
            updatesRequested = true
        } catch (_: SecurityException) {
            stopTrackingAndSelf()
        }
    }

    private fun stopLocationUpdates() {
        if (updatesRequested) {
            fusedLocationClient.removeLocationUpdates(locationCallback)
            updatesRequested = false
        }
    }

    private fun startFlushLoopIfNeeded() {
        if (flushLoopJob?.isActive == true) return
        flushLoopJob = serviceScope.launch {
            while (isActive) {
                delay(FLUSH_INTERVAL_MS)
                if (!flushOnce()) {
                    break
                }
            }
        }
    }

    private suspend fun flushOnce(): Boolean = when (bufferManager.flush()) {
        LocationFlushResult.Unauthorized,
        LocationFlushResult.OffDutyRejected -> {
            stopTrackingAndSelf()
            false
        }
        else -> true
    }

    private fun stopTrackingAndSelf() {
        _isTracking.value = false
        stopLocationUpdates()
        flushLoopJob?.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.location_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.location_channel_description)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle(getString(R.string.location_notification_title))
            .setContentText(getString(R.string.location_notification_text))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun Location.toDomainPoint(): LocationPoint = LocationPoint(
        lat = latitude,
        lng = longitude,
        accuracy = if (hasAccuracy()) accuracy.toDouble() else null,
        speed = if (hasSpeed()) speed.toDouble() else null,
        heading = if (hasBearing()) bearing.toDouble() else null,
        recordedAt = Formatters.formatIsoTimestampNow(time)
    )

    companion object {
        private const val CHANNEL_ID = "rider_duty_location"
        private const val NOTIFICATION_ID = 4101
        private const val LOCATION_INTERVAL_MS = 10_000L
        private const val MIN_LOCATION_INTERVAL_MS = 6_000L
        private const val MAX_LOCATION_DELAY_MS = 15_000L
        private const val FLUSH_INTERVAL_MS = 15_000L
        private const val ACTION_START = "com.gasdelivery.app.action.START_LOCATION"
        private const val ACTION_STOP = "com.gasdelivery.app.action.STOP_LOCATION"

        private val _isTracking = MutableStateFlow(false)
        val isTracking: StateFlow<Boolean> = _isTracking.asStateFlow()

        fun start(context: Context) {
            if (!LocationPermissionHelper.hasAnyLocation(context)) return
            val intent = Intent(context, LocationTrackingService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            _isTracking.value = false
            context.stopService(Intent(context, LocationTrackingService::class.java))
        }
    }
}
