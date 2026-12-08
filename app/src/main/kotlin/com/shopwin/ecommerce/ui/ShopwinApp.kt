package com.shopwin.ecommerce.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Policy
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shopwin.ecommerce.BuildConfig
import com.shopwin.ecommerce.R
import com.shopwin.ecommerce.ads.AdMobAnchoredBanner
import com.shopwin.ecommerce.model.ShopwinConstants
import com.shopwin.ecommerce.ui.components.CoinsRewardDialog
import com.shopwin.ecommerce.ui.components.CountrySelectorDialog
import com.shopwin.ecommerce.ui.components.FilterBottomSheet
import com.shopwin.ecommerce.ui.components.LanguageSelectorDialog
import com.shopwin.ecommerce.ui.components.ProductCard
import com.shopwin.ecommerce.ui.components.ProductDetailSheet
import com.shopwin.ecommerce.ui.components.RouletteConfirmDialog
import com.shopwin.ecommerce.ui.components.RouletteWheelDialog
import com.shopwin.ecommerce.ui.components.SupplierWebViewDialog
import com.shopwin.ecommerce.ui.components.TopRouletteBanner
import com.shopwin.ecommerce.ui.i18n.AppStrings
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
    val strings = state.strings

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = ShopwinCanvas,
        // Letrero blanco con letras negras para maxima visibilidad
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Surface(
                    color = Color.White,
                    contentColor = Color.Black,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = data.visuals.message,
                        color = Color.Black,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp)
                    )
                }
            }
        },
        topBar = {
            ShopwinTopBar(
                coins = state.coins,
                countdown = state.countdownLabel,
                appLanguage = state.appLanguage,
                userCountry = state.userCountry,
                strings = strings,
                onLanguageClick = { viewModel.setShowLanguageDialog(true) },
                onCountryClick = { viewModel.setShowCountryDialog(true) },
                onCoinsClick = { viewModel.setShowCoinsDialog(true) },
                onPrivacyPolicyClick = { openPrivacyPolicy(context) }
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
                        icon = { Icon(Icons.Default.Storefront, contentDescription = strings.tabWinners) },
                        label = {
                            Text(
                                text = strings.tabWinners,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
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
                                Icon(Icons.Default.Favorite, contentDescription = strings.tabFavorites)
                            }
                        },
                        label = {
                            Text(
                                text = strings.tabFavorites,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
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
                                Icon(Icons.Default.AutoAwesome, contentDescription = strings.tabExclusives)
                            }
                        },
                        label = {
                            Text(
                                text = strings.tabExclusives,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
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
                    activity = activity,
                    onPrivacyPolicyClick = { openPrivacyPolicy(context) }
                )
                ShopwinTab.FAVORITES -> SavedProductsContent(
                    title = "${strings.favoritesTitle} (${state.favorites.size}/${ShopwinConstants.MAX_SAVED_PRODUCTS})",
                    subtitle = strings.favoritesSubtitle,
                    emptyMessage = strings.favoritesEmpty,
                    products = state.favorites,
                    userCountry = state.userCountry,
                    strings = strings,
                    favoriteIds = state.favoriteIds,
                    showFavoriteIcon = false,
                    onProductClick = { viewModel.openProduct(it, fromMainScreen = false, activity = activity) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onDeleteProduct = { viewModel.deleteFavorite(it) }
                )
                ShopwinTab.EXCLUSIVES -> SavedProductsContent(
                    title = "${strings.exclusivesTitle} (${state.unlockedExclusives.size}/${ShopwinConstants.MAX_SAVED_PRODUCTS})",
                    subtitle = strings.exclusivesSubtitle,
                    emptyMessage = strings.exclusivesEmpty,
                    products = state.unlockedExclusives,
                    userCountry = state.userCountry,
                    strings = strings,
                    favoriteIds = state.favoriteIds,
                    showFavoriteIcon = true,
                    onProductClick = { viewModel.openProduct(it, fromMainScreen = false, activity = activity) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onDeleteProduct = { viewModel.deleteUnlockedExclusive(it) }
                )
            }
        }
    }

    // --- Modales y Bottom Sheets ---

    if (state.showLanguageDialog) {
        LanguageSelectorDialog(
            currentLanguage = state.appLanguage,
            title = strings.selectLanguage,
            onSelect = { viewModel.selectLanguage(it) },
            onDismiss = { viewModel.setShowLanguageDialog(false) }
        )
    }

    if (state.showCountryDialog) {
        CountrySelectorDialog(
            currentCountry = state.userCountry,
            title = strings.selectCountry,
            onSelect = { viewModel.selectUserCountry(it) },
            onDismiss = { viewModel.setShowCountryDialog(false) }
        )
    }

    if (state.showFilterSheet) {
        FilterBottomSheet(
            currentFilter = state.filter,
            userCountry = state.userCountry,
            strings = strings,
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
            strings = strings,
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
            strings = strings,
            isFavorite = state.roulettePrize?.id in state.favoriteIds,
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onOpenDetail = { viewModel.openWonExclusiveDetail() },
            onDismiss = { viewModel.closeRouletteWheelDialog() }
        )
    }

    state.selectedProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            userCountry = state.userCountry,
            strings = strings,
            isFavorite = product.id in state.favoriteIds,
            onToggleFavorite = { viewModel.toggleFavorite(product) },
            onOpenSupplierInApp = { offer ->
                // Abre la tienda dentro de la propia app mediante Chrome Custom Tabs
                // (motor completo de Chrome, sin bloqueos tactiles ni paginas en blanco)
                val launched = runCatching {
                    val colorParams = CustomTabColorSchemeParams.Builder()
                        .setToolbarColor(android.graphics.Color.WHITE)
                        .build()
                    val customTabs = CustomTabsIntent.Builder()
                        .setDefaultColorSchemeParams(colorParams)
                        .setShowTitle(true)
                        .setUrlBarHidingEnabled(true)
                        .build()
                    customTabs.launchUrl(context, Uri.parse(offer.url))
                    true
                }.getOrDefault(false)
                if (!launched) {
                    viewModel.openSupplierInApp(offer)
                }
            },
            onDismiss = { viewModel.closeProductDetail() }
        )
    }

    state.activeWebViewOffer?.let { offer ->
        val query = state.selectedProduct?.exactSearchQuery?.ifBlank { state.selectedProduct?.title.orEmpty() }
            ?: offer.storeName
        SupplierWebViewDialog(
            offer = offer,
            productQuery = query,
            strings = strings,
            onDismiss = { viewModel.closeSupplierWebView() }
        )
    }
}

