package com.example.shoppiapp.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.shoppiapp.domain.formatting.OrderDateFormatter
import com.example.shoppiapp.domain.model.DeliveryMethod
import com.example.shoppiapp.domain.model.Order
import com.example.shoppiapp.domain.model.OrderItem
import com.example.shoppiapp.domain.model.OrderStatus
import com.example.shoppiapp.domain.model.OrderTimingConfig

class OrderDao(private val dbHelper: ShoppiDatabaseHelper) {

    fun createOrderFromCartTransaction(
        userId: Long,
        deliveryMethod: DeliveryMethod,
        nowMillis: Long,
        couponCode: String? = null,
        discountCents: Long = 0L
    ): Order {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val cartSnapshot = mutableListOf<CartSnapshotRow>()
            db.rawQuery(
                """
                SELECT p.id, p.name, p.price_cents, c.quantity
                FROM ${ShoppiDatabaseHelper.TABLE_CART_ITEMS} c
                INNER JOIN ${ShoppiDatabaseHelper.TABLE_PRODUCTS} p ON p.id = c.product_id
                WHERE c.user_id = ?
                ORDER BY c.rowid ASC
                """.trimIndent(),
                arrayOf(userId.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    cartSnapshot.add(
                        CartSnapshotRow(
                            productId = cursor.getString(0),
                            productName = cursor.getString(1),
                            unitPriceCents = cursor.getLong(2),
                            quantity = cursor.getInt(3)
                        )
                    )
                }
            }

            if (cartSnapshot.isEmpty()) {
                throw IllegalStateException("Tu carrito está vacío.")
            }

            val subtotalCents = cartSnapshot.sumOf { it.unitPriceCents * it.quantity.toLong() }
            val safeDiscount = discountCents.coerceIn(0L, subtotalCents)
            val totalCents = subtotalCents - safeDiscount
            val dateKey = OrderDateFormatter.formatDateKey(nowMillis)
            val nextSeq = findNextSequenceForDate(db, dateKey)
            val orderNumber = OrderDateFormatter.buildOrderNumber(dateKey, nextSeq)
            val pendingUntil = nowMillis + OrderTimingConfig.PENDING_DURATION_MS
            val activeUntil = pendingUntil + OrderTimingConfig.ACTIVE_DURATION_MS

            val orderValues = ContentValues().apply {
                put("user_id", userId)
                put("order_number", orderNumber)
                put("created_at_ms", nowMillis)
                put("delivery_method", deliveryMethod.name)
                put("status", OrderStatus.PENDING.name)
                put("total_cents", totalCents)
                put("pending_until_ms", pendingUntil)
                put("active_until_ms", activeUntil)
                if (couponCode != null && safeDiscount > 0L) {
                    put("coupon_code", couponCode)
                    put("discount_cents", safeDiscount)
                } else {
                    putNull("coupon_code")
                    put("discount_cents", 0L)
                }
            }
            val orderId = db.insertOrThrow(ShoppiDatabaseHelper.TABLE_ORDERS, null, orderValues)

            val createdItems = mutableListOf<OrderItem>()
            for (row in cartSnapshot) {
                val subtotal = row.unitPriceCents * row.quantity.toLong()
                val itemValues = ContentValues().apply {
                    put("order_id", orderId)
                    put("product_id", row.productId)
                    put("product_name", row.productName)
                    put("unit_price_cents", row.unitPriceCents)
                    put("quantity", row.quantity)
                    put("subtotal_cents", subtotal)
                }
                val itemId = db.insertOrThrow(ShoppiDatabaseHelper.TABLE_ORDER_ITEMS, null, itemValues)
                createdItems.add(
                    OrderItem(
                        id = itemId,
                        orderId = orderId,
                        productId = row.productId,
                        productName = row.productName,
                        unitPriceCents = row.unitPriceCents,
                        quantity = row.quantity,
                        subtotalCents = subtotal
                    )
                )
            }

            db.delete(
                ShoppiDatabaseHelper.TABLE_CART_ITEMS,
                "user_id = ?",
                arrayOf(userId.toString())
            )

            db.setTransactionSuccessful()
            return Order(
                id = orderId,
                orderNumber = orderNumber,
                createdAtMillis = nowMillis,
                deliveryMethod = deliveryMethod,
                status = OrderStatus.PENDING,
                totalCents = totalCents,
                pendingUntilMillis = pendingUntil,
                activeUntilMillis = activeUntil,
                items = createdItems,
                couponCode = if (safeDiscount > 0L) couponCode else null,
                discountCents = safeDiscount
            )
        } finally {
            db.endTransaction()
        }
    }

    fun refreshAndGetAllOrders(userId: Long, nowMillis: Long): List<Order> {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val orders = readOrdersInternal(db, userId)
            val updatedOrders = orders.map { order ->
                val effectiveStatus = OrderTimingConfig.computeEffectiveStatus(
                    storedStatus = order.status,
                    deliveryMethod = order.deliveryMethod,
                    pendingUntilMillis = order.pendingUntilMillis,
                    activeUntilMillis = order.activeUntilMillis,
                    nowMillis = nowMillis
                )
                if (effectiveStatus != order.status) {
                    val values = ContentValues().apply {
                        put("status", effectiveStatus.name)
                    }
                    db.update(
                        ShoppiDatabaseHelper.TABLE_ORDERS,
                        values,
                        "id = ? AND user_id = ? AND status != ?",
                        arrayOf(order.id.toString(), userId.toString(), OrderStatus.CANCELLED.name)
                    )
                    order.copy(status = effectiveStatus)
                } else {
                    order
                }
            }
            db.setTransactionSuccessful()
            return updatedOrders
        } finally {
            db.endTransaction()
        }
    }

    fun cancelOrderIfPending(userId: Long, orderId: Long, nowMillis: Long): Boolean {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("status", OrderStatus.CANCELLED.name)
            }
            val affectedRows = db.update(
                ShoppiDatabaseHelper.TABLE_ORDERS,
                values,
                "id = ? AND user_id = ? AND status = ? AND pending_until_ms > ?",
                arrayOf(orderId.toString(), userId.toString(), OrderStatus.PENDING.name, nowMillis.toString())
            )
            db.setTransactionSuccessful()
            return affectedRows == 1
        } finally {
            db.endTransaction()
        }
    }

    private fun readOrdersInternal(db: SQLiteDatabase, userId: Long): List<Order> {
        val orderRows = mutableListOf<Order>()
        db.rawQuery(
            """
            SELECT id, order_number, created_at_ms, delivery_method, status, total_cents,
                   pending_until_ms, active_until_ms, coupon_code, discount_cents
            FROM ${ShoppiDatabaseHelper.TABLE_ORDERS}
            WHERE user_id = ?
            ORDER BY created_at_ms DESC, id DESC
            """.trimIndent(),
            arrayOf(userId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val orderId = cursor.getLong(0)
                orderRows.add(
                    Order(
                        id = orderId,
                        orderNumber = cursor.getString(1),
                        createdAtMillis = cursor.getLong(2),
                        deliveryMethod = DeliveryMethod.fromStorageKey(cursor.getString(3)),
                        status = OrderStatus.fromStorageKey(cursor.getString(4)),
                        totalCents = cursor.getLong(5),
                        pendingUntilMillis = cursor.getLong(6),
                        activeUntilMillis = cursor.getLong(7),
                        items = readOrderItemsInternal(db, orderId),
                        couponCode = if (cursor.isNull(8)) null else cursor.getString(8),
                        discountCents = cursor.getLong(9)
                    )
                )
            }
        }
        return orderRows
    }

    private fun readOrderItemsInternal(db: SQLiteDatabase, orderId: Long): List<OrderItem> {
        val items = mutableListOf<OrderItem>()
        db.rawQuery(
            """
            SELECT id, order_id, product_id, product_name, unit_price_cents, quantity, subtotal_cents
            FROM ${ShoppiDatabaseHelper.TABLE_ORDER_ITEMS}
            WHERE order_id = ?
            ORDER BY id ASC
            """.trimIndent(),
            arrayOf(orderId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items.add(
                    OrderItem(
                        id = cursor.getLong(0),
                        orderId = cursor.getLong(1),
                        productId = if (cursor.isNull(2)) null else cursor.getString(2),
                        productName = cursor.getString(3),
                        unitPriceCents = cursor.getLong(4),
                        quantity = cursor.getInt(5),
                        subtotalCents = cursor.getLong(6)
                    )
                )
            }
        }
        return items
    }

    private fun findNextSequenceForDate(db: SQLiteDatabase, dateKey: String): Int {
        val prefix = "PED-$dateKey-"
        db.rawQuery(
            """
            SELECT order_number
            FROM ${ShoppiDatabaseHelper.TABLE_ORDERS}
            WHERE order_number LIKE ?
            ORDER BY order_number DESC
            LIMIT 1
            """.trimIndent(),
            arrayOf("$prefix%")
        ).use { cursor ->
            if (!cursor.moveToFirst()) return 1
            val lastNumber = cursor.getString(0)
            val suffix = lastNumber.removePrefix(prefix).toIntOrNull() ?: 0
            return suffix + 1
        }
    }

    private data class CartSnapshotRow(
        val productId: String,
        val productName: String,
        val unitPriceCents: Long,
        val quantity: Int
    )
}
