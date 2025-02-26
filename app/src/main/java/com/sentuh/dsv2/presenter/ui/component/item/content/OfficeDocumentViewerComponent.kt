package com.sentuh.dsv2.presenter.ui.component.item.content

import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import java.io.File

/**
 * @author riezky maisyar
 */

@Composable
fun OfficeDocumentViewerComponent(
    modifier: Modifier = Modifier,
    officeFile: File
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(false) }
    var contentUri by remember { mutableStateOf(Uri.EMPTY) }

    Box(
        modifier = modifier
    ) {
        AndroidView(
            factory = {
                WebView(context).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        allowFileAccess = true
                        domStorageEnabled = true
                        loadsImagesAutomatically = true
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isLoading = false
                        }
                    }

                    contentUri = try {
                        FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            officeFile
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
            },
            update = {
                if (contentUri != Uri.EMPTY) {
                    isLoading = true
                    val encodedUrl = Uri.encode(contentUri.toString())
                    it.loadUrl("https://docs.google.com/viewer?embedded=true&url=$encodedUrl")
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, Color.LightGray)
        )

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}