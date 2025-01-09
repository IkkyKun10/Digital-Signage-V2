package com.sentuh.dsv2.data.utils

import android.os.Environment
import java.io.File

object FileUtils {
    val directory = Environment.DIRECTORY_DCIM + File.separator + "SentuhOS/Resource"
    val downloadDir = Environment.getExternalStorageDirectory() // File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SentuhOS")
    val rootDir = downloadDir.absolutePath
}