package com.shopwin.ecommerce.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shopwin.ecommerce.model.Product
import com.shopwin.ecommerce.model.ProductFilter
import com.shopwin.ecommerce.model.ShopwinConstants
import com.shopwin.ecommerce.model.SortOption
import com.shopwin.ecommerce.ui.theme.ShopwinGold
import com.shopwin.ecommerce.ui.theme.ShopwinGoldBg
import com.shopwin.ecommerce.ui.theme.ShopwinGreen
import com.shopwin.ecommerce.ui.theme.ShopwinGreenBg
import com.shopwin.ecommerce.ui.theme.ShopwinInk
import com.shopwin.ecommerce.ui.theme.ShopwinMuted
import com.shopwin.ecommerce.ui.theme.ShopwinOrange
import com.shopwin.ecommerce.ui.theme.ShopwinPurple
import com.shopwin.ecommerce.ui.theme.ShopwinRed
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    currentFilter: ProductFilter,
    onApply: (ProductFilter) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var priceRange by remember(currentFilter) { mutableStateOf(currentFilter.minPrice..currentFilter.maxPrice) }
    var selectedCountries by remember(currentFilter) { mutableStateOf(currentFilter.selectedCountries) }
    var minProfit by remember(currentFilter) { mutableIntStateOf(currentFilter.minProfitPercent) }
    var platform by remember(currentFilter) { mutableStateOf(currentFilter.platform) }
    var sortOption by remember(currentFilter) { mutableStateOf(currentFilter.sortOption) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filtros avanzados", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = ShopwinInk)
                TextButton(onClick = {
                    onReset()
                    onDismiss()
                }) {
                    Text("Limpiar todo", color = ShopwinRed, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Rango de precios
            Text(
                text = "Rango de precio de venta: $${priceRange.start.toInt()} - $${if (priceRange.endInclusive >= 150f) "150+" else priceRange.endInclusive.toInt()}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ShopwinInk
            )
            RangeSlider(
                value = priceRange,
                onValueChange = { priceRange = it },
                valueRange = 0f..150f,
                colors = SliderDefaults.colors(
                    thumbColor = ShopwinRed,
                    activeTrackColor = ShopwinRed
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Paises donde mas se vende
            Text(
                text = "Países donde más se vende",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ShopwinInk
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShopwinConstants.COUNTRIES.forEach { country ->
                    val selected = country.code in selectedCountries
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedCountries = if (selected) {
                                selectedCountries - country.code
                            } else {
                                selectedCountries + country.code
                            }
                        },
                        label = { Text("${country.flag} ${country.code}", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ShopwinRed.copy(alpha = 0.14f),
                            selectedLabelColor = ShopwinRed
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Margen minimo de beneficio
            Text(
                text = "Margen de beneficio mínimo",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ShopwinInk
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Cualquiera", 50 to "+50%", 65 to "+65%", 75 to "+75%").forEach { (pct, label) ->
                    FilterChip(
                        selected = minProfit == pct,
                        onClick = { minProfit = pct },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ShopwinGreenBg,
                            selectedLabelColor = ShopwinGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Plataforma / Fuente
            Text(
                text = "Plataforma de tendencia",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ShopwinInk
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShopwinConstants.PLATFORMS.forEach { plat ->
                    FilterChip(
                        selected = platform == plat,
                        onClick = { platform = plat },
                        label = { Text(plat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ShopwinRed.copy(alpha = 0.14f),
                            selectedLabelColor = ShopwinRed
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Ordenar por
            Text(
                text = "Ordenar resultados por",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ShopwinInk
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SortOption.entries.forEach { option ->
                    FilterChip(
                        selected = sortOption == option,
                        onClick = { sortOption = option },
                        label = { Text(option.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ShopwinInk,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    onApply(
                        currentFilter.copy(
                            minPrice = priceRange.start,
                            maxPrice = priceRange.endInclusive,
                            selectedCountries = selectedCountries,
                            minProfitPercent = minProfit,
                            platform = platform,
                            sortOption = sortOption
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ShopwinRed)
            ) {
                Text("Aplicar filtros", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailSheet(
    product: Product,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF3F4F6))
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Surface(
                    color = if (product.isExclusive) ShopwinPurple else ShopwinRed,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = product.viralBadge.ifBlank { product.sourcePlatform },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = Color(0xFFF3F4F6), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = product.category,
                        color = ShopwinInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = product.sourcePlatform,
                        color = ShopwinOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = ShopwinInk,
                lineHeight = 25.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.description,
                color = ShopwinMuted,
                fontSize = 13.5.sp,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Panel de rentabilidad Ecommerce
            Surface(
                color = Color(0xFFF9FAFB),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricCol("Coste prov.", String.format(Locale.US, "$%.2f", product.supplierPrice), ShopwinInk)
                    MetricCol("PVP sugerido", String.format(Locale.US, "$%.2f", product.suggestedPrice), ShopwinRed)
                    MetricCol("Beneficio", String.format(Locale.US, "+$%.2f", product.profitMargin), ShopwinGreen)
                    MetricCol("Margen", "${product.profitPercent}%", ShopwinGreen)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Indicador de tendencia y demanda diaria
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = ShopwinRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Índice ganador: ${product.trendScore}/100", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Text(
                    text = "+${product.dailyOrders} pedidos/día • ${formatOrders(product.ordersCount)} totales",
                    color = ShopwinMuted,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (product.trendScore / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = ShopwinRed,
                trackColor = Color(0xFFE5E7EB)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Paises top
            Text("Top países con más ventas", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ShopwinInk)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                product.topCountries.forEach { code ->
                    val option = ShopwinConstants.COUNTRIES.firstOrNull { it.code == code }
                    Surface(color = Color(0xFFF3F4F6), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "${option?.flag ?: "🌍"} ${option?.name ?: code}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (product.adAngle.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = ShopwinGoldBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "💡 Ángulo de venta / Marketing sugerido",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = Color(0xFF92400E)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = product.adAngle,
                            fontSize = 12.5.sp,
                            color = ShopwinInk,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = Color(0xFFE5E7EB))
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleFavorite,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) ShopwinRed else ShopwinInk
                    )
                }

                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Producto ganador en SHOPWIN: ${product.title} | Beneficio +$${product.profitMargin} (${product.profitPercent}%) | ${product.supplierUrl}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Compartir producto ganador"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir")
                }

                Button(
                    onClick = {
                        if (product.supplierUrl.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(product.supplierUrl)))
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShopwinRed)
                ) {
                    Text("Buscar proveedor", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MetricCol(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = ShopwinMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = color)
    }
}

/**
 * Dialogo para conseguir monedas voluntariamente mediante Anuncio Bonificado (Rewarded Ad).
 */
@Composable
fun CoinsRewardDialog(
    coins: Int,
    onWatchRewardedAd: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.MonetizationOn,
                contentDescription = null,
                tint = ShopwinGold,
                modifier = Modifier.size(38.dp)
            )
        },
        title = {
            Text(
                text = "Tus Monedas SHOPWIN",
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = ShopwinGoldBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Saldo actual: $coins monedas",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF92400E),
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Canjea tus monedas en la Ruleta Superior (${ShopwinConstants.ROULETTE_COST_COINS} monedas por giro) para desbloquear productos ganadores exclusivos que no aparecen en la página principal.",
                    textAlign = TextAlign.Center,
                    color = ShopwinMuted,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Puedes elegir ver un anuncio bonificado a pantalla completa para recibir +${ShopwinConstants.REWARDED_AD_COINS} monedas al instante.",
                    textAlign = TextAlign.Center,
                    color = ShopwinInk,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onWatchRewardedAd,
                colors = ButtonDefaults.buttonColors(containerColor = ShopwinOrange)
            ) {
                Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ver anuncio (+${ShopwinConstants.REWARDED_AD_COINS} 🪙)", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Ahora no", color = ShopwinMuted)
            }
        }
    )
}
