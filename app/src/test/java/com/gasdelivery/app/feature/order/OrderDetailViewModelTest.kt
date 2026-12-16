package com.gasdelivery.app.feature.order

import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.feature.order.domain.model.DeliverOrderInput
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.PaginatedOrders
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import com.gasdelivery.app.feature.order.domain.model.PaymentStatus
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import com.gasdelivery.app.feature.order.presentation.OrderDetailEffect
import com.gasdelivery.app.feature.order.presentation.OrderDetailEvent
import com.gasdelivery.app.feature.order.presentation.OrderDetailViewModel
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeOrderRepository : OrderRepository {
        private val _updates = MutableSharedFlow<String>(extraBufferCapacity = 4)
        override val orderUpdates: SharedFlow<String> = _updates.asSharedFlow()

        var order: Order = FakeTestFixtures.sampleOrder(status = OrderStatus.ASSIGNED)
        var deliverResult: AppResult<Order>? = null
        var lastDeliverInput: DeliverOrderInput? = null
        var deliverCallCount = 0

        override suspend fun getActiveOrders(): AppResult<List<Order>> = AppResult.Success(listOf(order))

        override suspend fun getCompletedOrders(page: Int, date: String?): AppResult<PaginatedOrders> =
            AppResult.Success(PaginatedOrders(emptyList(), 1, 1, 15, 0))

        override suspend fun getOrderDetail(code: String): AppResult<Order> = AppResult.Success(order)

        override suspend fun startDelivery(code: String): AppResult<Order> {
            order = order.copy(status = OrderStatus.OUT_FOR_DELIVERY, statusLabel = "Out for delivery")
            return AppResult.Success(order)
        }

        override suspend fun rejectOrder(code: String, reason: String?): AppResult<Order> {
            order = order.copy(status = OrderStatus.PENDING, statusLabel = "Pending")
            return AppResult.Success(order)
        }

        override suspend fun deliverOrder(code: String, input: DeliverOrderInput): AppResult<Order> {
            deliverCallCount++
            lastDeliverInput = input
            deliverResult?.let { return it }
            order = order.copy(
                status = OrderStatus.DELIVERED,
                paymentMethod = input.paymentMethod,
                paymentStatus = if (input.paymentMethod == PaymentMethod.CASH) {
                    PaymentStatus.PAID
                } else {
                    PaymentStatus.PENDING_VERIFICATION
                },
                emptyCylindersReceived = input.emptyCylindersReceived
            )
            return AppResult.Success(order)
        }
    }

    @Test
    fun `start delivery transitions assigned order and opens sheet with expected defaults`() = runTest {
        val repo = FakeOrderRepository()
        val vm = OrderDetailViewModel(
            orderCode = "GD-261211-0042",
            orderRepository = repo,
            successDelayMillis = 0L
        )

        vm.onEvent(OrderDetailEvent.LoadOrder)
        assertEquals(OrderStatus.ASSIGNED, vm.uiState.value.order?.status)

        vm.onEvent(OrderDetailEvent.StartDeliveryClicked)
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, vm.uiState.value.order?.status)
        assertEquals(
            OrderDetailEffect.ShowMessage(UiText.Resource(R.string.order_start_success)),
            vm.effects.first()
        )
        assertEquals(
            OrderDetailEffect.EnsureLocationTrackingStarted,
            vm.effects.first()
        )

        vm.onEvent(OrderDetailEvent.OpenDeliverSheet)
        val sheet = vm.uiState.value.deliverSheet
        assertTrue(sheet.isVisible)
        assertEquals(PaymentMethod.CASH, sheet.paymentMethod)
        assertEquals("2950", sheet.amountInput)
        assertEquals(2, sheet.emptyCylindersReceived)
    }

    @Test
    fun `cash delivery validates positive amount and submits without bKash fields`() = runTest {
        val repo = FakeOrderRepository().apply {
            order = FakeTestFixtures.sampleOrder(status = OrderStatus.OUT_FOR_DELIVERY)
        }
        val vm = OrderDetailViewModel(
            orderCode = "GD-261211-0042",
            orderRepository = repo,
            successDelayMillis = 0L
        )

        vm.onEvent(OrderDetailEvent.LoadOrder)
        vm.onEvent(OrderDetailEvent.OpenDeliverSheet)
        vm.onEvent(OrderDetailEvent.AmountChanged("0"))
        vm.onEvent(OrderDetailEvent.ConfirmDeliveryClicked)

        assertEquals(0, repo.deliverCallCount)
        assertEquals(
            UiText.Resource(R.string.validation_amount_positive),
            vm.uiState.value.deliverSheet.amountError
        )

        vm.onEvent(OrderDetailEvent.AmountChanged("2950"))
        vm.onEvent(OrderDetailEvent.DecrementEmptyCylinders)
        vm.onEvent(OrderDetailEvent.RiderNotesChanged("Left with guard"))
        vm.onEvent(OrderDetailEvent.ConfirmDeliveryClicked)

        assertEquals(1, repo.deliverCallCount)
        assertEquals(PaymentMethod.CASH, repo.lastDeliverInput?.paymentMethod)
        assertEquals(2950.0, repo.lastDeliverInput?.amount ?: 0.0, 0.001)
        assertEquals(1, repo.lastDeliverInput?.emptyCylindersReceived)
        assertEquals("Left with guard", repo.lastDeliverInput?.riderNotes)
        assertNull(repo.lastDeliverInput?.bkashTrxId)
        assertTrue(vm.uiState.value.showDeliverySuccessOverlay)
        assertEquals(
            OrderDetailEffect.CompleteAndReturn(
                UiText.Resource(R.string.deliver_success_snackbar, "GD-261211-0042")
            ),
            vm.effects.first()
        )
    }

    @Test
    fun `bKash delivery validates uppercase TrxID, BD sender phone, and maps 422 duplicate TrxID`() {
        val repo = FakeOrderRepository().apply {
            order = FakeTestFixtures.sampleOrder(status = OrderStatus.OUT_FOR_DELIVERY)
        }
        val vm = OrderDetailViewModel(
            orderCode = "GD-261211-0042",
            orderRepository = repo,
            successDelayMillis = 0L
        )

        vm.onEvent(OrderDetailEvent.LoadOrder)
        vm.onEvent(OrderDetailEvent.OpenDeliverSheet)
        vm.onEvent(OrderDetailEvent.PaymentMethodSelected(PaymentMethod.BKASH))
        vm.onEvent(OrderDetailEvent.BkashTrxIdChanged("short"))
        vm.onEvent(OrderDetailEvent.BkashSenderChanged("1234"))
        vm.onEvent(OrderDetailEvent.ConfirmDeliveryClicked)

        assertEquals(0, repo.deliverCallCount)
        assertEquals("SHORT", vm.uiState.value.deliverSheet.bkashTrxId)
        assertEquals(
            UiText.Resource(R.string.validation_bkash_trx_invalid),
            vm.uiState.value.deliverSheet.trxIdError
        )
        assertEquals(
            UiText.Resource(R.string.validation_bd_phone_invalid),
            vm.uiState.value.deliverSheet.senderError
        )

        repo.deliverResult = AppResult.Error(
            AppError.Validation(
                message = "Duplicate TrxID",
                fieldErrors = mapOf("bkash_trx_id" to listOf("This TrxID has already been used."))
            )
        )
        vm.onEvent(OrderDetailEvent.BkashTrxIdChanged("9jk7abcd12"))
        vm.onEvent(OrderDetailEvent.BkashSenderChanged("01811000001"))
        vm.onEvent(OrderDetailEvent.ConfirmDeliveryClicked)

        assertEquals(1, repo.deliverCallCount)
        assertEquals("9JK7ABCD12", repo.lastDeliverInput?.bkashTrxId)
        assertEquals("01811000001", repo.lastDeliverInput?.bkashSender)
        assertFalse(vm.uiState.value.deliverSheet.isSubmitting)
        assertEquals(
            UiText.Dynamic("This TrxID has already been used."),
            vm.uiState.value.deliverSheet.trxIdError
        )
    }
}
