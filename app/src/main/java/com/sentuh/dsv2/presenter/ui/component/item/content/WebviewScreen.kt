package com.sentuh.dsv2.presenter.ui.component.item.content

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.sentuh.dsv2.presenter.utils.extractUrlFromJsonFile
import java.io.File

/**
 * @author riezky maisyar
 */

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebviewScreen(
    modifier: Modifier = Modifier,
    file: File
) {
    val context = LocalContext.current
    val sourceWebsite = remember {
        extractUrlFromJsonFile(file)
    }

    Log.d("WebviewScreen", "sourceWebsite: $sourceWebsite")

    AndroidView(
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()

                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.setSupportZoom(true)
            }
        },
        modifier = modifier,
        update = { webview ->
            sourceWebsite?.let {
                webview.loadUrl(it)
            } ?: webview.loadData("<h2>Error: URL not found</h2>", "text/html", "UTF-8")
        }
    )
}