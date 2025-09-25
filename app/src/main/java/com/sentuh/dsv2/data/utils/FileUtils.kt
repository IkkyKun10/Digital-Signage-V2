package com.sentuh.dsv2.data.utils

import android.os.Environment
import android.util.Log
import com.sentuh.dsv2.domain.model.CampaignResultDomain
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.model.CommandWebsocketData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

object FileUtils {
    val baseRoot: File =
        Environment.getExternalStorageDirectory() // File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SentuhOS")
    val dirSentuhOsFolder =
        baseRoot.absolutePath + File.separator + Environment.DIRECTORY_DOWNLOADS + File.separator + "NewSentuhOS"
    val dirSentuhOsFolderAndroidUnder12 = baseRoot.absolutePath + File.separator + "NewSentuhOS"

    val dirResource = dirSentuhOsFolder + File.separator + "Resources"
    val dirViews = dirSentuhOsFolder + File.separator + "Views"
    val dirConfig = dirSentuhOsFolder + File.separator + "Config"
    val dirSystem = dirSentuhOsFolder + File.separator + "System"
    val dirGps = dirSentuhOsFolder + File.separator + "Gps"
    val dirUpdate = dirSentuhOsFolder + File.separator + "Update"
    val dirScreenShoot = dirSentuhOsFolder + File.separator + "ScreenShoot"
    val dirCampaign = dirSentuhOsFolder + File.separator + "Campaign"
    val dirResourceCampaign = dirCampaign + File.separator + "Resources"
    val dirViewsCampaign = dirCampaign + File.separator + "Views"
    val dirConfigCampaign = dirCampaign + File.separator + "Config"
    val dirSystemCampaign = dirCampaign + File.separator + "System"
    val dirFaceDetection = dirSentuhOsFolder + File.separator + "FaceDetection"
    val testUnzipDir = dirSentuhOsFolder + File.separator + "testUnzip"

    val fileConfigSocketPath = dirConfig + File.separator + "config.txt"
    val fileConfigDeviceRegisterPath = dirSystem + File.separator + "device_register.txt"
    val fileConfigCredentialsPath = dirSystem + File.separator + "credentials.txt"
    val fileContentViewerPath = dirViews + File.separator + "content_viewer.txt"
    val fileCampaignSchedulePath = dirCampaign + File.separator + "campaign_schedule.txt"
    val fileContentViewerFromDownloadManualOnCmsWebsite =
        dirSentuhOsFolder + File.separator + "publish.zip"

    val dirResourceAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Resources"
    val dirViewsAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Views"
    val dirConfigAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Config"
    val dirSystemAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "System"
    val dirGpsAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Gps"
    val dirUpdateAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Update"
    val dirScreenShootAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "ScreenShoot"
    val dirCampaignAndroidUnder12 = dirSentuhOsFolderAndroidUnder12 + File.separator + "Campaign"
    val fileConfigPathAndroidUnder12 = dirConfigAndroidUnder12 + File.separator + "config.txt"
    val fileConfigDeviceRegisterPathAndroidUnder12 = dirSystemAndroidUnder12 + File.separator + "device_register.txt"
    val fileConfigCredentialsPathAndroidUnder12 = dirSystemAndroidUnder12 + File.separator + "credentials.txt"
    val fileContentViewerPathAndroidUnder12 = dirViewsAndroidUnder12 + File.separator + "content_viewer.txt"

    val configFileFromDSv1 = baseRoot.absolutePath + File.separator + "SentuhOS" + File.separator + "Config" + File.separator + "config.txt"
    val credentialsFileFromDSv1 = baseRoot.absolutePath + File.separator + "SentuhOS" + File.separator + "System" + File.separator + "credentials.txt"
    val deviceAnalyticFileFromDSv1 = baseRoot.absolutePath + File.separator + "SentuhOS" + File.separator + "System" + File.separator + "device_analytic.txt"

    suspend fun initInternalStorageSentuhFolder(
        ioDispatcher: CoroutineDispatcher
    ) = withContext(ioDispatcher) {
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

        val fileCampaign = File(dirCampaign)
        if (!fileCampaign.exists()) {
            fileCampaign.mkdirs()
        }

        val fileResourceCampaign = File(dirResourceCampaign)
        if (!fileResourceCampaign.exists()) {
            fileResourceCampaign.mkdirs()
        }

        val fileViewsCampaign = File(dirViewsCampaign)
        if (!fileViewsCampaign.exists()) {
            fileViewsCampaign.mkdirs()
        }

        val fileConfigCampaign = File(dirConfigCampaign)
        if (!fileConfigCampaign.exists()) {
            fileConfigCampaign.mkdirs()
        }

        val fileSystemCampaign = File(dirSystemCampaign)
        if (!fileSystemCampaign.exists()) {
            fileSystemCampaign.mkdirs()
        }

        val fileFaceDetection = File(dirFaceDetection)
        if (!fileFaceDetection.exists()) {
            fileFaceDetection.mkdirs()
        }
    }

