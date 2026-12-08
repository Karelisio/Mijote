package com.karelisio.mijote.ui.importer

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.karelisio.mijote.R
import com.karelisio.mijote.ui.common.MIcon
import kotlinx.serialization.json.Json

// True when the page declares a schema.org Recipe (JSON-LD or microdata), as v1.
private const val DETECT_RECIPE_JS =
    "(function(){try{var s=document.querySelectorAll('script[type=\"application/ld+json\"]');" +
        "for(var i=0;i<s.length;i++){if(/\"@type\"\\s*:\\s*(\\[[^\\]]*)?\"Recipe\"/.test(s[i].textContent))return true;}" +
        "return !!document.querySelector('[itemtype*=\"schema.org/Recipe\"]');}catch(e){return false;}})()"

private const val OUTER_HTML_JS = "(function(){return document.documentElement.outerHTML;})()"

/**
 * In-app recipe browser (v1 `RecipeBrowserActivity`): browse a recipe site, then "Import this
 * recipe" hands the rendered page to [onImport] (its HTML, null when it cannot be read: the URL is
 * then fetched). https only, no JavaScript bridge, no file or content access.
 */
@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(startUrl: String, onClose: () -> Unit, onImport: (url: String, html: String?) -> Unit) {
    val context = LocalContext.current
    // The page shown, kept across recreation (rotation): the WebView reopens it.
    var url by rememberSaveable { mutableStateOf(startUrl) }
    var title by remember { mutableStateOf("") }
    var progress by remember { mutableFloatStateOf(0f) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var hasRecipe by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }

    val webView = remember {
        WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }
            val detect = Runnable { evaluateJavascript(DETECT_RECIPE_JS) { hasRecipe = it == "true" } }
            fun scheduleDetection(delayMs: Long) {
                removeCallbacks(detect)
                postDelayed(detect, delayMs)
            }
            fun pageChanged(view: WebView, pageUrl: String?) {
                pageUrl?.let { url = it }
                canGoBack = view.canGoBack()
                canGoForward = view.canGoForward()
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val target = request.url
                    return when (target.scheme?.lowercase()) {
                        "https" -> false
                        // Clear text is refused: the same page over https, as the import does.
                        "http" -> true.also { if (request.isForMainFrame) view.loadUrl(target.buildUpon().scheme("https").build().toString()) }
                        // App links (intent:, market:, apps' own schemes) are ignored: stay on the web.
                        else -> true
                    }
                }

                override fun onPageStarted(view: WebView, pageUrl: String?, favicon: Bitmap?) {
                    hasRecipe = false
                    pageChanged(view, pageUrl)
                }

                override fun onPageFinished(view: WebView, pageUrl: String?) {
                    pageChanged(view, pageUrl)
                    removeCallbacks(detect)
                    post(detect)
                    // Some sites inject their structured data after load.
                    postDelayed(detect, 1500)
                }

                override fun doUpdateVisitedHistory(view: WebView, pageUrl: String?, isReload: Boolean) {
                    pageChanged(view, pageUrl)
                    scheduleDetection(800)
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    progress = newProgress / 100f
                }

                override fun onReceivedTitle(view: WebView, pageTitle: String?) {
                    title = pageTitle.orEmpty()
                }
            }
            if (url.startsWith("https://", ignoreCase = true)) loadUrl(url)
        }
    }
    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }
    BackHandler(enabled = canGoBack) { webView.goBack() }

    val importPage = {
        if (!importing) {
            importing = true
            val pageUrl = webView.url ?: url
            webView.evaluateJavascript(OUTER_HTML_JS) { value ->
                // A JSON string literal, "null" when the page has no document.
                val html = runCatching { Json.decodeFromString<String?>(value) }.getOrNull()
                onImport(pageUrl, html)
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(title.ifEmpty { host(url) }, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                host(url),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    navigationIcon = { IconButton(onClick = onClose) { MIcon(R.drawable.ic_close, stringResource(R.string.common_close)) } },
                )
                Box(Modifier.fillMaxWidth().height(3.dp)) {
                    if (progress < 1f) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        bottomBar = {
            BottomAppBar(
                actions = {
                    IconButton(onClick = webView::goBack, enabled = canGoBack) { MIcon(R.drawable.ic_arrow_back, stringResource(R.string.common_back)) }
                    IconButton(onClick = webView::goForward, enabled = canGoForward) {
                        MIcon(R.drawable.ic_arrow_forward, stringResource(R.string.import_browser_forward))
                    }
                    IconButton(onClick = webView::reload) { MIcon(R.drawable.ic_refresh, stringResource(R.string.import_browser_reload)) }
                },
                floatingActionButton = {
                    // Expanded when the page declares a recipe; importing any page stays possible.
                    val label = stringResource(R.string.import_browser_import)
                    ExtendedFloatingActionButton(
                        text = { Text(label) },
                        icon = { MIcon(R.drawable.ic_download, if (hasRecipe) null else label) },
                        onClick = importPage,
                        expanded = hasRecipe,
                        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                    )
                },
            )
        },
    ) { padding ->
        AndroidView(factory = { webView }, modifier = Modifier.fillMaxSize().padding(padding))
    }
}

private fun host(url: String): String = url.toUri().host?.removePrefix("www.") ?: url
