package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.local.PreferencesRepository
import com.example.data.model.BodyZone
import com.example.data.model.CapturedSermefPage
import com.example.designsystem.InkEmptyState
import com.example.designsystem.InkHairlineDivider
import com.example.designsystem.InkIconButton
import com.example.designsystem.InkPrimaryButton
import com.example.designsystem.InkTheme
import org.json.JSONObject

private const val CAPTURE_SERMEF_JS = """
(function() {
  try {
    var href = window.location.href || 'https://ejercicios.sermef.es/#/';
    var headingCandidates = [];
    var selectors = ['h1', 'h2', 'h3', '.card-title', '.title', '.titulo', '[class*="title"]', '[class*="nombre"]'];
    for (var s = 0; s < selectors.length; s++) {
      var nodes = document.querySelectorAll(selectors[s]);
      for (var i = 0; i < nodes.length; i++) {
        var txt = (nodes[i].innerText || '').trim().replace(/\s+/g, ' ');
        if (txt.length >= 4 && txt.length <= 120 && txt.toLowerCase() !== 'sermef') {
          headingCandidates.push(txt);
        }
      }
      if (headingCandidates.length > 0) break;
    }
    var title = headingCandidates.length > 0 ? headingCandidates[0] : (document.title || 'Ejercicio SERMEF');
    var hasVideo = document.querySelectorAll('video, iframe[src*="youtu"], iframe[src*="vimeo"], iframe[src*="video"]').length > 0;
    var snippet = '';
    var pNodes = document.querySelectorAll('p, li');
    for (var j = 0; j < pNodes.length; j++) {
      var pText = (pNodes[j].innerText || '').trim().replace(/\s+/g, ' ');
      if (pText.length >= 18 && pText.length <= 220) {
        snippet = pText;
        break;
      }
    }
    return JSON.stringify({
      title: title,
      url: href,
      hasVideo: hasVideo,
      snippet: snippet,
      bodyText: (document.body && document.body.innerText ? document.body.innerText.slice(0, 600) : '')
    });
  } catch (e) {
    return JSON.stringify({
      title: document.title || 'Ejercicio SERMEF',
      url: window.location.href || 'https://ejercicios.sermef.es/#/',
      hasVideo: false,
      snippet: '',
      bodyText: ''
    });
  }
})();
"""

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SermefBrowserScreen(
    initialUrl: String,
    pendingUrl: String?,
    onPendingUrlConsumed: () -> Unit,
    onUrlChanged: (String) -> Unit,
    onCaptureExercise: (CapturedSermefPage) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    val context = LocalContext.current

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var webViewInstanceKey by remember { mutableIntStateOf(0) }
    var rendererCrashCount by remember { mutableIntStateOf(0) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var currentUrl by remember { mutableStateOf(initialUrl.ifBlank { PreferencesRepository.DEFAULT_SERMEF_URL }) }
    var currentTitle by remember { mutableStateOf("ejercicios.sermef.es") }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var hasNetworkError by remember { mutableStateOf(false) }

    var fullScreenVideoView by remember { mutableStateOf<View?>(null) }
    var fullScreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    LaunchedEffect(pendingUrl) {
        if (!pendingUrl.isNullOrBlank()) {
            hasNetworkError = false
            rendererCrashed = false
            currentUrl = pendingUrl
            val wv = webViewRef
            if (wv != null) {
                wv.loadUrl(pendingUrl)
            } else {
                webViewInstanceKey++
            }
            onPendingUrlConsumed()
        }
    }

    BackHandler(enabled = fullScreenVideoView != null || canGoBack) {
        if (fullScreenVideoView != null) {
            fullScreenCallback?.onCustomViewHidden()
            fullScreenVideoView = null
            fullScreenCallback = null
        } else {
            webViewRef?.goBack()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            fullScreenCallback?.onCustomViewHidden()
            fullScreenVideoView = null
            fullScreenCallback = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.paper)
        ) {
            // Monochrome Ink WebView toolbar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.paper)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InkIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.sermef_back),
                        bordered = false,
                        enabled = canGoBack,
                        onClick = { webViewRef?.goBack() },
                        modifier = Modifier.testTag("sermef_back_button")
                    )
                    InkIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.sermef_forward),
                        bordered = false,
                        enabled = canGoForward,
                        onClick = { webViewRef?.goForward() },
                        modifier = Modifier.testTag("sermef_forward_button")
                    )
                    InkIconButton(
                        icon = Icons.Rounded.Home,
                        contentDescription = stringResource(R.string.sermef_home),
                        bordered = false,
                        onClick = {
                            hasNetworkError = false
                            currentUrl = PreferencesRepository.DEFAULT_SERMEF_URL
                            if (rendererCrashed || webViewRef == null) {
                                rendererCrashed = false
                                webViewInstanceKey++
                            } else {
                                webViewRef?.loadUrl(PreferencesRepository.DEFAULT_SERMEF_URL)
                            }
                        },
                        modifier = Modifier.testTag("sermef_home_button")
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = currentTitle,
                            style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.Bold),
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentUrl.removePrefix("https://"),
                            style = InkTheme.typography.caption,
                            color = colors.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InkIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.sermef_reload),
                        bordered = false,
                        onClick = {
                            hasNetworkError = false
                            if (rendererCrashed || webViewRef == null) {
                                rendererCrashed = false
                                webViewInstanceKey++
                            } else {
                                webViewRef?.reload()
                            }
                        },
                        modifier = Modifier.testTag("sermef_reload_button")
                    )
                    InkIconButton(
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.sermef_open_external),
                        bordered = false,
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl)))
                            }
                        },
                        modifier = Modifier.testTag("sermef_open_external_button")
                    )
                }

                if (progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = colors.ink,
                        trackColor = colors.hairline
                    )
                } else {
                    InkHairlineDivider()
                }
            }

            // Minimal monochrome helper tip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.paper)
            ) {
                Text(
                    text = stringResource(R.string.sermef_tip),
                    style = InkTheme.typography.caption,
                    color = colors.inkSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                InkHairlineDivider()
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (!rendererCrashed) {
                    key(webViewInstanceKey) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                                    }
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = true
                                        mediaPlaybackRequiresUserGesture = true
                                        loadWithOverviewMode = true
                                        useWideViewPort = true
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                    }
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            progress = newProgress
                                        }

                                        override fun onReceivedTitle(view: WebView?, title: String?) {
                                            if (!title.isNullOrBlank()) {
                                                currentTitle = title
                                            }
                                        }

                                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                            fullScreenCallback?.onCustomViewHidden()
                                            fullScreenVideoView = view
                                            fullScreenCallback = callback
                                        }

                                        override fun onHideCustomView() {
                                            fullScreenVideoView = null
                                            fullScreenCallback = null
                                        }
                                    }
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                            if (!url.isNullOrBlank()) {
                                                currentUrl = url
                                                onUrlChanged(url)
                                            }
                                            canGoBack = view?.canGoBack() == true
                                            canGoForward = view?.canGoForward() == true
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            if (!url.isNullOrBlank()) {
                                                currentUrl = url
                                                onUrlChanged(url)
                                            }
                                            canGoBack = view?.canGoBack() == true
                                            canGoForward = view?.canGoForward() == true
                                        }

                                        override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                            super.doUpdateVisitedHistory(view, url, isReload)
                                            if (!url.isNullOrBlank()) {
                                                currentUrl = url
                                                onUrlChanged(url)
                                            }
                                            canGoBack = view?.canGoBack() == true
                                            canGoForward = view?.canGoForward() == true
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?
                                        ) {
                                            if (request?.isForMainFrame == true) {
                                                hasNetworkError = true
                                            }
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: RenderProcessGoneDetail?
                                        ): Boolean {
                                            fullScreenVideoView = null
                                            fullScreenCallback = null
                                            if (view != null) {
                                                if (webViewRef === view) {
                                                    webViewRef = null
                                                }
                                                safelyDestroyWebView(view)
                                            }
                                            rendererCrashCount++
                                            if (rendererCrashCount <= 1) {
                                                webViewInstanceKey++
                                            } else {
                                                rendererCrashed = true
                                            }
                                            return true
                                        }
                                    }
                                    loadUrl(currentUrl)
                                    webViewRef = this
                                }
                            },
                            onRelease = { view ->
                                if (webViewRef === view) {
                                    webViewRef = null
                                }
                                safelyDestroyWebView(view)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.paper),
                        contentAlignment = Alignment.Center
                    ) {
                        InkEmptyState(
                            icon = Icons.Rounded.Refresh,
                            title = "El visor web se reinició",
                            subtitle = "El proceso del navegador web se detuvo por falta de memoria. Recárgalo para continuar explorando SERMEF.",
                            actionLabel = "Recargar SERMEF",
                            onActionClick = {
                                rendererCrashCount = 0
                                rendererCrashed = false
                                hasNetworkError = false
                                webViewInstanceKey++
                            }
                        )
                    }
                }

                if (hasNetworkError && !rendererCrashed) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.paper),
                        contentAlignment = Alignment.Center
                    ) {
                        InkEmptyState(
                            icon = Icons.Rounded.WifiOff,
                            title = "Sin conexión con ejercicios.sermef.es",
                            subtitle = "Comprueba tu conexión a Internet para ver el catálogo y los vídeos oficiales. Tus hábitos locales siguen funcionando sin conexión.",
                            actionLabel = "Reintentar",
                            onActionClick = {
                                hasNetworkError = false
                                val wv = webViewRef
                                if (wv != null) {
                                    wv.loadUrl(currentUrl)
                                } else {
                                    webViewInstanceKey++
                                }
                            }
                        )
                    }
                }

                // Monochrome inverted Ink capture CTA with paper frame border for contrast over web content
                InkPrimaryButton(
                    text = stringResource(R.string.sermef_capture_cta),
                    icon = Icons.Rounded.AddTask,
                    onClick = {
                        val wv = webViewRef
                        if (wv != null) {
                            wv.evaluateJavascript(CAPTURE_SERMEF_JS) { raw ->
                                val parsed = parseCapturedJson(raw, currentTitle, currentUrl)
                                onCaptureExercise(parsed)
                            }
                        } else {
                            onCaptureExercise(
                                CapturedSermefPage(
                                    title = currentTitle,
                                    url = currentUrl,
                                    bodyZone = BodyZone.inferFromText("$currentTitle $currentUrl"),
                                    hasVideo = false,
                                    snippet = ""
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .border(InkTheme.spacing.strokeStrong, colors.paper, shapes.control())
                        .testTag("sermef_capture_habit_fab")
                )
            }
        }

        // Fullscreen HTML5 video overlay
        val videoView = fullScreenVideoView
        if (videoView != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            (videoView.parent as? ViewGroup)?.removeView(videoView)
                            addView(
                                videoView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = {
                        fullScreenCallback?.onCustomViewHidden()
                        fullScreenVideoView = null
                        fullScreenCallback = null
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(24.dp))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Salir de pantalla completa",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

private fun parseCapturedJson(
    raw: String?,
    fallbackTitle: String,
    fallbackUrl: String
): CapturedSermefPage {
    if (raw.isNullOrBlank() || raw == "null") {
        return CapturedSermefPage(
            title = fallbackTitle,
            url = fallbackUrl,
            bodyZone = BodyZone.inferFromText("$fallbackTitle $fallbackUrl"),
            hasVideo = false,
            snippet = ""
        )
    }
    return runCatching {
        val unquoted = if (raw.startsWith("\"") && raw.endsWith("\"")) {
            JSONObject("{\"v\":$raw}").getString("v")
        } else {
            raw
        }
        val obj = JSONObject(unquoted)
        val title = obj.optString("title", fallbackTitle).ifBlank { fallbackTitle }
        val url = obj.optString("url", fallbackUrl).ifBlank { fallbackUrl }
        val hasVideo = obj.optBoolean("hasVideo", false)
        val snippet = obj.optString("snippet", "")
        val bodyText = obj.optString("bodyText", "")
        val zone = BodyZone.inferFromText("$title $url $snippet $bodyText")
        CapturedSermefPage(
            title = title,
            url = url,
            bodyZone = zone,
            hasVideo = hasVideo,
            snippet = snippet
        )
    }.getOrElse {
        CapturedSermefPage(
            title = fallbackTitle,
            url = fallbackUrl,
            bodyZone = BodyZone.inferFromText("$fallbackTitle $fallbackUrl"),
            hasVideo = false,
            snippet = ""
        )
    }
}

private fun safelyDestroyWebView(webView: WebView) {
    runCatching {
        webView.stopLoading()
        webView.onPause()
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.removeAllViews()
        webView.destroy()
    }
}

