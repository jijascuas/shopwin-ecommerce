package com.shopwin.ecommerce.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shopwin.ecommerce.ads.AdMobAnchoredBanner
import com.shopwin.ecommerce.model.ShopwinConstants
import com.shopwin.ecommerce.ui.components.CoinsRewardDialog
import com.shopwin.ecommerce.ui.components.FilterBottomSheet
import com.shopwin.ecommerce.ui.components.ProductCard
import com.shopwin.ecommerce.ui.components.ProductDetailSheet
import com.shopwin.ecommerce.ui.components.RouletteConfirmDialog
import com.shopwin.ecommerce.ui.components.RouletteWheelDialog
import com.shopwin.ecommerce.ui.components.TopRouletteBanner
import com.shopwin.ecommerce.ui.theme.ShopwinCanvas
import com.shopwin.ecommerce.ui.theme.ShopwinGold
import com.shopwin.ecommerce.ui.theme.ShopwinGoldBg
import com.shopwin.ecommerce.ui.theme.ShopwinInk
import com.shopwin.ecommerce.ui.theme.ShopwinMuted
import com.shopwin.ecommerce.ui.theme.ShopwinPurple
import com.shopwin.ecommerce.ui.theme.ShopwinRed

@Composable
fun ShopwinApp(viewModel: ShopwinViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = ShopwinCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ShopwinTopBar(
                coins = state.coins,
                countdown = state.countdownLabel,
                onCoinsClick = { viewModel.setShowCoinsDialog(true) },
                onRefreshClick = { viewModel.refreshCatalog() }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = state.selectedTab == ShopwinTab.HOME,
                        onClick = { viewModel.selectTab(ShopwinTab.HOME) },
                        icon = { Icon(Icons.Default.Storefront, contentDescription = "Escaparate") },
                        label = { Text("Ganadores", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ShopwinRed,
                            selectedTextColor = ShopwinRed,
                            indicatorColor = ShopwinRed.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == ShopwinTab.FAVORITES,
                        onClick = { viewModel.selectTab(ShopwinTab.FAVORITES) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (state.favorites.isNotEmpty()) {
                                        Badge(containerColor = ShopwinRed) {
                                            Text(state.favorites.size.toString(), color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = "Favoritos")
                            }
                        },
                        label = { Text("Favoritos", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ShopwinRed,
                            selectedTextColor = ShopwinRed,
                            indicatorColor = ShopwinRed.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == ShopwinTab.EXCLUSIVES,
                        onClick = { viewModel.selectTab(ShopwinTab.EXCLUSIVES) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (state.unlockedExclusives.isNotEmpty()) {
                                        Badge(containerColor = ShopwinPurple) {
                                            Text(state.unlockedExclusives.size.toString(), color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Exclusivos")
                            }
                        },
                        label = { Text("Exclusivos", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ShopwinPurple,
                            selectedTextColor = ShopwinPurple,
                            indicatorColor = ShopwinPurple.copy(alpha = 0.12f)
                        )
                    )
                }

                // Margen inferior permanentemente anclado para el anuncio Banner de AdMob
                AdMobAnchoredBanner()
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.selectedTab) {
                ShopwinTab.HOME -> HomeShowcaseContent(
                    state = state,
                    viewModel = viewModel,
                    activity = activity
                )
                ShopwinTab.FAVORITES -> SavedProductsContent(
                    title = "Tus Productos Favoritos",
                    subtitle = "Guardados de forma permanente: nunca se pierden con la actualización diaria de 24h.",
                    emptyMessage = "Pulsa el corazón ❤️ en cualquier producto ganador o exclusivo para guardarlo aquí.",
                    products = state.favorites,
                    favoriteIds = state.favoriteIds,
                    onProductClick = { viewModel.openProduct(it, fromMainScreen = false, activity = activity) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) }
                )
                ShopwinTab.EXCLUSIVES -> SavedProductsContent(
                    title = "Exclusivos de la Ruleta",
                    subtitle = "Productos ganadores ocultos que has desbloqueado canjeando monedas.",
                    emptyMessage = "Aún no has desbloqueado productos exclusivos. Gira la Ruleta en la pantalla principal para revelar 1 ganador oculto.",
                    products = state.unlockedExclusives,
                    favoriteIds = state.favoriteIds,
                    onProductClick = { viewModel.openProduct(it, fromMainScreen = false, activity = activity) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) }
                )
            }
        }
    }

    // --- Modales y Bottom Sheets ---

    if (state.showFilterSheet) {
        FilterBottomSheet(
            currentFilter = state.filter,
            onApply = { viewModel.updateFilter(it) },
            onReset = { viewModel.resetFilters() },
            onDismiss = { viewModel.setShowFilterSheet(false) }
        )
    }

    if (state.showCoinsDialog) {
        CoinsRewardDialog(
            coins = state.coins,
            onWatchRewardedAd = { viewModel.watchRewardedAdForCoins(activity) },
            onDismiss = { viewModel.setShowCoinsDialog(false) }
        )
    }

    if (state.showRouletteConfirmDialog) {
        RouletteConfirmDialog(
            coins = state.coins,
            onConfirmSpin = { viewModel.confirmAndSpinRoulette() },
            onWatchAdForCoins = {
                viewModel.dismissRouletteConfirm()
                viewModel.setShowCoinsDialog(true)
            },
            onDismiss = { viewModel.dismissRouletteConfirm() }
        )
    }

    if (state.showRouletteWheelDialog) {
        RouletteWheelDialog(
            isSpinning = state.isRouletteSpinning,
            prize = state.roulettePrize,
            isFavorite = state.roulettePrize?.id in state.favoriteIds,
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onOpenDetail = { viewModel.openWonExclusiveDetail() },
            onDismiss = { viewModel.closeRouletteWheelDialog() }
        )
    }

    state.selectedProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            isFavorite = product.id in state.favoriteIds,
            onToggleFavorite = { viewModel.toggleFavorite(product) },
            onDismiss = { viewModel.closeProductDetail() }
        )
    }
}

