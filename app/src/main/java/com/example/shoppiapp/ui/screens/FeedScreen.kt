package com.example.shoppiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.R
import com.example.shoppiapp.domain.formatting.CurrencyFormatter
import com.example.shoppiapp.domain.model.Product
import com.example.shoppiapp.domain.model.ProductCategory
import com.example.shoppiapp.ui.components.AppIcons
import com.example.shoppiapp.ui.components.AssetImage
import com.example.shoppiapp.ui.components.CandyCaneStripe
import com.example.shoppiapp.ui.components.ResponsiveButtonText
import com.example.shoppiapp.ui.state.ShoppiUiState
import com.example.shoppiapp.ui.theme.AccentRed
import com.example.shoppiapp.ui.theme.ChristmasGreen
import com.example.shoppiapp.ui.theme.DarkCocoa
import com.example.shoppiapp.ui.theme.DeepRed
import com.example.shoppiapp.ui.theme.HolidayYellow
import com.example.shoppiapp.ui.theme.SnowWhite
import com.example.shoppiapp.ui.theme.WarmGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FeedScreen(
    uiState: ShoppiUiState,
    onHomeFeedClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (ProductCategory?) -> Unit,
    onAddProductToCart: (Product, Int) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = DarkCocoa.copy(alpha = 0.6f),
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SnowWhite,
                drawerContentColor = DarkCocoa
            ) {
                CandyCaneStripe(height = 8.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ChristmasGreen)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Shoppiapp",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(44.dp)
                    )
                    Text(
                        text = uiState.currentUser?.fullName.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = HolidayYellow
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Todos los productos", fontWeight = FontWeight.SemiBold) },
                    selected = uiState.selectedCategory == null,
                    onClick = {
                        onSelectCategory(null)
                        scope.launch { drawerState.close() }
                    },
                    colors = drawerItemColors(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                ProductCategory.entries.forEach { category ->
                    NavigationDrawerItem(
                        label = { Text(category.displayName) },
                        selected = uiState.selectedCategory == category,
                        onClick = {
                            onSelectCategory(category)
                            scope.launch { drawerState.close() }
                        },
                        colors = drawerItemColors(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                HorizontalDivider(
                    color = WarmGold,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = AppIcons.Person,
                            contentDescription = "Mis datos",
                            tint = ChristmasGreen
                        )
                    },
                    label = { Text("Mis datos", fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenProfile()
                    },
                    colors = drawerItemColors(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = AppIcons.Receipt,
                            contentDescription = "Mis pedidos",
                            tint = ChristmasGreen
                        )
                    },
                    label = { Text("Mis pedidos", fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenOrders()
                    },
                    colors = drawerItemColors(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = AppIcons.Logout,
                            contentDescription = "Cerrar sesión",
                            tint = AccentRed
                        )
                    },
                    label = { Text("Cerrar sesión", color = AccentRed, fontWeight = FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogout()
                    },
                    colors = drawerItemColors(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = SnowWhite,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    FeedTopBar(
                        onHomeFeedClick = onHomeFeedClick,
                        onSearchClick = onToggleSearch,
                        onMenuClick = { scope.launch { drawerState.open() } }
                    )
                    if (uiState.isSearchOpen) {
                        val searchFocusRequester = remember { FocusRequester() }
                        LaunchedEffect(Unit) {
                            searchFocusRequester.requestFocus()
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SnowWhite)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = { Text("Buscar producto...", color = DarkCocoa) },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = AppIcons.Search,
                                        contentDescription = "Buscar",
                                        tint = ChristmasGreen
                                    )
                                },
                                trailingIcon = {
                                    if (uiState.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchQueryChange("") }) {
                                            Icon(
                                                imageVector = AppIcons.Close,
                                                contentDescription = "Limpiar búsqueda",
                                                tint = AccentRed
                                            )
                                        }
                                    }
                                },
                                colors = christmasTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(searchFocusRequester)
                            )
                        }
                    }
                    CandyCaneStripe(height = 6.dp)
                }
            },
            bottomBar = {
                CartBottomBar(
                    totalUnits = uiState.totalCartUnits,
                    onClick = onOpenCart
                )
            }
        ) { innerPadding ->
            val displayedProducts = uiState.filteredProducts

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(SnowWhite)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "greeting") {
                    Text(
                        text = "Saludos, ${uiState.currentUser?.firstName.orEmpty()}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkCocoa
                    )
                }

                if (uiState.carouselAssets.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "carousel") {
                        PromoCarousel(assetPaths = uiState.carouselAssets)
                    }
                }

                if (uiState.selectedCategory != null) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "active_filter") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HolidayYellow, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Categoría: ${uiState.selectedCategory.displayName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkCocoa
                            )
                            OutlinedButton(
                                onClick = { onSelectCategory(null) },
                                border = BorderStroke(1.dp, DeepRed),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SnowWhite,
                                    contentColor = DeepRed
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("Ver todos", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                if (displayedProducts.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "empty_products") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = HolidayYellow),
                            border = BorderStroke(1.dp, WarmGold),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Producto no encontrado",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkCocoa
                                )
                                Text(
                                    text = "Prueba con otro nombre o vuelve a ver todo el catálogo.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkCocoa,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onHomeFeedClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChristmasGreen,
                                        contentColor = SnowWhite
                                    )
                                ) {
                                    Text("Mostrar todo")
                                }
                            }
                        }
                    }
                } else {
                    items(items = displayedProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onAddToCart = { qty -> onAddProductToCart(product, qty) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedTopBar(
    onHomeFeedClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ChristmasGreen)
            .statusBarsPadding()
            .height(60.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onSearchClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = AppIcons.Search,
                contentDescription = "Buscar productos",
                tint = HolidayYellow
            )
        }

        Box(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onHomeFeedClick)
                .semantics {
                    role = Role.Button
                    contentDescription = "Shoppiapp, volver al inicio"
                }
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(40.dp)
                    .width(140.dp)
            )
        }

        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = AppIcons.Menu,
                contentDescription = "Abrir menú de categorías",
                tint = SnowWhite
            )
        }
    }
}

