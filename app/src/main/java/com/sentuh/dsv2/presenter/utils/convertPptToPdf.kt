package com.sentuh.dsv2.presenter.utils

import android.content.Context
import com.aspose.slides.Presentation
import com.aspose.slides.SaveFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * @author riezky maisyar
 */

object PptToPdf {
    suspend fun convert(pptFile: File, context: Context) = withContext(Dispatchers.IO) {
        val pres = Presentation(pptFile.absolutePath)
        pres.save(File(context.cacheDir, pptFile.nameWithoutExtension + ".pdf").absolutePath, SaveFormat.Pdf)
    }
}