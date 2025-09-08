package com.sentuh.dsv2.data.utils

import android.R.attr.entries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * @author riezky maisyar
 */

fun zip(filesToCompress: List<String>, outputZipFilePath: String) {
    val buffer = ByteArray(1024)

    try {
        val fos = FileOutputStream(outputZipFilePath)
        val zos = ZipOutputStream(fos)

        filesToCompress.forEach { file ->
            val ze = ZipEntry(File(file).name)
            zos.putNextEntry(ze)
            val `in` = FileInputStream(file)
            while(true) {
                val len = `in`.read(buffer)
                if (len <= 0) break
                zos.write(buffer, 0, len)
            }

            `in`.close()
        }

        zos.closeEntry()
        zos.close()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

suspend fun unZip(
    zipFilePath: String,
    unzipDirectoryPath: String
) = withContext(Dispatchers.IO) {
    try {
        val unzipDir = File(unzipDirectoryPath)
        if (!unzipDir.exists()) {
            unzipDir.mkdirs()
        }

        val zipFile = File(zipFilePath)
        ZipFile(zipFile).unzip(unzipDir)
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

fun ZipFile.unzip(
    unzipDir: File
) {
    val destDirCanonical = unzipDir.canonicalFile
    val buffer = ByteArray(8 * 1024)

    val entries = entries()
    while (entries.hasMoreElements()) {
        val entry = entries.nextElement()
        val outFile = File(unzipDir, entry.name)

        // Prevent Zip Slip vulnerability
        val outCanonical = outFile.canonicalFile
        if (!outCanonical.path.startsWith(destDirCanonical.path + File.separator)) {
            // Skip or throw; here we skip unsafe entry
            continue
        }

        if (entry.isDirectory) {
            // Ensure directory exists
            outCanonical.mkdirs()
            continue
        }

        // Ensure parent directories exist
        outCanonical.parentFile?.mkdirs()

        // Stream copy from the zip entry to the file
        getInputStream(entry).use { input ->
            FileOutputStream(outCanonical).use { output ->
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                }
            }
        }
    }
}