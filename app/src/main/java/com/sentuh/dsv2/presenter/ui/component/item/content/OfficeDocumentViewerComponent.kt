package com.sentuh.dsv2.presenter.ui.component.item.content

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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

    Box(
        modifier = modifier
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = {
                openOfficeFile(context, officeFile)
            },
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                "Open Document"
            )
        }
    }

//    var path by remember(officeFile) { mutableStateOf<File?>(null) }
//
//    LaunchedEffect(true) {
//        val pdfFromPpt = PptToPdf.convert(officeFile, context)
//        Log.d("OfficeDocumentViewer", "OfficeDocumentViewerComponent: $pdfFromPpt")
//        path = File(context.cacheDir, officeFile.nameWithoutExtension + ".pdf")
//    }

//
//    val pdfState = rememberVerticalPdfReaderState(
//        isZoomEnable = true,
//        resource = ResourceType.Local(
//            uri = Uri.fromFile(File(context.cacheDir, officeFile.nameWithoutExtension + ".pdf"))
//        )
//    )
//
//    LaunchedEffect(key1 = pdfState.error) {
//        pdfState.error?.let {
//            Log.e("OfficeDocumentViewer", "OfficeDocumentViewerComponent: $it")
//        }
//    }
//
//    VerticalPDFReader(
//        state = pdfState,
//        modifier = modifier
//    )
}

private fun openOfficeFile(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val mimeType = when {
        file.name.endsWith(".doc", true) || file.name.endsWith(".docx", true) -> "application/*"
        file.name.endsWith(".xls", true) || file.name.endsWith(".xlsx", true) -> "application/*"
        file.name.endsWith(".ppt", true) || file.name.endsWith(".pptx", true) -> "application/*"
        else -> "*/*"
    }

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_LONG).show()
    }
}