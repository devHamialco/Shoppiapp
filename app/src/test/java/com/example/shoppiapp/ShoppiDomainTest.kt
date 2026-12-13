package com.example.shoppiapp

import com.example.shoppiapp.data.catalog.InitialCatalog
import com.example.shoppiapp.domain.formatting.CurrencyFormatter
import com.example.shoppiapp.domain.formatting.OrderDateFormatter
import com.example.shoppiapp.domain.model.Address
import com.example.shoppiapp.domain.model.Coupon
import com.example.shoppiapp.domain.model.CouponEvaluator
import com.example.shoppiapp.domain.model.CouponStatus
import com.example.shoppiapp.domain.model.DeliveryMethod
import com.example.shoppiapp.domain.model.OrderStatus
import com.example.shoppiapp.domain.model.OrderTimingConfig
import com.example.shoppiapp.domain.model.ProductCategory
import com.example.shoppiapp.domain.security.PasswordHasher
import com.example.shoppiapp.domain.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppiDomainTest {

    @Test
    fun catalogHas25ProductsAcross5CategoriesWithinPriceRange() {
        val products = InitialCatalog.products
        assertEquals(25, products.size)
        assertEquals(25, products.map { it.id }.toSet().size)

        for (category in ProductCategory.entries) {
            val count = products.count { it.category == category }
            assertEquals("Category ${category.displayName} must have 5 products", 5, count)
        }

        for (product in products) {
            assertTrue(
                "Price out of range for ${product.name}: ${product.priceCents}",
                product.priceCents in 30_00L..500_00L
            )
            assertTrue(product.imageAssetPath.startsWith("productos/"))
        }

        assertEquals(4, InitialCatalog.carouselAssetPaths.size)
    }

    @Test
    fun validatorsAcceptValidRegistrationAndStructuredAddress() {
        val address = Address(
            street = "Av. Reforma",
            exteriorNumber = "222",
            interiorNumber = "4B",
            neighborhood = "Juárez",
            city = "Ciudad de México"
        )
        val result = InputValidators.validateRegistration(
            firstName = "  María José  ",
            lastName = "  O'Connor-Pérez  ",
            phone = "5512345678",
            password = "Navidad2026!",
            confirmPassword = "Navidad2026!",
            address = address
        )
        assertTrue(result.isValid)
        assertEquals("Av. Reforma 222, Juárez, Ciudad de México, México", address.geocodeQuery())
    }

    @Test
    fun validatorsRejectInvalidFieldsAndAllowOptionalInteriorNumber() {
        assertNotNull(InputValidators.validateFirstName("   "))
        assertNotNull(InputValidators.validateFirstName("A"))
        assertNotNull(InputValidators.validateFirstName("Miriam 2"))
        assertNull(InputValidators.validateFirstName("Ana"))
        assertNotNull(InputValidators.validateLastName(""))
        assertNull(InputValidators.validateLastName("Pérez"))

        assertNotNull(InputValidators.validatePhone("551234567"))
        assertNotNull(InputValidators.validatePhone("55123456789"))
        assertNotNull(InputValidators.validatePhone("55123abc78"))
        assertNull(InputValidators.validatePhone("5512345678"))

        assertNotNull(InputValidators.validatePassword("1234567"))
        assertNull(InputValidators.validatePassword("12345678"))
        assertNotNull(InputValidators.validateConfirmPassword("12345678", "12345679"))

        val invalidAddress = InputValidators.validateAddress(
            Address(
                street = "",
                exteriorNumber = "",
                interiorNumber = "",
                neighborhood = "A",
                city = ""
            )
        )
        assertFalse(invalidAddress.isValid)
        assertNotNull(invalidAddress.streetError)
        assertNotNull(invalidAddress.exteriorNumberError)
        assertNull(invalidAddress.interiorNumberError)
        assertNotNull(invalidAddress.neighborhoodError)
        assertNotNull(invalidAddress.cityError)
    }

    @Test
    fun profileValidationAllowsOptionalPasswordChange() {
        val validAddress = Address(
            street = "Calle Hidalgo",
            exteriorNumber = "45",
            interiorNumber = "",
            neighborhood = "Centro",
            city = "Guadalajara"
        )
        val withoutPasswordChange = InputValidators.validateProfileUpdate(
            firstName = "Miriam",
            lastName = "López",
            phone = "3312345678",
            newPassword = "",
            confirmPassword = "",
            address = validAddress
        )
        assertTrue(withoutPasswordChange.isValid)

        val mismatchedPasswordChange = InputValidators.validateProfileUpdate(
            firstName = "Miriam",
            lastName = "López",
            phone = "3312345678",
            newPassword = "NuevaClave123",
            confirmPassword = "OtraClave123",
            address = validAddress
        )
        assertFalse(mismatchedPasswordChange.isValid)
        assertNotNull(mismatchedPasswordChange.confirmPasswordError)
    }

    @Test
    fun passwordHasherUsesSaltedHashAndVerifiesCorrectly() {
        val first = PasswordHasher.hashPassword("Navidad2026!")
        val second = PasswordHasher.hashPassword("Navidad2026!")

        assertNotEquals(first.saltHex, second.saltHex)
        assertNotEquals(first.hashHex, second.hashHex)
        assertTrue(PasswordHasher.verifyPassword("Navidad2026!", first.hashHex, first.saltHex))
        assertFalse(PasswordHasher.verifyPassword("OtraClave123", first.hashHex, first.saltHex))
    }

    @Test
    fun orderStatusTransitionsFollowConfiguredDurations() {
        val createdAt = 1_000_000L
        val pendingUntil = createdAt + OrderTimingConfig.PENDING_DURATION_MS
        val activeUntil = pendingUntil + OrderTimingConfig.ACTIVE_DURATION_MS

        assertEquals(
            OrderStatus.PENDING,
            OrderTimingConfig.computeEffectiveStatus(
                OrderStatus.PENDING,
                DeliveryMethod.HOME_DELIVERY,
                pendingUntil,
                activeUntil,
                createdAt + 30_000L
            )
        )
        assertEquals(
            OrderStatus.ON_THE_WAY,
            OrderTimingConfig.computeEffectiveStatus(
                OrderStatus.PENDING,
                DeliveryMethod.HOME_DELIVERY,
                pendingUntil,
                activeUntil,
                pendingUntil + 1_000L
            )
        )
        assertEquals(
            OrderStatus.READY_FOR_PICKUP,
            OrderTimingConfig.computeEffectiveStatus(
                OrderStatus.PENDING,
                DeliveryMethod.PICKUP,
                pendingUntil,
                activeUntil,
                pendingUntil + 1_000L
            )
        )
        assertEquals(
            OrderStatus.DELIVERED,
            OrderTimingConfig.computeEffectiveStatus(
                OrderStatus.PENDING,
                DeliveryMethod.PICKUP,
                pendingUntil,
                activeUntil,
                activeUntil + 1_000L
            )
        )
        assertEquals(
            OrderStatus.CANCELLED,
            OrderTimingConfig.computeEffectiveStatus(
                OrderStatus.CANCELLED,
                DeliveryMethod.HOME_DELIVERY,
                pendingUntil,
                activeUntil,
                activeUntil + 100_000L
            )
        )
    }

    @Test
    fun currencyAndOrderNumberFormattingAreExact() {
        assertEquals("$489.00 MXN", CurrencyFormatter.formatMxn(489_00L))
        assertEquals("$1,250.50 MXN", CurrencyFormatter.formatMxn(1250_50L))
        assertEquals("PED-20261206-0001", OrderDateFormatter.buildOrderNumber("20261206", 1))
    }

    @Test
    fun couponEvaluatorHandlesAllFourStatesAccurately() {
        val posada = Coupon(
            code = "POSADA123",
            discountPercent = 10,
            minPurchaseCents = 2000_00L,
            expiresAtMillis = null,
            isActive = true
        )
        val expiredCoupon = posada.copy(expiresAtMillis = 500_000L)

        val notFound = CouponEvaluator.evaluate(null, 2500_00L, 1_000_000L)
        assertEquals(CouponStatus.NOT_FOUND, notFound.status)
        assertEquals("Cupón no encontrado", notFound.message)
        assertEquals(0L, notFound.discountCents)

        val expired = CouponEvaluator.evaluate(expiredCoupon, 2500_00L, 1_000_000L)
        assertEquals(CouponStatus.EXPIRED, expired.status)
        assertEquals("Cupón expirado", expired.message)
        assertEquals(0L, expired.discountCents)

        val belowMin = CouponEvaluator.evaluate(posada, 2000_00L, 1_000_000L)
        assertEquals(CouponStatus.MIN_PURCHASE_NOT_MET, belowMin.status)
        assertEquals("Cupón válido solo en compras superiores a \$2,000 MXN", belowMin.message)
        assertEquals(0L, belowMin.discountCents)

        val valid = CouponEvaluator.evaluate(posada, 2500_00L, 1_000_000L)
        assertEquals(CouponStatus.VALID, valid.status)
        assertEquals("Cupón válido", valid.message)
        assertEquals(250_00L, valid.discountCents)
    }
}
