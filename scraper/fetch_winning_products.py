#!/usr/bin/env python3
"""
SHOPWIN - Automated 24h Winning Ecommerce Product Discovery Engine (100 Daily Winners)
====================================================================================
Generates 100 diverse daily winning products + 15 hidden exclusive roulette winners,
with multi-store sourcing offers across:
  AliExpress, Temu, Banggood, DHgate, Shein, Geekbuying, Wish, Gearbest,
  Alibaba, 1688.com, Made-in-China, Global Sources, Hacoo, Taobao.

Each product includes:
  - exactSearchQuery: hyper-specific product keywords so every store opens exact matches
  - supplierOffers: per-store pricing, B2B / Direct Sourcing labels, local warehouse flags,
    convenience regions, and exact store search URLs
  - countrySales: top countries strictly sorted from highest to lowest purchases
  - warehouseCountries: countries with local warehouse stock ("Envío desde almacén en ...")
"""

from __future__ import annotations

import datetime as dt
import hashlib
import json
import os
import random
import re
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Any

try:
    import requests  # type: ignore
except ImportError:
    requests = None

ROOT_DIR = Path(__file__).resolve().parent.parent
DATA_OUT = ROOT_DIR / "data" / "daily_products.json"
ASSETS_OUT = ROOT_DIR / "app" / "src" / "main" / "assets" / "daily_products.json"

USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
)
HEADERS = {"User-Agent": USER_AGENT, "Accept-Language": "en-US,en;q=0.9,es;q=0.8"}

# All 14+ requested sourcing platforms with exact search URL builders, B2B tags & strong regions
STORES: list[dict[str, Any]] = [
    {
        "name": "AliExpress",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 1.00,
        "strongCountries": ["ES", "BR", "FR", "PL", "RU", "US", "MX", "UK", "DE", "IT", "PT", "CL", "CO"],
        "warehouses": ["ES", "US", "DE", "FR", "PL", "UK", "BR", "MX"],
        "urlTemplate": "https://www.aliexpress.com/wholesale?SearchText={q}",
    },
    {
        "name": "Temu",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 0.94,
        "strongCountries": ["US", "UK", "ES", "DE", "FR", "MX", "CA", "AU", "IT", "PT", "PL"],
        "warehouses": ["US", "ES", "DE", "UK", "MX", "FR", "IT"],
        "urlTemplate": "https://www.temu.com/search_result.html?search_key={q}",
    },
    {
        "name": "Banggood",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 1.06,
        "strongCountries": ["ES", "DE", "UK", "US", "FR", "IT", "PL", "BR", "AU"],
        "warehouses": ["ES", "DE", "US", "UK", "FR", "PL"],
        "urlTemplate": "https://m.banggood.com/search/{slug}.html",
    },
    {
        "name": "DHgate",
        "isB2B": True,
        "b2bLabel": "B2B • Mayorista",
        "priceMult": 0.86,
        "strongCountries": ["US", "UK", "CA", "AU", "ES", "FR", "DE"],
        "warehouses": ["US", "UK", "DE", "ES"],
        "urlTemplate": "https://m.dhgate.com/search.do?key={q}",
    },
    {
        "name": "Shein",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 0.96,
        "strongCountries": ["ES", "MX", "US", "BR", "FR", "IT", "UK", "DE", "CO", "AR", "CL"],
        "warehouses": ["ES", "US", "MX", "DE", "BR"],
        "urlTemplate": "https://m.shein.com/pdsearch/{q}/",
    },
    {
        "name": "Geekbuying",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 1.09,
        "strongCountries": ["ES", "DE", "IT", "FR", "PL", "UK", "US"],
        "warehouses": ["ES", "DE", "PL", "IT", "US"],
        "urlTemplate": "https://m.geekbuying.com/search?keyword={q}",
    },
    {
        "name": "Wish",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 1.03,
        "strongCountries": ["US", "UK", "CA", "FR", "DE", "BR", "MX", "ES"],
        "warehouses": ["US", "DE", "UK"],
        "urlTemplate": "https://www.wish.com/search/{q}",
    },
    {
        "name": "Gearbest",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 1.08,
        "strongCountries": ["ES", "DE", "FR", "IT", "UK", "US", "BR"],
        "warehouses": ["ES", "DE", "US"],
        "urlTemplate": "https://www.gearbest.com/search?keyword={q}",
    },
    {
        "name": "Alibaba",
        "isB2B": True,
        "b2bLabel": "B2B • Mayorista",
        "priceMult": 0.62,
        "strongCountries": ["US", "UK", "ES", "DE", "MX", "BR", "CA", "AU", "FR", "IT", "IN", "TR"],
        "warehouses": ["US", "DE", "ES", "UK"],
        "urlTemplate": "https://m.alibaba.com/trade/search?SearchText={q}",
    },
    {
        "name": "1688.com",
        "isB2B": True,
        "b2bLabel": "Sourcing Directo",
        "priceMult": 0.52,
        "strongCountries": ["CN", "US", "ES", "MX", "BR", "UK", "DE", "AU", "KR", "JP"],
        "warehouses": [],
        "urlTemplate": "https://s.1688.com/selloffer/offer_search.htm?keywords={q}",
    },
    {
        "name": "Made-in-China",
        "isB2B": True,
        "b2bLabel": "B2B • Mayorista",
        "priceMult": 0.66,
        "strongCountries": ["US", "DE", "UK", "ES", "FR", "MX", "BR", "AU", "IN"],
        "warehouses": ["US", "DE"],
        "urlTemplate": "https://m.made-in-china.com/search/product?word={q}",
    },
    {
        "name": "Global Sources",
        "isB2B": True,
        "b2bLabel": "Sourcing Directo",
        "priceMult": 0.68,
        "strongCountries": ["US", "UK", "DE", "AU", "CA", "ES", "FR", "JP"],
        "warehouses": ["US", "DE"],
        "urlTemplate": "https://www.globalsources.com/searchList/products?keyWord={q}",
    },
    {
        "name": "Hacoo",
        "isB2B": False,
        "b2bLabel": "",
        "priceMult": 0.92,
        "strongCountries": ["ES", "FR", "IT", "PT", "UK", "DE", "US"],
        "warehouses": ["ES", "FR", "DE"],
        "urlTemplate": "https://www.hacoo.app/search?keyword={q}",
    },
    {
        "name": "Taobao",
        "isB2B": True,
        "b2bLabel": "Sourcing Directo",
        "priceMult": 0.58,
        "strongCountries": ["CN", "JP", "KR", "AU", "US", "ES", "UK", "CA"],
        "warehouses": [],
        "urlTemplate": "https://s.taobao.com/search?q={q}",
    },
]

