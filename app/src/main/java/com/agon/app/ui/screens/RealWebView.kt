
package com.agon.app.ui.screens

import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun RealWebViewContent(
    url: String,
    isDesktopSite: Boolean,
    reloadTrigger: Int,
    backTrigger: Int,
    forwardTrigger: Int,
    onPageStarted: () -> Unit,
    onProgressChanged: (Int) -> Unit,
    onPageFinished: (String, String?) -> Unit,
    onPageError: () -> Unit
) {
    val context = LocalContext.current

    val currentOnPageStarted = rememberUpdatedState(onPageStarted)
    val currentOnProgressChanged = rememberUpdatedState(onProgressChanged)
    val currentOnPageFinished = rememberUpdatedState(onPageFinished)
    val currentOnPageError = rememberUpdatedState(onPageError)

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
                    favicon: Bitmap?
                ) {
                    currentOnPageStarted.value()
                }

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    if (url != null) {
                        currentOnPageFinished.value(
                            url,
                            view?.title
                        )
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        currentOnPageError.value()
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {

                override fun onProgressChanged(
                    view: WebView?,
                    newProgress: Int
                ) {
                    currentOnProgressChanged.value(newProgress)
                }
            }
        }
    }

    LaunchedEffect(url, isDesktopSite) {
        if (url.isNotBlank() && webView.url != url) {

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

    LaunchedEffect(reloadTrigger) {
        if (reloadTrigger > 0) {
            if (webView.url.isNullOrBlank()) {
                if (url.isNotBlank()) {
                    webView.loadUrl(url)
                }
            } else {
                webView.reload()
            }
        }
    }

    LaunchedEffect(backTrigger) {
        if (backTrigger > 0 && webView.canGoBack()) {
            webView.goBack()
        }
    }

    LaunchedEffect(forwardTrigger) {
        if (forwardTrigger > 0 && webView.canGoForward()) {
            webView.goForward()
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
