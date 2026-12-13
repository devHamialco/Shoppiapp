package com.example.shoppiapp.domain.model

enum class ProductCategory(val displayName: String) {
    CARNES("Carnes"),
    ABARROTES("Abarrotes"),
    PANADERIA("Panadería"),
    BEBIDAS("Bebidas"),
    DESECHABLES("Desechables");

    companion object {
        fun fromStorageKey(value: String): ProductCategory =
            entries.firstOrNull { it.name == value } ?: ABARROTES
    }
}

enum class DeliveryMethod(val displayName: String) {
    HOME_DELIVERY("A domicilio"),
    PICKUP("Pickup");

    companion object {
        fun fromStorageKey(value: String): DeliveryMethod =
            entries.firstOrNull { it.name == value } ?: HOME_DELIVERY
    }
}

enum class OrderStatus(val displayName: String) {
    PENDING("Pendiente"),
    ON_THE_WAY("En camino"),
    READY_FOR_PICKUP("Listo para recoger"),
    DELIVERED("Entregado"),
    CANCELLED("Cancelado");

    companion object {
        fun fromStorageKey(value: String): OrderStatus =
            entries.firstOrNull { it.name == value } ?: PENDING
    }
}

object OrderTimingConfig {
    const val PENDING_DURATION_MS: Long = 60_000L
    const val ACTIVE_DURATION_MS: Long = 120_000L

    fun computeEffectiveStatus(
        storedStatus: OrderStatus,
        deliveryMethod: DeliveryMethod,
        pendingUntilMillis: Long,
        activeUntilMillis: Long,
        nowMillis: Long
    ): OrderStatus {
        if (storedStatus == OrderStatus.CANCELLED || storedStatus == OrderStatus.DELIVERED) {
            return storedStatus
        }
        return when {
            nowMillis < pendingUntilMillis -> OrderStatus.PENDING
            nowMillis < activeUntilMillis -> {
                if (deliveryMethod == DeliveryMethod.HOME_DELIVERY) {
                    OrderStatus.ON_THE_WAY
                } else {
                    OrderStatus.READY_FOR_PICKUP
                }
            }
            else -> OrderStatus.DELIVERED
        }
    }
}

data class Address(
    val street: String,
    val exteriorNumber: String,
    val interiorNumber: String = "",
    val neighborhood: String,
    val city: String
) {
    fun formatted(): String {
        val extPart = if (exteriorNumber.isNotBlank()) " #$exteriorNumber" else ""
        val intPart = if (interiorNumber.isNotBlank()) ", Int. $interiorNumber" else ""
        return buildString {
            append(street.trim())
            append(extPart)
            append(intPart)
            if (neighborhood.isNotBlank()) {
                append(", Col. ")
                append(neighborhood.trim())
            }
            if (city.isNotBlank()) {
                append(", ")
                append(city.trim())
            }
        }
    }

    fun geocodeQuery(): String {
        return listOf(
            "${street.trim()} ${exteriorNumber.trim()}".trim(),
            neighborhood.trim(),
            city.trim(),
            "México"
        ).filter { it.isNotBlank() }.joinToString(", ")
    }
}

data class User(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val passwordHash: String,
    val passwordSalt: String,
    val phone: String,
    val address: Address,
    val lastLoginAtMillis: Long?
) {
    val fullName: String
        get() = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
}

data class Product(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val priceCents: Long,
    val imageAssetPath: String
)

data class CartLine(
    val product: Product,
    val quantity: Int
) {
    val subtotalCents: Long
        get() = product.priceCents * quantity.toLong()
}

data class OrderItem(
    val id: Long,
    val orderId: Long,
    val productId: String?,
    val productName: String,
    val unitPriceCents: Long,
    val quantity: Int,
    val subtotalCents: Long
)

data class Coupon(
    val code: String,
    val discountPercent: Int,
    val minPurchaseCents: Long,
    val expiresAtMillis: Long?,
    val isActive: Boolean
)

enum class CouponStatus {
    NOT_FOUND,
    EXPIRED,
    MIN_PURCHASE_NOT_MET,
    VALID
}

data class CouponEvaluation(
    val status: CouponStatus,
    val message: String,
    val coupon: Coupon? = null,
    val discountCents: Long = 0L
) {
    val isValid: Boolean
        get() = status == CouponStatus.VALID
}

object CouponEvaluator {
    fun evaluate(
        coupon: Coupon?,
        subtotalCents: Long,
        nowMillis: Long
    ): CouponEvaluation {
        if (coupon == null) {
            return CouponEvaluation(
                status = CouponStatus.NOT_FOUND,
                message = "Cupón no encontrado"
            )
        }
        val isExpired = !coupon.isActive ||
            (coupon.expiresAtMillis != null && nowMillis > coupon.expiresAtMillis)
        if (isExpired) {
            return CouponEvaluation(
                status = CouponStatus.EXPIRED,
                message = "Cupón expirado",
                coupon = coupon
            )
        }
        if (subtotalCents <= coupon.minPurchaseCents) {
            val minPesos = String.format(java.util.Locale.US, "%,d", coupon.minPurchaseCents / 100L)
            return CouponEvaluation(
                status = CouponStatus.MIN_PURCHASE_NOT_MET,
                message = "Cupón válido solo en compras superiores a \$$minPesos MXN",
                coupon = coupon
            )
        }
        val discountCents = (subtotalCents * coupon.discountPercent.toLong()) / 100L
        return CouponEvaluation(
            status = CouponStatus.VALID,
            message = "Cupón válido",
            coupon = coupon,
            discountCents = discountCents
        )
    }
}

data class Order(
    val id: Long,
    val orderNumber: String,
    val createdAtMillis: Long,
    val deliveryMethod: DeliveryMethod,
    val status: OrderStatus,
    val totalCents: Long,
    val pendingUntilMillis: Long,
    val activeUntilMillis: Long,
    val items: List<OrderItem>,
    val couponCode: String? = null,
    val discountCents: Long = 0L
) {
    val canCancel: Boolean
        get() = status == OrderStatus.PENDING

    val cancelDisabledReason: String?
        get() = when (status) {
            OrderStatus.PENDING -> null
            OrderStatus.ON_THE_WAY -> "No se puede cancelar porque ya está en camino."
            OrderStatus.READY_FOR_PICKUP -> "No se puede cancelar porque ya está listo para recoger."
            OrderStatus.DELIVERED -> "No se puede cancelar porque ya fue entregado."
            OrderStatus.CANCELLED -> "Este pedido ya fue cancelado."
        }
}