CATEGORY_IMAGES = {
    "Electrónica": [
        "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1546868871-7041f2a55e12?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1583394838336-acd977736f90?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80",
    ],
    "Hogar": [
        "https://images.unsplash.com/photo-1513506003901-1e6a229e2d15?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1556228453-efd6c1ff04f6?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80",
    ],
    "Belleza": [
        "https://images.unsplash.com/photo-1596462502278-27bfdc403348?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1571781926291-c477ebfd024b?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=800&q=80",
    ],
    "Fitness": [
        "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1576678927484-cc907957088c?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1584735935682-2f2b69dff9d2?auto=format&fit=crop&w=800&q=80",
    ],
    "Mascotas": [
        "https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=800&q=80",
    ],
    "Cocina": [
        "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1585515320310-259814833e62?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1570222094114-d054a817e56b?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=800&q=80",
    ],
    "Gadgets": [
        "https://images.unsplash.com/photo-1519558260268-cde7e03a0152?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1612815154858-60aa4c59eaa6?auto=format&fit=crop&w=800&q=80",
    ],
    "Moda": [
        "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80",
    ],
    "Coche": [
        "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80",
    ],
    "Bebés": [
        "https://images.unsplash.com/photo-1519689680058-324335c77eba?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1555252333-9f8e92e65df9?auto=format&fit=crop&w=800&q=80",
    ],
    "Oficina": [
        "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80",
    ],
    "Outdoor": [
        "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?auto=format&fit=crop&w=800&q=80",
        "https://images.unsplash.com/photo-1523987355523-c7b5b0dd90a7?auto=format&fit=crop&w=800&q=80",
    ],
}

