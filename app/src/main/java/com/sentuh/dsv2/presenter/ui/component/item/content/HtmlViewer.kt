package com.sentuh.dsv2.presenter.ui.component.item.content

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

/**
 * @author riezky maisyar
 */

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlViewer(
    modifier: Modifier = Modifier,
    file: File,
    isLoading: (Boolean) -> Unit
) {
    val context = LocalContext.current

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                // Konfigurasi WebView
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isLoading.invoke(false) // Sembunyikan loading indicator
                    }
                }

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    allowFileAccess = true
                    setSupportZoom(true)
                    builtInZoomControls = true
                    displayZoomControls = false
                }
            }
        },
        update = { webView ->
            isLoading.invoke(true) // Tampilkan loading indicator
            // Load file HTML dari internal storage
            loadHtmlFromInternalStorage(context, webView, file.absolutePath)
        },
        modifier = modifier
    )
}

private fun loadHtmlFromInternalStorage(
    context: Context,
    webView: WebView,
    filePath: String,
) {
    try {
        val fileInputStream = context.openFileInput(filePath)
        val htmlContent = fileInputStream.bufferedReader().use { it.readText() }
        fileInputStream.close()

        // Load konten HTML ke WebView
        // Parameter kedua adalah baseURL, ketiga adalah mimeType
        webView.loadDataWithBaseURL(
            null,
            htmlContent,
            "text/html",
            "UTF-8",
            null
        )
    } catch (e: Exception) {
        e.printStackTrace()
        // Handle error - mungkin tampilkan pesan error
        webView.loadData("<html><body><h1>Error loading file</h1></body></html>", "text/html", "UTF-8")
    }
}