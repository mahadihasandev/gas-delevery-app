package com.gasdelivery.app.feature.home

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.auth.domain.model.Rider
import com.gasdelivery.app.feature.home.domain.model.TodaySummary
import com.gasdelivery.app.feature.home.domain.repository.HomeRepository
import com.gasdelivery.app.feature.home.presentation.DayPeriod
import com.gasdelivery.app.feature.home.presentation.HomeEffect
import com.gasdelivery.app.feature.home.presentation.HomeEvent
import com.gasdelivery.app.feature.home.presentation.HomeViewModel
import com.gasdelivery.app.feature.order.domain.model.DeliverOrderInput
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.PaginatedOrders
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import com.gasdelivery.app.util.FakeKeyValueStore
import com.gasdelivery.app.util.FakeTestFixtures
import com.gasdelivery.app.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeHomeRepository : HomeRepository {
        var rider: Rider = FakeTestFixtures.sampleRider(isOnDuty = false)
        var summary: TodaySummary = FakeTestFixtures.sampleSummary()
        var startDutyCalls = 0
        var endDutyCalls = 0

        override suspend fun getRiderProfile(): AppResult<Rider> = AppResult.Success(rider)
        override suspend fun getTodaySummary(): AppResult<TodaySummary> = AppResult.Success(summary)

        override suspend fun startDuty(): AppResult<Rider> {
            startDutyCalls++
            rider = rider.copy(isOnDuty = true, dutyStartedAt = "2026-12-11T09:00:00+06:00")
            return AppResult.Success(rider)
        }

        override suspend fun endDuty(): AppResult<Rider> {
            endDutyCalls++
            rider = rider.copy(isOnDuty = false, dutyStartedAt = null)
            return AppResult.Success(rider)
        }
    }

    private class FakeOrderRepository : OrderRepository {
        private val _updates = MutableSharedFlow<String>(extraBufferCapacity = 4)
        override val orderUpdates: SharedFlow<String> = _updates.asSharedFlow()

        var activeOrders: List<Order> = listOf(FakeTestFixtures.sampleOrder())

        override suspend fun getActiveOrders(): AppResult<List<Order>> =
            AppResult.Success(activeOrders)

        override suspend fun getCompletedOrders(page: Int, date: String?): AppResult<PaginatedOrders> =
            AppResult.Success(PaginatedOrders(emptyList(), 1, 1, 15, 0))

        override suspend fun getOrderDetail(code: String): AppResult<Order> =
            AppResult.Success(activeOrders.first())

        override suspend fun startDelivery(code: String): AppResult<Order> =
            AppResult.Success(activeOrders.first())

        override suspend fun rejectOrder(code: String, reason: String?): AppResult<Order> =
            AppResult.Success(activeOrders.first())

        override suspend fun deliverOrder(code: String, input: DeliverOrderInput): AppResult<Order> =
            AppResult.Success(activeOrders.first())
    }

    @Test
    fun `loads dashboard and toggles duty on and off updating rider and location sync effect`() = runTest {
        val homeRepo = FakeHomeRepository()
        val orderRepo = FakeOrderRepository()
        val sessionManager = SessionManager(FakeKeyValueStore())
        val vm = HomeViewModel(
            homeRepository = homeRepo,
            orderRepository = orderRepo,
            sessionManager = sessionManager,
            currentHourProvider = { 9 }
        )

        vm.onEvent(HomeEvent.LoadInitial)

        val loaded = vm.uiState.value
        assertFalse(loaded.isLoading)
        assertEquals(DayPeriod.MORNING, loaded.dayPeriod)
        assertEquals("Rahim", loaded.rider?.name)
        assertEquals(6, loaded.summary?.deliveries)
        assertEquals(1, loaded.activeOrders.size)
        assertEquals(HomeEffect.SyncLocationTracking(false), vm.effects.first())

        vm.onEvent(HomeEvent.StartDutyConfirmed)
        assertEquals(1, homeRepo.startDutyCalls)
        assertTrue(vm.uiState.value.rider?.isOnDuty == true)
        assertEquals(HomeEffect.SyncLocationTracking(true), vm.effects.first())

        vm.onEvent(HomeEvent.EndDutyClicked)
        assertEquals(1, homeRepo.endDutyCalls)
        assertFalse(vm.uiState.value.rider?.isOnDuty == true)
        assertEquals(HomeEffect.SyncLocationTracking(false), vm.effects.first())
    }
}