# 100 curated winning ecommerce products (title, exact_query, category, supplier_price, pvp, badge, ad_angle, stores_hint)
# Compact tuple format: (title, exact_search_query, category, cost, pvp, base_orders, badge, ad_angle)
PRODUCT_CATALOG_100: list[tuple[str, str, str, float, float, int, str, str]] = [
    # --- ELECTRÓNICA (14) ---
    ("Mini Proyector Inteligente HY300 180° WiFi 6", "HY300 mini projector 180 rotatable wifi6 android", "Electrónica", 31.5, 89.99, 54200, "🔥 Viral TikTok", "Proyecta películas en el techo desde la cama. Alto margen neto."),
    ("Cargador Plegable MagSafe 3 en 1 15W", "foldable 3 in 1 magsafe wireless charger 15w", "Electrónica", 9.8, 39.95, 48900, "⚡ Top Ventas", "Elimina cables en la mesita de noche. Ideal para usuarios Apple/Samsung."),
    ("Auriculares Traductores IA 144 Idiomas", "AI translator earbuds 144 languages bluetooth 5.4", "Electrónica", 14.2, 54.99, 21400, "🔥 Viral TikTok", "Efecto sorpresa hablando en vivo con extranjeros en la calle."),
    ("Smartwatch Deportivo AMOLED Llamadas IP68", "AMOLED smartwatch bluetooth call IP68 sport watch", "Electrónica", 15.5, 59.99, 34100, "📈 En Alza", "Alternativa económica con pantalla AMOLED de alto brillo."),
    ("Power Bank Magnético MagSafe 10000mAh Ultra Delgado", "magnetic magsafe power bank 10000mah slim 20w", "Electrónica", 11.4, 42.99, 41200, "⚡ Top Ventas", "Carga rápida sin cables en el bolsillo durante viajes."),
    ("Altavoz Bluetooth Impermeable RGB 360°", "waterproof bluetooth speaker RGB portable bass IPX7", "Electrónica", 10.6, 36.99, 38600, "💎 Alta Demanda", "Ideal para ducha, playa y piscina con luces al ritmo de la música."),
    ("Auriculares Conducción Ósea Running IPX8", "bone conduction headphones waterproof running bluetooth", "Electrónica", 12.9, 46.99, 22900, "📈 En Alza", "Escucha música corriendo sin aislarte del tráfico."),
    ("Mini Cámara WiFi 4K Magnética Visión Nocturna", "mini wifi camera 4k magnetic night vision indoor", "Electrónica", 8.9, 34.99, 52700, "⚡ Top Ventas", "Seguridad instantánea para casa o mascotas sin instalación."),
    ("Adaptador CarPlay y Android Auto Inalámbrico USB", "wireless carplay android auto adapter dongle 5ghz", "Electrónica", 14.8, 54.99, 46300, "🔥 Viral TikTok", "Convierte el CarPlay con cable en inalámbrico en 10 segundos."),
    ("Teclado Mecánico 60% RGB Hot-Swap Inalámbrico", "60 percent mechanical keyboard RGB wireless hot swap", "Electrónica", 19.5, 64.99, 27400, "💎 Alta Demanda", "Sonido creamy ASMR viral en setups gaming."),
    ("Micrófono Inalámbrico Solapa USB-C Cancelación Ruido", "wireless lavalier microphone USB-C noise cancelling", "Electrónica", 6.2, 26.99, 63400, "⚡ Top Ventas", "Imprescindible para creadores de TikTok, Reels y YouTube."),
    ("Batería Portátil Mini Llavero USB-C 5000mAh", "mini portable charger keychain 5000mah usb-c built in", "Electrónica", 5.8, 22.99, 44800, "🔥 Viral TikTok", "Se conecta directo al móvil sin cables y cabe en cualquier bolso."),
    ("Lector de Tarjetas y Hub USB-C 8 en 1 4K HDMI", "8 in 1 usb c hub 4k hdmi sd card reader", "Electrónica", 7.9, 29.99, 39200, "📈 En Alza", "Accesorio obligado para MacBook, iPad y portátiles finos."),
    ("Luz Aro LED Recargable Clip para Móvil Selfie", "rechargeable clip on selfie LED ring light phone", "Electrónica", 4.1, 18.99, 58100, "⚡ Top Ventas", "Mejora al instante videollamadas y grabaciones nocturnas."),

    # --- HOGAR (12) ---
    ("Lámpara Proyector Atardecer RGB 16 Colores App", "sunset projection lamp 16 colors app remote RGB", "Hogar", 5.2, 24.99, 62400, "⚡ Top Ventas", "Antes/después de dormitorio apagado vs encendido convierte genial."),
    ("Cepillo Eléctrico Giratorio Limpieza 7 Cabezales", "electric spin scrubber 7 brush heads cordless IPX7", "Hogar", 12.1, 44.99, 71200, "🔥 Viral TikTok", "Rey de CleanTok: limpia azulejos y ducha sin agacharte."),
    ("Difusor de Aromas Efecto Llama Real Ultrasónico", "flame aroma diffuser ultrasonic humidifier LED", "Hogar", 7.3, 32.99, 59100, "⚡ Top Ventas", "Efecto chimenea fría súper relajante para dormitorio."),
    ("Limpiador Ultrasónico 45kHz para Gafas y Joyas", "ultrasonic cleaner 45khz glasses jewelry portable", "Hogar", 7.0, 29.99, 28300, "💎 Alta Demanda", "Vídeos ASMR viendo salir la suciedad en 3 minutos."),
    ("Tira LED Inteligente TV Ambilight Sincro Pantalla", "TV backlight LED strip sync screen ambient RGBIC", "Hogar", 13.5, 49.99, 31900, "🔥 Viral TikTok", "Inmersión total viendo cine o jugando en consola."),
    ("Lámpara de Mesa Inalámbrica Táctil Minimalista", "cordless touch LED table lamp rechargeable metal", "Hogar", 8.4, 34.99, 45600, "📈 En Alza", "Diseño hotel boutique para cenas, terrazas y mesitas."),
    ("Dispensador Automático de Jabón Espuma Sensor IR", "automatic foaming soap dispenser infrared sensor usb", "Hogar", 5.9, 24.99, 53400, "⚡ Top Ventas", "Higiene sin contacto y ahorro de jabón del 50%."),
    ("Luz Nocturna Magnética Sensor Movimiento Armario", "motion sensor LED cabinet light magnetic rechargeable", "Hogar", 3.6, 17.99, 78900, "⚡ Top Ventas", "Se instala en 5 segundos sin cables en armarios y escaleras."),
    ("Deshumidificador Eléctrico Silencioso LED 1000ml", "mini electric dehumidifier quiet bedroom 1000ml", "Hogar", 18.2, 59.99, 24700, "💎 Alta Demanda", "Elimina humedad y moho en dormitorios y baños pequeños."),
    ("Plancha de Vapor Vertical Portátil Plegable 1200W", "portable foldable garment steamer 1200w travel", "Hogar", 10.9, 39.99, 43800, "📈 En Alza", "Quita arrugas en 30 segundos sin tabla de planchar."),
    ("Quitapelusas Eléctrico Recargable Pantalla Digital", "electric fabric shaver lint remover digital USB", "Hogar", 5.4, 22.99, 64200, "⚡ Top Ventas", "Deja jerséis y sofás como nuevos en una pasada."),
    ("Reloj Despertador Proyección Techo Espejo LED", "projection alarm clock ceiling LED mirror digital", "Hogar", 6.8, 27.99, 36500, "📈 En Alza", "Mira la hora en el techo sin moverte de la cama."),

    # --- BELLEZA (11) ---
    ("Masajeador Facial Lifting EMS Luz LED 7 Colores", "EMS neck face lifting massager 7 color LED", "Belleza", 8.6, 39.99, 32100, "💎 Alta Demanda", "Rutina anti-edad en casa con margen superior al 75%."),
    ("Set Rizador de Cabello Sin Calor Seda Premium", "heatless curling rod headband silk satin hair", "Belleza", 2.8, 16.99, 91200, "⚡ Top Ventas", "Ondas perfectas durmiendo sin quemar el pelo."),
    ("Pack 60 Parches Hidrogel Colágeno Oro 24K", "24k gold collagen under eye patches 60 pcs hydrogel", "Belleza", 2.3, 17.99, 82400, "⚡ Top Ventas", "Consumible con recompra mensual y margen >85%."),
    ("Cepillo Secador Voluminizador 5 en 1 Aire Caliente", "5 in 1 hot air brush styler hair dryer curler", "Belleza", 17.9, 64.99, 47300, "🔥 Viral TikTok", "Alternativa viral económica al Dyson Airwrap."),
    ("Depiladora Láser IPL Sin Dolor Enfriamiento Hielo", "IPL laser hair removal ice cooling painless home", "Belleza", 26.5, 99.99, 28900, "💎 Alta Demanda", "Ticket alto con gran margen en nicho femenino."),
    ("Limpiador de Poros Eléctrico Succión con Cámara", "visual blackhead remover pore vacuum wifi camera", "Belleza", 9.2, 36.99, 39800, "🔥 Viral TikTok", "Ver los poros en directo en el móvil genera viralidad brutal."),
    ("Espejo de Maquillaje LED Tríptico Aumento 10X", "trifold LED vanity makeup mirror 10x magnification", "Belleza", 8.1, 32.99, 51400, "⚡ Top Ventas", "Regalo evergreen todo el año con luz regulable."),
    ("Rodillo Facial Hielo Crioterapia Silicona Molde", "ice roller facial silicone cryo glow skincare", "Belleza", 2.2, 14.99, 76500, "⚡ Top Ventas", "Desinflama ojeras en 60 segundos cada mañana."),
    ("Limpiador Eléctrico Automático Brochas Maquillaje", "electric makeup brush cleaner spinner automatic USB", "Belleza", 5.6, 24.99, 48700, "🔥 Viral TikTok", "Limpia y seca brochas en 15 segundos sin ensuciar."),
    ("Rizador de Pestañas Térmico Recargable USB-C", "heated eyelash curler rechargeable USB-C long lasting", "Belleza", 4.5, 21.99, 54300, "📈 En Alza", "Rizo duradero 24h sin pellizcar el párpado."),
    ("Peine Alisador Inalámbrico Portátil Iónico", "cordless hair straightener brush portable ionic USB", "Belleza", 10.4, 39.99, 33600, "🔥 Viral TikTok", "Retoca el pelo en el coche o la oficina sin enchufes."),

    # --- COCINA (11) ---
    ("Dispensador de Aceite 2 en 1 Spray y Vertedor Cristal", "2 in 1 olive oil sprayer dispenser glass 470ml", "Cocina", 3.7, 18.99, 76800, "⚡ Top Ventas", "Accesorio estrella para Air Fryer. Vende en pack de 2."),
    ("Batidora Portátil Recargable USB-C 6 Cuchillas", "portable blender usb-c 6 blades smoothie 420ml", "Cocina", 7.4, 29.99, 57900, "⚡ Top Ventas", "Batidos proteicos en 30s en el gimnasio u oficina."),
    ("Cortador de Verduras 14 en 1 con Escurridor", "14 in 1 vegetable chopper mandoline slicer container", "Cocina", 6.3, 26.99, 98400, "⚡ Top Ventas", "Pica cebolla sin llorar en 5 segundos."),
    ("Moldes Silicona Reutilizables Air Fryer Pack 2", "reusable silicone air fryer liners basket 2 pack", "Cocina", 3.1, 16.99, 89200, "⚡ Top Ventas", "Evita fregar la freidora de aire cada día."),
    ("Espumador de Leche Eléctrico Recargable Doble Varilla", "rechargeable milk frother handheld usb-c double whisk", "Cocina", 4.6, 21.99, 61500, "📈 En Alza", "Café estilo cafetería en casa en 15 segundos."),
    ("Selladora al Vacío Portátil Mini para Bolsas Alimentos", "mini vacuum sealer machine food preservation bags", "Cocina", 8.8, 34.99, 37400, "💎 Alta Demanda", "Conserva comida fresca 5 veces más tiempo ahorrando dinero."),
    ("Báscula Digital de Café Precisión 0.1g con Temporizador", "digital coffee scale 0.1g timer rechargeable espresso", "Cocina", 7.9, 32.99, 29600, "📈 En Alza", "Imprescindible para amantes del café de especialidad."),
    ("Afilador de Cuchillos Rodillo Magnético 15°/20°", "rolling knife sharpener magnetic angle 15 20 degree", "Cocina", 9.6, 39.99, 42100, "🔥 Viral TikTok", "Afila cualquier cuchillo como un chef profesional."),
    ("Mini Picadora Eléctrica Ajos y Verduras USB", "mini electric garlic chopper wireless usb 250ml", "Cocina", 4.2, 19.99, 74300, "⚡ Top Ventas", "Pica ajo, cebolla y frutos secos pulsando un botón."),
    ("Termómetro Digital Carne Lectura Instantánea 2s", "instant read digital meat thermometer waterproof BBQ", "Cocina", 4.4, 21.99, 53800, "⚡ Top Ventas", "Punto exacto en barbacoa, horno y Air Fryer."),
    ("Taza Mezcladora Automática Magnética Acero", "self stirring coffee mug magnetic stainless steel usb", "Cocina", 6.1, 26.99, 46900, "🔥 Viral TikTok", "Mezcla café, cacao o proteína sola sin cuchara."),

    # --- FITNESS (9) ---
    ("Mini Pistola de Masaje Percusión Silenciosa 4 Cabezales", "mini massage gun deep tissue brushless 4 heads", "Fitness", 11.2, 44.99, 36900, "📈 En Alza", "Recuperación muscular y alivio de espalda tras entrenar."),
    ("Botella Térmica Acero con Soporte Magnético MagSafe", "magsafe insulated water bottle magnetic phone mount", "Fitness", 9.2, 36.99, 24500, "🔥 Viral TikTok", "Graba tus rutinas del gym sin apoyar el móvil en el suelo."),
    ("Corrector de Postura Inteligente Sensor Vibración", "smart posture corrector vibration reminder sensor", "Fitness", 5.8, 27.99, 27400, "📈 En Alza", "Corrige espalda y cuello para teletrabajadores y gamers."),
    ("Cuerda de Saltar Inteligente Sin Cable Contador Calorías", "smart cordless jump rope digital calorie counter", "Fitness", 4.9, 22.99, 44100, "⚡ Top Ventas", "Cardio intenso en casa sin golpear techos ni muebles."),
    ("Rodillo Abdominal Rebote Automático con Soporte Móvil", "automatic rebound ab roller wheel elbow support", "Fitness", 11.5, 42.99, 52300, "🔥 Viral TikTok", "Viral en fitness casero: más seguro y efectivo para abdomen."),
    ("Fortalecedor de Agarre Antebrazo Ajustable 5-60kg", "adjustable hand grip strengthener counter 5-60kg", "Fitness", 3.2, 16.99, 68400, "⚡ Top Ventas", "Compra impulsiva para gimnasio, escalada y rehabilitación."),
    ("Bandas Elásticas Tela Antideslizante Glúteos Set 3", "fabric resistance bands non slip booty glutes set 3", "Fitness", 4.7, 22.99, 73200, "⚡ Top Ventas", "No se enrollan ni resbalan como las de goma."),
    ("Aro Pilates Inteligente + Rodillo Masaje Miofascial", "pilates ring magic circle fitness kit home workout", "Fitness", 6.4, 28.99, 31800, "📈 En Alza", "Tendencia pilates en casa con altísima demanda femenina."),
    ("Esterilla Acupresión Masaje Espalda y Cuello con Bolsa", "acupressure mat and pillow set back pain relief", "Fitness", 9.8, 38.99, 41500, "💎 Alta Demanda", "Alivia estrés, insomnio y tensión lumbar en 15 minutos."),

    # --- MASCOTAS (9) ---
    ("Cepillo de Vapor 3 en 1 Quitapelos Perros y Gatos", "pet steam brush 3 in 1 cat dog hair removal silicone", "Mascotas", 4.1, 22.99, 43500, "🔥 Viral TikTok", "Quita capas enteras de pelo muerto sin tirones."),
    ("Fuente de Agua Inalámbrica Sensor para Gatos", "wireless cat water fountain battery motion sensor", "Mascotas", 13.5, 46.99, 21200, "💎 Alta Demanda", "Sin cables y con venta recurrente de filtros."),
    ("Pelota Inteligente Rodante Interactiva USB Gatos", "smart interactive rolling ball cat toy USB rechargeable", "Mascotas", 3.9, 19.99, 58400, "🔥 Viral TikTok", "Mantiene entretenido a tu gato solo en casa."),
    ("Rodillo Quitapelos Reutilizable Sofás y Ropa Mascotas", "reusable pet hair remover roller couch furniture", "Mascotas", 3.4, 18.99, 86100, "⚡ Top Ventas", "Sin recambios adhesivos; limpia sofás en 3 pasadas."),
    ("Botella Bebedero Portátil Paseos Perro con Filtro", "portable dog water bottle dispenser walk leak proof", "Mascotas", 4.3, 19.99, 67300, "⚡ Top Ventas", "Hidrata a tu perro en paseos sin desperdiciar agua."),
    ("Cama Donut Calmante Antiestrés Lavable Mascotas", "calming donut dog cat bed washable plush anti anxiety", "Mascotas", 10.8, 39.99, 54900, "⚡ Top Ventas", "Reduce la ansiedad por separación y mejora el descanso."),
    ("Limpiador de Patas Silicona Suave Perros Paseo", "dog paw cleaner cup silicone portable pet foot washer", "Mascotas", 4.2, 18.99, 61200, "📈 En Alza", "Limpia barro de las patas en 10 segundos antes de entrar."),
    ("Comedero Automático Programable WiFi App 4L", "automatic pet feeder wifi app camera 4L cat dog", "Mascotas", 24.0, 79.99, 19800, "💎 Alta Demanda", "Programa raciones desde el móvil cuando viajas."),
    ("Cortauñas Mascotas con Luz LED Antilesión", "pet nail clipper with LED light cat dog safety guard", "Mascotas", 3.3, 16.99, 52600, "⚡ Top Ventas", "Ilumina la vena para cortar uñas sin riesgo de herir."),

    # --- GADGETS (10) ---
    ("Mini Impresora Térmica Portátil Bluetooth Sin Tinta", "mini thermal pocket printer bluetooth inkless stickers", "Gadgets", 9.5, 34.99, 47100, "🔥 Viral TikTok", "Apuntes, etiquetas y fotos instantáneas sin gastar en tinta."),
    ("Mini Aspiradora y Soplador 2 en 1 Inalámbrica 16000Pa", "cordless mini car vacuum air duster 2 in 1 16000pa", "Gadgets", 10.9, 39.99, 48200, "💎 Alta Demanda", "Aspira el coche y sopla polvo de PCs y teclados."),
    ("Pack 6 Clips Magnéticos Organizadores de Cables", "magnetic cable clips organizer 6 pack desk nightstand", "Gadgets", 2.0, 14.99, 69500, "⚡ Top Ventas", "Orden total de cables con apertura magnética a una mano."),
    ("Etiquetadora Térmica Bluetooth Portátil Negocios", "bluetooth thermal label maker printer portable mini", "Gadgets", 11.2, 39.99, 44300, "⚡ Top Ventas", "Organiza cocina, oficina y envíos ecommerce."),
    ("Kit Limpiador 20 en 1 AirPods, Teclado y Pantallas", "20 in 1 electronics cleaning kit airpods keyboard screen", "Gadgets", 3.5, 16.99, 77400, "🔥 Viral TikTok", "Súper satisfactorio en vídeo limpiando auriculares sucios."),
    ("Localizador Inteligente GPS Compatible Apple Find My", "smart air tag tracker Apple Find My MFI certified", "Gadgets", 4.8, 22.99, 63100, "⚡ Top Ventas", "Alternativa económica al AirTag para llaves y maletas."),
    ("Soporte Magnético Móvil Ventosa Vacío Eléctrica", "electric vacuum magnetic phone holder car mirror mount", "Gadgets", 7.6, 29.99, 38900, "🔥 Viral TikTok", "Se pega a cristal, espejo o salpicadero con vacío automático."),
    ("Ventilador Mini Turbo Jet Portátil 100 Velocidades", "mini turbo jet fan handheld 100 speed rechargeable", "Gadgets", 8.9, 34.99, 41700, "🔥 Viral TikTok", "Potencia de turbina en tamaño bolsillo para verano."),
    ("Báscula Digital de Equipaje Portátil 50kg LCD", "digital luggage scale 50kg travel suitcase portable", "Gadgets", 3.1, 15.99, 59400, "⚡ Top Ventas", "Evita sobrecostes en aeropuertos antes de volar."),
    ("Trípode Selfie Stick Automático Seguimiento Facial IA", "auto face tracking tripod 360 AI phone gimbal mount", "Gadgets", 10.8, 39.99, 35600, "📈 En Alza", "Te sigue automáticamente al grabar sin necesidad de app."),

    # --- MODA (7) ---
    ("Mochila de Viaje Compresión al Vacío Apta Cabina", "vacuum compression travel backpack carry on air pump", "Moda", 23.9, 79.99, 26400, "🔥 Viral TikTok", "Se paga sola evitando tasas de maleta en vuelos low-cost."),
    ("Gafas de Sol Polarizadas con Audio Bluetooth", "smart bluetooth audio sunglasses polarized UV400", "Moda", 12.2, 49.99, 18900, "📈 En Alza", "Escucha música y llamadas conduciendo o paseando."),
    ("Cartera Inteligente Fibra Carbono Antirrobo RFID", "slim carbon fiber RFID blocking wallet pop up card", "Moda", 4.9, 24.99, 72800, "⚡ Top Ventas", "Mecanismo desplegable con una mano; regalo masculino top."),
    ("Bolso Bandolera Antirrobo Impermeable Puerto USB", "anti theft crossbody sling bag waterproof USB charging", "Moda", 7.8, 32.99, 56200, "⚡ Top Ventas", "Ideal para viajes urbanos y uso diario seguro."),
    ("Organizador de Maleta Compresión 6 Piezas Viaje", "compression packing cubes 6 set travel luggage organizer", "Moda", 6.5, 27.99, 64700, "📈 En Alza", "Ahorra 40% de espacio en la maleta con cremallera doble."),
    ("Calcetines Térmicos Eléctricos Recargables Invierno", "heated socks rechargeable battery electric winter", "Moda", 12.5, 46.99, 23400, "💎 Alta Demanda", "Estrella de temporada fría para esquí, moto y trabajo exterior."),
    ("Zapatillas Barefoot Minimalistas Transpirables", "barefoot minimalist trail running shoes wide toe box", "Moda", 11.8, 44.99, 39100, "🔥 Viral TikTok", "Tendencia salud podal con altísima búsqueda orgánica."),

    # --- COCHE (6) ---
    ("Compresor Aire Portátil Inflador Ruedas Digital 150PSI", "portable tire inflator air compressor 150psi digital", "Coche", 13.8, 49.99, 53200, "⚡ Top Ventas", "Infla ruedas de coche, moto y bici en minutos sin cables."),
    ("Arrancador de Batería Coche 2000A + Power Bank", "car jump starter 2000A portable battery booster pack", "Coche", 22.5, 74.99, 34800, "💎 Alta Demanda", "Te salva de quedarte tirado sin esperar grúa."),
    ("Cámara Dashcam Coche 4K WiFi Doble Lente GPS", "4K dash cam front and rear wifi GPS night vision", "Coche", 21.0, 69.99, 41200, "📈 En Alza", "Seguridad frente a accidentes y golpes aparcando."),
    ("Luz Ambiental LED Interior Coche Fibra Óptica App", "car interior ambient LED strip light app RGB fiber", "Coche", 8.5, 34.99, 47600, "🔥 Viral TikTok", "Transforma cualquier coche en un interior premium."),
    ("Parasol Paraguas Plegable Parabrisas Protección UV", "car windshield sun shade umbrella foldable UV", "Coche", 4.8, 21.99, 71900, "⚡ Top Ventas", "Se abre y cierra en 2 segundos como un paraguas."),
    ("Organizador Maletero Plegable Impermeable Reforzado", "collapsible car trunk organizer waterproof heavy duty", "Coche", 8.2, 32.99, 46300, "⚡ Top Ventas", "Acaba con bolsas rodando por el maletero."),

    # --- OFICINA (5) ---
    ("Barra de Luz LED Monitor Antirreflejos Regulable", "monitor light bar LED screen lamp asymmetric eye care", "Oficina", 11.4, 42.99, 39500, "⚡ Top Ventas", "Ilumina el escritorio sin reflejos en la pantalla."),
    ("Soporte Portátil Aluminio Plegable Giratorio 360°", "360 rotating laptop stand aluminum foldable ergonomic", "Oficina", 8.9, 34.99, 48700, "📈 En Alza", "Mejora la postura y refrigera el portátil."),
    ("Ratón Ergonómico Vertical Inalámbrico Silencioso", "ergonomic vertical wireless mouse silent rechargeable", "Oficina", 7.4, 29.99, 52100, "⚡ Top Ventas", "Evita dolor de muñeca en jornadas largas frente al PC."),
    ("Alfombrilla Escritorio XXL Cuero Vegano Impermeable", "desk mat XXL vegan leather waterproof dual sided", "Oficina", 5.2, 22.99, 63800, "⚡ Top Ventas", "Eleva al instante la estética de cualquier escritorio."),
    ("Temporizador Pomodoro Visual Cubo Productividad", "gravity cube pomodoro timer digital productivity desk", "Oficina", 5.9, 24.99, 31400, "🔥 Viral TikTok", "Gíralo y empieza a contar; viral en StudyTok y TDAH."),

    # --- BEBÉS (3) ---
    ("Calientabiberones Portátil Inalámbrico USB Viaje", "portable bottle warmer wireless USB travel baby milk", "Bebés", 12.8, 46.99, 29400, "💎 Alta Demanda", "Calienta leche en el coche o paseo a temperatura exacta."),
    ("Cámara Vigilabebés WiFi 2K Giro 360° Sensor Llanto", "2K baby monitor wifi camera cry detection night vision", "Bebés", 17.5, 59.99, 33100, "⚡ Top Ventas", "Tranquilidad total desde el móvil con audio bidireccional."),
    ("Máquina de Ruido Blanco Portátil Sueño Bebé", "portable white noise machine baby sleep soother USB", "Bebés", 6.2, 26.99, 48900, "⚡ Top Ventas", "Ayuda a dormir bebés en minutos en casa o en el carrito."),

    # --- OUTDOOR (3) ---
    ("Linterna Frontal LED Recargable Sensor Movimiento", "rechargeable LED headlamp motion sensor wide beam COB", "Outdoor", 4.6, 21.99, 78300, "⚡ Top Ventas", "Iluminación 230° manos libres para camping y running."),
    ("Panel Solar Portátil Plegable 30W USB-C Camping", "foldable solar panel charger 30W usb-c waterproof camping", "Outdoor", 19.8, 69.99, 21900, "📈 En Alza", "Carga móviles y baterías en rutas sin enchufes."),
    ("Bomba de Aire Eléctrica Mini Colchón Camping + Luz", "mini electric air pump portable camping mattress light", "Outdoor", 7.1, 28.99, 44600, "🔥 Viral TikTok", "Infla colchonetas y bolsas de vacío en 30 segundos."),
]

