package com.example.imageapp.presentation.profileScreen

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.MotionEvent
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.example.imageapp.presentation.components.HideStatusBar
import com.example.imageapp.presentation.components.ProTooBar
import com.example.imageapp.utils.rememberWindowInsetsController
import kotlinx.coroutines.delay

private const val AUTO_HIDE_MILLIS = 2000L

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun ProfileScreen(
    profileLink: String,
    onBackClick: () -> Unit,
) {
    HideStatusBar()

    val isDarkTheme = isSystemInDarkTheme()
    val windowInsetsController = rememberWindowInsetsController()
    var showBars by remember { mutableStateOf(true) }
    var isTouching by remember { mutableStateOf(false) }
    var touchCount by remember { mutableIntStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var pageName by rememberSaveable(profileLink) {
        mutableStateOf(
            Uri.parse(profileLink).lastPathSegment
                ?.takeIf { it.startsWith("@") }
                ?: "Profile"
        )
    }

    // Auto hide after the finger is lifted
    LaunchedEffect(touchCount, isTouching, hasError) {
        if (!isTouching && !hasError) {
            delay(AUTO_HIDE_MILLIS)
            showBars = false
        }
    }

    // Navigation bar follows the top bar
    LaunchedEffect(showBars) {
        if (showBars) {
            windowInsetsController.show(WindowInsetsCompat.Type.navigationBars())
        } else {
            windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
        }
    }

    // Hide the status bar again once the screen transition has finished
    LaunchedEffect(Unit) {
        delay(800)
        windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
    }

    DisposableEffect(Unit) {
        onDispose {
            windowInsetsController.show(WindowInsetsCompat.Type.navigationBars())
        }
    }

    BackHandler {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            onBackClick()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // Full screen web page
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true

                    // Dark mode for web pages
                    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                        WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, true)
                    }
                    // Avoid a white flash while loading
                    if (isDarkTheme) {
                        setBackgroundColor(android.graphics.Color.BLACK)
                    }

                    // Any touch shows the bars
                    setOnTouchListener { _, event ->
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                isTouching = true
                                showBars = true
                            }

                            MotionEvent.ACTION_UP,
                            MotionEvent.ACTION_CANCEL -> {
                                isTouching = false
                                touchCount++
                            }
                        }
                        false // let the page scroll and click normally
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(
                            view: WebView?,
                            url: String?,
                            favicon: Bitmap?
                        ) {
                            isLoading = true
                            hasError = false
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                hasError = true
                                showBars = true
                                isLoading = false
                            }
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean {
                            val scheme = request.url.scheme
                            if (scheme == "http" || scheme == "https") return false

                            runCatching {
                                view.context.startActivity(
                                    Intent(Intent.ACTION_VIEW, request.url)
                                )
                            }
                            return true
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            progress = newProgress
                        }

                        override fun onReceivedTitle(view: WebView?, title: String?) {
                            if (title?.contains("(@") == true) {
                                pageName = title.substringBefore("(@").trim()
                            }
                        }
                    }

                    loadUrl(profileLink)
                    webView = this
                }
            },
            onRelease = {
                webView = null
                it.destroy()
            }
        )

        if (hasError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Couldn't load the profile",
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = { webView?.reload() }) {
                    Text(text = "Retry")
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            )
        }

        // Animated transparent top bar
        AnimatedVisibility(
            visible = showBars,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it }
        ) {
            ProTooBar(
                title = pageName,
                onBackClick = onBackClick
            )
        }
    }
}