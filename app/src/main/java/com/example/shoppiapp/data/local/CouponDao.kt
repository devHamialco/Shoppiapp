package com.example.shoppiapp.data.local

import com.example.shoppiapp.domain.model.Coupon

class CouponDao(private val dbHelper: ShoppiDatabaseHelper) {

    fun findByCode(rawCode: String): Coupon? {
        val normalized = rawCode.trim().uppercase()
        if (normalized.isEmpty()) return null

        val db = dbHelper.readableDatabase
        db.rawQuery(
            """
            SELECT code, discount_percent, min_purchase_cents, expires_at_ms, is_active
            FROM ${ShoppiDatabaseHelper.TABLE_COUPONS}
            WHERE UPPER(code) = ?
            LIMIT 1
            """.trimIndent(),
            arrayOf(normalized)
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return Coupon(
                code = cursor.getString(0),
                discountPercent = cursor.getInt(1),
                minPurchaseCents = cursor.getLong(2),
                expiresAtMillis = if (cursor.isNull(3)) null else cursor.getLong(3),
                isActive = cursor.getInt(4) == 1
            )
        }
    }
}
