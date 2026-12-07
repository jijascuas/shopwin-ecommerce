package com.shopwin.ecommerce.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Store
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shopwin.ecommerce.model.Product
import com.shopwin.ecommerce.model.ProductFilter
import com.shopwin.ecommerce.model.ShopwinConstants
import com.shopwin.ecommerce.model.SortOption
import com.shopwin.ecommerce.model.SupplierOffer
import com.shopwin.ecommerce.ui.i18n.AppStrings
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
    userCountry: String,
    strings: AppStrings,
    onApply: (ProductFilter) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var priceRange by remember(currentFilter) { mutableStateOf(currentFilter.minPrice..currentFilter.maxPrice) }
    var selectedCountries by remember(currentFilter) { mutableStateOf(currentFilter.selectedCountries) }
    var minProfit by remember(currentFilter) { mutableIntStateOf(currentFilter.minProfitPercent) }
    var platform by remember(currentFilter) { mutableStateOf(currentFilter.platform) }
    var onlyLocalWh by remember(currentFilter) { mutableStateOf(currentFilter.onlyLocalWarehouse) }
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
                Text(strings.filtersTitle, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = ShopwinInk)
                TextButton(onClick = {
                    onReset()
                    onDismiss()
                }) {
                    Text(strings.clearAll, color = ShopwinRed, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Filtro rapido de almacen local en el pais del usuario
            FilterChip(
                selected = onlyLocalWh,
                onClick = { onlyLocalWh = !onlyLocalWh },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = "${strings.localWarehouseOnly} (${ShopwinConstants.countryFlag(userCountry)} ${ShopwinConstants.countryName(userCountry)})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFE0F2FE),
                    selectedLabelColor = Color(0xFF0369A1),
                    selectedLeadingIconColor = Color(0xFF0369A1)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${strings.priceRange}: $${priceRange.start.toInt()} - $${if (priceRange.endInclusive >= 150f) "150+" else priceRange.endInclusive.toInt()}",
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

            Text(strings.topSellingCountries, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ShopwinInk)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShopwinConstants.COUNTRIES.take(12).forEach { country ->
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

            Spacer(modifier = Modifier.height(14.dp))

            Text(strings.minMargin, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ShopwinInk)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "0%+", 50 to "+50%", 65 to "+65%", 75 to "+75%").forEach { (pct, label) ->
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

            Spacer(modifier = Modifier.height(14.dp))

            Text(strings.platformLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ShopwinInk)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShopwinConstants.PLATFORMS.forEach { plat ->
                    FilterChip(
                        selected = platform == plat,
                        onClick = { platform = plat },
                        label = { Text(plat, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ShopwinRed.copy(alpha = 0.14f),
                            selectedLabelColor = ShopwinRed
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(strings.sortBy, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ShopwinInk)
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
                            onlyLocalWarehouse = onlyLocalWh,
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
                Text(strings.applyFilters, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailSheet(
    product: Product,
    userCountry: String,
    strings: AppStrings,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenSupplierInApp: (SupplierOffer) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSupplierDropdown by remember(product.id) { mutableStateOf(false) }
    var prioritizeCountry by remember(product.id) { mutableStateOf(true) }

    val offers = remember(product, userCountry, prioritizeCountry) {
        product.sortedOffersForCountry(userCountry, prioritizeCountry)
    }
    val rankedCountries = remember(product) { product.rankedCountries() }
    val hasLocalWh = product.hasLocalWarehouse(userCountry)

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
                    .height(210.dp)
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

            Spacer(modifier = Modifier.height(12.dp))

            if (hasLocalWh) {
                Surface(
                    color = Color(0xFFE0F2FE),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = Color(0xFF0369A1),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📦 ${strings.warehouseLabel(ShopwinConstants.countryName(userCountry))} • Entrega rápida sin aranceles",
                            color = Color(0xFF0369A1),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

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
                        text = "${offers.size} tiendas",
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
                fontSize = 19.sp,
                color = ShopwinInk,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = product.description,
                color = ShopwinMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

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
                    MetricCol(strings.costLabel, String.format(Locale.US, "$%.2f", product.supplierPrice), ShopwinInk)
                    MetricCol("PVP", String.format(Locale.US, "$%.2f", product.suggestedPrice), ShopwinRed)
                    MetricCol(strings.profitLabel, String.format(Locale.US, "+$%.2f", product.profitMargin), ShopwinGreen)
                    MetricCol("Margen", "${product.profitPercent}%", ShopwinGreen)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = ShopwinRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Score: ${product.trendScore}/100", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Text(
                    text = "+${product.dailyOrders}/día • ${formatOrders(product.ordersCount)}",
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

            // Paises ordenados estrictamente de MAS compras a MENOS compras
            Text(strings.countriesRankedTitle, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ShopwinInk)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rankedCountries.forEachIndexed { idx, cs ->
                    Surface(
                        color = if (idx == 0) Color(0xFFFFEFEF) else Color(0xFFF3F4F6),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${idx + 1}º ${ShopwinConstants.countryFlag(cs.code)} ${ShopwinConstants.countryName(cs.code)} (${cs.sharePercent}%)",
                            fontSize = 11.5.sp,
                            fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                            color = if (idx == 0) ShopwinRed else ShopwinInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Webs donde se puede comprar el producto con etiquetas B2B / Sourcing directo
            Text(strings.availableStoresTitle, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ShopwinInk)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                offers.forEach { offer ->
                    Surface(
                        color = if (offer.isB2B) Color(0xFFF3E8FF) else Color(0xFFF3F4F6),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { onOpenSupplierInApp(offer) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${offer.storeName} • $${String.format(Locale.US, "%.2f", offer.price)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ShopwinInk
                            )
                            if (offer.isB2B && offer.b2bLabel.isNotBlank()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "(${offer.b2bLabel})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ShopwinPurple
                                )
                            }
                        }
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
                            text = "💡 Ángulo de venta / Marketing",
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

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFE5E7EB))
            Spacer(modifier = Modifier.height(14.dp))

            // Botones principales: Favorito, Compartir y Boton rojo "Buscar proveedor" (abre desplegable)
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
                                "SHOPWIN: ${product.title} | +$${product.profitMargin} (${product.profitPercent}%)"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "SHOPWIN"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }

                Button(
                    onClick = { showSupplierDropdown = !showSupplierDropdown },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShopwinRed)
                ) {
                    Text(strings.findSupplier, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (showSupplierDropdown) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Desplegable de TODAS las tiendas online ordenadas por conveniencia para el pais y precio
            if (showSupplierDropdown) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = Color(0xFFF9FAFB),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = strings.supplierModalTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = ShopwinInk
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prioritizeCountry,
                                onClick = { prioritizeCountry = true },
                                label = {
                                    Text(
                                        "${ShopwinConstants.countryFlag(userCountry)} ${strings.sortByCountryBest}",
                                        fontSize = 11.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ShopwinRed.copy(alpha = 0.14f),
                                    selectedLabelColor = ShopwinRed
                                )
                            )
                            FilterChip(
                                selected = !prioritizeCountry,
                                onClick = { prioritizeCountry = false },
                                label = { Text(strings.sortByCheapest, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ShopwinGreenBg,
                                    selectedLabelColor = ShopwinGreen
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        offers.forEachIndexed { index, offer ->
                            val hasLocal = offer.warehouseCountries.any { it.equals(userCountry, true) }
                            val isStrongLocal = offer.strongCountries.any { it.equals(userCountry, true) }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (index == 0) 1.5.dp else 1.dp,
                                    color = if (index == 0) ShopwinRed else Color(0xFFE5E7EB)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { onOpenSupplierInApp(offer) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Store,
                                                contentDescription = null,
                                                tint = if (offer.isB2B) ShopwinPurple else ShopwinRed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = offer.storeName,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = ShopwinInk
                                            )
                                            if (offer.isB2B && offer.b2bLabel.isNotBlank()) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = Color(0xFFF3E8FF),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = offer.b2bLabel,
                                                        color = ShopwinPurple,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.5.sp,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(3.dp))

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (hasLocal) {
                                                Text(
                                                    text = "📦 Almacén ${ShopwinConstants.countryFlag(userCountry)}",
                                                    color = Color(0xFF0369A1),
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            } else if (isStrongLocal) {
                                                Text(
                                                    text = "⭐ Top en ${userCountry}",
                                                    color = ShopwinOrange,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Text(
                                                text = if (offer.isB2B) "MOQ ${offer.minOrderQty} uds • ${offer.shippingEstimate}" else offer.shippingEstimate,
                                                color = ShopwinMuted,
                                                fontSize = 10.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = String.format(Locale.US, "$%.2f", offer.price),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp,
                                            color = if (index == 0) ShopwinGreen else ShopwinInk
                                        )
                                        if (index == 0) {
                                            Text(
                                                text = "Mejor opción",
                                                color = ShopwinGreen,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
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
                    text = "Canjea tus monedas en la Ruleta Superior (${ShopwinConstants.ROULETTE_COST_COINS} monedas por giro) para desbloquear productos ganadores exclusivos.",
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

@Composable
fun LanguageSelectorDialog(
    currentLanguage: String,
    title: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(title, fontWeight = FontWeight.ExtraBold, color = ShopwinInk) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(ShopwinConstants.LANGUAGES) { lang ->
                    val selected = lang.code.equals(currentLanguage, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) ShopwinRed.copy(alpha = 0.1f) else Color.Transparent)
                            .clickable { onSelect(lang.code) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${lang.flag}  ${lang.nativeName}",
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ShopwinRed else ShopwinInk,
                            fontSize = 14.sp
                        )
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = ShopwinRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = ShopwinMuted)
            }
        }
    )
}

@Composable
fun CountrySelectorDialog(
    currentCountry: String,
    title: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(title, fontWeight = FontWeight.ExtraBold, color = ShopwinInk) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(ShopwinConstants.COUNTRIES) { country ->
                    val selected = country.code.equals(currentCountry, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0xFFE0F2FE) else Color.Transparent)
                            .clickable { onSelect(country.code) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${country.flag}  ${country.name} (${country.code})",
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color(0xFF0369A1) else ShopwinInk,
                            fontSize = 14.sp
                        )
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF0369A1), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = ShopwinMuted)
            }
        }
    )
}
