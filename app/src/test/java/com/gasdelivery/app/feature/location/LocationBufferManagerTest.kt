package com.gasdelivery.app.feature.location

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.location.domain.LocationBufferManager
import com.gasdelivery.app.feature.location.domain.LocationFlushResult
import com.gasdelivery.app.feature.location.domain.model.LocationPoint
import com.gasdelivery.app.feature.location.domain.repository.LocationRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LocationBufferManagerTest {

    private class FakeLocationRepository : LocationRepository {
        val sentBatches = mutableListOf<List<LocationPoint>>()
        var failWith: AppError? = null

        override suspend fun sendLocations(points: List<LocationPoint>): AppResult<Int> {
            failWith?.let { return AppResult.Error(it) }
            sentBatches.add(points)
            return AppResult.Success(points.size)
        }
    }

    @Test
    fun `flushes points in batches up to 50 and retains buffer on network failure`() = runTest {
        val repo = FakeLocationRepository()
        val manager = LocationBufferManager(locationRepository = repo, maxBatchSize = 50)

        repeat(120) { index ->
            manager.enqueue(LocationPoint(lat = 23.7 + index * 0.0001, lng = 90.37))
        }
        assertEquals(120, manager.pendingCount())

        repo.failWith = AppError.Network()
        val failedResult = manager.flush()
        assertEquals(LocationFlushResult.FailedRetained, failedResult)
        assertEquals(120, manager.pendingCount())
        assertEquals(0, repo.sentBatches.size)

        repo.failWith = null
        val successResult = manager.flush()
        assertEquals(LocationFlushResult.Sent(120), successResult)
        assertEquals(0, manager.pendingCount())
        assertEquals(listOf(50, 50, 20), repo.sentBatches.map { it.size })
    }
}
