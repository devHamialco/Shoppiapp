package com.example.shoppiapp.data.repository

import com.example.shoppiapp.data.local.CartDao
import com.example.shoppiapp.data.local.CouponDao
import com.example.shoppiapp.data.local.OrderDao
import com.example.shoppiapp.data.local.ProductDao
import com.example.shoppiapp.data.local.ShoppiDatabaseHelper
import com.example.shoppiapp.data.local.UserDao
import com.example.shoppiapp.domain.model.Address
import com.example.shoppiapp.domain.model.CartLine
import com.example.shoppiapp.domain.model.CouponEvaluation
import com.example.shoppiapp.domain.model.CouponEvaluator
import com.example.shoppiapp.domain.model.DeliveryMethod
import com.example.shoppiapp.domain.model.Order
import com.example.shoppiapp.domain.model.Product
import com.example.shoppiapp.domain.model.User
import com.example.shoppiapp.domain.security.PasswordHasher
import com.example.shoppiapp.domain.validation.InputValidators
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ShoppiRepository(dbHelper: ShoppiDatabaseHelper) {
    private val userDao = UserDao(dbHelper)
    private val productDao = ProductDao(dbHelper)
    private val cartDao = CartDao(dbHelper)
    private val orderDao = OrderDao(dbHelper)
    private val couponDao = CouponDao(dbHelper)

    suspend fun getAllUsers(): List<User> = withContext(Dispatchers.IO) {
        userDao.getAllUsers()
    }

    suspend fun registerUser(
        rawFirstName: String,
        rawLastName: String,
        rawPhone: String,
        password: String,
        confirmPassword: String,
        rawAddress: Address
    ): Result<User> = withContext(Dispatchers.IO) {
        val trimmedAddress = rawAddress.trimmed()
        val validation = InputValidators.validateRegistration(
            firstName = rawFirstName,
            lastName = rawLastName,
            phone = rawPhone,
            password = password,
            confirmPassword = confirmPassword,
            address = trimmedAddress
        )
        if (!validation.isValid) {
            return@withContext Result.failure(
                IllegalArgumentException("Revisa los campos del formulario antes de guardar.")
            )
        }
        runCatching {
            val hashed = PasswordHasher.hashPassword(password)
            userDao.insertUser(
                firstName = rawFirstName.trim(),
                lastName = rawLastName.trim(),
                passwordHash = hashed.hashHex,
                passwordSalt = hashed.saltHex,
                phone = rawPhone.trim(),
                address = trimmedAddress
            )
        }
    }

    suspend fun authenticate(
        userId: Long,
        password: String,
        nowMillis: Long = System.currentTimeMillis()
    ): User? = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: return@withContext null
        val isValid = PasswordHasher.verifyPassword(
            candidatePassword = password,
            storedHash = user.passwordHash,
            storedSaltHex = user.passwordSalt
        )
        if (!isValid) return@withContext null
        userDao.updateLastLogin(userId, nowMillis)
        userDao.getUserById(userId)
    }

    suspend fun updateUserProfile(
        userId: Long,
        rawFirstName: String,
        rawLastName: String,
        rawPhone: String,
        newPassword: String,
        confirmPassword: String,
        rawAddress: Address
    ): Result<User> = withContext(Dispatchers.IO) {
        val trimmedAddress = rawAddress.trimmed()
        val validation = InputValidators.validateProfileUpdate(
            firstName = rawFirstName,
            lastName = rawLastName,
            phone = rawPhone,
            newPassword = newPassword,
            confirmPassword = confirmPassword,
            address = trimmedAddress
        )
        if (!validation.isValid) {
            return@withContext Result.failure(
                IllegalArgumentException("Revisa los campos antes de guardar tus datos.")
            )
        }
        runCatching {
            val hashed = if (newPassword.isNotEmpty()) {
                PasswordHasher.hashPassword(newPassword)
            } else {
                null
            }
            userDao.updateUserProfile(
                userId = userId,
                firstName = rawFirstName.trim(),
                lastName = rawLastName.trim(),
                phone = rawPhone.trim(),
                address = trimmedAddress,
                newPasswordHash = hashed?.hashHex,
                newPasswordSalt = hashed?.saltHex
            )
        }
    }

    suspend fun getAllProducts(): List<Product> = withContext(Dispatchers.IO) {
        productDao.getAllProducts()
    }

    suspend fun getCartLines(userId: Long): List<CartLine> = withContext(Dispatchers.IO) {
        cartDao.getCartLines(userId)
    }

    suspend fun addToCart(userId: Long, productId: String, quantity: Int): List<CartLine> =
        withContext(Dispatchers.IO) {
            cartDao.addOrIncrement(userId, productId, quantity)
            cartDao.getCartLines(userId)
        }

    suspend fun decrementCartLine(userId: Long, productId: String): List<CartLine> =
        withContext(Dispatchers.IO) {
            cartDao.decrementOrRemove(userId, productId)
            cartDao.getCartLines(userId)
        }

    suspend fun removeCartLine(userId: Long, productId: String): List<CartLine> =
        withContext(Dispatchers.IO) {
            cartDao.removeLine(userId, productId)
            cartDao.getCartLines(userId)
        }

    suspend fun evaluateCoupon(
        rawCode: String,
        subtotalCents: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): CouponEvaluation = withContext(Dispatchers.IO) {
        val coupon = couponDao.findByCode(rawCode)
        CouponEvaluator.evaluate(coupon, subtotalCents, nowMillis)
    }

    suspend fun placeOrder(
        userId: Long,
        deliveryMethod: DeliveryMethod,
        couponCode: String? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): Result<Order> = withContext(Dispatchers.IO) {
        runCatching {
            val cartLines = cartDao.getCartLines(userId)
            val subtotalCents = cartLines.sumOf { it.subtotalCents }
            val evaluated = if (!couponCode.isNullOrBlank()) {
                CouponEvaluator.evaluate(couponDao.findByCode(couponCode), subtotalCents, nowMillis)
            } else {
                null
            }
            orderDao.createOrderFromCartTransaction(
                userId = userId,
                deliveryMethod = deliveryMethod,
                nowMillis = nowMillis,
                couponCode = if (evaluated?.isValid == true) evaluated.coupon?.code else null,
                discountCents = if (evaluated?.isValid == true) evaluated.discountCents else 0L
            )
        }
    }

    suspend fun getOrdersRefreshed(
        userId: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): List<Order> = withContext(Dispatchers.IO) {
        orderDao.refreshAndGetAllOrders(userId, nowMillis)
    }

    suspend fun cancelOrderIfPending(
        userId: Long,
        orderId: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean = withContext(Dispatchers.IO) {
        orderDao.refreshAndGetAllOrders(userId, nowMillis)
        orderDao.cancelOrderIfPending(userId, orderId, nowMillis)
    }

    private fun Address.trimmed(): Address = Address(
        street = street.trim(),
        exteriorNumber = exteriorNumber.trim(),
        interiorNumber = interiorNumber.trim(),
        neighborhood = neighborhood.trim(),
        city = city.trim()
    )
}
