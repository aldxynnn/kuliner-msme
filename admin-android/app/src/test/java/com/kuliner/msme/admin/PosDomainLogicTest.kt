package com.kuliner.msme.admin

import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.domain.CartLine
import com.kuliner.msme.admin.domain.CashierCalculator
import com.kuliner.msme.admin.domain.OrderWorkflowPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PosDomainLogicTest {

    private fun sampleOrder(
        paymentStatus: String = "PAID",
        orderStatus: String = "MENUNGGU_DIPROSES"
    ) = Order(
        id = "ord-1",
        orderNumber = "ORD-20261206-1001",
        customerName = "Sari",
        orderType = "DINE_IN",
        tableId = "tbl-1",
        table = null,
        paymentMethod = "CASH",
        paymentStatus = paymentStatus,
        orderStatus = orderStatus,
        subtotal = 48000,
        total = 48000,
        notes = null,
        createdAt = "2026-12-06T08:00:00Z"
    )

    @Test
    fun `summarizeCart calculates item count and subtotal ignoring zero-quantity lines`() {
        val totals = CashierCalculator.summarizeCart(
            listOf(
                CartLine("p1", unitPrice = 24000, quantity = 2),
                CartLine("p2", unitPrice = 6000, quantity = 3),
                CartLine("p3", unitPrice = 10000, quantity = 0)
            )
        )

        assertEquals(5, totals.itemCount)
        assertEquals(66000, totals.subtotal)
    }

    @Test
    fun `calculateCashChange returns exact change or null when underpaid`() {
        assertEquals(2000, CashierCalculator.calculateCashChange(total = 48000, cashReceived = 50000))
        assertEquals(0, CashierCalculator.calculateCashChange(total = 48000, cashReceived = 48000))
        assertNull(CashierCalculator.calculateCashChange(total = 48000, cashReceived = 40000))
    }

    @Test
    fun `buildCashierOrderPayload trims notes, strips tableId on take-away, and sets PAID flag`() {
        val payload = CashierCalculator.buildCashierOrderPayload(
            lines = listOf(CartLine("p1", 24000, 2, "  Sambal dipisah  ")),
            orderType = "TAKE_AWAY",
            tableId = "tbl-ignored",
            customerName = "  Dina ",
            paymentMethod = "QRIS",
            markPaidImmediately = true
        )

        assertEquals("Dina", payload.customerName)
        assertNull(payload.tableId)
        assertEquals("PAID", payload.paymentStatus)
        assertEquals(1, payload.items.size)
        assertEquals("Sambal dipisah", payload.items[0].notes)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `buildCashierOrderPayload rejects dine-in orders without a table`() {
        CashierCalculator.buildCashierOrderPayload(
            lines = listOf(CartLine("p1", 24000, 1)),
            orderType = "DINE_IN",
            tableId = null,
            customerName = null,
            paymentMethod = "CASH",
            markPaidImmediately = true
        )
    }

    @Test
    fun `nextKitchenStatus progresses paid tickets and blocks unpaid tickets`() {
        assertNull(
            OrderWorkflowPolicy.nextKitchenStatus(
                sampleOrder(paymentStatus = "PENDING", orderStatus = "MENUNGGU_PEMBAYARAN")
            )
        )
        assertEquals("DIPROSES", OrderWorkflowPolicy.nextKitchenStatus(sampleOrder(orderStatus = "MENUNGGU_DIPROSES")))
        assertEquals("SIAP_DISAJIKAN", OrderWorkflowPolicy.nextKitchenStatus(sampleOrder(orderStatus = "DIPROSES")))
        assertEquals("SELESAI", OrderWorkflowPolicy.nextKitchenStatus(sampleOrder(orderStatus = "SIAP_DISAJIKAN")))
        assertNull(OrderWorkflowPolicy.nextKitchenStatus(sampleOrder(orderStatus = "SELESAI")))
    }

    @Test
    fun `canCancel permits pending orders and forbids paid or already cancelled orders`() {
        assertTrue(OrderWorkflowPolicy.canCancel(sampleOrder(paymentStatus = "PENDING", orderStatus = "MENUNGGU_PEMBAYARAN")))
        assertFalse(OrderWorkflowPolicy.canCancel(sampleOrder(paymentStatus = "PAID", orderStatus = "DIPROSES")))
        assertFalse(OrderWorkflowPolicy.canCancel(sampleOrder(paymentStatus = "CANCELLED", orderStatus = "DIBATALKAN")))
        assertTrue(OrderWorkflowPolicy.isActiveKitchenTicket(sampleOrder(orderStatus = "DIPROSES")))
        assertFalse(OrderWorkflowPolicy.isActiveKitchenTicket(sampleOrder(orderStatus = "SELESAI")))
    }
}
