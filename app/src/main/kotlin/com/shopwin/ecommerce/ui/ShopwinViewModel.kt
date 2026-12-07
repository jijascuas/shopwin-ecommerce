package com.shopwin.ecommerce.ui

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shopwin.ecommerce.ads.AdMobManager
import com.shopwin.ecommerce.data.ProductRepository
import com.shopwin.ecommerce.data.UserPreferencesStore
import com.shopwin.ecommerce.model.DailyCatalog
import com.shopwin.ecommerce.model.Product
import com.shopwin.ecommerce.model.ProductFilter
import com.shopwin.ecommerce.model.ShopwinConstants
import com.shopwin.ecommerce.model.SortOption
import com.shopwin.ecommerce.model.SupplierOffer
import com.shopwin.ecommerce.ui.i18n.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

enum class ShopwinTab {
    HOME,
    FAVORITES,
    EXCLUSIVES
}

data class ShopwinUiState(
    val isLoading: Boolean = true,
    val catalog: DailyCatalog = DailyCatalog(),
    val syncSourceLabel: String = "Sincronizando...",
    val countdownLabel: String = "23:59:59",
    val selectedTab: ShopwinTab = ShopwinTab.HOME,
    val appLanguage: String = "es",
    val userCountry: String = "ES",
    val strings: AppStrings = AppStrings.forLanguage("es"),
    val filter: ProductFilter = ProductFilter(),
    val filteredProducts: List<Product> = emptyList(),
    val coins: Int = ShopwinConstants.INITIAL_WELCOME_COINS,
    val favorites: List<Product> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val unlockedExclusives: List<Product> = emptyList(),
    val selectedProduct: Product? = null,
    val activeWebViewOffer: SupplierOffer? = null,
    val showFilterSheet: Boolean = false,
    val showCoinsDialog: Boolean = false,
    val showLanguageDialog: Boolean = false,
    val showCountryDialog: Boolean = false,
    val showRouletteConfirmDialog: Boolean = false,
    val showRouletteWheelDialog: Boolean = false,
    val roulettePrize: Product? = null,
    val isRouletteSpinning: Boolean = false,
    val snackbarMessage: String? = null
)

class ShopwinViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = UserPreferencesStore(application)
    private val repository = ProductRepository(application, prefsStore)
    val adMobManager = AdMobManager(application)

    private val _catalog = MutableStateFlow(DailyCatalog())
    private val _isLoading = MutableStateFlow(true)
    private val _syncLabel = MutableStateFlow("Actualizando catálogo...")
    private val _countdown = MutableStateFlow("23:59:59")
    private val _selectedTab = MutableStateFlow(ShopwinTab.HOME)
    private val _filter = MutableStateFlow(ProductFilter())
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    private val _activeWebViewOffer = MutableStateFlow<SupplierOffer?>(null)
    private val _showFilterSheet = MutableStateFlow(false)
    private val _showCoinsDialog = MutableStateFlow(false)
    private val _showLanguageDialog = MutableStateFlow(false)
    private val _showCountryDialog = MutableStateFlow(false)
    private val _showRouletteConfirm = MutableStateFlow(false)
    private val _showRouletteWheel = MutableStateFlow(false)
    private val _roulettePrize = MutableStateFlow<Product?>(null)
    private val _isRouletteSpinning = MutableStateFlow(false)
    private val _snackbar = MutableStateFlow<String?>(null)

    private var currentAnonUid: String = ""

    private val baseFlow = combine(
        _isLoading,
        _catalog,
        _syncLabel,
        _countdown,
        _selectedTab
    ) { loading, catalog, sync, countdown, tab ->
        BaseBundle(loading, catalog, sync, countdown, tab)
    }

    private val localeFlow = combine(
        prefsStore.appLanguageFlow,
        prefsStore.userCountryFlow,
        _showLanguageDialog,
        _showCountryDialog,
        _activeWebViewOffer
    ) { lang, country, showLang, showCountry, webOffer ->
        LocaleBundle(lang, country, showLang, showCountry, webOffer)
    }

    private val userFlow = combine(
        prefsStore.coinsFlow,
        prefsStore.favoritesFlow,
        prefsStore.unlockedExclusivesFlow,
        _filter,
        _selectedProduct
    ) { coins, favorites, unlocked, filter, selected ->
        UserBundle(coins, favorites, unlocked, filter, selected)
    }

    private val modalFlow = combine(
        _showFilterSheet,
        _showCoinsDialog,
        _showRouletteConfirm,
        _showRouletteWheel,
        _roulettePrize
    ) { filterSheet, coinsDialog, rouletteConfirm, rouletteWheel, prize ->
        ModalBundle(filterSheet, coinsDialog, rouletteConfirm, rouletteWheel, prize)
    }

    private val extraFlow = combine(
        _isRouletteSpinning,
        _snackbar
    ) { spinning, snack -> spinning to snack }

    val uiState: StateFlow<ShopwinUiState> = combine(
        baseFlow,
        localeFlow,
        userFlow,
        modalFlow,
        extraFlow
    ) { base, loc, user, modal, extra ->
        val publicProducts = base.catalog.products.filter { !it.isExclusive }
        val filtered = applyFilters(publicProducts, user.filter, loc.country)
        ShopwinUiState(
            isLoading = base.loading,
            catalog = base.catalog,
            syncSourceLabel = base.sync,
            countdownLabel = base.countdown,
            selectedTab = base.tab,
            appLanguage = loc.lang,
            userCountry = loc.country,
            strings = AppStrings.forLanguage(loc.lang),
            filter = user.filter,
            filteredProducts = filtered,
            coins = user.coins,
            favorites = user.favorites,
            favoriteIds = user.favorites.map { it.id }.toSet(),
            unlockedExclusives = user.unlocked,
            selectedProduct = user.selected,
            activeWebViewOffer = loc.webOffer,
            showFilterSheet = modal.filterSheet,
            showCoinsDialog = modal.coinsDialog,
            showLanguageDialog = loc.showLang,
            showCountryDialog = loc.showCountry,
            showRouletteConfirmDialog = modal.rouletteConfirm,
            showRouletteWheelDialog = modal.rouletteWheel,
            roulettePrize = modal.prize,
            isRouletteSpinning = extra.first,
            snackbarMessage = extra.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShopwinUiState()
    )

    init {
        adMobManager.initialize()
        bootstrap()
        startCountdownTicker()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            _isLoading.value = true
            currentAnonUid = repository.ensureAnonymousSession()
            val (catalog, source) = repository.fetchDailyCatalog()
            _catalog.value = catalog
            _syncLabel.value = source
            _isLoading.value = false
        }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _isLoading.value = true
            val (catalog, source) = repository.fetchDailyCatalog()
            _catalog.value = catalog
            _syncLabel.value = source
            _isLoading.value = false
            _snackbar.value = "Catálogo actualizado ($source)"
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val targetMs = parseIsoMillis(_catalog.value.nextUpdateAt)
                val nowMs = System.currentTimeMillis()
                val diffSec = if (targetMs > nowMs) {
                    (targetMs - nowMs) / 1000L
                } else {
                    val daySec = 86400L
                    daySec - ((nowMs / 1000L) % daySec)
                }
                val h = diffSec / 3600
                val m = (diffSec % 3600) / 60
                val s = diffSec % 60
                _countdown.value = String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
                delay(1000L)
            }
        }
    }

    private fun parseIsoMillis(iso: String): Long {
        if (iso.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                val parsed = sdf.parse(iso)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return 0L
    }

    fun selectTab(tab: ShopwinTab) {
        _selectedTab.value = tab
    }

    fun setShowLanguageDialog(show: Boolean) {
        _showLanguageDialog.value = show
    }

    fun setShowCountryDialog(show: Boolean) {
        _showCountryDialog.value = show
    }

    fun selectLanguage(langCode: String) {
        viewModelScope.launch {
            prefsStore.setAppLanguage(langCode)
            _showLanguageDialog.value = false
            val opt = ShopwinConstants.languageOption(langCode)
            _snackbar.value = "${opt.flag} ${opt.nativeName}"
        }
    }

    fun selectUserCountry(countryCode: String) {
        viewModelScope.launch {
            prefsStore.setUserCountry(countryCode)
            _showCountryDialog.value = false
            _snackbar.value = "${ShopwinConstants.countryFlag(countryCode)} ${ShopwinConstants.countryName(countryCode)}"
        }
    }

    fun openSupplierInApp(offer: SupplierOffer) {
        _activeWebViewOffer.value = offer
    }

    fun closeSupplierWebView() {
        _activeWebViewOffer.value = null
    }

    fun updateSearchQuery(query: String) {
        _filter.value = _filter.value.copy(query = query)
    }

    fun selectCategory(category: String) {
        _filter.value = _filter.value.copy(category = category)
    }

    fun updateFilter(newFilter: ProductFilter) {
        _filter.value = newFilter
    }

    fun resetFilters() {
        _filter.value = ProductFilter(query = _filter.value.query)
    }

    fun setShowFilterSheet(show: Boolean) {
        _showFilterSheet.value = show
    }

    fun setShowCoinsDialog(show: Boolean) {
        _showCoinsDialog.value = show
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun openProduct(product: Product, fromMainScreen: Boolean, activity: Activity?) {
        if (!fromMainScreen || activity == null) {
            _selectedProduct.value = product
            return
        }
        viewModelScope.launch {
            val shouldShowAd = prefsStore.recordMainProductOpenAndShouldShowInterstitial()
            if (shouldShowAd) {
                adMobManager.showInterstitial(activity) {
                    _selectedProduct.value = product
                }
            } else {
                _selectedProduct.value = product
            }
        }
    }

    fun closeProductDetail() {
        _selectedProduct.value = null
    }

    fun toggleFavorite(product: Product) {
        viewModelScope.launch {
            val added = prefsStore.toggleFavorite(product)
            val s = uiState.value.strings
            _snackbar.value = if (added) s.savedToFavorites else s.removedFromFavorites
            val coins = prefsStore.getCoinsSnapshot()
            val favIds = uiState.value.favoriteIds.toMutableSet().apply {
                if (added) add(product.id) else remove(product.id)
            }
            repository.syncUserStateToCloud(currentAnonUid, coins, favIds.toList())
        }
    }

    fun deleteFavorite(product: Product) {
        viewModelScope.launch {
            prefsStore.removeFavorite(product.id)
            _snackbar.value = uiState.value.strings.removedFromFavorites
            val coins = prefsStore.getCoinsSnapshot()
            val favIds = uiState.value.favoriteIds - product.id
            repository.syncUserStateToCloud(currentAnonUid, coins, favIds.toList())
        }
    }

    fun deleteUnlockedExclusive(product: Product) {
        viewModelScope.launch {
            prefsStore.removeUnlockedExclusive(product.id)
            _snackbar.value = "Eliminado de Exclusivos"
        }
    }

    fun watchRewardedAdForCoins(activity: Activity?) {
        if (activity == null) return
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    val newBalance = prefsStore.addCoins(ShopwinConstants.REWARDED_AD_COINS)
                    _showCoinsDialog.value = false
                    _snackbar.value = "+${ShopwinConstants.REWARDED_AD_COINS} 🪙 ($newBalance)"
                    repository.syncUserStateToCloud(
                        currentAnonUid,
                        newBalance,
                        uiState.value.favoriteIds.toList()
                    )
                }
            },
            onUnavailable = {
                _snackbar.value = "Cargando anuncio bonificado de AdMob... Inténtalo de nuevo en unos segundos."
            }
        )
    }

    fun onRouletteBannerClicked() {
        _showRouletteConfirm.value = true
    }

    fun dismissRouletteConfirm() {
        _showRouletteConfirm.value = false
    }

    fun confirmAndSpinRoulette() {
        viewModelScope.launch {
            val exclusives = _catalog.value.exclusiveProducts
            if (exclusives.isEmpty()) {
                _showRouletteConfirm.value = false
                _snackbar.value = "No hay productos exclusivos cargados todavía."
                return@launch
            }

            val paid = prefsStore.spendCoins(ShopwinConstants.ROULETTE_COST_COINS)
            if (!paid) {
                _showRouletteConfirm.value = false
                _showCoinsDialog.value = true
                _snackbar.value = "Necesitas ${ShopwinConstants.ROULETTE_COST_COINS} monedas."
                return@launch
            }

            val alreadyUnlockedIds = uiState.value.unlockedExclusives.map { it.id }.toSet()
            val unseen = exclusives.filterNot { it.id in alreadyUnlockedIds }
            val pool = if (unseen.isNotEmpty()) unseen else exclusives
            val wonProduct = pool.random()

            _showRouletteConfirm.value = false
            _roulettePrize.value = null
            _isRouletteSpinning.value = true
            _showRouletteWheel.value = true

            delay(ShopwinConstants.ROULETTE_SPIN_DURATION_MS)

            _isRouletteSpinning.value = false
            _roulettePrize.value = wonProduct
            prefsStore.addUnlockedExclusive(wonProduct)

            val newBalance = prefsStore.getCoinsSnapshot()
            repository.syncUserStateToCloud(
                currentAnonUid,
                newBalance,
                uiState.value.favoriteIds.toList()
            )
        }
    }

    fun closeRouletteWheelDialog() {
        if (_isRouletteSpinning.value) return
        _showRouletteWheel.value = false
        _roulettePrize.value = null
    }

    fun openWonExclusiveDetail() {
        val prize = _roulettePrize.value ?: return
        _showRouletteWheel.value = false
        _roulettePrize.value = null
        _selectedProduct.value = prize
    }

    private fun applyFilters(
        products: List<Product>,
        filter: ProductFilter,
        userCountry: String
    ): List<Product> {
        val q = filter.query.trim().lowercase(Locale.getDefault())
        val filtered = products.filter { p ->
            val matchesQuery = q.isEmpty() ||
                p.title.lowercase(Locale.getDefault()).contains(q) ||
                p.exactSearchQuery.lowercase(Locale.getDefault()).contains(q) ||
                p.category.lowercase(Locale.getDefault()).contains(q) ||
                p.tags.any { it.lowercase(Locale.getDefault()).contains(q) }

            val matchesCategory = filter.category == "Todos" ||
                p.category.equals(filter.category, ignoreCase = true)

            val matchesCountry = filter.selectedCountries.isEmpty() ||
                p.topCountries.any { it in filter.selectedCountries }

            val matchesPrice = p.suggestedPrice >= filter.minPrice &&
                (filter.maxPrice >= 150f || p.suggestedPrice <= filter.maxPrice)

            val matchesMargin = p.profitPercent >= filter.minProfitPercent

            val matchesPlatform = filter.platform == "Todas" ||
                p.sourcePlatform.equals(filter.platform, ignoreCase = true) ||
                p.supplierOffers.any { it.storeName.equals(filter.platform, ignoreCase = true) }

            val matchesLocalWh = !filter.onlyLocalWarehouse || p.hasLocalWarehouse(userCountry)

            matchesQuery && matchesCategory && matchesCountry && matchesPrice && matchesMargin && matchesPlatform && matchesLocalWh
        }

        // Priorizar siempre productos con envio desde almacen en el pais del usuario en el orden principal
        return when (filter.sortOption) {
            SortOption.TREND_DESC -> filtered.sortedWith(
                compareByDescending<Product> { it.hasLocalWarehouse(userCountry) }
                    .thenByDescending { it.topCountries.any { c -> c.equals(userCountry, true) } }
                    .thenByDescending { it.trendScore * 1000 + it.dailyOrders }
            )
            SortOption.ORDERS_DESC -> filtered.sortedWith(
                compareByDescending<Product> { it.hasLocalWarehouse(userCountry) }
                    .thenByDescending { it.ordersCount }
            )
            SortOption.MARGIN_DESC -> filtered.sortedWith(
                compareByDescending<Product> { it.hasLocalWarehouse(userCountry) }
                    .thenByDescending { it.profitMargin }
            )
            SortOption.PRICE_ASC -> filtered.sortedBy { it.suggestedPrice }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.suggestedPrice }
        }
    }

    private data class BaseBundle(
        val loading: Boolean,
        val catalog: DailyCatalog,
        val sync: String,
        val countdown: String,
        val tab: ShopwinTab
    )

    private data class LocaleBundle(
        val lang: String,
        val country: String,
        val showLang: Boolean,
        val showCountry: Boolean,
        val webOffer: SupplierOffer?
    )

    private data class UserBundle(
        val coins: Int,
        val favorites: List<Product>,
        val unlocked: List<Product>,
        val filter: ProductFilter,
        val selected: Product?
    )

    private data class ModalBundle(
        val filterSheet: Boolean,
        val coinsDialog: Boolean,
        val rouletteConfirm: Boolean,
        val rouletteWheel: Boolean,
        val prize: Product?
    )
}
