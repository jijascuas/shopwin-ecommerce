package com.shopwin.ecommerce.model

import kotlinx.serialization.Serializable

@Serializable
data class SupplierOffer(
    val storeName: String,
    val price: Double,
    val url: String,
    val isB2B: Boolean = false,
    val b2bLabel: String = "",
    val minOrderQty: Int = 1,
    val shippingEstimate: String = "5-12 días",
    val warehouseCountries: List<String> = emptyList(),
    val strongCountries: List<String> = emptyList()
)

@Serializable
data class CountrySale(
    val code: String,
    val sharePercent: Int
)

@Serializable
data class Product(
    val id: String,
    val slug: String = "",
    val title: String,
    val exactSearchQuery: String = "",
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
    val countrySales: List<CountrySale> = emptyList(),
    val warehouseCountries: List<String> = emptyList(),
    val sourcePlatform: String = "AliExpress",
    val supplierUrl: String = "",
    val supplierOffers: List<SupplierOffer> = emptyList(),
    val imageUrl: String = "",
    val adAngle: String = "",
    val tags: List<String> = emptyList(),
    val isExclusive: Boolean = false,
    val updatedAt: String = ""
) {
    /**
     * Devuelve los paises ordenados estrictamente de mas compras a menos compras.
     */
    fun rankedCountries(): List<CountrySale> {
        if (countrySales.isNotEmpty()) {
            return countrySales.sortedByDescending { it.sharePercent }
        }
        return topCountries.mapIndexed { idx, code ->
            CountrySale(code = code, sharePercent = (40 - idx * 7).coerceAtLeast(6))
        }
    }

    /**
     * Devuelve las ofertas de tiendas ordenadas por conveniencia para el pais del usuario primero
     * (almacen local -> tienda fuerte en ese pais -> resto) y dentro de cada grupo de mas barata a mas cara.
     */
    fun sortedOffersForCountry(userCountry: String, prioritizeCountry: Boolean = true): List<SupplierOffer> {
        val base = if (supplierOffers.isNotEmpty()) {
            supplierOffers
        } else if (supplierUrl.isNotBlank()) {
            listOf(
                SupplierOffer(
                    storeName = sourcePlatform,
                    price = supplierPrice,
                    url = supplierUrl
                )
            )
        } else {
            emptyList()
        }

        if (!prioritizeCountry) {
            return base.sortedBy { it.price }
        }

        return base.sortedWith(
            compareBy<SupplierOffer>(
                { offer -> if (offer.warehouseCountries.any { it.equals(userCountry, true) }) 0 else 1 },
                { offer -> if (offer.strongCountries.any { it.equals(userCountry, true) }) 0 else 1 },
                { offer -> offer.price }
            )
        )
    }

    fun hasLocalWarehouse(userCountry: String): Boolean =
        warehouseCountries.any { it.equals(userCountry, ignoreCase = true) } ||
            supplierOffers.any { offer -> offer.warehouseCountries.any { it.equals(userCountry, ignoreCase = true) } }
}

@Serializable
data class DailyCatalog(
    val version: Int = 2,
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

data class LanguageOption(
    val code: String,
    val flag: String,
    val nativeName: String
)

object ShopwinConstants {
    const val ROULETTE_COST_COINS = 50
    const val REWARDED_AD_COINS = 10
    const val MAX_COINS = 999
    const val MAX_SAVED_PRODUCTS = 100
    const val INITIAL_WELCOME_COINS = 60
    const val ROULETTE_SPIN_DURATION_MS = 4000L

    val CATEGORIES = listOf(
        "Todos",
        "Electrónica",
        "Hogar",
        "Belleza",
        "Cocina",
        "Fitness",
        "Mascotas",
        "Gadgets",
        "Moda",
        "Coche",
        "Oficina",
        "Bebés",
        "Outdoor"
    )

    val PLATFORMS = listOf(
        "Todas",
        "AliExpress",
        "Temu",
        "Banggood",
        "DHgate",
        "Shein",
        "Geekbuying",
        "Wish",
        "Gearbest",
        "Alibaba",
        "1688.com",
        "Made-in-China",
        "Global Sources",
        "Hacoo",
        "Taobao"
    )

    // 15 idiomas mas usados en Google Play
    val LANGUAGES = listOf(
        LanguageOption("es", "🇪🇸", "Español"),
        LanguageOption("en", "🇺🇸", "English"),
        LanguageOption("pt", "🇧🇷", "Português"),
        LanguageOption("fr", "🇫🇷", "Français"),
        LanguageOption("de", "🇩🇪", "Deutsch"),
        LanguageOption("it", "🇮🇹", "Italiano"),
        LanguageOption("ru", "🇷🇺", "Русский"),
        LanguageOption("hi", "🇮🇳", "हिन्दी"),
        LanguageOption("id", "🇮🇩", "Bahasa Indonesia"),
        LanguageOption("ar", "🇸🇦", "العربية"),
        LanguageOption("ja", "🇯🇵", "日本語"),
        LanguageOption("ko", "🇰🇷", "한국어"),
        LanguageOption("tr", "🇹🇷", "Türkçe"),
        LanguageOption("zh", "🇨🇳", "中文"),
        LanguageOption("pl", "🇵🇱", "Polski")
    )

    val COUNTRIES = listOf(
        CountryOption("ES", "🇪🇸", "España"),
        CountryOption("US", "🇺🇸", "Estados Unidos"),
        CountryOption("MX", "🇲🇽", "México"),
        CountryOption("UK", "🇬🇧", "Reino Unido"),
        CountryOption("DE", "🇩🇪", "Alemania"),
        CountryOption("FR", "🇫🇷", "Francia"),
        CountryOption("IT", "🇮🇹", "Italia"),
        CountryOption("BR", "🇧🇷", "Brasil"),
        CountryOption("CA", "🇨🇦", "Canadá"),
        CountryOption("AU", "🇦🇺", "Australia"),
        CountryOption("CO", "🇨🇴", "Colombia"),
        CountryOption("AR", "🇦🇷", "Argentina"),
        CountryOption("CL", "🇨🇱", "Chile"),
        CountryOption("PT", "🇵🇹", "Portugal"),
        CountryOption("PL", "🇵🇱", "Polonia"),
        CountryOption("TR", "🇹🇷", "Turquía"),
        CountryOption("JP", "🇯🇵", "Japón"),
        CountryOption("KR", "🇰🇷", "Corea del Sur"),
        CountryOption("IN", "🇮🇳", "India"),
        CountryOption("ID", "🇮🇩", "Indonesia")
    )

    fun countryFlag(code: String): String =
        COUNTRIES.firstOrNull { it.code.equals(code, ignoreCase = true) }?.flag ?: "🌍"

    fun countryName(code: String): String =
        COUNTRIES.firstOrNull { it.code.equals(code, ignoreCase = true) }?.name ?: code

    fun languageOption(code: String): LanguageOption =
        LANGUAGES.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: LANGUAGES.first()
}

data class ProductFilter(
    val query: String = "",
    val category: String = "Todos",
    val selectedCountries: Set<String> = emptySet(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 150f,
    val minProfitPercent: Int = 0,
    val platform: String = "Todas",
    val onlyLocalWarehouse: Boolean = false,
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
            if (onlyLocalWarehouse) count++
            if (sortOption != SortOption.TREND_DESC) count++
            return count
        }
}