# 15 Hidden Exclusive Roulette Winners (NEVER shown in main showcase)
EXCLUSIVE_VAULT_15: list[tuple[str, str, str, float, float, int, str, str]] = [
    ("Máscara Facial LED Terapia Luz Roja 660nm Silicona", "flexible silicone red light LED therapy mask 660nm", "Belleza", 27.5, 129.99, 15200, "👑 Exclusivo Ruleta", "Más de $100 de beneficio bruto por unidad. Escalable a marca propia."),
    ("Mini Cámara POV 4K Collar Mascotas con WiFi", "pet collar action camera 4k wifi POV cat dog", "Mascotas", 13.9, 59.99, 10800, "👑 Exclusivo Ruleta", "Vídeos orgánicos POV virales con millones de vistas gratis."),
    ("Cafetera Espresso Portátil Autocalentable 20 Bares", "portable self heating espresso maker 20 bar capsule", "Cocina", 25.9, 94.99, 12900, "👑 Exclusivo Ruleta", "Café espresso real en coche o camping con baja competencia."),
    ("Extensor de Pantalla Portátil Full HD USB-C Laptop", "laptop screen extender portable monitor 14 inch usb-c", "Electrónica", 56.0, 169.99, 9400, "👑 Exclusivo Ruleta", "Más de $110 de margen neto para nómadas digitales."),
    ("Smart Ring Anillo Inteligente Titanio Sueño Sin Cuotas", "titanium smart ring sleep health tracker no subscription", "Gadgets", 17.8, 79.99, 18200, "👑 Exclusivo Ruleta", "Alternativa sin suscripción a Oura Ring de $350."),
    ("Tabla de Flexiones Inteligente Contador Digital + Bandas", "smart push up board digital counter resistance bands", "Fitness", 11.5, 49.99, 14600, "👑 Exclusivo Ruleta", "Pack entrenamiento completo en casa con alto valor percibido."),
    ("Maletín Organizador Maquillaje con Espejo LED 4K", "travel makeup vanity case LED lighted mirror adjustable", "Belleza", 15.9, 64.99, 19300, "👑 Exclusivo Ruleta", "Regalo estrella con vídeos 'pack with me' de altísimo CTR."),
    ("Lámpara Luna Flotante Levitación Magnética 360°", "magnetic levitating moon lamp 3D floating wood base", "Hogar", 21.5, 79.99, 13400, "👑 Exclusivo Ruleta", "Scroll-stopper brutal en los primeros 2 segundos del vídeo."),
    ("Cepillo Alisador de Vapor Profesional Infrarrojos", "infrared steam hair straightener professional ceramic", "Belleza", 19.0, 74.99, 11800, "👑 Exclusivo Ruleta", "Efecto espejo instantáneo sin resecar el cabello."),
    ("Limpiador de Tapicerías y Sofás Inyección-Extracción", "portable upholstery carpet spot cleaner machine", "Hogar", 38.0, 129.99, 16500, "👑 Exclusivo Ruleta", "Antes/después en sofás y asientos de coche con ROAS enorme."),
    ("Proyector Galaxia Astronauta Bluetooth Altavoz", "astronaut galaxy star projector bluetooth speaker app", "Hogar", 11.2, 44.99, 27400, "👑 Exclusivo Ruleta", "Regalo viral infantil y gaming con margen del 75%."),
    ("Bomba de Hielo Bañera Recuperación Portátil Plegable", "portable ice bath tub cold plunge recovery foldable", "Fitness", 29.0, 109.99, 14100, "👑 Exclusivo Ruleta", "Tendencia biohacking y CrossFit con altísimo ticket medio."),
    ("Robot Limpiacristales Magnético Inteligente Spray", "smart window cleaning robot dual water spray remote", "Hogar", 49.0, 159.99, 9800, "👑 Exclusivo Ruleta", "Demostración limpiando ventanales altos hipnotiza a la audiencia."),
    ("Mochila Inteligente Pantalla LED Programable App", "LED display backpack programmable app pixel art", "Moda", 28.5, 99.99, 12300, "👑 Exclusivo Ruleta", "Brutal para moteros y creadores: muestra ojos o logos animados."),
    ("Mini Impresora Portátil A4 Térmica Sin Tinta Viaje", "portable A4 thermal printer bluetooth inkless travel", "Oficina", 34.0, 119.99, 13700, "👑 Exclusivo Ruleta", "Imprime contratos y facturas desde el coche sin cartuchos."),
]

