package com.example.shoppiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.domain.formatting.CurrencyFormatter
import com.example.shoppiapp.domain.formatting.OrderDateFormatter
import com.example.shoppiapp.domain.model.Order
import com.example.shoppiapp.domain.model.OrderStatus
import com.example.shoppiapp.ui.components.AppIcons
import com.example.shoppiapp.ui.components.CandyCaneStripe
import com.example.shoppiapp.ui.components.ResponsiveButtonText
import com.example.shoppiapp.ui.theme.AccentRed
import com.example.shoppiapp.ui.theme.ChristmasGreen
import com.example.shoppiapp.ui.theme.DarkCocoa
import com.example.shoppiapp.ui.theme.DeepRed
import com.example.shoppiapp.ui.theme.HolidayYellow
import com.example.shoppiapp.ui.theme.SnowWhite
import com.example.shoppiapp.ui.theme.WarmGold
import kotlinx.coroutines.delay

@Composable
fun OrdersScreen(
    orders: List<Order>,
    onBack: () -> Unit,
    onRefreshOrders: () -> Unit,
    onCancelOrder: (orderId: Long) -> Unit
) {
    LaunchedEffect(Unit) {
        onRefreshOrders()
        while (true) {
            delay(5_000L)
            onRefreshOrders()
        }
    }

    Scaffold(
        containerColor = SnowWhite,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                SubScreenTopBar(
                    title = "Mis pedidos",
                    onBack = onBack
                )
                CandyCaneStripe(height = 6.dp)
            }
        }
    ) { innerPadding ->
        if (orders.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = HolidayYellow),
                    border = BorderStroke(1.5.dp, WarmGold),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Receipt,
                            contentDescription = null,
                            tint = ChristmasGreen,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Aún no tienes pedidos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DarkCocoa
                        )
                        Text(
                            text = "Cuando confirmes una compra desde Mi Carrito, verás aquí el historial y su estado.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkCocoa,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChristmasGreen,
                                contentColor = SnowWhite
                            )
                        ) {
                            Text("Ir al catálogo")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = innerPadding.calculateTopPadding() + 14.dp,
                    bottom = innerPadding.calculateBottomPadding() + 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(SnowWhite)
                    .navigationBarsPadding()
            ) {
                items(items = orders, key = { it.id }) { order ->
                    OrderCard(
                        order = order,
                        onCancel = { onCancelOrder(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: Order,
    onCancel: () -> Unit
) {
    val (badgeBg, badgeText) = statusBadgeColors(order.status)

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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.orderNumber,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkCocoa
                )
                Box(
                    modifier = Modifier
                        .background(badgeBg, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = OrderDateFormatter.formatDateTime(order.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkCocoa
                )
                Text(
                    text = "Método: ${order.deliveryMethod.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepRed
                )
            }

            HorizontalDivider(color = WarmGold, thickness = 1.dp)

            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.quantity} × ${item.productName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkCocoa,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = CurrencyFormatter.formatMxn(item.subtotalCents),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkCocoa
                    )
                }
            }

            HorizontalDivider(color = WarmGold, thickness = 1.dp)

            if (order.discountCents > 0L && !order.couponCode.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Cupón (${order.couponCode})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepRed
                    )
                    Text(
                        text = "-${CurrencyFormatter.formatMxn(order.discountCents)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepRed
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total del pedido",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkCocoa
                )
                Text(
                    text = CurrencyFormatter.formatMxn(order.totalCents),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ChristmasGreen
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onCancel,
                enabled = order.canCancel,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentRed,
                    contentColor = SnowWhite,
                    disabledContainerColor = HolidayYellow,
                    disabledContentColor = WarmGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                ResponsiveButtonText(
                    text = "Cancelar pedido",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            val disabledReason = order.cancelDisabledReason
            if (disabledReason != null) {
                Text(
                    text = disabledReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkCocoa
                )
            }
        }
    }
}

private fun statusBadgeColors(status: OrderStatus): Pair<Color, Color> = when (status) {
    OrderStatus.PENDING -> HolidayYellow to DarkCocoa
    OrderStatus.ON_THE_WAY -> WarmGold to SnowWhite
    OrderStatus.READY_FOR_PICKUP -> WarmGold to SnowWhite
    OrderStatus.DELIVERED -> ChristmasGreen to SnowWhite
    OrderStatus.CANCELLED -> AccentRed to SnowWhite
}
