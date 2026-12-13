package com.kuliner.msme.admin.domain

import com.kuliner.msme.admin.data.model.CreateOrderPayload
import com.kuliner.msme.admin.data.model.Order
import com.kuliner.msme.admin.data.model.OrderItemPayload

data class CartLine(
    val productId: String,
    val unitPrice: Int,
    val quantity: Int,
    val notes: String? = null
)

data class CashierTotals(
    val itemCount: Int,
    val subtotal: Int
)

/**
 * Pure JVM domain calculations and workflow guards for the Android POS client.
 */
object CashierCalculator {
    fun summarizeCart(lines: List<CartLine>): CashierTotals {
        val validLines = lines.filter { it.quantity > 0 && it.unitPrice >= 0 }
        val itemCount = validLines.sumOf { it.quantity }
        val subtotal = validLines.sumOf { it.unitPrice * it.quantity }
        return CashierTotals(itemCount = itemCount, subtotal = subtotal)
    }

    /**
     * Returns cash change due (0 or positive), or null when cash received is insufficient.
     */
    fun calculateCashChange(total: Int, cashReceived: Int): Int? {
        if (total < 0 || cashReceived < total) return null
        return cashReceived - total
    }

    fun buildCashierOrderPayload(
        lines: List<CartLine>,
        orderType: String,
        tableId: String?,
        customerName: String?,
        paymentMethod: String,
        markPaidImmediately: Boolean
    ): CreateOrderPayload {
        val items = lines
            .filter { it.quantity > 0 }
            .map { line ->
                OrderItemPayload(
                    productId = line.productId,
                    quantity = line.quantity,
                    notes = line.notes?.trim()?.takeIf { it.isNotEmpty() }
                )
            }
        require(items.isNotEmpty()) { "Order must contain at least one item" }
        if (orderType == "DINE_IN") {
            require(!tableId.isNullOrBlank()) { "Dine-in order requires a selected table" }
        }

        return CreateOrderPayload(
            customerName = customerName?.trim()?.takeIf { it.isNotEmpty() },
            orderType = orderType,
            tableId = if (orderType == "DINE_IN") tableId else null,
            paymentMethod = paymentMethod,
            items = items,
            paymentStatus = if (markPaidImmediately) "PAID" else null
        )
    }
}

object OrderWorkflowPolicy {
    private val KITCHEN_TRANSITIONS = mapOf(
        "MENUNGGU_DIPROSES" to "DIPROSES",
        "DIPROSES" to "SIAP_DISAJIKAN",
        "SIAP_DISAJIKAN" to "SELESAI"
    )

    fun nextKitchenStatus(order: Order): String? {
        if (order.paymentStatus != "PAID") return null
        return KITCHEN_TRANSITIONS[order.orderStatus]
    }

    fun canCancel(order: Order): Boolean =
        order.paymentStatus == "PENDING" && order.orderStatus != "DIBATALKAN"

    fun isActiveKitchenTicket(order: Order): Boolean =
        order.orderStatus in setOf(
            "MENUNGGU_PEMBAYARAN",
            "MENUNGGU_DIPROSES",
            "DIPROSES",
            "SIAP_DISAJIKAN"
        )
}
