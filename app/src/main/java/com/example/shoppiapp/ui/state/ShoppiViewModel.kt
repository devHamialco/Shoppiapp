package com.example.shoppiapp.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppiapp.data.catalog.InitialCatalog
import com.example.shoppiapp.data.local.ShoppiDatabaseHelper
import com.example.shoppiapp.data.repository.ShoppiRepository
import com.example.shoppiapp.domain.model.Address
import com.example.shoppiapp.domain.model.CartLine
import com.example.shoppiapp.domain.model.CouponEvaluation
import com.example.shoppiapp.domain.model.CouponEvaluator
import com.example.shoppiapp.domain.model.DeliveryMethod
import com.example.shoppiapp.domain.model.Order
import com.example.shoppiapp.domain.model.Product
import com.example.shoppiapp.domain.model.ProductCategory
import com.example.shoppiapp.domain.model.User
import com.example.shoppiapp.domain.validation.InputValidators
import com.example.shoppiapp.domain.validation.ProfileValidationResult
import com.example.shoppiapp.domain.validation.RegistrationValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer

enum class AppScreen {
    LOADING,
    REGISTER,
    LOGIN,
    FEED,
    CART,
    ORDERS,
    PROFILE
}

data class ShoppiUiState(
    val screen: AppScreen = AppScreen.LOADING,
    val registeredUsers: List<User> = emptyList(),
    val selectedLoginUserId: Long? = null,
    val currentUser: User? = null,
    val products: List<Product> = emptyList(),
    val carouselAssets: List<String> = InitialCatalog.carouselAssetPaths,
    val selectedCategory: ProductCategory? = null,
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val cartLines: List<CartLine> = emptyList(),
    val couponInput: String = "",
    val couponEvaluation: CouponEvaluation? = null,
    val orders: List<Order> = emptyList(),
    val isBusy: Boolean = false,
    val registrationValidation: RegistrationValidationResult = RegistrationValidationResult(),
    val profileValidation: ProfileValidationResult = ProfileValidationResult(),
    val authBannerMessage: String? = null,
    val authErrorMessage: String? = null,
    val profileErrorMessage: String? = null,
    val transientMessage: String? = null
) {
    val selectedLoginUser: User?
        get() = registeredUsers.firstOrNull { it.id == selectedLoginUserId }
            ?: registeredUsers.firstOrNull()

    val totalCartUnits: Int
        get() = cartLines.sumOf { it.quantity }

    val totalCartCents: Long
        get() = cartLines.sumOf { it.subtotalCents }

    val activeCouponEvaluation: CouponEvaluation?
        get() {
            val eval = couponEvaluation ?: return null
            val coupon = eval.coupon ?: return eval
            return CouponEvaluator.evaluate(coupon, totalCartCents, System.currentTimeMillis())
        }

    val cartDiscountCents: Long
        get() = activeCouponEvaluation?.takeIf { it.isValid }?.discountCents ?: 0L

    val finalCartTotalCents: Long
        get() = (totalCartCents - cartDiscountCents).coerceAtLeast(0L)

    val filteredProducts: List<Product>
        get() {
            val normalizedQuery = normalizeText(searchQuery.trim())
            return products.filter { product ->
                val matchesCategory = selectedCategory == null || product.category == selectedCategory
                val matchesSearch = if (normalizedQuery.isEmpty()) {
                    true
                } else {
                    normalizeText(product.name).contains(normalizedQuery)
                }
                matchesCategory && matchesSearch
            }
        }

    companion object {
        private val diacriticsRegex = Regex("\\p{Mn}+")

        private fun normalizeText(input: String): String {
            val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
            return diacriticsRegex.replace(normalized, "").lowercase()
        }
    }
}

class ShoppiViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = ShoppiDatabaseHelper(application)
    private val repository = ShoppiRepository(dbHelper)

    private val _uiState = MutableStateFlow(ShoppiUiState())
    val uiState: StateFlow<ShoppiUiState> = _uiState.asStateFlow()

    init {
        loadInitialState()
    }

    private fun loadInitialState() {
        viewModelScope.launch {
            val users = repository.getAllUsers()
            val products = repository.getAllProducts()
            _uiState.update {
                it.copy(
                    screen = if (users.isEmpty()) AppScreen.REGISTER else AppScreen.LOGIN,
                    registeredUsers = users,
                    selectedLoginUserId = users.firstOrNull()?.id,
                    currentUser = null,
                    products = products,
                    cartLines = emptyList(),
                    orders = emptyList()
                )
            }
        }
    }

    fun openCreateAccount() {
        _uiState.update {
            it.copy(
                screen = AppScreen.REGISTER,
                registrationValidation = RegistrationValidationResult(),
                authErrorMessage = null,
                authBannerMessage = null
            )
        }
    }

    fun backToLogin() {
        if (_uiState.value.registeredUsers.isEmpty()) return
        _uiState.update {
            it.copy(
                screen = AppScreen.LOGIN,
                registrationValidation = RegistrationValidationResult(),
                authErrorMessage = null
            )
        }
    }

    fun selectLoginUser(userId: Long) {
        _uiState.update {
            it.copy(
                selectedLoginUserId = userId,
                authErrorMessage = null
            )
        }
    }

    fun registerAccount(
        firstName: String,
        lastName: String,
        phone: String,
        password: String,
        confirmPassword: String,
        address: Address
    ) {
        val validation = InputValidators.validateRegistration(
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            password = password,
            confirmPassword = confirmPassword,
            address = address
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    registrationValidation = validation,
                    authErrorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isBusy = true,
                    registrationValidation = RegistrationValidationResult(),
                    authErrorMessage = null
                )
            }
            val result = repository.registerUser(
                rawFirstName = firstName,
                rawLastName = lastName,
                rawPhone = phone,
                password = password,
                confirmPassword = confirmPassword,
                rawAddress = address
            )
            result.fold(
                onSuccess = { createdUser ->
                    val allUsers = repository.getAllUsers()
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            screen = AppScreen.LOGIN,
                            registeredUsers = allUsers,
                            selectedLoginUserId = createdUser.id,
                            authBannerMessage = "Cuenta de ${createdUser.firstName} creada. Inicia sesión con tu contraseña.",
                            authErrorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            authErrorMessage = error.message ?: "No se pudo crear la cuenta."
                        )
                    }
                }
            )
        }
    }

    fun clearRegistrationError() {
        _uiState.update {
            it.copy(
                registrationValidation = RegistrationValidationResult(),
                authErrorMessage = null
            )
        }
    }

    fun login(password: String) {
        val targetUser = _uiState.value.selectedLoginUser
        if (targetUser == null) {
            _uiState.update { it.copy(screen = AppScreen.REGISTER) }
            return
        }
        if (password.isEmpty()) {
            _uiState.update {
                it.copy(authErrorMessage = "Ingresa tu contraseña para continuar.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authErrorMessage = null) }
            val authenticatedUser = repository.authenticate(targetUser.id, password)
            if (authenticatedUser == null) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        authErrorMessage = "Contraseña incorrecta. Inténtalo de nuevo."
                    )
                }
            } else {
                val allUsers = repository.getAllUsers()
                val products = repository.getAllProducts()
                val cartLines = repository.getCartLines(authenticatedUser.id)
                val orders = repository.getOrdersRefreshed(authenticatedUser.id)
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        registeredUsers = allUsers,
                        selectedLoginUserId = authenticatedUser.id,
                        currentUser = authenticatedUser,
                        products = products,
                        cartLines = cartLines,
                        orders = orders,
                        screen = AppScreen.FEED,
                        authBannerMessage = null,
                        authErrorMessage = null
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            val allUsers = repository.getAllUsers()
            _uiState.update {
                it.copy(
                    registeredUsers = allUsers,
                    selectedLoginUserId = it.currentUser?.id ?: allUsers.firstOrNull()?.id,
                    currentUser = null,
                    cartLines = emptyList(),
                    couponInput = "",
                    couponEvaluation = null,
                    orders = emptyList(),
                    screen = AppScreen.LOGIN,
                    isSearchOpen = false,
                    searchQuery = "",
                    selectedCategory = null,
                    authBannerMessage = "Sesión cerrada. Selecciona una cuenta o crea una nueva.",
                    authErrorMessage = null,
                    profileErrorMessage = null,
                    transientMessage = null
                )
            }
        }
    }

    fun openFeed(resetFilters: Boolean = false) {
        if (_uiState.value.currentUser == null) return
        _uiState.update {
            it.copy(
                screen = AppScreen.FEED,
                selectedCategory = if (resetFilters) null else it.selectedCategory,
                searchQuery = if (resetFilters) "" else it.searchQuery,
                isSearchOpen = if (resetFilters) false else it.isSearchOpen
            )
        }
    }

    fun openCart() {
        val user = _uiState.value.currentUser ?: return
        if (_uiState.value.screen == AppScreen.CART) return
        viewModelScope.launch {
            val cartLines = repository.getCartLines(user.id)
            _uiState.update {
                it.copy(
                    screen = AppScreen.CART,
                    cartLines = cartLines
                )
            }
        }
    }

    fun openOrders() {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            val orders = repository.getOrdersRefreshed(user.id)
            _uiState.update {
                it.copy(
                    screen = AppScreen.ORDERS,
                    orders = orders
                )
            }
        }
    }

    fun openProfile() {
        if (_uiState.value.currentUser == null) return
        _uiState.update {
            it.copy(
                screen = AppScreen.PROFILE,
                profileValidation = ProfileValidationResult(),
                profileErrorMessage = null
            )
        }
    }

    fun clearProfileError() {
        _uiState.update {
            it.copy(
                profileValidation = ProfileValidationResult(),
                profileErrorMessage = null
            )
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        phone: String,
        newPassword: String,
        confirmPassword: String,
        address: Address
    ) {
        val user = _uiState.value.currentUser ?: return
        val validation = InputValidators.validateProfileUpdate(
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            newPassword = newPassword,
            confirmPassword = confirmPassword,
            address = address
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    profileValidation = validation,
                    profileErrorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isBusy = true,
                    profileValidation = ProfileValidationResult(),
                    profileErrorMessage = null
                )
            }
            val result = repository.updateUserProfile(
                userId = user.id,
                rawFirstName = firstName,
                rawLastName = lastName,
                rawPhone = phone,
                newPassword = newPassword,
                confirmPassword = confirmPassword,
                rawAddress = address
            )
            result.fold(
                onSuccess = { updatedUser ->
                    val allUsers = repository.getAllUsers()
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            currentUser = updatedUser,
                            registeredUsers = allUsers,
                            profileErrorMessage = null,
                            transientMessage = "Tus datos se guardaron correctamente."
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            profileErrorMessage = error.message ?: "No se pudieron guardar los cambios."
                        )
                    }
                }
            )
        }
    }

    fun navigateBack(): Boolean {
        return when (_uiState.value.screen) {
            AppScreen.CART, AppScreen.ORDERS, AppScreen.PROFILE -> {
                _uiState.update { it.copy(screen = AppScreen.FEED) }
                true
            }
            AppScreen.REGISTER -> {
                if (_uiState.value.registeredUsers.isNotEmpty()) {
                    backToLogin()
                    true
                } else {
                    false
                }
            }
            AppScreen.FEED -> {
                if (_uiState.value.isSearchOpen) {
                    _uiState.update { it.copy(isSearchOpen = false, searchQuery = "") }
                    true
                } else {
                    false
                }
            }
            else -> false
        }
    }

    fun toggleSearch() {
        _uiState.update { state ->
            val nextOpen = !state.isSearchOpen
            state.copy(
                isSearchOpen = nextOpen,
                searchQuery = if (nextOpen) state.searchQuery else ""
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ProductCategory?) {
        _uiState.update {
            it.copy(
                screen = AppScreen.FEED,
                selectedCategory = category
            )
        }
    }

    fun addProductToCart(product: Product, quantity: Int) {
        val user = _uiState.value.currentUser ?: return
        if (quantity < 1) return
        viewModelScope.launch {
            val updatedCart = repository.addToCart(user.id, product.id, quantity)
            _uiState.update {
                it.copy(
                    cartLines = updatedCart,
                    transientMessage = "Se añadieron $quantity × ${product.name} al carrito."
                )
            }
        }
    }

    fun decrementCartItem(productId: String) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            val updatedCart = repository.decrementCartLine(user.id, productId)
            _uiState.update { it.copy(cartLines = updatedCart) }
        }
    }

    fun removeCartItem(productId: String) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            val updatedCart = repository.removeCartLine(user.id, productId)
            _uiState.update { it.copy(cartLines = updatedCart) }
        }
    }

    fun updateCouponInput(raw: String) {
        _uiState.update {
            it.copy(
                couponInput = raw,
                couponEvaluation = if (raw.isBlank()) null else it.couponEvaluation
            )
        }
    }

    fun applyCoupon() {
        val state = _uiState.value
        val code = state.couponInput.trim()
        if (code.isEmpty()) {
            _uiState.update { it.copy(couponEvaluation = null) }
            return
        }
        viewModelScope.launch {
            val evaluation = repository.evaluateCoupon(code, state.totalCartCents)
            _uiState.update { it.copy(couponEvaluation = evaluation) }
        }
    }

    fun checkout(deliveryMethod: DeliveryMethod) {
        val user = _uiState.value.currentUser ?: return
        if (_uiState.value.cartLines.isEmpty() || _uiState.value.isBusy) return
        val appliedCouponCode = _uiState.value.activeCouponEvaluation
            ?.takeIf { it.isValid }
            ?.coupon
            ?.code
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val result = repository.placeOrder(user.id, deliveryMethod, appliedCouponCode)
            result.fold(
                onSuccess = { createdOrder ->
                    val updatedCart = repository.getCartLines(user.id)
                    val updatedOrders = repository.getOrdersRefreshed(user.id)
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            cartLines = updatedCart,
                            couponInput = "",
                            couponEvaluation = null,
                            orders = updatedOrders,
                            screen = AppScreen.ORDERS,
                            transientMessage = "Pedido ${createdOrder.orderNumber} creado (${deliveryMethod.displayName})."
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            transientMessage = error.message ?: "No se pudo crear el pedido."
                        )
                    }
                }
            )
        }
    }

    fun refreshOrders() {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            val refreshed = repository.getOrdersRefreshed(user.id)
            _uiState.update { it.copy(orders = refreshed) }
        }
    }

    fun cancelOrder(orderId: Long) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            val cancelled = repository.cancelOrderIfPending(user.id, orderId)
            val refreshed = repository.getOrdersRefreshed(user.id)
            _uiState.update {
                it.copy(
                    orders = refreshed,
                    transientMessage = if (cancelled) {
                        "Pedido cancelado correctamente."
                    } else {
                        "El pedido ya no estaba pendiente y no pudo cancelarse."
                    }
                )
            }
        }
    }

    fun consumeTransientMessage() {
        _uiState.update { it.copy(transientMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        dbHelper.close()
    }
}
