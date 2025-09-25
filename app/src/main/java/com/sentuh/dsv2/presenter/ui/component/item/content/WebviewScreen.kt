package com.sentuh.dsv2.presenter.ui.component.item.content

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.sentuh.dsv2.presenter.utils.extractUrlFromJsonFile
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File

/**
 * @author riezky maisyar
 */

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebviewScreen(
    modifier: Modifier = Modifier,
    file: File,
    isLoadingPage: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val sourceWebsite = remember(file) {
        extractUrlFromJsonFile(file)
    }

    Log.d("WebviewScreen", "sourceWebsite: $sourceWebsite")

    AndroidView(
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = true
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isLoadingPage.invoke(false)
                    }
                }

                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.setSupportZoom(true)
                settings.allowFileAccess = true
                settings.domStorageEnabled = true
                settings.loadsImagesAutomatically = true
                settings.mediaPlaybackRequiresUserGesture = false

                settings.loadWithOverviewMode = true
                settings.displayZoomControls = true
                settings.builtInZoomControls = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                settings.allowContentAccess = true
                settings.setSupportMultipleWindows(true)
                settings.javaScriptCanOpenWindowsAutomatically = true
                settings.databaseEnabled = true
            }
        },
        modifier = modifier,
        update = { webview ->
            isLoadingPage.invoke(true)
            sourceWebsite?.let {
                webview.loadUrl(it)
            } ?: webview.loadData("<h2>Error: URL not found</h2>", "text/html", "UTF-8")
        }
    )
}