@Composable
private fun PromoCarousel(assetPaths: List<String>) {
    val pagerState = rememberPagerState(pageCount = { assetPaths.size })

    LaunchedEffect(pagerState.settledPage, assetPaths.size) {
        if (assetPaths.size <= 1) return@LaunchedEffect
        delay(3_000L)
        if (!pagerState.isScrollInProgress) {
            val nextPage = (pagerState.currentPage + 1) % assetPaths.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(14.dp))
                .background(HolidayYellow)
        ) { page ->
            AssetImage(
                assetPath = assetPaths[page],
                contentDescription = "Promoción navideña ${page + 1}",
                contentScale = ContentScale.Crop,
                targetWidthPx = 900,
                targetHeightPx = 675,
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(assetPaths.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (isSelected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) DeepRed else HolidayYellow)
                )
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    onAddToCart: (Int) -> Unit
) {
    var selectedQty by rememberSaveable(product.id) { mutableIntStateOf(1) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SnowWhite),
        border = BorderStroke(1.5.dp, WarmGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssetImage(
                assetPath = product.imageAssetPath,
                contentDescription = product.name,
                contentScale = ContentScale.Fit,
                targetWidthPx = 320,
                targetHeightPx = 320,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SnowWhite)
            )

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DarkCocoa,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = CurrencyFormatter.formatMxn(product.priceCents),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ChristmasGreen
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HolidayYellow, RoundedCornerShape(10.dp))
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { if (selectedQty > 1) selectedQty -= 1 },
                    enabled = selectedQty > 1,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Remove,
                        contentDescription = "Reducir cantidad de ${product.name}",
                        tint = if (selectedQty > 1) DeepRed else WarmGold
                    )
                }

                Text(
                    text = selectedQty.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkCocoa
                )

                IconButton(
                    onClick = { selectedQty += 1 },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Add,
                        contentDescription = "Aumentar cantidad de ${product.name}",
                        tint = ChristmasGreen
                    )
                }
            }

            Button(
                onClick = { onAddToCart(selectedQty) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepRed,
                    contentColor = SnowWhite
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                ResponsiveButtonText(
                    text = "Añadir",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun CartBottomBar(
    totalUnits: Int,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = WarmGold, thickness = 2.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ChristmasGreen)
                .clickable(onClick = onClick)
                .semantics {
                    role = Role.Button
                    contentDescription = "Abrir Mi Carrito, $totalUnits artículos añadidos"
                }
                .navigationBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = AppIcons.ShoppingBasket,
                contentDescription = null,
                tint = HolidayYellow,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .background(HolidayYellow, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = totalUnits.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkCocoa
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            ResponsiveButtonText(
                text = "artículos añadidos",
                style = MaterialTheme.typography.titleMedium,
                color = SnowWhite
            )
        }
    }
}

@Composable
private fun drawerItemColors() = NavigationDrawerItemDefaults.colors(
    selectedContainerColor = HolidayYellow,
    selectedTextColor = DarkCocoa,
    selectedIconColor = DeepRed,
    unselectedContainerColor = SnowWhite,
    unselectedTextColor = DarkCocoa,
    unselectedIconColor = ChristmasGreen
)
