package com.shopwin.ecommerce.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shopwin.ecommerce.model.Product
import com.shopwin.ecommerce.model.ShopwinConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.shopwinDataStore: DataStore<Preferences> by preferencesDataStore(name = "shopwin_prefs")

class UserPreferencesStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val FAVORITES_JSON = stringPreferencesKey("favorites_json")
        val UNLOCKED_EXCLUSIVES_JSON = stringPreferencesKey("unlocked_exclusives_json")
        val PRODUCT_OPENS_SINCE_AD = intPreferencesKey("product_opens_since_ad")
        val INTERSTITIAL_THRESHOLD = intPreferencesKey("interstitial_threshold")
        val ANON_UID = stringPreferencesKey("anon_uid")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val USER_COUNTRY = stringPreferencesKey("user_country")
    }

    val coinsFlow: Flow<Int> = context.shopwinDataStore.data.map { prefs ->
        (prefs[Keys.COINS] ?: ShopwinConstants.INITIAL_WELCOME_COINS)
            .coerceIn(0, ShopwinConstants.MAX_COINS)
    }

    val favoritesFlow: Flow<List<Product>> = context.shopwinDataStore.data.map { prefs ->
        val raw = prefs[Keys.FAVORITES_JSON] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<Product>>(raw) }.getOrDefault(emptyList())
    }

    val unlockedExclusivesFlow: Flow<List<Product>> = context.shopwinDataStore.data.map { prefs ->
        val raw = prefs[Keys.UNLOCKED_EXCLUSIVES_JSON] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<Product>>(raw) }.getOrDefault(emptyList())
    }

    val anonUidFlow: Flow<String?> = context.shopwinDataStore.data.map { prefs ->
        prefs[Keys.ANON_UID]
    }

    val appLanguageFlow: Flow<String> = context.shopwinDataStore.data.map { prefs ->
        prefs[Keys.APP_LANGUAGE] ?: "es"
    }

    val userCountryFlow: Flow<String> = context.shopwinDataStore.data.map { prefs ->
        prefs[Keys.USER_COUNTRY] ?: "ES"
    }

    suspend fun setAppLanguage(langCode: String) {
        context.shopwinDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = langCode
        }
    }

    suspend fun setUserCountry(countryCode: String) {
        context.shopwinDataStore.edit { prefs ->
            prefs[Keys.USER_COUNTRY] = countryCode
        }
    }

    suspend fun setAnonUid(uid: String) {
        context.shopwinDataStore.edit { prefs ->
            prefs[Keys.ANON_UID] = uid
        }
    }

    suspend fun addCoins(amount: Int): Int {
        var updated = 0
        context.shopwinDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: ShopwinConstants.INITIAL_WELCOME_COINS
            updated = (current + amount).coerceIn(0, ShopwinConstants.MAX_COINS)
            prefs[Keys.COINS] = updated
        }
        return updated
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.shopwinDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: ShopwinConstants.INITIAL_WELCOME_COINS
            if (current >= amount) {
                prefs[Keys.COINS] = current - amount
                success = true
            }
        }
        return success
    }

    /**
     * Guarda o elimina el snapshot completo del producto en Favoritos para que nunca
     * se pierda cuando el catalogo diario se actualiza cada 24 horas.
     */
    suspend fun toggleFavorite(product: Product): Boolean {
        var isNowFavorite = false
        context.shopwinDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_JSON]?.let {
                runCatching { json.decodeFromString<List<Product>>(it) }.getOrDefault(emptyList())
            } ?: emptyList()

            val updated = if (current.any { it.id == product.id }) {
                isNowFavorite = false
                current.filterNot { it.id == product.id }
            } else {
                isNowFavorite = true
                (listOf(product) + current).take(ShopwinConstants.MAX_SAVED_PRODUCTS)
            }
            prefs[Keys.FAVORITES_JSON] = json.encodeToString(updated)
        }
        return isNowFavorite
    }

    suspend fun removeFavorite(productId: String) {
        context.shopwinDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_JSON]?.let {
                runCatching { json.decodeFromString<List<Product>>(it) }.getOrDefault(emptyList())
            } ?: emptyList()
            val updated = current.filterNot { it.id == productId }
            prefs[Keys.FAVORITES_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun addUnlockedExclusive(product: Product) {
        context.shopwinDataStore.edit { prefs ->
            val current = prefs[Keys.UNLOCKED_EXCLUSIVES_JSON]?.let {
                runCatching { json.decodeFromString<List<Product>>(it) }.getOrDefault(emptyList())
            } ?: emptyList()
            val updated = (listOf(product) + current.filterNot { it.id == product.id })
                .take(ShopwinConstants.MAX_SAVED_PRODUCTS)
            prefs[Keys.UNLOCKED_EXCLUSIVES_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun removeUnlockedExclusive(productId: String) {
        context.shopwinDataStore.edit { prefs ->
            val current = prefs[Keys.UNLOCKED_EXCLUSIVES_JSON]?.let {
                runCatching { json.decodeFromString<List<Product>>(it) }.getOrDefault(emptyList())
            } ?: emptyList()
            val updated = current.filterNot { it.id == productId }
            prefs[Keys.UNLOCKED_EXCLUSIVES_JSON] = json.encodeToString(updated)
        }
    }

    /**
     * Registra cada apertura de producto ganador desde la pantalla principal.
     * Devuelve true exactamente cada 5 aperturas para mostrar el anuncio intersticial de AdMob.
     */
    suspend fun recordMainProductOpenAndShouldShowInterstitial(): Boolean {
        var shouldShow = false
        context.shopwinDataStore.edit { prefs ->
            val nextCount = (prefs[Keys.PRODUCT_OPENS_SINCE_AD] ?: 0) + 1
            if (nextCount >= 5) {
                shouldShow = true
                prefs[Keys.PRODUCT_OPENS_SINCE_AD] = 0
            } else {
                prefs[Keys.PRODUCT_OPENS_SINCE_AD] = nextCount
            }
        }
        return shouldShow
    }

    suspend fun getCoinsSnapshot(): Int = coinsFlow.first()
}
