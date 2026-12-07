package com.shopwin.ecommerce.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shopwin.ecommerce.model.SupplierOffer
import com.shopwin.ecommerce.ui.i18n.AppStrings
import com.shopwin.ecommerce.ui.theme.ShopwinInk
import com.shopwin.ecommerce.ui.theme.ShopwinMuted
import com.shopwin.ecommerce.ui.theme.ShopwinPurple
import com.shopwin.ecommerce.ui.theme.ShopwinRed
import java.net.URLEncoder
import java.util.Locale

private const val MOBILE_CHROME_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36"

/**
 * Visor WebView integrado dentro de la propia app para abrir la tienda del producto
 * sin salir a apps/navegadores externos. Incluye User-Agent Chrome movil, cookies
 * habilitadas y respaldo automatico si la pagina devuelve error HTTP.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SupplierWebViewDialog(
    offer: SupplierOffer,
    productQuery: String,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val fallbackSearchUrl = remember(offer.url, productQuery) {
        val rootHost = extractRootDomain(Uri.parse(offer.url).host.orEmpty())
        val shortTerms = productQuery.trim().split(Regex("\\s+")).take(3).joinToString(" ")
        val query = URLEncoder.encode("site:$rootHost $shortTerms", "UTF-8")
        "https://www.google.com/search?q=$query"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .statusBarsPadding()
        ) {
            // Barra superior limpia y adaptable a todos los idiomas (sin textos rotos en vertical)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    val wv = webViewRef
                    if (wv != null && wv.canGoBack()) wv.goBack() else onDismiss()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ShopwinInk)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = offer.storeName,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = ShopwinInk,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = String.format(Locale.US, "$%.2f", offer.price),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = ShopwinRed,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = ShopwinMuted,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = strings.inAppStoreLabel,
                                color = ShopwinMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (offer.isB2B && offer.b2bLabel.isNotBlank()) {
                            Surface(
                                color = ShopwinPurple.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = offer.b2bLabel,
                                    color = ShopwinPurple,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { webViewRef?.reload() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload", tint = ShopwinInk)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = strings.close, tint = ShopwinInk)
                    }
                }
            }

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = ShopwinRed,
                    trackColor = Color(0xFFF3F4F6)
                )
            } else {
                HorizontalDivider(color = Color(0xFFE5E7EB))
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            var usedFallback = false
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.setSupportMultipleWindows(false)
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            settings.userAgentString = MOBILE_CHROME_UA
                            webChromeClient = android.webkit.WebChromeClient()

                            val cookieManager = CookieManager.getInstance()
                            cookieManager.setAcceptCookie(true)
                            cookieManager.setAcceptThirdPartyCookies(this, true)

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    isLoading = true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url ?: return true
                                    val scheme = target.scheme?.lowercase(Locale.US).orEmpty()
                                    // Bloquear unicamente saltos a apps externas (intent://, market://, temu://, etc.)
                                    // y permitir redirecciones HTTP/HTTPS normales de la tienda dentro del WebView.
                                    return scheme != "http" && scheme != "https"
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true && !usedFallback) {
                                        usedFallback = true
                                        view?.loadUrl(fallbackSearchUrl)
                                    }
                                }

                                override fun onReceivedHttpError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    errorResponse: WebResourceResponse?
                                ) {
                                    val status = errorResponse?.statusCode ?: 200
                                    if (request?.isForMainFrame == true && status >= 400 && !usedFallback) {
                                        usedFallback = true
                                        view?.loadUrl(fallbackSearchUrl)
                                    }
                                }
                            }
                            loadUrl(offer.url)
                            webViewRef = this
                        }
                    }
                )
            }
        }
    }
}

private fun extractRootDomain(host: String): String {
    val clean = host.lowercase(Locale.US).removePrefix("www.").removePrefix("m.").removePrefix("s.")
    val parts = clean.split(".")
    return if (parts.size >= 2) "${parts[parts.size - 2]}.${parts[parts.size - 1]}" else clean
}
