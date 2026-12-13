package com.example.shoppiapp.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.shoppiapp.data.catalog.InitialCatalog

class ShoppiDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        createTablesV4(db)
        seedCatalog(db)
        seedCoupons(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            migrateV1ToV2(db)
        }
        if (oldVersion < 3) {
            migrateV2ToV3(db)
        }
        if (oldVersion < 4) {
            migrateV3ToV4(db)
        }
    }

    private fun createTablesV4(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                password_hash TEXT NOT NULL,
                password_salt TEXT NOT NULL,
                phone TEXT NOT NULL UNIQUE,
                street TEXT NOT NULL,
                exterior_number TEXT NOT NULL,
                interior_number TEXT NOT NULL DEFAULT '',
                neighborhood TEXT NOT NULL,
                city TEXT NOT NULL,
                last_login_at_ms INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_PRODUCTS (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                price_cents INTEGER NOT NULL,
                image_asset_path TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_CART_ITEMS (
                user_id INTEGER NOT NULL,
                product_id TEXT NOT NULL,
                quantity INTEGER NOT NULL CHECK(quantity > 0),
                PRIMARY KEY(user_id, product_id),
                FOREIGN KEY(user_id) REFERENCES $TABLE_USERS(id) ON DELETE CASCADE,
                FOREIGN KEY(product_id) REFERENCES $TABLE_PRODUCTS(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_ORDERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                order_number TEXT NOT NULL UNIQUE,
                created_at_ms INTEGER NOT NULL,
                delivery_method TEXT NOT NULL,
                status TEXT NOT NULL,
                total_cents INTEGER NOT NULL,
                pending_until_ms INTEGER NOT NULL,
                active_until_ms INTEGER NOT NULL,
                coupon_code TEXT,
                discount_cents INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(user_id) REFERENCES $TABLE_USERS(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_ORDER_ITEMS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                product_id TEXT,
                product_name TEXT NOT NULL,
                unit_price_cents INTEGER NOT NULL,
                quantity INTEGER NOT NULL CHECK(quantity > 0),
                subtotal_cents INTEGER NOT NULL,
                FOREIGN KEY(order_id) REFERENCES $TABLE_ORDERS(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_COUPONS (
                code TEXT PRIMARY KEY,
                discount_percent INTEGER NOT NULL,
                min_purchase_cents INTEGER NOT NULL,
                expires_at_ms INTEGER,
                is_active INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
    }

    private fun migrateV1ToV2(db: SQLiteDatabase) {
        db.execSQL("PRAGMA foreign_keys=OFF")
        try {
            db.execSQL("ALTER TABLE $TABLE_USERS RENAME TO users_v1")
            db.execSQL("ALTER TABLE $TABLE_CART_ITEMS RENAME TO cart_items_v1")
            db.execSQL("ALTER TABLE $TABLE_ORDERS RENAME TO orders_v1")
            db.execSQL("ALTER TABLE $TABLE_ORDER_ITEMS RENAME TO order_items_v1")

            db.execSQL(
                """
                CREATE TABLE $TABLE_USERS (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    password_hash TEXT NOT NULL,
                    password_salt TEXT NOT NULL,
                    phone TEXT NOT NULL UNIQUE,
                    street TEXT NOT NULL,
                    exterior_number TEXT NOT NULL,
                    interior_number TEXT NOT NULL DEFAULT '',
                    neighborhood TEXT NOT NULL,
                    city TEXT NOT NULL,
                    last_login_at_ms INTEGER
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO $TABLE_USERS (id, name, password_hash, password_salt, phone, street, exterior_number, interior_number, neighborhood, city, last_login_at_ms)
                SELECT id, name, password_hash, password_salt, phone, address, 'S/N', '', 'Centro', 'México', NULL
                FROM users_v1
                """.trimIndent()
            )

            val defaultUserId = db.rawQuery("SELECT id FROM $TABLE_USERS ORDER BY id ASC LIMIT 1", null).use { c ->
                if (c.moveToFirst()) c.getLong(0) else null
            }

            db.execSQL(
                """
                CREATE TABLE $TABLE_CART_ITEMS (
                    user_id INTEGER NOT NULL,
                    product_id TEXT NOT NULL,
                    quantity INTEGER NOT NULL CHECK(quantity > 0),
                    PRIMARY KEY(user_id, product_id),
                    FOREIGN KEY(user_id) REFERENCES $TABLE_USERS(id) ON DELETE CASCADE,
                    FOREIGN KEY(product_id) REFERENCES $TABLE_PRODUCTS(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            if (defaultUserId != null) {
                db.execSQL(
                    """
                    INSERT INTO $TABLE_CART_ITEMS (user_id, product_id, quantity)
                    SELECT $defaultUserId, product_id, quantity FROM cart_items_v1
                    """.trimIndent()
                )
            }

            db.execSQL(
                """
                CREATE TABLE $TABLE_ORDERS (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    order_number TEXT NOT NULL UNIQUE,
                    created_at_ms INTEGER NOT NULL,
                    delivery_method TEXT NOT NULL,
                    status TEXT NOT NULL,
                    total_cents INTEGER NOT NULL,
                    pending_until_ms INTEGER NOT NULL,
                    active_until_ms INTEGER NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES $TABLE_USERS(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            if (defaultUserId != null) {
                db.execSQL(
                    """
                    INSERT INTO $TABLE_ORDERS (id, user_id, order_number, created_at_ms, delivery_method, status, total_cents, pending_until_ms, active_until_ms)
                    SELECT id, $defaultUserId, order_number, created_at_ms, delivery_method, status, total_cents, pending_until_ms, active_until_ms
                    FROM orders_v1
                    """.trimIndent()
                )
            }

            db.execSQL(
                """
                CREATE TABLE $TABLE_ORDER_ITEMS (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL,
                    product_id TEXT,
                    product_name TEXT NOT NULL,
                    unit_price_cents INTEGER NOT NULL,
                    quantity INTEGER NOT NULL CHECK(quantity > 0),
                    subtotal_cents INTEGER NOT NULL,
                    FOREIGN KEY(order_id) REFERENCES $TABLE_ORDERS(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            if (defaultUserId != null) {
                db.execSQL(
                    """
                    INSERT INTO $TABLE_ORDER_ITEMS (id, order_id, product_id, product_name, unit_price_cents, quantity, subtotal_cents)
                    SELECT id, order_id, product_id, product_name, unit_price_cents, quantity, subtotal_cents
                    FROM order_items_v1
                    """.trimIndent()
                )
            }

            db.execSQL("DROP TABLE users_v1")
            db.execSQL("DROP TABLE cart_items_v1")
            db.execSQL("DROP TABLE orders_v1")
            db.execSQL("DROP TABLE order_items_v1")
        } finally {
            db.execSQL("PRAGMA foreign_keys=ON")
        }
    }

    private fun migrateV2ToV3(db: SQLiteDatabase) {
        db.execSQL("PRAGMA foreign_keys=OFF")
        try {
            db.execSQL("ALTER TABLE $TABLE_USERS RENAME TO users_v2")
            db.execSQL(
                """
                CREATE TABLE $TABLE_USERS (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    password_hash TEXT NOT NULL,
                    password_salt TEXT NOT NULL,
                    phone TEXT NOT NULL UNIQUE,
                    street TEXT NOT NULL,
                    exterior_number TEXT NOT NULL,
                    interior_number TEXT NOT NULL DEFAULT '',
                    neighborhood TEXT NOT NULL,
                    city TEXT NOT NULL,
                    last_login_at_ms INTEGER
                )
                """.trimIndent()
            )
            db.rawQuery(
                """
                SELECT id, name, password_hash, password_salt, phone,
                       street, exterior_number, interior_number, neighborhood, city, last_login_at_ms
                FROM users_v2
                """.trimIndent(),
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val fullName = cursor.getString(1).trim()
                    val splitIndex = fullName.indexOf(' ')
                    val firstName = if (splitIndex > 0) fullName.substring(0, splitIndex).trim() else fullName
                    val lastName = if (splitIndex > 0) fullName.substring(splitIndex + 1).trim() else ""

                    val values = ContentValues().apply {
                        put("id", cursor.getLong(0))
                        put("first_name", firstName)
                        put("last_name", lastName)
                        put("password_hash", cursor.getString(2))
                        put("password_salt", cursor.getString(3))
                        put("phone", cursor.getString(4))
                        put("street", cursor.getString(5))
                        put("exterior_number", cursor.getString(6))
                        put("interior_number", cursor.getString(7))
                        put("neighborhood", cursor.getString(8))
                        put("city", cursor.getString(9))
                        if (cursor.isNull(10)) putNull("last_login_at_ms") else put("last_login_at_ms", cursor.getLong(10))
                    }
                    db.insertOrThrow(TABLE_USERS, null, values)
                }
            }
            db.execSQL("DROP TABLE users_v2")
        } finally {
            db.execSQL("PRAGMA foreign_keys=ON")
        }
    }

    private fun migrateV3ToV4(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_COUPONS (
                code TEXT PRIMARY KEY,
                discount_percent INTEGER NOT NULL,
                min_purchase_cents INTEGER NOT NULL,
                expires_at_ms INTEGER,
                is_active INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
        db.execSQL("ALTER TABLE $TABLE_ORDERS ADD COLUMN coupon_code TEXT")
        db.execSQL("ALTER TABLE $TABLE_ORDERS ADD COLUMN discount_cents INTEGER NOT NULL DEFAULT 0")
        seedCoupons(db)
    }

    private fun seedCoupons(db: SQLiteDatabase) {
        val values = ContentValues().apply {
            put("code", "POSADA123")
            put("discount_percent", 10)
            put("min_purchase_cents", 2000_00L)
            putNull("expires_at_ms")
            put("is_active", 1)
        }
        db.insertWithOnConflict(TABLE_COUPONS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    private fun seedCatalog(db: SQLiteDatabase) {
        for (product in InitialCatalog.products) {
            val values = ContentValues().apply {
                put("id", product.id)
                put("name", product.name)
                put("category", product.category.name)
                put("price_cents", product.priceCents)
                put("image_asset_path", product.imageAssetPath)
            }
            db.insertWithOnConflict(TABLE_PRODUCTS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    companion object {
        private const val DATABASE_NAME = "shoppiapp.db"
        private const val DATABASE_VERSION = 4

        const val TABLE_USERS = "users"
        const val TABLE_PRODUCTS = "products"
        const val TABLE_CART_ITEMS = "cart_items"
        const val TABLE_ORDERS = "orders"
        const val TABLE_ORDER_ITEMS = "order_items"
        const val TABLE_COUPONS = "coupons"
    }
}
