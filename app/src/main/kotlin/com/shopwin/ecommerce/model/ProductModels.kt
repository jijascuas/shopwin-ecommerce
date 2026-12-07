package com.shopwin.ecommerce.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val slug: String = "",
    val title: String,
    val description: String,
    val category: String,
    val supplierPrice: Double,
    val suggestedPrice: Double,
    val profitMargin: Double,
    val profitPercent: Int,
    val ordersCount: Int,
    val dailyOrders: Int,
    val rating: Double,
    val trendScore: Int,
    val viralBadge: String = "",
    val topCountries: List<String> = emptyList(),
    val sourcePlatform: String = "AliExpress",
    val supplierUrl: String = "",
    val imageUrl: String = "",
    val adAngle: String = "",
    val tags: List<String> = emptyList(),
    val isExclusive: Boolean = false,
    val updatedAt: String = ""
)

@Serializable
data class DailyCatalog(
    val version: Int = 1,
    val date: String = "",
    val updatedAt: String = "",
    val nextUpdateAt: String = "",
    val sourcesScanned: List<String> = emptyList(),
    val trendingKeywords: List<String> = emptyList(),
    val products: List<Product> = emptyList(),
    val exclusiveProducts: List<Product> = emptyList()
)

enum class SortOption(val label: String) {
    TREND_DESC("Tendencia Top"),
    ORDERS_DESC("Más vendidos"),
    MARGIN_DESC("Mayor beneficio"),
    PRICE_ASC("Precio: menor a mayor"),
    PRICE_DESC("Precio: mayor a menor")
}

data class CountryOption(
    val code: String,
    val flag: String,
    val name: String
)

object ShopwinConstants {
    const val ROULETTE_COST_COINS = 50
    const val REWARDED_AD_COINS = 25
    const val INITIAL_WELCOME_COINS = 60
    const val ROULETTE_SPIN_DURATION_MS = 4000L

    val CATEGORIES = listOf(
        "Todos",
        "Electrónica",
        "Hogar",
        "Belleza",
        "Fitness",
        "Mascotas",
        "Cocina",
        "Gadgets",
        "Moda"
    )

    val PLATFORMS = listOf(
        "Todas",
        "AliExpress",
        "TikTok Shop",
        "Amazon Movers",
        "eBay Trending",
        "CJ Dropshipping"
    )

    val COUNTRIES = listOf(
        CountryOption("US", "🇺🇸", "Estados Unidos"),
        CountryOption("ES", "🇪🇸", "España"),
        CountryOption("UK", "🇬🇧", "Reino Unido"),
        CountryOption("MX", "🇲🇽", "México"),
        CountryOption("DE", "🇩🇪", "Alemania"),
        CountryOption("FR", "🇫🇷", "Francia"),
        CountryOption("BR", "🇧🇷", "Brasil"),
        CountryOption("CA", "🇨🇦", "Canadá"),
        CountryOption("AU", "🇦🇺", "Australia")
    )

    fun countryFlag(code: String): String =
        COUNTRIES.firstOrNull { it.code.equals(code, ignoreCase = true) }?.flag ?: "🌍"
}

data class ProductFilter(
    val query: String = "",
    val category: String = "Todos",
    val selectedCountries: Set<String> = emptySet(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 150f,
    val minProfitPercent: Int = 0,
    val platform: String = "Todas",
    val sortOption: SortOption = SortOption.TREND_DESC
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (category != "Todos") count++
            if (selectedCountries.isNotEmpty()) count++
            if (minPrice > 0f || maxPrice < 150f) count++
            if (minProfitPercent > 0) count++
            if (platform != "Todas") count++
            if (sortOption != SortOption.TREND_DESC) count++
            return count
        }
}
