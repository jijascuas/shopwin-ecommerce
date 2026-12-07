package com.shopwin.ecommerce.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.shopwin.ecommerce.BuildConfig
import com.shopwin.ecommerce.model.DailyCatalog
import com.shopwin.ecommerce.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit

class ProductRepository(
    private val context: Context,
    private val prefsStore: UserPreferencesStore
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    /**
     * Acceso 100% anonimo sin registro: inicia sesion anonima en Firebase Auth si esta habilitado,
     * o usa un identificador anonimo local para que la app nunca bloquee al usuario.
     */
    suspend fun ensureAnonymousSession(): String = withContext(Dispatchers.IO) {
        try {
            val auth = FirebaseAuth.getInstance()
            val currentUser = auth.currentUser
            if (currentUser != null) {
                prefsStore.setAnonUid(currentUser.uid)
                return@withContext currentUser.uid
            }
            val result = auth.signInAnonymously().await()
            val uid = result.user?.uid ?: "anon-${UUID.randomUUID().toString().take(8)}"
            prefsStore.setAnonUid(uid)
            return@withContext uid
        } catch (_: Exception) {
            val localUid = "anon-${UUID.randomUUID().toString().take(8)}"
            prefsStore.setAnonUid(localUid)
            return@withContext localUid
        }
    }

    /**
     * Carga el catalogo diario actualizado cada 24h con prioridad:
     * 1. GitHub Raw JSON (actualizado por GitHub Actions cada 24h)
     * 2. Firebase Firestore (daily_catalog/latest)
     * 3. Seed local empaquetado en assets/daily_products.json (fallback instantaneo offline)
     */
    suspend fun fetchDailyCatalog(): Pair<DailyCatalog, String> = withContext(Dispatchers.IO) {
        // 1) Intentar desde GitHub Raw (actualizado automaticamente por GitHub Actions cada 24h)
        fetchFromGitHub()?.takeIf { it.version >= 2 && it.products.isNotEmpty() }
            ?.let { return@withContext it to "GitHub 24h Sync" }

        // 2) Fallback local v2 incluido en el APK (100 productos + 14 tiendas)
        val local = loadBundledCatalog()
        if (local.products.isNotEmpty()) {
            return@withContext local to "Catálogo 100 del día"
        }

        // 3) Intentar desde Firebase Firestore (shopwin-ecommerce)
        fetchFromFirestore()?.let { return@withContext it to "Firebase Cloud" }

        local to "Catálogo del día"
    }

    private fun fetchFromGitHub(): DailyCatalog? {
        return try {
            val request = Request.Builder()
                .url(BuildConfig.GITHUB_PRODUCTS_URL)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string() ?: return null
                json.decodeFromString<DailyCatalog>(body)
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun fetchFromFirestore(): DailyCatalog? {
        return try {
            val doc = FirebaseFirestore.getInstance()
                .collection("daily_catalog")
                .document("latest")
                .get()
                .await()
            if (!doc.exists()) return null

            val productsRaw = doc.get("products") as? List<Map<String, Any?>> ?: emptyList()
            val exclusivesRaw = doc.get("exclusiveProducts") as? List<Map<String, Any?>> ?: emptyList()

            DailyCatalog(
                version = (doc.getLong("version") ?: 1L).toInt(),
                date = doc.getString("date") ?: "",
                updatedAt = doc.getString("updatedAt") ?: "",
                nextUpdateAt = doc.getString("nextUpdateAt") ?: "",
                sourcesScanned = (doc.get("sourcesScanned") as? List<String>) ?: emptyList(),
                trendingKeywords = (doc.get("trendingKeywords") as? List<String>) ?: emptyList(),
                products = productsRaw.mapNotNull { mapToProduct(it, false) },
                exclusiveProducts = exclusivesRaw.mapNotNull { mapToProduct(it, true) }
            )
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapToProduct(map: Map<String, Any?>, defaultExclusive: Boolean): Product? {
        val id = map["id"] as? String ?: return null
        val title = map["title"] as? String ?: return null
        return Product(
            id = id,
            slug = map["slug"] as? String ?: "",
            title = title,
            description = map["description"] as? String ?: "",
            category = map["category"] as? String ?: "Gadgets",
            supplierPrice = (map["supplierPrice"] as? Number)?.toDouble() ?: 0.0,
            suggestedPrice = (map["suggestedPrice"] as? Number)?.toDouble() ?: 0.0,
            profitMargin = (map["profitMargin"] as? Number)?.toDouble() ?: 0.0,
            profitPercent = (map["profitPercent"] as? Number)?.toInt() ?: 0,
            ordersCount = (map["ordersCount"] as? Number)?.toInt() ?: 0,
            dailyOrders = (map["dailyOrders"] as? Number)?.toInt() ?: 0,
            rating = (map["rating"] as? Number)?.toDouble() ?: 4.7,
            trendScore = (map["trendScore"] as? Number)?.toInt() ?: 88,
            viralBadge = map["viralBadge"] as? String ?: "",
            topCountries = (map["topCountries"] as? List<String>) ?: emptyList(),
            sourcePlatform = map["sourcePlatform"] as? String ?: "AliExpress",
            supplierUrl = map["supplierUrl"] as? String ?: "",
            imageUrl = map["imageUrl"] as? String ?: "",
            adAngle = map["adAngle"] as? String ?: "",
            tags = (map["tags"] as? List<String>) ?: emptyList(),
            isExclusive = (map["isExclusive"] as? Boolean) ?: defaultExclusive,
            updatedAt = map["updatedAt"] as? String ?: ""
        )
    }

    private fun loadBundledCatalog(): DailyCatalog {
        return try {
            val raw = context.assets.open("daily_products.json").bufferedReader().use { it.readText() }
            json.decodeFromString<DailyCatalog>(raw)
        } catch (_: Exception) {
            DailyCatalog()
        }
    }

    /**
     * Sincroniza de forma silenciosa las monedas y favoritos del usuario anonimo en Firestore.
     */
    suspend fun syncUserStateToCloud(uid: String, coins: Int, favoriteIds: List<String>) {
        if (uid.startsWith("anon-")) return
        withContext(Dispatchers.IO) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .set(
                        mapOf(
                            "coins" to coins,
                            "favoriteIds" to favoriteIds,
                            "lastActiveAt" to System.currentTimeMillis()
                        ),
                        SetOptions.merge()
                    )
            } catch (_: Exception) {
                // Silencioso: la persistencia local DataStore es la fuente principal de verdad
            }
        }
    }
}