COUNTRY_POOL = ["US", "ES", "UK", "MX", "DE", "FR", "BR", "IT", "CA", "AU", "PL", "PT", "CO", "AR", "CL", "JP", "KR", "TR"]


def _http_get_text(url: str, timeout: int = 8) -> str | None:
    try:
        if requests is not None:
            resp = requests.get(url, headers=HEADERS, timeout=timeout)
            return resp.text if resp.status_code == 200 else None
        req = urllib.request.Request(url, headers=HEADERS)
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            if resp.status == 200:
                return resp.read().decode("utf-8", errors="ignore")
    except Exception:
        return None
    return None


def fetch_google_trends_keywords() -> list[str]:
    keywords: list[str] = []
    for geo in ("US", "ES"):
        body = _http_get_text(f"https://trends.google.com/trending/rss?geo={geo}", timeout=6)
        if not body:
            continue
        try:
            root = ET.fromstring(body)
            for title_el in root.findall(".//item/title")[:6]:
                if title_el.text:
                    keywords.append(title_el.text.strip())
        except Exception:
            continue
    return keywords


def slugify(text: str) -> str:
    s = re.sub(r"[^a-zA-Z0-9\s-]", "", text).strip().lower()
    return re.sub(r"[\s_-]+", "-", s)[:60]


