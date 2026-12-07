# SHOPWIN — Escaparate de Productos Ganadores para Ecommerce (Android Nativo)

Aplicación nativa de Android (**Kotlin + Jetpack Compose + Material 3**) diseñada para vendedores de ecommerce que buscan los productos ganadores que más se están vendiendo cada día.

## Características principales
- **Actualización automática cada 24 horas**: Motor Python (`scraper/fetch_winning_products.py`) + **GitHub Actions** (`.github/workflows/daily-product-update.yml`) que recopila y actualiza cada 24h los productos ganadores del día y los productos exclusivos ocultos.
- **Acceso anónimo sin registro**: Autenticación anónima automática con **Firebase Auth** (sin pantallas de login ni formularios).
- **Diseño moderno estilo AliExpress**: Grid limpio de 2 columnas, métricas de rentabilidad (coste de proveedor, PVP recomendado, beneficio neto, % margen), volumen de pedidos, puntuación de tendencia y banderas de los países donde más se vende.
- **Filtros avanzados**: Rango de precio, países donde más se vende (`US`, `ES`, `UK`, `MX`, `DE`, `FR`, `BR`, `CA`, `AU`), categorías, margen mínimo, plataforma origen y ordenación.
- **Sistema de Monedas + Anuncio Bonificado (AdMob Rewarded)**: El usuario elige voluntariamente ver un anuncio bonificado a pantalla completa para ganar `+25` monedas.
- **Ruleta Superior de Productos Exclusivos (4 segundos)**: Canjea `50` monedas, confirma el giro, la ruleta gira durante 4 segundos y revela **1 producto ganador exclusivo oculto** (no listado en la pantalla principal, renovado cada 24h).
- **Favoritos permanentes (❤️)**: Guarda cualquier producto ganador o exclusivo en DataStore local para que nunca se pierda con las actualizaciones diarias.
- **Monetización AdMob**:
  - Banner permanentemente anclado en la parte inferior de la pantalla.
  - Anuncio intersticial cada **7 a 10 aperturas** de un producto ganador desde la pantalla principal.
  - Anuncio bonificado voluntario para conseguir monedas.

## Subir a GitHub y activar la actualización diaria (24h)
```powershell
gh auth login -h github.com
gh repo create shopwin-ecommerce --public --source=. --remote=origin --push
```
Una vez subido, el workflow `.github/workflows/daily-product-update.yml` se ejecutará automáticamente todos los días a las 06:00 UTC (y también puedes lanzarlo manualmente desde la pestaña **Actions** de GitHub).
