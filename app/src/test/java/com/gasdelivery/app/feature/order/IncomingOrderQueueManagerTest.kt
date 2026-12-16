package com.gasdelivery.app.feature.order

import com.gasdelivery.app.feature.order.domain.IncomingOrderQueueManager
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.util.FakeTestFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IncomingOrderQueueManagerTest {

    @Test
    fun `detects new assigned orders, queues popup, minimizes into list, and reopens cleanly`() {
        val manager = IncomingOrderQueueManager()
        val order1 = FakeTestFixtures.sampleOrder(code = "GD-1001", status = OrderStatus.ASSIGNED)
        val order2 = FakeTestFixtures.sampleOrder(code = "GD-1002", status = OrderStatus.ASSIGNED)

        // First sync detects both new assigned orders and queues order1 as active popup
        val newOnFirstSync = manager.syncOrders(listOf(order1, order2))
        assertEquals(listOf("GD-1001", "GD-1002"), newOnFirstSync.map { it.code })
        assertEquals("GD-1001", manager.state.value.currentPopupOrder?.code)
        assertTrue(manager.state.value.minimizedOrders.isEmpty())

        // Re-syncing same orders does not re-notify
        val newOnSecondSync = manager.syncOrders(listOf(order1, order2))
        assertTrue(newOnSecondSync.isEmpty())

        // Minimize order1 -> moves into minimized list, popup advances to order2
        manager.minimize("GD-1001")
        assertEquals("GD-1002", manager.state.value.currentPopupOrder?.code)
        assertEquals(listOf("GD-1001"), manager.state.value.minimizedOrders.map { it.code })

        // Minimize order2 -> both in minimized list, no popup visible
        manager.minimize("GD-1002")
        assertNull(manager.state.value.currentPopupOrder)
        assertEquals(listOf("GD-1001", "GD-1002"), manager.state.value.minimizedOrders.map { it.code })

        // Reopen order1 from minimized list -> returns to popup
        manager.reopenFromMinimized("GD-1001")
        assertEquals("GD-1001", manager.state.value.currentPopupOrder?.code)
        assertEquals(listOf("GD-1002"), manager.state.value.minimizedOrders.map { it.code })
    }

    @Test
    fun `tracks active in-progress delivery for one-order-at-a-time workflow and prunes handled orders`() {
        val manager = IncomingOrderQueueManager()
        val inProgress = FakeTestFixtures.sampleOrder(code = "GD-2001", status = OrderStatus.OUT_FOR_DELIVERY)
        val incoming = FakeTestFixtures.sampleOrder(code = "GD-2002", status = OrderStatus.ASSIGNED)

        val newlyArrived = manager.syncOrders(listOf(inProgress, incoming))
        assertEquals(listOf("GD-2002"), newlyArrived.map { it.code })
        assertTrue(manager.state.value.hasActiveInProgressOrder)
        assertEquals("GD-2001", manager.state.value.activeInProgressOrder?.code)
        assertEquals("GD-2002", manager.state.value.currentPopupOrder?.code)

        // Rider minimizes incoming order while delivering GD-2001
        manager.minimize("GD-2002")
        assertNull(manager.state.value.currentPopupOrder)
        assertEquals(listOf("GD-2002"), manager.state.value.minimizedOrders.map { it.code })

        // Once GD-2001 is delivered, activeInProgressOrder becomes null so GD-2002 can be accepted
        manager.syncOrders(listOf(incoming))
        assertFalse(manager.state.value.hasActiveInProgressOrder)
        assertEquals(listOf("GD-2002"), manager.state.value.minimizedOrders.map { it.code })

        // After accepting/rejecting GD-2002, it is removed everywhere
        manager.markHandled("GD-2002")
        assertTrue(manager.state.value.minimizedOrders.isEmpty())
        assertNull(manager.state.value.currentPopupOrder)
    }
}