@Composable
private fun ShopwinTopBar(
    coins: Int,
    countdown: String,
    appLanguage: String,
    userCountry: String,
    strings: AppStrings,
    onLanguageClick: () -> Unit,
    onCountryClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit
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
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Image(
                    painter = painterResource(id = R.drawable.shopwin_logo_header),
                    contentDescription = "SHOPWIN",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(26.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${strings.updatesIn} $countdown",
                    fontSize = 10.sp,
                    color = ShopwinMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Acceso directo a la Politica de Privacidad (en ingles)
                Surface(
                    color = Color(0xFFF3F4F6),
                    shape = CircleShape,
                    modifier = Modifier.clickable(onClick = onPrivacyPolicyClick)
                ) {
                    Box(
                        modifier = Modifier.padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Policy,
                            contentDescription = strings.privacyPolicy,
                            tint = ShopwinMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Selector de idioma (15 idiomas mas usados en Google Play)
                Surface(
                    color = Color(0xFFF3F4F6),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clickable(onClick = onLanguageClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = strings.selectLanguage,
                            tint = ShopwinInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = appLanguage.uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = ShopwinInk
                        )
                    }
                }

                // Selector de pais justo al lado del idioma
                Surface(
                    color = Color(0xFFE0F2FE),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clickable(onClick = onCountryClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${ShopwinConstants.countryFlag(userCountry)} $userCountry",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = Color(0xFF0369A1)
                        )
                    }
                }

                // Contador de monedas clickable -> abre Anuncio Bonificado
                Surface(
                    color = ShopwinGoldBg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.clickable(onClick = onCoinsClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Coins",
                            tint = ShopwinGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = coins.toString(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = ShopwinInk
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(ShopwinRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add coins",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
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
    activity: Activity?,
    onPrivacyPolicyClick: () -> Unit
) {
    val strings = state.strings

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
                strings = strings,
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
                    placeholder = { Text(strings.searchHint, fontSize = 13.sp, color = ShopwinMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ShopwinMuted) },
                    trailingIcon = {
                        if (state.filter.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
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
                                contentDescription = strings.filtersTitle,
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
                                text = strings.categoryLabel(cat),
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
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
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.topWinnersToday} (${state.filteredProducts.size})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = ShopwinInk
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
                }
            }
        } else {
            items(state.filteredProducts, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    userCountry = state.userCountry,
                    strings = strings,
                    isFavorite = product.id in state.favoriteIds,
                    onClick = { viewModel.openProduct(product, fromMainScreen = true, activity = activity) },
                    onToggleFavorite = { viewModel.toggleFavorite(product) }
                )
            }
        }

        // 6. Enlace a la Politica de Privacidad en el pie de la app
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onPrivacyPolicyClick)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Policy,
                        contentDescription = null,
                        tint = ShopwinMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = strings.privacyPolicy,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ShopwinMuted,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
    }
}

private fun openPrivacyPolicy(context: Context) {
    val uri = Uri.parse(BuildConfig.PRIVACY_POLICY_URL)
    val launchedCustomTab = runCatching {
        val colorParams = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(android.graphics.Color.WHITE)
            .build()
        val customTabs = CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(colorParams)
            .setShowTitle(true)
            .build()
        customTabs.launchUrl(context, uri)
        true
    }.getOrDefault(false)
    if (!launchedCustomTab) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

@Composable
private fun SavedProductsContent(
    title: String,
    subtitle: String,
    emptyMessage: String,
    products: List<com.shopwin.ecommerce.model.Product>,
    userCountry: String,
    strings: AppStrings,
    favoriteIds: Set<String>,
    showFavoriteIcon: Boolean,
    onProductClick: (com.shopwin.ecommerce.model.Product) -> Unit,
    onToggleFavorite: (com.shopwin.ecommerce.model.Product) -> Unit,
    onDeleteProduct: (com.shopwin.ecommerce.model.Product) -> Unit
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
                    userCountry = userCountry,
                    strings = strings,
                    isFavorite = product.id in favoriteIds,
                    onClick = { onProductClick(product) },
                    onToggleFavorite = { onToggleFavorite(product) },
                    onDelete = { onDeleteProduct(product) },
                    showFavoriteIcon = showFavoriteIcon
                )
            }
        }
    }
}
