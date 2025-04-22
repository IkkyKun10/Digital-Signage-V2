package com.sentuh.dsv2.data.utils

import android.os.Environment
import android.util.Log
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.model.WebSocketDomain
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

object FileUtils {
    val baseRoot: File =
        Environment.getExternalStorageDirectory() // File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SentuhOS")
    val dirSentuhOsFolder =
        baseRoot.absolutePath + File.separator + Environment.DIRECTORY_DOWNLOADS + File.separator + "SentuhOS"
    val dirSentuhOsFolderAndroidUnder12 = baseRoot.absolutePath + File.separator + "SentuhOS"

    val dirResource = dirSentuhOsFolder + File.separator + "Resource"
    val dirViews = dirSentuhOsFolder + File.separator + "Views"
    val dirConfig = dirSentuhOsFolder + File.separator + "Config"
    val dirSystem = dirSentuhOsFolder + File.separator + "System"
    val dirGps = dirSentuhOsFolder + File.separator + "Gps"
    val dirUpdate = dirSentuhOsFolder + File.separator + "Update"
    val fileConfigSocketPath = dirConfig + File.separator + "config.txt"
    val fileConfigDeviceRegisterPath = dirSystem + File.separator + "device_register.txt"
    val fileConfigCredentialsPath = dirSystem + File.separator + "credentials.txt"

    val dirResourceAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Resource"
    val dirViewsAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Views"
    val dirConfigAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Config"
    val dirSystemAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "System"
    val dirGpsAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Gps"
    val dirUpdateAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Update"
    val fileConfigPathAndroidUnder12 = dirConfigAndroidUnder12 + File.separator + "config.txt"
    val fileConfigDeviceRegisterPathAndroidUnder12 = dirSystemAndroidUnder12 + File.separator + "device_register.txt"
    val fileConfigCredentialsPathAndroidUnder12 = dirSystemAndroidUnder12 + File.separator + "credentials.txt"

    val listTypeResource = listOf(
        "image",
        "text",
        "video",
        "audio",
        "clock",
        "date",
        "html",
        "pdf",
        "powerpoint",
        "gif",
    )

    fun initInternalStorageSentuhFolder() {
        val file = File(dirSentuhOsFolder)
        if (!file.exists()) {
            file.mkdirs()
        }

        val fileResource = File(dirResource)
        if (!fileResource.exists()) {
            fileResource.mkdirs()
        }

        val fileViews = File(dirViews)
        if (!fileViews.exists()) {
            fileViews.mkdirs()
        }

        val fileConfig = File(dirConfig)
        if (!fileConfig.exists()) {
            fileConfig.mkdirs()
        }

        val fileSystem = File(dirSystem)
        if (!fileSystem.exists()) {
            fileSystem.mkdirs()
        }

        val fileGps = File(dirGps)
        if (!fileGps.exists()) {
            fileGps.mkdirs()
        }

        val fileUpdate = File(dirUpdate)
        if (!fileUpdate.exists()) {
            fileUpdate.mkdirs()
        }
    }

    fun saveConfigFromSocketToInternalStorage(data: WebSocketDomain) {
        try {
            val jsonOptions = Json {
                encodeDefaults = true
                prettyPrint = true
            }
            val path = fileConfigSocketPath
            val jsonString = jsonOptions.encodeToString(data)
            val file = File(path)
            file.writeText(jsonString)
            Log.d("FileUtils", "saveConfigFromSocketToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("FileUtils", "Error saveConfigFromSocketToInternalStorage: ${e.message}")
        }
    }

    fun saveConfigDeviceRegisterToInternalStorage(data: RegisterDomain) {
        try {
            val jsonOptions = Json {
                encodeDefaults = true
                prettyPrint = true
            }
            val path = fileConfigDeviceRegisterPath
            val jsonString = jsonOptions.encodeToString(data)
            val file = File(path)
            file.writeText(jsonString)
            Log.d("MainViewModel", "saveConfigDeviceRegisterToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("MainViewModel", "Error saveConfigDeviceRegisterToInternalStorage: ${e.message}")
        }
    }

    fun saveConfigCredentialsToInternalStorage(data: LoginDomain) {
        try {
            val jsonOptions = Json {
                encodeDefaults = true
                prettyPrint = true
            }
            val path = fileConfigCredentialsPath
            val jsonString = jsonOptions.encodeToString(
                data.copy(token = "token is encrypted")
            )
            val file = File(path)
            file.writeText(jsonString)
            Log.d("MainViewModel", "saveConfigCredentialsToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("MainViewModel", "Error saveConfigCredentialsToInternalStorage: ${e.message}")
        }
    }
}

enum class TypeResource(val value: String) {
    PNG(".png"),
    JPG(".jpg"),
    JPEG(".jpeg"),
    MP4(".mp4"),
    MKV(".mkv"),
    TXT(".txt"),
    PDF(".pdf"),
    DATE(".date"),
    CLOCK(".clock"),
    MP3(".mp3"),
    HTML(".website"),
    PPTX(".pptx"),
    PPT(".ppt"),
    GIF(".gif"),
    EXCEL(".xls"),
    DOCX(".docx"),
    DOC(".doc"),
}