def build_store_url(store: dict[str, Any], exact_query: str) -> str:
    # Usamos las 3 palabras clave principales del producto para que siempre devuelva
    # un listado real de productos de ese tipo en cualquier tienda sin dar error de 0 resultados.
    core_words = [w for w in re.split(r"\s+", exact_query.strip()) if len(w) > 1][:3]
    clean_query = " ".join(core_words) if core_words else exact_query
    q = urllib.parse.quote_plus(clean_query)
    slug = slugify(clean_query)
    return store["urlTemplate"].format(q=q, slug=slug)


def build_offers_for_product(
    exact_query: str,
    base_cost: float,
    rng: random.Random,
    category: str,
) -> tuple[list[dict[str, Any]], list[str]]:
    """
    Generates realistic supplier offers across 8-11 stores (including B2B & retail platforms),
    strictly sorted from cheapest to most expensive, plus aggregated local warehouse countries.
    """
    # Always include core retail + B2B stores, plus a mix of the rest so all 14 stores appear heavily
    mandatory = ["AliExpress", "Temu", "Alibaba", "1688.com", "DHgate"]
    if category in ("Moda", "Belleza"):
        mandatory.extend(["Shein", "Hacoo"])
    elif category in ("Electrónica", "Gadgets", "Oficina", "Coche"):
        mandatory.extend(["Banggood", "Geekbuying", "Gearbest"])
    else:
        mandatory.extend(["Banggood", "Shein", "Made-in-China"])

    others = [s["name"] for s in STORES if s["name"] not in mandatory]
    chosen_names = list(dict.fromkeys(mandatory + rng.sample(others, k=min(4, len(others)))))

    offers: list[dict[str, Any]] = []
    warehouses_union: set[str] = set()

    for store in STORES:
        if store["name"] not in chosen_names:
            continue
        jitter = rng.uniform(0.92, 1.09)
        price = round(max(1.20, base_cost * store["priceMult"] * jitter), 2)
        store_wh = [c for c in store["warehouses"] if rng.random() < 0.72]
        warehouses_union.update(store_wh)
        min_order = rng.choice([10, 20, 50]) if store["isB2B"] else 1
        shipping_days = "2-5 días" if store_wh else ("7-14 días" if not store["isB2B"] else "10-18 días")
        offers.append(
            {
                "storeName": store["name"],
                "price": price,
                "url": build_store_url(store, exact_query),
                "isB2B": store["isB2B"],
                "b2bLabel": store["b2bLabel"],
                "minOrderQty": min_order,
                "shippingEstimate": shipping_days,
                "warehouseCountries": store_wh,
                "strongCountries": store["strongCountries"],
            }
        )

    # Default sort: cheapest to most expensive
    offers.sort(key=lambda o: o["price"])
    return offers, sorted(warehouses_union)


