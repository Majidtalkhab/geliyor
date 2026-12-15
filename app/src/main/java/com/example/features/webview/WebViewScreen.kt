package com.example.features.webview

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.ui.GeliYorLogo
import com.example.core.ui.GoldGradientButton
import com.example.core.util.isAllowedInAppUrl
import com.example.core.util.openExternalUrl
import com.example.data.remote.RemoteApiClient
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WhiteText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun WebViewScreen(
    url: String,
    title: String,
    postBodyBytes: ByteArray? = null,
    onSitePageFinished: ((String) -> Unit)? = null,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var refreshSignal by remember { mutableIntStateOf(0) }
    var showingCachedSnapshot by remember { mutableStateOf(false) }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onClose()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Custom GeliYor WebView Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepPurple)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    val wv = webViewRef
                    if (wv != null && wv.canGoBack()) wv.goBack() else onClose()
                },
                modifier = Modifier.testTag("webview_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = GoldLight)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = title.ifBlank { "گلیور" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = WhiteText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (showingCachedSnapshot) {
                        Text(
                            text = "کش آفلاین",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(RoyalPurple.copy(alpha = 0.7f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = url,
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = { refreshSignal++ },
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = "بارگذاری مجدد", tint = WhiteText)
            }
            IconButton(onClick = { openExternalUrl(context, url) }) {
                Icon(Icons.Outlined.OpenInBrowser, contentDescription = "باز کردن در مرورگر", tint = GoldLight)
            }
        }

        GeliYorWebViewBody(
            url = url,
            postBodyBytes = postBodyBytes,
            refreshSignal = refreshSignal,
            onCachedSnapshotStateChanged = { showingCachedSnapshot = it },
            onSitePageFinished = onSitePageFinished,
            onWebViewCreated = { webViewRef = it },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GeliYorWebViewBody(
    url: String,
    modifier: Modifier = Modifier,
    postBodyBytes: ByteArray? = null,
    refreshSignal: Int = 0,
    handleBackNavigation: Boolean = false,
    onCachedSnapshotStateChanged: ((Boolean) -> Unit)? = null,
    onSitePageFinished: ((String) -> Unit)? = null,
    onWebViewCreated: ((WebView) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var loadProgress by remember { mutableIntStateOf(15) }
    var hasError by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            hasError = false
            isLoading = true
            onCachedSnapshotStateChanged?.invoke(false)
            webViewRef?.apply {
                settings.cacheMode = WebSettings.LOAD_NO_CACHE
                loadUrl(this.url ?: url)
            }
        }
    }

    if (handleBackNavigation && canGoBack) {
        BackHandler {
            webViewRef?.goBack()
        }
    }

    Column(modifier = modifier.background(DarkBackground)) {
        if (isLoading) {
            LinearProgressIndicator(
                progress = { (loadProgress / 100f).coerceIn(0.1f, 1f) },
                color = Gold,
                trackColor = DeepPurple,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            loadsImagesAutomatically = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                        }
                        CookieManager.getInstance().setAcceptCookie(true)
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                                if (newProgress >= 90) isLoading = false
                                canGoBack = view?.canGoBack() == true
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, startedUrl: String?, favicon: Bitmap?) {
                                isLoading = true
                                hasError = false
                                canGoBack = view?.canGoBack() == true
                            }

                            override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                                isLoading = false
                                canGoBack = view?.canGoBack() == true
                                // Restore fast cache-first mode after any forced refresh
                                view?.settings?.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                                runCatching { CookieManager.getInstance().flush() }

                                val pageUrl = finishedUrl ?: url
                                onSitePageFinished?.invoke(pageUrl)
                                if (postBodyBytes == null && pageUrl.startsWith("http") && isAllowedInAppUrl(pageUrl)) {
                                    scope.launch(Dispatchers.IO) {
                                        RemoteApiClient.prefetchWebPageToDisk(ctx, pageUrl)
                                    }
                                }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?,
                            ) {
                                if (request?.isForMainFrame == true) {
                                    val targetUrl = request.url?.toString() ?: url
                                    val snapshot = RemoteApiClient.readHtmlSnapshot(ctx, targetUrl)
                                    if (!snapshot.isNullOrBlank() && view != null) {
                                        hasError = false
                                        isLoading = false
                                        onCachedSnapshotStateChanged?.invoke(true)
                                        view.loadDataWithBaseURL(targetUrl, snapshot, "text/html", "UTF-8", targetUrl)
                                    } else {
                                        isLoading = false
                                        hasError = true
                                    }
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean {
                                val targetUrl = request?.url?.toString() ?: return false
                                return if (isAllowedInAppUrl(targetUrl)) {
                                    onCachedSnapshotStateChanged?.invoke(false)
                                    false
                                } else {
                                    openExternalUrl(ctx, targetUrl)
                                    true
                                }
                            }
                        }

                        if (postBodyBytes != null) {
                            postUrl(url, postBodyBytes)
                        } else if (!RemoteApiClient.isNetworkAvailable(ctx)) {
                            val snapshot = RemoteApiClient.readHtmlSnapshot(ctx, url)
                            if (!snapshot.isNullOrBlank()) {
                                onCachedSnapshotStateChanged?.invoke(true)
                                loadDataWithBaseURL(url, snapshot, "text/html", "UTF-8", url)
                            } else {
                                loadUrl(url)
                            }
                        } else {
                            loadUrl(url)
                        }
                        webViewRef = this
                        onWebViewCreated?.invoke(this)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            // Custom luxury loading overlay while initial frame loads
            if (isLoading && loadProgress < 45 && !hasError) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground.copy(alpha = 0.92f)),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GeliYorLogo(size = 74.dp)
                        CircularProgressIndicator(color = Gold)
                        Text(
                            text = "در حال بارگذاری سریع از گلیور...",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldLight,
                        )
                    }
                }
            }

            if (hasError) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground)
                        .padding(24.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GeliYorLogo(size = 68.dp)
                        Text(
                            text = "اتصال به صفحه با مشکل مواجه شد",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "لطفاً اتصال اینترنت خود را بررسی کنید و دوباره تلاش نمایید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        GoldGradientButton(
                            text = "تلاش مجدد",
                            onClick = {
                                hasError = false
                                isLoading = true
                                webViewRef?.apply {
                                    settings.cacheMode = WebSettings.LOAD_NO_CACHE
                                    loadUrl(url)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(0.7f),
                        )
                    }
                }
            }
        }
    }
}
