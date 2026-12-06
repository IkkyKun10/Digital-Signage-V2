package com.sentuh.dsv2.data.utils

import android.app.PendingIntent
import android.content.Context
import android.hardware.usb.UsbManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.jahnen.libaums.core.UsbMassStorageDevice
import me.jahnen.libaums.core.fs.UsbFile
import me.jahnen.libaums.core.fs.UsbFileInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton


/**
 * @author riezky maisyar
 */

@Singleton
class UsbHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val ACTION_USB_PERMISSION = "com.sentuh.dsv2.USB_PERMISSION"
    private val usbManager: UsbManager by lazy {
        context.getSystemService(Context.USB_SERVICE) as UsbManager
    }

    suspend fun getFilesFromUsbDevice() : List<UsbFile> = withContext(Dispatchers.IO) {
        val devices = UsbMassStorageDevice.getMassStorageDevices(context)
        if (devices.isEmpty()) return@withContext emptyList()

        val device = devices[0]

        if (!usbManager.hasPermission(device.usbDevice)) {
            val permissionIntent = PendingIntent.getBroadcast(
                context,
                0,
                android.content.Intent(ACTION_USB_PERMISSION),
                PendingIntent.FLAG_IMMUTABLE
            )

            usbManager.requestPermission(device.usbDevice, permissionIntent)
            return@withContext emptyList()
        }

        device.init()
        val fs = device.partitions[0].fileSystem
        val root = fs.rootDirectory
        return@withContext root.listFiles().toList()
    }

    suspend fun copyFileToFile(file: UsbFile, dest: File) : Boolean = withContext(Dispatchers.IO) {
        try {
            // Check if destination exists and is a directory
            if (dest.exists() && dest.isDirectory) {
                // Create a new file inside the directory with the USB file's name
                val newDest = File(dest, file.name)
                return@withContext copyFileToActualFile(file, newDest)
            }

            // Check if a directory exists with the same name as our target file
            if (dest.exists() && dest.isDirectory) {
                dest.deleteRecursively()
            }

            return@withContext copyFileToActualFile(file, dest)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun copyFileToActualFile(file: UsbFile, dest: File): Boolean = withContext(Dispatchers.IO) {
        try {
            // Ensure parent directories exist
            dest.parentFile?.mkdirs()

            // If destination exists and is a directory, delete it
            if (dest.exists() && dest.isDirectory) {
                dest.deleteRecursively()
            }

            // Create the file if it doesn't exist
            if (!dest.exists()) {
                dest.createNewFile()
            }

            UsbFileInputStream(file).use { inputStream ->
                FileOutputStream(dest).use { outputStream ->
                    val buffer = ByteArray(8 * 1024)
                    var read: Int
                    while (inputStream.read(buffer).also { read = it } >= 0) {
                        if (read > 0) outputStream.write(buffer, 0, read)
                    }
                    outputStream.flush()
                }
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}