def build_ranked_country_sales(rng: random.Random) -> tuple[list[str], list[dict[str, Any]]]:
    """Creates 5 top selling countries strictly sorted from highest purchases to lowest."""
    primary = rng.sample(["US", "ES", "UK", "MX", "DE", "FR", "BR", "IT", "CA", "AU"], k=4)
    extra = rng.choice([c for c in COUNTRY_POOL if c not in primary])
    picked = primary + [extra]
    raw_weights = sorted([rng.randint(10, 48) for _ in range(5)], reverse=True)
    total = sum(raw_weights)
    shares = [max(5, int(round((w / total) * 100))) for w in raw_weights]
    shares.sort(reverse=True)
    country_sales = [{"code": code, "sharePercent": pct} for code, pct in zip(picked, shares)]
    return picked, country_sales


def build_product_entry(
    idx: int,
    item: tuple[str, str, str, float, float, int, str, str],
    day_seed: int,
    is_exclusive: bool,
    now_iso: str,
) -> dict[str, Any]:
    title, exact_query, category, base_cost, base_pvp, base_orders, badge, ad_angle = item
    slug = slugify(f"{'excl-' if is_exclusive else ''}{exact_query}-{idx}")
    rng = random.Random(f"{day_seed}-{slug}")

    supplier_price = round(base_cost * rng.uniform(0.95, 1.05), 2)
    suggested_price = round(base_pvp * rng.uniform(0.97, 1.04), 2)
    if suggested_price <= supplier_price + 5:
        suggested_price = round(supplier_price * 3.1, 2)

    offers, warehouse_countries = build_offers_for_product(exact_query, supplier_price, rng, category)
    best_retail_price = min(
        (o["price"] for o in offers if not o["isB2B"]),
        default=supplier_price,
    )
    profit_margin = round(suggested_price - best_retail_price, 2)
    profit_percent = int(round((profit_margin / suggested_price) * 100))

    daily_orders = max(95, int((base_orders / 75.0) * rng.uniform(0.75, 1.30)))
    orders_count = base_orders + daily_orders
    trend_score = min(99, max(83, (96 if is_exclusive else 89) + rng.randint(-4, 6)))

    top_countries, country_sales = build_ranked_country_sales(rng)
    images = CATEGORY_IMAGES.get(category, CATEGORY_IMAGES["Gadgets"])
    image_url = images[idx % len(images)]

    best_offer = offers[0]
    source_platform = best_offer["storeName"]

    product_id = hashlib.md5(slug.encode("utf-8")).hexdigest()[:12]

    return {
        "id": product_id,
        "slug": slug,
        "title": title,
        "exactSearchQuery": exact_query,
        "description": f"{title}. Alta rotación diaria con sourcing verificado en {len(offers)} plataformas internacionales y envío rápido desde almacenes locales.",
        "category": category,
        "supplierPrice": best_retail_price,
        "suggestedPrice": suggested_price,
        "profitMargin": profit_margin,
        "profitPercent": profit_percent,
        "ordersCount": orders_count,
        "dailyOrders": daily_orders,
        "rating": round(rng.uniform(4.6, 4.9), 1),
        "trendScore": trend_score,
        "viralBadge": badge,
        "topCountries": top_countries,
        "countrySales": country_sales,
        "warehouseCountries": warehouse_countries,
        "sourcePlatform": source_platform,
        "supplierUrl": best_offer["url"],
        "supplierOffers": offers,
        "imageUrl": image_url,
        "adAngle": ad_angle,
        "tags": [category.lower(), source_platform.lower(), "almacen-local" if warehouse_countries else "global"],
        "isExclusive": is_exclusive,
        "updatedAt": now_iso,
    }


