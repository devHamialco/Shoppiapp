package com.example.shoppiapp.data.local

import android.content.ContentValues
import com.example.shoppiapp.domain.model.CartLine
import com.example.shoppiapp.domain.model.Product
import com.example.shoppiapp.domain.model.ProductCategory

class CartDao(private val dbHelper: ShoppiDatabaseHelper) {

    fun getCartLines(userId: Long): List<CartLine> {
        val db = dbHelper.readableDatabase
        val lines = mutableListOf<CartLine>()
        db.rawQuery(
            """
            SELECT p.id, p.name, p.category, p.price_cents, p.image_asset_path, c.quantity
            FROM ${ShoppiDatabaseHelper.TABLE_CART_ITEMS} c
            INNER JOIN ${ShoppiDatabaseHelper.TABLE_PRODUCTS} p ON p.id = c.product_id
            WHERE c.user_id = ?
            ORDER BY c.rowid ASC
            """.trimIndent(),
            arrayOf(userId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val product = Product(
                    id = cursor.getString(0),
                    name = cursor.getString(1),
                    category = ProductCategory.fromStorageKey(cursor.getString(2)),
                    priceCents = cursor.getLong(3),
                    imageAssetPath = cursor.getString(4)
                )
                lines.add(CartLine(product = product, quantity = cursor.getInt(5)))
            }
        }
        return lines
    }

    fun addOrIncrement(userId: Long, productId: String, deltaQuantity: Int) {
        require(deltaQuantity > 0) { "La cantidad a añadir debe ser mayor a cero." }
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val currentQty = getQuantityForProduct(userId, productId)
            val newQty = currentQty + deltaQuantity
            val values = ContentValues().apply {
                put("user_id", userId)
                put("product_id", productId)
                put("quantity", newQty)
            }
            if (currentQty == 0) {
                db.insertOrThrow(ShoppiDatabaseHelper.TABLE_CART_ITEMS, null, values)
            } else {
                db.update(
                    ShoppiDatabaseHelper.TABLE_CART_ITEMS,
                    values,
                    "user_id = ? AND product_id = ?",
                    arrayOf(userId.toString(), productId)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun decrementOrRemove(userId: Long, productId: String) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val currentQty = getQuantityForProduct(userId, productId)
            if (currentQty <= 1) {
                db.delete(
                    ShoppiDatabaseHelper.TABLE_CART_ITEMS,
                    "user_id = ? AND product_id = ?",
                    arrayOf(userId.toString(), productId)
                )
            } else {
                val values = ContentValues().apply {
                    put("quantity", currentQty - 1)
                }
                db.update(
                    ShoppiDatabaseHelper.TABLE_CART_ITEMS,
                    values,
                    "user_id = ? AND product_id = ?",
                    arrayOf(userId.toString(), productId)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun removeLine(userId: Long, productId: String) {
        val db = dbHelper.writableDatabase
        db.delete(
            ShoppiDatabaseHelper.TABLE_CART_ITEMS,
            "user_id = ? AND product_id = ?",
            arrayOf(userId.toString(), productId)
        )
    }

    private fun getQuantityForProduct(userId: Long, productId: String): Int {
        val db = dbHelper.readableDatabase
        db.rawQuery(
            "SELECT quantity FROM ${ShoppiDatabaseHelper.TABLE_CART_ITEMS} WHERE user_id = ? AND product_id = ?",
            arrayOf(userId.toString(), productId)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
}
