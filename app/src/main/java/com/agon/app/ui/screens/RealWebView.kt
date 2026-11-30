
package com.agon.app.ui.screens

import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun RealWebViewContent(
    url: String,
    isDesktopSite: Boolean,
    onPageStarted: () -> Unit = {},
    onPageFinished: (String) -> Unit = {}
) {
    val context = LocalContext.current

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.mixedContentMode =
                WebSettings.MIXED_CONTENT_NEVER_ALLOW

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(
                    view: WebView?,
                    url: String?,
                    favicon: android.graphics.Bitmap?
                ) {
                    onPageStarted()
                }

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    if (url != null) onPageFinished(url)
                }
            }

            webChromeClient = WebChromeClient()
        }
    }

    LaunchedEffect(url, isDesktopSite) {
        if (url.isNotBlank()) {
            webView.settings.userAgentString =
                if (isDesktopSite) {
                    WebSettings.getDefaultUserAgent(context)
                        .replace("; wv", "")
                        .replace("Mobile", "")
                } else {
                    WebSettings.getDefaultUserAgent(context)
                }

            webView.loadUrl(url)
        }
    }

    AndroidView(
        factory = { webView },
        modifier = Modifier.fillMaxSize()
    )

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }
}
