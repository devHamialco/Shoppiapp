package com.example.shoppiapp.data.local

import android.content.ContentValues
import android.database.Cursor
import com.example.shoppiapp.domain.model.Address
import com.example.shoppiapp.domain.model.User

class UserDao(private val dbHelper: ShoppiDatabaseHelper) {

    fun getAllUsers(): List<User> {
        val db = dbHelper.readableDatabase
        val users = mutableListOf<User>()
        db.rawQuery(
            """
            SELECT id, first_name, last_name, password_hash, password_salt, phone,
                   street, exterior_number, interior_number, neighborhood, city, last_login_at_ms
            FROM ${ShoppiDatabaseHelper.TABLE_USERS}
            ORDER BY COALESCE(last_login_at_ms, 0) DESC, id DESC
            """.trimIndent(),
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                users.add(cursor.toUser())
            }
        }
        return users
    }

    fun getUserById(userId: Long): User? {
        val db = dbHelper.readableDatabase
        db.rawQuery(
            """
            SELECT id, first_name, last_name, password_hash, password_salt, phone,
                   street, exterior_number, interior_number, neighborhood, city, last_login_at_ms
            FROM ${ShoppiDatabaseHelper.TABLE_USERS}
            WHERE id = ?
            LIMIT 1
            """.trimIndent(),
            arrayOf(userId.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toUser() else null
        }
    }

    fun isPhoneTaken(phone: String, excludeUserId: Long? = null): Boolean {
        val db = dbHelper.readableDatabase
        val (sql, args) = if (excludeUserId == null) {
            "SELECT 1 FROM ${ShoppiDatabaseHelper.TABLE_USERS} WHERE phone = ? LIMIT 1" to arrayOf(phone)
        } else {
            "SELECT 1 FROM ${ShoppiDatabaseHelper.TABLE_USERS} WHERE phone = ? AND id != ? LIMIT 1" to
                arrayOf(phone, excludeUserId.toString())
        }
        db.rawQuery(sql, args).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    fun insertUser(
        firstName: String,
        lastName: String,
        passwordHash: String,
        passwordSalt: String,
        phone: String,
        address: Address
    ): User {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            if (isPhoneTaken(phone)) {
                throw IllegalStateException("Ya existe una cuenta registrada con ese teléfono.")
            }
            val values = ContentValues().apply {
                put("first_name", firstName)
                put("last_name", lastName)
                put("password_hash", passwordHash)
                put("password_salt", passwordSalt)
                put("phone", phone)
                put("street", address.street)
                put("exterior_number", address.exteriorNumber)
                put("interior_number", address.interiorNumber)
                put("neighborhood", address.neighborhood)
                put("city", address.city)
            }
            val newId = db.insertOrThrow(ShoppiDatabaseHelper.TABLE_USERS, null, values)
            db.setTransactionSuccessful()
            return User(
                id = newId,
                firstName = firstName,
                lastName = lastName,
                passwordHash = passwordHash,
                passwordSalt = passwordSalt,
                phone = phone,
                address = address,
                lastLoginAtMillis = null
            )
        } finally {
            db.endTransaction()
        }
    }

    fun updateUserProfile(
        userId: Long,
        firstName: String,
        lastName: String,
        phone: String,
        address: Address,
        newPasswordHash: String? = null,
        newPasswordSalt: String? = null
    ): User {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            if (isPhoneTaken(phone, excludeUserId = userId)) {
                throw IllegalStateException("Ese teléfono ya pertenece a otra cuenta.")
            }
            val values = ContentValues().apply {
                put("first_name", firstName)
                put("last_name", lastName)
                put("phone", phone)
                put("street", address.street)
                put("exterior_number", address.exteriorNumber)
                put("interior_number", address.interiorNumber)
                put("neighborhood", address.neighborhood)
                put("city", address.city)
                if (newPasswordHash != null && newPasswordSalt != null) {
                    put("password_hash", newPasswordHash)
                    put("password_salt", newPasswordSalt)
                }
            }
            db.update(
                ShoppiDatabaseHelper.TABLE_USERS,
                values,
                "id = ?",
                arrayOf(userId.toString())
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return getUserById(userId)
            ?: throw IllegalStateException("No se encontró la cuenta actualizada.")
    }

    fun updateLastLogin(userId: Long, epochMillis: Long) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("last_login_at_ms", epochMillis)
        }
        db.update(
            ShoppiDatabaseHelper.TABLE_USERS,
            values,
            "id = ?",
            arrayOf(userId.toString())
        )
    }

    private fun Cursor.toUser(): User = User(
        id = getLong(0),
        firstName = getString(1),
        lastName = getString(2),
        passwordHash = getString(3),
        passwordSalt = getString(4),
        phone = getString(5),
        address = Address(
            street = getString(6),
            exteriorNumber = getString(7),
            interiorNumber = getString(8),
            neighborhood = getString(9),
            city = getString(10)
        ),
        lastLoginAtMillis = if (isNull(11)) null else getLong(11)
    )
}