@Composable
private fun ShopwinTopBar(
    coins: Int,
    countdown: String,
    onCoinsClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SHOP",
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        color = ShopwinInk,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "WIN",
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        color = ShopwinRed,
                        letterSpacing = (-0.5).sp
                    )
                }
                Text(
                    text = "Actualiza en $countdown • Acceso anónimo",
                    fontSize = 10.5.sp,
                    color = ShopwinMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onRefreshClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar productos",
                        tint = ShopwinMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                // Contador de monedas clickable -> abre Anuncio Bonificado
                Surface(
                    color = ShopwinGoldBg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.clickable(onClick = onCoinsClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Monedas",
                            tint = ShopwinGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = coins.toString(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = ShopwinInk
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(ShopwinRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Ganar monedas",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeShowcaseContent(
    state: ShopwinUiState,
    viewModel: ShopwinViewModel,
    activity: Activity?
) {
    if (state.isLoading && state.catalog.products.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ShopwinRed)
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Ruleta superior para productos exclusivos
        item(span = { GridItemSpan(2) }) {
            TopRouletteBanner(
                hiddenExclusivesCount = state.catalog.exclusiveProducts.size,
                coins = state.coins,
                onClick = { viewModel.onRouletteBannerClicked() }
            )
        }

        // 2. Barra de busqueda + Boton de filtros avanzados
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.filter.query,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Buscar ganadores, nichos...", fontSize = 13.sp, color = ShopwinMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ShopwinMuted) },
                    trailingIcon = {
                        if (state.filter.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Borrar", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ShopwinRed,
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = if (state.filter.activeFilterCount > 0) ShopwinRed else Color.White,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .clickable { viewModel.setShowFilterSheet(true) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        BadgedBox(
                            badge = {
                                if (state.filter.activeFilterCount > 0) {
                                    Badge(containerColor = ShopwinGold) {
                                        Text(state.filter.activeFilterCount.toString(), color = ShopwinInk)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filtros",
                                tint = if (state.filter.activeFilterCount > 0) Color.White else ShopwinInk
                            )
                        }
                    }
                }
            }
        }

        // 3. Chips de categorias horizontales estilo AliExpress
        item(span = { GridItemSpan(2) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ShopwinConstants.CATEGORIES) { cat ->
                    val selected = state.filter.category == cat
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectCategory(cat) },
                        label = {
                            Text(
                                text = cat,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = ShopwinRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // 4. Encabezado de resultados del dia
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔥 Top Ganadores Hoy (${state.filteredProducts.size})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = ShopwinInk
                )
                Text(
                    text = state.syncSourceLabel,
                    fontSize = 11.sp,
                    color = ShopwinMuted
                )
            }
        }

        // 5. Grid de productos
        if (state.filteredProducts.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No hay productos con esos filtros", fontWeight = FontWeight.Bold, color = ShopwinInk)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Prueba a ampliar el rango de precio o cambiar los países.",
                        color = ShopwinMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(state.filteredProducts, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    isFavorite = product.id in state.favoriteIds,
                    onClick = { viewModel.openProduct(product, fromMainScreen = true, activity = activity) },
                    onToggleFavorite = { viewModel.toggleFavorite(product) }
                )
            }
        }
    }
}

@Composable
private fun SavedProductsContent(
    title: String,
    subtitle: String,
    emptyMessage: String,
    products: List<com.shopwin.ecommerce.model.Product>,
    favoriteIds: Set<String>,
    onProductClick: (com.shopwin.ecommerce.model.Product) -> Unit,
    onToggleFavorite: (com.shopwin.ecommerce.model.Product) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = ShopwinInk)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, fontSize = 12.5.sp, color = ShopwinMuted)
            }
        }

        if (products.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp)
                ) {
                    Text(
                        text = emptyMessage,
                        color = ShopwinMuted,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    isFavorite = product.id in favoriteIds,
                    onClick = { onProductClick(product) },
                    onToggleFavorite = { onToggleFavorite(product) }
                )
            }
        }
    }
}
