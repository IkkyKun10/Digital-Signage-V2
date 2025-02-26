package com.sentuh.dsv2.presenter.ui.component.item.content

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import com.rizzi.bouquet.ResourceType
import com.rizzi.bouquet.VerticalPDFReader
import com.rizzi.bouquet.rememberVerticalPdfReaderState
import java.io.File

/**
 * @author riezky maisyar
 */

@Composable
fun PdfViewer(
    modifier: Modifier = Modifier,
    pdfFile: File
) {
    val pdfState = rememberVerticalPdfReaderState(
        isZoomEnable = true,
        resource = ResourceType.Local(
            uri = pdfFile.toUri()
        )
    )

    LaunchedEffect(key1 = pdfState.error) {
        pdfState.error?.let {
            Log.e("PdfViewer", "PdfViewer: $it")
        }
    }

    VerticalPDFReader(
        state = pdfState,
        modifier = modifier
    )
}