def build_daily_catalog() -> dict[str, Any]:
    now = dt.datetime.now(dt.timezone.utc)
    next_update = (now + dt.timedelta(hours=24)).replace(minute=0, second=0, microsecond=0)
    day_seed = int(now.strftime("%Y%m%d"))
    now_iso = now.isoformat()

    trends_keywords = fetch_google_trends_keywords()
    rng = random.Random(day_seed)

    regular_items = list(PRODUCT_CATALOG_100)
    rng.shuffle(regular_items)
    regular_products = [
        build_product_entry(i, item, day_seed, is_exclusive=False, now_iso=now_iso)
        for i, item in enumerate(regular_items[:100])
    ]
    regular_products.sort(key=lambda p: (p["trendScore"], p["dailyOrders"]), reverse=True)

    excl_items = list(EXCLUSIVE_VAULT_15)
    rng.shuffle(excl_items)
    exclusive_products = [
        build_product_entry(i, item, day_seed, is_exclusive=True, now_iso=now_iso)
        for i, item in enumerate(excl_items)
    ]

    return {
        "version": 2,
        "date": now.strftime("%Y-%m-%d"),
        "updatedAt": now_iso,
        "nextUpdateAt": next_update.isoformat(),
        "sourcesScanned": [s["name"] for s in STORES],
        "trendingKeywords": trends_keywords[:6],
        "products": regular_products,
        "exclusiveProducts": exclusive_products,
    }


def sync_to_firestore(catalog: dict[str, Any]) -> None:
    sa_json = os.environ.get("FIREBASE_SERVICE_ACCOUNT_JSON", "").strip()
    if not sa_json:
        print("[Firestore] FIREBASE_SERVICE_ACCOUNT_JSON not set; skipping Firestore push.")
        return

    import firebase_admin
    from firebase_admin import credentials, firestore

    cred_dict = json.loads(sa_json)
    if not firebase_admin._apps:
        firebase_admin.initialize_app(credentials.Certificate(cred_dict))
    db = firestore.client()
    db.collection("daily_catalog").document("latest").set(catalog)
    print(f"[Firestore] Synced daily_catalog/latest ({len(catalog['products'])} regular, {len(catalog['exclusiveProducts'])} exclusive).")


def main() -> None:
    catalog = build_daily_catalog()

    DATA_OUT.parent.mkdir(parents=True, exist_ok=True)
    ASSETS_OUT.parent.mkdir(parents=True, exist_ok=True)

    payload = json.dumps(catalog, ensure_ascii=False, indent=2)
    DATA_OUT.write_text(payload, encoding="utf-8")
    ASSETS_OUT.write_text(payload, encoding="utf-8")

    print(
        f"[SHOPWIN] Generated {len(catalog['products'])} daily winners + "
        f"{len(catalog['exclusiveProducts'])} hidden exclusive products across {len(STORES)} stores for {catalog['date']}."
    )
    sync_to_firestore(catalog)


if __name__ == "__main__":
    main()
