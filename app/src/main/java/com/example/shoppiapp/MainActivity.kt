package com.example.shoppiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.shoppiapp.ui.screens.CartScreen
import com.example.shoppiapp.ui.screens.FeedScreen
import com.example.shoppiapp.ui.screens.LoginScreen
import com.example.shoppiapp.ui.screens.OrdersScreen
import com.example.shoppiapp.ui.screens.ProfileScreen
import com.example.shoppiapp.ui.screens.RegisterScreen
import com.example.shoppiapp.ui.state.AppScreen
import com.example.shoppiapp.ui.state.ShoppiViewModel
import com.example.shoppiapp.ui.theme.ChristmasGreen
import com.example.shoppiapp.ui.theme.DarkCocoa
import com.example.shoppiapp.ui.theme.HolidayYellow
import com.example.shoppiapp.ui.theme.SnowWhite
import com.example.shoppiapp.ui.theme.ShoppiappTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ShoppiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShoppiappTheme {
                ShoppiApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ShoppiApp(viewModel: ShoppiViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshOrders()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.transientMessage) {
        val message = uiState.transientMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeTransientMessage()
    }

    val handleBack = uiState.screen == AppScreen.CART ||
        uiState.screen == AppScreen.ORDERS ||
        uiState.screen == AppScreen.PROFILE ||
        (uiState.screen == AppScreen.REGISTER && uiState.registeredUsers.isNotEmpty()) ||
        (uiState.screen == AppScreen.FEED && uiState.isSearchOpen)

    BackHandler(enabled = handleBack) {
        viewModel.navigateBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState.screen) {
            AppScreen.LOADING -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SnowWhite),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ChristmasGreen)
                }
            }

            AppScreen.REGISTER -> {
                RegisterScreen(
                    validation = uiState.registrationValidation,
                    generalError = uiState.authErrorMessage,
                    hasExistingAccounts = uiState.registeredUsers.isNotEmpty(),
                    isBusy = uiState.isBusy,
                    onRegister = viewModel::registerAccount,
                    onBackToLogin = viewModel::backToLogin,
                    onFieldEdited = viewModel::clearRegistrationError
                )
            }

            AppScreen.LOGIN -> {
                LoginScreen(
                    registeredUsers = uiState.registeredUsers,
                    selectedUser = uiState.selectedLoginUser,
                    bannerMessage = uiState.authBannerMessage,
                    errorMessage = uiState.authErrorMessage,
                    isBusy = uiState.isBusy,
                    onSelectAccount = viewModel::selectLoginUser,
                    onLogin = viewModel::login,
                    onCreateAccount = viewModel::openCreateAccount
                )
            }

            AppScreen.FEED -> {
                FeedScreen(
                    uiState = uiState,
                    onHomeFeedClick = { viewModel.openFeed(resetFilters = true) },
                    onToggleSearch = viewModel::toggleSearch,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onSelectCategory = viewModel::selectCategory,
                    onAddProductToCart = viewModel::addProductToCart,
                    onOpenCart = viewModel::openCart,
                    onOpenOrders = viewModel::openOrders,
                    onOpenProfile = viewModel::openProfile,
                    onLogout = viewModel::logout
                )
            }

            AppScreen.CART -> {
                CartScreen(
                    cartLines = uiState.cartLines,
                    totalUnits = uiState.totalCartUnits,
                    subtotalCents = uiState.totalCartCents,
                    discountCents = uiState.cartDiscountCents,
                    finalTotalCents = uiState.finalCartTotalCents,
                    couponInput = uiState.couponInput,
                    couponEvaluation = uiState.activeCouponEvaluation,
                    isBusy = uiState.isBusy,
                    onBack = { viewModel.openFeed(resetFilters = false) },
                    onDecrement = viewModel::decrementCartItem,
                    onRemoveLine = viewModel::removeCartItem,
                    onCouponInputChange = viewModel::updateCouponInput,
                    onApplyCoupon = viewModel::applyCoupon,
                    onCheckout = viewModel::checkout
                )
            }

            AppScreen.ORDERS -> {
                OrdersScreen(
                    orders = uiState.orders,
                    onBack = { viewModel.openFeed(resetFilters = false) },
                    onRefreshOrders = viewModel::refreshOrders,
                    onCancelOrder = viewModel::cancelOrder
                )
            }

            AppScreen.PROFILE -> {
                val activeUser = uiState.currentUser
                if (activeUser != null) {
                    ProfileScreen(
                        user = activeUser,
                        validation = uiState.profileValidation,
                        generalError = uiState.profileErrorMessage,
                        isBusy = uiState.isBusy,
                        onBack = { viewModel.openFeed(resetFilters = false) },
                        onSaveProfile = viewModel::updateProfile,
                        onFieldEdited = viewModel::clearProfileError
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = HolidayYellow,
                contentColor = DarkCocoa
            )
        }
    }
}
