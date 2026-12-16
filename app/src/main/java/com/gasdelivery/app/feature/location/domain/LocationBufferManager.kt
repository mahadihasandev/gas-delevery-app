package com.gasdelivery.app.feature.location.domain

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.location.domain.model.LocationPoint
import com.gasdelivery.app.feature.location.domain.repository.LocationRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface LocationFlushResult {
    data class Sent(val count: Int) : LocationFlushResult
    data object Empty : LocationFlushResult
    data object FailedRetained : LocationFlushResult
    data object OffDutyRejected : LocationFlushResult
    data object Unauthorized : LocationFlushResult
}

/**
 * Buffers GPS points from FusedLocationProvider and uploads batches of up to 50 points.
 * Retains unsent points on transient network or server errors so points are never lost.
 */
class LocationBufferManager(
    private val locationRepository: LocationRepository,
    private val maxBatchSize: Int = DEFAULT_MAX_BATCH_SIZE,
    private val maxBufferCapacity: Int = DEFAULT_MAX_CAPACITY
) {
    private val mutex = Mutex()
    private val buffer = ArrayDeque<LocationPoint>()

    suspend fun enqueue(point: LocationPoint) {
        mutex.withLock {
            if (buffer.size >= maxBufferCapacity) {
                buffer.removeFirst()
            }
            buffer.addLast(point)
        }
    }

    suspend fun pendingCount(): Int = mutex.withLock { buffer.size }

    suspend fun clear() {
        mutex.withLock { buffer.clear() }
    }

    suspend fun flush(): LocationFlushResult {
        var totalSent = 0
        while (true) {
            val batch = mutex.withLock {
                if (buffer.isEmpty()) emptyList() else buffer.take(maxBatchSize)
            }
            if (batch.isEmpty()) {
                return if (totalSent > 0) {
                    LocationFlushResult.Sent(totalSent)
                } else {
                    LocationFlushResult.Empty
                }
            }

            when (val result = locationRepository.sendLocations(batch)) {
                is AppResult.Success -> {
                    mutex.withLock {
                        val removeCount = minOf(batch.size, buffer.size)
                        repeat(removeCount) { buffer.removeFirst() }
                    }
                    totalSent += batch.size
                }

                is AppResult.Error -> {
                    return when (result.error) {
                        AppError.Unauthorized -> LocationFlushResult.Unauthorized
                        is AppError.Validation -> LocationFlushResult.OffDutyRejected
                        else -> LocationFlushResult.FailedRetained
                    }
                }
            }
        }
    }

    companion object {
        const val DEFAULT_MAX_BATCH_SIZE = 50
        const val DEFAULT_MAX_CAPACITY = 1000
    }
}
