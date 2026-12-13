package com.example.shoppiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.shoppiapp.domain.formatting.CurrencyFormatter
import com.example.shoppiapp.domain.model.CartLine
import com.example.shoppiapp.domain.model.CouponEvaluation
import com.example.shoppiapp.domain.model.DeliveryMethod
import com.example.shoppiapp.ui.components.AppIcons
import com.example.shoppiapp.ui.components.AssetImage
import com.example.shoppiapp.ui.components.CandyCaneStripe
import com.example.shoppiapp.ui.components.ResponsiveButtonText
import com.example.shoppiapp.ui.theme.AccentRed
import com.example.shoppiapp.ui.theme.ChristmasGreen
import com.example.shoppiapp.ui.theme.DarkCocoa
import com.example.shoppiapp.ui.theme.DeepRed
import com.example.shoppiapp.ui.theme.HolidayYellow
import com.example.shoppiapp.ui.theme.SnowWhite
import com.example.shoppiapp.ui.theme.WarmGold

@Composable
fun CartScreen(
    cartLines: List<CartLine>,
    totalUnits: Int,
    subtotalCents: Long,
    discountCents: Long,
    finalTotalCents: Long,
    couponInput: String,
    couponEvaluation: CouponEvaluation?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onDecrement: (productId: String) -> Unit,
    onRemoveLine: (productId: String) -> Unit,
    onCouponInputChange: (String) -> Unit,
    onApplyCoupon: () -> Unit,
    onCheckout: (DeliveryMethod) -> Unit
) {
    val canCheckout = cartLines.isNotEmpty() && !isBusy

    Scaffold(
        containerColor = SnowWhite,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                SubScreenTopBar(
                    title = "Mi Carrito",
                    onBack = onBack
                )
                CandyCaneStripe(height = 6.dp)
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SnowWhite)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                HorizontalDivider(color = WarmGold, thickness = 2.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (cartLines.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Ingresar cupón:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkCocoa
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = onCouponInputChange,
                                    placeholder = { Text("Código de cupón", color = DarkCocoa) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Done
                                    ),
                                    colors = christmasTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = onApplyCoupon,
                                    enabled = couponInput.isNotBlank() && !isBusy,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WarmGold,
                                        contentColor = SnowWhite,
                                        disabledContainerColor = HolidayYellow,
                                        disabledContentColor = DarkCocoa
                                    ),
                                    modifier = Modifier.heightIn(min = 54.dp)
                                ) {
                                    ResponsiveButtonText(
                                        text = "Aplicar",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            if (couponEvaluation != null) {
                                Text(
                                    text = couponEvaluation.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (couponEvaluation.isValid) ChristmasGreen else AccentRed
                                )
                            }
                        }

                        HorizontalDivider(color = WarmGold, thickness = 1.dp)
                    }

                    if (discountCents > 0L) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Subtotal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkCocoa
                            )
                            Text(
                                text = CurrencyFormatter.formatMxn(subtotalCents),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkCocoa
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val codeLabel = couponEvaluation?.coupon?.code.orEmpty()
                            val percentLabel = couponEvaluation?.coupon?.discountPercent ?: 0
                            Text(
                                text = "Descuento ($codeLabel -$percentLabel%)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepRed
                            )
                            Text(
                                text = "-${CurrencyFormatter.formatMxn(discountCents)}",
                                style = MaterialTheme.typography.bodyMedium,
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
                            text = "Total ($totalUnits artículos)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkCocoa
                        )
                        Text(
                            text = CurrencyFormatter.formatMxn(finalTotalCents),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ChristmasGreen
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onCheckout(DeliveryMethod.HOME_DELIVERY) },
                            enabled = canCheckout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChristmasGreen,
                                contentColor = SnowWhite,
                                disabledContainerColor = HolidayYellow,
                                disabledContentColor = WarmGold
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Home,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            ResponsiveButtonText(
                                text = "A domicilio",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = { onCheckout(DeliveryMethod.PICKUP) },
                            enabled = canCheckout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepRed,
                                contentColor = SnowWhite,
                                disabledContainerColor = HolidayYellow,
                                disabledContentColor = WarmGold
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Flag,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            ResponsiveButtonText(
                                text = "Pickup",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cartLines.isEmpty()) {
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
                            imageVector = AppIcons.ShoppingBasket,
                            contentDescription = null,
                            tint = DeepRed,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Tu carrito está vacío",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DarkCocoa
                        )
                        Text(
                            text = "Agrega productos desde el catálogo para hacer tu pedido.",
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
                            Text("Explorar catálogo")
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
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(SnowWhite)
            ) {
                items(items = cartLines, key = { it.product.id }) { line ->
                    CartLineCard(
                        line = line,
                        onDecrement = { onDecrement(line.product.id) },
                        onRemove = { onRemoveLine(line.product.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CartLineCard(
    line: CartLine,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SnowWhite),
        border = BorderStroke(1.5.dp, WarmGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AssetImage(
                assetPath = line.product.imageAssetPath,
                contentDescription = line.product.name,
                contentScale = ContentScale.Fit,
                targetWidthPx = 200,
                targetHeightPx = 200,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SnowWhite)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = line.product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkCocoa,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Unitario: ${CurrencyFormatter.formatMxn(line.product.priceCents)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkCocoa
                )
                Text(
                    text = "Cantidad: ${line.quantity} · Subtotal: ${CurrencyFormatter.formatMxn(line.subtotalCents)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ChristmasGreen
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(48.dp)
                        .background(HolidayYellow, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = AppIcons.Remove,
                        contentDescription = "Restar una unidad de ${line.product.name}",
                        tint = DeepRed
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(48.dp)
                        .background(AccentRed, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = AppIcons.Delete,
                        contentDescription = "Eliminar ${line.product.name} del carrito",
                        tint = SnowWhite
                    )
                }
            }
        }
    }
}

@Composable
internal fun SubScreenTopBar(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ChristmasGreen)
            .statusBarsPadding()
            .heightIn(min = 60.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = AppIcons.ArrowBack,
                contentDescription = "Volver al catálogo",
                tint = HolidayYellow
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = SnowWhite
        )
    }
}