    suspend fun saveConfigFromSocketToInternalStorage(
        data: CommandWebsocketData
    ) = withContext(Dispatchers.IO) {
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

    suspend fun saveConfigDeviceRegisterToInternalStorage(
        data: RegisterDomain
    ) = withContext(Dispatchers.IO) {
        try {
            val jsonOptions = Json {
                encodeDefaults = true
                prettyPrint = true
            }
            val path = fileConfigDeviceRegisterPath
            val jsonString = jsonOptions.encodeToString(data)
            val file = File(path)
            file.writeText(jsonString)
            Log.d("FileUtils", "saveConfigDeviceRegisterToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("FileUtils", "Error saveConfigDeviceRegisterToInternalStorage: ${e.message}")
        }
    }

    suspend fun saveConfigCredentialsToInternalStorage(
        data: LoginDomain
    ) = withContext(Dispatchers.IO) {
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
            Log.d("FileUtils", "saveConfigCredentialsToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("FileUtils", "Error saveConfigCredentialsToInternalStorage: ${e.message}")
        }
    }

    suspend fun saveCampaignScheduleToInternalStorage(
        data: CampaignResultDomain,
        ioDispatcher: CoroutineDispatcher
    ) = withContext(ioDispatcher) {
        try {
            val jsonOption = Json {
                encodeDefaults = true
                ignoreUnknownKeys = true
                prettyPrint = true
            }

            val rawJson = jsonOption.encodeToString(data)
            val path = fileCampaignSchedulePath
            val file = File(path)
            file.writeText(rawJson)
            Log.d("FileUtils", "upsertCampaignScheduleToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("FileUtils", "Error upsertCampaignScheduleToInternalStorage: ${e.message}")
        }
    }

    suspend fun insertDownloadContentResponseToInternalStorage(
        data: DownloadContentDomain
    ) = withContext(Dispatchers.IO) {
        try {
            val jsonOption = Json {
                encodeDefaults = true
                ignoreUnknownKeys = true
                prettyPrint = true
            }

            val rawJson = jsonOption.encodeToString(data)
            val path = fileContentViewerPath
            val file = File(path)
            file.writeText(rawJson)
            Log.d("FileUtils", "insertDownloadContentResponseToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("FileUtils", "Error insertDownloadContentResponseToInternalStorage: ${e.message}")
        }
    }

    suspend fun insertContentViewerCampaignToInternalStorage(
        data: DownloadContentDomain
    ) = withContext(Dispatchers.IO) {
        try {
            val jsonOption = Json {
                encodeDefaults = true
                ignoreUnknownKeys = true
                prettyPrint = true
            }

            val rawJson = jsonOption.encodeToString(data)
            val path = dirViewsCampaign + File.separator + "content_viewer.txt"
            val file = File(path)
            file.writeText(rawJson)
            Log.d("FileUtils", "insertContentViewerCampaignToInternalStorage: ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("FileUtils", "Error insertContentViewerCampaignToInternalStorage: ${e.message}")
        }
    }
    
    suspend fun deleteAllResourceCampaignInternalStorage() = withContext(Dispatchers.IO) {
        try {
            val path = dirResourceCampaign
            val directory = File(path)
            if (directory.exists() && directory.isDirectory) {
                directory.listFiles()?.forEach { file ->
                    if (file.isDirectory) {
                        file.deleteRecursively()
                    } else {
                        file.delete()
                    }
                }
                Log.d(
                    "FileUtils",
                    "deleteAllResourceCampaignInternalStorage: Contents of ${directory.absolutePath} deleted"
                )
            }
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("FileUtils", "Error deleteAllResourceCampaignInternalStorage: ${e.message}")
        }
    }
}

enum class TypeResource(val value: String) {
    PNG(".png"),
    JPG(".jpg"),
    JPEG(".jpeg"),
    MP4(".mp4"),
    MPEG(".mpeg"),
    AVI(".avi"),
    WEBM(".webm"),
    MKV(".mkv"),
    MOV(".mov"),
    MOVIE(".movie"),
    OGV(".ogv"),
    MPG(".mpg"),
    TXT(".txt"),
    PDF(".pdf"),
    DATE(".date"),
    CLOCK(".clock"),
    MP3(".mp3"),
    HTML_JSON(".website"),
    PPTX(".pptx"),
    PPT(".ppt"),
    GIF(".gif"),
    EXCEL(".xls"),
    DOCX(".docx"),
    DOC(".doc"),
    HTML_FILE(".html"),
    RSS_FILE(".rss"),
}