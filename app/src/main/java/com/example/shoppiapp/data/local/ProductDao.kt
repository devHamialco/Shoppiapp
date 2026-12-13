package com.example.shoppiapp.data.local

import com.example.shoppiapp.domain.model.Product
import com.example.shoppiapp.domain.model.ProductCategory

class ProductDao(private val dbHelper: ShoppiDatabaseHelper) {

    fun getAllProducts(): List<Product> {
        val db = dbHelper.readableDatabase
        val products = mutableListOf<Product>()
        db.rawQuery(
            """
            SELECT id, name, category, price_cents, image_asset_path
            FROM ${ShoppiDatabaseHelper.TABLE_PRODUCTS}
            ORDER BY rowid ASC
            """.trimIndent(),
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                products.add(
                    Product(
                        id = cursor.getString(0),
                        name = cursor.getString(1),
                        category = ProductCategory.fromStorageKey(cursor.getString(2)),
                        priceCents = cursor.getLong(3),
                        imageAssetPath = cursor.getString(4)
                    )
                )
            }
        }
        return products
    }
}
